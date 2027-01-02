package io.github.forgestove.create_cyber_goggles.content.wrench;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Set;
public class WrenchMenuUtil {
	private static volatile Set<String> hiddenProperties = Set.of();
	public static boolean isHidden(Property<?> property) {
		return hiddenProperties.contains(property.getName());
	}
	static void setHiddenProperties(Set<String> names) {
		hiddenProperties = Set.copyOf(names);
	}
}
