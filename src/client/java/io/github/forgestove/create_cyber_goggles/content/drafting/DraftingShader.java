package io.github.forgestove.create_cyber_goggles.content.drafting;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
public enum DraftingShader {
	VIEW("drafting_view"),
	UPSCALE("drafting_upscale");
	private final ResourceLocation id;
	private @Nullable ShaderInstance instance;
	DraftingShader(String path) {
		id = Mods.ccg.rl(path);
	}
	public static void register(RegisterShadersEvent event) {
		for (var shader : values())
			try {
				event.registerShader(
					new ShaderInstance(event.getResourceProvider(), shader.id, DefaultVertexFormat.POSITION),
					loaded -> shader.instance = loaded
				);
			} catch (IOException e) {
				throw new UncheckedIOException("Failed to load shader " + shader.id, e);
			}
	}
	public @Nullable ShaderInstance get() {
		return instance;
	}
}
