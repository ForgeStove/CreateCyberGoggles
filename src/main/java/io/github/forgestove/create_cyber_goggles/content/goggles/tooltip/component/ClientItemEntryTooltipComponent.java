package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.forgestove.create_cyber_goggles.foundation.util.AmountUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.SlotUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import org.joml.Matrix4f;
import org.jspecify.annotations.NonNull;
public class ClientItemEntryTooltipComponent implements ClientTooltipComponent {
	private final ItemEntryTooltipComponent c;
	private final Component label;
	public ClientItemEntryTooltipComponent(ItemEntryTooltipComponent c) {
		this.c = c;
		label = c.label.copy().withStyle(c.stack.getRarity().getStyleModifier().apply(c.label.getStyle()));
	}
	public static void register(@NonNull RegisterClientTooltipComponentFactoriesEvent event) {
		event.register(ItemEntryTooltipComponent.class, ClientItemEntryTooltipComponent::new);
	}
	@Override
	public int getHeight() {
		return SlotUtil.SIZE_SLIM;
	}
	@Override
	public int getWidth(@NonNull Font font) {
		return indentPixels(font) + SlotUtil.SIZE_SLIM + font.width(label);
	}
	@Override
	public void renderText(@NonNull Font font, int x, int y, @NonNull Matrix4f matrix, @NonNull BufferSource source) {
		int textX = x + indentPixels(font) + SlotUtil.SIZE_SLIM;
		int textY = y + Mth.floor((SlotUtil.SIZE_SLIM - font.lineHeight) / 2F);
		font.drawInBatch(label, textX, textY, -1, true, matrix, source, DisplayMode.NORMAL, 0, 15728880);
	}
	@Override
	public void renderImage(@NonNull Font font, int x, int y, @NonNull GuiGraphics gui) {
		PoseStack pose = gui.pose();
		pose.pushPose();
		int slotX = x + indentPixels(font);
		pose.translate(slotX, y, 450F);
		pose.scale(0.75F, 0.75F, 1F);
		gui.renderItem(c.stack, 0, 0);
		int count = c.stack.getCount();
		gui.renderItemDecorations(font, c.stack, 0, 0, count > 1 ? AmountUtil.formatItemCountIfEnabled(count) : null);
		pose.popPose();
	}
	private int indentPixels(@NonNull Font font) {
		return c.indent * font.width(" ");
	}
	public record ItemEntryTooltipComponent(ItemStack stack, int indent, Component label) implements TooltipComponent {}
}
