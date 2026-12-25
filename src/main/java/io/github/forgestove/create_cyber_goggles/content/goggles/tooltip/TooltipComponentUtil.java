package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent.FluidEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.FluidEntryMarker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.MarkerRegistry;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.MarkerSplit;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
public class TooltipComponentUtil {
	public static @Nullable FluidEntryTooltipComponent peekFluidEntry(@NonNull Component comp) {
		return FluidEntryMarker.INSTANCE.peek(comp);
	}
	public static boolean hasIcon(@NonNull Object key) {
		return key instanceof Component comp && MarkerRegistry.hasIcon(comp);
	}
	public static @Nullable MarkerSplit consumeMarker(@NonNull Component line) {
		return MarkerRegistry.consume(line);
	}
}
