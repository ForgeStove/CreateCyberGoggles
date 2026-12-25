package io.github.forgestove.create_cyber_goggles.mixin.compact.emi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.widget.RecipeButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
@Pseudo
@Mixin(RecipeButtonWidget.class)
public interface RecipeButtonWidgetAccessor {
	@Accessor
	EmiRecipe getRecipe();
}
