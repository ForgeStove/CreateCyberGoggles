package io.github.forgestove.create_cyber_goggles.mixin.compact.obscureTooltips;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.ItemTooltip;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderTooltipEvent.Pre;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
@MixinCondition(require = Mods.obscure_tooltips)
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin implements Self<GuiGraphics> {
	@Shadow(remap = false) private ItemStack tooltipStack;
	@SuppressWarnings("UnstableApiUsage")
	@WrapMethod(method = "renderTooltipInternal")
	public void render(
		Font font,
		List<ClientTooltipComponent> components,
		int mouseX,
		int mouseY,
		ClientTooltipPositioner tooltipPositioner,
		Operation<Void> original
	) {
		if (!components.isEmpty()) {
			Pre preEvent = ForgeHooksClient.onRenderTooltipPre(
				tooltipStack,
				thiz(),
				mouseX,
				mouseY,
				thiz().guiWidth(),
				thiz().guiHeight(),
				components,
				font,
				tooltipPositioner
			);
			ItemTooltip.renderTooltipPre(preEvent);
		}
		original.call(font, components, mouseX, mouseY, tooltipPositioner);
	}
}
