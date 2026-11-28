package io.github.forgestove.create_cyber_goggles.content.drafting;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
public class DraftingShaders {
	private static @Nullable ShaderInstance draftingView;
	private static @Nullable ShaderInstance draftingUpscale;
	@Nullable
	public static ShaderInstance draftingView() {
		return draftingView;
	}
	@Nullable
	public static ShaderInstance draftingUpscale() {
		return draftingUpscale;
	}
	public static void register(RegisterShadersEvent event) {
		try {
			event.registerShader(
				new ShaderInstance(event.getResourceProvider(), Mods.ccg.rl("drafting_view"), DefaultVertexFormat.POSITION),
				loaded -> draftingView = loaded
			);
			event.registerShader(
				new ShaderInstance(event.getResourceProvider(), Mods.ccg.rl("drafting_upscale"), DefaultVertexFormat.POSITION),
				loaded -> draftingUpscale = loaded
			);
		} catch (IOException e) {
			throw new RuntimeException("Failed to register CreateCyberGoggles drafting-view shaders", e);
		}
	}
}
