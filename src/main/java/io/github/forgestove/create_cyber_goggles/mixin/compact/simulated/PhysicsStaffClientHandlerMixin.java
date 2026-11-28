package io.github.forgestove.create_cyber_goggles.mixin.compact.simulated;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.simulated_team.simulated.content.physics_staff.PhysicsStaffClientHandler;
import dev.simulated_team.simulated.content.physics_staff.PhysicsStaffClientHandler.ClientDragSession;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo
@Mixin(PhysicsStaffClientHandler.class)
public abstract class PhysicsStaffClientHandlerMixin {
	@Shadow @Nullable private ClientDragSession dragSession;
	@Inject(method = "tick", at = @At("TAIL"))
	private void tick(CallbackInfo ci) {
		if (dragSession == null) return;
		if (ClientUtil.mc.player == null) return;
		if (!CCGKey.correctionSublevel.isDown()) return;
		SubLevel subLevel = dragSession.dragSubLevel();
		Vector3dc localAnchor = dragSession.dragLocalAnchor();
		dragSession = new ClientDragSession(
			subLevel,
			localAnchor,
			new Quaterniond(), clampDistance(ClientUtil.mc.player.getEyePosition()
				.distanceTo(subLevel.logicalPose().transformPosition(JOMLConversion.toMojang(localAnchor))))
		);
	}
	@Shadow
	protected abstract double clampDistance(double distance);
}
