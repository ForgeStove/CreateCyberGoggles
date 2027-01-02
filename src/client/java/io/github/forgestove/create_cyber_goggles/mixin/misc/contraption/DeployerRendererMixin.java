package io.github.forgestove.create_cyber_goggles.mixin.misc.contraption;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.contraption.DeployerSupplementRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(DeployerRenderer.class)
public abstract class DeployerRendererMixin {
	@ModifyExpressionValue(
		method = "renderInContraption", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/kinetics/deployer/DeployerRenderer;getHandPose(Lcom/simibubi/create/content/kinetics/deployer/DeployerBlockEntity$Mode;)Ldev/engine_room/flywheel/lib/model/baked/PartialModel;"
	)
	)
	private static PartialModel handPose(PartialModel original, @Local(argsOnly = true) MovementContext context) {
		if (!CCGClient.config.contraption.fixContraptionRender) return original;
		return DeployerSupplementRenderer.getHandPose(context);
	}
}
