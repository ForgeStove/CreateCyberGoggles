package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import net.minecraft.client.renderer.MultiBufferSource;
public interface ContraptionSupplementRenderer {
	void render(
		Contraption contraption,
		MovementContext context,
		VirtualRenderWorld renderWorld,
		ContraptionMatrices matrices,
		PoseStack ms,
		MultiBufferSource buffers,
		float partialTicks
	);
}
