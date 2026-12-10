package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
public class MarkerRegistry {
	private static final List<MarkerKind<?>> KINDS = new ArrayList<>();
	static {
		register(SchematicPreviewMarker.INSTANCE);
		register(ItemEntryMarker.INSTANCE);
		register(ItemRowMarker.INSTANCE);
		register(ItemListMarker.INSTANCE);
		register(FluidEntryMarker.INSTANCE);
		register(FluidListMarker.INSTANCE);
	}
	private static <T extends TooltipComponent> void register(MarkerKind<T> kind) {
		KINDS.add(kind);
	}
	public static @Nullable MarkerSplit consume(@NotNull Component line) {
		for (MarkerKind<?> kind : KINDS) {
			MarkerSplit split = MarkerTraversal.consume(kind, line);
			if (split != null) return split;
		}
		return null;
	}
	public static boolean hasIcon(@NotNull Component component) {
		for (MarkerKind<?> kind : KINDS)
			if (kind.icon() && MarkerTraversal.contains(component, kind.map())) return true;
		return false;
	}
}
