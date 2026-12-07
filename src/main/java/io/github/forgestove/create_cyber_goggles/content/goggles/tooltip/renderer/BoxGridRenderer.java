package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import io.github.forgestove.create_cyber_goggles.foundation.gui.CCGGuiTextures;
import io.github.forgestove.create_cyber_goggles.foundation.gui.SlicedPanel;
import net.minecraft.client.gui.GuiGraphics;
public abstract class BoxGridRenderer extends AbstractItemGridRenderer {
	protected static final int COLUMNS = 3;
	@Override
	protected GridLayout gridLayout(int columns, int rows) {
		SlicedPanel panel = CCGGuiTextures.BOX.panel();
		return new GridLayout(
			panel.width(columns),
			panel.height(rows),
			columns,
			rows,
			panel.itemX(),
			panel.itemY(),
			panel.cell().step(),
			false
		);
	}
	@Override
	protected void renderPanelBackground(GuiGraphics gui, GridLayout layout, float r, float g, float b) {
		CCGGuiTextures.BOX.panel().render(gui, layout.columns(), layout.rows());
	}
}
