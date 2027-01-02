package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
import com.simibubi.create.infrastructure.config.AllConfigs;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
@Mixin(value = PackagePortTargetSelectionHandler.class, priority = 2000)
public abstract class PackagePortTargetSelectionHandlerMixin {
	@Unique private static long ccg$rangeCacheKey = Long.MIN_VALUE;
	@Unique private static Couple<List<BlockPos>> ccg$cachedRangeHints = Couple.create(ArrayList::new);
	@Inject(method = "animateConnection", at = @At("HEAD"), cancellable = true)
	private static void animateConnection(Minecraft mc, Vec3 source, Vec3 target, Color color, CallbackInfo ci) {
		if (!CCGClient.config.outliner.betterLine) return;
		ci.cancel();
		ClientUtil.outliner.showLine("PackagePortConnectionAnimated", source, target).lineWidth(1 / 8F).colored(color);
	}
	@Inject(method = "tick", at = @At("TAIL"))
	private static void ccg$renderPlacementRangeHints(CallbackInfo ci) {
		if (!CCGClient.config.outliner.betterLine) return;
		if (ClientUtil.mc.level == null
			|| PackagePortTargetSelectionHandler.activePackageTarget == null
			|| PackagePortTargetSelectionHandler.exactPositionOfTarget == null) return;
		if (!(ClientUtil.mc.hitResult instanceof BlockHitResult blockHit) || blockHit.getType() == Type.MISS) return;
		BlockPos pos = blockHit.getBlockPos();
		if (!ClientUtil.mc.level.getBlockState(pos).canBeReplaced()) pos = pos.relative(blockHit.getDirection());
		Couple<List<BlockPos>> hints = ccg$getRangeHints(PackagePortTargetSelectionHandler.exactPositionOfTarget, pos.getY());
		if (hints == null) return;
		ClientUtil.outliner.showCluster("PackagePortConnectableRange", hints.getFirst())
			.withFaceTexture(AllSpecialTextures.THIN_CHECKERED)
			.colored(0x9ede73)
			.lineWidth(0);
		ClientUtil.outliner.showCluster("PackagePortNonConnectableRange", hints.getSecond())
			.withFaceTexture(AllSpecialTextures.THIN_CHECKERED)
			.colored(0xff7171)
			.lineWidth(0);
	}
	@Unique
	private static Couple<List<BlockPos>> ccg$getRangeHints(Vec3 target, int yLevel) {
		if (target == null) return null;
		int range = AllConfigs.server().logistics.packagePortRange.get();
		int renderY = yLevel - 1;
		long bitsX = Double.doubleToLongBits(target.x);
		long bitsY = Double.doubleToLongBits(target.y);
		long bitsZ = Double.doubleToLongBits(target.z);
		long key = 31L * (31L * (31L + bitsX) + bitsY) + bitsZ;
		key = 31L * key + yLevel;
		key = 31L * key + renderY;
		key = 31L * key + Double.doubleToLongBits(range);
		if (key == ccg$rangeCacheKey) return ccg$cachedRangeHints;
		var minX = (int) Math.floor(target.x - range);
		var maxX = (int) Math.ceil(target.x + range);
		var minZ = (int) Math.floor(target.z - range);
		var maxZ = (int) Math.ceil(target.z + range);
		Couple<List<BlockPos>> hints = Couple.create(ArrayList::new);
		for (int x = minX; x <= maxX; x++)
			for (int z = minZ; z <= maxZ; z++) {
				var candidate = new BlockPos(x, yLevel, z);
				var renderPos = new BlockPos(x, renderY, z);
				boolean connectable = PackagePortTargetSelectionHandler.validateDiff(target, candidate) == null;
				hints.get(connectable).add(renderPos);
			}
		ccg$rangeCacheKey = key;
		ccg$cachedRangeHints = hints;
		return ccg$cachedRangeHints;
	}
	@ModifyExpressionValue(
		method = "validateDiff", at = @At(
		value = "FIELD",
		target = "Lcom/simibubi/create/content/logistics/packagePort/PackagePortTargetSelectionHandler;isPostbox:Z",
		opcode = Opcodes.GETSTATIC
	)
	)
	private static boolean removeDownLimit(boolean original) {
		return original || CCGClient.config.requests.removePackagePortDownLimit;
	}
}
