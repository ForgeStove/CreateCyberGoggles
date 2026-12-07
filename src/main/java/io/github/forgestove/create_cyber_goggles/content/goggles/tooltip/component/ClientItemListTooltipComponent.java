package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component;
import io.github.forgestove.create_cyber_goggles.compat.fluidlogistics.PackageTankHelper;
import io.github.forgestove.create_cyber_goggles.foundation.gui.BoxGrid;
import io.github.forgestove.create_cyber_goggles.foundation.util.AmountUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.SlotUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
public class ClientItemListTooltipComponent implements ClientTooltipComponent {
	private final ItemListTooltipComponent c;
	private final int columns;
	private final int rows;
	public ClientItemListTooltipComponent(ItemListTooltipComponent c) {
		this.c = c;
		if (c.box()) {
			columns = Mth.clamp(c.items().size(), 1, BoxGrid.MAX_COLUMNS);
			rows = Math.max(1, (c.items().size() + columns - 1) / columns);
		} else {
			columns = Math.min(c.items().size(), c.maxColumns());
			rows = Math.max(1, (c.items().size() + c.maxColumns() - 1) / c.maxColumns());
		}
	}
	public static void register(@NotNull RegisterClientTooltipComponentFactoriesEvent event) {
		event.register(ItemListTooltipComponent.class, ClientItemListTooltipComponent::new);
	}
	@Override
	public int getHeight() {
		return c.box() ? BoxGrid.height(rows) : rows * SlotUtil.SIZE + 2;
	}
	@Override
	public int getWidth(@NotNull Font font) {
		return (c.box() ? BoxGrid.width(columns) : columns * SlotUtil.SIZE) + indentPixels(font);
	}
	@Override
	public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics gui) {
		int indent = indentPixels(font);
		if (c.box()) {
			BoxGrid.render(gui, x + indent, y, columns, rows);
			for (var i = 0; i < c.items().size(); i++) {
				int itemX = x + indent + BoxGrid.CELL_X + i % BoxGrid.MAX_COLUMNS * BoxGrid.CELL_STEP;
				int itemY = y + BoxGrid.CELL_Y + i / BoxGrid.MAX_COLUMNS * BoxGrid.CELL_STEP;
				renderItem(gui, font, c.items().get(i), itemX, itemY);
			}
			return;
		}
		for (var i = 0; i < c.items().size(); i++) {
			int col = i % c.maxColumns();
			int row = i / c.maxColumns();
			int slotX = x + col * SlotUtil.SIZE + indent;
			int slotY = y + row * SlotUtil.SIZE;
			renderSlot(gui, font, c.items().get(i), slotX, slotY);
		}
	}
	private int indentPixels(@NotNull Font font) {
		return c.indent() * font.width(" ");
	}
	private void renderSlot(GuiGraphics gui, Font font, ItemStack stack, int x, int y) {
		gui.blitSprite(SlotUtil.SLOT, x, y, 0, SlotUtil.SIZE, SlotUtil.SIZE);
		renderItem(gui, font, stack, x + 1, y + 1);
	}
	private void renderItem(GuiGraphics gui, Font font, ItemStack stack, int x, int y) {
		gui.renderItem(stack, x, y);
		int count = stack.getCount();
		if (PackageTankHelper.isCFLCompressedTank(stack)) gui.renderItemDecorations(font, stack, x, y, AmountUtil.formatFluidAmount(count));
		else if (count > 1) gui.renderItemDecorations(font, stack, x, y, AmountUtil.formatItemCountIfEnabled(count));
	}
	public record ItemListTooltipComponent(List<ItemStack> items, int indent, int maxColumns, boolean box) implements TooltipComponent {}
}
