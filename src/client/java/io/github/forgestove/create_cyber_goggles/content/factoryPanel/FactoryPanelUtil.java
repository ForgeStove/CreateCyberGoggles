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
import org.jspecify.annotations.Nullable;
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
		BlockPlaceContext targetCtx = BlockPlaceContext.at(ctx, target.pos(), bhr.getDirection());
		BlockState placed = fp.getStateForPlacement(targetCtx);
		return placed != null ? placed : base;
	}
	public static boolean sameOrientation(BlockState a, BlockState b) {
		return a.getValue(FactoryPanelBlock.FACE) == b.getValue(FactoryPanelBlock.FACE)
			&& a.getValue(FactoryPanelBlock.FACING) == b.getValue(FactoryPanelBlock.FACING);
	}
	public static boolean shouldDetour(FactoryPanelPosition from, FactoryPanelPosition target) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null) return false;
		BlockState sourceState = level.getBlockState(from.pos());
		BlockState targetState = level.getBlockState(target.pos());
		if (!(sourceState.getBlock() instanceof FactoryPanelBlock)) return false;
		if (!(targetState.getBlock() instanceof FactoryPanelBlock)) return false;
		if (sameOrientation(sourceState, targetState)) return false;
		return targetSlotEmpty(target);
	}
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
		if (detour == null) return;
		ClientUtil.sendToServer(new FactoryPanelConnectionPacket(detour, from, true));
		ClientUtil.sendToServer(new RadialWrenchMenuSubmitPacket(detour.pos(), targetState));
		ClientUtil.sendToServer(new FactoryPanelConnectionPacket(target, detour, true));
	}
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
