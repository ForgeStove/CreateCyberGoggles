package io.github.forgestove.create_cyber_goggles.mixin.misc.contraption;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.deployer.DeployerActorVisual;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.contraption.DeployerSupplementRenderer;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.ActorVisualAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(DeployerActorVisual.class)
public abstract class DeployerActorVisualMixin {
	@Shadow TransformedInstance hand;
	@Unique PartialModel ccg$handPose;
	@ModifyExpressionValue(
		method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/kinetics/deployer/DeployerRenderer;getHandPose(Lcom/simibubi/create/content/kinetics/deployer/DeployerBlockEntity$Mode;)Ldev/engine_room/flywheel/lib/model/baked/PartialModel;"
	)
	)
	private static PartialModel handPose(PartialModel original, @Local(argsOnly = true) MovementContext context) {
		if (!CCGClient.config.contraption.fixContraptionRender) return original;
		return DeployerSupplementRenderer.getHandPose(context);
	}
	@Inject(method = "<init>", at = @At("TAIL"))
	private void initHandPose(
		VisualizationContext visualizationContext,
		VirtualRenderWorld simulationWorld,
		MovementContext context,
		CallbackInfo ci
	) {
		ccg$handPose = DeployerSupplementRenderer.getHandPose(context);
	}
	@Inject(method = "beginFrame", at = @At("HEAD"))
	private void updateHandPose(CallbackInfo ci) {
		if (!CCGClient.config.contraption.fixContraptionRender) return;
		var accessor = (ActorVisualAccessor) this;
		PartialModel desired = DeployerSupplementRenderer.getHandPose(accessor.getContext());
		if (desired == ccg$handPose) return;
		ccg$handPose = desired;
		accessor.getInstancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(desired)).stealInstance(hand);
	}
}
