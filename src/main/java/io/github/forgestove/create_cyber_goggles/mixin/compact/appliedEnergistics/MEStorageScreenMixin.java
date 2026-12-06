package io.github.forgestove.create_cyber_goggles.mixin.compact.appliedEnergistics;
import appeng.client.gui.me.common.MEStorageScreen;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ItemCountFontUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
@MixinCondition(require = Mods.ae2)
@Pseudo
@Mixin(value = MEStorageScreen.class, remap = false)
public class MEStorageScreenMixin {
	@WrapOperation(
		method = "renderSlot", at = @At(
		value = "INVOKE",
		target = "Lappeng/client/gui/me/common/StackSizeRenderer;renderSizeLabel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;FFLjava/lang/String;Z)V",
		ordinal = 0
	)
	)
	public void renderSlot(GuiGraphics gui, Font font, float x, float y, String text, boolean largeFonts, Operation<Void> original) {
		if (!CCG.config.misc.createStackCount.enableCreateStyleStackCount) {
			original.call(gui, font, x, y, text, largeFonts);
			return;
		}
		ItemCountFontUtil.renderSizeLabel(gui, font, x, y, ItemCountFontUtil.getStyledAmount(text));
	}
}
