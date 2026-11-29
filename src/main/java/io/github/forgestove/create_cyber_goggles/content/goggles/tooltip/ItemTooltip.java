package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.BeltInventory;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Schematic.Preview;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import io.github.forgestove.create_cyber_goggles.api.TooltipRenderer;
import io.github.forgestove.create_cyber_goggles.compat.simulated.NavigationDistanceHelper;
import io.github.forgestove.create_cyber_goggles.content.goggles.FanProcessingTracker;
import io.github.forgestove.create_cyber_goggles.content.goggles.GoggleTooltipUtil;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TooltipComponentUtil.MarkerSplit;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientFluidEntryTooltipComponent.FluidEntryTooltipComponent;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.component.ClientSchematicPreviewTooltipComponent.SchematicPreviewTooltip;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.DepotBehaviourAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.Pre;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2ic;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
public class ItemTooltip {
	public final static List<TooltipRenderer> OVERLAY_RENDERERS = new ArrayList<>();
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int PREVIEW_MIN_SIZE = 48;
	private static final int PREVIEW_EDGE_PADDING = 16;
	private static final int PREVIEW_TEXT_HEIGHT = 48;
	private static final int PREVIEW_TOOLTIP_INDEX = 1;
	static {
		String annoName = AutoTooltipRenderer.class.getName();
		ModList.get().getAllScanData().forEach(scanData -> scanData.getAnnotations().forEach(annoData -> {
			if (annoName.equals(annoData.annotationType().getClassName())) try {
				Class<?> clazz = Class.forName(annoData.memberName());
				if (TooltipRenderer.class.isAssignableFrom(clazz))
					OVERLAY_RENDERERS.add((TooltipRenderer) clazz.getDeclaredConstructor().newInstance());
			} catch (Exception e) {
				LOGGER.error("Failed to load tooltip renderer: {}", annoData.memberName(), e);
			}
		}));
	}
	public static void itemTooltip(@NotNull ItemTooltipEvent event) {
		if (ClientUtil.shouldSuppressInfo()) return;
		ItemStack stack = event.getItemStack();
		List<Component> tooltip = event.getToolTip();
		fanProcessing(stack, tooltip);
		if (!CCG.config.tooltip.extraItemTooltip) return;
		goggles(stack, tooltip);
		backtank(stack, tooltip);
		divingBoots(stack, tooltip);
		wrench(stack, tooltip);
		fluidContainer(stack, tooltip);
		navigationDistance(stack, tooltip);
		schematicPreview(stack, tooltip);
	}
	private static void fanProcessing(@NotNull ItemStack stack, @NotNull List<Component> tooltip) {
		if (!CCG.config.tooltip.fanProcessing) return;
		Level level = ClientUtil.mc.level;
		if (level == null) return;
		FanProcessingType type = null;
		float remaining = -1;
		float total = -1;
		if (ClientUtil.getBlockEntity() instanceof BeltBlockEntity belt) {
			BeltInventory inventory = belt.getInventory();
			if (inventory != null) {
				TransportedItemStack item = inventory.getStackAtOffset(belt.index);
				if (item != null && item.stack == stack) {
					type = FanProcessingTracker.itemType(item, level);
					remaining = FanProcessingTracker.itemRemaining(item, level);
					total = FanProcessingTracker.itemTotal(item, level);
				}
			}
		} else if (ClientUtil.getBlockEntity() instanceof DepotBlockEntity depot) {
			DepotBehaviour behaviour = depot.getBehaviour(DepotBehaviour.TYPE);
			if (behaviour != null) {
				TransportedItemStack item = ((DepotBehaviourAccessor) behaviour).getHeldItem();
				if (item != null && item.stack == stack) {
					type = FanProcessingTracker.itemType(item, level);
					remaining = FanProcessingTracker.itemRemaining(item, level);
					total = FanProcessingTracker.itemTotal(item, level);
				}
			}
		} else if (ClientUtil.getEntity() instanceof ItemEntity itemEntity && itemEntity.getItem() == stack) {
			int id = itemEntity.getId();
			type = FanProcessingTracker.entityType(id, level);
			remaining = FanProcessingTracker.entityRemaining(id, level);
			total = FanProcessingTracker.entityTotal(id, level);
		}
		if (type == null || remaining <= 0) return;
		tooltip.addAll(Math.min(1, tooltip.size()), GoggleTooltipUtil.fanProcessingLines(type, remaining, total));
	}
	private static void goggles(@NotNull ItemStack stack, List<Component> tooltip) {
		if (!CCG.config.tooltip.goggles) return;
		if (!(stack.getItem() instanceof GogglesItem)) return;
		if (ClientUtil.mc.player == null) return;
		CCGLang.of().enabled(GogglesItem.isWearingGoggles(ClientUtil.mc.player)).addTo(1, tooltip);
	}
	private static void backtank(@NotNull ItemStack stack, List<Component> tooltip) {
		if (!CCG.config.tooltip.backtank) return;
		if (!(stack.getItem() instanceof BacktankItem)) return;
		CCGLang.of()
			.add(CCGCreateLang.translateDirect("gui.goggles.fluid_container.capacity").withStyle(ChatFormatting.GRAY))
			.fraction(BacktankUtil.getAir(stack), BacktankUtil.maxAir(stack))
			.addTo(1, tooltip);
	}
	private static void divingBoots(@NotNull ItemStack stack, List<Component> tooltip) {
		if (!CCG.config.tooltip.divingBoots) return;
		if (!(stack.getItem() instanceof DivingBootsItem)) return;
		CCGLang.of().enabled(CCG.config.misc.allowDivingBoot).addTo(1, tooltip);
	}
	private static void wrench(@NotNull ItemStack stack, List<Component> tooltip) {
		if (!CCG.config.tooltip.wrench) return;
		if (!(stack.getItem() instanceof WrenchItem)) return;
		CCGLang.of()
			.translate("config.option.misc.wrench.leftClickFastDismantle")
			.space()
			.enabled(CCG.config.misc.wrench.leftClickFastDismantle)
			.addTo(1, tooltip);
	}
	private static void fluidContainer(@NotNull ItemStack stack, List<Component> tooltip) {
		if (!CCG.config.tooltip.fluidContainer) return;
		IFluidHandlerItem handler = FluidUtil.getFluidHandler(stack).orElse(null);
		if (handler == null || handler.getTanks() == 0) return;
		var entries = new ArrayList<FluidStack>();
		var capacities = new ArrayList<Integer>();
		for (var i = 0; i < handler.getTanks(); i++) {
			FluidStack fluid = handler.getFluidInTank(i);
			if (fluid.isEmpty()) continue;
			entries.add(fluid.copy());
			capacities.add(handler.getTankCapacity(i));
		}
		if (entries.isEmpty()) {
			entries.add(FluidStack.EMPTY);
			capacities.add(handler.getTankCapacity(0));
		}
		for (var i = 0; i < entries.size(); i++) {
			FluidStack fluid = entries.get(i);
			int capacity = i < capacities.size() ? capacities.get(i) : Math.max(1, fluid.getAmount());
			CCGLang.of().fluidEntry(fluid, capacity).addTo(1, tooltip);
		}
	}
	private static void navigationDistance(@NotNull ItemStack stack, List<Component> tooltip) {
		if (!CCG.config.aeronautics.navigationDistance) return;
		Mods.simulated.runIfInstalled(() -> NavigationDistanceHelper.line(stack)).ifPresent(line -> tooltip.add(1, line));
	}
	private static void schematicPreview(@NotNull ItemStack stack, List<Component> tooltip) {
		Preview preview = CCG.config.schematic.preview;
		if (!preview.previewEnabled || !preview.tooltipPreview) return;
		if (!AllItems.SCHEMATIC.isIn(stack) || !stack.has(AllDataComponents.SCHEMATIC_FILE)) return;
		String fileName = stack.get(AllDataComponents.SCHEMATIC_FILE);
		if (fileName == null || fileName.isBlank()) return;
		boolean alt = Screen.hasAltDown();
		int index = Math.min(PREVIEW_TOOLTIP_INDEX, tooltip.size());
		tooltip.add(index, CCGKey.hint(CCGLang.translateDirect("gui.schematicPreview.altHint", CCGKey.keyName("Alt", alt))));
		if (!alt) return;
		MutableComponent marker = Component.empty();
		int width = Mth.clamp(
			ClientUtil.mc.getWindow().getGuiScaledWidth() - PREVIEW_EDGE_PADDING,
			PREVIEW_MIN_SIZE,
			preview.sidePanelWidth
		);
		int height = Mth.clamp(ClientUtil.mc.getWindow().getGuiScaledHeight() - PREVIEW_TEXT_HEIGHT, PREVIEW_MIN_SIZE, preview.maxHeight);
		TooltipComponentUtil.SCHEMATIC_PREVIEW_MAP.put(marker, new SchematicPreviewTooltip(fileName, width, height));
		tooltip.add(index + 1, marker);
	}
	public static void gatherComponents(@NotNull GatherComponents event) {
		List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
		var sharedBarWidth = 0;
		for (Either<FormattedText, TooltipComponent> element : elements) {
			if (!(element.left().orElse(null) instanceof Component comp)) continue;
			FluidEntryTooltipComponent fluid = TooltipComponentUtil.peekFluidEntry(comp);
			if (fluid == null) continue;
			int preferred = ClientFluidEntryTooltipComponent.preferredBarWidth(
				ClientUtil.mc.font,
				fluid.fluid(),
				fluid.capacityMb(),
				fluid.label()
			);
			if (preferred > sharedBarWidth) sharedBarWidth = preferred;
		}
		for (var i = 0; i < elements.size(); ) {
			FormattedText left = elements.get(i).left().orElse(null);
			if (!(left instanceof Component comp)) {
				i++;
				continue;
			}
			MarkerSplit split = TooltipComponentUtil.consumeMarker(comp);
			if (split == null) {
				i++;
				continue;
			}
			TooltipComponent ui = split.data();
			if (ui instanceof FluidEntryTooltipComponent fluid)
				ui = new FluidEntryTooltipComponent(fluid.fluid(), fluid.indent(), fluid.capacityMb(), sharedBarWidth, fluid.label());
			if (split.remaining() != null) {
				elements.set(i, Either.left(split.remaining()));
				elements.add(i + 1, Either.right(ui));
			} else elements.set(i, Either.right(ui));
			i++;
		}
	}
	public static void renderTooltipPre(@NotNull Pre event) {
		if (!CCG.config.tooltip.extraItemTooltip) return;
		ItemStack stack = event.getItemStack();
		TooltipRenderer renderer = findRenderer(stack);
		if (renderer == null) return;
		renderer.begin(stack);
		try {
			renderOverlay(event, stack, renderer);
		} finally {
			renderer.end();
		}
	}
	private static void renderOverlay(@NotNull Pre event, ItemStack stack, TooltipRenderer renderer) {
		if (!renderer.canRender(stack)) return;
		Font font = event.getFont();
		List<ClientTooltipComponent> components = event.getComponents();
		if (components.isEmpty()) return;
		int tooltipWidth = 0, tooltipHeight = 0;
		for (ClientTooltipComponent component : components) {
			tooltipWidth = Math.max(tooltipWidth, component.getWidth(font));
			tooltipHeight += component.getHeight();
		}
		int overlayWidth = renderer.width(stack);
		int overlayHeight = renderer.height(stack);
		ClientTooltipPositioner positioner = event.getTooltipPositioner();
		int screenWidth = event.getScreenWidth();
		int screenHeight = event.getScreenHeight();
		Vector2ic pos = positioner.positionTooltip(screenWidth, screenHeight, event.getX(), event.getY(), tooltipWidth, tooltipHeight);
		int minTop = overlayHeight + 6;
		if (pos.y() < minTop) {
			int low = event.getY();
			int high = screenHeight;
			while (low < high) {
				int mid = low + high >>> 1;
				Vector2ic test = positioner.positionTooltip(screenWidth, screenHeight, event.getX(), mid, tooltipWidth, tooltipHeight);
				if (test.y() >= minTop) high = mid;
				else low = mid + 1;
			}
			if (low > event.getY()) {
				event.setY(low);
				pos = positioner.positionTooltip(screenWidth, screenHeight, event.getX(), low, tooltipWidth, tooltipHeight);
			}
		}
		int overlayX = Mth.clamp(pos.x(), 0, Math.max(0, screenWidth - overlayWidth));
		int overlayY = Mth.clamp(pos.y() - overlayHeight - 6, 0, Math.max(0, screenHeight - overlayHeight));
		GuiGraphics gui = event.getGraphics();
		PoseStack pose = gui.pose();
		pose.pushPose();
		renderer.render(gui, stack, overlayX - 4, overlayY);
		// 登记已渲染区域，供后渲染的 GoggleOverlay 避让
		OverlayManager.upperBottom = Math.max(OverlayManager.upperBottom, overlayY + overlayHeight);
		pose.popPose();
	}
	public static @Nullable TooltipRenderer findRenderer(@NotNull ItemStack stack) {
		for (TooltipRenderer renderer : OVERLAY_RENDERERS) if (renderer.supports(stack)) return renderer;
		return null;
	}
}
