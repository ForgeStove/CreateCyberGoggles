package io.github.forgestove.create_cyber_goggles.mixin.misc.chainConveyor;
import com.simibubi.create.content.equipment.armor.CardboardArmorHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRidingHandler;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = CardboardArmorHandler.class, remap = false)
public abstract class CardboardArmorHandlerMixin {
	@Inject(method = "testForStealth", at = @At("HEAD"), cancellable = true)
	private static void injectTestForStealth(Entity entityIn, CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.misc.chainConveyor.cardBoardedYourself) return;
		if (CommonUtil.isServer()) return;
		if (ChainConveyorRidingHandler.ridingChainConveyor == null) return;
		if (!(entityIn instanceof LocalPlayer)) return;
		if (!ClientUtil.testForStealth()) return;
		cir.setReturnValue(true);
	}
}
