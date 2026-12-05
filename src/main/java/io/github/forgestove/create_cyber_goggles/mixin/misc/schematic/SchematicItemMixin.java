package io.github.forgestove.create_cyber_goggles.mixin.misc.schematic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.SchematicItem;
import com.simibubi.create.foundation.utility.CreatePaths;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicFolderUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
@Mixin(value = SchematicItem.class, remap = false)
public abstract class SchematicItemMixin {
	@WrapOperation(
		method = "loadSchematic", at = @At(
		value = "INVOKE",
		target = "Ljava/nio/file/Files;newInputStream(Ljava/nio/file/Path;[Ljava/nio/file/OpenOption;)Ljava/io/InputStream;"
	)
	)
	private static InputStream openInputWithFallback(Path path, OpenOption[] options, Operation<InputStream> original) {
		if (Files.exists(path)) return original.call(path, options);
		if (!path.startsWith(CreatePaths.SCHEMATICS_DIR)) return original.call(path, options);
		String uploadName = path.getFileName().toString();
		Path fallback = SchematicFolderUtil.denormalizeUploadName(uploadName);
		if (fallback == null) return original.call(path, options);
		if (Files.exists(fallback)) return original.call(fallback, options);
		return original.call(path, options);
	}
}
