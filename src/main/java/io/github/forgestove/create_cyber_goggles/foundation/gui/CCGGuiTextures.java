package io.github.forgestove.create_cyber_goggles.foundation.gui;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
public enum CCGGuiTextures {
	HEADER("replenish/header", 256, 36),
	BODY("replenish/body", 256, 20),
	FOOTER("replenish/footer", 256, 48),
	ADDRESS("replenish/address", 256, 18),
	BLUEPRINT("replenish/blueprint", 24, 24),
	BOX("replenish/box", 162, 49);
	private final ResourceLocation texture;
	private final int width;
	private final int height;
	CCGGuiTextures(String name, int width, int height) {
		texture = Mods.ccg.rl("textures/gui/sprites/" + name + ".png");
		this.width = width;
		this.height = height;
	}
	public void render(@NotNull GuiGraphics gui, int x, int y) {
		render(gui, x, y, width, height);
	}
	public int width() {
		return width;
	}
	public int height() {
		return height;
	}
	public void render(@NotNull GuiGraphics gui, int x, int y, int width, int height) {
		if (width <= 0 || height <= 0) return;
		switch (this) {
			case BODY -> gui.blitRepeating(texture, x, y, width, height, 0, 0, this.width, this.height, this.width, this.height);
			case BOX -> nineSlice(gui, x, y, width, height, 0, 21, 0, 11);
			case BLUEPRINT -> nineSlice(gui, x, y, width, height, 8, 8, 8, 8);
			default -> stretch(gui, x, y, width, height, 0, 0, this.width, this.height);
		}
	}
	private void stretch(GuiGraphics gui, int x, int y, int width, int height, int u, int v, int uWidth, int vHeight) {
		if (width <= 0 || height <= 0 || uWidth <= 0 || vHeight <= 0) return;
		gui.blit(texture, x, y, width, height, u, v, uWidth, vHeight, this.width, this.height);
	}
	private void nineSlice(GuiGraphics gui, int x, int y, int width, int height, int left, int top, int right, int bottom) {
		left = Math.min(left, width / 2);
		right = Math.min(right, width / 2);
		top = Math.min(top, height / 2);
		bottom = Math.min(bottom, height / 2);
		if (width == this.width && height == this.height) {
			stretch(gui, x, y, width, height, 0, 0, this.width, this.height);
			return;
		}
		int midWidth = width - left - right;
		int midHeight = height - top - bottom;
		int srcMidWidth = this.width - left - right;
		int srcMidHeight = this.height - top - bottom;
		stretch(gui, x, y, left, top, 0, 0, left, top);
		stretch(gui, x + width - right, y, right, top, this.width - right, 0, right, top);
		stretch(gui, x, y + height - bottom, left, bottom, 0, this.height - bottom, left, bottom);
		stretch(gui, x + width - right, y + height - bottom, right, bottom, this.width - right, this.height - bottom, right, bottom);
		stretch(gui, x + left, y, midWidth, top, left, 0, srcMidWidth, top);
		stretch(gui, x + left, y + height - bottom, midWidth, bottom, left, this.height - bottom, srcMidWidth, bottom);
		stretch(gui, x, y + top, left, midHeight, 0, top, left, srcMidHeight);
		stretch(gui, x + width - right, y + top, right, midHeight, this.width - right, top, right, srcMidHeight);
		stretch(gui, x + left, y + top, midWidth, midHeight, left, top, srcMidWidth, srcMidHeight);
	}
}
