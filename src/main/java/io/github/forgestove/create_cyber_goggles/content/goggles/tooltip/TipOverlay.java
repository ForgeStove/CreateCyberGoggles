package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import org.jetbrains.annotations.NotNull;

import java.util.List;
public class TipOverlay {
	public static List<MutableComponent> lastTip;
	public static int hoverTicks;
	public static int deltaX, deltaY;
	public static void register(@NotNull RegisterGuiOverlaysEvent event) {
		event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "tip_overlay", TipOverlay::renderOverlay);
	}
	public static void renderOverlay(ForgeGui forgeGui, GuiGraphics gui, float partialTick, int screenWidth, int screenHeight) {
		if (ClientUtil.mc.options.hideGui) return;
		if (hoverTicks == 0 || lastTip == null) return;
		int x = gui.guiWidth() / 2 + deltaX;
		int y = gui.guiHeight() - 75 - lastTip.size() * 12 + deltaY;
		float alpha = hoverTicks > 5 ? (11 - hoverTicks) / 5F : Math.min(1, hoverTicks / 5F);
		Color color = new Color(0xFFFFFF).setAlpha(alpha);
		Color titleColor = new Color(0xFBDC7D).setAlpha(alpha);
		var i = 0;
		for (MutableComponent component : lastTip) {
			gui.drawString(
				ClientUtil.mc.font,
				component,
				x - ClientUtil.mc.font.width(component) / 2,
				y + i * 12,
				(i == 0 ? titleColor : color).getRGB()
			);
			i++;
		}
	}
	public static void show(List<MutableComponent> tip) {
		show(tip, 0, 0);
	}
	/**
	 * 每次滴答发生时，此方法应在{@link TipOverlay#tick(ClientTickEvent)}之前运行
	 * <p>
	 * 以确保{@link TipOverlay#hoverTicks}的状态正确更新。
	 */
	public static void show(List<MutableComponent> tip, int x, int y) {
		if (ClientUtil.mc.screen != null || ClientUtil.hasActivedValueBox()) return;
		hoverTicks = hoverTicks == 0 ? 11 : Math.max(hoverTicks, 6);
		lastTip = tip;
		deltaX = x;
		deltaY = y;
	}
	public static void tick(ClientTickEvent event) {
		if (event.phase != Phase.END) return;
		if (hoverTicks > 0) hoverTicks--;
	}
}
