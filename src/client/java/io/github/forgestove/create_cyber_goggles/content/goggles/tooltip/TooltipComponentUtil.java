package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import com.mojang.datafixers.util.Either;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent.FluidEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.FluidEntryMarker;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.MarkerRegistry;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker.MarkerSplit;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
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
	public static void splitMarkers(@NonNull List<Either<FormattedText, TooltipComponent>> elements) {
		var font = ClientUtil.mc.font;
		var sharedBarWidth = 0;
		for (Either<FormattedText, TooltipComponent> element : elements)
			if (element.left().orElse(null) instanceof Component comp && peekFluidEntry(comp) instanceof FluidEntryTooltipComponent fluid)
				sharedBarWidth = Math.max(sharedBarWidth, fluid.preferredBarWidth(font));
		for (var i = 0; i < elements.size(); ) {
			if (!(elements.get(i).left().orElse(null) instanceof Component comp)) {
				i++;
				continue;
			}
			MarkerSplit split = consumeMarker(comp);
			if (split == null) {
				i++;
				continue;
			}
			TooltipComponent data = split.data();
			if (data instanceof FluidEntryTooltipComponent fluid) data = fluid.withSharedBarWidth(sharedBarWidth);
			if (split.remaining() != null) {
				elements.set(i, Either.left(split.remaining()));
				elements.add(i + 1, Either.right(data));
			} else elements.set(i, Either.right(data));
			i++;
		}
	}
}
