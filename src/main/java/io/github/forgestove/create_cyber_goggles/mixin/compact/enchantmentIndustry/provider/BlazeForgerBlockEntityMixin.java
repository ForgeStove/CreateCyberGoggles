package io.github.forgestove.create_cyber_goggles.mixin.compact.enchantmentIndustry.provider;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.compat.enchantmentIndustry.ProcessingTimeTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import plus.dragons.createenchantmentindustry.common.processing.forger.BlazeForgerBlockEntity;

import java.util.List;
@MixinCondition(require = Mods.create_enchantment_industry)
@Pseudo
@Mixin(value = BlazeForgerBlockEntity.class, remap = false)
public abstract class BlazeForgerBlockEntityMixin implements ProcessingTimeTooltipData, Self<BlazeForgerBlockEntity> {
	@Shadow protected int processingTime;
	@WrapMethod(method = "addToGoggleTooltip")
	private boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, Operation<Boolean> original) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, () -> original.call(tooltip, isPlayerSneaking));
	}
	@Override
	public int ccg$getProcessingTime() {
		return processingTime;
	}
}
