package io.github.forgestove.create_cyber_goggles.content.goggles;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Index;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
public class TableClothUtil {
	public static int scrollDeltaY;
	public static void clothStoreOverlay(GuiGraphics gui, int x, int y, List<ItemStack> items) {
		TableClothBlockEntity tcbe = ClientUtil.getBlockEntity(TableClothBlockEntity.class);
		if (tcbe == null) return;
		if (items.isEmpty()) {
			AllGuiTextures.HOTSLOT.render(gui, x, y);
			GuiGameElement.of(Items.BARRIER).at(x + 3, y + 3).render(gui);
			return;
		}
		Integer index = getIndex(items, tcbe);
		if (index == null) return;
		int selectedX = x + index * 21;
		AllGuiTextures.HOTSLOT_SUPER_ACTIVE.render(gui, selectedX - 1, y - 1);
		int resultX = x;
		for (ItemStack item : items) {
			BlueprintOverlayRenderer.drawItemStack(gui, ClientUtil.mc, resultX, y, item, null);
			resultX += 21;
		}
	}
	public static int getIndex(int size, Index indexable) {
		int index = indexable.ccg$getIndex() - scrollDeltaY;
		scrollDeltaY = 0;
		if (size <= 0) {
			indexable.ccg$setIndex(0);
			return 0;
		}
		index = Math.floorMod(index, size);
		indexable.ccg$setIndex(index);
		return index;
	}
	public static Integer getIndex(List<ItemStack> items, TableClothBlockEntity tcbe) {
		if (!(tcbe instanceof Index i)) return null;
		return getIndex(items.size(), i);
	}
	public static void tableOverlay(GuiGraphics gui) {
		TableClothBlockEntity tcbe = ClientUtil.getBlockEntity(TableClothBlockEntity.class);
		if (tcbe == null) return;
		if (tcbe.isShop()) return;
		List<ItemStack> items = getItems(tcbe);
		if (items.isEmpty()) return;
		int itemWidth = 21 * items.size();
		int width = gui.guiWidth();
		int x = (width - itemWidth) / 2;
		int height = gui.guiHeight();
		int y = height - 100;
		TooltipRenderUtil.renderTooltipBackground(gui, x, y, itemWidth, 20, 0, 0x55000000, 0x55000000, 0, 0);
		Integer index = getIndex(items, tcbe);
		if (index == null) return;
		AllGuiTextures.HOTSLOT_SUPER_ACTIVE.render(gui, x + 2 + index * 21 - 4, y - 2);
		for (var i = 0; i < items.size(); i++) {
			ItemStack item = items.get(i);
			int itemX = x + 2 + i * 21;
			gui.renderItem(item, itemX, y + 2);
			gui.renderItemDecorations(ClientUtil.mc.font, item, itemX, y + 2);
		}
	}
	public static List<ItemStack> getItems(TableClothBlockEntity tcbe) {
		return tcbe.isShop()
			? tcbe.requestData.encodedRequest().stacks().stream().map(bigItemStack -> bigItemStack.stack).toList()
			: tcbe.manuallyAddedItems;
	}
}
