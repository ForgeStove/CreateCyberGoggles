package io.github.forgestove.create_cyber_goggles.mixin.misc.contraption;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import io.github.forgestove.create_cyber_goggles.content.contraption.ContraptionSupplements;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ContraptionEntityRenderer.class)
public abstract class ContraptionEntityRendererMixin {
	@Inject(method = "renderActors", at = @At("TAIL"))
	private static void renderActorsSupplement(
		Level level,
		VirtualRenderWorld renderWorld,
		Contraption contraption,
		ContraptionMatrices matrices,
		MultiBufferSource buffers,
		CallbackInfo ci
	) {
		ContraptionSupplements.render(contraption, renderWorld, matrices, buffers);
	}
}
