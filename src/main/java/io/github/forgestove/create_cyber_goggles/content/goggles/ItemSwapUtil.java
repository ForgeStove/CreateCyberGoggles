package io.github.forgestove.create_cyber_goggles.content.goggles;
import com.simibubi.create.AllItems;
import dev.simulated_team.simulated.index.SimItems;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.function.Supplier;
public class ItemSwapUtil {
	private static final EnumMap<ItemBehavior, Boolean> wasDown = new EnumMap<>(ItemBehavior.class);
	public static ItemStack preSwapMainHand = ItemStack.EMPTY;
	private static SwapOrigin swapOrigin = SwapOrigin.NONE;
	private static int swapOriginSlot;
	private static int swappedHandSlot;
	public static void tick() {
		if (ClientUtil.mc.screen != null) return;
		LocalPlayer player = ClientUtil.mc.player;
		if (player == null) return;
		Inventory inventory = player.getInventory();
		ItemBehavior pressed = null;
		var anyHotkeyHeld = false;
		for (ItemBehavior behavior : ItemBehavior.values()) {
			if (!behavior.isAvailable()) continue;
			boolean isDown = behavior.key.isDown();
			if (isDown) anyHotkeyHeld = true;
			Boolean prevDown = wasDown.getOrDefault(behavior, false);
			wasDown.put(behavior, isDown);
			if (isDown && !prevDown) pressed = behavior;
		}
		if (pressed != null) {
			if (swapOrigin != SwapOrigin.NONE) releaseSwap(inventory);
			pressSwap(pressed, player.isCreative(), inventory);
		} else if (swapOrigin != SwapOrigin.NONE && !anyHotkeyHeld) releaseSwap(inventory);
	}
	private static void releaseSwap(Inventory inventory) {
		if (swapOrigin == SwapOrigin.NONE) return;
		switch (swapOrigin) {
			case HOTBAR -> {
				inventory.selected = swappedHandSlot;
				if (ClientUtil.mc.player != null)
					ClientUtil.mc.player.connection.send(new ServerboundSetCarriedItemPacket(swappedHandSlot));
			}
			case INVENTORY -> {
				LocalPlayer player = ClientUtil.mc.player;
				if (player != null) {
					AbstractContainerMenu container = player.containerMenu;
					ItemStack currentMainHand = inventory.getItem(swappedHandSlot);
					var changedSlots = new Int2ObjectOpenHashMap<ItemStack>();
					changedSlots.put(swapOriginSlot, currentMainHand);
					changedSlots.put(36 + swappedHandSlot, preSwapMainHand);
					player.connection.send(new ServerboundContainerClickPacket(
						container.containerId,
						container.getStateId(),
						swapOriginSlot,
						swappedHandSlot,
						ClickType.SWAP,
						ItemStack.EMPTY,
						changedSlots
					));
				}
				ItemStack currentMainHand = inventory.getItem(swappedHandSlot);
				inventory.setItem(swappedHandSlot, preSwapMainHand);
				inventory.setItem(swapOriginSlot, currentMainHand);
			}
			case LOCAL_SPAWN -> inventory.setItem(swappedHandSlot, preSwapMainHand);
			case CREATIVE -> {
				inventory.setItem(swappedHandSlot, preSwapMainHand.copy());
				if (ClientUtil.mc.gameMode != null) ClientUtil.mc.gameMode.handleCreativeModeItemAdd(preSwapMainHand,
					36 + swappedHandSlot);
			}
		}
		swapOrigin = SwapOrigin.NONE;
		preSwapMainHand = ItemStack.EMPTY;
	}
	private static void pressSwap(ItemBehavior behavior, boolean isCreative, Inventory inventory) {
		ItemStack target = behavior.createStack();
		int handSlot = inventory.selected;
		ItemStack current = inventory.getItem(handSlot);
		if (ItemStack.isSameItemSameComponents(current, target)) return;
		ItemStack offhand = inventory.offhand.getFirst();
		if (ItemStack.isSameItemSameComponents(offhand, target)) return;
		preSwapMainHand = current;
		swappedHandSlot = handSlot;
		for (var i = 0; i < 9; i++) {
			if (i == handSlot) continue;
			if (!ItemStack.isSameItemSameComponents(inventory.getItem(i), target)) continue;
			if (ClientUtil.mc.player != null) ClientUtil.mc.player.connection.send(new ServerboundSetCarriedItemPacket(i));
			inventory.selected = i;
			swapOrigin = SwapOrigin.HOTBAR;
			return;
		}
		for (var i = 9; i < inventory.items.size(); i++) {
			if (!ItemStack.isSameItemSameComponents(inventory.getItem(i), target)) continue;
			LocalPlayer player = ClientUtil.mc.player;
			if (player != null) {
				AbstractContainerMenu container = player.containerMenu;
				ItemStack targetItem = inventory.getItem(i);
				var changedSlots = new Int2ObjectOpenHashMap<ItemStack>();
				changedSlots.put(i, preSwapMainHand);
				changedSlots.put(36 + handSlot, targetItem);
				player.connection.send(new ServerboundContainerClickPacket(
					container.containerId,
					container.getStateId(),
					i,
					handSlot,
					ClickType.SWAP,
					ItemStack.EMPTY,
					changedSlots
				));
			}
			inventory.setItem(handSlot, inventory.getItem(i));
			inventory.setItem(i, preSwapMainHand);
			swapOriginSlot = i;
			swapOrigin = SwapOrigin.INVENTORY;
			return;
		}
		if (isCreative && ClientUtil.mc.gameMode != null) {
			swapOrigin = SwapOrigin.CREATIVE;
			inventory.setItem(handSlot, target.copy());
			ClientUtil.mc.gameMode.handleCreativeModeItemAdd(target, 36 + handSlot);
		} else if (behavior.localSpawn) {
			swapOrigin = SwapOrigin.LOCAL_SPAWN;
			inventory.setItem(handSlot, target.copy());
		}
	}
	public enum SwapOrigin {
		NONE,
		CREATIVE,
		HOTBAR,
		INVENTORY,
		LOCAL_SPAWN
	}
	@SuppressWarnings("Convert2MethodRef")
	public enum ItemBehavior {
		// 用 lambda 而不是方法引用，方法引用在枚举初始化时就会解析物品类
		USE_SCHEMATIC(CCGKey.useSchematic, true, () -> AllItems.SCHEMATIC_AND_QUILL.asStack()),
		SHOW_SUPER_GLUE(CCGKey.showSuperGlue, true, () -> AllItems.SUPER_GLUE.asStack()),
		USE_PHYSICS_STAFF(CCGKey.usePhysicsStaff, Mods.simulated, false, () -> SimItems.PHYSICS_STAFF.asStack()),
		SHOW_HONEY_GLUE(CCGKey.showHoneyGlue, Mods.simulated, true, () -> SimItems.HONEY_GLUE.asStack());
		private final CCGKey key;
		private final Mods requiredMod;
		// 生存模式下找不到该物品时，是否在本地临时生成，松键后还原
		private final boolean localSpawn;
		private final Supplier<ItemStack> stack;
		ItemBehavior(CCGKey key, boolean localSpawn, Supplier<ItemStack> stack) {
			this(key, null, localSpawn, stack);
		}
		ItemBehavior(CCGKey key, Mods requiredMod, boolean localSpawn, Supplier<ItemStack> stack) {
			this.key = key;
			this.requiredMod = requiredMod;
			this.localSpawn = localSpawn;
			this.stack = stack;
		}
		public boolean isAvailable() {
			return requiredMod == null || requiredMod.isLoaded();
		}
		public ItemStack createStack() {
			return stack.get();
		}
	}
}
