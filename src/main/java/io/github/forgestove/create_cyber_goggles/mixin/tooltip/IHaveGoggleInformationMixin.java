package io.github.forgestove.create_cyber_goggles.mixin.tooltip;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.utility.CreateLang;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.compat.thirst.WaterPurityHelper;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.List;
import java.util.Optional;
@Mixin(value = IHaveGoggleInformation.class, remap = false, priority = 2000)
public interface IHaveGoggleInformationMixin {
	/**
	 * @author ForgeStove
	 * @reason 自定义流体容器 tooltip
	 */
	@Overwrite
	default boolean containedFluidTooltip(List<Component> tooltip, boolean isPlayerSneaking, LazyOptional<IFluidHandler> handler) {
		Optional<IFluidHandler> resolved = handler.resolve();
		if (resolved.isEmpty()) return false;
		IFluidHandler tank = resolved.get();
		if (tank.getTanks() == 0) return false;
		if (!CCG.config.tooltip.fluidContainer) {
			LangBuilder mb = CreateLang.translate("generic.unit.millibuckets");
			CreateLang.translate("gui.goggles.fluid_container").forGoggles(tooltip);
			var isEmpty = true;
			for (var i = 0; i < tank.getTanks(); i++) {
				FluidStack fluidStack = tank.getFluidInTank(i);
				if (fluidStack.isEmpty()) continue;
				CreateLang.fluidName(fluidStack).style(ChatFormatting.GRAY).forGoggles(tooltip, 1);
				CreateLang.builder()
					.add(CreateLang.number(fluidStack.getAmount()).add(mb).style(ChatFormatting.GOLD))
					.text(ChatFormatting.GRAY, " / ")
					.add(CreateLang.number(tank.getTankCapacity(i)).add(mb).style(ChatFormatting.DARK_GRAY))
					.forGoggles(tooltip, 1);
				isEmpty = false;
			}
			if (tank.getTanks() > 1) {
				if (isEmpty) tooltip.remove(tooltip.size() - 1);
				return true;
			}
			if (!isEmpty) return true;
			CreateLang.translate("gui.goggles.fluid_container.capacity")
				.add(CreateLang.number(tank.getTankCapacity(0)).add(mb).style(ChatFormatting.GOLD))
				.style(ChatFormatting.GRAY)
				.forGoggles(tooltip, 1);
			return true;
		}
		CCGCreateLang.translate("gui.goggles.fluid_container").forGoggles(tooltip);
		var isEmpty = true;
		for (var i = 0; i < tank.getTanks(); i++) {
			FluidStack fluidStack = tank.getFluidInTank(i);
			if (fluidStack.isEmpty()) continue;
			int capacity = tank.getTankCapacity(i);
			Mods.thirst.runIfInstalled(() -> WaterPurityHelper.getWaterPurity(fluidStack)).ifPresentOrElse(
				purify -> CCGLang.of().fluidEntry(fluidStack, capacity, purify.component()).forGoggles(tooltip),
				() -> CCGLang.of().fluidEntry(fluidStack, capacity).forGoggles(tooltip)
			);
			isEmpty = false;
		}
		if (tank.getTanks() > 1) {
			if (isEmpty && !tooltip.isEmpty()) tooltip.remove(tooltip.size() - 1);
			return true;
		}
		if (isEmpty) for (var i = 0; i < tank.getTanks(); i++)
			CCGLang.of().fluidEntry(FluidStack.EMPTY, tank.getTankCapacity(i)).forGoggles(tooltip);
		return true;
	}
}
