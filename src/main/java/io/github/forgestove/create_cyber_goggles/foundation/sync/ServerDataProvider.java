package io.github.forgestove.create_cyber_goggles.foundation.sync;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.minecraft.nbt.CompoundTag;
public interface ServerDataProvider {
	CompoundTag capture(MovementContext context);
}
