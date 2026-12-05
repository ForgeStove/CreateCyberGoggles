package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
public class OverlayManager {
	public static int upperBottom, prevUpperBottom;
	public static void clearFrame() {
		prevUpperBottom = upperBottom;
		upperBottom = 0;
	}
}
