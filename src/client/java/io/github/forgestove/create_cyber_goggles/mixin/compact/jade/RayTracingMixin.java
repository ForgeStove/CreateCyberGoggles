package io.github.forgestove.create_cyber_goggles.mixin.compact.jade;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.contraption.ContraptionSelection;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.overlay.RayTracing;
@Pseudo
@Mixin(RayTracing.class)
public abstract class RayTracingMixin {
	@Inject(method = "rayTrace", at = @At("RETURN"), cancellable = true)
	private void pickContraption(Entity entity, double blockReach, double entityReach, CallbackInfoReturnable<HitResult> cir) {
		if (!CCGClient.config.contraption.selectContraptionBlock) return;
		if (CCGKey.clickPenetrate.isDown()) return;
		float partialTick = ClientUtil.mc.getTimer().getGameTimeDeltaPartialTick(true);
		HitResult result = ContraptionSelection.pick(entity, blockReach, partialTick, cir.getReturnValue());
		if (result != null) cir.setReturnValue(result);
	}
}
