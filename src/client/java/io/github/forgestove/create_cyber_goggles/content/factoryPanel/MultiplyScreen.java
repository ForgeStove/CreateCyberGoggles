package io.github.forgestove.create_cyber_goggles.content.factoryPanel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import org.jspecify.annotations.NonNull;
import org.lwjgl.glfw.GLFW;

import java.util.function.DoubleConsumer;
public class MultiplyScreen extends AbstractSimiScreen {
	private static final int WIDTH = 218;
	private static final int HEIGHT = 79;
	private static String lastValue = "2";
	private final Screen parentScreen;
	private final DoubleConsumer onApply;
	private EditBox factorInput;
	public MultiplyScreen(Screen parentScreen, DoubleConsumer onApply) {
		this.parentScreen = parentScreen;
		this.onApply = onApply;
		ClientUtil.mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
	}
	public static IconButton createButton(int x, int y, DoubleConsumer onApply) {
		var button = new IconButton(x, y, AllIcons.I_MTD_CLOSE);
		button.setToolTip(CCGLang.translateDirect("gui.multiplier.tooltip"));
		button.withCallback(() -> ClientUtil.mc.setScreen(new MultiplyScreen(ClientUtil.mc.screen, onApply)));
		return button;
	}
	public static int scale(int value, double factor, int min, int max) {
		if (value <= 0) return value;
		double result = value * factor;
		if (result >= max) return max;
		if (result <= min) return min;
		return (int) Math.round(result);
	}
	@Override
	protected void init() {
		setWindowSize(WIDTH, HEIGHT);
		int x = (ClientUtil.mc.getWindow().getGuiScaledWidth() - WIDTH) / 2;
		int y = (ClientUtil.mc.getWindow().getGuiScaledHeight() - HEIGHT) / 2;
		setWindowOffset(x, y);
		super.init();
		var confirmButton = new IconButton(x + 185, y + 55, AllIcons.I_CONFIRM);
		confirmButton.withCallback(this::apply);
		confirmButton.setToolTip(Component.translatable("flexconfig.done"));
		var cancelButton = new IconButton(x + 155, y + 55, AllIcons.I_CONFIG_BACK);
		cancelButton.withCallback(this::onClose);
		cancelButton.setToolTip(Component.translatable("gui.cancel"));
		factorInput = new EditBox(ClientUtil.mc.font, x + 44, y + 28, 129, 9, Component.empty());
		factorInput.setFilter(CCGClient.config.requests.expressionInput
			? ExpressionParser::isAllowed
			: value -> value.chars().allMatch(c -> Character.isDigit(c) || c == '.'));
		factorInput.setBordered(false);
		factorInput.setValue(lastValue);
		factorInput.setFocused(true);
		addRenderableWidgets(confirmButton, cancelButton, factorInput);
	}
	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
			onClose();
			ClientUtil.mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
			return super.keyReleased(keyCode, scanCode, modifiers);
		}
		if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
			apply();
			ClientUtil.mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
			return super.keyReleased(keyCode, scanCode, modifiers);
		}
		return factorInput.keyPressed(keyCode, scanCode, modifiers);
	}
	@Override
	protected void renderWindowBackground(@NonNull GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		PoseStack pose = gui.pose();
		pose.pushPose();
		pose.translate(0, 0, -500);
		Screen currentScreen = ClientUtil.mc.screen;
		ClientUtil.mc.screen = parentScreen;
		parentScreen.renderBackground(gui, -1, -1, partialTick);
		parentScreen.render(gui, -1, -1, partialTick);
		ClientUtil.mc.screen = currentScreen;
		pose.popPose();
		pose.pushPose();
		pose.translate(windowXOffset, windowYOffset, 0);
		AllGuiTextures.PACKAGE_FILTER.render(gui, 0, 0);
		pose.popPose();
	}
	@Override
	protected void renderWindow(@NonNull GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		PoseStack pose = gui.pose();
		pose.pushPose();
		pose.translate(windowXOffset, windowYOffset, 0);
		MutableComponent title = CCGLang.translateDirect("gui.multiplier.title");
		gui.drawString(ClientUtil.mc.font, title, (210 - ClientUtil.mc.font.width(title)) / 2, 4, 0x303030, false);
		AllIcons.I_MTD_CLOSE.render(gui, 16, 24);
		pose.popPose();
	}
	@Override
	public void onClose() {
		removed();
		ClientUtil.mc.screen = parentScreen;
	}
	@Override
	protected void renderMenuBackground(@NonNull GuiGraphics gui, int x, int y, int width, int height) {}
	@Override
	public void resize(@NonNull Minecraft minecraft, int width, int height) {
		parentScreen.resize(minecraft, width, height);
		super.resize(minecraft, width, height);
	}
	@Override
	public boolean charTyped(char codePoint, int modifiers) {
		return factorInput.charTyped(codePoint, modifiers);
	}
	protected void apply() {
		String text = factorInput.getValue();
		Double factor = ExpressionParser.evaluateDouble(text);
		if (factor == null || factor <= 0) return;
		lastValue = text;
		onApply.accept(factor);
		onClose();
	}
}
