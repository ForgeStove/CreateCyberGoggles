package io.github.forgestove.create_cyber_goggles.config.gui;
import io.github.forgestove.create_cyber_goggles.config.Translation;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.BooleanValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.CategoryTitleConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.ColorValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.ConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.DoubleValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.EnumValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.FloatValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.IntegerValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.LongValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.StringValueConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.entry.TextConfigEntry;
import io.github.forgestove.create_cyber_goggles.config.gui.util.GuiUtil;
import io.github.forgestove.create_cyber_goggles.config.tree.CategoryConfigNode;
import io.github.forgestove.create_cyber_goggles.config.tree.ValueConfigNode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
public final class ConfigCategoryTab<C> implements Tab {
	private final ConfigScreen<C> screen;
	private final CategoryConfigNode<C> category;
	private final C config;
	private final Component title;
	private final ConfigEntryList list;
	private final Map<Class<?>, EntryFactory<C>> entryFactories = Map.of(
		Enum.class,
		(tab, node) -> new EnumValueConfigEntry<>(tab, cast(node)),
		Boolean.class,
		(tab, node) -> new BooleanValueConfigEntry<>(tab, cast(node)),
		Integer.class,
		(tab, node) -> node.isColorValue() ? new ColorValueConfigEntry<>(tab, cast(node)) : new IntegerValueConfigEntry<>(tab, cast(node)),
		Long.class,
		(tab, node) -> new LongValueConfigEntry<>(tab, cast(node)),
		Float.class,
		(tab, node) -> new FloatValueConfigEntry<>(tab, cast(node)),
		Double.class,
		(tab, node) -> new DoubleValueConfigEntry<>(tab, cast(node)),
		String.class,
		(tab, node) -> new StringValueConfigEntry<>(tab, cast(node)),
		Color.class,
		(tab, node) -> new ColorValueConfigEntry<>(tab, cast(node))
	);
	@Nullable private TabButton tabButton;
	public ConfigCategoryTab(ConfigScreen<C> screen, CategoryConfigNode<C> category, C config) {
		this.screen = screen;
		this.category = category;
		this.config = config;
		title = category.getTitle();
		List<ConfigEntry> entries = new ArrayList<>();
		category.getChildren().forEach(node -> {
			if (node instanceof ValueConfigNode<C, ?> valueNode) entries.add(createValueEntry(valueNode));
			else if (node instanceof CategoryConfigNode<C> categoryNode) entries.addAll(createSubCategoryEntries(categoryNode));
		});
		var contentHeight = screen.height - screen.getHeaderHeight() - screen.getFooterHeight();
		var totalEntryHeight = entries.size() * 22;
		var listHeight = totalEntryHeight <= contentHeight ? totalEntryHeight - 2 : contentHeight;
		list = new ConfigEntryList(getMinecraft(), screen.width, listHeight, screen.getHeaderHeight(), 22, entries);
	}
	@SuppressWarnings("unchecked")
	private static <C, V> ValueConfigNode<C, V> cast(ValueConfigNode<C, ?> node) {
		return (ValueConfigNode<C, V>) node;
	}
	@NotNull
	@Override
	public Component getTabTitle() {
		return title;
	}
	@Override
	public @NonNull Component getTabExtraNarration() {
		return title;
	}
	@Override
	public void visitChildren(Consumer<AbstractWidget> consumer) {
		consumer.accept(list);
	}
	@Override
	public void doLayout(ScreenRectangle screenRectangle) {
		list.setRectangle(screenRectangle.width(), screenRectangle.height(), screenRectangle.left(), screenRectangle.top());
	}
	private ConfigEntry createValueEntry(ValueConfigNode<C, ?> valueNode) {
		var type = valueNode.getValueType();
		for (var entry : entryFactories.entrySet())
			if (entry.getKey().isAssignableFrom(type)) return entry.getValue().create(this, valueNode);
		return new TextConfigEntry(this, Translation.UNSUPPORTED_TYPE.copy().append(type.getSimpleName()).withStyle(ChatFormatting.RED));
	}
	private List<ConfigEntry> createSubCategoryEntries(CategoryConfigNode<C> categoryNode) {
		var entries = new ArrayList<ConfigEntry>(categoryNode.getChildren().size() + 1);
		entries.add(new CategoryTitleConfigEntry(this, categoryNode.getTitle()));
		for (var node : categoryNode.getChildren())
			if (node instanceof ValueConfigNode<C, ?> valueNode) entries.add(createValueEntry(valueNode));
		return entries;
	}
	@NotNull
	public Minecraft getMinecraft() {
		return Objects.requireNonNull(Minecraft.getInstance());
	}
	public ConfigScreen<C> getScreen() {
		return screen;
	}
	public void refresh() {
		if (tabButton == null) return;
		var hasChanged = !category.isActiveValue(config);
		var hasError = category.validate(config) != null || hasEntryError();
		tabButton.setMessage(GuiUtil.styleAsState(title, hasError, hasChanged));
		list.refreshEntries();
	}
	public C getConfig() {
		return config;
	}
	public void setTabButton(@Nullable TabButton tabButton) {
		this.tabButton = tabButton;
	}
	public boolean hasEntryError() {
		return list.hasEntryError();
	}
	@FunctionalInterface
	private interface EntryFactory<C> {
		ConfigEntry create(ConfigCategoryTab<C> tab, ValueConfigNode<C, ?> node);
	}
}
