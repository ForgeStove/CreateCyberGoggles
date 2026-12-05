package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
@AutoTooltipRenderer
public class ToolboxRenderer extends AbstractItemGridRenderer {
	@Override
	public boolean supports(ItemStack stack) {
		return CCG.config.tooltip.toolbox && AllItemTags.TOOLBOXES.matches(stack);
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		CompoundTag tag = stack.getTagElement("Inventory");
		if (tag == null || !tag.contains("Items", Tag.TAG_LIST)) return null;
		var itemsTag = tag.getList("Items", Tag.TAG_COMPOUND);
		var compartmentsTag = tag.getList("Compartments", Tag.TAG_COMPOUND);
		var compartments = 8;
		int stacksPerCompartment = ToolboxInventory.STACKS_PER_COMPARTMENT;
		List<ItemStack> slots = new ArrayList<>(Collections.nCopies(compartments * stacksPerCompartment, ItemStack.EMPTY));
		for (var i = 0; i < itemsTag.size(); i++) {
			CompoundTag itemTag = itemsTag.getCompound(i);
			if (!itemTag.contains("Slot", Tag.TAG_ANY_NUMERIC)) continue;
			int slotIndex = itemTag.getInt("Slot");
			if (slotIndex < 0 || slotIndex >= slots.size()) continue;
			slots.set(slotIndex, ItemStack.of(itemTag));
		}
		List<ItemStack> items = new ArrayList<>();
		Set<Integer> zeroCountSlots = new HashSet<>();
		for (var compartment = 0; compartment < compartments; compartment++) {
			int baseIndex = compartment * stacksPerCompartment;
			ItemStack consolidated = ItemStack.EMPTY;
			var totalCount = 0;
			for (var offset = 0; offset < stacksPerCompartment; offset++) {
				int slotIndex = baseIndex + offset;
				if (slotIndex >= slots.size()) break;
				ItemStack slot = slots.get(slotIndex);
				if (slot.isEmpty()) continue;
				if (consolidated.isEmpty()) {
					consolidated = slot.copyWithCount(1);
					totalCount = slot.getCount();
				} else if (ItemStack.isSameItemSameTags(consolidated, slot)) totalCount += slot.getCount();
			}
			if (consolidated.isEmpty()) {
				ItemStack filter = compartment < compartmentsTag.size()
					? ItemStack.of(compartmentsTag.getCompound(compartment))
					: ItemStack.EMPTY;
				if (filter.isEmpty()) {
					items.add(ItemStack.EMPTY);
					continue;
				}
				items.add(filter.copyWithCount(1));
				zeroCountSlots.add(items.size() - 1);
				continue;
			}
			items.add(consolidated.copyWithCount(totalCount));
		}
		if (items.stream().allMatch(ItemStack::isEmpty)) return null;
		return new OverlayData(items, 4, zeroCountSlots);
	}
}
