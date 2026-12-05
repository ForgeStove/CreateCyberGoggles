package io.github.forgestove.create_cyber_goggles.mixin.misc.wrench;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(value = ValueSettingsInputHandler.class, remap = false)
public abstract class ValueSettingsInputHandlerMixin {
	@WrapOperation(
		method = "onBlockActivated", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/AllTags$AllItemTags;matches(Lnet/minecraft/world/item/ItemStack;)Z",
		remap = false
	)
	)
	private static boolean alwaysShowWrenchTag(AllItemTags instance, ItemStack stack, Operation<Boolean> original) {
		return CommonUtil.isServer()
			? original.call(instance, stack)
			: CCG.config.misc.wrench.alwaysShowScrollValue || original.call(instance, stack);
	}
	@WrapOperation(
		method = "onBlockActivated", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/ValueSettingsBehaviour;onlyVisibleWithWrench()Z",
		remap = false
	)
	)
	private static boolean alwaysShowWrenchVisibility(ValueSettingsBehaviour instance, Operation<Boolean> original) {
		return CommonUtil.isServer() ? original.call(instance) : CCG.config.misc.wrench.alwaysShowScrollValue || original.call(instance);
	}
}
