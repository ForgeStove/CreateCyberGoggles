package io.github.forgestove.create_cyber_goggles.mixin.chainConveyor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRidingHandler;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.sendShift;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.testForStealth;
@Mixin(ChainConveyorRidingHandler.class)
public abstract class ChainConveyorRidingHandlerMixin {
	@WrapOperation(
		method = "clientTick", at = @At(
		value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isHolding(Ljava/util/function/Predicate;)Z"
	)
	)
	private static boolean wrapChainRideableCheck(LocalPlayer instance, Predicate<?> predicate, Operation<Boolean> original) {
		if (CCG.config.chainConveyor.preventFalling) ChainConveyorRidingHandler.catchingUp = 20;
		return CCG.config.chainConveyor.alwaysAllowRidingChain || original.call(instance, predicate);
	}
	@Inject(method = "clientTick", at = @At(value = "TAIL"))
	private static void injectTail(CallbackInfo callbackInfo) {
		if (!CCG.config.chainConveyor.cardBoardedYourself) return;
		if (testForStealth()) sendShift(true);
	}
	@Inject(method = "stopRiding", at = @At("HEAD"))
	private static void stopRiding(CallbackInfo callbackInfo) {
		sendShift(false);
	}
}
