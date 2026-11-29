package io.github.forgestove.create_cyber_goggles.content.forceOverlay;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.force.ForceGroup;
import dev.ryanhcode.sable.api.physics.force.ForceGroups;
import dev.ryanhcode.sable.api.physics.force.QueuedForceGroup.PointForce;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.simulated_team.simulated.network.packets.contraption_diagram.RequestDiagramDataPacket;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Aeronautics;
import io.github.forgestove.create_cyber_goggles.content.forceOverlay.ForceClusterer.Cluster;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
/**
 * 力覆盖层的客户端控制器。
 * <p>
 * 每个游戏刻执行射线投射以找到目标子层级，定期通过 {@link RequestDiagramDataPacket}
 * 从服务器请求力数据，并缓存接收到的聚类供渲染使用。
 */
public class ForceOverlay {
	private static @Nullable UUID targetSubLevelId;
	private static @Nullable Map<ResourceLocation, List<Cluster>> smoothedClusters;
	private static @Nullable Map<ResourceLocation, List<Cluster>> targetClusters;
	private static double lastMass;
	private static long lastHeartbeatTick = Long.MIN_VALUE;
	private static long localTick;
	private static long lastInterpolationNanos;
	private static boolean hadData;
	public static void tick(Post ignoredEvent) {
		localTick++;
		LocalPlayer player = ClientUtil.mc.player;
		ClientLevel level = ClientUtil.mc.level;
		Aeronautics.ForceOverlay forceOverlay = CCG.config.aeronautics.forceOverlay;
		if (player == null || level == null || !forceOverlay.enableForceOverlay || ClientUtil.shouldSuppressInfo()) {
			clear();
			return;
		}
		UUID newTarget = raycastTargetSubLevel(player);
		if (newTarget == null) {
			clear();
			return;
		}
		// 目标改变 → 重置状态
		if (!newTarget.equals(targetSubLevelId)) {
			targetSubLevelId = newTarget;
			smoothedClusters = null;
			targetClusters = null;
			lastMass = 0;
			lastInterpolationNanos = 0;
			hadData = false;
			lastHeartbeatTick = localTick - forceOverlay.heartbeatIntervalTicks;
		}
		// 每 N 个游戏刻请求一次数据
		if (localTick - lastHeartbeatTick >= forceOverlay.heartbeatIntervalTicks) {
			ClientUtil.sendToServer(new RequestDiagramDataPacket(newTarget));
			lastHeartbeatTick = localTick;
		}
		// 如果自上一刻以来新数据到达，则重新聚类
		if (ForceDataCache.consumeDirty()) {
			Map<ForceGroup, List<PointForce>> rawForces = ForceDataCache.getLatestForces();
			if (rawForces != null) {
				lastMass = ForceDataCache.getLatestMass();
				targetClusters = clusterAll(rawForces);
				hadData = true;
			}
		}
		// 如果未及时收到心跳响应，则使旧数据过期
		if (hadData && localTick - lastHeartbeatTick > 30) {
			smoothedClusters = null;
			targetClusters = null;
			hadData = false;
		}
	}
	private static void clear() {
		targetSubLevelId = null;
		smoothedClusters = null;
		targetClusters = null;
		lastMass = 0;
		lastInterpolationNanos = 0;
		hadData = false;
		lastHeartbeatTick = -10;
		ForceDataCache.clear();
	}
	@Nullable
	private static UUID raycastTargetSubLevel(LocalPlayer player) {
		int chunks = CCG.config.aeronautics.forceOverlay.targetingChunks;
		double maxDist = chunks * 16.0;
		HitResult hit = player.pick(maxDist, 1.0F, false);
		if (hit.getType() != Type.BLOCK) return null;
		var blockHit = (BlockHitResult) hit;
		ClientSubLevel containing = Sable.HELPER.getContainingClient(blockHit.getLocation());
		return containing != null ? containing.getUniqueId() : null;
	}
	private static Map<ResourceLocation, List<Cluster>> clusterAll(
		Map<ForceGroup, List<PointForce>> rawForces
	) {
		double angleThreshold = CCG.config.aeronautics.forceOverlay.clusterAngleRadians;
		int maxClusters = CCG.config.aeronautics.forceOverlay.maxClustersPerGroup;
		Map<ResourceLocation, List<Cluster>> next = new Object2ObjectOpenHashMap<>();
		for (Entry<ForceGroup, List<PointForce>> e : rawForces.entrySet()) {
			ResourceLocation key = ForceGroups.REGISTRY.getKey(e.getKey());
			if (key == null) continue;
			List<PointForce> forces = e.getValue();
			if (forces.isEmpty()) continue;
			List<Cluster> clusters = ForceClusterer.cluster(forces, angleThreshold, maxClusters);
			if (!clusters.isEmpty()) next.put(key, clusters);
		}
		return next;
	}
	private static Map<ResourceLocation, List<Cluster>> blendAll(
		Map<ResourceLocation, List<Cluster>> current,
		Map<ResourceLocation, List<Cluster>> target,
		double alpha
	) {
		Map<ResourceLocation, List<Cluster>> next = new Object2ObjectOpenHashMap<>();
		for (Entry<ResourceLocation, List<Cluster>> e : target.entrySet()) {
			List<Cluster> prev = current.get(e.getKey());
			next.put(e.getKey(), prev == null || prev.isEmpty() ? e.getValue() : blendClusters(e.getValue(), prev, alpha));
		}
		return next;
	}
	/** 渲染前每帧调用；按真实经过时间插值，而不是跟着 20 tick 的节拍跳。 */
	public static void interpolate() {
		if (targetClusters == null) {
			lastInterpolationNanos = 0;
			return;
		}
		long now = System.nanoTime();
		if (smoothedClusters == null || smoothedClusters == targetClusters) {
			smoothedClusters = targetClusters;
			lastInterpolationNanos = now;
			return;
		}
		if (lastInterpolationNanos == 0) {
			lastInterpolationNanos = now;
			return;
		}
		double dt = (now - lastInterpolationNanos) / 1.0E9;
		lastInterpolationNanos = now;
		if (dt <= 0) return;
		if (dt > 0.1) dt = 0.1;
		double factor = Math.clamp(CCG.config.aeronautics.forceOverlay.smoothingFactor, 0.0, 1.0);
		if (factor <= 0) return;
		double alpha = factor >= 1 ? 1 : 1 - Math.pow(1 - factor, dt * 20.0);
		smoothedClusters = blendAll(smoothedClusters, targetClusters, alpha);
	}
	private static List<Cluster> blendClusters(List<Cluster> raw, List<Cluster> prev, double alpha) {
		var used = new boolean[prev.size()];
		List<Cluster> out = new ArrayList<>(raw.size());
		for (Cluster n : raw) {
			int bestIdx = -1;
			var bestScore = -2.0; // 不设最小相似度，保证能匹配到旧簇，避免直接出现
			for (var i = 0; i < prev.size(); i++) {
				if (used[i]) continue;
				Cluster p = prev.get(i);
				double na2 = n.force().lengthSquared();
				double pa2 = p.force().lengthSquared();
				if (na2 <= 0 || pa2 <= 0) continue;
				double cos = n.force().dot(p.force()) / Math.sqrt(na2 * pa2);
				if (cos > bestScore) {
					bestScore = cos;
					bestIdx = i;
				}
			}
			if (bestIdx >= 0) {
				used[bestIdx] = true;
				Cluster p = prev.get(bestIdx);
				Vector3d pos = new Vector3d(p.pos()).lerp(n.pos(), alpha);
				Vector3d force = new Vector3d(p.force()).lerp(n.force(), alpha);
				out.add(new Cluster(pos, force, n.groupSize()));
			} else out.add(new Cluster(new Vector3d(n.pos()), new Vector3d(n.force()), n.groupSize()));
		}
		return out;
	}
	// ---- 渲染器的公共访问器 ----
	@Nullable
	public static UUID currentTarget() {
		return targetSubLevelId;
	}
	public static @Nullable String currentTargetName() {
		UUID id = targetSubLevelId;
		ClientLevel level = ClientUtil.mc.level;
		if (id == null || level == null) return null;
		SubLevelContainer container = SubLevelContainer.getContainer(level);
		if (container == null) return null;
		SubLevel subLevel = container.getSubLevel(id);
		return subLevel == null ? null : subLevel.getName();
	}
	public static double currentMass() {
		return lastMass;
	}
	public static boolean hasData() {
		return hadData && smoothedClusters != null;
	}
	@Nullable
	public static Map<ResourceLocation, List<Cluster>> smoothedClusters() {
		return smoothedClusters;
	}
}
