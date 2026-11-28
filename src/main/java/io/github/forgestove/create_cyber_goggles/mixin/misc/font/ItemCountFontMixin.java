package io.github.forgestove.create_cyber_goggles.mixin.misc.font;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ItemCountFontUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(GuiGraphics.class)
public abstract class ItemCountFontMixin {
	@WrapOperation(
		method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"
		)
	)
	public int wrapDrawString(
		GuiGraphics gui,
		Font font,
		String text,
		int strX,
		int strY,
		int color,
		boolean dropShadow,
		Operation<Integer> original,
		@Local(ordinal = 0, argsOnly = true) int itemX
	) {
		if (!CCG.config.misc.createStackCount.enableCreateStyleStackCount)
			return original.call(gui, font, text, strX, strY, color, dropShadow);
		Component styled = ItemCountFontUtil.getStyledAmount(text);
		int x = itemX + 16 - font.width(styled);
		return gui.drawString(font, styled, x, strY, color);
	}
}
