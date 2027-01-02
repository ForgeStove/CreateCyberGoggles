package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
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
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.CCGConfig.Schematic.Preview;
import io.github.forgestove.create_cyber_goggles.compat.simulated.NavigationDistanceHelper;
import io.github.forgestove.create_cyber_goggles.content.goggles.FanProcessingTracker;
import io.github.forgestove.create_cyber_goggles.content.goggles.FanProcessingTracker.ProcessingInfo;
import io.github.forgestove.create_cyber_goggles.content.goggles.GoggleTooltipUtil;
import io.github.forgestove.create_cyber_goggles.impl.tooltip.TooltipRendererDispatcher;
import io.github.forgestove.create_cyber_goggles.impl.tooltip.TooltipRendererDispatcher.Session;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.ItemListUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.DepotBehaviourAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.Pre;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.joml.Vector2ic;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
public class ItemTooltip {
	public static void itemTooltip(@NonNull ItemTooltipEvent event) {
		if (!CCGClient.config.tooltip.extraItemTooltip) return;
		if (ClientUtil.shouldSuppressInfo()) return;
		ItemStack stack = event.getItemStack();
		List<Component> tooltip = event.getToolTip();
		fanProcessing(stack, tooltip);
		goggles(stack, tooltip);
		backtank(stack, tooltip);
		divingBoots(stack, tooltip);
		wrench(stack, tooltip);
		fluidContainer(stack, tooltip);
		navigationDistance(stack, tooltip);
		schematicPreview(stack, tooltip);
	}
	private static void fanProcessing(@NonNull ItemStack stack, @NonNull List<Component> tooltip) {
		if (!CCGClient.config.tooltip.fanProcessing) return;
		Level level = ClientUtil.mc.level;
		if (level == null) return;
		FanProcessingType type = null;
		ProcessingInfo info = null;
		if (ClientUtil.getBlockEntity() instanceof BeltBlockEntity belt) {
			BeltInventory inventory = belt.getInventory();
			if (inventory != null) {
				TransportedItemStack item = inventory.getStackAtOffset(belt.index);
				if (item != null && item.stack == stack) {
					type = FanProcessingTracker.itemType(item, level);
					info = FanProcessingTracker.itemInfo(item, level);
				}
			}
		} else if (ClientUtil.getBlockEntity() instanceof DepotBlockEntity depot) {
			DepotBehaviour behaviour = depot.getBehaviour(DepotBehaviour.TYPE);
			if (behaviour != null) {
				TransportedItemStack item = ((DepotBehaviourAccessor) behaviour).getHeldItem();
				if (item != null && item.stack == stack) {
					type = FanProcessingTracker.itemType(item, level);
					info = FanProcessingTracker.itemInfo(item, level);
				}
			}
		} else if (ClientUtil.getEntity() instanceof ItemEntity itemEntity && itemEntity.getItem() == stack) {
			int id = itemEntity.getId();
			type = FanProcessingTracker.entityType(id, level);
			info = FanProcessingTracker.entityInfo(id, level);
		}
		if (type == null || info == null || info.remainingTicks() <= 0) return;
		tooltip.addAll(Math.min(1, tooltip.size()), GoggleTooltipUtil.fanProcessingLines(type, info));
	}
	private static void goggles(@NonNull ItemStack stack, List<Component> tooltip) {
		if (!CCGClient.config.tooltip.goggles) return;
		if (!(stack.getItem() instanceof GogglesItem)) return;
		if (ClientUtil.mc.player == null) return;
		CCGLang.of().enabled(GogglesItem.isWearingGoggles(ClientUtil.mc.player)).addTo(1, tooltip);
	}
	private static void backtank(@NonNull ItemStack stack, List<Component> tooltip) {
		if (!CCGClient.config.tooltip.backtank) return;
		if (!(stack.getItem() instanceof BacktankItem)) return;
		CCGLang.of()
			.add(CCGCreateLang.translateDirect("gui.goggles.fluid_container.capacity").withStyle(ChatFormatting.GRAY))
			.fraction(BacktankUtil.getAir(stack), BacktankUtil.maxAir(stack))
			.addTo(1, tooltip);
	}
	private static void divingBoots(@NonNull ItemStack stack, List<Component> tooltip) {
		if (!CCGClient.config.tooltip.divingBoots) return;
		if (!(stack.getItem() instanceof DivingBootsItem)) return;
		CCGLang.of().enabled(CCGClient.config.misc.allowDivingBoot).addTo(1, tooltip);
	}
	private static void wrench(@NonNull ItemStack stack, List<Component> tooltip) {
		if (!CCGClient.config.tooltip.wrench) return;
		if (!(stack.getItem() instanceof WrenchItem)) return;
		CCGLang.of()
			.translate("config.option.wrench.leftClickFastDismantle")
			.space()
			.enabled(CCGClient.config.wrench.leftClickFastDismantle)
			.addTo(1, tooltip);
	}
	private static void fluidContainer(@NonNull ItemStack stack, List<Component> tooltip) {
		if (!CCGClient.config.tooltip.fluidContainer || ItemListUtil.matches(stack, CCGClient.config.tooltip.fluidContainerBlacklist)) return;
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
	private static void navigationDistance(@NonNull ItemStack stack, List<Component> tooltip) {
		if (!CCGClient.config.aeronautics.navigationDistance) return;
		Mods.simulated.runIfInstalled(() -> NavigationDistanceHelper.line(stack)).ifPresent(line -> tooltip.add(1, line));
	}
	private static void schematicPreview(@NonNull ItemStack stack, List<Component> tooltip) {
		Preview preview = CCGClient.config.schematic.preview;
		if (!preview.previewEnabled || !preview.tooltipPreview) return;
		if (!AllItems.SCHEMATIC.isIn(stack) || !stack.has(AllDataComponents.SCHEMATIC_FILE)) return;
		String fileName = stack.get(AllDataComponents.SCHEMATIC_FILE);
		if (fileName == null || fileName.isBlank()) return;
		if (preview.alwaysTooltipPreview) return;
		int index = Math.min(1, tooltip.size());
		tooltip.add(index, CCGKey.hint(CCGLang.translateDirect("gui.schematicPreview.altHint", CCGKey.keyName("Alt", Screen.hasAltDown()))));
	}
	public static void gatherComponents(@NonNull GatherComponents event) {
		TooltipComponentUtil.splitMarkers(event.getTooltipElements());
	}
	public static void renderTooltipPre(@NonNull Pre event) {
		if (!CCGClient.config.tooltip.extraItemTooltip) return;
		List<ClientTooltipComponent> components = event.getComponents();
		if (components.isEmpty()) return;
		try (Session session = TooltipRendererDispatcher.open(event.getItemStack())) {
			if (session == null) return;
			Font font = event.getFont();
			int tooltipWidth = 0, tooltipHeight = 0;
			for (ClientTooltipComponent component : components) {
				tooltipWidth = Math.max(tooltipWidth, component.getWidth(font));
				tooltipHeight += component.getHeight();
			}
			ClientTooltipPositioner positioner = event.getTooltipPositioner();
			int screenWidth = event.getScreenWidth();
			int screenHeight = event.getScreenHeight();
			Vector2ic pos = positioner.positionTooltip(screenWidth, screenHeight, event.getX(), event.getY(), tooltipWidth, tooltipHeight);
			int minTop = session.height() + 6;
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
			session.renderAbove(event.getGraphics(), pos.x(), pos.y());
		}
	}
}
