package io.github.forgestove.create_cyber_goggles.mixin.compact.jei;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.SequencedAssemblyUtil;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag.Default;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
@Mixin(CreateRecipeCategory.class)
public abstract class CreateRecipeCategoryMixin<T extends Recipe<?>> implements IRecipeCategory<RecipeHolder<T>> {
	@Unique
	private static MutableComponent ccg$chanceComponent(float chance) {
		String number = chance * 100 % 1 == 0 ? String.valueOf((int) (chance * 100)) : String.format("%.2f", chance * 100);
		return CCGCreateLang.translateDirect("recipe.processing.chance", number).withStyle(ChatFormatting.GOLD);
	}
	@Inject(
		method = "getTooltipStrings(Lnet/minecraft/world/item/crafting/RecipeHolder;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;DD)"
			+ "Ljava/util/List;", at = @At("HEAD"), cancellable = true
	)
	public void getTooltipStrings(
		RecipeHolder<T> holder,
		IRecipeSlotsView recipeSlotsView,
		double mouseX,
		double mouseY,
		CallbackInfoReturnable<List<Component>> cir
	) {
		T t = holder.value();
		if (!(t instanceof SequencedAssemblyRecipe recipe)) return;
		if (!CCG.config.recipeViewer.showScrapContent || recipe.getOutputChance() == 1 || !SequencedAssemblyUtil.isOverJunkSlot(mouseX,
			mouseY))
			return;
		int junkCount = SequencedAssemblyUtil.getJunkCount(recipe);
		if (junkCount <= 0) return;
		long[] state = SequencedAssemblyUtil.getState(recipe);
		state[0] = Math.floorMod((int) state[0], junkCount);
		float totalWeight = 0;
		for (var i = 1; i < recipe.resultPool.size(); i++) totalWeight += recipe.resultPool.get(i).getChance();
		List<Component> tooltip = new ArrayList<>();
		tooltip.add(CCGCreateLang.translateDirect("recipe.assembly.junk"));
		tooltip.add(ccg$chanceComponent(1 - recipe.getOutputChance()));
		tooltip.add(CCGLang.translateDirect("tooltip.sequencedAssembly.scrollCycle", ChatFormatting.DARK_GRAY));
		for (var i = 0; i < junkCount; i++) {
			ProcessingOutput out = recipe.resultPool.get(i + 1);
			MutableComponent line = Component.literal(i == (int) state[0] ? "> " : "  ")
				.append(out.getStack().getHoverName().copy().withStyle(i == (int) state[0] ? ChatFormatting.GREEN : ChatFormatting.GRAY));
			if (totalWeight > 0) {
				line.append(Component.literal(" "));
				line.append(ccg$chanceComponent(out.getChance() / totalWeight));
			}
			tooltip.add(line);
		}
		ItemStack selected = recipe.resultPool.get((int) state[0] + 1).getStack();
		tooltip.addAll(selected.getTooltipLines(
			TooltipContext.EMPTY,
			ClientUtil.mc.player,
			ClientUtil.mc.options.advancedItemTooltips ? Default.ADVANCED : Default.NORMAL
		));
		cir.setReturnValue(tooltip);
	}
	@Inject(
		method = "draw(Lnet/minecraft/world/item/crafting/RecipeHolder;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;"
			+ "Lnet/minecraft/client/gui/GuiGraphics;DD)V", at = @At("TAIL")
	)
	public void draw(
		RecipeHolder<T> holder,
		IRecipeSlotsView recipeSlotsView,
		GuiGraphics gui,
		double mouseX,
		double mouseY,
		CallbackInfo ci
	) {
		T t = holder.value();
		if (!(t instanceof SequencedAssemblyRecipe recipe)) return;
		if (!CCG.config.recipeViewer.showScrapContent || recipe.getOutputChance() == 1) return;
		int junkCount = SequencedAssemblyUtil.getJunkCount(recipe);
		if (junkCount <= 0) return;
		long[] state = SequencedAssemblyUtil.getState(recipe);
		state[0] = Math.floorMod((int) state[0], junkCount);
		if (ClientUtil.mc.level == null) return;
		long now = System.currentTimeMillis();
		if (state[1] == 0) state[1] = now;
		boolean hoveringJunk = SequencedAssemblyUtil.isOverJunkSlot(mouseX, mouseY);
		if (!hoveringJunk && now - state[1] >= SequencedAssemblyUtil.AUTO_ROTATE_INTERVAL_MS) {
			state[0] = ((int) state[0] + 1) % junkCount;
			state[1] = now;
		}
		ItemStack selected = recipe.resultPool.get((int) state[0] + 1).getStack();
		// 先重新绘制槽位背景，以覆盖 Create 默认的 '?' 标记。
		AllGuiTextures.JEI_CHANCE_SLOT.render(gui, SequencedAssemblyUtil.JUNK_X, SequencedAssemblyUtil.JUNK_Y);
		gui.renderItem(selected, SequencedAssemblyUtil.JUNK_X + 1, SequencedAssemblyUtil.JUNK_Y + 1);
	}
	@Override
	public void createRecipeExtras(@NotNull IRecipeExtrasBuilder builder, @NotNull RecipeHolder<T> holder, @NotNull IFocusGroup focuses) {
		IRecipeCategory.super.createRecipeExtras(builder, holder, focuses);
		if (!CCG.config.recipeViewer.showScrapContent) return;
		T t = holder.value();
		if (!(t instanceof SequencedAssemblyRecipe recipe)) return;
		if (!SequencedAssemblyUtil.shouldEnable(recipe)) return;
		builder.addInputHandler(SequencedAssemblyUtil.createInputHandler(recipe));
	}
}
