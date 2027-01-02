package io.github.forgestove.create_cyber_goggles.content.goggles;
import com.mojang.blaze3d.platform.Window;
import com.simibubi.create.api.equipment.goggles.IHaveCustomOverlayIcon;
import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import com.simibubi.create.infrastructure.config.AllConfigs;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.OverlayLayout.RenderSnapshot;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.OverlayLayoutManager;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipComponentUtil;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipOverlay;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.jspecify.annotations.NonNull;

import java.util.List;
public class GoggleOverlayController {
	private static final float FADE_TICKS = 24;
	private static HitResult lastHitResult;
	private static float fadeTicks;
	private static boolean fading;
	private static boolean rendered;
	private static boolean renderedLast;
	private static int offset;
	public static boolean beginRender() {
		renderedLast = rendered;
		rendered = false;
		RenderSnapshot snapshot = OverlayLayoutManager.INSTANCE.beginRender();
		Window window = ClientUtil.mc.getWindow();
		int goggleY = window.getGuiScaledHeight() / 2 + AllConfigs.client().overlayOffsetY.get();
		int prevBottom = snapshot.bounds().bottom();
		offset = prevBottom > 0 ? Math.max(0, prevBottom + 22 - goggleY) : 0;
		return CCGClient.config.goggles.disableInScreenGoggles && !ClientUtil.isInGame();
	}
	public static int offset() {
		return offset;
	}
	public static boolean hasItemList(@NonNull List<Component> tooltip) {
		for (Component line : tooltip) if (TooltipComponentUtil.hasIcon(line)) return true;
		return false;
	}
	public static void renderTooltip(
		@NonNull GuiGraphics gui,
		@NonNull List<Component> tooltip,
		int x,
		int y,
		int maxWidth,
		int back,
		int top,
		int bot
	) {
		List<ClientTooltipComponent> components = TooltipOverlay.buildTooltipComponents(tooltip, maxWidth, false);
		if (components.isEmpty()) return;
		int tooltipWidth = components.stream().mapToInt(c -> c.getWidth(ClientUtil.mc.font)).max().orElse(0);
		int tooltipHeight = components.stream().mapToInt(ClientTooltipComponent::getHeight).sum() + (components.size() > 1 ? 2 : 0);
		TooltipOverlay.renderTooltip(gui, ItemStack.EMPTY, components, x, y, tooltipWidth, tooltipHeight, back, top, bot);
	}
	public static HitResult keepHitDuringFadeOut(HitResult original) {
		if (!CCGClient.config.goggles.enableFadeOut) return original;
		if (!renderedLast) fadeTicks = 0;
		if (hasInfo(original)) {
			lastHitResult = original;
			fading = false;
			return original;
		}
		if (lastHitResult != null && fadeTicks > 0) {
			fading = true;
			return lastHitResult;
		}
		if (lastHitResult != null) GoggleOverlayRenderer.hoverTicks = 0;
		lastHitResult = null;
		fading = false;
		return original;
	}
	private static boolean hasInfo(HitResult hit) {
		if (hit instanceof BlockHitResult bhr && bhr.getType() == Type.BLOCK) {
			if (ClientUtil.mc.level == null) return false;
			BlockPos blockPos = bhr.getBlockPos();
			return ClientUtil.mc.level.getBlockEntity(blockPos) instanceof IHaveCustomOverlayIcon || ClientUtil.mc.level.getBlockState(
				blockPos).getBlock() instanceof IProxyHoveringInformation;
		}
		return hit instanceof EntityHitResult ehr && ehr.getEntity() instanceof IHaveCustomOverlayIcon;
	}
	public static boolean suppressEmptyCheck(boolean original) {
		return original && !isFadingOut();
	}
	private static boolean isFadingOut() {
		return CCGClient.config.goggles.enableFadeOut && fading;
	}
	public static float fadeClamp(float value, float min, float max) {
		if (!CCGClient.config.goggles.enableFadeOut) return Mth.clamp(value, min, max);
		float deltaTicks = ClientUtil.getRealtimeDeltaTicks();
		fadeTicks = fading ? Math.max(0, fadeTicks - deltaTicks * 9) : Math.min(FADE_TICKS, fadeTicks + deltaTicks * 3);
		rendered = true;
		return Mth.clamp(fadeTicks / FADE_TICKS, min, max);
	}
}
