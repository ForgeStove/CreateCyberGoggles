package io.github.forgestove.create_cyber_goggles.mixin.tooltip;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
@Mixin(value = IHaveGoggleInformation.class, remap = false)
public interface IHaveGoggleInformationMixin {
	@WrapMethod(method = "containedFluidTooltip")
	private boolean containedFluidTooltip(
		List<Component> tooltip,
		boolean isPlayerSneaking,
		LazyOptional<IFluidHandler> handler,
		Operation<Boolean> original
	) {
		if (!CCG.config.tooltip.fluidContainer) return original.call(tooltip, isPlayerSneaking, handler);
		IFluidHandler fluidHandler = handler.resolve().orElse(null);
		if (fluidHandler == null || fluidHandler.getTanks() == 0) return original.call(tooltip, isPlayerSneaking, handler);
		CCGCreateLang.translate("gui.goggles.fluid_container").forGoggles(tooltip);
		var isEmpty = true;
		for (var i = 0; i < fluidHandler.getTanks(); i++) {
			FluidStack fluidStack = fluidHandler.getFluidInTank(i);
			if (fluidStack.isEmpty()) continue;
			int capacity = fluidHandler.getTankCapacity(i);
			CCGLang.of().fluidEntry(fluidStack, capacity).forGoggles(tooltip);
			isEmpty = false;
		}
		if (fluidHandler.getTanks() > 1) {
			if (isEmpty && !tooltip.isEmpty()) tooltip.remove(tooltip.size() - 1);
			return true;
		}
		if (isEmpty) for (var i = 0; i < fluidHandler.getTanks(); i++)
			CCGLang.of().fluidEntry(FluidStack.EMPTY, fluidHandler.getTankCapacity(i)).forGoggles(tooltip);
		return true;
	}
}
