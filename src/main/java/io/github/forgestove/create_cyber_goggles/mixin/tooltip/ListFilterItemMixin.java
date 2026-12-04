package io.github.forgestove.create_cyber_goggles.mixin.tooltip;
import com.zurrtum.create.AllDataComponents;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.content.logistics.filter.ListFilterItem;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.core.api.Self;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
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
		if (!CCG.config.tooltip.listFilter) return;
		var filterItems = thiz().getFilterItemHandler(filter);
		var stacks = filterItems.getStacks();
		var allEmpty = stacks.stream().allMatch(ItemStack::isEmpty);
		if (allEmpty) {
			cir.setReturnValue(Collections.emptyList());
			return;
		}
		var blacklist = filter.getOrDefault(AllDataComponents.FILTER_ITEMS_BLACKLIST, false);
		List<Component> list = new ArrayList<>();
		list.add((
			blacklist ? CreateLang.translateDirect("gui.filter.deny_list") : CreateLang.translateDirect("gui.filter.allow_list")
		).withStyle(ChatFormatting.GOLD));
		var respectNBT = filter.getOrDefault(AllDataComponents.FILTER_ITEMS_RESPECT_NBT, false);
		list.add(CreateLang.translateDirect(respectNBT ? "gui.filter.respect_data" : "gui.filter.ignore_data")
			.withStyle(ChatFormatting.GOLD));
		cir.setReturnValue(list);
	}
}
