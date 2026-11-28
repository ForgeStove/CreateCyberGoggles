package io.github.forgestove.create_cyber_goggles.mixin.compact.arsNouveau;
import com.hollingsworth.arsnouveau.client.container.CraftingTerminalScreen;
import com.hollingsworth.arsnouveau.client.container.NumberFormatUtil;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ItemCountFontUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo
@Mixin(CraftingTerminalScreen.class)
public class CraftingTerminalScreenMixin {
	@Inject(method = "drawStackSize", at = @At("HEAD"), cancellable = true)
	public void drawStackSize(GuiGraphics gui, Font font, long size, int x, int y, CallbackInfo ci) {
		if (!CCG.config.misc.createStackCount.enableCreateStyleStackCount) return;
		ItemCountFontUtil.renderSizeLabel(gui, font, x, y, ItemCountFontUtil.getStyledAmount(NumberFormatUtil.formatNumber(size)));
		ci.cancel();
	}
}
