package io.github.forgestove.create_cyber_goggles.foundation.util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

import java.util.List;
public class ItemListUtil {
	public static boolean matches(ItemStack stack, List<String> entries) {
		if (entries.isEmpty()) return false;
		ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
		for (String entry : entries) {
			String value = entry.trim();
			if (value.isEmpty()) continue;
			if (value.startsWith("#")) {
				ResourceLocation tag = ResourceLocation.tryParse(value.substring(1));
				if (tag != null && stack.is(TagKey.create(Registries.ITEM, tag))) return true;
				continue;
			}
			if (value.indexOf(':') < 0) value = "minecraft:" + value;
			if (key.toString().equals(value)) return true;
		}
		return false;
	}
}
