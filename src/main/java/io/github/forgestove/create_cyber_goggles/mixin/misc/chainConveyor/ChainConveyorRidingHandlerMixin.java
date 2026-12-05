package io.github.forgestove.create_cyber_goggles.mixin.misc.chainConveyor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRidingHandler;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;
@Mixin(value = ChainConveyorRidingHandler.class, remap = false)
public abstract class ChainConveyorRidingHandlerMixin {
	@WrapOperation(
		method = "clientTick", at = @At(
		value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isHolding(Ljava/util/function/Predicate;)Z"
	)
	)
	private static boolean wrapChainRideableCheck(LocalPlayer instance, Predicate<ItemStack> predicate, Operation<Boolean> original) {
		if (CCG.config.misc.chainConveyor.preventFalling) ChainConveyorRidingHandler.catchingUp = 20;
		return CCG.config.misc.chainConveyor.alwaysAllowRidingChain || original.call(instance, predicate);
	}
	@Inject(method = "clientTick", at = @At(value = "TAIL"))
	private static void injectTail(CallbackInfo ci) {
		if (!CCG.config.misc.chainConveyor.cardBoardedYourself) return;
		if (ClientUtil.testForStealth()) ClientUtil.sendAction(Action.PRESS_SHIFT_KEY);
	}
	@Inject(method = "stopRiding", at = @At("HEAD"))
	private static void stopRiding(CallbackInfo ci) {
		ClientUtil.sendAction(Action.RELEASE_SHIFT_KEY);
	}
}
