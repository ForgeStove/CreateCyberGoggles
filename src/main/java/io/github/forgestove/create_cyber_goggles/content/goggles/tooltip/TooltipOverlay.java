package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CClient;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Overlay;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipComponentUtil.MarkerSplit;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipTheme.Theme;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent.FluidEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidListTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidListTooltipComponent.FluidListTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemEntryTooltipComponent.ItemEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemListTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemListTooltipComponent.ItemListTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemRowTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientItemRowTooltipComponent.ItemRowTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientSchematicPreviewTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientSchematicPreviewTooltipComponent.SchematicPreviewTooltip;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.Pre;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
public class TooltipOverlay {
	private static final Logger LOGGER = LogUtils.getLogger();
	public static float hoverTicks;
	private static ItemStack lastItemStack = ItemStack.EMPTY;
	private static boolean liftAboveGoggle;
	public static void register(@NotNull RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.HOTBAR, Mods.ccg.rl("tooltip_overlay"), TooltipOverlay::renderOverlay);
	}
	public static void renderOverlay(GuiGraphics gui, DeltaTracker deltaTracker) {
		if (!CCG.config.overlay.renderItemOverlay || !CCG.config.goggles.gameMode.enableGoggles) return;
		if (ClientUtil.shouldSuppressInfo()) return;
		if (ClientUtil.mc.isPaused() || ClientUtil.isInGUI() || ClientUtil.mc.options.hideGui) {
			hoverTicks = 0;
			return;
		}
		if (!CCG.config.goggles.canRenderOnValueBox && ClientUtil.hasActivedValueBox()) return;
		ItemStack itemStack = toRenderItemStack();
		if (itemStack.isEmpty()) {
			if (CCG.config.goggles.enableFadeOut && hoverTicks > 0) {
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
	public static @NotNull ItemStack toRenderItemStack() {
		try {
			if (ClientUtil.getBlockEntity() instanceof ItemRenderable ir) return ClientUtil.orEmpty(ir.ccg$getItemStack());
			if (ClientUtil.getEntity() instanceof ItemRenderable ir) return ClientUtil.orEmpty(ir.ccg$getItemStack());
		} catch (Throwable e) {
			LOGGER.error("Failed to get item stack for overlay", e);
		}
		return ItemStack.EMPTY;
	}
	public static void renderItemStack(@NotNull GuiGraphics gui, @NotNull ItemStack itemStack) {
		if (itemStack.isEmpty()) return;
		PoseStack pose = gui.pose();
		pose.pushPose();
		Overlay overlay = CCG.config.overlay;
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
		int x = width / 2 + cfg.overlayOffsetX.get() + overlay.overlayPos.x;
		int y = height / 2 + cfg.overlayOffsetY.get() + overlay.overlayPos.y;
		if (overlay.tooltipFlagType == null) overlay.tooltipFlagType = TooltipFlagType.Default;
		List<Component> tooltipLines = itemStack.getTooltipLines(
			TooltipContext.of(ClientUtil.mc.level),
			ClientUtil.mc.player,
			overlay.tooltipFlagType.getFlag()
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
	public static @NotNull Theme getTheme() {
		Overlay overlay = CCG.config.overlay;
		boolean useCCGCustom = overlay.useCustomColor;
		if (!useCCGCustom) {
			if (overlay.tooltipTheme == null) overlay.tooltipTheme = TooltipTheme.Default;
			Theme theme = overlay.tooltipTheme.theme;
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
		return new Theme(overlay.backgroundColor, overlay.borderTopColor, overlay.borderBottomColor);
	}
	public static @NotNull List<ClientTooltipComponent> buildTooltipComponents(
		@NotNull List<Component> tooltipLines,
		int maxWidth,
		boolean firstLinePadding
	) {
		int effectiveMaxWidth = maxWidth > 0 ? maxWidth : Integer.MAX_VALUE;
		var parsed = new ArrayList<>();
		for (var i = 0; i < tooltipLines.size(); i++) {
			Component line = tooltipLines.get(i);
			MarkerSplit split = TooltipComponentUtil.consumeMarker(line);
			if (split != null) {
				Component remaining = split.remaining();
				if (remaining != null) parsed.addAll(ClientUtil.mc.font.split(remaining, effectiveMaxWidth));
				parsed.add(split.data());
				continue;
			}
			if (firstLinePadding && i == 0)
				line = Component.literal(" ".repeat(Mth.ceil(16F / ClientUtil.mc.font.width(" ")))).append(line);
			parsed.addAll(ClientUtil.mc.font.split(line, effectiveMaxWidth));
		}
		var sharedBarWidth = 0;
		for (Object value : parsed) {
			if (!(value instanceof FluidEntryTooltipComponent fluidEntry)) continue;
			int preferred = ClientFluidEntryTooltipComponent.preferredBarWidth(
				ClientUtil.mc.font,
				fluidEntry.fluid(),
				fluidEntry.capacityMb(),
				fluidEntry.label()
			);
			if (preferred > sharedBarWidth) sharedBarWidth = preferred;
		}
		var components = new ArrayList<ClientTooltipComponent>(parsed.size());
		for (Object value : parsed)
			switch (value) {
				case ClientTooltipComponent client -> components.add(client);
				case FluidEntryTooltipComponent fluidEntry ->
					components.add(new ClientFluidEntryTooltipComponent(new FluidEntryTooltipComponent(
						fluidEntry.fluid(),
						fluidEntry.indent(),
						fluidEntry.capacityMb(),
						sharedBarWidth,
						fluidEntry.label()
					)));
				case ItemEntryTooltipComponent(var stack, var indent, var label) ->
					components.add(new ClientItemEntryTooltipComponent(new ItemEntryTooltipComponent(stack, indent, label)));
				case ItemRowTooltipComponent(var stack, var indent, var left, var right) ->
					components.add(new ClientItemRowTooltipComponent(new ItemRowTooltipComponent(stack, indent, left, right)));
				case ItemListTooltipComponent(var items, var indent, var maxColumns, var box) ->
					components.add(new ClientItemListTooltipComponent(new ItemListTooltipComponent(items, indent, maxColumns, box)));
				case FluidListTooltipComponent(var fluids, var indent, var maxColumns) ->
					components.add(new ClientFluidListTooltipComponent(new FluidListTooltipComponent(fluids, indent, maxColumns)));
				case SchematicPreviewTooltip preview -> components.add(new ClientSchematicPreviewTooltipComponent(preview));
				case FormattedCharSequence text -> components.add(ClientTooltipComponent.create(text));
				default -> {}
			}
		return components;
	}
	public static void renderTooltip(
		GuiGraphics gui,
		ItemStack itemStack,
		@NotNull List<ClientTooltipComponent> components,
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
		Pre preEvent = ClientHooks.onRenderTooltipPre(
			itemStack,
			gui,
			x,
			y,
			width,
			height,
			components, ClientUtil.mc.font,
			DefaultTooltipPositioner.INSTANCE
		);
		if (preEvent.isCanceled()) return;
		int tooltipX = Mth.clamp(preEvent.getX() + 12, 0, Math.max(0, width - tooltipWidth));
		int tooltipY = Mth.clamp(preEvent.getY() - 12, 0, Math.max(0, height - tooltipHeight));
		PoseStack pose = gui.pose();
		pose.pushPose();
		TooltipRenderUtil.renderTooltipBackground(gui, tooltipX, tooltipY, tooltipWidth, tooltipHeight, 400, back, back, top, bot);
		pose.translate(0, 0, 400);
		try (var bbBuilder = new ByteBufferBuilder(256)) {
			BufferSource textBuffer = MultiBufferSource.immediate(bbBuilder);
			int textY = tooltipY;
			for (var i = 0; i < components.size(); i++) {
				ClientTooltipComponent component = components.get(i);
				component.renderText(ClientUtil.mc.font, tooltipX, textY, pose.last().pose(), textBuffer);
				textY += component.getHeight() + (i == 0 ? 2 : 0);
			}
			textBuffer.endBatch();
		}
		int textY = tooltipY;
		for (var i = 0; i < components.size(); i++) {
			ClientTooltipComponent component = components.get(i);
			component.renderImage(ClientUtil.mc.font, tooltipX, textY, gui);
			textY += component.getHeight() + (i == 0 ? 2 : 0);
		}
		if (!itemStack.isEmpty()) OverlayLayoutManager.INSTANCE.reserve(tooltipX, tooltipY, tooltipWidth, tooltipHeight);
		pose.popPose();
	}
}
