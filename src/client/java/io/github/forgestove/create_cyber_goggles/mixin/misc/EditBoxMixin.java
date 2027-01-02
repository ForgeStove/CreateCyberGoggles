package io.github.forgestove.create_cyber_goggles.mixin.misc;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(EditBox.class)
public abstract class EditBoxMixin {
	@Shadow private int maxLength;
	@Inject(method = "setMaxLength", at = @At("HEAD"), cancellable = true)
	public void setMaxLength(int maxLength, CallbackInfo ci) {
		if (!CCGClient.config.misc.infEditBoxLength) return;
		ci.cancel();
		this.maxLength = Integer.MAX_VALUE;
	}
}
