package io.github.forgestove.create_cyber_goggles.impl.tooltip.renderer;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.box.PackageItem;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import io.github.forgestove.create_cyber_goggles.compat.fluidlogistics.PackageTankHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
@AutoTooltipRenderer
public class PackageItemRenderer extends BoxGridRenderer {
	@Override
	public boolean supports(ItemStack stack) {
		return CCGClient.config.tooltip.packageItem && stack.getItem() instanceof PackageItem && stack.has(AllDataComponents.PACKAGE_CONTENTS);
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		ItemStackHandler contents = PackageItem.getContents(stack);
		List<ItemStack> items = new ArrayList<>();
		for (var i = 0; i < contents.getSlots(); i++) {
			ItemStack itemstack = contents.getStackInSlot(i);
			if (itemstack.isEmpty()) continue;
			int amount = PackageTankHelper.getCFLTankAmount(itemstack);
			items.add(amount > 0 ? itemstack.copyWithCount(amount) : itemstack);
		}
		return items.isEmpty() ? null : new OverlayData(items, MAX_COLUMNS);
	}
}
