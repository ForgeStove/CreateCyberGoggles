package io.github.forgestove.create_cyber_goggles.mixin.compact.enchantmentIndustry.provider;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.compat.enchantmentIndustry.ProcessingTimeTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import plus.dragons.createenchantmentindustry.common.fluids.experience.BlazeExperienceBlockEntity;
import plus.dragons.createenchantmentindustry.common.processing.enchanter.BlazeEnchanterBlockEntity;
import plus.dragons.createenchantmentindustry.common.processing.enchanter.EnchanterBehaviour;

import java.util.List;
@MixinCondition(require = Mods.create_enchantment_industry)
@Pseudo
@Mixin(value = BlazeEnchanterBlockEntity.class, remap = false)
public abstract class BlazeEnchanterBlockEntityMixin extends BlazeExperienceBlockEntity
	implements ItemRenderable, ProcessingTimeTooltipData, Self<BlazeEnchanterBlockEntity> {
	@Unique public ItemStack ccg$cachedResult = ItemStack.EMPTY;
	@Unique public int ccg$lastEnchantLevel;
	@Shadow protected EnchanterBehaviour enchanter;
	@Shadow protected ItemStack heldItem;
	@Shadow protected int processingTime;
	public BlazeEnchanterBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	@Override
	public ItemStack ccg$getItemStack() {
		if (thiz().isActive()) {
			ItemStack copy = heldItem.copy();
			if (ccg$cachedResult.isEmpty() || enchanter.value != ccg$lastEnchantLevel) {
				ccg$cachedResult = enchanter.getResult(copy);
				ccg$lastEnchantLevel = enchanter.value;
			}
			return ccg$cachedResult;
		}
		ccg$cachedResult = ItemStack.EMPTY;
		return heldItem.copy();
	}
	@WrapMethod(method = "addToGoggleTooltip")
	private boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, Operation<Boolean> original) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, () -> original.call(tooltip, isPlayerSneaking));
	}
	@Override
	public int ccg$getProcessingTime() {
		return processingTime;
	}
}
