package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import io.github.forgestove.create_cyber_goggles.foundation.gui.BoxGrid;
import io.github.forgestove.create_cyber_goggles.foundation.gui.CCGGuiTextures;
import net.minecraft.client.gui.GuiGraphics;
public abstract class BoxGridRenderer extends AbstractItemGridRenderer {
	protected static final int MAX_COLUMNS = BoxGrid.MAX_COLUMNS;
	@Override
	protected GridLayout gridLayout(int columns, int rows) {
		return new GridLayout(
			BoxGrid.width(columns),
			BoxGrid.height(rows),
			BoxGrid.CELL_X,
			BoxGrid.CELL_Y,
			BoxGrid.CELL_STEP,
			false
		);
	}
	@Override
	protected void renderPanelBackground(GuiGraphics gui, int width, int height, float r, float g, float b) {
		CCGGuiTextures.BOX.render(gui, 0, 0, width, height);
	}
}
