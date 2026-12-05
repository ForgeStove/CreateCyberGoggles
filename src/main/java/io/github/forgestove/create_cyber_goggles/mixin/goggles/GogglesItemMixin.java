package io.github.forgestove.create_cyber_goggles.mixin.goggles;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Goggles.GameMode;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = GogglesItem.class, remap = false)
public abstract class GogglesItemMixin {
	@Inject(method = "isWearingGoggles", at = @At("HEAD"), cancellable = true)
	private static void isWearingGoggles(CallbackInfoReturnable<Boolean> cir) {
		if (ClientUtil.mc.gameMode == null) return;
		GameMode mode = CCG.config.goggles.gameMode;
		if (mode.enableGoggles && switch (ClientUtil.mc.gameMode.getPlayerMode()) {
			case SURVIVAL -> mode.enableInSurvival;
			case CREATIVE -> mode.enableInCreative;
			case SPECTATOR -> mode.enableInSpectator;
			case ADVENTURE -> mode.enableInAdventure;
		}) cir.setReturnValue(true);
	}
}
