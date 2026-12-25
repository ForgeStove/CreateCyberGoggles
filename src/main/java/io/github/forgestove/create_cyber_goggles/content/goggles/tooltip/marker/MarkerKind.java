package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import com.google.common.cache.CacheBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;
public interface MarkerKind<T extends TooltipComponent> {
	Map<Component, T> map();
	TooltipComponent adapt(T data, int indent);
	default boolean icon() {
		return true;
	}
	static <T> @NonNull ConcurrentMap<Component, T> createMap() {
		return CacheBuilder.newBuilder().weakKeys().<Component, T>build().asMap();
	}
	default void put(@NonNull Component marker, @NonNull T data) {
		map().put(marker, data);
	}
}
