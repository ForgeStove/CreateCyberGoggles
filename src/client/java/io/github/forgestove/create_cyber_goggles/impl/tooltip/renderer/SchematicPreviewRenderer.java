package io.github.forgestove.create_cyber_goggles.impl.tooltip.renderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Schematic.Preview;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import io.github.forgestove.create_cyber_goggles.api.TooltipRenderer;
import io.github.forgestove.create_cyber_goggles.content.schematic.SchematicPreviewPanel;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
@AutoTooltipRenderer
public class SchematicPreviewRenderer implements TooltipRenderer {
	private static final int MIN_SIZE = 48;
	private static final int WINDOW_WIDTH_PADDING = 16;
	private static final int WINDOW_HEIGHT_PADDING = 48;
	private final SchematicPreviewPanel panel = new SchematicPreviewPanel();
	private static @Nullable String fileName(ItemStack stack) {
		if (!AllItems.SCHEMATIC.isIn(stack)) return null;
		String fileName = stack.get(AllDataComponents.SCHEMATIC_FILE);
		return fileName == null || fileName.isBlank() ? null : fileName;
	}
	@Override
	public boolean supports(ItemStack stack) {
		Preview preview = CCGClient.config.schematic.preview;
		return preview.previewEnabled && preview.tooltipPreview && fileName(stack) != null;
	}
	@Override
	public boolean canRender(ItemStack stack) {
		return CCGClient.config.schematic.preview.alwaysTooltipPreview || Screen.hasAltDown();
	}
	@Override
	public int width(ItemStack stack) {
		return Mth.clamp(
			ClientUtil.mc.getWindow().getGuiScaledWidth() - WINDOW_WIDTH_PADDING,
			MIN_SIZE,
			CCGClient.config.schematic.preview.sidePanelWidth
		);
	}
	@Override
	public int height(ItemStack stack) {
		return Mth.clamp(
			ClientUtil.mc.getWindow().getGuiScaledHeight() - WINDOW_HEIGHT_PADDING,
			MIN_SIZE,
			CCGClient.config.schematic.preview.maxHeight
		);
	}
	@Override
	public void render(GuiGraphics gui, ItemStack stack, int x, int y) {
		String fileName = fileName(stack);
		if (fileName == null) return;
		panel.setSelected(fileName);
		PoseStack pose = gui.pose();
		pose.pushPose();
		pose.translate(0, 0, 600F);
		panel.render(gui, x, y, width(stack), height(stack));
		pose.popPose();
	}
}
