package io.github.forgestove.create_cyber_goggles.mixin.goggles;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.HosePulleyTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
@Mixin(value = HosePulleyBlockEntity.class, remap = false)
public abstract class HosePulleyBlockEntityMixin implements HosePulleyTooltipData, Self<HosePulleyBlockEntity> {
	@Shadow private boolean infinite;
	@Shadow private SmartFluidTank internalTank;
	@WrapMethod(method = "addToGoggleTooltip")
	private boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, Operation<Boolean> original) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, () -> original.call(tooltip, isPlayerSneaking) || infinite);
	}
	@Override
	public FluidStack ccg$getTankFluid() {
		return internalTank.getFluid();
	}
	@Override
	public int ccg$getTankCapacity() {
		return internalTank.getCapacity();
	}
}
