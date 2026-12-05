package io.github.forgestove.create_cyber_goggles.mixin.accessor;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
@Mixin(value = RedstoneRequesterScreen.class, remap = false)
public interface RedstoneRequesterScreenAccessor {
	@Accessor
	List<Integer> getAmounts();
	@Accessor
	EditBox getAddressBox();
	@Accessor
	IconButton getAllowPartial();
	@Accessor
	IconButton getDontAllowPartial();
}
