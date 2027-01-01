package io.github.forgestove.create_cyber_goggles.mixin.sync;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import io.github.forgestove.create_cyber_goggles.foundation.sync.StressNetworkSync;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.KineticBlockEntityAccessor;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(KineticBlockEntity.class)
public abstract class KineticBlockEntitySyncMixin {
	@WrapMethod(method = "updateFromNetwork")
	private void updateFromNetwork(float maxStress, float currentStress, int networkSize, Operation<Void> original) {
		var accessor = (KineticBlockEntityAccessor) this;
		float previousStress = accessor.getStress();
		float previousCapacity = accessor.getCapacity();
		original.call(maxStress, currentStress, networkSize);
		if (accessor.getStress() == previousStress && accessor.getCapacity() == previousCapacity) return;
		StressNetworkSync.onStressChanged((KineticBlockEntity) (Object) this);
	}
}
