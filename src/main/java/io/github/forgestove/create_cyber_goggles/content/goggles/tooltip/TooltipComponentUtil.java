package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent.FluidEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.FluidEntryMarker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.MarkerRegistry;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.MarkerSplit;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
public class TooltipComponentUtil {
	public static @Nullable FluidEntryTooltipComponent peekFluidEntry(@NotNull Component comp) {
		return FluidEntryMarker.INSTANCE.peek(comp);
	}
	public static boolean hasIcon(@NotNull Object key) {
		return key instanceof Component comp && MarkerRegistry.hasIcon(comp);
	}
	public static @Nullable MarkerSplit consumeMarker(@NotNull Component line) {
		return MarkerRegistry.consume(line);
	}
}
