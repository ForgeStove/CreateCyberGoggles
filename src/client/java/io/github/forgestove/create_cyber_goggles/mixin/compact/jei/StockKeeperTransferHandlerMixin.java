package io.github.forgestove.create_cyber_goggles.mixin.compact.jei;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.compat.jei.StockKeeperTransferHandler;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.helpers.IStackHelper;
import mezz.jei.common.transfer.RecipeTransferOperationsResult;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
@Mixin(StockKeeperTransferHandler.class)
public abstract class StockKeeperTransferHandlerMixin {
	@ModifyConstant(method = "transferRecipeOnClient", constant = @Constant(intValue = 9))
	private int transferRecipeOnClient(int constant) {
		return CCGClient.config.requests.allowLargeCrafting ? 81 : constant;
	}
	@WrapOperation(
		method = "transferRecipeOnClient", at = @At(
		value = "INVOKE",
		target = "Lmezz/jei/common/transfer/RecipeTransferUtil;getRecipeTransferOperations(Lmezz/jei/api/helpers/IStackHelper;Ljava/util/Map;Ljava/util/List;Ljava/util/List;)Lmezz/jei/common/transfer/RecipeTransferOperationsResult;"
	)
	)
	private RecipeTransferOperationsResult filterAvailableStacks(
		IStackHelper helper,
		Map<Slot, ItemStack> availableItemStacks,
		List<IRecipeSlotView> required,
		List<Slot> crafting,
		Operation<RecipeTransferOperationsResult> original,
		@Local(argsOnly = true) RecipeHolder<Recipe<?>> recipeHolder
	) {
		if (!CCGClient.config.recipeViewer.optimizeRecipeProcessing) return original.call(helper, availableItemStacks, required, crafting);
		Set<Item> items = ccg$recipeItems(recipeHolder.value());
		if (items.isEmpty()) return original.call(helper, availableItemStacks, required, crafting);
		Map<Slot, ItemStack> filtered = new HashMap<>();
		for (Entry<Slot, ItemStack> e : availableItemStacks.entrySet())
			if (items.contains(e.getValue().getItem())) filtered.put(e.getKey(), e.getValue());
		return original.call(helper, filtered, required, crafting);
	}
	@Unique
	private Set<Item> ccg$recipeItems(Recipe<?> recipe) {
		Set<Item> items = new HashSet<>();
		for (Ingredient ingredient : recipe.getIngredients()) {
			if (ingredient.isEmpty()) continue;
			for (ItemStack match : ingredient.getItems()) items.add(match.getItem());
		}
		return items;
	}
}
