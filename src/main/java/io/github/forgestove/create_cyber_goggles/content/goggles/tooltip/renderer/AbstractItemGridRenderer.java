package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.forgestove.create_cyber_goggles.api.TooltipRenderer;
import io.github.forgestove.create_cyber_goggles.compat.fluidlogistics.PackageTankHelper;
import io.github.forgestove.create_cyber_goggles.foundation.util.AmountUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.foundation.util.NativeImageUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.SlotUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
public abstract class AbstractItemGridRenderer implements TooltipRenderer {
	public static final int PAD = 4;
	private static final ResourceLocation CONTAINER_BACKGROUND = Mods.minecraft.rl("textures/gui/container/generic_54.png");
	private static final int PANEL_TEX = 256;
	private static final int PANEL_SRC_W = 176;
	private static final int PANEL_SRC_H = 222;
	private static PanelRect cachedRect;
	private static String cachedPackId;
	private @Nullable ItemStack activeStack;
	private boolean activeBuilt;
	private @Nullable OverlayData activeData;
	public static void renderPanel(GuiGraphics gui, int width, int height) {
		PanelRect rect = getPanelRect();
		int e = PAD;
		int mw = Math.max(0, width - e * 2);
		int mh = Math.max(0, height - e * 2);
		int x0 = rect.x0();
		int y0 = rect.y0();
		int x1 = rect.x1();
		int y1 = rect.y1();
		int sw = Math.max(0, x1 - x0 - e * 2);
		blitPanelPiece(gui, rect, 0, 0, e, e, x0, y0, e, e);
		blitPanelPiece(gui, rect, width - e, 0, e, e, x1 - e, y0, e, e);
		blitPanelPiece(gui, rect, 0, height - e, e, e, x0, y1 - e, e, e);
		blitPanelPiece(gui, rect, width - e, height - e, e, e, x1 - e, y1 - e, e, e);
		blitPanelPiece(gui, rect, e, 0, mw, e, x0 + e, y0, sw, e);
		blitPanelPiece(gui, rect, e, height - e, mw, e, x0 + e, y1 - e, sw, e);
		blitPanelPiece(gui, rect, 0, e, e, mh, x0, y1 - e * 2, e, e);
		blitPanelPiece(gui, rect, width - e, e, e, mh, x1 - e, y1 - e * 2, e, e);
	}
	public static void renderTintedSlot(GuiGraphics gui, int x, int y, float r, float g, float b) {
		RenderSystem.setShaderColor(r, g, b, 1F);
		gui.blitSprite(SlotUtil.SLOT, x, y, 0, SlotUtil.SIZE, SlotUtil.SIZE);
		RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
	}
	public static @NotNull String formatFluidAmount(int amountMb) {
		if (amountMb % 1000 == 0) return amountMb / 1000 + "B";
		return BigDecimal.valueOf(amountMb).divide(BigDecimal.valueOf(1000), 1, RoundingMode.DOWN).stripTrailingZeros().toPlainString()
			+ "B";
	}
	private static PanelRect getPanelRect() {
		String packId = ClientUtil.mc.getResourceManager().getResource(CONTAINER_BACKGROUND).map(Resource::sourcePackId).orElse("");
		if (cachedRect == null || !packId.equals(cachedPackId)) {
			PanelRect rect = analyzePanelRect(packId);
			cachedRect = rect != null ? rect : new PanelRect(0, 0, PANEL_SRC_W, PANEL_SRC_H, PANEL_TEX, PANEL_TEX, packId);
			cachedPackId = packId;
		}
		return cachedRect;
	}
	private static @Nullable PanelRect analyzePanelRect(String packId) {
		Resource res = ClientUtil.mc.getResourceManager().getResource(CONTAINER_BACKGROUND).orElse(null);
		if (res == null) return null;
		try (InputStream in = res.open()) {
			NativeImage img = NativeImage.read(in);
			try (img) {
				int texW = img.getWidth();
				int texH = img.getHeight();
				int minX = texW;
				int minY = texH;
				int maxX = -1;
				int maxY = -1;
				for (var y = 0; y < texH; y++)
					for (var x = 0; x < texW; x++)
						if ((img.getPixelRGBA(x, y) >>> 24 & 0xFF) > 0) {
							if (x < minX) minX = x;
							if (y < minY) minY = y;
							if (x > maxX) maxX = x;
							if (y > maxY) maxY = y;
						}
				return maxX < 0 ? null : new PanelRect(minX, minY, maxX + 1, maxY + 1, texW, texH, packId);
			}
		} catch (IOException e) {
			return null;
		}
	}
	private static void blitPanelPiece(
		GuiGraphics gui,
		PanelRect rect,
		int x,
		int y,
		int dstW,
		int dstH,
		int srcU,
		int srcV,
		int srcW,
		int srcH
	) {
		gui.blit(CONTAINER_BACKGROUND, x, y, dstW, dstH, srcU, srcV, srcW, srcH, rect.texW(), rect.texH());
	}
	public static int resolveColumns(OverlayData data) {
		return Mth.clamp(data.columns(), 1, Math.max(1, data.items().size()));
	}
	private static int rows(int itemCount, int columns) {
		return Math.max(1, Mth.ceil((float) itemCount / columns));
	}
	protected void renderItemGrid(
		GuiGraphics gui,
		@NotNull List<ItemStack> items,
		int columns,
		int x,
		int y,
		float r,
		float g,
		float b,
		Set<Integer> zeroCountSlots
	) {
		int rows = rows(items.size(), columns);
		GridLayout layout = gridLayout(columns, rows);
		PoseStack pose = gui.pose();
		pose.pushPose();
		pose.translate(x, y, 600F);
		renderPanelBackground(gui, layout, r, g, b);
		for (var row = 0; row < rows; row++)
			for (var col = 0; col < columns; col++) {
				int itemX = layout.firstItemX() + col * layout.step();
				int itemY = layout.firstItemY() + row * layout.step();
				if (layout.slotBackground()) renderTintedSlot(gui, itemX - 1, itemY - 1, r, g, b);
				int i = row * columns + col;
				if (i >= items.size()) continue;
				ItemStack item = items.get(i);
				gui.renderItem(item, itemX, itemY);
				if (zeroCountSlots.contains(i)) gui.renderItemDecorations(ClientUtil.mc.font, item, itemX, itemY, "0");
				else if (PackageTankHelper.isCFLCompressedTank(item) && item.getCount() > 1) {
					String fluidAmount = formatFluidAmount(item.getCount());
					gui.renderItemDecorations(ClientUtil.mc.font, item, itemX, itemY, fluidAmount);
				} else {
					String text = item.getCount() > 1 ? AmountUtil.formatItemCountIfEnabled(item.getCount()) : null;
					gui.renderItemDecorations(ClientUtil.mc.font, item, itemX, itemY, text);
				}
			}
		pose.popPose();
	}
	protected void renderPanelBackground(GuiGraphics gui, GridLayout layout, float r, float g, float b) {
		if (ClientUtil.mc.getResourceManager()
			.getResource(CONTAINER_BACKGROUND)
			.flatMap(Resource::knownPackInfo)
			.filter(BuiltInPackSource.CORE_PACK_INFO::equals)
			.isEmpty()) {
			renderPanel(gui, layout.width(), layout.height());
			return;
		}
		RenderSystem.setShaderColor(r, g, b, 1);
		renderPanel(gui, layout.width(), layout.height());
		RenderSystem.setShaderColor(1, 1, 1, 1);
	}
	protected GridLayout gridLayout(int columns, int rows) {
		return new GridLayout(
			columns * SlotUtil.SIZE + PAD * 2,
			rows * SlotUtil.SIZE + PAD * 2,
			columns,
			rows,
			PAD + 1,
			PAD + 1,
			SlotUtil.SIZE,
			true
		);
	}
	@Override
	public void begin(ItemStack stack) {
		activeStack = stack;
		activeBuilt = false;
		activeData = null;
	}
	@Override
	public void end() {
		activeStack = null;
		activeBuilt = false;
		activeData = null;
	}
	@Override
	public int width(ItemStack stack) {
		OverlayData data = getData(stack);
		if (data == null) return 0;
		int columns = resolveColumns(data);
		return gridLayout(columns, rows(data.items().size(), columns)).width();
	}
	@Override
	public int height(ItemStack stack) {
		OverlayData data = getData(stack);
		if (data == null) return 0;
		int columns = resolveColumns(data);
		return gridLayout(columns, rows(data.items().size(), columns)).height();
	}
	@Override
	public void render(GuiGraphics gui, ItemStack stack, int x, int y) {
		OverlayData data = getData(stack);
		if (data == null) return;
		Color color = NativeImageUtil.getColor(stack);
		float r = color.getRed() / 255F;
		float g = color.getGreen() / 255F;
		float b = color.getBlue() / 255F;
		int cols = resolveColumns(data);
		renderItemGrid(gui, data.items, cols, x, y, r, g, b, data.zeroCountSlots);
	}
	protected @Nullable OverlayData getData(ItemStack stack) {
		if (activeBuilt && stack == activeStack) return activeData;
		OverlayData data = buildItemGrid(stack);
		OverlayData result = data == null || data.items().isEmpty() ? null : data;
		if (stack == activeStack) {
			activeBuilt = true;
			activeData = result;
		}
		return result;
	}
	public abstract @Nullable OverlayData buildItemGrid(ItemStack stack);
	private record PanelRect(int x0, int y0, int x1, int y1, int texW, int texH, String packId) {}
	protected record GridLayout(
		int width,
		int height,
		int columns,
		int rows,
		int firstItemX,
		int firstItemY,
		int step,
		boolean slotBackground
	) {}
	public record OverlayData(List<ItemStack> items, int columns, Set<Integer> zeroCountSlots) {
		public OverlayData(List<ItemStack> items, int columns) {
			this(items, columns, Set.of());
		}
	}
}
