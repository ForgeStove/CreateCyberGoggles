package io.github.forgestove.create_cyber_goggles.foundation.util;
import net.minecraft.world.item.ItemStack;

import java.util.List;
public interface ScrollableIndex extends Index {
	/** 当前可切换的物品顺序 */
	List<ItemStack> ccg$getScrollItems();
	default ItemStack ccg$getSelectedItem() {
		List<ItemStack> items = ccg$getScrollItems();
		if (items.isEmpty()) return ItemStack.EMPTY;
		return items.get(ScrollIndex.update(this, items.size()));
	}
}
