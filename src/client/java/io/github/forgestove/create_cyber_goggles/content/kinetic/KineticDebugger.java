package io.github.forgestove.create_cyber_goggles.content.kinetic;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.jspecify.annotations.NonNull;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.List;
public class KineticDebugger {
	public static BlockPos lastSource;
	public static List<BlockPos> cachedKBEPath;
	public static void tick(Post ignoredEvent) {
		if (!CCGClient.config.outliner.rainbowDebug) return;
		if (ClientUtil.shouldSuppressInfo()) return;
		if (ClientUtil.mc.isPaused() || ClientUtil.isInGUI() || ClientUtil.mc.level == null) return;
		KineticBlockEntity kbe = ClientUtil.getBlockEntity(KineticBlockEntity.class);
		if (kbe == null) return;
		renderAxisLine(kbe);
		updateKBEPath(ClientUtil.mc.level, kbe);
		renderKineticPath(cachedKBEPath, ClientUtil.mc.level.getGameTime());
	}
	public static void renderAxisLine(@NonNull KineticBlockEntity kbe) {
		BlockState state = kbe.getBlockState();
		if (!(state.getBlock() instanceof IRotate iRotate)) return;
		Vec3 vec = Vec3.atLowerCornerOf(Direction.get(AxisDirection.POSITIVE, iRotate.getRotationAxis(state)).getNormal());
		Vec3 center = VecHelper.getCenterOf(kbe.getBlockPos());
		ClientUtil.outliner.showLine("RotationAxis", center.add(vec), center.subtract(vec)).lineWidth(1 / 8F);
	}
	public static void updateKBEPath(ClientLevel level, @NonNull KineticBlockEntity kbe) {
		if (kbe.source == lastSource && cachedKBEPath != null) return;
		var kbePath = new ArrayDeque<BlockPos>();
		KineticBlockEntity currentBE = kbe;
		while (currentBE != null) {
			kbePath.addFirst(currentBE.getBlockPos());
			if (currentBE.source == null) break;
			currentBE = level.getBlockEntity(currentBE.source) instanceof KineticBlockEntity kbeSource ? kbeSource : null;
		}
		cachedKBEPath = List.copyOf(kbePath);
		lastSource = kbe.source;
	}
	public static void renderKineticPath(@NonNull List<BlockPos> kbePath, long time) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return;
		Frustum frustum = ClientUtil.mc.levelRenderer.getFrustum();
		for (var depth = 0; depth < kbePath.size(); depth++) {
			BlockPos blockPos = kbePath.get(depth);
			if (!(level.getBlockEntity(blockPos) instanceof KineticBlockEntity nodeBE)) continue;
			int rgb = getRainbowColor(depth, time);
			if (isAABBInFrustum(nodeBE, frustum)) renderOutline(nodeBE, depth, rgb);
			if (nodeBE.source == null) continue;
			if (isLineInFrustum(blockPos, nodeBE.source, frustum)) renderKineticLine(nodeBE, depth, rgb);
		}
	}
	public static int getRainbowColor(int depth, long time) {
		return Color.HSBtoRGB(1.0F - (depth * 0.05F - (time % 50L) / 50F) % 1.0F, 0.8F, 1.0F);
	}
	public static boolean isAABBInFrustum(@NonNull KineticBlockEntity kbe, Frustum frustum) {
		if (ClientUtil.mc.level == null) return false;
		BlockPos pos = kbe.getBlockPos();
		VoxelShape shape = ClientUtil.mc.level.getBlockState(pos).getBlockSupportShape(ClientUtil.mc.level, pos);
		if (shape.isEmpty()) return false;
		return frustum.isVisible(shape.bounds().move(pos));
	}
	public static void renderOutline(@NonNull KineticBlockEntity kbe, int depth, int rgb) {
		if (kbe.getTheoreticalSpeed() == 0) return;
		BlockPos blockPos = kbe.getBlockPos();
		ClientUtil.outliner.chaseAABB("KineticOutline" + depth, ClientUtil.getBounds(blockPos)).lineWidth(1 / 16F).colored(rgb);
	}
	public static boolean isLineInFrustum(Vec3i start, Vec3i end, @NonNull Frustum frustum) {
		return frustum.isVisible(new AABB(VecHelper.getCenterOf(start), VecHelper.getCenterOf(end)));
	}
	public static void renderKineticLine(@NonNull KineticBlockEntity kbe, int depth, int rgb) {
		if (kbe.source == null) return;
		BlockPos start = kbe.getBlockPos();
		BlockPos end = kbe.source;
		if (start.distManhattan(end) == 1) return;
		ClientUtil.outliner.showLine("KineticLine" + depth, VecHelper.getCenterOf(start), VecHelper.getCenterOf(end)).lineWidth(1 / 8F)
			.colored(rgb);
	}
}
