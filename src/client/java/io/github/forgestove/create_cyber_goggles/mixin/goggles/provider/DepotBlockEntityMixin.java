package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.GoggleTooltipUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ScrollableIndex;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
@Mixin(DepotBlockEntity.class)
public abstract class DepotBlockEntityMixin implements IHaveGoggleInformation, ItemRenderable, ScrollableIndex, Self<DepotBlockEntity> {
	@Unique public int ccg$index;
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, null);
	}
	@Override
	public ItemStack ccg$getItemStack() {
		return ccg$getSelectedItem();
	}
	@Override
	public List<ItemStack> ccg$getScrollItems() {
		if (!CCGClient.config.tooltip.depot) return List.of();
		return GoggleTooltipUtil.depotContents(thiz());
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
