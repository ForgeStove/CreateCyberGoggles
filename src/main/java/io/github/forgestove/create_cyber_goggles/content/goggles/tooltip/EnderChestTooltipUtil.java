package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class EnderChestTooltipUtil {
	public static volatile List<ItemStack> cachedItems = Collections.emptyList();
	public static void capture(@NotNull PlayerEnderChestContainer container) {
		var items = new ArrayList<ItemStack>(container.getContainerSize());
		for (var i = 0; i < container.getContainerSize(); i++) items.add(container.getItem(i));
		cachedItems = Collections.unmodifiableList(items);
	}
	public static void clear(LoggingOut ignoredEvent) {
		cachedItems = Collections.emptyList();
	}
}
