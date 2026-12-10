package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidListTooltipComponent.FluidListTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.Map;
public class FluidListMarker implements MarkerKind<FluidListTooltipComponent> {
	public static final FluidListMarker INSTANCE = new FluidListMarker();
	private final Map<Component, FluidListTooltipComponent> map = MarkerKind.createMap();
	@Override
	public Map<Component, FluidListTooltipComponent> map() {
		return map;
	}
	@Override
	public TooltipComponent adapt(FluidListTooltipComponent data, int indent) {
		return new FluidListTooltipComponent(data.fluids(), indent, data.maxColumns());
	}
}
