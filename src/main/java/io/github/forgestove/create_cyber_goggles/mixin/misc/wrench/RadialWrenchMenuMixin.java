package io.github.forgestove.create_cyber_goggles.mixin.misc.wrench;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenu;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.content.wrench.WrenchMenuUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
@Mixin(RadialWrenchMenu.class)
public abstract class RadialWrenchMenuMixin {
	@Inject(method = "tryCreateFor", at = @At("HEAD"), cancellable = true)
	private static void tryCreateFor(BlockState state, BlockPos pos, Level level, CallbackInfoReturnable<Optional<RadialWrenchMenu>> cir) {
		if (!CCG.config.misc.wrench.enchancedRotationMenu) return;
		boolean isCreative = ClientUtil.mc.player != null && ClientUtil.mc.player.isCreative();
		if (!isCreative && RadialWrenchMenu.BLOCK_BLACKLIST.contains(RegisteredObjectsHelper.getKeyOrThrow(state.getBlock()))) {
			cir.setReturnValue(Optional.empty());
			return;
		}
		List<Entry<Property<?>, String>> properties = new ArrayList<>();
		for (Property<?> property : state.getProperties()) {
			Entry<Property<?>, String> entry = Map.entry(property, property.getName());
			if (isCreative || !WrenchMenuUtil.PROPERTIES_BLACKLIST.contains(entry.getKey())) properties.add(entry);
		}
		if (properties.isEmpty()) {
			cir.setReturnValue(Optional.empty());
			return;
		}
		cir.setReturnValue(Optional.of(init(state, pos, level, properties)));
	}
	@Invoker("<init>")
	static RadialWrenchMenu init(BlockState state, BlockPos pos, Level level, List<Entry<Property<?>, String>> properties) {
		throw new AssertionError();
	}
}
