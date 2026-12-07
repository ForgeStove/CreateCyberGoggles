package io.github.forgestove.create_cyber_goggles.foundation.gui;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
public enum CCGGuiTextures {
	HEADER,
	BODY,
	FOOTER,
	ADDRESS,
	BLUEPRINT,
	BOX,
	SEND_BOX;
	public final ResourceLocation sprite;
	CCGGuiTextures() {
		sprite = Mods.ccg.rl(name().toLowerCase(Locale.ROOT));
	}
	public @NotNull SlicedPanel panel() {
		SlicedPanel panel = SlicedPanel.of(sprite);
		if (panel == null) throw new IllegalStateException("Missing panel metadata for " + sprite);
		return panel;
	}
	public void render(@NotNull GuiGraphics gui, int x, int y) {
		gui.blitSprite(sprite, x, y, width(), height());
	}
	public int width() {
		return getContents().width();
	}
	public int height() {
		return getContents().height();
	}
	private @NotNull SpriteContents getContents() {
		return ClientUtil.mc.getGuiSprites().getSprite(sprite).contents();
	}
	public void render(@NotNull GuiGraphics gui, int x, int y, int width, int height) {
		if (width <= 0 || height <= 0) return;
		gui.blitSprite(sprite, x, y, width, height);
	}
}
