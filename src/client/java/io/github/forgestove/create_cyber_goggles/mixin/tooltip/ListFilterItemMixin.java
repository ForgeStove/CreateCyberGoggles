package io.github.forgestove.create_cyber_goggles.mixin.tooltip;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.filter.ListFilterItem;
import com.simibubi.create.foundation.mixin.accessor.ItemStackHandlerAccessor;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
@Mixin(ListFilterItem.class)
public abstract class ListFilterItemMixin implements Self<ListFilterItem> {
	@Inject(method = "makeSummary", at = @At("HEAD"), cancellable = true)
	private void makeSummary(ItemStack filter, CallbackInfoReturnable<List<Component>> cir) {
		if (!CCGClient.config.tooltip.listFilter) return;
		ItemStackHandler filterItems = thiz().getFilterItemHandler(filter);
		var accessor = (ItemStackHandlerAccessor) filterItems;
		NonNullList<ItemStack> stacks = accessor.create$getStacks();
		boolean allEmpty = stacks.stream().allMatch(ItemStack::isEmpty);
		if (allEmpty) {
			cir.setReturnValue(Collections.emptyList());
			return;
		}
		Boolean blacklist = filter.getOrDefault(AllDataComponents.FILTER_ITEMS_BLACKLIST, false);
		List<Component> list = new ArrayList<>();
		list.add((
			blacklist ? CCGCreateLang.translateDirect("gui.filter.deny_list") : CCGCreateLang.translateDirect("gui.filter.allow_list")
		).withStyle(ChatFormatting.GOLD));
		Boolean respectNBT = filter.getOrDefault(AllDataComponents.FILTER_ITEMS_RESPECT_NBT, false);
		list.add((
			respectNBT ? CCGCreateLang.translateDirect("gui.filter.respect_data") : CCGCreateLang.translateDirect("gui.filter.ignore_data")
		).withStyle(ChatFormatting.GOLD));
		cir.setReturnValue(list);
	}
}
