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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
public class ItemSwapUtil {
	/** -2 = 快捷栏选择, -1 = 创造模式销毁, >=0 = 背包交换原点 */
	public static final int HOTBAR_SELECT = -2;
	public static final int LOCAL_SPAWN = -3;
	private static final EnumMap<CCGKey, Boolean> wasDown = new EnumMap<>(CCGKey.class);
	public static boolean swapped;
	public static int swappedOriginSlot = -1;
	public static int swappedHandSlot = -1;
	public static ItemStack preSwapMainHand = ItemStack.EMPTY;
	public static void tick() {
		if (ClientUtil.mc.screen != null) return;
		LocalPlayer player = ClientUtil.mc.player;
		if (player == null) return;
		Inventory inventory = player.getInventory();
		CCGKey pressedKey = null;
		var anyHotkeyHeld = false;
		for (Entry<CCGKey, ItemStack> entry : getHotkeyItems().entrySet()) {
			CCGKey key = entry.getKey();
			boolean isDown = key.isDown();
			if (isDown) anyHotkeyHeld = true;
			Boolean prevDown = wasDown.getOrDefault(key, false);
			wasDown.put(key, isDown);
			if (isDown && !prevDown) pressedKey = key;
		}
		if (pressedKey != null) {
			if (swapped) releaseSwap(inventory);
			pressSwap(getHotkeyItems().get(pressedKey), player.isCreative(), inventory);
		} else if (swapped && !anyHotkeyHeld) releaseSwap(inventory);
	}
	private static Map<CCGKey, ItemStack> getHotkeyItems() {
		LinkedHashMap<CCGKey, ItemStack> items = getDefaultItems();
		var result = new LinkedHashMap<CCGKey, ItemStack>();
		for (Entry<CCGKey, ItemStack> entry : items.entrySet()) {
			CCGKey key = entry.getKey();
			ItemStack stack = entry.getValue();
			if (key != null && !stack.isEmpty()) result.put(key, stack);
		}
		return result;
	}
	private static void releaseSwap(Inventory inventory) {
		if (swappedOriginSlot == HOTBAR_SELECT) {
			// 快捷栏选择 —— 通过数据包恢复（完全同步）
			inventory.selected = swappedHandSlot;
			if (ClientUtil.mc.player != null) ClientUtil.mc.player.connection.send(new ServerboundSetCarriedItemPacket(swappedHandSlot));
		} else if (swappedOriginSlot >= 0) {
			// 背包交换 —— 通过容器点击数据包换回（完全同步）
			LocalPlayer player = ClientUtil.mc.player;
			if (player != null) {
				AbstractContainerMenu container = player.containerMenu;
				ItemStack currentMainHand = inventory.getItem(swappedHandSlot);
				var changedSlots = new Int2ObjectOpenHashMap<ItemStack>();
				changedSlots.put(swappedOriginSlot, currentMainHand);
				changedSlots.put(36 + swappedHandSlot, preSwapMainHand);
				player.connection.send(new ServerboundContainerClickPacket(
					container.containerId,
					container.getStateId(),
					swappedOriginSlot,
					swappedHandSlot,
					ClickType.SWAP,
					ItemStack.EMPTY,
					changedSlots
				));
			}
			ItemStack currentMainHand = inventory.getItem(swappedHandSlot);
			inventory.setItem(swappedHandSlot, preSwapMainHand);
			inventory.setItem(swappedOriginSlot, currentMainHand);
		} else if (swappedOriginSlot == LOCAL_SPAWN) // 本地生成 —— 恢复原始物品（仅客户端）
			inventory.setItem(swappedHandSlot, preSwapMainHand);
		else { // 创造模式 —— 本地与服务器同时恢复
			inventory.setItem(swappedHandSlot, preSwapMainHand.copy());
			if (ClientUtil.mc.gameMode != null) ClientUtil.mc.gameMode.handleCreativeModeItemAdd(preSwapMainHand, 36 + swappedHandSlot);
		}
		// 通过数据包恢复
		swapped = false;
		swappedOriginSlot = -1;
		swappedHandSlot = -1;
		preSwapMainHand = ItemStack.EMPTY;
	}
	private static void pressSwap(ItemStack target, boolean isCreative, Inventory inventory) {
		int handSlot = inventory.selected;
		ItemStack current = inventory.getItem(handSlot);
		if (ItemStack.isSameItemSameComponents(current, target)) return;
		ItemStack offhand = inventory.offhand.getFirst();
		if (ItemStack.isSameItemSameComponents(offhand, target)) return;
		preSwapMainHand = current;
		swappedHandSlot = handSlot;
		// 1) 快捷栏 —— 通过数据包选择
		for (var i = 0; i < 9; i++) {
			if (i == handSlot) continue;
			if (!ItemStack.isSameItemSameComponents(inventory.getItem(i), target)) continue;
			if (ClientUtil.mc.player != null) ClientUtil.mc.player.connection.send(new ServerboundSetCarriedItemPacket(i));
			inventory.selected = i;
			swappedOriginSlot = HOTBAR_SELECT;
			swapped = true;
			return;
		}
		// 2) 主背包 —— 通过容器点击数据包交换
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
			swappedOriginSlot = i;
			swapped = true;
			return;
		}
		// 3) 背包中未找到
		if (!isCreative || ClientUtil.mc.gameMode == null) return;
		swapped = true;
		inventory.setItem(handSlot, target.copy());
		ClientUtil.mc.gameMode.handleCreativeModeItemAdd(target, 36 + handSlot);
	}
	private static LinkedHashMap<CCGKey, ItemStack> getDefaultItems() {
		var items = new LinkedHashMap<CCGKey, ItemStack>();
		items.put(CCGKey.useSchematic, AllItems.SCHEMATIC_AND_QUILL.asStack());
		items.put(CCGKey.showSuperGlue, AllItems.SUPER_GLUE.asStack());
		Mods.simulated.executeIfInstalled(() -> {
			items.put(CCGKey.usePhysicsStaff, SimItems.PHYSICS_STAFF.asStack());
			items.put(CCGKey.showHoneyGlue, SimItems.HONEY_GLUE.asStack());
		});
		return items;
	}
}
