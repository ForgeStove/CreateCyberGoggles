package io.github.forgestove.create_cyber_goggles.mixin.misc.chainConveyor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRidingHandler;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value = ChainConveyorInteractionHandler.class, remap = false)
public abstract class ChainConveyorInteractionHandlerMixin {
	@Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
	private static void isActive(CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.misc.chainConveyor.alwaysAllowRidingChain) return;
		if (ClientUtil.mc.player == null) {
			cir.setReturnValue(false);
			return;
		}
		ItemStack mainHandItem = ClientUtil.mc.player.getMainHandItem();
		if (ClientUtil.getBlock(ChainConveyorBlock.class) == null || !ClientUtil.mc.player.isShiftKeyDown() && !mainHandItem.getItem()
			.equals(Items.CHAIN) && !AllBlocks.CHAIN_CONVEYOR.isIn(mainHandItem)) cir.setReturnValue(true);
	}
	@WrapOperation(
		method = "onUse",
		at = @At(value = "INVOKE", target = "Lcom/simibubi/create/AllTags$AllItemTags;matches(Lnet/minecraft/world/item/ItemStack;)Z")
	)
	private static boolean onUse(AllItemTags instance, ItemStack stack, Operation<Boolean> original) {
		return !CCG.config.misc.chainConveyor.alwaysAllowRidingChain && original.call(instance, stack);
	}
	@Inject(method = "onUse", at = @At("TAIL"))
	private static void injectTail(CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.misc.chainConveyor.alwaysAllowRidingChain) return;
		if (ClientUtil.mc.player == null) return;
		if (!ClientUtil.mc.player.isShiftKeyDown()) {
			ChainConveyorRidingHandler.embark(
				ChainConveyorInteractionHandler.selectedLift,
				ChainConveyorInteractionHandler.selectedChainPosition,
				ChainConveyorInteractionHandler.selectedConnection
			);
			return;
		}
		if (ChainConveyorInteractionHandler.selectedConnection == null) return;
		ItemStack mainHandItem = ClientUtil.mc.player.getMainHandItem();
		ClientUtil.sendToServer(new ChainConveyorConnectionPacket(
			ChainConveyorInteractionHandler.selectedLift,
			ChainConveyorInteractionHandler.selectedLift.offset(ChainConveyorInteractionHandler.selectedConnection),
			mainHandItem.isEmpty() ? AllItems.WRENCH.asStack() : mainHandItem,
			false
		));
	}
}
