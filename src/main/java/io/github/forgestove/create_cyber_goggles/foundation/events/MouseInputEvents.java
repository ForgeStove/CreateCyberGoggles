package io.github.forgestove.create_cyber_goggles.foundation.events;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import org.lwjgl.glfw.GLFW;
public class MouseInputEvents {
	private static final int MAX_QUEUED_CLICKS = 2;
	private static final int CLICK_TIMEOUT_TICKS = 20;
	private static int pendingClicks;
	private static int availableClicks;
	private static int idleTicks;
	public static void mouseButton(Pre event) {
		if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.getAction() != GLFW.GLFW_PRESS) return;
		if (ClientUtil.mc.screen != null || ClientUtil.mc.getOverlay() != null) return;
		pendingClicks++;
	}
	public static void tick(ClientTickEvent event) {
		if (event.phase != Phase.START) return;
		if (pendingClicks > 0) idleTicks = 0;
		availableClicks = Math.min(availableClicks + pendingClicks, MAX_QUEUED_CLICKS);
		pendingClicks = 0;
		if (availableClicks == 0) idleTicks = 0;
		else if (++idleTicks > CLICK_TIMEOUT_TICKS) {
			availableClicks = 0;
			idleTicks = 0;
		}
	}
	public static boolean consumeClick() {
		if (availableClicks <= 0) return false;
		availableClicks--;
		idleTicks = 0;
		return true;
	}
}
