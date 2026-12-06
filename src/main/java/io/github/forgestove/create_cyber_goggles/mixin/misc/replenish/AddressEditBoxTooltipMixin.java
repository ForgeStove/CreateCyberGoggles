package io.github.forgestove.create_cyber_goggles.mixin.misc.replenish;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.AddressEditBox;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.gui.ScissorArea;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
@Mixin(value = AddressEditBox.class, remap = false)
public abstract class AddressEditBoxTooltipMixin {
	@WrapOperation(
		method = "renderWidget",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;renderComponentTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V"
		)
	)
	private void renderTooltipOutsideScissor(
		GuiGraphics gui,
		Font font,
		List<Component> text,
		int mouseX,
		int mouseY,
		Operation<Void> original
	) {
		if (!CCG.config.misc.autoReplenishStock) return;
		if (!(ClientUtil.mc.screen instanceof ScissorArea area)) {
			original.call(gui, font, text, mouseX, mouseY);
			return;
		}
		gui.disableScissor();
		original.call(gui, font, text, mouseX, mouseY);
		gui.flush();
		gui.enableScissor(area.scissorLeft(), area.scissorTop(), area.scissorRight(), area.scissorBottom());
	}
}
