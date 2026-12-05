package io.github.forgestove.create_cyber_goggles.mixin.accessor;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value = DepotBehaviour.class, remap = false)
public interface DepotBehaviourAccessor {
	@Accessor
	TransportedItemStack getHeldItem();
	@Accessor
	DepotItemHandler getItemHandler();
}
