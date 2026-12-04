package io.github.forgestove.create_cyber_goggles.mixin.goggles;
import com.zurrtum.create.client.AllBlockEntityBehaviours;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import io.github.forgestove.create_cyber_goggles.core.tooltip.BacktankTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.BeltTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.BlazeBurnerTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.BrassDiodeTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.CrushingWheelControllerTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.DepotTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.EncasedFanTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.MillstoneTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.NozzleTooltipBehavior;
import io.github.forgestove.create_cyber_goggles.core.tooltip.SchematicannonTooltipBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.zurrtum.create.AllBlockEntityTypes.BACKTANK;
import static com.zurrtum.create.AllBlockEntityTypes.BELT;
import static com.zurrtum.create.AllBlockEntityTypes.BRACKETED_KINETIC;
import static com.zurrtum.create.AllBlockEntityTypes.CRUSHING_WHEEL_CONTROLLER;
import static com.zurrtum.create.AllBlockEntityTypes.DEPOT;
import static com.zurrtum.create.AllBlockEntityTypes.ENCASED_FAN;
import static com.zurrtum.create.AllBlockEntityTypes.HEATER;
import static com.zurrtum.create.AllBlockEntityTypes.MILLSTONE;
import static com.zurrtum.create.AllBlockEntityTypes.NOZZLE;
import static com.zurrtum.create.AllBlockEntityTypes.PULSE_EXTENDER;
import static com.zurrtum.create.AllBlockEntityTypes.PULSE_REPEATER;
import static com.zurrtum.create.AllBlockEntityTypes.PULSE_TIMER;
import static com.zurrtum.create.AllBlockEntityTypes.SCHEMATICANNON;
import static com.zurrtum.create.client.AllBlockEntityBehaviours.add;
@Mixin(AllBlockEntityBehaviours.class)
public abstract class AllBlockEntityBehavioursMixin {
	@Inject(method = "register", at = @At("TAIL"))
	private static void register(CallbackInfo callbackInfo) {
		add(BRACKETED_KINETIC, KineticTooltipBehaviour::new);
		add(ENCASED_FAN, EncasedFanTooltipBehavior::new);
		add(NOZZLE, NozzleTooltipBehavior::new);
		add(HEATER, BlazeBurnerTooltipBehavior::new);
		add(SCHEMATICANNON, SchematicannonTooltipBehavior::new);
		add(BACKTANK, BacktankTooltipBehavior::new);
		add(BELT, BeltTooltipBehavior::new);
		add(PULSE_REPEATER, BrassDiodeTooltipBehavior::new);
		add(PULSE_EXTENDER, BrassDiodeTooltipBehavior::new);
		add(PULSE_TIMER, BrassDiodeTooltipBehavior::new);
		add(DEPOT, DepotTooltipBehavior::new);
		add(CRUSHING_WHEEL_CONTROLLER, CrushingWheelControllerTooltipBehavior::new);
		add(MILLSTONE, MillstoneTooltipBehavior::new);
	}
}
