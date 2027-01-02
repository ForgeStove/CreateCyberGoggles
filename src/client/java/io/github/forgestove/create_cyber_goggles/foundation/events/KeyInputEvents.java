package io.github.forgestove.create_cyber_goggles.foundation.events;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockItem;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.FilterPreview;
import io.github.forgestove.create_cyber_goggles.content.goggles.TableClothUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ScrollIndex;
import io.github.forgestove.create_cyber_goggles.foundation.util.ScrollableIndex;
import io.github.forgestove.flexconfig.foundation.client.FlexConfigScreenFactory;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;

import java.util.List;
public class KeyInputEvents {
	public static void key(Key ignoredEvent) {
		openConfigScreen();
		previewFilterScreen();
	}
	private static void openConfigScreen() {
		if (!CCGKey.openConfig.isDown()) return;
		if (ClientUtil.isInGUI()) return;
		ClientUtil.mc.setScreen(FlexConfigScreenFactory.createConfigScreen(CCG.ID));
	}
	private static void previewFilterScreen() {
		if (!CCGKey.previewFilter.isDown()) return;
		if (ClientUtil.mc.player == null) return;
		ItemStack itemStack = ClientUtil.getSelectedFilter();
		if (itemStack == null) return;
		Screen screen = FilterPreview.create(FilterPreview.previewId, ClientUtil.mc.player.getInventory(), itemStack.copy());
		if (screen == null) {
			ClientUtil.mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS, 0.5F));
			return;
		}
		ClientUtil.mc.tell(() -> ClientUtil.mc.setScreen(screen));
		ClientUtil.mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
	}
	public static void mouseScroll(MouseScrollingEvent event) {
		clothStore(event);
		tryScrollClipboardPage(event);
	}
	private static void clothStore(MouseScrollingEvent event) {
		if (!CCGKey.toggleItemOverlay.isDown()) return;
		if (ClientUtil.hasActivedValueBox()) return;
		if (CCGClient.config.goggles.betterStoreInfo) {
			TableClothBlockEntity tcbe = ClientUtil.getBlockEntity(TableClothBlockEntity.class);
			double delta = event.getScrollDeltaY();
			if (tcbe != null && TableClothUtil.getItems(tcbe).size() > 1 && delta != 0) {
				ScrollIndex.add(delta);
				event.setCanceled(true);
				return;
			}
		}
		if (!CCGClient.config.ui.renderItemOverlay || !CCGClient.config.goggles.gameMode.enableGoggles) return;
		if (ClientUtil.shouldSuppressInfo()) return;
		Object target = ClientUtil.getBlockEntity();
		if (target == null) target = ClientUtil.getEntity();
		if (!(target instanceof ScrollableIndex scrollable)) return;
		List<ItemStack> items = scrollable.ccg$getScrollItems();
		if (items.size() <= 1) return;
		double delta = event.getScrollDeltaY();
		if (delta == 0) return;
		ScrollIndex.add(delta);
		event.setCanceled(true);
	}
	private static void tryScrollClipboardPage(MouseScrollingEvent event) {
		if (!CCGKey.clipboardPageScroll.isDown()) return;
		if (ClientUtil.mc.player == null || ClientUtil.mc.screen != null) return;
		ItemStack stack = ClientUtil.mc.player.getMainHandItem();
		if (!(stack.getItem() instanceof ClipboardBlockItem)) {
			stack = ClientUtil.mc.player.getOffhandItem();
			if (!(stack.getItem() instanceof ClipboardBlockItem)) return;
		}
		double delta = event.getScrollDeltaY();
		if (delta == 0) return;
		ClipboardContent content = stack.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY);
		List<List<ClipboardEntry>> pages = ClipboardEntry.readAll(content);
		if (pages.isEmpty()) return;
		event.setCanceled(true);
		int page = Mth.clamp(content.previouslyOpenedPage(), 0, pages.size() - 1);
		int target = Mth.clamp(page + (delta < 0 ? 1 : -1), 0, pages.size() - 1);
		if (target == page) return;
		stack.set(AllDataComponents.CLIPBOARD_CONTENT, content.setPreviouslyOpenedPage(target));
		ClientUtil.mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
	}
}
