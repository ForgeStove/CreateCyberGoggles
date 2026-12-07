package io.github.forgestove.create_cyber_goggles.mixin.misc.gui;
import net.createmod.catnip.gui.element.GuiGameElement.GuiRenderBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(GuiRenderBuilder.class)
public interface GuiRenderBuilderAccessor {
	@Accessor
	int getColor();
}
