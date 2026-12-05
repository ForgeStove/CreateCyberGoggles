package io.github.forgestove.create_cyber_goggles.mixin.compact.jei;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.stockTicker.CraftableBigItemStack;
import com.simibubi.create.content.logistics.stockTicker.PackageOrder;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts.CraftingEntry;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.createmod.catnip.data.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
@Mixin(value = StockKeeperRequestScreen.class, remap = false)
public abstract class StockKeeperRequestScreenMixin extends AbstractSimiContainerScreen<StockKeeperRequestMenu>
	implements Self<StockKeeperRequestScreen> {
	@Unique private static boolean ccg$plainRequest;
	@Shadow int windowWidth, windowHeight;
	public StockKeeperRequestScreenMixin(StockKeeperRequestMenu container, Inventory inv, Component title) {
		super(container, inv, title);
	}
	@ModifyArg(
		method = "sendIt", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;<init>("
			+ "Lcom/simibubi/create/content/logistics/stockTicker/PackageOrder;Ljava/util/List;)V"
	), index = 1
	)
	private List<CraftingEntry> plainRequest(List<CraftingEntry> orderedCrafts) {
		if (!CCG.config.misc.jei.allowLargeCrafting) return orderedCrafts;
		return ccg$plainRequest ? List.of() : orderedCrafts;
	}
	@ModifyArg(
		method = "sendIt", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;<init>("
			+ "Lcom/simibubi/create/content/logistics/stockTicker/PackageOrder;Ljava/util/List;)V"
	), index = 0
	)
	private PackageOrder orderedByRecipe(PackageOrder orderedStacks) {
		if (!CCG.config.misc.jei.allowLargeCrafting || !ccg$plainRequest) return orderedStacks;
		List<BigItemStack> groups = ccg$recipeGroups();
		return groups.isEmpty() ? orderedStacks : new PackageOrder(groups);
	}
	@Unique
	private List<BigItemStack> ccg$recipeGroups() {
		List<BigItemStack> groups = new ArrayList<>();
		BigItemStack currentGroup = null;
		StockKeeperRequestScreen thiz = thiz();
		for (CraftableBigItemStack cbis : thiz.recipesToOrder) {
			if (!(cbis.recipe instanceof CraftingRecipe cr)) continue;
			for (Ingredient ingredient : cr.getIngredients()) {
				if (ingredient.isEmpty()) continue;
				// 优先用实际请求的物品（与包裹内容一致，避免理包机按 tag 首个物品匹配不上而漏物品）
				ItemStack rep = null;
				for (BigItemStack ordered : thiz.itemsToOrder) {
					if (!ingredient.test(ordered.stack)) continue;
					rep = ordered.stack;
					break;
				}
				if (rep == null) {
					ItemStack[] matches = ingredient.getItems();
					if (matches.length > 0) rep = matches[0];
				}
				if (rep == null) continue;
				if (currentGroup != null && ItemStack.isSameItemSameTags(currentGroup.stack, rep)) currentGroup.count++;
				else {
					currentGroup = new BigItemStack(rep.copyWithCount(1), 1);
					groups.add(currentGroup);
				}
			}
		}
		return groups;
	}
	@WrapOperation(
		method = "requestCraftable", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/stockTicker/StockKeeperRequestScreen;maxCraftable("
			+ "Lcom/simibubi/create/content/logistics/stockTicker/CraftableBigItemStack;"
			+ "Lcom/simibubi/create/content/logistics/packager/InventorySummary;"
			+ "Ljava/util/function/Function;I)"
			+ "Lnet/createmod/catnip/data/Pair;"
	)
	)
	private Pair<Integer, List<List<BigItemStack>>> filterMaxCraftable(
		StockKeeperRequestScreen instance,
		CraftableBigItemStack cbis,
		InventorySummary availableItems,
		Function<ItemStack, Integer> countModifier,
		int newTypeLimit,
		Operation<Pair<Integer, List<List<BigItemStack>>>> original
	) {
		if (!CCG.config.misc.jei.optimizeRecipeProcessing)
			return original.call(instance, cbis, availableItems, countModifier, newTypeLimit);
		Set<Item> items = new HashSet<>();
		for (Ingredient ingredient : cbis.getIngredients()) {
			if (ingredient.isEmpty()) continue;
			for (ItemStack match : ingredient.getItems()) items.add(match.getItem());
		}
		if (items.isEmpty()) return original.call(instance, cbis, availableItems, countModifier, newTypeLimit);
		var filtered = new InventorySummary();
		for (Item item : items) {
			List<BigItemStack> list = availableItems.getItemMap().get(item);
			if (list == null) continue;
			for (BigItemStack entry : list) filtered.add(entry.stack, entry.count);
		}
		return original.call(instance, cbis, filtered, countModifier, newTypeLimit);
	}
	@Inject(method = "resolveIngredientAmounts", at = @At("HEAD"), cancellable = true)
	private void fastResolve(List<List<BigItemStack>> validIngredients, CallbackInfoReturnable<List<List<BigItemStack>>> cir) {
		if (!CCG.config.misc.jei.optimizeRecipeProcessing) return;
		Map<BigItemStack, Integer> shareCount = new IdentityHashMap<>();
		for (List<BigItemStack> list : validIngredients)
			for (BigItemStack entry : list)
				shareCount.merge(entry, 1, Integer::sum);
		List<List<BigItemStack>> resolved = new ArrayList<>(validIngredients.size());
		for (List<BigItemStack> list : validIngredients) {
			List<BigItemStack> resolvedList = new ArrayList<>(list.size());
			for (BigItemStack entry : list)
				resolvedList.add(new BigItemStack(entry.stack, entry.count / shareCount.get(entry)));
			resolved.add(resolvedList);
		}
		cir.setReturnValue(resolved);
	}
	@Inject(method = "init", at = @At("TAIL"))
	private void addPlainRequestButton(CallbackInfo ci) {
		if (!CCG.config.misc.jei.allowLargeCrafting) return;
		StockKeeperRequestScreen thiz = thiz();
		var button = new IconButton(thiz.getGuiLeft() + windowWidth - 29, thiz.getGuiTop() + windowHeight - 21, AllIcons.I_3x3);
		button.green = !ccg$plainRequest;
		button.withCallback(() -> {
			ccg$plainRequest = !ccg$plainRequest;
			button.green = !ccg$plainRequest;
		});
		button.setToolTip(CCGCreateLang.translateDirect("gui.factory_panel.activate_crafting"));
		addRenderableWidget(button);
	}
}
