package io.github.forgestove.create_cyber_goggles.foundation.util;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import io.github.forgestove.flexconfig.api.ConfigTranslationKeys;
import io.github.forgestove.flexconfig.foundation.client.TranslationChecker;
import net.createmod.catnip.config.ui.ConfigAnnotations.RequiresRelog;
import net.createmod.catnip.config.ui.ConfigAnnotations.RequiresRestart;
import net.createmod.catnip.lang.FontHelper;
import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.ValueSpec;
import net.minecraftforge.fml.config.ConfigTracker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
public class CatnipConfigLocalization {
	private static final Mods[] CONFIG_MODS = {
		Mods.create, Mods.aeronautics, Mods.simulated, Mods.offroad, Mods.sable, Mods.flywheel, Mods.ponder
	};
	public static void registerSource() {
		for (var mod : CONFIG_MODS)
			if (mod.isLoaded()) TranslationChecker.registerSource("catnip:" + mod.id(), () -> collectKeys(mod.id()));
	}
	public static String optionKey(String modId, List<String> path) {
		if (path == null || path.isEmpty()) return null;
		var name = path.get(path.size() - 1);
		if (path.size() == 1) return ConfigTranslationKeys.option(modId, name);
		return ConfigTranslationKeys.option(modId, String.join(".", path.subList(0, path.size() - 1)), name);
	}
	public static String findGroupPath(ForgeConfigSpec spec, UnmodifiableConfig group) {
		if (group == spec.getValues()) return "";
		var path = new ArrayList<String>();
		return findGroupPath(spec.getValues(), group, path) ? String.join(".", path) : null;
	}
	private static boolean findGroupPath(UnmodifiableConfig current, UnmodifiableConfig target, List<String> path) {
		for (var entry : current.entrySet()) {
			if (!(entry.getValue() instanceof UnmodifiableConfig child)) continue;
			path.add(entry.getKey());
			if (child == target || findGroupPath(child, target, path)) return true;
			path.remove(path.size() - 1);
		}
		return false;
	}
	public static void applyTooltip(
		List<Component> tooltip,
		Component header,
		String text,
		String modId,
		List<String> path,
		Map<String, String> annotations
	) {
		var rebuilt = new ArrayList<Component>();
		rebuilt.add(header);
		for (var line : text.split("\n"))
			rebuilt.addAll(FontHelper.cutTextComponent(Component.literal(line), Palette.ALL_GRAY));
		if (annotations.containsKey(RequiresRelog.TRUE.getName()))
			rebuilt.addAll(FontHelper.cutTextComponent(
				Component.translatable("catnip.ui.value_entry.relog_required"),
				Palette.GRAY_AND_GOLD
			));
		if (annotations.containsKey(RequiresRestart.CLIENT.getName()))
			rebuilt.addAll(FontHelper.cutTextComponent(
				Component.translatable("catnip.ui.value_entry.restart_required"),
				Palette.GRAY_AND_RED
			));
		var fullPath = modId + ":" + String.join(".", path);
		var font = Minecraft.getInstance().font;
		if (font.width(fullPath) > FontHelper.MAX_WIDTH_PER_LINE) {
			var trimPos = 0;
			while (trimPos < fullPath.length() && font.width("..." + fullPath.substring(trimPos)) > FontHelper.MAX_WIDTH_PER_LINE)
				trimPos++;
			fullPath = "..." + fullPath.substring(trimPos);
		}
		rebuilt.add(Component.literal(fullPath).withStyle(ChatFormatting.DARK_GRAY));
		tooltip.clear();
		tooltip.addAll(rebuilt);
	}
	private static Collection<String> collectKeys(String modId) {
		var keys = new LinkedHashSet<String>();
		for (var configSet : ConfigTracker.INSTANCE.configSets().values())
			for (var config : configSet)
				if (config.getModId().equals(modId) && config.getSpec() instanceof ForgeConfigSpec spec)
					collectKeys(spec, spec.getValues(), "", modId, keys);
		return keys;
	}
	private static void collectKeys(ForgeConfigSpec spec, UnmodifiableConfig group, String prefix, String modId, Set<String> keys) {
		if (!prefix.isEmpty()) keys.add(ConfigTranslationKeys.category(modId, prefix));
		for (var entry : group.entrySet()) {
			var value = entry.getValue();
			if (value instanceof UnmodifiableConfig child) {
				collectKeys(spec, child, prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey(), modId, keys);
				continue;
			}
			if (!(value instanceof ConfigValue<?> configValue)) continue;
			var path = configValue.getPath();
			if (String.join(".", path).contains("stressValues")) continue;
			var key = optionKey(modId, path);
			if (key == null) continue;
			keys.add(key);
			keys.add(ConfigTranslationKeys.tooltip(key));
			ValueSpec raw = spec.getSpec().getRaw(path);
			if (raw != null && raw.getComment() != null && raw.getComment().contains("[in ")) keys.add(ConfigTranslationKeys.unit(key));
			try {
				if (configValue.get() instanceof Enum<?> constant) for (var enumConstant : constant.getDeclaringClass().getEnumConstants())
					keys.add(ConfigTranslationKeys.enumValue(modId, enumConstant));
			} catch (RuntimeException ignored) {
			}
		}
	}
}
