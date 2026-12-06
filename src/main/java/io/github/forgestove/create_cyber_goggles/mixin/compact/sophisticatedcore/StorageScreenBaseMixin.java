package io.github.forgestove.create_cyber_goggles.mixin.compact.sophisticatedcore;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ItemCountFontUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@MixinCondition(require = Mods.sophisticatedcore)
@Pseudo
@Mixin(value = StorageScreenBase.class, remap = false)
public class StorageScreenBaseMixin {
	@Inject(method = "renderStackCount", at = @At("HEAD"), cancellable = true)
	public void renderStackCount(GuiGraphics gui, String count, int x, int y, CallbackInfo ci) {
		if (!CCG.config.misc.createStackCount.enableCreateStyleStackCount) return;
		Component component = ItemCountFontUtil.getStyledAmount(count);
		ItemCountFontUtil.renderSizeLabel(gui, ClientUtil.mc.font, x, y, component);
		ci.cancel();
	}
}
