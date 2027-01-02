package io.github.forgestove.create_cyber_goggles.mixin.misc.equipment;
import com.simibubi.create.content.equipment.armor.CardboardArmorStealthOverlay;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(CardboardArmorStealthOverlay.class)
public abstract class CardboardArmorStealthOverlayMixin {
	@Inject(method = "renderHelmetOverlay", at = @At("HEAD"), cancellable = true)
	public void renderHelmetOverlay(CallbackInfo ci) {
		if (CCGClient.config.misc.removeCardboardOverlay) ci.cancel();
	}
}
