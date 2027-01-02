package io.github.forgestove.create_cyber_goggles.mixin.misc.factoryPanel;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionHandler;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSupportBehaviour;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.factoryPanel.FactoryPanelUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FactoryPanelConnectionHandler.class)
public abstract class FactoryPanelConnectionHandlerMixin {
	@Shadow static FactoryPanelPosition validRelocationTarget;
	@Shadow static FactoryPanelPosition connectingFrom;
	@Shadow static boolean relocating;
	@Shadow static AABB connectingFromBox;
	@Inject(
		method = "clientTick", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBlock;connectedDirection(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/core/Direction;"
	), cancellable = true
	)
	private static void clientTick(
		CallbackInfo ci,
		@Local(name = "pos") BlockPos pos,
		@Local(name = "slot") PanelSlot slot,
		@Local(name = "blockState") BlockState blockState,
		@Local(name = "offsetPos") Vec3 offsetPos
	) {
		if (!CCGClient.config.goggles.betterFactoryGauge) return;
		BlockState targetState = FactoryPanelUtil.facingState(blockState, ClientUtil.mc.hitResult, new FactoryPanelPosition(pos, slot));
		PanelSlot targetSlot = FactoryPanelBlock.getTargetedSlot(pos, targetState, offsetPos);
		validRelocationTarget = new FactoryPanelPosition(pos, targetSlot);
		Outliner.getInstance()
			.showAABB("target", FactoryPanelConnectionHandler.getBB(targetState, validRelocationTarget))
			.colored(0xeeeeee).disableLineNormals().lineWidth(1 / 16F);
		ci.cancel();
	}
	@WrapMethod(
		method = "checkForIssues(Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;)Ljava/lang/String;"
	)
	private static String checkForIssues(FactoryPanelBehaviour from, FactoryPanelBehaviour to, Operation<String> original) {
		if (!CCGClient.config.goggles.betterFactoryGauge) return original.call(from, to);
		return null;
	}
	@WrapMethod(
		method = "checkForIssues(Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelSupportBehaviour;)Ljava/lang/String;"
	)
	private static String checkForIssues(FactoryPanelBehaviour from, FactoryPanelSupportBehaviour to, Operation<String> original) {
		if (!CCGClient.config.goggles.betterFactoryGauge) return original.call(from, to);
		return null;
	}
	@WrapMethod(method = "onRightClick")
	private static boolean onRightClick(Operation<Boolean> original) {
		boolean wasRelocating = relocating;
		FactoryPanelPosition from = connectingFrom;
		FactoryPanelPosition target = validRelocationTarget;
		HitResult hitResult = ClientUtil.mc.hitResult;
		boolean engaged = CCGClient.config.goggles.betterFactoryGauge
			&& wasRelocating && from != null && target != null && ClientUtil.mc.player != null && !ClientUtil.mc.player.isShiftKeyDown();
		if (!engaged) return original.call();
		if (FactoryPanelUtil.shouldDetour(from, target)) {
			FactoryPanelUtil.relocateViaDetour(from, target);
			connectingFrom = null;
			connectingFromBox = null;
			validRelocationTarget = null;
			relocating = false;
			return true;
		}
		boolean result = original.call();
		FactoryPanelUtil.rotatePanelTo(hitResult, from, target);
		return result;
	}
}
