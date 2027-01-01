package io.github.forgestove.create_cyber_goggles.foundation.util;
import net.neoforged.fml.util.thread.EffectiveSide;
public class CommonUtil {
	public static boolean isServer() {
		return !isClient();
	}
	public static boolean isClient() {
		return EffectiveSide.get().isClient();
	}
}
