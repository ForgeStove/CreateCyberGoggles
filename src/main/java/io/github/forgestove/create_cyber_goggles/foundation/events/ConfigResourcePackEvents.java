package io.github.forgestove.create_cyber_goggles.foundation.events;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.resource.PathPackResources;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
public class ConfigResourcePackEvents {
	public static void register(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
		IModFileInfo modFileInfo = ModList.get().getModFileById(CCG.ID);
		if (modFileInfo == null) return;
		IModFile modFile = modFileInfo.getFile();
		event.addRepositorySource(consumer -> {
			Pack pack = Pack.readMetaAndCreate(
				"config_i18n",
				Component.literal("Config I18n"),
				true,
				id -> createResources(modFile),
				PackType.CLIENT_RESOURCES,
				Position.BOTTOM,
				PackSource.BUILT_IN
			);
			if (pack != null) consumer.accept(pack);
		});
	}
	private static PathPackResources createResources(IModFile modFile) {
		return new PathPackResources("config_i18n", true, modFile.getFilePath()) {
			@Override
			protected @NotNull Path resolve(@NotNull String @NotNull ... paths) {
				var full = new String[paths.length + 2];
				full[0] = "resourcepacks";
				full[1] = "config_i18n";
				System.arraycopy(paths, 0, full, 2, paths.length);
				return modFile.findResource(full);
			}
		};
	}
}
