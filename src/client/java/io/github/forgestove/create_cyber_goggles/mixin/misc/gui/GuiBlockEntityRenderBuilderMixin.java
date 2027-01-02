package io.github.forgestove.create_cyber_goggles.mixin.misc.gui;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.simpleRelays.AbstractSimpleShaftBlock;
import dev.engine_room.flywheel.lib.model.baked.SinglePosVirtualBlockGetter;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.schematic.PoseAppliedVertexConsumer;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.gui.element.GuiGameElement.GuiBlockEntityRenderBuilder;
import net.createmod.catnip.impl.client.render.ColoringVertexConsumer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GuiBlockEntityRenderBuilder.class)
public abstract class GuiBlockEntityRenderBuilderMixin {
	@SuppressWarnings("deprecation")
	@Unique
	private static boolean ccg$renderBlockEntity(BlockEntity blockEntity, BlockState state, PoseStack ms, BufferSource buffer) {
		BlockEntityRenderer<BlockEntity> renderer = ClientUtil.mc.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
		if (renderer == null) return false;
		BlockState before = blockEntity.getBlockState();
		blockEntity.setBlockState(state);
		try {
			renderer.render(blockEntity, 0, ms, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
		} finally {
			blockEntity.setBlockState(before);
		}
		return true;
	}
	@SuppressWarnings("UnstableApiUsage")
	@Unique
	private static void ccg$renderStaticModel(
		BlockRenderDispatcher blockRenderer,
		BufferSource buffer,
		PoseStack ms,
		BlockState state,
		BlockEntity blockEntity,
		BakedModel model,
		int color
	) {
		SinglePosVirtualBlockGetter level = SinglePosVirtualBlockGetter.createFullBright();
		level.blockState(state);
		level.blockEntity(blockEntity);
		ModelData data = model.getModelData(level, BlockPos.ZERO, state, ModelData.EMPTY);
		float r = ARGB32.red(color) / 255F;
		float g = ARGB32.green(color) / 255F;
		float b = ARGB32.blue(color) / 255F;
		for (RenderType chunkType : model.getRenderTypes(state, RandomSource.create(42L), data)) {
			RenderType renderType = chunkType == RenderType.translucent() ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet();
			VertexConsumer consumer = new ColoringVertexConsumer(buffer.getBuffer(renderType), r, g, b, 1);
			Pose pose = ms.last();
			ModelBlockRenderer render = blockRenderer.getModelRenderer();
			render.renderModel(pose, consumer, state, model, r, g, b, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, data, chunkType);
		}
		buffer.endBatch();
	}
	@Unique
	private static void ccg$renderFluidState(BufferSource buffer, PoseStack ms, BlockState state) {
		FluidState fluid = state.getFluidState();
		if (fluid.isEmpty()) return;
		SinglePosVirtualBlockGetter level = SinglePosVirtualBlockGetter.createFullBright();
		level.blockState(state);
		var consumer = new PoseAppliedVertexConsumer();
		consumer.prepare(buffer.getBuffer(ItemBlockRenderTypes.getRenderLayer(fluid)), ms.last().pose(), ms.last().normal(), 0, 0, 0);
		RenderSystem.depthMask(false);
		RenderSystem.enablePolygonOffset();
		RenderSystem.polygonOffset(1.0F, 1.0F);
		try {
			ClientUtil.mc.getBlockRenderer().renderLiquid(BlockPos.ZERO, level, consumer, state, fluid);
			buffer.endBatch();
		} finally {
			RenderSystem.polygonOffset(0.0F, 0.0F);
			RenderSystem.disablePolygonOffset();
			RenderSystem.depthMask(true);
		}
	}
	@Inject(method = "renderModel", at = @At("HEAD"), cancellable = true)
	private void renderKinetic(BlockRenderDispatcher blockRenderer, BufferSource buffer, PoseStack ms, CallbackInfo ci) {
		if (!CCGClient.config.misc.fixGuiBlockPreview) return;
		var self = (GuiBlockModelRenderBuilderAccessor) this;
		BlockEntity blockEntity = self.getBlockEntity();
		BlockState state = self.getBlockState();
		if (blockEntity == null) return;
		if (state.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED) {
			if (!ccg$renderBlockEntity(blockEntity, state, ms, buffer)) return;
			ccg$renderFluidState(buffer, ms, state);
			ci.cancel();
			return;
		}
		if (!(state.getBlock() instanceof AbstractSimpleShaftBlock)) return;
		ccg$renderBlockEntity(blockEntity, state, ms, buffer);
		var accessor = (GuiRenderBuilderAccessor) this;
		ccg$renderStaticModel(blockRenderer, buffer, ms, state, blockEntity, self.getBlockModel(), accessor.getColor());
		ccg$renderFluidState(buffer, ms, state);
		ci.cancel();
	}
	@Inject(method = "renderModel", at = @At("TAIL"))
	private void renderFluid(BlockRenderDispatcher blockRenderer, BufferSource buffer, PoseStack ms, CallbackInfo ci) {
		if (!CCGClient.config.misc.fixGuiBlockPreview) return;
		ccg$renderFluidState(buffer, ms, ((GuiBlockModelRenderBuilderAccessor) this).getBlockState());
	}
}
