package io.github.forgestove.create_cyber_goggles.mixin.compact.emi;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import dev.emi.emi.jemi.JemiRecipe;
import dev.emi.emi.screen.RecipeScreen;
import dev.emi.emi.screen.WidgetGroup;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.util.SequencedAssemblyUtil;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
@Pseudo
@Mixin(RecipeScreen.class)
public abstract class RecipeScreenMixin {
	@Shadow private List<WidgetGroup> currentPage;
	@Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
	private void mouseScrolled(double mouseX, double mouseY, double horizontal, double amount, CallbackInfoReturnable<Boolean> cir) {
		if (!CCGClient.config.recipeViewer.showScrapContent || amount == 0) return;
		for (WidgetGroup group : currentPage) {
			if (!(group.recipe instanceof JemiRecipe<?> jemi)) continue;
			if (!(jemi.recipe instanceof RecipeHolder<?> holder)) continue;
			if (!(holder.value() instanceof SequencedAssemblyRecipe recipe)) continue;
			if (recipe.getOutputChance() == 1) continue;
			if (!SequencedAssemblyUtil.isOverJunkSlot(mouseX - group.x, mouseY - group.y)) continue;
			if (!SequencedAssemblyUtil.scrollJunk(recipe, amount)) continue;
			cir.setReturnValue(true);
			return;
		}
	}
}
