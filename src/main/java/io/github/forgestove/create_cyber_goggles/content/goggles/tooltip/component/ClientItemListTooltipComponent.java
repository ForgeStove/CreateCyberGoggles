package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component;
import io.github.forgestove.create_cyber_goggles.compat.fluidlogistics.PackageTankHelper;
import io.github.forgestove.create_cyber_goggles.foundation.util.AmountUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.SlotUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
public class ClientItemListTooltipComponent implements ClientTooltipComponent {
	private final ItemListTooltipComponent c;
	private final int columns;
	private final int rows;
	public ClientItemListTooltipComponent(ItemListTooltipComponent c) {
		this.c = c;
		columns = Math.min(c.items.size(), c.maxColumns);
		rows = (c.items.size() + c.maxColumns - 1) / c.maxColumns;
	}
	public static void register(@NotNull RegisterClientTooltipComponentFactoriesEvent event) {
		event.register(ItemListTooltipComponent.class, ClientItemListTooltipComponent::new);
	}
	@Override
	public int getHeight() {
		return Math.max(1, rows) * SlotUtil.SIZE + 2;
	}
	@Override
	public int getWidth(@NotNull Font font) {
		return columns * SlotUtil.SIZE + indentPixels(font);
	}
	@Override
	public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics gui) {
		for (var i = 0; i < c.items.size(); i++) {
			int col = i % c.maxColumns;
			int row = i / c.maxColumns;
			int slotX = x + col * SlotUtil.SIZE + indentPixels(font);
			int slotY = y + row * SlotUtil.SIZE;
			renderSlot(gui, font, c.items.get(i), slotX, slotY);
		}
	}
	private int indentPixels(@NotNull Font font) {
		return c.indent * font.width(" ");
	}
	private void renderSlot(GuiGraphics gui, Font font, ItemStack stack, int x, int y) {
		gui.blit(SlotUtil.SLOT, x, y, 0, 0, SlotUtil.SIZE, SlotUtil.SIZE, 128, 128);
		gui.renderItem(stack, x + 1, y + 1);
		int count = stack.getCount();
		if (PackageTankHelper.isCFLCompressedTank(stack))
			gui.renderItemDecorations(font, stack, x + 1, y + 1, AmountUtil.formatFluidAmount(count));
		else if (count > 1) gui.renderItemDecorations(font, stack, x + 1, y + 1, AmountUtil.formatItemCountIfEnabled(count));
	}
	public record ItemListTooltipComponent(List<ItemStack> items, int indent, int maxColumns) implements TooltipComponent {}
}
