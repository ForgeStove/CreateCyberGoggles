package io.github.forgestove.create_cyber_goggles.foundation.gui;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
public record SlicedPanel(
	ResourceLocation sprite,
	int textureWidth,
	int textureHeight,
	Frame frame,
	Row topRow,
	Row middleRow,
	Row bottomRow,
	Cell cell,
	int itemX,
	int itemY
) {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final Map<ResourceLocation, Optional<SlicedPanel>> CACHE = new HashMap<>();
	private static final int LINE = 1;
	public static void register(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener((ResourceManagerReloadListener) manager -> CACHE.clear());
	}
	public static @Nullable SlicedPanel of(ResourceLocation sprite) {
		return CACHE.computeIfAbsent(sprite, SlicedPanel::load).orElse(null);
	}
	@SuppressWarnings("resource")
	private static Optional<SlicedPanel> load(ResourceLocation sprite) {
		ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
			sprite.getNamespace(),
			"textures/gui/sprites/" + sprite.getPath() + ".png"
		);
		Resource resource = ClientUtil.mc.getResourceManager().getResource(texture).orElse(null);
		if (resource == null) return Optional.empty();
		try {
			Data data = resource.metadata().getSection(Data.SERIALIZER).orElse(null);
			if (data == null) return Optional.empty();
			SpriteContents contents = ClientUtil.mc.getGuiSprites().getSprite(sprite).contents();
			return Optional.of(data.toPanel(sprite, contents.width(), contents.height()));
		} catch (Exception e) {
			LOGGER.warn("panel: failed to load metadata for {}", sprite, e);
			return Optional.empty();
		}
	}
	public int width(int columns) {
		return frame.left() + columns * cell.step() + LINE + frame.right();
	}
	public int height(int rows) {
		if (rows <= 1) return frame.top() + topRow.height() + frame.bottom();
		return frame.top() + topRow.height() + (rows - 2) * middleRow.height() + bottomRow.height() + frame.bottom();
	}
	public void render(GuiGraphics gui, int columns, int rows) {
		int gridWidth = columns * cell.step() + LINE;
		var y = 0;
		renderEdge(gui, y, 0, frame.top(), gridWidth);
		y += frame.top();
		renderCells(gui, y, topRow, columns);
		y += topRow.height();
		for (var row = 1; row < rows - 1; row++) {
			renderCells(gui, y, middleRow, columns);
			y += middleRow.height();
		}
		if (rows > 1) {
			renderCells(gui, y, bottomRow, columns);
			y += bottomRow.height();
		}
		renderEdge(gui, y, textureHeight - frame.bottom(), frame.bottom(), gridWidth);
	}
	private void renderCells(GuiGraphics gui, int y, Row row, int columns) {
		blit(gui, 0, row.v(), frame.left(), row.height(), 0, y);
		for (var i = 0; i < columns; i++)
			blit(gui, cell.u(), row.v(), cell.step(), row.height(), frame.left() + i * cell.step(), y);
		blit(gui, cell.u() + cell.step(), row.v(), LINE, row.height(), frame.left() + columns * cell.step(), y);
		blit(gui, textureWidth - frame.right(), row.v(), frame.right(), row.height(), frame.left() + columns * cell.step() + LINE, y);
	}
	private void renderEdge(GuiGraphics gui, int y, int v, int h, int gridWidth) {
		blit(gui, 0, v, frame.left(), h, 0, y);
		int edgeWidth = textureWidth - frame.left() - frame.right();
		for (var x = 0; x < gridWidth; x += edgeWidth)
			blit(gui, frame.left(), v, Math.min(edgeWidth, gridWidth - x), h, frame.left() + x, y);
		blit(gui, textureWidth - frame.right(), v, frame.right(), h, frame.left() + gridWidth, y);
	}
	private void blit(GuiGraphics gui, int u, int v, int w, int h, int x, int y) {
		gui.blitSprite(sprite, textureWidth, textureHeight, u, v, x, y, w, h);
	}
	public record Frame(int left, int right, int top, int bottom) {}
	public record Row(int v, int height) {}
	public record Cell(int u, int step) {}
	public record Data(Frame frame, Row topRow, Row middleRow, Row bottomRow, Cell cell, int itemX, int itemY) {
		public static final MetadataSectionSerializer<Data> SERIALIZER = new MetadataSectionSerializer<>() {
			@Override
			public @NotNull String getMetadataSectionName() {
				return "panel";
			}
			@Override
			public @NotNull Data fromJson(@NotNull JsonObject json) {
				JsonObject frame = GsonHelper.getAsJsonObject(json, "frame");
				JsonObject rows = GsonHelper.getAsJsonObject(json, "rows");
				JsonObject cell = GsonHelper.getAsJsonObject(json, "cell");
				JsonObject item = GsonHelper.getAsJsonObject(json, "item");
				return new Data(
					new Frame(
						GsonHelper.getAsInt(frame, "left"),
						GsonHelper.getAsInt(frame, "right"),
						GsonHelper.getAsInt(frame, "top"),
						GsonHelper.getAsInt(frame, "bottom")
					),
					row(rows, "top"),
					row(rows, "middle"),
					row(rows, "bottom"),
					new Cell(GsonHelper.getAsInt(cell, "u"), GsonHelper.getAsInt(cell, "step")),
					GsonHelper.getAsInt(item, "x"),
					GsonHelper.getAsInt(item, "y")
				);
			}
			private Row row(JsonObject rows, String key) {
				JsonObject row = GsonHelper.getAsJsonObject(rows, key);
				return new Row(GsonHelper.getAsInt(row, "v"), GsonHelper.getAsInt(row, "height"));
			}
		};
		public SlicedPanel toPanel(ResourceLocation sprite, int textureWidth, int textureHeight) {
			return new SlicedPanel(sprite, textureWidth, textureHeight, frame, topRow, middleRow, bottomRow, cell, itemX, itemY);
		}
	}
}
