package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.redstone.diodes.BrassDiodeBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.PulseTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
@Mixin(value = BrassDiodeBlockEntity.class, remap = false)
public abstract class BrassDiodeBlockEntityMixin implements IHaveGoggleInformation, PulseTooltipData, Self<BrassDiodeBlockEntity> {
	@Shadow protected int state;
	@Shadow ScrollValueBehaviour maxState;
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, null);
	}
	@Override
	public int ccg$getState() {
		return state;
	}
	@Override
	public int ccg$getMaxState() {
		return maxState.getValue();
	}
}
