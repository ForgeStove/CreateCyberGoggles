package io.github.forgestove.create_cyber_goggles.foundation.util;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import org.jetbrains.annotations.NotNull;
public class CommonUtil {
	public static boolean isServer() {
		return !isClient();
	}
	public static boolean isClient() {
		return EffectiveSide.get().isClient();
	}
	@SuppressWarnings("removal")
	public static @NotNull ResourceLocation getRes(String namespace, String path) {
		return new ResourceLocation(namespace, path);
	}
	/** 混合两种RGB颜色，取各通道平均值，忽略透明度 */
	public static int blendColors(int color1, int color2) {
		int r1 = color1 >> 16 & 0xFF;
		int g1 = color1 >> 8 & 0xFF;
		int b1 = color1 & 0xFF;
		int r2 = color2 >> 16 & 0xFF;
		int g2 = color2 >> 8 & 0xFF;
		int b2 = color2 & 0xFF;
		int r = (r1 + r2) / 2;
		int g = (g1 + g2) / 2;
		int b = (b1 + b2) / 2;
		return r << 16 | g << 8 | b;
	}
}
