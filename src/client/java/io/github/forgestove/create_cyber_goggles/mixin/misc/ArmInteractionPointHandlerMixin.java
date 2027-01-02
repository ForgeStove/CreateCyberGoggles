package io.github.forgestove.create_cyber_goggles.mixin.misc;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointHandler;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.data.Couple;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
@Mixin(ArmInteractionPointHandler.class)
public class ArmInteractionPointHandlerMixin {
	@Shadow static List<ArmInteractionPoint> currentSelection;
	@Shadow static ItemStack currentItem;
	@Unique private static long ccg$rangeCacheKey = Long.MIN_VALUE;
	@Unique private static Couple<List<BlockPos>> ccg$cachedRangeHints = Couple.create(ArrayList::new);
	@WrapOperation(
		method = "flushSettings",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerThan(Lnet/minecraft/core/Vec3i;D)Z")
	)
	private static boolean flushSettings(BlockPos instance, Vec3i vector, double distance, Operation<Boolean> original) {
		return CCGClient.config.requests.removeMechanicalArmLimit || original.call(instance, vector, distance);
	}
	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Ljava/util/List;clear()V"))
	private static void preventSelectionDiscardOnArmSwitch(List<?> instance, Operation<Void> original) {
		if (CCGClient.config.misc.preventSelectionDiscard) return;
		original.call(instance);
	}
	@Inject(method = "tick", at = @At("TAIL"))
	private static void renderPlacementPreviewConnections(CallbackInfo ci) {
		if (!CCGClient.config.outliner.betterLine) return;
		if (currentItem != null && currentSelection != null && !currentSelection.isEmpty()) {
			LocalPlayer player = ClientUtil.mc.player;
			HitResult hit = ClientUtil.mc.hitResult;
			if (player != null
				&& player.isShiftKeyDown()
				&& (hit == null || hit.getType() == Type.MISS)
				&& ClientUtil.mc.options.keyUse.isDown()) {
				player.swing(InteractionHand.MAIN_HAND);
				currentSelection.clear();
				return;
			}
		}
		if (currentItem == null || currentSelection == null || currentSelection.isEmpty()) return;
		HitResult hit = ClientUtil.mc.hitResult;
		if (!(hit instanceof BlockHitResult blockHit)) return;
		if (ClientUtil.mc.level == null) return;
		BlockPos pos = blockHit.getBlockPos();
		if (!ClientUtil.mc.level.getBlockState(pos).canBeReplaced()) pos = pos.relative(blockHit.getDirection());
		Vec3 source = Vec3.atCenterOf(pos);
		var allClose = true;
		boolean removeLimit = CCGClient.config.requests.removeMechanicalArmLimit;
		for (var i = 0; i < currentSelection.size(); i++) {
			ArmInteractionPoint point = currentSelection.get(i);
			if (point == null || !point.isValid()) continue;
			Vec3 target = Vec3.atCenterOf(point.getPos());
			boolean close = removeLimit || point.getPos().closerThan(pos, ArmBlockEntity.getRange());
			if (!close) allClose = false;
			ClientUtil.outliner.showLine("MechanicalArmPlacementPreview" + i, source, target).lineWidth(1 / 16F)
				.colored(close ? 0x9ede73 : 0xff7171);
		}
		if (ClientUtil.mc.level.getBlockState(pos).canBeReplaced())
			ClientUtil.outliner.chaseAABB("MechanicalArmPos", new AABB(pos).contract(0, 1, 0).deflate(0.125, 0, 0.125)).lineWidth(1 / 16F)
				.colored(allClose ? 0x9ede73 : 0xff7171);
		if (removeLimit) return;
		Couple<List<BlockPos>> hints = ccg$getRangeHints(pos.getY());
		if (hints == null) return;
		ClientUtil.outliner.showCluster("MechanicalArmConnectableRange", hints.getFirst())
			.withFaceTexture(AllSpecialTextures.THIN_CHECKERED)
			.colored(0x9ede73)
			.lineWidth(0);
		ClientUtil.outliner.showCluster("MechanicalArmNonConnectableRange", hints.getSecond())
			.withFaceTexture(AllSpecialTextures.THIN_CHECKERED)
			.colored(0xff7171)
			.lineWidth(0);
	}
	@Unique
	private static Couple<List<BlockPos>> ccg$getRangeHints(int yLevel) {
		long key = ArmBlockEntity.getRange() * 31L + yLevel;
		for (ArmInteractionPoint point : currentSelection) {
			if (point == null || !point.isValid()) continue;
			key = key * 31L + point.getPos().asLong();
		}
		if (key == ccg$rangeCacheKey) return ccg$cachedRangeHints;
		ccg$rangeCacheKey = key;
		int range = ArmBlockEntity.getRange();
		int minX = Integer.MIN_VALUE;
		int maxX = Integer.MAX_VALUE;
		int minZ = Integer.MIN_VALUE;
		int maxZ = Integer.MAX_VALUE;
		var validPoints = new ArrayList<BlockPos>();
		for (ArmInteractionPoint point : currentSelection) {
			if (point == null || !point.isValid()) continue;
			BlockPos center = point.getPos();
			validPoints.add(center);
			minX = Math.max(minX, center.getX() - range);
			maxX = Math.min(maxX, center.getX() + range);
			minZ = Math.max(minZ, center.getZ() - range);
			maxZ = Math.min(maxZ, center.getZ() + range);
		}
		if (validPoints.isEmpty()) return ccg$cachedRangeHints = Couple.create(ArrayList::new);
		Couple<List<BlockPos>> hints = Couple.create(ArrayList::new);
		int rangeSq = range * range;
		BlockPos[] points = validPoints.toArray(new BlockPos[0]);
		for (int x = minX; x <= maxX; x++)
			for (int z = minZ; z <= maxZ; z++) {
				var candidate = new BlockPos(x, yLevel - 1, z);
				var connectable = true;
				for (BlockPos center : points) {
					int dx = x - center.getX();
					int dy = yLevel - center.getY();
					int dz = z - center.getZ();
					if (dx * dx + dy * dy + dz * dz < rangeSq) continue;
					connectable = false;
					break;
				}
				hints.get(connectable).add(candidate);
			}
		return ccg$cachedRangeHints = hints;
	}
}
