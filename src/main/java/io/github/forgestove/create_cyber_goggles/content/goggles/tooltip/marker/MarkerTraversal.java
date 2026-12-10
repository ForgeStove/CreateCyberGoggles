package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
class MarkerTraversal {
	static <T extends TooltipComponent> @Nullable MarkerResult<T> find(
		@NotNull MarkerKind<T> kind,
		@NotNull Component component,
		boolean consume
	) {
		return find(component, kind.map(), 0, consume);
	}
	static <T extends TooltipComponent> @Nullable MarkerSplit consume(@NotNull MarkerKind<T> kind, @NotNull Component line) {
		MarkerResult<T> result = find(kind, line, true);
		return result == null ? null : buildSplit(line, kind.adapt(result.data(), result.indent()), result.marker());
	}
	static <T> boolean contains(@NotNull Component component, @NotNull Map<Component, T> map) {
		if (map.containsKey(component)) return true;
		for (Component sibling : component.getSiblings())
			if (contains(sibling, map)) return true;
		return false;
	}
	private static <T> @Nullable MarkerResult<T> find(
		@NotNull Component component,
		@NotNull Map<Component, T> map,
		int indent,
		boolean consume
	) {
		T data = consume ? map.remove(component) : map.get(component);
		if (data != null) return new MarkerResult<>(data, indent, component);
		int runningIndent = indent + spacesOnlyCount(component);
		for (Component sibling : component.getSiblings()) {
			MarkerResult<T> result = find(sibling, map, runningIndent, consume);
			if (result != null) return result;
			runningIndent += spacesOnlyCount(sibling);
		}
		return null;
	}
	private static int spacesOnlyCount(@NotNull Component component) {
		String text = component.getString();
		if (text.isEmpty()) return 0;
		for (var i = 0; i < text.length(); i++)
			if (text.charAt(i) != ' ') return 0;
		return text.length();
	}
	private static @NotNull MarkerSplit buildSplit(@NotNull Component line, @NotNull TooltipComponent data, @NotNull Component marker) {
		Component remaining = stripMarker(line, marker);
		if (remaining != null && remaining.getString().isBlank()) remaining = null;
		return new MarkerSplit(data, remaining);
	}
	private static @Nullable Component stripMarker(@NotNull Component line, @NotNull Component marker) {
		if (line == marker) return null;
		List<Component> siblings = line.getSiblings();
		if (siblings.isEmpty()) return line;
		var indexes = new ArrayList<Integer>();
		for (var i = 0; i < siblings.size(); i++)
			if (siblings.get(i) == marker) indexes.add(i);
		if (indexes.isEmpty()) return line;
		MutableComponent copied = line.copy();
		List<Component> list = copied.getSiblings();
		for (int i = indexes.size() - 1; i >= 0; i--)
			list.remove((int) indexes.get(i));
		return copied;
	}
}
