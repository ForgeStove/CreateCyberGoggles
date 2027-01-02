package io.github.forgestove.create_cyber_goggles.mixin.misc.wrench;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.contraptions.chassis.ChassisRangeDisplay;
import com.tterrag.registrate.util.entry.ItemEntry;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(ChassisRangeDisplay.class)
public abstract class ChassisRangeDisplayMixin {
	@WrapOperation(
		method = "tick",
		at = @At(value = "INVOKE", target = "Lcom/tterrag/registrate/util/entry/ItemEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z")
	)
	private static boolean tick(ItemEntry<?> instance, ItemStack stack, Operation<Boolean> original) {
		return CCGClient.config.wrench.alwaysShowScrollValue || original.call(instance, stack);
	}
}
