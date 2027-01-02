package io.github.forgestove.create_cyber_goggles.mixin.compact.simulated;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.mixinterface.block_properties.BlockStateExtension;
import dev.simulated_team.simulated.client.BlockPropertiesTooltip;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BlockItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo
@Mixin(BlockPropertiesTooltip.class)
public abstract class BlockPropertiesTooltipMixin {
	@Inject(method = "getMassComponent", at = @At(value = "RETURN", ordinal = 0), cancellable = true)
	private static void getMassComponent(
		BlockStateExtension properties,
		BlockItem item,
		boolean showNumbers,
		CallbackInfoReturnable<Component> cir,
		@Local(name = "mass") double mass
	) {
		if (!CCGClient.config.aeronautics.alwaysShowMass) return;
		MutableComponent comp = CCGLang.translateDirect("tooltip.mass.medium");
		if (showNumbers) comp.append(formatValue("simulated.unit.mass", mass).withStyle(ChatFormatting.DARK_GRAY));
		cir.setReturnValue(comp);
	}
	@Shadow
	private static MutableComponent formatValue(String key, double value) {
		throw new UnsupportedOperationException();
	}
	@Inject(method = "getFrictionComponent", at = @At(value = "RETURN", ordinal = 0), cancellable = true)
	private static void getFrictionComponent(
		BlockStateExtension properties,
		BlockItem item,
		boolean showNumbers,
		CallbackInfoReturnable<Component> cir,
		@Local(name = "friction") double friction
	) {
		if (!CCGClient.config.aeronautics.alwaysShowFriction) return;
		MutableComponent comp = CCGLang.translateDirect("tooltip.friction.medium");
		if (showNumbers) comp.append(formatValue("simulated.unit.friction", friction).withStyle(ChatFormatting.DARK_GRAY));
		cir.setReturnValue(comp);
	}
}
