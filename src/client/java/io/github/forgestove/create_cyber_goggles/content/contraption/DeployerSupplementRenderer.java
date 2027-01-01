package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
public class DeployerSupplementRenderer implements ContraptionSupplementRenderer {
	public static final DeployerSupplementRenderer INSTANCE = new DeployerSupplementRenderer();
	public static PartialModel getHandPose(MovementContext context) {
		if (DeployerClientState.isPunching(context)) return AllPartialModels.DEPLOYER_HAND_PUNCHING;
		return getHeldItem(context).isEmpty() ? AllPartialModels.DEPLOYER_HAND_POINTING : AllPartialModels.DEPLOYER_HAND_HOLDING;
	}
	public static ItemStack getHeldItem(MovementContext context) {
		return DeployerClientState.getHeldItem(context);
	}
	private static void renderItem(
		MovementContext context,
		VirtualRenderWorld renderWorld,
		PoseStack ms,
		MultiBufferSource buffers,
		int light,
		int overlay
	) {
		ItemStack heldItem = getHeldItem(context);
		if (heldItem.isEmpty()) return;
		Direction facing = context.state.getValue(DeployerBlock.FACING);
		boolean punching = DeployerClientState.isPunching(context);
		float distance = context.disabled ? 0 : getDeploymentDistance(context);
		Vec3 offset = Vec3.atLowerCornerOf(facing.getNormal()).scale(distance).add(VecHelper.getCenterOf(BlockPos.ZERO));
		ms.pushPose();
		ms.translate(offset.x, offset.y, offset.z);
		float yRot = AngleHelper.horizontalAngle(facing) + 180;
		float xRot = facing == Direction.UP ? 90 : facing == Direction.DOWN ? 270 : 0;
		boolean displayMode = facing == Direction.UP && context.getAnimationSpeed() == 0 && !punching;
		ms.mulPose(Axis.YP.rotationDegrees(yRot));
		if (!displayMode) {
			ms.mulPose(Axis.XP.rotationDegrees(xRot));
			ms.translate(0, 0, -11 / 16F);
		}
		if (punching) ms.translate(0, 1 / 8F, -1 / 16F);
		ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
		ItemDisplayContext transform;
		BakedModel bakedModel = itemRenderer.getModel(heldItem, renderWorld, null, 0);
		boolean isBlockItem = heldItem.getItem() instanceof BlockItem && bakedModel.isGui3d();
		if (displayMode) {
			float scale = isBlockItem ? 1.25F : 1;
			ms.translate(0, isBlockItem ? 9 / 16F : 11 / 16F, 0);
			ms.scale(scale, scale, scale);
			transform = ItemDisplayContext.GROUND;
			ms.mulPose(Axis.YP.rotationDegrees(AnimationTickHolder.getRenderTime(renderWorld)));
		} else {
			float scale = punching ? 0.75F : isBlockItem ? 0.75F - 1 / 64F : 0.5F;
			ms.scale(scale, scale, scale);
			transform = punching ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.FIXED;
		}
		itemRenderer.render(heldItem, transform, false, ms, buffers, light, overlay, bakedModel);
		ms.popPose();
	}
	private static float getDeploymentDistance(MovementContext context) {
		if (context.contraption.stalled || context.position == null || context.data.contains("StationaryTimer"))
			return Mth.sin(AnimationTickHolder.getRenderTime() * 0.5F) * 0.25F + 0.25F;
		Vec3 center = VecHelper.getCenterOf(BlockPos.containing(context.position));
		double distance = context.position.distanceTo(center);
		double nextDistance = context.position.add(context.motion).distanceTo(center);
		return (float) (0.5F - Mth.clamp(Mth.lerp(AnimationTickHolder.getPartialTicks(), distance, nextDistance), 0, 1));
	}
	@Override
	public void render(
		Contraption contraption,
		MovementContext context,
		VirtualRenderWorld renderWorld,
		ContraptionMatrices matrices,
		PoseStack ms,
		MultiBufferSource buffers,
		float partialTicks
	) {
		int light = ContraptionSupplements.getLight(context, renderWorld, matrices);
		int overlay = OverlayTexture.NO_OVERLAY;
		renderItem(context, renderWorld, ms, buffers, light, overlay);
		ContraptionSupplements.renderFilter(contraption, context, ms, buffers, light, overlay, partialTicks);
	}
}
