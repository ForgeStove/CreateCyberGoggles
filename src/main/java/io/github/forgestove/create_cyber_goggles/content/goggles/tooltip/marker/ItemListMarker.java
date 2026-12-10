package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemListTooltipComponent.ItemListTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.Map;
public class ItemListMarker implements MarkerKind<ItemListTooltipComponent> {
	public static final ItemListMarker INSTANCE = new ItemListMarker();
	private final Map<Component, ItemListTooltipComponent> map = MarkerKind.createMap();
	@Override
	public Map<Component, ItemListTooltipComponent> map() {
		return map;
	}
	@Override
	public TooltipComponent adapt(ItemListTooltipComponent data, int indent) {
		return new ItemListTooltipComponent(data.items(), indent, data.maxColumns(), data.box());
	}
}
