package io.github.forgestove.create_cyber_goggles.mixin.misc.equipment;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(DivingBootsItem.class)
public abstract class DivingBootsItemMixin {
	@Inject(method = "isWornBy", at = @At("HEAD"), cancellable = true)
	private static void isWornBy(CallbackInfoReturnable<Boolean> cir) {
		if (!CCGClient.config.misc.allowDivingBoot) cir.setReturnValue(false);
	}
}
