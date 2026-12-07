package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import io.github.forgestove.create_cyber_goggles.foundation.gui.CCGGuiTextures;
import net.minecraft.client.gui.GuiGraphics;
public abstract class BoxGridRenderer extends AbstractItemGridRenderer {
	protected static final int COLUMNS = 3;
	private static final int MAX_ROWS = 3;
	private static final int PANEL_WIDTH = 74;
	private static final int PANEL_HEIGHT = 66;
	private static final int CELL_X = 12;
	private static final int CELL_Y = 5;
	private static final int CELL_STEP = 17;
	@Override
	protected GridLayout gridLayout(int columns, int rows) {
		return new GridLayout(
			PANEL_WIDTH - (COLUMNS - columns) * CELL_STEP,
			PANEL_HEIGHT - (MAX_ROWS - rows) * CELL_STEP,
			CELL_X,
			CELL_Y,
			CELL_STEP,
			false
		);
	}
	@Override
	protected void renderPanelBackground(GuiGraphics gui, int width, int height, float r, float g, float b) {
		CCGGuiTextures.BOX.render(gui, 0, 0, width, height);
	}
}
