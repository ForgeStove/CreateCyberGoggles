package io.github.forgestove.create_cyber_goggles.mixin.chainConveyor;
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
import net.minecraft.core.BlockPos;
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
@Mixin(value = ChainConveyorInteractionHandler.class, remap = false)
public abstract class ChainConveyorInteractionHandlerMixin {
	@Shadow public static BlockPos selectedConnection, selectedLift;
	@Shadow public static float selectedChainPosition;
	@Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
	private static void isActive(CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.chainConveyor.alwaysAllowRiding) return;
		if (mc.player == null) {
			cir.setReturnValue(false);
			return;
		}
		var mainHandItem = mc.player.getMainHandItem();
		if (getBlock(ChainConveyorBlock.class) == null || !mc.player.isShiftKeyDown()
			&& !mainHandItem.getItem().equals(Items.CHAIN)
			&& !AllBlocks.CHAIN_CONVEYOR.isIn(mainHandItem)) cir.setReturnValue(true);
	}
	@WrapOperation(
		method = "onUse",
		at = @At(value = "INVOKE", target = "Lcom/simibubi/create/AllTags$AllItemTags;matches(Lnet/minecraft/world/item/ItemStack;)Z")
	)
	private static boolean onUse(AllItemTags instance, ItemStack stack, Operation<Boolean> original) {
		return !CCG.config.chainConveyor.alwaysAllowRiding && original.call(instance, stack);
	}
	@Inject(method = "onUse", at = @At("TAIL"))
	private static void injectTail(CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.chainConveyor.alwaysAllowRiding) return;
		if (mc.player == null) return;
		if (!mc.player.isShiftKeyDown()) {
			ChainConveyorRidingHandler.embark(selectedLift, selectedChainPosition, selectedConnection);
			return;
		}
		if (selectedConnection == null) return;
		var mainHandItem = mc.player.getMainHandItem();
		sendToServer(new ChainConveyorConnectionPacket(
			selectedLift,
			selectedLift.offset(selectedConnection),
			mainHandItem.isEmpty() ? AllItems.WRENCH.asStack() : mainHandItem,
			false
		));
	}
}
