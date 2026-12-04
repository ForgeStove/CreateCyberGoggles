package io.github.forgestove.create_cyber_goggles.mixin.chainConveyor;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRidingHandler;
import com.zurrtum.create.content.equipment.armor.CardboardArmorHandler;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.isServer;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.testForStealth;
@Mixin(CardboardArmorHandler.class)
public abstract class CardboardArmorHandlerMixin {
	@Inject(method = "testForStealth", at = @At("HEAD"), cancellable = true)
	private static void injectTestForStealth(Entity entityIn, CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.chainConveyor.cardBoardedYourself) return;
		if (isServer()) return;
		if (ChainConveyorRidingHandler.ridingChainConveyor == null) return;
		if (!(entityIn instanceof LocalPlayer)) return;
		if (!testForStealth()) return;
		cir.setReturnValue(true);
	}
}
