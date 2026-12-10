package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import com.google.common.cache.CacheBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;
public interface MarkerKind<T extends TooltipComponent> {
	Map<Component, T> map();
	TooltipComponent adapt(T data, int indent);
	default boolean icon() {
		return true;
	}
	default void put(@NotNull Component marker, @NotNull T data) {
		map().put(marker, data);
	}
	static <T> @NotNull ConcurrentMap<Component, T> createMap() {
		return CacheBuilder.newBuilder().weakKeys().<Component, T>build().asMap();
	}
}
