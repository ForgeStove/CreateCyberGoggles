package io.github.forgestove.create_cyber_goggles.content.drafting;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Schematic.DraftingView;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Vector3f;
/**
 * 对主渲染目标应用绘图视图后期处理效果。
 * <p>
 * 该效果执行：通过深度缓冲进行边缘检测、基于调色板的颜色量化与抖动、可选像素化，以及类似墨水在纸上的外观。
 */
public class DraftingViewHandler {
	private static final ResourceLocation PALETTE_TEXTURE;
	private static final ResourceLocation DITHER_TEXTURE;
	static {
		PALETTE_TEXTURE = Mods.ccg.rl("textures/effects/diagram_palette.png");
		DITHER_TEXTURE = Mods.ccg.rl("textures/effects/dither.png");
	}
	private static DraftingFramebuffer framebuffer;
	@SuppressWarnings("resource")
	public static void render(RenderLevelStageEvent event) {
		if (event.getStage() != Stage.AFTER_TRIPWIRE_BLOCKS) return;
		if (!CCG.config.schematic.draftingView.draftingViewEnabled) return;
		ShaderInstance view = DraftingShaders.draftingView();
		ShaderInstance upscale = DraftingShaders.draftingUpscale();
		if (view == null || upscale == null) return;
		RenderTarget main = ClientUtil.mc.getMainRenderTarget();
		Window window = ClientUtil.mc.getWindow();
		if (framebuffer == null) framebuffer = new DraftingFramebuffer(main.width, main.height);
		else framebuffer.resizeIfNeeded(main.width, main.height);
		DraftingView cfg = CCG.config.schematic.draftingView;
		Vector3f lineColor = unpackColor(cfg.lineColor);
		Vector3f lineShadow = unpackColor(cfg.lineShadowColor);
		var paletteOffset = (float) cfg.paletteOffset;
		boolean pixelate = cfg.pixelate;
		var pixelScale = (float) cfg.pixelScale;
		AbstractTexture palette = ClientUtil.mc.getTextureManager().getTexture(PALETTE_TEXTURE);
		AbstractTexture dither = ClientUtil.mc.getTextureManager().getTexture(DITHER_TEXTURE);
		RenderSystem.disableBlend();
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		// 将主场景通过绘图视图着色器渲染到离屏缓冲
		framebuffer.target.bindWrite(true);
		view.setSampler("DiffuseSampler0", main.getColorTextureId());
		view.setSampler("DiffuseDepthSampler", main.getDepthTextureId());
		view.setSampler("Palette", palette);
		view.setSampler("Dither", dither);
		view.safeGetUniform("LineColor").set(lineColor.x, lineColor.y, lineColor.z, 1.0F);
		view.safeGetUniform("LineShadowColor").set(lineShadow.x, lineShadow.y, lineShadow.z, 1.0F);
		view.safeGetUniform("InSize").set((float) window.getWidth(), (float) window.getHeight());
		view.safeGetUniform("PaletteOffset").set(paletteOffset);
		view.safeGetUniform("Pixelate").set(pixelate ? 1.0F : 0.0F);
		view.safeGetUniform("PixelScale").set(pixelScale);
		RenderSystem.setShader(() -> view);
		drawFullscreenTriangle();
		view.clear();
		// 将离屏缓冲复制回主渲染目标（最近邻上采样）
		main.bindWrite(true);
		upscale.setSampler("DiffuseSampler0", framebuffer.target.getColorTextureId());
		RenderSystem.setShader(() -> upscale);
		drawFullscreenTriangle();
		upscale.clear();
		RenderSystem.depthMask(true);
	}
	private static Vector3f unpackColor(int argb) {
		return new Vector3f((float) (argb >> 16 & 0xFF) / 255.0F, (float) (argb >> 8 & 0xFF) / 255.0F, (float) (argb & 0xFF) / 255.0F);
	}
	private static void drawFullscreenTriangle() {
		Tesselator tess = Tesselator.getInstance();
		BufferBuilder bb = tess.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION);
		bb.addVertex(-1.0F, -1.0F, 0.0F);
		bb.addVertex(3.0F, -1.0F, 0.0F);
		bb.addVertex(-1.0F, 3.0F, 0.0F);
		MeshData mesh = bb.buildOrThrow();
		BufferUploader.drawWithShader(mesh);
	}
}
