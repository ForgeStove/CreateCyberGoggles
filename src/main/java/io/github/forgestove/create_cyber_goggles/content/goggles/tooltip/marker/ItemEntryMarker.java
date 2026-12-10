package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemEntryTooltipComponent.ItemEntryTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.Map;
public class ItemEntryMarker implements MarkerKind<ItemEntryTooltipComponent> {
	public static final ItemEntryMarker INSTANCE = new ItemEntryMarker();
	private final Map<Component, ItemEntryTooltipComponent> map = MarkerKind.createMap();
	@Override
	public Map<Component, ItemEntryTooltipComponent> map() {
		return map;
	}
	@Override
	public TooltipComponent adapt(ItemEntryTooltipComponent data, int indent) {
		return new ItemEntryTooltipComponent(data.stack(), indent, data.label());
	}
}
