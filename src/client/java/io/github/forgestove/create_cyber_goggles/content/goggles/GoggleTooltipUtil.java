package io.github.forgestove.create_cyber_goggles.content.goggles;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.PipeConnection.Flow;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.IRotate.SpeedLevel;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.NozzleBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotItemHandler;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.repackager.RepackagerBlockEntity;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;
import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import com.simibubi.create.content.redstone.diodes.BrassDiodeBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity.State;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.compat.jei.JeiTitles;
import io.github.forgestove.create_cyber_goggles.compat.simulated.ExtraKineticsHelper;
import io.github.forgestove.create_cyber_goggles.content.goggles.FanProcessingTracker.ProcessingInfo;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.BacktankTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.BasinTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.BeltTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.ChuteTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.DeployerTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.FluidTankDeltaData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.HosePulleyTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.NozzleTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.PulseTooltipData;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.StockTickerTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGCreateLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLangBuilder;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Index;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.KineticBlockEntityAccessor;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.RotationPropagatorAccessor;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
public class GoggleTooltipUtil {
	public static boolean kinetic(List<Component> tooltip, @NonNull KineticBlockEntity be) {
		Direction face = hoveredFace(be);
		KineticBlockEntity extra = face == null ? null : extraKinetics(be, face);
		KineticBlockEntity shown = extra == null ? be : extra;
		float speed = shown.getTheoreticalSpeed();
		if (extra == null && face != null && isShaftFace(be, face)) speed *= RotationPropagatorAccessor.callGetAxisModifier(be, face);
		if (CCGClient.config.goggles.hideStaticKineticInfo && speed == 0) return false;
		if (extra instanceof GeneratingKineticBlockEntity generating) generatingKinetic(tooltip, generating);
		var accessor = (KineticBlockEntityAccessor) shown;
		float stress = accessor.getStress();
		float capacity = accessor.getCapacity();
		LangBuilder su = CCGCreateLang.translate("generic.unit.stress");
		if (StressImpact.isEnabled()) {
			float stressAtBase = shown.calculateStressApplied();
			if (!Mth.equal(stressAtBase, 0)) {
				CCGCreateLang.translate("tooltip.stressImpact")
					.style(tooltip.isEmpty() ? ChatFormatting.RESET : ChatFormatting.GRAY)
					.forGoggles(tooltip);
				CCGCreateLang.number(stressAtBase * Math.abs(speed))
					.add(su)
					.style(ChatFormatting.AQUA)
					.space()
					.add(CCGCreateLang.translate("gui.goggles.at_current_speed").style(ChatFormatting.DARK_GRAY))
					.forGoggles(tooltip, 1);
			}
		}
		CCGCreateLang.translate("gui.speedometer.title")
			.style(tooltip.isEmpty() ? ChatFormatting.RESET : ChatFormatting.GRAY)
			.forGoggles(tooltip);
		SpeedLevel.getFormattedSpeedText(speed, shown.isOverStressed()).forGoggles(tooltip);
		if (!CCGKey.showStress.isDown()) return true;
		double stressFraction = stress / (capacity == 0 ? 1 : capacity);
		CCGCreateLang.translate("gui.stressometer.title").style(ChatFormatting.GRAY).forGoggles(tooltip);
		if (speed == 0) {
			CCGCreateLang.text(TooltipHelper.makeProgressBar(3, 0))
				.add(CCGCreateLang.translate("gui.stressometer.no_rotation"))
				.style(ChatFormatting.DARK_GRAY)
				.forGoggles(tooltip);
			return true;
		}
		StressImpact.getFormattedStressText(stressFraction).forGoggles(tooltip);
		CCGCreateLang.translate("gui.stressometer.capacity").style(ChatFormatting.GRAY).forGoggles(tooltip);
		double remainingCapacity = capacity - stress;
		LangBuilder stressTip = CCGCreateLang.number(remainingCapacity).add(su).style(StressImpact.of(stressFraction).getRelativeColor());
		if (remainingCapacity != capacity)
			stressTip.text(ChatFormatting.GRAY, " / ").add(CCGCreateLang.number(capacity).add(su).style(ChatFormatting.DARK_GRAY));
		stressTip.forGoggles(tooltip, 1);
		return true;
	}
	/** @return 玩家注视的面；射线命中的方块与 {@code be} 不一致时返回 {@code null} */
	private static @Nullable Direction hoveredFace(@NonNull BlockEntity be) {
		BlockHitResult hit = ClientUtil.getBlockHitResult();
		return hit != null && hit.getBlockPos().equals(be.getBlockPos()) ? hit.getDirection() : null;
	}
	private static @Nullable KineticBlockEntity extraKinetics(KineticBlockEntity be, Direction face) {
		if (!Mods.simulated.isLoaded()) return null;
		return ExtraKineticsHelper.forFace(be, face);
	}
	private static boolean isShaftFace(KineticBlockEntity be, Direction face) {
		BlockState state = be.getBlockState();
		return state.getBlock() instanceof IRotate rotate && rotate.hasShaftTowards(be.getLevel(), be.getBlockPos(), state, face);
	}
	public static void generatingKinetic(List<Component> tooltip, @NonNull GeneratingKineticBlockEntity be) {
		float stressBase = be.calculateAddedStressCapacity();
		if (!Mth.equal(stressBase, 0)) {
			CCGCreateLang.translate("gui.goggles.generator_stats").forGoggles(tooltip);
			CCGCreateLang.translate("tooltip.capacityProvided").style(ChatFormatting.GRAY).forGoggles(tooltip);
			float speed = be.getTheoreticalSpeed();
			float generatedSpeed = be.getGeneratedSpeed();
			if (speed != generatedSpeed) stressBase *= generatedSpeed / speed;
			CCGCreateLang.number(Math.abs(stressBase * speed))
				.add(CCGCreateLang.translate("generic.unit.stress"))
				.style(ChatFormatting.AQUA)
				.space()
				.add(CCGCreateLang.translate("gui.goggles.at_current_speed").style(ChatFormatting.DARK_GRAY))
				.forGoggles(tooltip, 1);
		}
	}
	public static boolean fan(List<Component> tooltip, @NonNull EncasedFanBlockEntity be) {
		AirCurrent airCurrent = be.getAirCurrent();
		return airCurrent(tooltip, airCurrent.pushing, airCurrent.maxDistance);
	}
	public static boolean nozzle(List<Component> tooltip, NozzleBlockEntity be) {
		var data = (NozzleTooltipData) be;
		return airCurrent(tooltip, data.ccg$getPushing(), data.ccg$getRange() / 2F);
	}
	private static boolean airCurrent(List<Component> tooltip, boolean pushing, float range) {
		if (!CCGClient.config.goggles.enhancedInfo || range == 0) return false;
		CCGLang.of().translate("tooltip.windState").forGoggles(tooltip);
		CCGLang.of()
			.number(range)
			.space()
			.add(pushing ? CCGLang.of().translate("tooltip.pushRange") : CCGLang.of().translate("tooltip.pullRange"))
			.color(Outliner.getColor(pushing))
			.forGoggles(tooltip);
		return true;
	}
	public static boolean burner(List<Component> tooltip, BlazeBurnerBlockEntity be) {
		if (!CCGClient.config.goggles.enhancedInfo) return false;
		int remainingBurnTime = be.getRemainingBurnTime();
		boolean isCreative = be.isCreative();
		FuelType activeFuel = be.getActiveFuel();
		if (remainingBurnTime == 0 && !isCreative) return false;
		ChatFormatting format = switch (activeFuel) {
			case SPECIAL -> ChatFormatting.AQUA;
			case NORMAL -> ChatFormatting.GOLD;
			default -> ChatFormatting.DARK_PURPLE;
		};
		CCGLang.of().translate("tooltip.burnerState").forGoggles(tooltip);
		CCGLang.of()
			.translate("tooltip.leftTime", ChatFormatting.GRAY)
			.text(isCreative ? "∞" : String.valueOf(remainingBurnTime / 20), format)
			.text(" / %d ".formatted(BlazeBurnerBlockEntity.INSERTION_THRESHOLD))
			.seconds()
			.forGoggles(tooltip);
		return true;
	}
	public static boolean cannon(List<Component> tooltip, @NonNull SchematicannonBlockEntity be) {
		if (!CCGClient.config.goggles.enhancedInfo) return false;
		CCGLang.of().translate("tooltip.cannonState").forGoggles(tooltip);
		CCGCreateLang.translate("schematicannon.status." + be.statusMsg).style(ChatFormatting.GOLD).forGoggles(tooltip);
		if (be.missingItem != null) CCGLang.of().itemEntry(be.missingItem).forGoggles(tooltip);
		int shotsLeft = be.remainingFuel;
		int shotsLeftWithItems = shotsLeft + be.inventory.getStackInSlot(4).getCount() * be.getShotsPerGunpowder();
		if (be.hasCreativeCrate) {
			CCGCreateLang.translate("gui.schematicannon.gunpowderLevel", "" + 100).forGoggles(tooltip);
			CCGLang.of()
				.text("(")
				.add(AllBlocks.CREATIVE_CRATE.get().getName())
				.text(")")
				.style(ChatFormatting.DARK_PURPLE)
				.forGoggles(tooltip);
		} else {
			var fillPercent = (int) (shotsLeft / (float) be.getShotsPerGunpowder() * 100);
			CCGCreateLang.translate("gui.schematicannon.gunpowderLevel", fillPercent).forGoggles(tooltip);
			CCGCreateLang.builder()
				.add(CCGCreateLang.translateDirect(
						"gui.schematicannon.shotsRemaining",
						CCGLang.of().number(shotsLeft, ChatFormatting.BLUE).component()
					)
					.withStyle(ChatFormatting.GRAY))
				.forGoggles(tooltip);
			if (shotsLeftWithItems != shotsLeft) CCGCreateLang.builder()
				.add(CCGCreateLang.translateDirect(
						"gui.schematicannon.shotsRemainingWithBackup",
						CCGLang.of().number(shotsLeftWithItems, ChatFormatting.BLUE).component()
					)
					.withStyle(ChatFormatting.GRAY))
				.forGoggles(tooltip);
		}
		if (!be.state.equals(State.RUNNING)) return true;
		CCGLang.of().translate("tooltip.printProgress").forGoggles(tooltip);
		CCGLang.of().fraction(be.blocksPlaced, be.blocksToPlace).forGoggles(tooltip);
		CCGLang.of().progress(be.schematicProgress, 20).forGoggles(tooltip);
		return true;
	}
	public static boolean backtank(List<Component> tooltip, BacktankBlockEntity be) {
		if (!CCGClient.config.goggles.enhancedInfo) return false;
		var data = (BacktankTooltipData) be;
		int capacityEnchantLevel = data.ccg$getCapacityEnchantLevel();
		int leftTick = data.ccg$getLeftTick();
		CCGCreateLang.translate("gui.goggles.fluid_container").forGoggles(tooltip);
		CCGCreateLang.translate("gui.goggles.fluid_container.capacity")
			.style(ChatFormatting.GRAY)
			.add(CCGLang.of().fraction(be.airLevel, BacktankUtil.maxAir(capacityEnchantLevel)).component())
			.forGoggles(tooltip);
		if (be.getSpeed() == 0 || leftTick == 0) return false;
		CCGLang.of()
			.translate("tooltip.leftTime", ChatFormatting.GRAY)
			.number(leftTick / 20, ChatFormatting.GOLD)
			.space()
			.seconds(ChatFormatting.GRAY)
			.forGoggles(tooltip);
		return true;
	}
	public static boolean belt(List<Component> tooltip, BeltBlockEntity be) {
		if (!CCGClient.config.goggles.enhancedInfo) return false;
		CCGLang.of().translate("tooltip.isController", ChatFormatting.GRAY).is(be.isController()).forGoggles(tooltip);
		BeltBlockEntity controllerBE = be.getControllerBE();
		if (controllerBE == null) return true;
		if (be.getSpeed() != 0) beltThroughput(tooltip, controllerBE);
		return true;
	}
	private static void beltThroughput(List<Component> tooltip, BeltBlockEntity controller) {
		double itemsPerSecond = ((BeltTooltipData) controller).ccg$getRate();
		if (itemsPerSecond < 0.1) return;
		CCGLang.of().translate("tooltip.beltThroughput", ChatFormatting.GRAY).forGoggles(tooltip);
		CCGLang.of()
			.text(String.format("%.2f", itemsPerSecond), ChatFormatting.GOLD)
			.text(" / ", ChatFormatting.DARK_GRAY)
			.seconds(ChatFormatting.DARK_GRAY)
			.forGoggles(tooltip, 1);
	}
	public static List<Component> fanProcessingLines(FanProcessingType type, ProcessingInfo info) {
		int remainingTicks = Math.max(0, Math.round(info.remainingTicks()));
		int totalTicks = Math.max(remainingTicks, Math.round(info.totalTicks()));
		int elapsedTicks = totalTicks - remainingTicks;
		List<Component> lines = new ArrayList<>(3);
		lines.add(fanTypeName(type));
		CCGLang.of().translate("tooltip.progress", ChatFormatting.GRAY).fraction(elapsedTicks, totalTicks).addTo(lines);
		CCGLang.of()
			.translate("tooltip.leftTime", ChatFormatting.GRAY)
			.text(String.format("%.2f", info.remainingTicks() / info.rate() / 20F), ChatFormatting.GOLD)
			.seconds(ChatFormatting.GRAY)
			.addTo(lines);
		return lines;
	}
	private static Component fanTypeName(FanProcessingType type) {
		ResourceLocation id = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(type);
		if (id == null) return Component.literal("?");
		String namespace = id.getNamespace();
		String path = id.getPath();
		Component title = fanJeiTitle(namespace, path);
		if (title != null) return title;
		if (namespace.equals("create") && path.equals("splashing")) path = "washing";
		for (String key : List.of(namespace + ".recipe.fan_" + path, "recipe." + namespace + ".fan_" + path))
			if (Language.getInstance().has(key)) return Component.translatable(key);
		return Component.literal(path);
	}
	private static @Nullable Component fanJeiTitle(String namespace, String path) {
		while (true) {
			Component title = JeiTitles.get(namespace + ":" + path);
			if (title != null) return title;
			int cut = path.lastIndexOf('_');
			if (cut <= 0) return null;
			path = path.substring(0, cut);
		}
	}
	public static boolean pulse(List<Component> tooltip, BrassDiodeBlockEntity be) {
		if (!CCGClient.config.goggles.enhancedInfo) return false;
		var data = (PulseTooltipData) be;
		int state = data.ccg$getState();
		int maxState = data.ccg$getMaxState();
		CCGLang.of().translate("tooltip.pulse").forGoggles(tooltip);
		CCGLang.of().fraction(state, maxState).forGoggles(tooltip);
		return true;
	}
	public static List<ItemStack> depotContents(DepotBlockEntity be) {
		DepotBehaviour behaviour = be.getBehaviour(DepotBehaviour.TYPE);
		if (behaviour == null) return List.of();
		DepotItemHandler itemHandler = behaviour.itemHandler;
		if (itemHandler == null) return List.of();
		var stacks = new ArrayList<ItemStack>();
		ItemStack held = be.getHeldItem();
		if (!held.isEmpty()) stacks.add(held);
		for (var i = 1; i < itemHandler.getSlots(); i++) {
			ItemStack stack = itemHandler.getStackInSlot(i);
			if (!stack.isEmpty()) stacks.add(stack);
		}
		return stacks;
	}
	public static boolean depot(List<Component> tooltip, DepotBlockEntity be) {
		if (!CCGClient.config.tooltip.depot) return false;
		List<ItemStack> stacks = depotContents(be);
		if (stacks.size() <= 1) return false;
		CCGLang.of().translate("tooltip.content").forGoggles(tooltip);
		itemRows(tooltip, stacks, be instanceof Index index ? index : null);
		return true;
	}
	public static boolean redstoneRequester(List<Component> tooltip, RedstoneRequesterBlockEntity be) {
		if (!CCGClient.config.tooltip.redstoneRequester) return false;
		List<BigItemStack> bigStacks = be.encodedRequest.stacks();
		if (bigStacks.isEmpty()) return false;
		var stacks = new ArrayList<ItemStack>();
		bigStacks.forEach(bigStack -> stacks.add(bigStack.stack.copyWithCount(bigStack.count)));
		CCGLang.of().translate("tooltip.content").forGoggles(tooltip);
		CCGLang.of().boxItemList(stacks).forGoggles(tooltip);
		return true;
	}
	public static boolean packager(List<Component> tooltip, PackagerBlockEntity be) {
		if (!CCGClient.config.tooltip.packager) return false;
		if (be instanceof RepackagerBlockEntity) return false;
		if (be.getBlockState().getOptionalValue(PackagerBlock.LINKED).orElse(false)) return false;
		String address = scanSignAddress(be);
		if (address.isBlank()) address = be.signBasedAddress;
		if (address.isBlank()) return false;
		CCGLang.of().translate("tooltip.packagerTitle", ChatFormatting.WHITE).forGoggles(tooltip);
		CCGLang.of().translate("tooltip.packagerAddress", ChatFormatting.GRAY).forGoggles(tooltip);
		CCGLang.of().text(address, ChatFormatting.GOLD).forGoggles(tooltip, 1);
		return true;
	}
	private static String scanSignAddress(PackagerBlockEntity be) {
		Level level = be.getLevel();
		if (level == null) return "";
		for (Direction side : Iterate.directions) {
			if (!(level.getBlockEntity(be.getBlockPos().relative(side)) instanceof SignBlockEntity sign)) continue;
			for (boolean front : Iterate.trueAndFalse) {
				var address = new StringBuilder();
				for (Component line : sign.getText(front).getMessages(false)) {
					String text = line.getString();
					if (!text.isBlank()) address.append(text.trim()).append(' ');
				}
				if (!address.isEmpty()) return address.toString().trim();
			}
		}
		return "";
	}
	public static boolean basin(List<Component> tooltip, BasinBlockEntity be) {
		var data = (BasinTooltipData) be;
		List<ItemStack> inputItems = collectItems(be.getInputInventory());
		List<ItemStack> outputItems = collectItems(be.getOutputInventory());
		var inputCapacities = new ArrayList<Integer>();
		var outputCapacities = new ArrayList<Integer>();
		List<FluidStack> inputFluids = collectFluids(data.ccg$getInputTank(), inputCapacities);
		List<FluidStack> outputFluids = collectFluids(data.ccg$getOutputTank(), outputCapacities);
		if (inputItems.isEmpty() && outputItems.isEmpty() && inputFluids.isEmpty() && outputFluids.isEmpty()) return false;
		CCGCreateLang.translate("gui.goggles.basin_contents").forGoggles(tooltip);
		addItems(tooltip, inputItems, CCGLang.of().translate("tooltip.inputItems", ChatFormatting.GRAY));
		addFluids(tooltip, inputFluids, inputCapacities, CCGLang.of().translate("tooltip.inputFluids", ChatFormatting.GRAY));
		addItems(tooltip, outputItems, CCGLang.of().translate("tooltip.outputItems", ChatFormatting.GRAY));
		addFluids(tooltip, outputFluids, outputCapacities, CCGLang.of().translate("tooltip.outputFluids", ChatFormatting.GRAY));
		return true;
	}
	public static boolean brassTunnel(List<Component> tooltip, BrassTunnelBlockEntity be) {
		List<ItemStack> stacks = be.grabAllStacksOfGroup(true);
		if (stacks == null || stacks.isEmpty()) return false;
		CCGCreateLang.translate("tooltip.brass_tunnel.contains").style(ChatFormatting.WHITE).forGoggles(tooltip);
		itemRows(tooltip, stacks, be instanceof Index index ? index : null);
		CCGCreateLang.translate("tooltip.brass_tunnel.retrieve").style(ChatFormatting.DARK_GRAY).forGoggles(tooltip);
		return true;
	}
	public static boolean chute(List<Component> tooltip, ChuteBlockEntity be) {
		var data = (ChuteTooltipData) be;
		float pull = data.ccg$getPull();
		float push = data.ccg$getPush();
		boolean downward = be.getItemMotion() < 0;
		CCGCreateLang.translate("tooltip.chute.header").forGoggles(tooltip);
		if (pull == 0 && push == 0)
			CCGCreateLang.translate("tooltip.chute.no_fans_attached").style(ChatFormatting.GRAY).forGoggles(tooltip);
		if (pull > 0) CCGCreateLang.translate("tooltip.chute.fans_pull_up").style(ChatFormatting.GRAY).forGoggles(tooltip);
		else if (pull < 0) CCGCreateLang.translate("tooltip.chute.fans_push_down").style(ChatFormatting.GRAY).forGoggles(tooltip);
		if (push > 0) CCGCreateLang.translate("tooltip.chute.fans_push_up").style(ChatFormatting.GRAY).forGoggles(tooltip);
		else if (push < 0) CCGCreateLang.translate("tooltip.chute.fans_pull_down").style(ChatFormatting.GRAY).forGoggles(tooltip);
		if (downward) CCGCreateLang.text("-> ")
			.add(CCGCreateLang.translate("tooltip.chute.items_move_down"))
			.style(ChatFormatting.YELLOW)
			.forGoggles(tooltip);
		else CCGCreateLang.text("-> ")
			.add(CCGCreateLang.translate("tooltip.chute.items_move_up"))
			.style(ChatFormatting.YELLOW)
			.forGoggles(tooltip);
		ItemStack item = be.getItem();
		if (!item.isEmpty()) CCGLang.of().itemRow(
			item,
			CCGLang.of().translate("tooltip.chuteContains", ChatFormatting.GREEN).component(),
			CCGLang.of().itemName(item).component()
		).forGoggles(tooltip);
		return true;
	}
	public static boolean deployer(List<Component> tooltip, DeployerBlockEntity be) {
		var data = (DeployerTooltipData) be;
		CCGCreateLang.translate("tooltip.deployer.header").forGoggles(tooltip);
		if (data.ccg$isUsing()) CCGCreateLang.translate("tooltip.deployer.using").style(ChatFormatting.YELLOW).forGoggles(tooltip);
		else CCGCreateLang.translate("tooltip.deployer.punching").style(ChatFormatting.YELLOW).forGoggles(tooltip);
		ItemStack held = data.ccg$getHeldItem();
		if (!held.isEmpty()) CCGLang.of().itemRow(
			held,
			CCGLang.of().translate("tooltip.deployerContains", ChatFormatting.GREEN).component(),
			CCGLang.of().itemName(held).component()
		).forGoggles(tooltip);
		return true;
	}
	public static boolean stockTicker(List<Component> tooltip, StockTickerBlockEntity be) {
		var payments = ((StockTickerTooltipData) be).ccg$getReceivedPayments();
		if (payments.isEmpty()) return false;
		if (!be.behaviour.mayAdministrate(ClientUtil.mc.player)) return false;
		CCGCreateLang.translate("stock_ticker.contains_payments").style(ChatFormatting.WHITE).forGoggles(tooltip);
		var summary = new InventorySummary();
		for (var i = 0; i < payments.getSlots(); i++) summary.add(payments.getStackInSlot(i));
		for (BigItemStack entry : summary.getStacksByCount())
			CCGLang.of()
				.itemEntry(
					entry.stack.copyWithCount(entry.count),
					CCGLang.of().itemName(entry.stack).style(ChatFormatting.GREEN).component()
				)
				.forGoggles(tooltip);
		CCGCreateLang.translate("stock_ticker.click_to_retrieve").style(ChatFormatting.GRAY).forGoggles(tooltip);
		return true;
	}
	private static List<ItemStack> collectItems(IItemHandler inventory) {
		var items = new ArrayList<ItemStack>();
		for (var slot = 0; slot < inventory.getSlots(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack.isEmpty()) continue;
			items.add(stack.copy());
		}
		return items;
	}
	private static List<ItemStack> collectOutputs(ProcessingInventory inventory) {
		var items = new ArrayList<ItemStack>();
		for (var slot = 1; slot < inventory.getSlots(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack.isEmpty()) continue;
			items.add(stack.copy());
		}
		return items;
	}
	public static List<ItemStack> sawContents(SawBlockEntity be) {
		return collectItems(be.inventory);
	}
	public static List<ItemStack> crushingContents(CrushingWheelControllerBlockEntity be) {
		return collectItems(be.inventory);
	}
	public static List<ItemStack> millstoneContents(MillstoneBlockEntity be) {
		var items = new ArrayList<ItemStack>();
		ItemStack input = be.inputInv.getStackInSlot(0);
		if (!input.isEmpty()) items.add(input.copy());
		items.addAll(collectItems(be.outputInv));
		return items;
	}
	private static void itemRows(List<Component> tooltip, List<ItemStack> items, @Nullable Index index) {
		int selected = index == null ? -1 : Math.floorMod(index.ccg$getIndex(), items.size());
		for (var i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			ChatFormatting style = i == selected ? ChatFormatting.WHITE : ChatFormatting.GRAY;
			CCGLang.of()
				.itemRow(stack, CCGLang.of().text("> ", style).component(), CCGLang.of().itemName(stack).component())
				.forGoggles(tooltip, 1);
		}
	}
	private static List<FluidStack> collectFluids(@Nullable SmartFluidTankBehaviour tank, List<Integer> capacities) {
		var fluids = new ArrayList<FluidStack>();
		if (tank == null) return fluids;
		IFluidHandler handler = tank.getCapability();
		if (handler == null) return fluids;
		for (var i = 0; i < handler.getTanks(); i++) {
			FluidStack fluid = handler.getFluidInTank(i);
			if (fluid.isEmpty()) continue;
			fluids.add(fluid.copy());
			capacities.add(handler.getTankCapacity(i));
		}
		return fluids;
	}
	public static boolean hosePulley(List<Component> tooltip, HosePulleyBlockEntity be) {
		var data = (HosePulleyTooltipData) be;
		CCGCreateLang.translate("gui.goggles.fluid_container").forGoggles(tooltip);
		CCGLang.of().fluidEntry(data.ccg$getTankFluid(), data.ccg$getTankCapacity()).forGoggles(tooltip);
		return true;
	}
	private static void addItems(List<Component> tooltip, @NonNull List<ItemStack> items, CCGLangBuilder header) {
		if (items.isEmpty()) return;
		header.forGoggles(tooltip, 1);
		items.forEach(stack -> CCGLang.of().itemEntry(stack, CCGLang.of().itemName(stack).component()).forGoggles(tooltip, 1));
	}
	private static void addFluids(
		List<Component> tooltip, @NonNull List<FluidStack> fluids, @NonNull List<Integer> capacities,
		CCGLangBuilder header
	) {
		if (fluids.isEmpty()) return;
		header.forGoggles(tooltip, 1);
		for (var i = 0; i < fluids.size(); i++) {
			FluidStack fluidStack = fluids.get(i);
			int capacityMb = i < capacities.size() ? capacities.get(i) : Math.max(1000, fluidStack.getAmount());
			CCGLang.of().fluidEntry(fluidStack, capacityMb).forGoggles(tooltip, 1);
		}
	}
	public static boolean saw(List<Component> tooltip, SawBlockEntity be) {
		List<ItemStack> items = sawContents(be);
		if (items.size() <= 1) return false;
		CCGLang.of().translate("tooltip.content").forGoggles(tooltip);
		itemRows(tooltip, items, be instanceof Index index ? index : null);
		return true;
	}
	public static boolean crushingController(List<Component> tooltip, CrushingWheelControllerBlockEntity be, boolean isPlayerSneaking) {
		if (!CCGClient.config.tooltip.crushingController) return false;
		if (!be.hasEntity() && be.inventory.getStackInSlot(0).isEmpty()) {
			List<ItemStack> outputs = collectOutputs(be.inventory);
			if (outputs.size() <= 1) return false;
			CCGLang.of().translate("tooltip.outputItems", ChatFormatting.GRAY).forGoggles(tooltip);
			itemRows(tooltip, outputs, be instanceof Index index ? index : null);
			return true;
		}
		CCGLang.of()
			.translate("tooltip.crushingController")
			.fraction(be.crushingspeed * 50, AllConfigs.server().kinetics.maxRotationSpeed.get())
			.forGoggles(tooltip);
		int inputCount = be.inventory.getStackInSlot(0).getCount();
		float processingSpeed = Mth.clamp(
			be.crushingspeed * 4 / (
				!be.inventory.appliedRecipe ? (float) Math.log(inputCount) / (float) Math.log(2) : 1
			), .25F, 20
		);
		var leftTick = (int) (be.inventory.remainingTime / processingSpeed);
		if (leftTick == 0) return false;
		CCGLang.of()
			.translate("tooltip.leftTime", ChatFormatting.GRAY)
			.number(leftTick / 20, ChatFormatting.GOLD)
			.space()
			.seconds(ChatFormatting.GRAY)
			.forGoggles(tooltip);
		CCGLang.of().translate("tooltip.expectedOutputs", ChatFormatting.GRAY).forGoggles(tooltip);
		if (isPlayerSneaking) be.findRecipe().ifPresentOrElse(
			holder -> holder.value().getRollableResults().forEach(result -> {
				ItemStack stack = result.getStack();
				float chance = result.getChance();
				MutableComponent label = CCGLang.of()
					.itemName(stack)
					.text(" x", ChatFormatting.DARK_GRAY)
					.number(chance * 100)
					.style(ChatFormatting.AQUA)
					.text("%", ChatFormatting.DARK_GRAY)
					.component();
				CCGLang.of().itemEntry(stack.copyWithCount(inputCount * stack.getCount()), label).forGoggles(tooltip);
			}), () -> CCGLang.of().itemName(ItemStack.EMPTY).forGoggles(tooltip, 2)
		);
		else be.findRecipe().ifPresentOrElse(
			holder -> holder.value().getRollableResults().forEach(result -> {
				ItemStack stack = result.getStack();
				float chance = result.getChance();
				MutableComponent line = CCGLang.of()
					.itemName(stack)
					.text(" x", ChatFormatting.DARK_GRAY)
					.number(inputCount * stack.getCount() * chance, ChatFormatting.GOLD)
					.component();
				CCGLang.of().itemEntry(stack.copyWithCount(1), line).forGoggles(tooltip);
			}), () -> CCGLang.of().itemName(ItemStack.EMPTY).forGoggles(tooltip, 2)
		);
		return true;
	}
	public static boolean millstone(List<Component> tooltip, MillstoneBlockEntity be, boolean isPlayerSneaking) {
		if (!CCGClient.config.tooltip.millstone) return false;
		if (be.inputInv.getStackInSlot(0).isEmpty()) {
			List<ItemStack> outputs = collectItems(be.outputInv);
			if (outputs.size() <= 1) return false;
			CCGLang.of().translate("tooltip.outputItems", ChatFormatting.GRAY).forGoggles(tooltip);
			itemRows(tooltip, outputs, be instanceof Index index ? index : null);
			return true;
		}
		Level level = be.getLevel();
		if (level == null) return false;
		Optional<RecipeHolder<MillingRecipe>> found = AllRecipeTypes.MILLING.find(new RecipeWrapper(be.inputInv), level);
		if (found.isEmpty()) return false;
		MillingRecipe lastRecipe = found.get().value();
		CCGLang.of()
			.translate("tooltip.crushingController")
			.add(CCGLang.of().fraction(be.getProcessingSpeed() * 16, AllConfigs.server().kinetics.maxRotationSpeed.get()))
			.forGoggles(tooltip);
		int processingSpeed = Math.max(1, be.getProcessingSpeed());
		var leftTick = (int) Math.ceil(be.timer / (double) processingSpeed);
		if (leftTick == 0) return false;
		CCGLang.of()
			.translate("tooltip.leftTime", ChatFormatting.GRAY)
			.number(leftTick / 20, ChatFormatting.GOLD)
			.space()
			.seconds(ChatFormatting.GRAY)
			.forGoggles(tooltip);
		CCGLang.of().translate("tooltip.expectedOutputs", ChatFormatting.GRAY).forGoggles(tooltip);
		int inputCount = Math.max(1, be.inputInv.getStackInSlot(0).getCount());
		if (isPlayerSneaking) lastRecipe.getRollableResults().forEach(result -> {
			ItemStack stack = result.getStack();
			float chance = result.getChance();
			MutableComponent label = CCGLang.of()
				.itemName(stack)
				.text(" x", ChatFormatting.DARK_GRAY)
				.number(chance * 100, ChatFormatting.AQUA)
				.text("%", ChatFormatting.DARK_GRAY)
				.component();
			CCGLang.of().itemEntry(stack.copyWithCount(inputCount * stack.getCount()), label).forGoggles(tooltip);
		});
		else lastRecipe.getRollableResults().forEach(result -> {
			ItemStack stack = result.getStack();
			float chance = result.getChance();
			MutableComponent line = CCGLang.of()
				.itemName(stack)
				.text(" x", ChatFormatting.DARK_GRAY)
				.number(inputCount * stack.getCount() * chance, ChatFormatting.GOLD)
				.component();
			CCGLang.of().itemEntry(stack.copyWithCount(1), line).forGoggles(tooltip);
		});
		return true;
	}
	public static boolean fluidTransport(List<Component> tooltip, SmartBlockEntity be) {
		if (!CCGClient.config.goggles.fluidTransport) return false;
		FluidTransportBehaviour behaviour = be.getBehaviour(FluidTransportBehaviour.TYPE);
		if (behaviour == null) return false;
		BlockState state = be.getBlockState();
		var added = false;
		for (Direction direction : Direction.values()) {
			if (!behaviour.canHaveFlowToward(state, direction)) continue;
			if (!added) {
				CCGLang.of().translate("tooltip.fluidTransport").forGoggles(tooltip);
				added = true;
			}
			CCGLangBuilder line = CCGLang.of().translate("tooltip.direction." + direction.getName(), ChatFormatting.GRAY).space();
			Flow flow = behaviour.getFlow(direction);
			PipeConnection connection = behaviour.getConnection(direction);
			if (flow == null || connection == null)
				line.text("—", ChatFormatting.DARK_GRAY).space().number(0, ChatFormatting.DARK_GRAY).space();
			else {
				Map<Direction, Integer> simulated = FluidFlowSimulator.rates(behaviour);
				int rate = simulated.getOrDefault(direction, 0);
				int color = Outliner.getColor(!flow.inbound);
				if (flow.inbound) line.add(CCGLang.translateDirect("tooltip.fluidFlow.in").withStyle(s -> s.withColor(color)));
				else line.add(CCGLang.translateDirect("tooltip.fluidFlow.out").withStyle(s -> s.withColor(color)));
				line.space().add(flow.fluid.getHoverName()).space().number(rate, ChatFormatting.AQUA).space();
			}
			line.add(CCGCreateLang.translateDirect("generic.unit.millibuckets").withStyle(ChatFormatting.DARK_GRAY))
				.text("/t", ChatFormatting.DARK_GRAY);
			line.forGoggles(tooltip, 1);
		}
		return added;
	}
	public static boolean fluidTank(List<Component> tooltip, FluidTankBlockEntity be) {
		if (!CCGClient.config.goggles.fluidTankThroughput) return false;
		FluidTankBlockEntity controller = be.getControllerBE();
		if (controller == null) return false;
		int[] rate = FluidFlowSimulator.tankThroughput(Objects.requireNonNull(controller.getLevel()), controller);
		double delta = ((FluidTankDeltaData) controller).ccg$getDelta();
		double in = rate[0];
		double out = rate[1];
		double diff = in - out;
		if (diff > delta) if (out + delta >= 0) in = out + delta;
		else out = Math.max(0, in - delta);
		else if (diff < delta) if (in - delta >= 0) out = in - delta;
		else in = Math.max(0, out + delta);
		var roundedIn = (int) Math.round(in);
		var roundedOut = (int) Math.round(out);
		if (roundedIn == 0 && roundedOut == 0) return false;
		CCGLang.of().translate("tooltip.fluidThroughput").forGoggles(tooltip);
		throughputLine(tooltip, "tooltip.fluidFlow.in", roundedIn);
		throughputLine(tooltip, "tooltip.fluidFlow.out", roundedOut);
		return true;
	}
	private static void throughputLine(List<Component> tooltip, String key, int rate) {
		CCGLang.of()
			.translate(key, ChatFormatting.DARK_GRAY)
			.space()
			.number(rate, ChatFormatting.AQUA)
			.space()
			.add(CCGCreateLang.translateDirect("generic.unit.millibuckets").withStyle(ChatFormatting.DARK_GRAY))
			.text("/t", ChatFormatting.DARK_GRAY)
			.forGoggles(tooltip, 1);
	}
}
