package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLangBuilder;
import io.github.forgestove.create_cyber_goggles.foundation.util.AmountUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.SlotUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
public class ClientFluidEntryTooltipComponent implements ClientTooltipComponent {
	private static final int H_PADDING = 4;
	private static final int BORDER_COLOR = 0xFF777777;
	private final FluidEntryTooltipComponent c;
	public ClientFluidEntryTooltipComponent(FluidEntryTooltipComponent c) {
		this.c = c;
	}
	public static void register(@NonNull RegisterClientTooltipComponentFactoriesEvent event) {
		event.register(FluidEntryTooltipComponent.class, ClientFluidEntryTooltipComponent::new);
	}
	public static int preferredBarWidth(@NonNull Font font, @NonNull FluidStack fluid, int capacityMb, @Nullable Component label) {
		Component labelComp = buildLabel(fluid, capacityMb, Screen.hasShiftDown(), label);
		return Math.max(SlotUtil.SIZE * 4, font.width(labelComp) + H_PADDING * 2);
	}
	private static @NonNull Component buildLabel(
		@NonNull FluidStack fluid,
		int capacityMb,
		boolean showCapacity,
		@Nullable Component label
	) {
		if (fluid.isEmpty())
			return CCGLang.of().translate("tooltip.empty").space().text(AmountUtil.formatFluidAmount(capacityMb)).component();
		MutableComponent name = (label != null ? label : fluid.getHoverName()).copy();
		CCGLangBuilder result = CCGLang.of().add(name).space().text(AmountUtil.formatFluidAmount(fluid.getAmount()));
		if (showCapacity)
			return result.text(" / ", ChatFormatting.GRAY).text(AmountUtil.formatFluidAmount(capacityMb), ChatFormatting.GRAY).component();
		return result.component();
	}
	public static void renderFluidBar(
		@NonNull GuiGraphics gui, @NonNull FluidStack stack,
		int capacityMb,
		int x,
		int y,
		int width,
		int height
	) {
		gui.fill(x, y, x + width, y + 1, BORDER_COLOR);
		gui.fill(x, y + height - 1, x + width, y + height, BORDER_COLOR);
		gui.fill(x, y, x + 1, y + height, BORDER_COLOR);
		gui.fill(x + width - 1, y, x + width, y + height, BORDER_COLOR);
		if (stack.isEmpty()) return;
		int innerX = x + 1;
		int innerY = y + 1;
		int innerW = Math.max(0, width - 2);
		int innerH = Math.max(0, height - 2);
		float fillRatio = Mth.clamp(stack.getAmount() / (float) Math.max(1, capacityMb), 0F, 1F);
		int fillWidth = Mth.clamp(Mth.floor(innerW * fillRatio), 1, innerW);
		renderFluid(gui, stack, innerX, innerY, fillWidth, innerH);
	}
	private static void renderFluid(@NonNull GuiGraphics gui, @NonNull FluidStack stack, int x, int y, int width, int height) {
		if (stack.isEmpty()) return;
		IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(stack.getFluid());
		ResourceLocation still = ext.getStillTexture(stack);
		TextureAtlasSprite sprite = ClientUtil.mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
		int tint = ext.getTintColor(stack);
		float r = ARGB32.red(tint) / 255F;
		float g = ARGB32.green(tint) / 255F;
		float b = ARGB32.blue(tint) / 255F;
		float a = ARGB32.alpha(tint) / 255F;
		gui.enableScissor(x, y, x + width, y + height);
		for (var dx = 0; dx < width; dx += 16)
			for (var dy = 0; dy < height; dy += 16)
				gui.blit(x + dx, y + dy, 0, 16, 16, sprite, r, g, b, a);
		gui.disableScissor();
	}
	@Override
	public int getHeight() {
		return SlotUtil.SIZE_SLIM + 2;
	}
	@Override
	public int getWidth(@NonNull Font font) {
		return indentPixels(font) + barWidth(font);
	}
	@Override
	public void renderImage(@NonNull Font font, int x, int y, @NonNull GuiGraphics gui) {
		Component label = buildLabel(c.fluid, c.capacityMb, Screen.hasShiftDown(), c.label);
		int barX = x + indentPixels(font);
		int barWidth = barWidth(font);
		renderFluidBar(gui, c.fluid, c.capacityMb, barX, y, barWidth, SlotUtil.SIZE_SLIM);
		int textX = barX + H_PADDING;
		int textY = y + Mth.floor((SlotUtil.SIZE_SLIM - font.lineHeight) / 2F) + 1;
		gui.drawString(font, label, textX, textY, 0xFFFFFFFF, true);
	}
	private int indentPixels(@NonNull Font font) {
		return c.indent * font.width(" ");
	}
	private int barWidth(@NonNull Font font) {
		int preferred = preferredBarWidth(font, c.fluid, c.capacityMb, c.label);
		return Math.max(preferred, c.sharedBarWidth);
	}
	public record FluidEntryTooltipComponent(FluidStack fluid, int indent, int capacityMb, int sharedBarWidth, @Nullable Component label)
		implements TooltipComponent {
		public int preferredBarWidth(@NonNull Font font) {
			return ClientFluidEntryTooltipComponent.preferredBarWidth(font, fluid, capacityMb, label);
		}
		public @NonNull FluidEntryTooltipComponent withSharedBarWidth(int sharedBarWidth) {
			return new FluidEntryTooltipComponent(fluid, indent, capacityMb, sharedBarWidth, label);
		}
	}
}
