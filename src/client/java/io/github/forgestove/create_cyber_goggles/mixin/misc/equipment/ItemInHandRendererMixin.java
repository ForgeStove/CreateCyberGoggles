package io.github.forgestove.create_cyber_goggles.mixin.misc.equipment;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockItem;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.impl.tooltip.renderer.ClipboardRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	private void renderClipboardLikeMap(
		AbstractClientPlayer player,
		float partialTick,
		float pitch,
		InteractionHand hand,
		float swingProgress,
		ItemStack stack,
		float equippedProgress,
		PoseStack poseStack,
		MultiBufferSource buffer,
		int combinedLight,
		CallbackInfo ci
	) {
		if (player.isScoping()) return;
		if (!CCGClient.config.tooltip.clipboard) return;
		if (!(stack.getItem() instanceof ClipboardBlockItem)) return;
		boolean mainHand = hand == InteractionHand.MAIN_HAND;
		HumanoidArm arm = mainHand ? player.getMainArm() : player.getMainArm().getOpposite();
		poseStack.pushPose();
		renderOneHandedMap(poseStack, buffer, combinedLight, equippedProgress, arm, swingProgress, stack);
		poseStack.popPose();
		ci.cancel();
	}
	@Shadow
	protected abstract void renderOneHandedMap(
		PoseStack poseStack,
		MultiBufferSource buffer,
		int packedLight,
		float equippedProgress,
		HumanoidArm hand,
		float swingProgress,
		ItemStack stack
	);
	@Inject(method = "renderMap", at = @At("HEAD"), cancellable = true)
	private void renderClipboardPage(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ItemStack stack, CallbackInfo ci) {
		if (!CCGClient.config.tooltip.clipboard) return;
		if (!(stack.getItem() instanceof ClipboardBlockItem)) return;
		ci.cancel();
		ClipboardRenderer.renderClipboardPage(poseStack, buffer, packedLight, stack);
	}
}
