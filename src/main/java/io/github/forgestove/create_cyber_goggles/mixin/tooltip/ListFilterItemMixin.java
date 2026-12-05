package io.github.forgestove.create_cyber_goggles.mixin.tooltip;
import com.simibubi.create.content.logistics.filter.ListFilterItem;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
@Mixin(value = ListFilterItem.class, remap = false)
public abstract class ListFilterItemMixin implements Self<ListFilterItem> {
	@Inject(method = "makeSummary", at = @At("HEAD"), cancellable = true)
	private void makeSummary(ItemStack filter, CallbackInfoReturnable<List<Component>> cir) {
		if (!CCG.config.tooltip.listFilter) return;
		ItemStackHandler filterItems = thiz().getFilterItemHandler(filter);
		var allEmpty = true;
		for (var i = 0; i < filterItems.getSlots(); i++)
			if (!filterItems.getStackInSlot(i).isEmpty()) {
				allEmpty = false;
				break;
			}
		if (allEmpty) {
			cir.setReturnValue(Collections.emptyList());
			return;
		}
		boolean blacklist = filter.getOrCreateTag().getBoolean("Blacklist");
		List<Component> list = new ArrayList<>();
		list.add((
			blacklist ? CCGCreateLang.translateDirect("gui.filter.deny_list") : CCGCreateLang.translateDirect("gui.filter.allow_list")
		).withStyle(ChatFormatting.GOLD));
		boolean respectNBT = filter.getOrCreateTag().getBoolean("RespectNBT");
		list.add((
			respectNBT ? CCGCreateLang.translateDirect("gui.filter.respect_data") : CCGCreateLang.translateDirect("gui.filter.ignore_data")
		).withStyle(ChatFormatting.GOLD));
		cir.setReturnValue(list);
	}
}
