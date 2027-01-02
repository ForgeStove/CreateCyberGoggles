package io.github.forgestove.create_cyber_goggles.mixin.misc.contraption;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.contraption.ContraptionSelection;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;", at = @At("RETURN"), cancellable = true)
	private void pickContraption(
		Entity entity,
		double blockInteractionRange,
		double entityInteractionRange,
		float partialTick,
		CallbackInfoReturnable<HitResult> cir
	) {
		if (!CCGClient.config.contraption.selectContraptionBlock) return;
		if (CCGKey.clickPenetrate.isDown()) return;
		HitResult result = ContraptionSelection.pick(entity, blockInteractionRange, partialTick, cir.getReturnValue());
		if (result != null) cir.setReturnValue(result);
	}
}
