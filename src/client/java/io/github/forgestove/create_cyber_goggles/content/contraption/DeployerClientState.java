package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import io.github.forgestove.create_cyber_goggles.foundation.sync.ContraptionDataSync;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
public class DeployerClientState {
	private static final Map<MovementContext, ItemStack> SYNCED_HELD = Collections.synchronizedMap(new WeakHashMap<>());
	public static ItemStack getHeldItem(MovementContext context) {
		ItemStack synced = getSyncedHeldItem(context);
		if (synced != null) return synced;
		if (context.world == null) return ItemStack.EMPTY;
		CompoundTag tag = context.data.contains("HeldItem") ? context.data : context.blockEntityData;
		if (tag == null || !tag.contains("HeldItem")) return ItemStack.EMPTY;
		return ItemStack.parseOptional(context.world.registryAccess(), tag.getCompound("HeldItem"));
	}
	private static ItemStack getSyncedHeldItem(MovementContext context) {
		if (!Minecraft.getInstance().isSameThread()) return SYNCED_HELD.get(context);
		if (context.contraption == null || context.contraption.entity == null) {
			SYNCED_HELD.remove(context);
			return null;
		}
		CompoundTag data = ContraptionDataSync.getActorData(context.contraption.entity, context.localPos);
		if (data == null) {
			SYNCED_HELD.remove(context);
			return null;
		}
		ItemStack held = context.world == null || !data.contains("HeldItem")
			? ItemStack.EMPTY
			: ItemStack.parseOptional(context.world.registryAccess(), data.getCompound("HeldItem"));
		SYNCED_HELD.put(context, held);
		return held;
	}
	public static boolean isPunching(MovementContext context) {
		String mode = context.blockEntityData.getString("Mode");
		return mode.isEmpty() || "PUNCH".equals(mode);
	}
}
