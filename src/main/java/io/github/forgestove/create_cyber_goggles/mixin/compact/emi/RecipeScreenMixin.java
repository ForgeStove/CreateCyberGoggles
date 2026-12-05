package io.github.forgestove.create_cyber_goggles.mixin.compact.emi;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import dev.emi.emi.jemi.JemiRecipe;
import dev.emi.emi.screen.RecipeScreen;
import dev.emi.emi.screen.WidgetGroup;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.SequencedAssemblyUtil;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.RecipeScreenAccessor;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo
@Mixin(RecipeScreen.class)
public abstract class RecipeScreenMixin {
	@Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
	private void mouseScrolled(double mouseX, double mouseY, double amount, CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.misc.jei.showScrapContent || amount == 0) return;
		for (WidgetGroup group : ((RecipeScreenAccessor) this).getCurrentPage()) {
			if (!(group.recipe instanceof JemiRecipe<?> jemi)) continue;
			if (!(jemi.recipe instanceof Recipe<?> recipe)) continue;
			if (!(recipe instanceof SequencedAssemblyRecipe assemblyRecipe)) continue;
			if (assemblyRecipe.getOutputChance() == 1) continue;
			if (!SequencedAssemblyUtil.isOverJunkSlot(mouseX - group.x, mouseY - group.y)) continue;
			if (!SequencedAssemblyUtil.scrollJunk(assemblyRecipe, amount)) continue;
			cir.setReturnValue(true);
			return;
		}
	}
}
