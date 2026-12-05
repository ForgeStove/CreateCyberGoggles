package io.github.forgestove.create_cyber_goggles.mixin.misc.patches;
import dev.engine_room.flywheel.lib.backend.SimpleBackend;
import io.github.forgestove.create_cyber_goggles.CCG;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = SimpleBackend.class, remap = false)
public abstract class SimpleBackendMixin {
	@Inject(method = "isSupported", at = @At("HEAD"), cancellable = true)
	public void isSupported(CallbackInfoReturnable<Boolean> cir) {
		try {
			if (CCG.config.misc.forcedBackend) cir.setReturnValue(true);
		} catch (Throwable ignored) {}
	}
}
