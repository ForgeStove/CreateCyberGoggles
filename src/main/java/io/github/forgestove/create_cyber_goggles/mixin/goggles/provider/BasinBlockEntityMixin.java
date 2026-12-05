package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.BasinTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
@Mixin(value = BasinBlockEntity.class, remap = false)
public abstract class BasinBlockEntityMixin implements BasinTooltipData, IHaveGoggleInformation, Self<BasinBlockEntity> {
	@Shadow public SmartFluidTankBehaviour inputTank;
	@Shadow protected SmartFluidTankBehaviour outputTank;
	@Inject(method = "addToGoggleTooltip", at = @At("HEAD"), cancellable = true)
	public void addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, null));
	}
	@Override
	public SmartFluidTankBehaviour ccg$getInputTank() {
		return inputTank;
	}
	@Override
	public SmartFluidTankBehaviour ccg$getOutputTank() {
		return outputTank;
	}
}
