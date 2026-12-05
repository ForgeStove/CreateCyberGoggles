package io.github.forgestove.create_cyber_goggles.mixin.misc.patches;
import com.simibubi.create.foundation.utility.FilesHelper;
import io.github.forgestove.create_cyber_goggles.CCG;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = FilesHelper.class, remap = false)
public abstract class FilesHelperMixin {
	@Inject(method = "slug", at = @At("HEAD"), cancellable = true)
	private static void slug(String name, CallbackInfoReturnable<String> cir) {
		if (CCG.config.schematic.fixSchematicName) cir.setReturnValue(name.replaceAll("[\\\\/:*?\"<>|]+", "_"));
	}
}
