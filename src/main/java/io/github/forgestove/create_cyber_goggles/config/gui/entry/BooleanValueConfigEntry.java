package io.github.forgestove.create_cyber_goggles.config.gui.entry;
import io.github.forgestove.create_cyber_goggles.config.gui.ConfigCategoryTab;
import io.github.forgestove.create_cyber_goggles.config.tree.ValueConfigNode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.CommonComponents;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
public class BooleanValueConfigEntry<C> extends ValueConfigEntry<C, Boolean, Boolean> {
	private final CycleButton<Boolean> valueButton;
	public BooleanValueConfigEntry(ConfigCategoryTab<C> tab, ValueConfigNode<C, Boolean, Boolean> valueNode) {
		super(tab, valueNode);
		valueButton = CycleButton.booleanBuilder(
				CommonComponents.GUI_YES.copy().withStyle(ChatFormatting.GREEN),
				CommonComponents.GUI_NO.copy().withStyle(ChatFormatting.RED)
			)
			.withInitialValue(getValue())
			.displayOnlyValue()
			.create(0, 0, 160, 20, valueNode.getTitle(), (b, value) -> setValue(value));
		children.add(valueButton);
	}
	@Override
	public void refresh() {
		super.refresh();
		var value = getValue();
		if (!Objects.equals(valueButton.getValue(), value)) valueButton.setValue(value);
	}
	@Override
	public void render(
		@NotNull GuiGraphics guiGraphics,
		int index,
		int y,
		int x,
		int entryWidth,
		int entryHeight,
		int mouseX,
		int mouseY,
		boolean hovered,
		float delta
	) {
		renderLabel(guiGraphics, x, y, entryWidth);
		valueButton.setWidth(160 - resetButton.getWidth() - 2 - undoButton.getWidth() - 2);
		if (tab.getMinecraft().font.isBidirectional()) {
			undoButton.setX(x);
			undoButton.setY(y);
			resetButton.setX(x + undoButton.getWidth() + 2);
			resetButton.setY(y);
			valueButton.setX(x + undoButton.getWidth() + 2 + resetButton.getWidth() + 2);
			valueButton.setY(y);
		} else {
			undoButton.setX(x + entryWidth - undoButton.getWidth());
			undoButton.setY(y);
			resetButton.setX(undoButton.getX() - resetButton.getWidth() - 2);
			resetButton.setY(y);
			valueButton.setX(resetButton.getX() - valueButton.getWidth() - 2);
			valueButton.setY(y);
		}
		valueButton.render(guiGraphics, mouseX, mouseY, delta);
		resetButton.render(guiGraphics, mouseX, mouseY, delta);
		undoButton.render(guiGraphics, mouseX, mouseY, delta);
	}
}
