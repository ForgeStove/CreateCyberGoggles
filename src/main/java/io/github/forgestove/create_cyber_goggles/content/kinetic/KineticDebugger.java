package io.github.forgestove.create_cyber_goggles.content.kinetic;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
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
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import org.jetbrains.annotations.NotNull;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.List;
public class KineticDebugger {
	public static BlockPos lastSource;
	public static List<BlockPos> cachedKBEPath;
	public static void tick(ClientTickEvent event) {
		if (event.phase != Phase.END) return;
		if (!CCG.config.outliner.rainbowDebug) return;
		if (ClientUtil.shouldSuppressInfo()) return;
		if (ClientUtil.mc.isPaused() || ClientUtil.isInGUI() || ClientUtil.mc.level == null) return;
		KineticBlockEntity kbe = ClientUtil.getBlockEntity(KineticBlockEntity.class);
		if (kbe == null) return;
		renderAxisLine(kbe);
		updateKBEPath(ClientUtil.mc.level, kbe);
		renderKineticPath(cachedKBEPath, ClientUtil.mc.level.getGameTime());
	}
	/**
	 * 渲染动力方块的旋转轴线。
	 *
	 * @param kbe 目标动力方块实体
	 */
	public static void renderAxisLine(@NotNull KineticBlockEntity kbe) {
		BlockState state = kbe.getBlockState();
		if (!(state.getBlock() instanceof IRotate iRotate)) return;
		Vec3 vec = Vec3.atLowerCornerOf(Direction.get(AxisDirection.POSITIVE, iRotate.getRotationAxis(state)).getNormal());
		Vec3 center = VecHelper.getCenterOf(kbe.getBlockPos());
		ClientUtil.outliner.showLine("RotationAxis", center.add(vec), center.subtract(vec)).lineWidth(1 / 8F);
	}
	/**
	 * 更新并缓存当前选中动力方块实体的动力来源链路。
	 * <p>
	 * 如果选中的实体发生变化或缓存无效，则会重新构建链表，链表中的每个节点代表一个动力方块实体的坐标，
	 * 顺序为从动力源到当前选中实体。只存坐标避免静态引用持有方块实体（及整个世界）。
	 *
	 * @param level 当前客户端世界
	 * @param kbe   当前选中的动力方块实体
	 */
	public static void updateKBEPath(ClientLevel level, @NotNull KineticBlockEntity kbe) {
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
	/**
	 * 渲染整个动力链路，包括每个节点的包围盒轮廓和节点间的连线。
	 * <p>
	 * 仅在节点或连线在视锥体内时才进行渲染，以提升性能。方块实体按坐标现取，已被破坏或区块卸载时跳过。
	 *
	 * @param kbePath 动力链路节点坐标列表（从源到目标）
	 * @param time    当前时间戳
	 */
	public static void renderKineticPath(@NotNull List<BlockPos> kbePath, long time) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return;
		Frustum frustum = ClientUtil.mc.levelRenderer.getFrustum();
		for (var depth = 0; depth < kbePath.size(); depth++) {
			BlockPos blockPos = kbePath.get(depth);
			if (!(level.getBlockEntity(blockPos) instanceof KineticBlockEntity nodeBE)) continue;
			// 渲染前判断包围盒是否在视锥体内
			int rgb = getRainbowColor(depth, time);
			if (isAABBInFrustum(nodeBE, frustum)) renderOutline(nodeBE, depth, rgb);
			// 连线渲染时也判断两端是否有一端在视锥体内，否则跳过
			if (nodeBE.source == null) continue;
			if (isLineInFrustum(blockPos, nodeBE.source, frustum)) renderKineticLine(nodeBE, depth, rgb);
		}
	}
	/**
	 * 根据链路深度和时间生成彩虹色。
	 *
	 * @param depth 链路深度
	 * @param time  当前时间戳
	 * @return RGB 颜色值
	 */
	public static int getRainbowColor(int depth, long time) {
		return Color.HSBtoRGB(1.0F - (depth * 0.05F - (time % 50L) / 50F) % 1.0F, 0.8F, 1.0F);
	}
	/**
	 * 判断包围盒是否在视锥体内。
	 *
	 * @param kbe     动力方块实体
	 * @param frustum 视锥体
	 * @return 包围盒是否可见
	 */
	public static boolean isAABBInFrustum(@NotNull KineticBlockEntity kbe, Frustum frustum) {
		if (ClientUtil.mc.level == null) return false;
		BlockPos pos = kbe.getBlockPos();
		VoxelShape shape = ClientUtil.mc.level.getBlockState(pos).getBlockSupportShape(ClientUtil.mc.level, pos);
		if (shape.isEmpty()) return false;
		return frustum.isVisible(shape.bounds().move(pos));
	}
	/**
	 * 渲染指定{@link KineticBlockEntity}的包围盒轮廓。
	 *
	 * @param kbe   目标动力方块实体
	 * @param depth 链路深度
	 * @param rgb   轮廓的RGB颜色值
	 */
	public static void renderOutline(@NotNull KineticBlockEntity kbe, int depth, int rgb) {
		if (kbe.getTheoreticalSpeed() == 0) return;
		BlockPos blockPos = kbe.getBlockPos();
		ClientUtil.outliner.chaseAABB("KineticOutline" + depth, ClientUtil.getBounds(blockPos)).lineWidth(1 / 16F).colored(rgb);
	}
	/**
	 * 判断线段是否在视锥体内。
	 *
	 * @param start   起点
	 * @param end     终点
	 * @param frustum 视锥体
	 * @return 线段是否可见
	 */
	public static boolean isLineInFrustum(Vec3i start, Vec3i end, @NotNull Frustum frustum) {
		return frustum.isVisible(new AABB(VecHelper.getCenterOf(start), VecHelper.getCenterOf(end)));
	}
	/**
	 * 渲染动力链路的连线（非直接相邻）。
	 *
	 * @param kbe   当前动力方块实体
	 * @param depth 链路深度
	 * @param rgb   线条颜色
	 */
	public static void renderKineticLine(@NotNull KineticBlockEntity kbe, int depth, int rgb) {
		if (kbe.source == null) return;
		BlockPos start = kbe.getBlockPos();
		BlockPos end = kbe.source;
		if (start.distManhattan(end) == 1) return;
		ClientUtil.outliner.showLine("KineticLine" + depth, VecHelper.getCenterOf(start), VecHelper.getCenterOf(end))
			.lineWidth(1 / 8F)
			.colored(rgb);
	}
}
