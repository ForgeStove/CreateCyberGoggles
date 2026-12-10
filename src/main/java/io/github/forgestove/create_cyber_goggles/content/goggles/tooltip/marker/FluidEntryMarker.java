package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent.FluidEntryTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
public class FluidEntryMarker implements MarkerKind<FluidEntryTooltipComponent> {
	public static final FluidEntryMarker INSTANCE = new FluidEntryMarker();
	private final Map<Component, FluidEntryTooltipComponent> map = MarkerKind.createMap();
	@Override
	public Map<Component, FluidEntryTooltipComponent> map() {
		return map;
	}
	@Override
	public TooltipComponent adapt(FluidEntryTooltipComponent data, int indent) {
		return new FluidEntryTooltipComponent(data.fluid(), indent, data.capacityMb(), 0, data.label());
	}
	public @Nullable FluidEntryTooltipComponent peek(@NotNull Component component) {
		MarkerResult<FluidEntryTooltipComponent> result = MarkerTraversal.find(this, component, false);
		if (result == null) return null;
		FluidEntryTooltipComponent data = result.data();
		return new FluidEntryTooltipComponent(data.fluid(), result.indent(), data.capacityMb(), 0, data.label());
	}
}
