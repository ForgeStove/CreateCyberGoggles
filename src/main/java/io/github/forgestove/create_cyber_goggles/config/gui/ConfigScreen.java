package io.github.forgestove.create_cyber_goggles.config.gui;
import io.github.forgestove.create_cyber_goggles.config.Translation;
import io.github.forgestove.create_cyber_goggles.config.tree.RootConfigNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
public class ConfigScreen<C> extends Screen {
	/** Cache for last selected tab index per config screen type */
	private static final Map<String, Integer> lastSelectedTabCache = new HashMap<>();
	private final RootConfigNode<C> root;
	private final C config;
	private final Consumer<C> onSave;
	private final Screen previous;
	private final HeaderAndFooterLayout layout;
	private final TabManager tabManager;
	private final String cacheKey;
	private final PanoramaRenderer panoramaRenderer = new PanoramaRenderer(TitleScreen.CUBE_MAP);
	private TabNavigationBar tabNavigationBar;
	private List<ConfigCategoryTab<C>> tabs;
	private Button quitButton;
	private Button saveAndQuitButton;
	public ConfigScreen(Screen previous, RootConfigNode<C> root, C config, Consumer<C> onSave) {
		super(root.getTitle());
		this.root = root;
		this.config = config;
		this.onSave = onSave;
		this.previous = previous;
		layout = new HeaderAndFooterLayout(this, 24, 33);
		tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);
		tabs = List.of();
		cacheKey = root.getTitle().getString();
	}
	private void initTabs(TabNavigationBar bar) {
		var i = 0;
		for (var child : bar.children())
			if (child instanceof TabButton tabButton) {
				tabs.get(i).setTabButton(tabButton);
				++i;
			}
	}
	@Override
	public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		if (Minecraft.getInstance().level == null) panoramaRenderer.render(partialTick, 1.0F);
		// Render the current tab's list
		var currentTab = tabManager.getCurrentTab();
		if (currentTab instanceof ConfigCategoryTab<?> configTab) configTab.getList().render(guiGraphics, mouseX, mouseY, partialTick);
		super.render(guiGraphics, mouseX, mouseY, partialTick);
	}
	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (tabNavigationBar.keyPressed(keyCode)) {
			cacheCurrentTabIndex();
			return true;
		}
		// Forward to current tab's list
		var currentTab = tabManager.getCurrentTab();
		if (currentTab instanceof ConfigCategoryTab<?> configTab)
			if (configTab.getList().keyPressed(keyCode, scanCode, modifiers)) return true;
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
	@Override
	public void onClose() {
		if (root.isActiveValue(config)) {
			// no changes, no need to confirm
			getMinecraft().setScreen(previous);
			return;
		}
		getMinecraft().setScreen(new ConfirmScreen(
			confirmed -> getMinecraft().setScreen(confirmed ? previous : this),
			Translation.QUIT_CONFIRM_TITLE,
			Translation.QUIT_CONFIRM_WARNING,
			Translation.QUIT_CONFIRM_LABEL,
			Translation.CANCEL_LABEL
		));
	}
	@Override
	protected void init() {
		root.resetToActive(config);
		var tabNavigationBarBuilder = TabNavigationBar.builder(tabManager, width);
		tabs = new ArrayList<>();
		for (var category : root.getCategories()) {
			var tab = new ConfigCategoryTab<>(this, category, config);
			tabNavigationBarBuilder.addTabs(tab);
			tabs.add(tab);
		}
		tabNavigationBar = tabNavigationBarBuilder.build();
		initTabs(tabNavigationBar);
		addRenderableWidget(tabNavigationBar);
		// Create buttons directly instead of using LinearLayout.horizontal()
		var buttonWidth = 200;
		var buttonSpacing = 8;
		var totalWidth = buttonWidth * 2 + buttonSpacing;
		var startX = (width - totalWidth) / 2;
		var buttonY = height - 26;
		quitButton = Button.builder(getQuitLabel(), b -> onClose()).bounds(startX, buttonY, buttonWidth, 20).build();
		saveAndQuitButton = Button.builder(getSaveLabel(), b -> saveAndQuit())
			.bounds(startX + buttonWidth + buttonSpacing, buttonY, buttonWidth, 20)
			.build();
		addRenderableWidget(quitButton);
		addRenderableWidget(saveAndQuitButton);
		saveAndQuitButton.active = !root.isActiveValue(config) && root.validate(config) == null;
		layout.visitWidgets(abstractWidget -> {
			abstractWidget.setTabOrderGroup(1);
			addRenderableWidget(abstractWidget);
		});
		// Restore last selected tab or default to first tab
		int cachedTabIndex = lastSelectedTabCache.getOrDefault(cacheKey, 0);
		if (cachedTabIndex >= tabs.size()) cachedTabIndex = 0;
		tabNavigationBar.selectTab(cachedTabIndex, false);
		repositionElements();
	}
	@Override
	protected void repositionElements() {
		refresh();
		if (tabNavigationBar != null) {
			tabNavigationBar.setWidth(width);
			tabNavigationBar.arrangeElements();
			var i = tabNavigationBar.getRectangle().bottom();
			var screenRectangle = new ScreenRectangle(0, i, width, height - layout.getFooterHeight() - i);
			tabManager.setTabArea(screenRectangle);
			layout.setHeaderHeight(i);
			layout.arrangeElements();
			// Manually call doLayout on all tabs to ensure list bounds are set
			for (var tab : tabs) tab.doLayout(screenRectangle);
		}
		// 动态调整底部按钮位置
		if (quitButton != null && saveAndQuitButton != null) {
			var buttonWidth = 200;
			var buttonSpacing = 8;
			var totalWidth = buttonWidth * 2 + buttonSpacing;
			var startX = (width - totalWidth) / 2;
			var buttonY = height - 26;
			quitButton.setX(startX);
			quitButton.setY(buttonY);
			quitButton.setWidth(buttonWidth);
			saveAndQuitButton.setX(startX + buttonWidth + buttonSpacing);
			saveAndQuitButton.setY(buttonY);
			saveAndQuitButton.setWidth(buttonWidth);
		}
	}
	@Override
	public @NotNull Minecraft getMinecraft() {
		return Objects.requireNonNull(minecraft);
	}
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		// Forward to current tab's list first
		var currentTab = tabManager.getCurrentTab();
		if (currentTab instanceof ConfigCategoryTab<?> configTab) if (configTab.getList().mouseClicked(mouseX, mouseY, button)) return true;
		var result = super.mouseClicked(mouseX, mouseY, button);
		// Cache tab index after mouse click (may have clicked a tab)
		cacheCurrentTabIndex();
		return result;
	}
	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		var currentTab = tabManager.getCurrentTab();
		if (currentTab instanceof ConfigCategoryTab<?> configTab)
			if (configTab.getList().mouseReleased(mouseX, mouseY, button)) return true;
		return super.mouseReleased(mouseX, mouseY, button);
	}
	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		var currentTab = tabManager.getCurrentTab();
		if (currentTab instanceof ConfigCategoryTab<?> configTab)
			if (configTab.getList().mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true;
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		var currentTab = tabManager.getCurrentTab();
		if (currentTab instanceof ConfigCategoryTab<?> configTab) if (configTab.getList().mouseScrolled(mouseX, mouseY, delta)) return true;
		return super.mouseScrolled(mouseX, mouseY, delta);
	}
	@Override
	public boolean charTyped(char chr, int modifiers) {
		var currentTab = tabManager.getCurrentTab();
		if (currentTab instanceof ConfigCategoryTab<?> configTab) if (configTab.getList().charTyped(chr, modifiers)) return true;
		return super.charTyped(chr, modifiers);
	}
	private void cacheCurrentTabIndex() {
		for (var i = 0; i < tabs.size(); i++)
			if (tabManager.getCurrentTab() == tabs.get(i)) {
				lastSelectedTabCache.put(cacheKey, i);
				break;
			}
	}
	public void saveAndQuit() {
		var restartRequired = root.restartRequired(config);
		root.writeEditingToConfig(config);
		onSave.accept(config);
		if (restartRequired) getMinecraft().setScreen(new ConfirmScreen(
			confirmed -> {
				if (confirmed) getMinecraft().stop();
				else getMinecraft().setScreen(previous);
			},
			Translation.RESTART_REQUIRED_TITLE,
			Translation.RESTART_REQUIRED_LABEL,
			Translation.QUIT_GAME,
			Translation.IGNORE_RESTART_LABEL
		));
		else getMinecraft().setScreen(previous);
	}
	public int getHeaderHeight() {
		return layout.getHeaderHeight();
	}
	public int getFooterHeight() {
		return layout.getFooterHeight();
	}
	public void refresh() {
		tabs.forEach(ConfigCategoryTab::refresh);
		var hasEntryError = tabs.stream().anyMatch(ConfigCategoryTab::hasEntryError);
		saveAndQuitButton.active = !root.isActiveValue(config) && root.validate(config) == null && !hasEntryError;
		quitButton.setMessage(getQuitLabel());
		saveAndQuitButton.setMessage(getSaveLabel(hasEntryError));
	}
	private Component getQuitLabel() {
		return root.isActiveValue(config) ? Translation.CANCEL_LABEL : Translation.QUIT_UNSAVED_LABEL;
	}
	private Component getSaveLabel(boolean hasEntryError) {
		return root.validate(config) == null && !hasEntryError ? Translation.SAVE_LABEL : Translation.CANNOT_SAVE_LABEL;
	}
	private Component getSaveLabel() {
		return getSaveLabel(false);
	}
}
