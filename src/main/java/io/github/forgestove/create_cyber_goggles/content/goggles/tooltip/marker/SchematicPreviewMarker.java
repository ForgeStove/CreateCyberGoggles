package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientSchematicPreviewTooltipComponent.SchematicPreviewTooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.Map;
public class SchematicPreviewMarker implements MarkerKind<SchematicPreviewTooltip> {
	public static final SchematicPreviewMarker INSTANCE = new SchematicPreviewMarker();
	private final Map<Component, SchematicPreviewTooltip> map = MarkerKind.createMap();
	@Override
	public Map<Component, SchematicPreviewTooltip> map() {
		return map;
	}
	@Override
	public TooltipComponent adapt(SchematicPreviewTooltip data, int indent) {
		return data;
	}
	@Override
	public boolean icon() {
		return false;
	}
}
