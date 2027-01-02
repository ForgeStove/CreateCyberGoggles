package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CClient;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.CCGConfig.UI;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipTheme.Theme;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemEntryTooltipComponent.ItemEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
public class TooltipOverlay {
	private static final Logger LOGGER = LogUtils.getLogger();
	public static float hoverTicks;
	private static ItemStack lastItemStack = ItemStack.EMPTY;
	private static boolean liftAboveGoggle;
	public static void register(@NonNull RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.HOTBAR, Mods.ccg.rl("tooltip_overlay"), TooltipOverlay::renderOverlay);
	}
	public static void renderOverlay(GuiGraphics gui, DeltaTracker deltaTracker) {
		if (!CCGClient.config.ui.renderItemOverlay || !CCGClient.config.goggles.gameMode.enableGoggles) return;
		if (ClientUtil.shouldSuppressInfo()) return;
		if (ClientUtil.mc.isPaused() || ClientUtil.isInGUI() || ClientUtil.mc.options.hideGui) {
			hoverTicks = 0;
			return;
		}
		if (!CCGClient.config.goggles.canRenderOnValueBox && ClientUtil.hasActivedValueBox()) return;
		ItemStack itemStack = toRenderItemStack();
		if (itemStack.isEmpty()) {
			if (CCGClient.config.goggles.enableFadeOut && hoverTicks > 0) {
				hoverTicks = Math.max(0, hoverTicks - ClientUtil.getRealtimeDeltaTicks() * 2);
				renderItemStack(gui, lastItemStack);
			} else hoverTicks = 0;
			return;
		}
		hoverTicks = Math.min(8, hoverTicks + ClientUtil.getRealtimeDeltaTicks());
		lastItemStack = itemStack;
		liftAboveGoggle = GoggleOverlayRenderer.hoverTicks > 0;
		renderItemStack(gui, itemStack);
	}
	public static @NonNull ItemStack toRenderItemStack() {
		try {
			if (ClientUtil.getBlockEntity() instanceof ItemRenderable ir) return ClientUtil.orEmpty(ir.ccg$getItemStack());
			if (ClientUtil.getEntity() instanceof ItemRenderable ir) return ClientUtil.orEmpty(ir.ccg$getItemStack());
		} catch (Throwable e) {
			LOGGER.error("Failed to get item stack for overlay", e);
		}
		return ItemStack.EMPTY;
	}
	public static void renderItemStack(@NonNull GuiGraphics gui, @NonNull ItemStack itemStack) {
		if (itemStack.isEmpty()) return;
		PoseStack pose = gui.pose();
		pose.pushPose();
		UI ui = CCGClient.config.ui;
		CClient cfg = AllConfigs.client();
		Theme theme = getTheme();
		Color back = theme.backColor();
		Color top = theme.topColor();
		Color bot = theme.botColor();
		float fade = Mth.clamp(hoverTicks / 8F, 0, 1);
		if (fade < 1) {
			pose.translate(Math.pow(1 - fade, 3) * Math.signum(cfg.overlayOffsetX.get() + 0.5D) * 8, 0, 0);
			back.scaleAlpha(fade);
			top.scaleAlpha(fade);
			bot.scaleAlpha(fade);
		}
		int width = gui.guiWidth();
		int height = gui.guiHeight();
		int x = width / 2 + cfg.overlayOffsetX.get() + ui.overlayPos.x;
		int y = height / 2 + cfg.overlayOffsetY.get() + ui.overlayPos.y;
		if (ui.tooltipFlagType == null) ui.tooltipFlagType = TooltipFlagType.Default;
		var tooltipFlag = switch (ui.tooltipFlagType) {
			case Default -> new TooltipFlag.Default(ClientUtil.mc.options.advancedItemTooltips, false);
			case Normal -> new TooltipFlag.Default(false, false);
			case Advanced -> new TooltipFlag.Default(true, false);
		};
		List<Component> tooltipLines = itemStack.getTooltipLines(
			TooltipContext.of(ClientUtil.mc.level),
			ClientUtil.mc.player, tooltipFlag
		);
		List<ClientTooltipComponent> components = buildTooltipComponents(tooltipLines, width - x - 16, true);
		ClientTooltipComponent itemEntryComponent = ClientTooltipComponent.create(new ItemEntryTooltipComponent(
			itemStack,
			0,
			itemStack.getHoverName()
		));
		if (components.isEmpty()) components.add(itemEntryComponent);
		else components.set(0, itemEntryComponent);
		var tooltipWidth = 0;
		var tooltipHeight = 0;
		for (ClientTooltipComponent component : components) {
			tooltipWidth = Math.max(tooltipWidth, component.getWidth(ClientUtil.mc.font));
			tooltipHeight += component.getHeight();
		}
		if (liftAboveGoggle) y -= tooltipHeight + 10;
		y = Mth.clamp(y, 16, Math.max(16, height - tooltipHeight - 100 + 12));
		renderTooltip(gui, itemStack, components, x, y, tooltipWidth, tooltipHeight, back.getRGB(), top.getRGB(), bot.getRGB());
		pose.popPose();
	}
	public static @NonNull Theme getTheme() {
		UI ui = CCGClient.config.ui;
		boolean useCCGCustom = ui.useCustomColor;
		if (!useCCGCustom) {
			if (ui.tooltipTheme == null) ui.tooltipTheme = TooltipTheme.Default;
			Theme theme = ui.tooltipTheme.theme;
			if (theme != null) return theme;
			CClient cfg = AllConfigs.client();
			Boolean useCreateCustom = cfg.overlayCustomColor.get();
			Color back = useCreateCustom
				? new Color(cfg.overlayBackgroundColor.get())
				: BoxElement.COLOR_VANILLA_BACKGROUND.scaleAlpha(0.75F);
			Color top = useCreateCustom ? new Color(cfg.overlayBorderColorTop.get()) : BoxElement.COLOR_VANILLA_BORDER.getFirst().copy();
			Color bot = useCreateCustom ? new Color(cfg.overlayBorderColorBot.get()) : BoxElement.COLOR_VANILLA_BORDER.getSecond().copy();
			return new Theme(back, top, bot);
		}
		return new Theme(ui.backgroundColor, ui.borderTopColor, ui.borderBottomColor);
	}
	public static @NonNull List<ClientTooltipComponent> buildTooltipComponents(
		@NonNull List<Component> tooltipLines,
		int maxWidth,
		boolean firstLinePadding
	) {
		var elements = new ArrayList<Either<FormattedText, TooltipComponent>>(tooltipLines.size());
		for (Component line : tooltipLines) elements.add(Either.left(line));
		if (firstLinePadding && !elements.isEmpty()) elements.set(
			0,
			Either.left(Component.literal(" ".repeat(Mth.ceil(16F / ClientUtil.mc.font.width(" ")))).append(tooltipLines.getFirst()))
		);
		TooltipComponentUtil.splitMarkers(elements);
		int effectiveMaxWidth = maxWidth > 0 ? maxWidth : Integer.MAX_VALUE;
		var components = new ArrayList<ClientTooltipComponent>(elements.size());
		for (Either<FormattedText, TooltipComponent> element : elements)
			if (element.left().orElse(null) instanceof FormattedText text)
				for (FormattedCharSequence line : ClientUtil.mc.font.split(text, effectiveMaxWidth))
					components.add(ClientTooltipComponent.create(line));
			else if (element.right().orElse(null) instanceof TooltipComponent component)
				components.add(ClientTooltipComponent.create(component));
		return components;
	}
	@SuppressWarnings("UnstableApiUsage")
	public static void renderTooltip(
		GuiGraphics gui, ItemStack itemStack, @NonNull List<ClientTooltipComponent> components,
		int x,
		int y,
		int tooltipWidth,
		int tooltipHeight,
		int back,
		int top,
		int bot
	) {
		if (components.isEmpty()) return;
		int width = gui.guiWidth();
		int height = gui.guiHeight();
		Font font = ClientUtil.mc.font;
		Pre preEvent = ClientHooks.onRenderTooltipPre(
			itemStack,
			gui,
			x,
			y,
			width,
			height,
			components, font,
			DefaultTooltipPositioner.INSTANCE
		);
		if (preEvent.isCanceled()) return;
		int tooltipX = Mth.clamp(preEvent.getX() + 12, 0, Math.max(0, width - tooltipWidth));
		int tooltipY = Mth.clamp(preEvent.getY() - 12, 0, Math.max(0, height - tooltipHeight));
		var colorEvent = new RenderTooltipEvent.Color(itemStack, gui, tooltipX, tooltipY, font, back, top, bot, components);
		NeoForge.EVENT_BUS.post(colorEvent);
		PoseStack pose = gui.pose();
		pose.pushPose();
		TooltipRenderUtil.renderTooltipBackground(
			gui,
			tooltipX,
			tooltipY,
			tooltipWidth,
			tooltipHeight,
			400,
			colorEvent.getBackgroundStart(),
			colorEvent.getBackgroundEnd(),
			colorEvent.getBorderStart(),
			colorEvent.getBorderEnd()
		);
		pose.translate(0, 0, 400);
		try (var bbBuilder = new ByteBufferBuilder(256)) {
			BufferSource textBuffer = MultiBufferSource.immediate(bbBuilder);
			int textY = tooltipY;
			for (var i = 0; i < components.size(); i++) {
				ClientTooltipComponent component = components.get(i);
				component.renderText(font, tooltipX, textY, pose.last().pose(), textBuffer);
				textY += component.getHeight() + (i == 0 ? 2 : 0);
			}
			textBuffer.endBatch();
		}
		int textY = tooltipY;
		for (var i = 0; i < components.size(); i++) {
			ClientTooltipComponent component = components.get(i);
			component.renderImage(font, tooltipX, textY, gui);
			textY += component.getHeight() + (i == 0 ? 2 : 0);
		}
		if (!itemStack.isEmpty()) OverlayLayoutManager.INSTANCE.reserve(tooltipX, tooltipY, tooltipWidth, tooltipHeight);
		pose.popPose();
	}
}
