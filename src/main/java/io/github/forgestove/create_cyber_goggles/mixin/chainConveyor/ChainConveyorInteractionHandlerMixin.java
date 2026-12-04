package io.github.forgestove.create_cyber_goggles.mixin.chainConveyor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.zurrtum.create.client.content.kinetics.chainConveyor.ChainConveyorRidingHandler;
import com.zurrtum.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.zurrtum.create.infrastructure.packet.c2s.ChainConveyorConnectionPacket;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.getBlock;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.mc;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.sendToServer;
@Mixin(ChainConveyorInteractionHandler.class)
public abstract class ChainConveyorInteractionHandlerMixin {
	@Shadow public static BlockPos selectedConnection, selectedLift;
	@Shadow public static float selectedChainPosition;
	@Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
	private static void isActive(CallbackInfoReturnable<Boolean> returnable) {
		if (!CCG.config.chainConveyor.alwaysAllowRidingChain) return;
		if (mc.player == null) {
			returnable.setReturnValue(false);
			return;
		}
		var mainHandItem = mc.player.getMainHandItem();
		if (getBlock(ChainConveyorBlock.class) == null || !mc.player.isShiftKeyDown()
			&& !mainHandItem.getItem().equals(Items.IRON_CHAIN)
			&& !mainHandItem.is(AllBlocks.CHAIN_CONVEYOR.asItem())) returnable.setReturnValue(true);
	}
	@WrapOperation(
		method = "onUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z")
	)
	private static boolean onUse(ItemStack instance, TagKey<Item> tag, Operation<Boolean> original) {
		return !CCG.config.chainConveyor.alwaysAllowRidingChain && original.call(instance, tag);
	}
	@Inject(method = "onUse", at = @At("TAIL"))
	private static void injectTail(CallbackInfoReturnable<Boolean> returnable) {
		if (!CCG.config.chainConveyor.alwaysAllowRidingChain) return;
		if (mc.player == null) return;
		if (!mc.player.isShiftKeyDown()) {
			ChainConveyorRidingHandler.embark(mc, selectedLift, selectedChainPosition, selectedConnection);
			return;
		}
		if (selectedConnection == null) return;
		var mainHandItem = mc.player.getMainHandItem();
		sendToServer(new ChainConveyorConnectionPacket(
			selectedLift,
			selectedLift.offset(selectedConnection),
			mainHandItem.isEmpty() ? AllItems.WRENCH.getDefaultInstance() : mainHandItem,
			false
		));
	}
}
