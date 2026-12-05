package io.github.forgestove.create_cyber_goggles.mixin.misc;
import com.simibubi.create.compat.jei.category.SequencedAssemblyCategory;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;
import io.github.forgestove.create_cyber_goggles.CCG;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = SequencedAssemblyCategory.class, remap = false)
public abstract class SequencedAssemblyCategoryMixin {
	@Inject(method = "setRecipe*", at = @At("TAIL"))
	public void setRecipe(IRecipeLayoutBuilder builder, SequencedAssemblyRecipe recipe, IFocusGroup focuses, CallbackInfo ci) {
		if (!CCG.config.misc.showScrapContent) return;
		var size = 8;
		for (var i = 1; i < recipe.resultPool.size(); i++) {
			var out = recipe.resultPool.get(i);
			builder.addSlot(RecipeIngredientRole.OUTPUT, (i - 1) % size * 19 + 15, (i - 1) / size * 19 + 120).setBackground(
				new IDrawable() {
					@Override
					public int getWidth() {return AllGuiTextures.JEI_CHANCE_SLOT.getWidth();}
					@Override
					public int getHeight() {return AllGuiTextures.JEI_CHANCE_SLOT.getHeight();}
					@Override
					public void draw(@NotNull GuiGraphics guiGraphics, int xOffset, int yOffset) {
						AllGuiTextures.JEI_CHANCE_SLOT.render(guiGraphics, xOffset, yOffset);
					}
				}, -1, -1
			).addItemStack(out.getStack()).addRichTooltipCallback((iRecipeSlotView, iTooltipBuilder) -> {
				float totalWeight = 0;
				for (var output : recipe.resultPool) totalWeight += output.getChance();
				iTooltipBuilder.add(chanceComponent(out.getChance() / totalWeight));
			});
		}
	}
	@Shadow
	protected abstract MutableComponent chanceComponent(float chance);
	@Inject(method = "chanceComponent", at = @At("HEAD"), cancellable = true)
	public void chanceComponent(float chance, CallbackInfoReturnable<MutableComponent> cir) {
		if (!CCG.config.goggles.preciseNumber) return;
		if (chance * 100 == (int) (chance * 100)) return;
		cir.setReturnValue(CreateLang.translateDirect("recipe.processing.chance", chance * 100).withStyle(ChatFormatting.GOLD));
	}
}
