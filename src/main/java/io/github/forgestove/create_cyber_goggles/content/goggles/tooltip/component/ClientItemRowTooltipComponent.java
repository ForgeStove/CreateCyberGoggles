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
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
public class ClientItemRowTooltipComponent implements ClientTooltipComponent {
	private final ItemRowTooltipComponent c;
	private final Component right;
	public ClientItemRowTooltipComponent(ItemRowTooltipComponent c) {
		this.c = c;
		right = c.right.copy().withStyle(c.stack.getRarity().getStyleModifier().apply(c.right.getStyle()));
	}
	public static void register(@NotNull RegisterClientTooltipComponentFactoriesEvent event) {
		event.register(ItemRowTooltipComponent.class, ClientItemRowTooltipComponent::new);
	}
	@Override
	public int getHeight() {
		return SlotUtil.SIZE_SLIM;
	}
	@Override
	public int getWidth(@NotNull Font font) {
		return indentPixels(font) + font.width(c.left) + iconWidth() + font.width(right);
	}
	@Override
	public void renderText(@NotNull Font font, int x, int y, @NotNull Matrix4f matrix, @NotNull BufferSource source) {
		int indentX = x + indentPixels(font);
		int textY = y + Mth.floor((SlotUtil.SIZE_SLIM - font.lineHeight) / 2F);
		font.drawInBatch(c.left, indentX, textY, -1, true, matrix, source, DisplayMode.NORMAL, 0, 15728880);
		int rightX = indentX + font.width(c.left) + iconWidth();
		font.drawInBatch(right, rightX, textY, -1, true, matrix, source, DisplayMode.NORMAL, 0, 15728880);
	}
	@Override
	public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics gui) {
		if (c.stack.isEmpty()) return;
		PoseStack pose = gui.pose();
		pose.pushPose();
		int slotX = x + indentPixels(font) + font.width(c.left);
		pose.translate(slotX, y, 450F);
		pose.scale(0.75F, 0.75F, 1F);
		gui.renderItem(c.stack, 0, 0);
		int count = c.stack.getCount();
		gui.renderItemDecorations(font, c.stack, 0, 0, count > 1 ? AmountUtil.formatItemCountIfEnabled(count) : null);
		pose.popPose();
	}
	private int iconWidth() {
		return c.stack.isEmpty() ? 0 : SlotUtil.SIZE_SLIM;
	}
	private int indentPixels(@NotNull Font font) {
		return c.indent * font.width(" ");
	}
	public record ItemRowTooltipComponent(ItemStack stack, int indent, Component left, Component right) implements TooltipComponent {}
}
