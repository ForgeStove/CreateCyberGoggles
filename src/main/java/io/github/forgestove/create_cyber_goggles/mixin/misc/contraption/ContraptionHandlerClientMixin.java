package io.github.forgestove.create_cyber_goggles.mixin.misc.contraption;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.contraptions.ContraptionHandlerClient;
import com.simibubi.create.foundation.utility.RaycastHelper;
import io.github.forgestove.create_cyber_goggles.content.contraption.ContraptionHitResult;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.data.Couple;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ContraptionHandlerClient.class)
public abstract class ContraptionHandlerClientMixin {
	@Inject(method = "rightClickingOnContraptionsGetsHandledLocally", at = @At("HEAD"), cancellable = true)
	private static void rightClickingOnContraptionsGetsHandledLocally(InteractionKeyMappingTriggered event, CallbackInfo ci) {
		if (!CCGKey.clickPenetrate.isDown()) return;
		if (ClientUtil.mc.player == null) return;
		event.setCanceled(false);
		event.setSwingHand(true);
		ci.cancel();
	}
	@ModifyReturnValue(method = "getRayInputs", at = @At("RETURN"))
	private static Couple<Vec3> keepFullReachOnContraption(Couple<Vec3> original, @Local(argsOnly = true) LocalPlayer player) {
		if (!(ClientUtil.mc.hitResult instanceof ContraptionHitResult)) return original;
		Vec3 origin = original.getFirst();
		Vec3 target = RaycastHelper.getTraceTarget(player, player.blockInteractionRange(), origin);
		return Couple.create(origin, target);
	}
}
