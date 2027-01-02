package io.github.forgestove.create_cyber_goggles.mixin.misc.wrench;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(ValueSettingsInputHandler.class)
public abstract class ValueSettingsInputHandlerMixin {
	@WrapOperation(
		method = "onBlockActivated",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z")
	)
	private static boolean tick(ItemStack instance, TagKey<Item> tag, Operation<Boolean> original) {
		if (CommonUtil.isServer()) return original.call(instance, tag);
		return CCGClient.config.wrench.alwaysShowScrollValue || original.call(instance, tag);
	}
	@WrapOperation(
		method = "onBlockActivated", at = @At(
		value = "INVOKE", target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/ValueSettingsBehaviour;onlyVisibleWithWrench()Z"
	)
	)
	private static boolean tick(ValueSettingsBehaviour instance, Operation<Boolean> original) {
		if (CommonUtil.isServer()) return original.call(instance);
		return CCGClient.config.wrench.alwaysShowScrollValue || original.call(instance);
	}
}
