package io.github.forgestove.create_cyber_goggles.core.gui;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
public class ContainerRenderer extends AbstractItemGridRenderer {
	private static final int COLUMNS = 9;
	private static boolean isVanilla27Container(ItemStack stack) {
		var item = stack.getItem();
		if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) return true;
		return item == Items.CHEST || item == Items.TRAPPED_CHEST || item == Items.BARREL || item == Items.CHEST_MINECART;
	}
	private static boolean isVanilla9Container(ItemStack stack) {
		var item = stack.getItem();
		return item == Items.DISPENSER || item == Items.DROPPER || item == Items.HOPPER;
	}
	@Override
	public boolean supports(ItemStack stack) {
		if (!CCG.config.tooltip.container) return false;
		var container = stack.getComponents().get(DataComponents.CONTAINER);
		if (container == null) return false;
		return container.nonEmptyItems().iterator().hasNext();
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		var container = stack.getComponents().get(DataComponents.CONTAINER);
		if (container == null) return null;
		var allItems = container.nonEmptyItemCopyStream().toList();
		var storedSlots = allItems.size();
		if (storedSlots == 0) return null;
		var slots = isVanilla27Container(stack) ? 27 : storedSlots;
		List<ItemStack> items = new ArrayList<>();
		for (var i = 0; i < slots; i++) items.add(i < storedSlots ? allItems.get(i) : ItemStack.EMPTY);
		var columns = Math.min(slots, COLUMNS);
		if (isVanilla9Container(stack)) columns = 3;
		return new OverlayData(items, columns);
	}
}
