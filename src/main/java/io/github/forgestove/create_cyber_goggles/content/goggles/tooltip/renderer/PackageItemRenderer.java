package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import com.simibubi.create.content.logistics.box.PackageItem;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
@AutoTooltipRenderer
public class PackageItemRenderer extends AbstractItemGridRenderer {
	@Override
	public boolean supports(ItemStack stack) {
		if (!CCG.config.tooltip.packageItem || !(stack.getItem() instanceof PackageItem)) return false;
		CompoundTag contents = stack.getTagElement("Items");
		return contents != null && !contents.isEmpty();
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		ItemStackHandler contents = PackageItem.getContents(stack);
		List<ItemStack> items = new ArrayList<>();
		for (var i = 0; i < contents.getSlots(); i++) {
			ItemStack itemstack = contents.getStackInSlot(i);
			if (itemstack.isEmpty()) continue;
			items.add(itemstack);
		}
		return items.isEmpty() ? null : new OverlayData(items, 3);
	}
}
