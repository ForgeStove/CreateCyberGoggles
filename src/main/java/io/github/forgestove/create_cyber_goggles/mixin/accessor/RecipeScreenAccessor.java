package io.github.forgestove.create_cyber_goggles.mixin.accessor;
import dev.emi.emi.screen.RecipeScreen;
import dev.emi.emi.screen.WidgetGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
@Pseudo
@Mixin(value = RecipeScreen.class, remap = false)
public interface RecipeScreenAccessor {
	@Accessor
	List<WidgetGroup> getCurrentPage();
}
