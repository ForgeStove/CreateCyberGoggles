package io.github.forgestove.create_cyber_goggles.foundation.sync;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.ContraptionHandler;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.foundation.networking.ISyncPersistentData.PersistentDataPacket;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;

import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
public class ContraptionDataSync {
	private static final String ROOT_KEY = CCG.ID + ":contraption_data";
	private static final Map<Class<? extends Block>, ServerDataProvider> PROVIDERS = new IdentityHashMap<>();
	private static final Map<AbstractContraptionEntity, CompoundTag> LAST_SENT = new WeakHashMap<>();
	public static void register(Class<? extends Block> blockType, ServerDataProvider provider) {
		PROVIDERS.put(blockType, provider);
	}
	public static void onServerTick(Post event) {
		if (!CCG.config.misc.fixContraptionRender) return;
		int tick = event.getServer().getTickCount();
		boolean periodic = tick % 20 == 0;
		for (ServerLevel level : event.getServer().getAllLevels())
			for (WeakReference<AbstractContraptionEntity> ref : ContraptionHandler.loadedContraptions.get(level).values()) {
				AbstractContraptionEntity entity = ref.get();
				if (entity == null || !entity.isAlive() || entity.getContraption() == null) continue;
				CompoundTag root = capture(entity);
				if (root.isEmpty()) continue;
				CompoundTag previous = LAST_SENT.get(entity);
				boolean changed = !root.equals(previous);
				if (!changed && !periodic) continue;
				LAST_SENT.put(entity, root);
				CompoundTag persistent = entity.getPersistentData().copy();
				persistent.put(ROOT_KEY, root.copy());
				CatnipServices.NETWORK.sendToClientsTrackingEntity(entity, new PersistentDataPacket(entity.getId(), persistent));
			}
	}
	private static CompoundTag capture(AbstractContraptionEntity entity) {
		Contraption contraption = entity.getContraption();
		var root = new CompoundTag();
		for (var actor : contraption.getActors()) {
			MovementContext context = actor.getRight();
			if (context == null) continue;
			var info = actor.getLeft();
			ServerDataProvider provider = findProvider(info.state().getBlock());
			if (provider == null) continue;
			CompoundTag data = provider.capture(context);
			if (data == null) continue;
			root.put(Long.toString(info.pos().asLong()), data);
		}
		return root;
	}
	private static ServerDataProvider findProvider(Block block) {
		for (Class<?> type = block.getClass(); type != null && Block.class.isAssignableFrom(type); type = type.getSuperclass()) {
			ServerDataProvider provider = PROVIDERS.get(type);
			if (provider != null) return provider;
		}
		return null;
	}
	public static CompoundTag getActorData(AbstractContraptionEntity entity, BlockPos localPos) {
		if (entity == null) return null;
		CompoundTag persistent = entity.getPersistentData();
		if (!persistent.contains(ROOT_KEY, Tag.TAG_COMPOUND)) return null;
		CompoundTag root = persistent.getCompound(ROOT_KEY);
		String key = Long.toString(localPos.asLong());
		if (!root.contains(key, Tag.TAG_COMPOUND)) return null;
		return root.getCompound(key);
	}
}
