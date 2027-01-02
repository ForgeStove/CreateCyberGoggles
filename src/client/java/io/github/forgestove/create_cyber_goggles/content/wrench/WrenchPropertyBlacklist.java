package io.github.forgestove.create_cyber_goggles.content.wrench;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
public class WrenchPropertyBlacklist extends SimpleJsonResourceReloadListener {
	private static final String DIRECTORY = "wrench_property_blacklist";
	private static final Logger LOGGER = LogUtils.getLogger();
	public WrenchPropertyBlacklist() {
		super(new Gson(), DIRECTORY);
	}
	public static void register(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener(new WrenchPropertyBlacklist());
	}
	@Override
	protected void apply(
		@NonNull Map<ResourceLocation, JsonElement> objects,
		@NonNull ResourceManager resourceManager,
		@NonNull ProfilerFiller profiler
	) {
		Set<String> names = new HashSet<>();
		objects.forEach((id, json) -> {
			if (!json.isJsonArray()) {
				LOGGER.warn("Ignoring wrench property blacklist {}: expected a JSON array of property names", id);
				return;
			}
			for (JsonElement element : json.getAsJsonArray())
				if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) names.add(element.getAsString());
				else LOGGER.warn("Ignoring non-string entry in wrench property blacklist {}: {}", id, element);
		});
		WrenchMenuUtil.setHiddenProperties(names);
		LOGGER.debug("Loaded {} hidden wrench property names from {} file(s)", names.size(), objects.size());
	}
}
