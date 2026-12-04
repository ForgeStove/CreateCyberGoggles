package io.github.forgestove.create_cyber_goggles.config.gui.entry;
import io.github.forgestove.create_cyber_goggles.config.Translation;
import io.github.forgestove.create_cyber_goggles.config.gui.ConfigCategoryTab;
import io.github.forgestove.create_cyber_goggles.config.gui.util.GuiUtil;
import io.github.forgestove.create_cyber_goggles.config.tree.ValueConfigNode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
public abstract class ValueConfigEntry<C, V> extends ConfigEntry {
	public final Button resetButton;
	public final Button undoButton;
	public final ConfigCategoryTab<C> tab;
	public final List<AbstractWidget> children = new ArrayList<>();
	public final ValueConfigNode<C, V> valueNode;
	public final Component label;
	@Nullable public final List<FormattedCharSequence> tooltip;
	public List<FormattedCharSequence> tooltipWithError;
	@Nullable public Component validationError;
	public boolean hasChanged;
	public ValueConfigEntry(ConfigCategoryTab<C> tab, ValueConfigNode<C, V> node) {
		valueNode = node;
		this.tab = tab;
		label = valueNode.getTitle().copy().withStyle(ChatFormatting.WHITE);
		var font = tab.getMinecraft().font;
		tooltip = valueNode.getTooltip() == null ? null : font.split(valueNode.getTooltip(), 350);
		tooltipWithError = getTooltipWithError();
		resetButton = Button.builder(Translation.RESET_LABEL, _ -> resetToDefault())
			.size(Math.max(font.width(Translation.RESET_LABEL) + 6, SIZE), SIZE)
			.tooltip(Tooltip.create(Translation.RESET_TOOLTIP))
			.build();
		undoButton = Button.builder(Translation.UNDO_LABEL, _ -> resetToActive())
			.size(Math.max(font.width(Translation.UNDO_LABEL) + 6, SIZE), SIZE)
			.tooltip(Tooltip.create(Translation.UNDO_TOOLTIP))
			.build();
		resetButton.active = !valueNode.isDefaultValue(this.tab.getConfig());
		undoButton.active = !valueNode.isActiveValue(this.tab.getConfig());
		children.add(resetButton);
		children.add(undoButton);
	}
	public void resetToDefault() {
		valueNode.resetToDefault();
		tab.getScreen().refresh();
	}
	public void resetToActive() {
		valueNode.resetToActive(tab.getConfig());
		tab.getScreen().refresh();
	}
	public V getValue() {
		return valueNode.getEditingValue(tab.getConfig());
	}
	public void setValue(V value) {
		valueNode.setEditingValue(value);
		tab.getScreen().refresh();
	}
	@NotNull
	@Override
	public List<? extends GuiEventListener> children() {
		return children;
	}
	@NotNull
	@Override
	public List<? extends NarratableEntry> narratables() {
		return children;
	}
	@Override
	@Nullable
	public List<FormattedCharSequence> getTooltip() {
		return hasError() ? tooltipWithError : tooltip;
	}
	@Override
	public void refresh() {
		resetButton.active = !valueNode.isDefaultValue(tab.getConfig());
		undoButton.active = !valueNode.isActiveValue(tab.getConfig());
		validationError = valueNode.validate(tab.getConfig());
		hasChanged = !valueNode.isActiveValue(tab.getConfig());
		tooltipWithError = getTooltipWithError();
	}
	@Override
	public boolean hasError() {
		return validationError != null;
	}
	public List<FormattedCharSequence> getTooltipWithError() {
		if (!hasError()) return tooltip;
		var errorTooltip = new ArrayList<FormattedCharSequence>();
		if (tooltip != null) errorTooltip.addAll(tooltip);
		if (validationError != null) errorTooltip.add(validationError.copy().withStyle(ChatFormatting.RED).getVisualOrderText());
		return errorTooltip;
	}
	public void renderGui(
		@NotNull GuiGraphicsExtractor gui,
		int y,
		int x,
		int width,
		int mouseX,
		int mouseY,
		float delta,
		AbstractWidget... widgets
	) {
		var label = GuiUtil.styleAsState(this.label, hasError(), hasChanged);
		gui.text(tab.getMinecraft().font, label.getVisualOrderText(), x, y + 5, -1, false);
		var right = x + width;
		for (var widget : widgets) {
			right -= widget.getWidth();
			widget.setPosition(right, y);
			right -= GAP;
		}
		for (var widget : widgets) widget.extractRenderState(gui, mouseX, mouseY, delta);
	}
}
