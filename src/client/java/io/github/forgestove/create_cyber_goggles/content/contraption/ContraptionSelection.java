package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.ContraptionHandler;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.LevelRendererAccessor;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;

import java.lang.ref.WeakReference;
import java.util.Optional;
public class ContraptionSelection {
	public static HitResult pick(Entity cameraEntity, double range, float partialTicks, HitResult current) {
		Level level = cameraEntity.level();
		Vec3 origin = cameraEntity.getEyePosition(partialTicks);
		Vec3 target = origin.add(cameraEntity.getViewVector(partialTicks).scale(range));
		AABB aabb = new AABB(origin, target).inflate(16);
		double bestDistSqr = current != null && current.getType() != Type.MISS
			? current.getLocation().distanceToSqr(origin)
			: Double.MAX_VALUE;
		double rangeSqr = range * range;
		ContraptionHitResult best = null;
		for (WeakReference<AbstractContraptionEntity> ref : ContraptionHandler.loadedContraptions.get(level).values()) {
			AbstractContraptionEntity entity = ref.get();
			if (entity == null || !entity.isAliveOrStale()) continue;
			if (entity.getContraption() == null) continue;
			if (!entity.getBoundingBox().intersects(aabb)) continue;
			Vec3 localOrigin = entity.toLocalVector(origin, partialTicks);
			Vec3 localTarget = entity.toLocalVector(target, partialTicks);
			BlockHitResult localHit = rayTraceContraption(localOrigin, localTarget, entity);
			if (localHit == null) continue;
			Vec3 worldLocation = entity.toGlobalVector(localHit.getLocation(), partialTicks);
			double distSqr = worldLocation.distanceToSqr(origin);
			if (distSqr >= bestDistSqr || distSqr > rangeSqr) continue;
			Direction direction = toWorldDirection(entity, localHit.getDirection(), partialTicks);
			best = new ContraptionHitResult(entity, localHit.getBlockPos(), worldLocation, direction);
			bestDistSqr = distSqr;
		}
		return best;
	}
	private static BlockHitResult rayTraceContraption(Vec3 localOrigin, Vec3 localTarget, AbstractContraptionEntity entity) {
		Contraption contraption = entity.getContraption();
		if (contraption == null) return null;
		BlockHitResult best = null;
		double bestDistSqr = Double.MAX_VALUE;
		for (var entry : contraption.getBlocks().entrySet()) {
			BlockPos pos = entry.getKey();
			if (contraption.isHiddenInPortal(pos)) continue;
			VoxelShape shape = entry.getValue().state().getShape(contraption.getContraptionWorld(), pos);
			if (shape.isEmpty()) continue;
			Optional<Vec3> clip = shape.bounds().move(pos).clip(localOrigin, localTarget);
			if (clip.isEmpty()) continue;
			BlockHitResult hit = shape.clip(localOrigin, localTarget, pos);
			if (hit == null) continue;
			double distSqr = hit.getLocation().distanceToSqr(localOrigin);
			if (distSqr >= bestDistSqr) continue;
			best = hit;
			bestDistSqr = distSqr;
		}
		return best;
	}
	private static Direction toWorldDirection(AbstractContraptionEntity entity, Direction localDirection, float partialTicks) {
		Vec3 localNormal = Vec3.atLowerCornerOf(localDirection.getNormal());
		Vec3 worldNormal = entity.toGlobalVector(localNormal, partialTicks).subtract(entity.toGlobalVector(Vec3.ZERO, partialTicks));
		return Direction.getNearest(worldNormal.x, worldNormal.y, worldNormal.z);
	}
	public static void renderHighlight(Block event) {
		if (!CCGClient.config.contraption.selectContraptionBlock) return;
		if (!(event.getTarget() instanceof ContraptionHitResult hit)) return;
		BlockState state = hit.getLocalState();
		if (state == null) return;
		AbstractContraptionEntity entity = hit.getEntity();
		Contraption contraption = entity.getContraption();
		if (contraption == null) return;
		BlockPos localPos = hit.getLocalPos();
		VoxelShape shape = state.getShape(contraption.getContraptionWorld(), localPos);
		if (shape.isEmpty()) return;
		float partialTicks = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		PoseStack ms = event.getPoseStack();
		ms.pushPose();
		Vec3 camera = event.getCamera().getPosition();
		ms.translate(
			Mth.lerp(partialTicks, entity.xOld, entity.getX()) - camera.x,
			Mth.lerp(partialTicks, entity.yOld, entity.getY()) - camera.y,
			Mth.lerp(partialTicks, entity.zOld, entity.getZ()) - camera.z
		);
		entity.applyLocalTransforms(ms, partialTicks);
		ms.translate(localPos.getX(), localPos.getY(), localPos.getZ());
		VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());
		var outlineState = new ContraptionOutlineState(state, shape);
		var accessor = (LevelRendererAccessor) event.getLevelRenderer();
		accessor.callRenderHitOutline(ms, consumer, event.getCamera().getEntity(), 0, 0, 0, BlockPos.ZERO, outlineState);
		ms.popPose();
		event.setCanceled(true);
	}
}
