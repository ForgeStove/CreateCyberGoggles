package io.github.forgestove.create_cyber_goggles.mixin.compact.emi;
import dev.emi.emi.api.widget.RecipeFillButtonWidget;
import io.github.forgestove.create_cyber_goggles.compat.emi.RedstoneRequesterEmiHandler;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
@Pseudo
@Mixin(value = RecipeFillButtonWidget.class, remap = false)
public abstract class RecipeFillButtonWidgetMixin {
	@Shadow private boolean canFill;
	@Unique
	private void ccg$refreshCanFill() {
		Boolean state = RedstoneRequesterEmiHandler.fillState(this);
		if (state != null) canFill = state;
	}
	@Inject(method = "getTextureOffset", at = @At("HEAD"))
	private void refreshBeforeRender(int mouseX, int mouseY, CallbackInfoReturnable<Integer> cir) {
		ccg$refreshCanFill();
	}
	@Inject(method = "getTooltip", at = @At("HEAD"))
	private void refreshBeforeTooltip(int mouseX, int mouseY, CallbackInfoReturnable<List<ClientTooltipComponent>> cir) {
		ccg$refreshCanFill();
	}
}
