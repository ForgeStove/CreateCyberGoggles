package io.github.forgestove.create_cyber_goggles.mixin.goggles;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import net.createmod.catnip.lang.LangNumberFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.text.NumberFormat;
@Mixin(value = LangNumberFormat.class, remap = false)
public abstract class LangNumberFormatMixin {
	@Inject(method = "format", at = @At("HEAD"), cancellable = true)
	private static void format(double d, CallbackInfoReturnable<String> cir) {
		if (!CCG.config.goggles.preciseNumber) return;
		if (CommonUtil.isServer()) return;
		if (d == (long) d) return;
		if (Math.abs(d) < 1E-3) {
			cir.setReturnValue(String.format("%e", d));
			return;
		}
		NumberFormat format = NumberFormat.getNumberInstance();
		format.setMaximumFractionDigits(CCG.config.goggles.maxFractionDigits);
		cir.setReturnValue(format.format(d));
	}
}
