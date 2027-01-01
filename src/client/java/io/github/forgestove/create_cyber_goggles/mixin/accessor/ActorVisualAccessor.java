package io.github.forgestove.create_cyber_goggles.mixin.accessor;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ActorVisual.class)
public interface ActorVisualAccessor {
	@Accessor
	InstancerProvider getInstancerProvider();
	@Accessor
	MovementContext getContext();
}
