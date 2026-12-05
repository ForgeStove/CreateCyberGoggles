package io.github.forgestove.create_cyber_goggles.mixin.goggles;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import io.github.forgestove.create_cyber_goggles.content.goggles.FanProcessingTracker;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
@Mixin(value = AirCurrent.class, remap = false)
public abstract class AirCurrentMixin implements Self<AirCurrent> {
	@Shadow protected List<Pair<TransportedItemStackHandlerBehaviour, FanProcessingType>> affectedItemHandlers;
	@Shadow protected List<Entity> caughtEntities;
	@Inject(method = "tick", at = @At("TAIL"))
	private void tick(CallbackInfo ci) {
		var airCurrent = thiz();
		Level level = airCurrent.source.getAirCurrentWorld();
		if (level == null || !level.isClientSide) return;
		long gameTime = level.getGameTime();
		for (Pair<TransportedItemStackHandlerBehaviour, FanProcessingType> pair : affectedItemHandlers) {
			FanProcessingType type = pair.getRight();
			if (type == null) continue;
			pair.getLeft().handleProcessingOnAllItems(transported -> {
				if (transported.stack.isEmpty()) return TransportedResult.doNothing();
				if (transported.processedBy != type) {
					transported.processedBy = type;
					transported.processingTime = FanProcessingTracker.processingTime(transported.stack);
					if (!type.canProcess(transported.stack, level)) transported.processingTime = -1;
				} else if (transported.processingTime > 0) transported.processingTime--;
				if (transported.processingTime > 0) FanProcessingTracker.trackItem(transported, type, gameTime);
				return TransportedResult.doNothing();
			});
		}
		FanProcessingTracker.tickEntities(level, airCurrent, caughtEntities);
		FanProcessingTracker.purge(gameTime);
	}
}
