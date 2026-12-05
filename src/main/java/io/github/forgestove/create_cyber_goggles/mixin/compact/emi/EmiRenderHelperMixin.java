package io.github.forgestove.create_cyber_goggles.mixin.compact.emi;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.runtime.EmiDrawContext;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ItemCountFontUtil;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo
@Mixin(value = EmiRenderHelper.class, remap = false)
public class EmiRenderHelperMixin {
	@Inject(method = "renderAmount", at = @At("HEAD"), cancellable = true)
	private static void renderAmount(EmiDrawContext context, int x, int y, Component amount, CallbackInfo ci) {
		if (!CCG.config.misc.createStackCount.enableCreateStyleStackCount) return;
		ItemCountFontUtil.renderSizeLabel(context.raw(), ClientUtil.mc.font, x, y, ItemCountFontUtil.getStyledAmount(amount));
		ci.cancel();
	}
}
