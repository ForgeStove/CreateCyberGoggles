package io.github.forgestove.create_cyber_goggles.foundation.events;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ContraptionRotationTracker;
import net.minecraft.util.Mth;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
public class ContraptionRotationEvents {
	public static void onClientTick(ClientTickEvent event) {
		if (event.phase != Phase.END) return;
		var player = ClientUtil.mc.player;
		if (player == null) return;
		ContraptionRotationTracker.refreshPose(player);
		if (!CCG.config.misc.followContraptionRotation) {
			ContraptionRotationTracker.reset();
			return;
		}
		var delta = ContraptionRotationTracker.delta();
		if (delta == null) return;
		float yawDelta = -Mth.wrapDegrees((float) Math.toDegrees(2.0 * Math.atan2(delta.y, delta.w)));
		if (Math.abs(yawDelta) < 1.0E-3F) return;
		float newYaw = player.getYRot() + yawDelta;
		player.setYRot(newYaw);
		player.yHeadRot = newYaw;
		player.yBodyRot += yawDelta;
	}
}
