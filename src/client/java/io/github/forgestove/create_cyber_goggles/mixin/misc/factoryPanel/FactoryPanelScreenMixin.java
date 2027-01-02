package io.github.forgestove.create_cyber_goggles.mixin.misc.factoryPanel;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.factoryPanel.MultiplyScreen;
import io.github.forgestove.create_cyber_goggles.content.factoryPanel.RequestAmountScreen;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.AmountUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.createmod.catnip.gui.AbstractSimiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
@Mixin(FactoryPanelScreen.class)
public abstract class FactoryPanelScreenMixin extends AbstractSimiScreen implements Self<FactoryPanelScreen> {
	@Shadow private boolean restocker;
	@Shadow private boolean craftingActive;
	@Shadow private List<BigItemStack> inputConfig;
	@Shadow private IconButton relocateButton;
	@Shadow private BigItemStack outputConfig;
	@ModifyConstant(method = "mouseScrolled", constant = @Constant(intValue = 64))
	public int modifyMaxScrollAmount(int original) {
		return CCGClient.config.requests.removeRequestLimit ? Integer.MAX_VALUE : original;
	}
	@ModifyArg(method = "mouseScrolled", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"), index = 0)
	public int modifyScrollAmount(
		int original,
		@Local(name = "itemStack") BigItemStack itemStack,
		@Local(name = "scrollY") double scrollY
	) {
		if (!CCGClient.config.requests.removeRequestLimit) return original;
		int amount = ClientUtil.getModifiedScrollAmount();
		if (itemStack.count == 1 && amount > 1) amount--;
		return (int) (itemStack.count + Math.signum(scrollY) * amount);
	}
	@Inject(method = "init", at = @At("TAIL"))
	public void addRelocateButton(CallbackInfo ci) {
		if (!CCGClient.config.goggles.betterFactoryGauge) return;
		if (!restocker) return;
		relocateButton.setPosition(relocateButton.getX() - 23, relocateButton.getY() - 54);
		addRenderableWidget(relocateButton);
	}
	@Inject(method = "init", at = @At("TAIL"))
	public void addMultiplyButton(CallbackInfo ci) {
		if (!CCGClient.config.requests.multiplyAllValues || restocker) return;
		addRenderableWidget(MultiplyScreen.createButton(
			guiLeft + 31, guiTop + 87, factor -> {
				int max = CCGClient.config.requests.removeRequestLimit ? Integer.MAX_VALUE : 64;
				if (!outputConfig.stack.isEmpty()) outputConfig.count = MultiplyScreen.scale(outputConfig.count, factor, 1, max);
				for (BigItemStack stack : inputConfig)
					if (!stack.stack.isEmpty()) stack.count = MultiplyScreen.scale(stack.count, factor, 1, max);
			}
		));
	}
	@ModifyArg(
		method = {"renderWindow", "renderInputItem"}, at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"
	)
	)
	private String abbreviateCount(String text) {
		return AmountUtil.formatItemCountIfEnabled(Integer.parseInt(text));
	}
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	public void openPopup(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (CCGClient.config.requests.quickRequestActions && CCGKey.stockRequestSetter.isDown()) {
			var result = false;
			var finished = false;
			if (!craftingActive) {
				if (!restocker && !outputConfig.stack.isEmpty()) {
					int outputX = guiLeft + 160;
					int outputY = guiTop + 48;
					if (mouseX >= outputX && mouseX < outputX + 16 && mouseY >= outputY && mouseY < outputY + 16) {
						int max = CCGClient.config.requests.removeRequestLimit ? Integer.MAX_VALUE : 64;
						ClientUtil.mc.setScreen(new RequestAmountScreen(
							thiz(),
							outputConfig.stack,
							outputConfig.count,
							max,
							count -> outputConfig.count = count
						));
						result = true;
						finished = true;
					}
				}
				if (!finished) for (var i = 0; i < inputConfig.size(); i++) {
					int inputX = guiLeft + (restocker ? 88 : 68 + i % 3 * 20);
					int inputY = guiTop + (restocker ? 12 : 28) + i / 3 * 20;
					if (mouseX < inputX || mouseX >= inputX + 16 || mouseY < inputY || mouseY >= inputY + 16) continue;
					BigItemStack itemStack = inputConfig.get(i);
					if (itemStack.stack.isEmpty()) break;
					int max = CCGClient.config.requests.removeRequestLimit ? Integer.MAX_VALUE : 64;
					ClientUtil.mc.setScreen(new RequestAmountScreen(
						thiz(),
						itemStack.stack,
						itemStack.count,
						max,
						count -> itemStack.count = count
					));
					result = true;
					break;
				}
			}
			if (result) cir.setReturnValue(true);
		}
	}
}
