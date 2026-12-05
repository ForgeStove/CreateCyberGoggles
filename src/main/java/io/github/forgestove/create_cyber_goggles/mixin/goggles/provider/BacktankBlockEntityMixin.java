package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.BacktankTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
@Mixin(value = BacktankBlockEntity.class, remap = false)
public abstract class BacktankBlockEntityMixin extends KineticBlockEntity
	implements IHaveGoggleInformation, BacktankTooltipData, Self<BacktankBlockEntity> {
	@Unique public int ccg$prevAirLevel;
	@Unique private int ccg$leftTick;
	@Shadow private int capacityEnchantLevel;
	public BacktankBlockEntityMixin(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
		super(typeIn, pos, state);
	}
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, () -> super.addToGoggleTooltip(tooltip, isPlayerSneaking));
	}
	@Override
	public int ccg$getCapacityEnchantLevel() {
		return capacityEnchantLevel;
	}
	@Override
	public int ccg$getLeftTick() {
		return ccg$leftTick;
	}
	@Inject(method = "tick", at = @At(value = "RETURN", ordinal = 3))
	public void tick(CallbackInfo ci, @Local(name = "max") int max) {
		if (!CCG.config.goggles.enhancedInfo) return;
		if (thiz().airLevel == max) return;
		ccg$prevAirLevel = thiz().airLevel;
		float abs = Math.abs(getSpeed());
		int increment = Mth.clamp(((int) abs - 100) / 20, 1, 5);
		thiz().airLevel = Math.min(max, thiz().airLevel + increment);
		thiz().airLevelTimer = Mth.clamp((int) (128F - abs / 5F) - 108, 0, 20);
		ccg$leftTick = (max - thiz().airLevel) / increment * Math.max(1, thiz().airLevelTimer);
	}
	@ModifyVariable(method = "read", at = @At("STORE"), name = "prev")
	private int modifyPrev(int prev) {
		return CCG.config.goggles.enhancedInfo ? ccg$prevAirLevel : prev;
	}
}
