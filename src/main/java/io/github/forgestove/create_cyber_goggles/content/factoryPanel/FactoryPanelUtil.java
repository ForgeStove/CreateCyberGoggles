package io.github.forgestove.create_cyber_goggles.content.factoryPanel;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionPacket;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
public class FactoryPanelUtil {
	public static void rotatePanelTo(HitResult hitResult, FactoryPanelPosition from, FactoryPanelPosition target) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return;
		BlockState sourceState = level.getBlockState(from.pos());
		if (!(sourceState.getBlock() instanceof FactoryPanelBlock)) return;
		BlockState newState = facingState(sourceState, hitResult, target);
		if (sameOrientation(sourceState, newState)) return;
		ClientUtil.sendToServer(new RadialWrenchMenuSubmitPacket(target.pos(), newState));
	}
	public static BlockState facingState(BlockState base, HitResult hitResult, FactoryPanelPosition target) {
		if (!(hitResult instanceof BlockHitResult bhr)) return base;
		ClientLevel level = ClientUtil.mc.level;
		LocalPlayer player = ClientUtil.mc.player;
		if (level == null || player == null || !(base.getBlock() instanceof FactoryPanelBlock fp)) return base;
		var ctx = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, ItemStack.EMPTY, bhr);
		// 以目标位置重定向
		BlockPlaceContext targetCtx = BlockPlaceContext.at(ctx, target.pos(), bhr.getDirection());
		BlockState placed = fp.getStateForPlacement(targetCtx);
		return placed != null ? placed : base;
	}
	public static boolean sameOrientation(BlockState a, BlockState b) {
		return a.getValue(FactoryPanelBlock.FACE) == b.getValue(FactoryPanelBlock.FACE)
			&& a.getValue(FactoryPanelBlock.FACING) == b.getValue(FactoryPanelBlock.FACING);
	}
	/** 是否满足中转绕行条件：方向不同 + 目标已有仪表(gauge) + 目标槽为空 */
	public static boolean shouldDetour(FactoryPanelPosition from, FactoryPanelPosition target) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return false;
		BlockState sourceState = level.getBlockState(from.pos());
		BlockState targetState = level.getBlockState(target.pos());
		if (!(sourceState.getBlock() instanceof FactoryPanelBlock)) return false;
		if (!(targetState.getBlock() instanceof FactoryPanelBlock)) return false; // 目标须已有仪表
		if (sameOrientation(sourceState, targetState)) return false; // 方向相同无需绕行
		return targetSlotEmpty(target);
	}
	/** 目标槽是否为空(该槽无面板行为；每槽都会初始化 behaviour 对象，须以 isActive 判定真实面板) */
	public static boolean targetSlotEmpty(FactoryPanelPosition target) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return false;
		BlockEntity be = level.getBlockEntity(target.pos());
		if (!(be instanceof FactoryPanelBlockEntity fpbe)) return false;
		FactoryPanelBehaviour behaviour = fpbe.panels.get(target.slot());
		return behaviour == null || !behaviour.isActive();
	}
	public static void relocateViaDetour(FactoryPanelPosition from, FactoryPanelPosition target) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return;
		BlockState targetState = level.getBlockState(target.pos());
		if (!(targetState.getBlock() instanceof FactoryPanelBlock)) return;
		FactoryPanelPosition detour = findDetourPosition(target, targetState);
		if (detour == null) return; // 找不到可用的中转点则放弃
		ClientUtil.sendToServer(new FactoryPanelConnectionPacket(detour, from, true)); // 将源仪表移动至中转点
		ClientUtil.sendToServer(new RadialWrenchMenuSubmitPacket(detour.pos(), targetState)); // 将中转点仪表转向目标仪表方向
		ClientUtil.sendToServer(new FactoryPanelConnectionPacket(target, detour, true)); // 将中转点仪表移动至目标空槽
	}
	/** 在目标位置 26 邻域内搜索满足该位置是空气且能支撑目标方向的格作为中转点 */
	public static @Nullable FactoryPanelPosition findDetourPosition(FactoryPanelPosition target, BlockState targetState) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return null;
		BlockPos origin = target.pos();
		for (int dx = -1; dx <= 1; dx++)
			for (int dy = -1; dy <= 1; dy++)
				for (int dz = -1; dz <= 1; dz++) {
					if (dx == 0 && dy == 0 && dz == 0) continue;
					BlockPos pos = origin.offset(dx, dy, dz);
					if (!level.getBlockState(pos).isAir()) continue;
					if (targetState.canSurvive(level, pos)) return new FactoryPanelPosition(pos, target.slot());
				}
		return null;
	}
}
