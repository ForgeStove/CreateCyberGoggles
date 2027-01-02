package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.GoggleTooltipUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ScrollableIndex;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
@Mixin(CrushingWheelControllerBlockEntity.class)
public abstract class CrushingWheelControllerBlockEntityMixin
	implements IHaveGoggleInformation, ItemRenderable, ScrollableIndex, Self<CrushingWheelControllerBlockEntity> {
	@Unique public int ccg$index;
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, null);
	}
	@Override
	public ItemStack ccg$getItemStack() {
		if (!CCGClient.config.tooltip.crushingController) return null;
		CrushingWheelControllerBlockEntity thiz = thiz();
		if (thiz.processingEntity instanceof ItemEntity ie) return ie.getItem();
		return ccg$getSelectedItem();
	}
	@Override
	public List<ItemStack> ccg$getScrollItems() {
		if (!CCGClient.config.tooltip.crushingController || thiz().hasEntity()) return List.of();
		return GoggleTooltipUtil.crushingContents(thiz());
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
