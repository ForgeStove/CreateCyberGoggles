package io.github.forgestove.create_cyber_goggles.mixin.accessor;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.createmod.catnip.gui.element.ScreenElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value = IconButton.class, remap = false)
public interface IconButtonAccessor {
	@Accessor
	ScreenElement getIcon();
}
