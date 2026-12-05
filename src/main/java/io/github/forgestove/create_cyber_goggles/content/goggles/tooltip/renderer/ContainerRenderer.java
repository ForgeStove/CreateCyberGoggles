package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
@AutoTooltipRenderer
public class ContainerRenderer extends AbstractItemGridRenderer {
	private static final int COLUMNS = 9;
	private static boolean isVanilla27Container(ItemStack stack) {
		Item item = stack.getItem();
		if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) return true;
		return item == Items.CHEST || item == Items.TRAPPED_CHEST || item == Items.BARREL || item == Items.CHEST_MINECART;
	}
	private static boolean isVanilla9Container(ItemStack stack) {
		Item item = stack.getItem();
		return item == Items.DISPENSER || item == Items.DROPPER || item == Items.HOPPER;
	}
	private static @Nullable NonNullList<ItemStack> loadContents(ItemStack stack) {
		CompoundTag tag = BlockItem.getBlockEntityData(stack);
		if (tag == null || !tag.contains("Items", Tag.TAG_LIST)) return null;
		NonNullList<ItemStack> contents = NonNullList.withSize(27, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(tag, contents);
		return contents;
	}
	@Override
	public boolean supports(ItemStack stack) {
		if (!CCG.config.tooltip.container) return false;
		NonNullList<ItemStack> contents = loadContents(stack);
		if (contents == null) return false;
		for (ItemStack content : contents) if (!content.isEmpty()) return true;
		return false;
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		NonNullList<ItemStack> contents = loadContents(stack);
		if (contents == null) return null;
		int slots = isVanilla27Container(stack) ? 27 : contents.size();
		List<ItemStack> items = new ArrayList<>(slots);
		for (var i = 0; i < slots; i++) items.add(i < contents.size() ? contents.get(i) : ItemStack.EMPTY);
		int columns = Math.min(slots, COLUMNS);
		if (isVanilla9Container(stack)) columns = 3;
		return new OverlayData(items, columns);
	}
}
