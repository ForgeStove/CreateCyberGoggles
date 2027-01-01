package io.github.forgestove.create_cyber_goggles.mixin.misc.schematic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.SchematicItem;
import com.simibubi.create.foundation.utility.CreatePaths;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicFolderUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
@Mixin(SchematicItem.class)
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
		Path resolved = SchematicFolderUtil.resolveUploadPath(path.getFileName().toString());
		return original.call(resolved == null ? path : resolved, options);
	}
	@WrapOperation(
		method = "appendHoverText", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
	)
	)
	private static Object displayDecodedName(ItemStack stack, DataComponentType<?> type, Operation<Object> original) {
		Object value = original.call(stack, type);
		return value instanceof String name ? SchematicFolderUtil.displayUploadName(name) : value;
	}
}
