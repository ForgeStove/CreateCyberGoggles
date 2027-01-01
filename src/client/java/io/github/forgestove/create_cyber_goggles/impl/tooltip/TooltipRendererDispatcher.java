package io.github.forgestove.create_cyber_goggles.impl.tooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import io.github.forgestove.create_cyber_goggles.api.TooltipRenderer;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.OverlayLayoutManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
public class TooltipRendererDispatcher {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int ABOVE_X_OFFSET = 4;
	private static final int ABOVE_GAP = 6;
	private static final List<TooltipRenderer> RENDERERS = new ArrayList<>();
	static {
		String annoName = AutoTooltipRenderer.class.getName();
		ModList.get().getAllScanData().forEach(scanData -> scanData.getAnnotations().forEach(annoData -> {
			if (annoName.equals(annoData.annotationType().getClassName())) try {
				Class<?> clazz = Class.forName(annoData.memberName());
				if (TooltipRenderer.class.isAssignableFrom(clazz))
					RENDERERS.add((TooltipRenderer) clazz.getDeclaredConstructor().newInstance());
			} catch (Exception e) {
				LOGGER.error("Failed to load tooltip renderer: {}", annoData.memberName(), e);
			}
		}));
	}
	public static @Nullable Session open(@NonNull ItemStack stack) {
		TooltipRenderer renderer = find(stack);
		if (renderer == null) return null;
		renderer.begin(stack);
		if (!renderer.canRender(stack)) {
			renderer.end();
			return null;
		}
		return new Session(renderer, stack, renderer.width(stack), renderer.height(stack));
	}
	public static @Nullable TooltipRenderer find(@NonNull ItemStack stack) {
		for (TooltipRenderer renderer : RENDERERS) if (renderer.supports(stack)) return renderer;
		return null;
	}
	public static boolean render(GuiGraphics gui, @NonNull ItemStack stack, int x, int y) {
		try (Session session = open(stack)) {
			if (session == null) return false;
			session.render(gui, x, y);
			return true;
		}
	}
	public static class Session implements AutoCloseable {
		private final TooltipRenderer renderer;
		private final ItemStack stack;
		private final int width, height;
		private Session(TooltipRenderer renderer, ItemStack stack, int width, int height) {
			this.renderer = renderer;
			this.stack = stack;
			this.width = width;
			this.height = height;
		}
		public int width() {
			return width;
		}
		public int height() {
			return height;
		}
		public void render(GuiGraphics gui, int x, int y) {
			PoseStack pose = gui.pose();
			pose.pushPose();
			renderer.render(gui, stack, x, y);
			pose.popPose();
		}
		public void renderAbove(GuiGraphics gui, int tooltipX, int tooltipY) {
			int x = Mth.clamp(tooltipX - ABOVE_X_OFFSET, 0, Math.max(0, gui.guiWidth() - width));
			int y = Mth.clamp(tooltipY - height - ABOVE_GAP, 0, Math.max(0, gui.guiHeight() - height));
			render(gui, x, y);
			OverlayLayoutManager.INSTANCE.reserve(x, y, width, height);
		}
		@Override
		public void close() {
			renderer.end();
		}
	}
}
