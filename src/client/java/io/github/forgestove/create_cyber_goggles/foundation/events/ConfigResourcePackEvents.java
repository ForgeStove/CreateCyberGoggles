package io.github.forgestove.create_cyber_goggles.foundation.events;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;
public class ConfigResourcePackEvents {
	public static void register(AddPackFindersEvent event) {
		event.addPackFinders(
			Mods.ccg.rl("resourcepacks/config_i18n"),
			PackType.CLIENT_RESOURCES,
			Component.literal("Config I18n"),
			PackSource.BUILT_IN,
			true,
			Position.BOTTOM
		);
	}
}
