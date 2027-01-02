package io.github.forgestove.create_cyber_goggles.impl.tooltip.renderer;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.EnderChestTooltipUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.List;
@AutoTooltipRenderer
public class EnderChestRenderer extends AbstractItemGridRenderer {
	@Override
	public boolean supports(ItemStack stack) {
		return CCGClient.config.tooltip.enderChest && stack.is(Items.ENDER_CHEST);
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		List<ItemStack> items = EnderChestTooltipUtil.cachedItems;
		for (ItemStack item : items) {
			if (item.isEmpty()) continue;
			return new OverlayData(items, 9);
		}
		return null;
	}
}
