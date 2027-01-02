package io.github.forgestove.create_cyber_goggles.mixin.tooltip;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.compat.thirst.WaterPurityHelper;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
@Mixin(IHaveGoggleInformation.class)
public interface IHaveGoggleInformationMixin {
	@WrapMethod(method = "containedFluidTooltip")
	private boolean containedFluidTooltip(
		List<Component> tooltip,
		boolean isPlayerSneaking,
		IFluidHandler handler,
		Operation<Boolean> original
	) {
		if (!CCGClient.config.tooltip.fluidContainer) return original.call(tooltip, isPlayerSneaking, handler);
		if (handler == null || handler.getTanks() == 0) return original.call(tooltip, isPlayerSneaking, handler);
		CCGCreateLang.translate("gui.goggles.fluid_container").forGoggles(tooltip);
		var isEmpty = true;
		for (var i = 0; i < handler.getTanks(); i++) {
			FluidStack fluidStack = handler.getFluidInTank(i);
			if (fluidStack.isEmpty()) continue;
			int capacity = handler.getTankCapacity(i);
			Mods.thirst.runIfInstalled(() -> WaterPurityHelper.getWaterPurity(fluidStack))
				.ifPresentOrElse(
					purify -> CCGLang.of().fluidEntry(fluidStack, capacity, purify.component()).forGoggles(tooltip),
					() -> CCGLang.of().fluidEntry(fluidStack, capacity).forGoggles(tooltip)
				);
			isEmpty = false;
		}
		if (handler.getTanks() > 1) {
			if (isEmpty && !tooltip.isEmpty()) tooltip.removeLast();
			return true;
		}
		if (isEmpty) for (var i = 0; i < handler.getTanks(); i++)
			CCGLang.of().fluidEntry(FluidStack.EMPTY, handler.getTankCapacity(i)).forGoggles(tooltip);
		return true;
	}
}
