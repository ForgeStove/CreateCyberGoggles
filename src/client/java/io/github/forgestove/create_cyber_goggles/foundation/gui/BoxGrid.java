package io.github.forgestove.create_cyber_goggles.foundation.gui;
import net.minecraft.client.gui.GuiGraphics;
public class BoxGrid {
	public static final int MAX_COLUMNS = 3;
	public static final int CELL_X = 12;
	public static final int CELL_Y = 5;
	public static final int CELL_STEP = 17;
	private static final int MAX_ROWS = 3;
	private static final int PANEL_WIDTH = 74;
	private static final int PANEL_HEIGHT = 66;
	public static int width(int columns) {
		return PANEL_WIDTH - (MAX_COLUMNS - columns) * CELL_STEP;
	}
	public static int height(int rows) {
		return PANEL_HEIGHT - (MAX_ROWS - rows) * CELL_STEP;
	}
	public static void render(GuiGraphics gui, int x, int y, int columns, int rows) {
		CCGGuiTextures.BOX.render(gui, x, y, width(columns), height(rows));
	}
}
