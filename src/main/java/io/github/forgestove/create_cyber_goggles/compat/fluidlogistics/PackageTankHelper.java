package io.github.forgestove.create_cyber_goggles.compat.fluidlogistics;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.registries.ForgeRegistries;
public class PackageTankHelper {
	private static final ResourceLocation CFL_COMPRESSED_TANK_ID = Mods.fluidlogistics.rl("compressed_storage_tank");
	public static int getCFLTankAmount(ItemStack stack) {
		if (!isCFLCompressedTank(stack)) return 0;
		IFluidHandlerItem handler = stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).resolve().orElse(null);
		if (handler == null) return 0;
		FluidStack fluid = handler.getFluidInTank(0);
		return fluid.isEmpty() ? 0 : fluid.getAmount();
	}
	public static boolean isCFLCompressedTank(ItemStack stack) {
		if (stack.isEmpty()) return false;
		return CFL_COMPRESSED_TANK_ID.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
	}
}
