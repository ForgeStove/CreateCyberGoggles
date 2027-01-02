package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Vector4f;

import java.util.IdentityHashMap;
import java.util.Map;
public class ContraptionSupplements {
	private static final Map<Block, ContraptionSupplementRenderer> RENDERERS = new IdentityHashMap<>();
	static {
		register(AllBlocks.DEPLOYER.get(), DeployerSupplementRenderer.INSTANCE);
	}
	public static void register(Block block, ContraptionSupplementRenderer renderer) {
		RENDERERS.put(block, renderer);
	}
	public static int getLight(MovementContext context, VirtualRenderWorld renderWorld, ContraptionMatrices matrices) {
		int light = LevelRenderer.getLightColor(renderWorld, context.localPos);
		if (context.world == null) return light;
		var lightPos = new Vector4f(context.localPos.getX() + 0.5F, context.localPos.getY() + 0.5F, context.localPos.getZ() + 0.5F, 1);
		lightPos.mul(matrices.getLight());
		int realLight = LevelRenderer.getLightColor(context.world, BlockPos.containing(lightPos.x(), lightPos.y(), lightPos.z()));
		return SuperByteBuffer.maxLight(light, realLight);
	}
	public static void renderFilter(
		Contraption contraption,
		MovementContext context,
		PoseStack ms,
		MultiBufferSource buffers,
		int light,
		int overlay,
		float partialTicks
	) {
		BlockEntity be = contraption.getBlockEntityClientSide(context.localPos);
		if (!(be instanceof SmartBlockEntity sbe) || !hasFilter(sbe)) return;
		FilteringRenderer.renderOnBlockEntity(sbe, partialTicks, ms, buffers, light, overlay);
	}
	private static boolean hasFilter(SmartBlockEntity be) {
		for (var behaviour : be.getAllBehaviours())
			if (behaviour instanceof FilteringBehaviour) return true;
		return false;
	}
	public static void render(
		Contraption contraption,
		VirtualRenderWorld renderWorld,
		ContraptionMatrices matrices,
		MultiBufferSource buffers
	) {
		if (!CCGClient.config.contraption.fixContraptionRender) return;
		float partialTicks = AnimationTickHolder.getPartialTicks();
		var ms = new PoseStack();
		ms.last().pose().mul(matrices.getViewProjection().last().pose());
		ms.last().pose().mul(matrices.getModel().last().pose());
		ms.last().normal().mul(matrices.getViewProjection().last().normal());
		ms.last().normal().mul(matrices.getModel().last().normal());
		for (var actor : contraption.getActors()) {
			MovementContext context = actor.getRight();
			if (context == null) continue;
			var info = actor.getLeft();
			if (contraption.isHiddenInPortal(info.pos())) continue;
			ContraptionSupplementRenderer renderer = RENDERERS.get(info.state().getBlock());
			if (renderer == null) {
				MovementBehaviour behaviour = MovementBehaviour.REGISTRY.get(info.state());
				if (behaviour == null || !behaviour.disableBlockEntityRendering()) continue;
				ms.pushPose();
				ms.translate(info.pos().getX(), info.pos().getY(), info.pos().getZ());
				renderFilter(
					contraption,
					context,
					ms,
					buffers,
					getLight(context, renderWorld, matrices),
					OverlayTexture.NO_OVERLAY,
					partialTicks
				);
				ms.popPose();
				continue;
			}
			ms.pushPose();
			ms.translate(info.pos().getX(), info.pos().getY(), info.pos().getZ());
			renderer.render(contraption, context, renderWorld, matrices, ms, buffers, partialTicks);
			ms.popPose();
		}
	}
}
