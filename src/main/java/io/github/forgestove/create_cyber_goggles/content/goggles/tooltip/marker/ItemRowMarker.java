package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemRowTooltipComponent.ItemRowTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.Map;
public class ItemRowMarker implements MarkerKind<ItemRowTooltipComponent> {
	public static final ItemRowMarker INSTANCE = new ItemRowMarker();
	private final Map<Component, ItemRowTooltipComponent> map = MarkerKind.createMap();
	@Override
	public Map<Component, ItemRowTooltipComponent> map() {
		return map;
	}
	@Override
	public TooltipComponent adapt(ItemRowTooltipComponent data, int indent) {
		return new ItemRowTooltipComponent(data.stack(), indent, data.left(), data.right());
	}
}
