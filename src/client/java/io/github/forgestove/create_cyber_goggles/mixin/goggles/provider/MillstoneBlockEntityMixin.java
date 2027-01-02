package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.GoggleTooltipUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ScrollableIndex;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
@Mixin(MillstoneBlockEntity.class)
public abstract class MillstoneBlockEntityMixin extends KineticBlockEntity
	implements IHaveGoggleInformation, ItemRenderable, ScrollableIndex, Self<MillstoneBlockEntity> {
	@Unique public int ccg$index;
	public MillstoneBlockEntityMixin(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
		super(typeIn, pos, state);
	}
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, () -> super.addToGoggleTooltip(tooltip, isPlayerSneaking));
	}
	@Override
	public ItemStack ccg$getItemStack() {
		return ccg$getSelectedItem();
	}
	@Override
	public List<ItemStack> ccg$getScrollItems() {
		if (!CCGClient.config.tooltip.millstone) return List.of();
		return GoggleTooltipUtil.millstoneContents(thiz());
	}
	@Override
	public int ccg$getIndex() {
		return ccg$index;
	}
	@Override
	public void ccg$setIndex(int index) {
		ccg$index = index;
	}
}
