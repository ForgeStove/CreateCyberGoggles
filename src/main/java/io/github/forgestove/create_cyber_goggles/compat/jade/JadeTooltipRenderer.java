package io.github.forgestove.create_cyber_goggles.compat.jade;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CClient;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Overlay;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.OverlayLayoutManager;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipOverlay;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipTheme.Theme;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.IBoxElement;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElement.Align;
import snownee.jade.overlay.OverlayRenderer;

import java.util.ArrayList;
import java.util.List;
class JadeTooltipRenderer {
	private static final int LINE_GAP = 2;
	private static final int PANEL_PADDING = 3;
	private static final int PANEL_GAP = 6;
	private static final int PANEL_MARGIN = 4;
	static boolean render(IBoxElement box, GuiGraphics gui) {
		ITooltip tooltip = box.getTooltip();
		int lineCount = tooltip.size();
		if (lineCount == 0) return false;
		var lines = new ArrayList<Line>(lineCount);
		var maxLineWidth = 0F;
		var contentHeight = 0F;
		for (var i = 0; i < lineCount; i++) {
			var line = new Line(tooltip.get(i, Align.LEFT), tooltip.get(i, Align.CENTER), tooltip.get(i, Align.RIGHT));
			maxLineWidth = Math.max(maxLineWidth, line.width);
			contentHeight += line.height;
			if (i < lineCount - 1) contentHeight += LINE_GAP;
			lines.add(line);
		}
		if (maxLineWidth <= 0 || contentHeight <= 0) return false;
		IElement icon = getIcon(box);
		var iconWidth = 0F;
		var iconHeight = 0F;
		if (icon != null) {
			Vec2 size = icon.getCachedSize();
			iconWidth = size.x + 3;
			iconHeight = size.y;
		}
		var width = Math.round(iconWidth + maxLineWidth);
		var height = Math.round(Math.max(contentHeight, iconHeight));
		var guiWidth = gui.guiWidth();
		var guiHeight = gui.guiHeight();
		Overlay overlay = CCG.config.overlay;
		CClient cfg = AllConfigs.client();
		var contentX = Mth.clamp(guiWidth / 2 + cfg.overlayOffsetX.get() + overlay.overlayPos.x + 12, 0, Math.max(0, guiWidth - width));
		var contentY = guiHeight / 2 + cfg.overlayOffsetY.get() + overlay.overlayPos.y - 12;
		if (GoggleOverlayRenderer.hoverTicks > 0) contentY -= height + 10;
		var panelX = contentX - PANEL_PADDING;
		var panelW = width + PANEL_PADDING * 2;
		var panelH = height + PANEL_PADDING * 2;
		var panelY = OverlayLayoutManager.INSTANCE.avoidY(panelX, contentY - PANEL_PADDING, panelW, panelH, PANEL_GAP, PANEL_MARGIN);
		panelY = Mth.clamp(panelY, PANEL_MARGIN, Math.max(PANEL_MARGIN, guiHeight - height - PANEL_PADDING - PANEL_MARGIN));
		contentY = panelY + PANEL_PADDING;
		Theme theme = TooltipOverlay.getTheme();
		Color back = theme.backColor();
		Color top = theme.topColor();
		Color bot = theme.botColor();
		var alpha = Mth.clamp(OverlayRenderer.alpha, 0F, 1F);
		if (alpha < 1F) {
			back.scaleAlpha(alpha);
			top.scaleAlpha(alpha);
			bot.scaleAlpha(alpha);
		}
		var pose = gui.pose();
		pose.pushPose();
		pose.translate(contentX, contentY, 0);
		TooltipRenderUtil.renderTooltipBackground(gui, 0, 0, width, height, 400, back.getRGB(), back.getRGB(), top.getRGB(), bot.getRGB());
		pose.translate(0, 0, 400);
		if (icon != null) {
			Vec2 translation = translationOf(icon);
			var iconX = translation.x;
			var iconY = (height - iconHeight) / 2F + translation.y;
			icon.render(gui, iconX, iconY, iconX + iconWidth - 3, iconY + iconHeight);
		}
		var contentRight = iconWidth + maxLineWidth;
		var lineY = (height - contentHeight) / 2F;
		for (Line line : lines) {
			line.render(gui, iconWidth, lineY, contentRight);
			lineY += line.height + LINE_GAP;
		}
		pose.popPose();
		OverlayLayoutManager.INSTANCE.reserveTooltip(panelX, panelY, panelW, panelH);
		return true;
	}
	private static IElement getIcon(IBoxElement box) {
		IElement icon = box.getIcon();
		if (icon == null) return null;
		Vec2 size = icon.getCachedSize();
		if (size == null || size.x <= 0 || size.y <= 0) return null;
		return icon;
	}
	private static Vec2 sizeOf(IElement element) {
		Vec2 size = element.getCachedSize();
		return size != null ? size : Vec2.ZERO;
	}
	private static Vec2 translationOf(IElement element) {
		Vec2 translation = element.getTranslation();
		return translation != null ? translation : Vec2.ZERO;
	}
	private static float measureWidth(List<IElement> elements) {
		var result = 0F;
		for (IElement element : elements) result += sizeOf(element).x;
		return result;
	}
	private static final class Line {
		private final List<IElement> left, center, right;
		private final float leftWidth, centerWidth, rightWidth, width, height;
		private Line(List<IElement> left, List<IElement> center, List<IElement> right) {
			this.left = List.copyOf(left);
			this.center = List.copyOf(center);
			this.right = List.copyOf(right);
			leftWidth = measureWidth(this.left);
			centerWidth = measureWidth(this.center);
			rightWidth = measureWidth(this.right);
			width = leftWidth + centerWidth + rightWidth;
			var lineHeight = 0F;
			for (IElement element : this.left) lineHeight = Math.max(lineHeight, sizeOf(element).y);
			for (IElement element : this.center) lineHeight = Math.max(lineHeight, sizeOf(element).y);
			for (IElement element : this.right) lineHeight = Math.max(lineHeight, sizeOf(element).y);
			height = lineHeight;
		}
		private void render(GuiGraphics gui, float x, float y, float contentRight) {
			renderAligned(gui, left, Align.LEFT, x, y, contentRight);
			renderAligned(gui, right, Align.RIGHT, contentRight - rightWidth, y, contentRight);
			var leftStart = x + leftWidth;
			var rightStart = contentRight - rightWidth;
			renderAligned(gui, center, Align.CENTER, leftStart + (rightStart - leftStart - centerWidth) / 2F, y, contentRight);
		}
		private void renderAligned(GuiGraphics gui, List<IElement> elements, Align align, float x, float y, float contentRight) {
			if (elements.isEmpty()) return;
			var total = left.size() + center.size() + right.size();
			var extendable = align == Align.LEFT && elements.size() == total;
			IElement last = elements.getLast();
			var offsetX = x;
			for (IElement element : elements) {
				Vec2 size = sizeOf(element);
				Vec2 translation = translationOf(element);
				var maxX = extendable && element == last ? contentRight : offsetX + size.x;
				element.render(gui, offsetX + translation.x, y + translation.y, maxX + translation.x, y + height + translation.y);
				offsetX += size.x;
			}
		}
	}
}
