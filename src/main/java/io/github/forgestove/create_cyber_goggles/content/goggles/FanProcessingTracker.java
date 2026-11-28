package io.github.forgestove.create_cyber_goggles.content.goggles;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.infrastructure.config.AllConfigs;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class FanProcessingTracker {
	private static final Map<TransportedItemStack, ItemState> ITEMS = new HashMap<>();
	private static final Map<Integer, EntityState> ENTITIES = new HashMap<>();
	public static void trackItem(TransportedItemStack item, FanProcessingType type, long gameTime) {
		ItemState state = ITEMS.get(item);
		if (state == null) {
			ITEMS.put(item, new ItemState(type, gameTime, 1));
			return;
		}
		if (state.lastTick != gameTime) state.rate = 0;
		state.type = type;
		state.rate++;
		state.lastTick = gameTime;
	}
	public static @Nullable FanProcessingType itemType(TransportedItemStack item, Level level) {
		ItemState state = ITEMS.get(item);
		if (state == null || state.type == null) return null;
		if (level.getGameTime() - state.lastTick > 2) {
			ITEMS.remove(item);
			return null;
		}
		return state.type;
	}
	/** @return 按每 tick 实际处理次数折算后的剩余 tick；未被追踪时返回 {@code -1} */
	public static float itemRemaining(TransportedItemStack item, Level level) {
		ItemState state = ITEMS.get(item);
		if (state == null || state.type == null || level.getGameTime() - state.lastTick > 2) return -1;
		return item.processingTime / (float) Math.max(1, state.rate);
	}
	public static void tickEntities(Level level, AirCurrent airCurrent, List<Entity> entities) {
		if (airCurrent.direction == null || airCurrent.maxDistance <= 0) return;
		long gameTime = level.getGameTime();
		for (Entity entity : entities) {
			if (!(entity instanceof ItemEntity itemEntity)) continue;
			ItemStack stack = itemEntity.getItem();
			if (stack.isEmpty()) continue;
			var offset = (float) VecHelper.alignedDistanceToFace(
				itemEntity.position(),
				airCurrent.source.getAirCurrentPos(),
				airCurrent.direction
			);
			FanProcessingType type = airCurrent.getTypeAt(offset);
			if (type == null || !type.canProcess(stack, level)) continue;
			int id = itemEntity.getId();
			EntityState state = ENTITIES.get(id);
			if (state == null || state.type != type) {
				ENTITIES.put(id, new EntityState(type, processingTime(stack) - 1, gameTime, 1));
				continue;
			}
			if (state.lastTick != gameTime) state.rate = 0;
			state.rate++;
			state.remaining = Math.max(0, state.remaining - 1);
			state.lastTick = gameTime;
		}
		ENTITIES.values().removeIf(state -> gameTime - state.lastTick > 20);
	}
	public static void purge(long gameTime) {
		ITEMS.values().removeIf(state -> gameTime - state.lastTick > 20);
	}
	public static @Nullable FanProcessingType entityType(int entityId, Level level) {
		EntityState state = ENTITIES.get(entityId);
		if (state == null || level.getGameTime() - state.lastTick > 2) return null;
		return state.type;
	}
	/** @return 按每 tick 实际处理次数折算后的剩余 tick；未被追踪或已过期时返回 {@code -1} */
	public static float entityRemaining(int entityId, Level level) {
		EntityState state = ENTITIES.get(entityId);
		if (state == null || level.getGameTime() - state.lastTick > 2) return -1;
		return state.remaining / (float) Math.max(1, state.rate);
	}
	public static int processingTime(ItemStack stack) {
		return AllConfigs.server().kinetics.fanProcessingTime.get() * ((stack.getCount() - 1) / 16 + 1) + 1;
	}
	private static class ItemState {
		private FanProcessingType type;
		private int rate;
		private long lastTick;
		private ItemState(FanProcessingType type, long lastTick, int rate) {
			this.type = type;
			this.lastTick = lastTick;
			this.rate = rate;
		}
	}
	private static class EntityState {
		private final FanProcessingType type;
		private int remaining;
		private int rate;
		private long lastTick;
		private EntityState(FanProcessingType type, int remaining, long lastTick, int rate) {
			this.type = type;
			this.remaining = remaining;
			this.lastTick = lastTick;
			this.rate = rate;
		}
	}
}
