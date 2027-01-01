package io.github.forgestove.create_cyber_goggles.content.forceOverlay;
import dev.ryanhcode.sable.api.physics.force.ForceGroup;
import dev.ryanhcode.sable.api.physics.force.QueuedForceGroup.PointForce;
import dev.simulated_team.simulated.network.packets.contraption_diagram.DiagramDataPacket;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
public class ForceDataCache {
	private static volatile DiagramDataPacket latestPacket;
	private static volatile boolean dirty;
	public static void set(DiagramDataPacket packet) {
		latestPacket = packet;
		dirty = true;
	}
	public static boolean consumeDirty() {
		boolean d = dirty;
		dirty = false;
		return d;
	}
	@Nullable
	public static Map<ForceGroup, List<PointForce>> getLatestForces() {
		return latestPacket.forces();
	}
	public static double getLatestMass() {
		return latestPacket.mass();
	}
	public static void clear() {
		latestPacket = null;
		dirty = false;
	}
}
