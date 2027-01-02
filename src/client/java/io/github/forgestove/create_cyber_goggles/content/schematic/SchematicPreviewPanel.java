package io.github.forgestove.create_cyber_goggles.content.schematic;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import com.simibubi.create.content.schematics.client.SchematicRenderer;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.createmod.catnip.render.DefaultSuperRenderTypeBuffer;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;
public class SchematicPreviewPanel {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int BORDER = 1;
	private static final int CHECKER_SIZE = 10;
	private static final int CHECKER_LIGHT = 0xFF7E90BD;
	private static final int CHECKER_DARK = 0xFF6874AD;
	private static final int FRAME_OUTER_COLOR = 0xFF000000;
	private static final int FRAME_INNER_COLOR = 0xFFFFFFFF;
	private String currentFile;
	private String pendingFile;
	private long pendingSince;
	private State state = State.NONE;
	private SchematicRenderer renderer;
	private SchematicLevel schematicLevel;
	private BoundingBox frame = new BoundingBox(BlockPos.ZERO);
	private float yaw = CCGClient.config.schematic.preview.defaultYaw;
	private float pitch = CCGClient.config.schematic.preview.defaultPitch;
	private float zoom = CCGClient.config.schematic.preview.defaultZoom;
	private boolean dragging;
	private boolean wasDown;
	private double lastMouseX, lastMouseY;
	private int lastX, lastY, lastW, lastH;
	public void setSelected(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			clear();
			return;
		}
		if (fileName.equals(currentFile) || fileName.equals(pendingFile)) return;
		pendingFile = fileName;
		pendingSince = Util.getMillis();
		state = State.LOADING;
		currentFile = null;
		renderer = null;
		schematicLevel = null;
		resetView();
	}
	public void clear() {
		currentFile = null;
		pendingFile = null;
		renderer = null;
		schematicLevel = null;
		state = State.NONE;
	}
	public void resetView() {
		yaw = CCGClient.config.schematic.preview.defaultYaw;
		pitch = CCGClient.config.schematic.preview.defaultPitch;
		zoom = CCGClient.config.schematic.preview.defaultZoom;
	}
	public float yaw() {
		return yaw;
	}
	public float pitch() {
		return pitch;
	}
	public void updateMouse(double mouseX, double mouseY, boolean leftDown) {
		if (leftDown && !wasDown && isMouseOver(mouseX, mouseY)) dragging = true;
		if (!leftDown) dragging = false;
		if (dragging) {
			yaw += (float) (mouseX - lastMouseX);
			pitch = Mth.clamp(pitch + (float) (mouseY - lastMouseY), -90F, 90F);
		}
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		wasDown = leftDown;
	}
	public boolean isMouseOver(double mouseX, double mouseY) {
		return mouseX >= lastX && mouseX < lastX + lastW && mouseY >= lastY && mouseY < lastY + lastH;
	}
	public void onScroll(double scrollDelta) {
		zoom = Mth.clamp(zoom * (scrollDelta > 0 ? 1.1F : 1F / 1.1F), 0.25F, 5F);
	}
	public void render(GuiGraphics graphics, int x, int y, int w, int h) {
		int cols = Math.max(1, (w - 2 * BORDER) / CHECKER_SIZE);
		int rows = Math.max(1, (h - 2 * BORDER) / CHECKER_SIZE);
		w = cols * CHECKER_SIZE + 2 * BORDER;
		h = rows * CHECKER_SIZE + 2 * BORDER;
		lastX = x;
		lastY = y;
		lastW = w;
		lastH = h;
		tickLoad();
		int innerX = x + BORDER + 1;
		int innerY = y + BORDER + 1;
		int innerW = w - (BORDER + 1) * 2;
		int innerH = h - (BORDER + 1) * 2;
		drawCheckerboard(graphics, x + BORDER, y + BORDER, w - 2 * BORDER, h - 2 * BORDER);
		drawFrame(graphics, x, y, w, h, FRAME_OUTER_COLOR);
		drawFrame(graphics, x + BORDER, y + BORDER, w - 2 * BORDER, h - 2 * BORDER, FRAME_INNER_COLOR);
		Minecraft mc = ClientUtil.mc;
		if (state == State.OK && renderer != null && schematicLevel != null) renderPreview(graphics, innerX, innerY, innerW, innerH);
		else drawCenteredStatus(graphics, mc, innerX, innerY, innerW, innerH);
	}
	private void drawFrame(GuiGraphics graphics, int x, int y, int w, int h, int color) {
		graphics.fill(x, y, x + w, y + 1, color);
		graphics.fill(x, y + h - 1, x + w, y + h, color);
		graphics.fill(x, y, x + 1, y + h, color);
		graphics.fill(x + w - 1, y, x + w, y + h, color);
	}
	private void tickLoad() {
		int loadDelay = CCGClient.config.schematic.preview.loadDelayMs;
		if (pendingFile != null && Util.getMillis() - pendingSince >= loadDelay) build(pendingFile);
	}
	private void drawCheckerboard(GuiGraphics graphics, int x, int y, int w, int h) {
		int cols = (w + CHECKER_SIZE - 1) / CHECKER_SIZE;
		int rows = (h + CHECKER_SIZE - 1) / CHECKER_SIZE;
		for (var row = 0; row < rows; row++)
			for (var col = 0; col < cols; col++) {
				int cx = x + col * CHECKER_SIZE;
				int cy = y + row * CHECKER_SIZE;
				int cw = Math.min(CHECKER_SIZE, x + w - cx);
				int ch = Math.min(CHECKER_SIZE, y + h - cy);
				graphics.fill(cx, cy, cx + cw, cy + ch, (row + col & 1) == 0 ? CHECKER_LIGHT : CHECKER_DARK);
			}
	}
	private void renderPreview(GuiGraphics graphics, int x, int y, int w, int h) {
		float centerX = x + w / 2.0F;
		float centerY = y + h / 2.0F;
		int maxDim = Math.max(1, Math.max(frame.getXSpan(), Math.max(frame.getYSpan(), frame.getZSpan())));
		float fit = Math.min(w, h) * 0.6F;
		float scale = fit / maxDim * zoom;
		graphics.enableScissor(x, y, x + w, y + h);
		graphics.flush();
		PoseStack ms = graphics.pose();
		ms.pushPose();
		RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
		RenderSystem.enableDepthTest();
		RenderSystem.enableBlend();
		RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
		Lighting.setupFor3DItems();
		ms.translate(centerX, centerY, 350F);
		ms.scale(scale, scale, scale);
		UIRenderHelper.flipForGuiRender(ms);
		ms.mulPose(Axis.XP.rotationDegrees(pitch));
		ms.mulPose(Axis.YP.rotationDegrees(yaw));
		ms.translate(
			-(frame.minX() + frame.maxX() + 1) / 2F,
			-(frame.minY() + frame.maxY() + 1) / 2F,
			-(frame.minZ() + frame.maxZ() + 1) / 2F
		);
		SuperRenderTypeBuffer buffer = DefaultSuperRenderTypeBuffer.getInstance();
		renderer.render(ms, buffer);
		SchematicImageUtil.renderSubLevelBlockEntities(ms, buffer, schematicLevel);
		buffer.draw();
		ms.popPose();
		RenderSystem.disableDepthTest();
		RenderSystem.disableBlend();
		RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
		graphics.disableScissor();
	}
	private void drawCenteredStatus(GuiGraphics graphics, Minecraft mc, int x, int y, int w, int h) {
		Component text = state.getComponent();
		graphics.drawString(mc.font, text, x + (w - mc.font.width(text)) / 2, y + h / 2 - 4, 0xFFFFFFFF);
	}
	private void build(String fileName) {
		Minecraft mc = ClientUtil.mc;
		Level level = mc.level;
		if (level == null || mc.player == null) {
			state = State.FAILED;
			return;
		}
		currentFile = fileName;
		pendingFile = null;
		try {
			StructureTemplate template = SchematicImageUtil.loadTemplateFromSchematicName(fileName);
			Vec3i templateSize = template.getSize();
			if (templateSize.equals(Vec3i.ZERO)) {
				state = State.EMPTY;
				return;
			}
			long volume = (long) templateSize.getX() * templateSize.getY() * templateSize.getZ();
			if (volume > CCGClient.config.schematic.preview.maxBlockVolume) {
				state = State.TOO_LARGE;
				return;
			}
			var fakeSchematicLevel = new SchematicLevel(level);
			template.placeInWorld(
				fakeSchematicLevel,
				BlockPos.ZERO,
				BlockPos.ZERO,
				new StructurePlaceSettings(),
				RandomSource.create(),
				Block.UPDATE_CLIENTS
			);
			for (BlockEntity be : fakeSchematicLevel.getBlockEntities()) be.setLevel(fakeSchematicLevel);
			fixControllerBlockEntities(fakeSchematicLevel);
			SchematicImageUtil.attachSubLevels(template, fakeSchematicLevel, level);
			frame = SchematicImageUtil.frameBounds(fakeSchematicLevel);
			renderer = new SchematicRenderer(fakeSchematicLevel);
			schematicLevel = fakeSchematicLevel;
			state = State.OK;
		} catch (Exception e) {
			LOGGER.warn("Failed to build schematic preview: {}", fileName, e);
			renderer = null;
			schematicLevel = null;
			state = State.FAILED;
		}
	}
	private void fixControllerBlockEntities(SchematicLevel schematicLevel) {
		for (BlockEntity blockEntity : schematicLevel.getBlockEntities()) {
			if (!(blockEntity instanceof IMultiBlockEntityContainer multiBlock)) continue;
			BlockPos lastKnownPos = multiBlock.getLastKnownPos();
			BlockPos currentPos = blockEntity.getBlockPos();
			if (lastKnownPos == null || multiBlock.isController() || lastKnownPos.equals(currentPos)) continue;
			BlockPos adjustedController = multiBlock.getController().offset(currentPos.subtract(lastKnownPos));
			if (multiBlock instanceof SmartBlockEntity smartBlockEntity) smartBlockEntity.markVirtual();
			multiBlock.setController(adjustedController);
		}
	}
	public enum State {
		NONE,
		LOADING,
		OK,
		EMPTY,
		TOO_LARGE,
		FAILED;
		public Component getComponent() {
			return switch (this) {
				case NONE -> CCGLang.translateDirect("gui.schematicPreview.none");
				case LOADING -> CCGLang.translateDirect("gui.schematicPreview.loading");
				case OK -> CCGLang.translateDirect("gui.schematicPreview.ok");
				case EMPTY -> CCGLang.translateDirect("gui.schematicPreview.empty");
				case TOO_LARGE -> CCGLang.translateDirect("gui.schematicPreview.too_large");
				case FAILED -> CCGLang.translateDirect("gui.schematicPreview.failed");
			};
		}
	}
}
