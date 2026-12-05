package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import com.simibubi.create.AllItems;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
@AutoTooltipRenderer
public class ListFilterRenderer extends AbstractItemGridRenderer {
	public static ItemStackHandler getFilterItemHandler(ItemStack stack) {
		var inventory = new ItemStackHandler(18);
		CompoundTag tag = stack.getTagElement("Items");
		if (tag != null) inventory.deserializeNBT(tag);
		return inventory;
	}
	@Override
	public boolean supports(ItemStack stack) {
		return CCG.config.tooltip.listFilter && AllItems.FILTER.isIn(stack);
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		ItemStackHandler handler = getFilterItemHandler(stack);
		List<ItemStack> stacks = new ArrayList<>(handler.getSlots());
		var allEmpty = true;
		for (var i = 0; i < handler.getSlots(); i++) {
			ItemStack content = handler.getStackInSlot(i);
			stacks.add(content);
			if (!content.isEmpty()) allEmpty = false;
		}
		return allEmpty ? null : new OverlayData(stacks, 9);
	}
}
