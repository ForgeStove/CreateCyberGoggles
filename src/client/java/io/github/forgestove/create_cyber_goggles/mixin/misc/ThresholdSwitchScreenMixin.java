package io.github.forgestove.create_cyber_goggles.mixin.misc;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchScreen;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour.StepContext;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.factoryPanel.MultiplyScreen;
import io.github.forgestove.create_cyber_goggles.content.factoryPanel.RequestAmountScreen;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;
@Mixin(ThresholdSwitchScreen.class)
public abstract class ThresholdSwitchScreenMixin extends AbstractSimiScreen {
	@Shadow private ScrollInput offBelow;
	@Shadow private ScrollInput onAbove;
	@Shadow private ThresholdSwitchBlockEntity blockEntity;
	@Unique
	private static int ccg$scaleLevel(int value, double factor, int min, int max, int step) {
		int scaled = MultiplyScreen.scale(value, factor, min, max);
		return Mth.clamp(Math.round((float) scaled / step) * step, min, max);
	}
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	public void openPopup(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (button != InputConstants.MOUSE_BUTTON_MIDDLE || !CCGClient.config.requests.quickRequestActions || !CCGKey.stockRequestSetter.isDown())
			return;
		if (ccg$openPopupForHoveredInput(mouseX, mouseY)) cir.setReturnValue(true);
	}
	@Unique
	public boolean ccg$openPopupForHoveredInput(double mouseX, double mouseY) {
		if (onAbove.visible && onAbove.isMouseOver(mouseX, mouseY)) {
			ccg$openPopup(onAbove, true);
			return true;
		}
		if (offBelow.visible && offBelow.isMouseOver(mouseX, mouseY)) {
			ccg$openPopup(offBelow, false);
			return true;
		}
		return false;
	}
	@Shadow
	protected abstract int getValueStep();
	@Unique
	public void ccg$openPopup(ScrollInput input, boolean isOnAbove) {
		int valueStep = Math.max(1, getValueStep());
		int max = (isOnAbove ? blockEntity.currentMaxLevel : blockEntity.currentMaxLevel - valueStep) / valueStep;
		ClientUtil.mc.setScreen(new RequestAmountScreen(
			this,
			new ItemStack(AllBlocks.THRESHOLD_SWITCH.get()),
			input.getState() / valueStep,
			Math.max(0, max),
			count -> ccg$apply(input, count, valueStep, isOnAbove)
		));
	}
	@Shadow
	protected abstract void send(boolean invert);
	@Unique
	public void ccg$apply(ScrollInput input, int count, int valueStep, boolean isOnAbove) {
		int state = isOnAbove
			? Mth.clamp(count * valueStep, blockEntity.currentMinLevel + valueStep, blockEntity.currentMaxLevel)
			: Mth.clamp(count * valueStep, blockEntity.currentMinLevel, blockEntity.currentMaxLevel - valueStep);
		input.setState(state);
		input.onChanged();
		send(blockEntity.isInverted());
	}
	@WrapOperation(
		method = "init", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/foundation/gui/widget/ScrollInput;withStepFunction(Ljava/util/function/Function;)Lcom/simibubi/create/foundation/gui/widget/ScrollInput;"
	)
	)
	public ScrollInput modifyScrollStep(ScrollInput instance, Function<StepContext, Integer> step, Operation<ScrollInput> original) {
		if (!CCGClient.config.requests.quickRequestActions) return original.call(instance, step);
		Function<StepContext, Integer> modified = sc -> {
			int amount = ClientUtil.getModifiedScrollAmount();
			int valueStep = getValueStep();
			if (sc.currentValue / valueStep == 1 && amount > 1) amount--;
			return amount * valueStep;
		};
		return original.call(instance, modified);
	}
	@Inject(method = "init", at = @At("TAIL"))
	public void addMultiplier(CallbackInfo ci) {
		if (!CCGClient.config.requests.multiplyAllValues) return;
		addRenderableWidget(MultiplyScreen.createButton(guiLeft + 35, guiTop + 79, this::ccg$multiplyAll));
	}
	@Inject(method = "updateInputBoxes", at = @At("TAIL"))
	public void alignShiftStep(CallbackInfo ci) {
		if (!CCGClient.config.requests.quickRequestActions) return;
		int valueStep = getValueStep();
		onAbove.withShiftStep(valueStep);
		offBelow.withShiftStep(valueStep);
	}
	@Unique
	public void ccg$multiplyAll(double factor) {
		int valueStep = Math.max(1, getValueStep());
		int min = blockEntity.currentMinLevel;
		int max = blockEntity.currentMaxLevel;
		int off = ccg$scaleLevel(offBelow.getState(), factor, min, max - valueStep, valueStep);
		int on = ccg$scaleLevel(onAbove.getState(), factor, min + valueStep, max, valueStep);
		if (on < off + valueStep) on = Math.min(max, off + valueStep);
		offBelow.setState(Math.min(off, on - valueStep));
		onAbove.setState(on);
		offBelow.onChanged();
		onAbove.onChanged();
		send(blockEntity.isInverted());
	}
}
