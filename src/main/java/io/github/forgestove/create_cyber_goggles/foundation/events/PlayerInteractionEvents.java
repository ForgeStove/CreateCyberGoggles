package io.github.forgestove.create_cyber_goggles.foundation.events;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.contraptions.chassis.AbstractChassisBlock;
import com.simibubi.create.content.contraptions.chassis.LinearChassisBlock;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.content.goggles.ItemSwapUtil;
import io.github.forgestove.create_cyber_goggles.content.goggles.TableClothUtil;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.TipOverlay;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLangBuilder;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class PlayerInteractionEvents {
	private static final int DISMANTLE_COOLDOWN_START_TICKS = 5;
	private static final int DISMANTLE_COOLDOWN_MIN_TICKS = 1;
	private static final int DISMANTLE_RAMP_TICKS = 10;
	private static final double DISMANTLE_DISTANCE = 1.0;
	private static final long PENDING_REMOVAL_TIMEOUT_MS = 1000;
	private static final Map<BlockPos, Long> pendingRemovals = new HashMap<>();
	private static int attackHoldTicks;
	private static int dismantleCooldown;
	private static double dismantleDistanceCredit;
	private static Vec3 lastPlayerPos;
	private static long lastTick;
	private static boolean isShiftKeyDown;
	public static void tick(ClientTickEvent event) {
		if (event.phase != Phase.START) return;
		prunePendingRemovals();
		if (dismantleCooldown > 0) dismantleCooldown--;
		trackDismantleInput();
		encasedCogWheel();
		enacesdPipe();
		chassis();
		tableCloth();
		ItemSwapUtil.tick();
	}
	private static void prunePendingRemovals() {
		if (pendingRemovals.isEmpty()) return;
		Level level = ClientUtil.mc.level;
		if (level == null) {
			pendingRemovals.clear();
			return;
		}
		long now = System.currentTimeMillis();
		pendingRemovals.entrySet()
			.removeIf(entry -> now - entry.getValue() > PENDING_REMOVAL_TIMEOUT_MS || level.getBlockState(entry.getKey()).isAir());
	}
	private static void trackDismantleInput() {
		LocalPlayer player = ClientUtil.mc.player;
		if (player == null || !ClientUtil.mc.options.keyAttack.isDown()) {
			attackHoldTicks = 0;
			lastPlayerPos = null;
			dismantleDistanceCredit = 0;
			return;
		}
		attackHoldTicks++;
		Vec3 pos = player.position();
		if (lastPlayerPos != null) dismantleDistanceCredit += pos.distanceTo(lastPlayerPos);
		lastPlayerPos = pos;
	}
	private static void encasedCogWheel() {
		if (!CCG.config.misc.wrench.betterEncasedCogwheel) return;
		EncasedCogwheelBlock ecb = ClientUtil.getBlock(EncasedCogwheelBlock.class);
		if (ecb == null) return;
		BlockHitResult bhr = ClientUtil.getBlockHitResult();
		if (ClientUtil.mc.level == null || bhr == null) return;
		if (ecb.getRotationAxis(ClientUtil.mc.level.getBlockState(bhr.getBlockPos())) != bhr.getDirection().getAxis()) return;
		showCommonTip(CCGLang.translateDirect("message.openState"));
	}
	private static void enacesdPipe() {
		if (!CCG.config.misc.wrench.betterEncasedPipe) return;
		if (ClientUtil.getBlock(EncasedPipeBlock.class) == null) return;
		showCommonTip(CCGLang.translateDirect("message.openState"));
	}
	private static void chassis() {
		if (!CCG.config.misc.wrench.betterChassis) return;
		if (ClientUtil.mc.level == null) return;
		AbstractChassisBlock acb = ClientUtil.getBlock(AbstractChassisBlock.class);
		if (acb == null) return;
		BlockHitResult bhr = ClientUtil.getBlockHitResult();
		if (bhr == null || acb.getGlueableSide(ClientUtil.mc.level.getBlockState(bhr.getBlockPos()), bhr.getDirection()) == null) return;
		showCommonTip(CCGLang.translateDirect("message.glueState"));
	}
	public static void tableCloth() {
		if (!CCG.config.goggles.betterStoreInfo) return;
		if (ClientUtil.mc.player == null) return;
		int currentTick = ClientUtil.mc.player.tickCount;
		if (currentTick == lastTick) return;
		lastTick = currentTick;
		TableClothBlockEntity tcbe = ClientUtil.getBlockEntity(TableClothBlockEntity.class);
		if (tcbe == null) return;
		if (TableClothUtil.getItems(tcbe).size() <= 1) return;
		CCGLangBuilder builder = CCGLang.of()
			.translate("message.toggleItemOverlay", CCGKey.toggleItemOverlay.getFancyName())
			.style(ChatFormatting.WHITE);
		TipOverlay.show(List.of(builder.component()), 0, 25);
	}
	public static void showCommonTip(Component title) {
		if (ClientUtil.hasItemInHand()) return;
		var tip = new ArrayList<MutableComponent>();
		CCGLang.of().add(title).addTo(tip);
		CCGLang.of().translate("message.useSwitchState", CCGKey.getFancyName(ClientUtil.mc.options.keyUse)).addTo(tip);
		CCGLang.of().translate("message.pressToInteractOpposite", CCGKey.interactOpposite.getFancyName()).addTo(tip);
		TipOverlay.show(tip);
	}
	public static void leftClick(LeftClickBlock event) {
		if (CommonUtil.isServer()) return;
		wrench(event);
	}
	private static void wrench(LeftClickBlock event) {
		if (!CCG.config.misc.wrench.leftClickFastDismantle) return;
		LeftClickBlock.Action action = event.getAction();
		if (!(action == LeftClickBlock.Action.START || action == LeftClickBlock.Action.CLIENT_HOLD)) return;
		LocalPlayer player = ClientUtil.mc.player;
		if (player == null || player.isCreative() || ClientUtil.mc.gameMode == null) return;
		InteractionHand handWithWrench = player.getMainHandItem().getItem() instanceof WrenchItem
			? InteractionHand.MAIN_HAND
			: player.getOffhandItem().getItem() instanceof WrenchItem ? InteractionHand.OFF_HAND : null;
		if (handWithWrench == null) return;
		BlockPos pos = event.getPos();
		BlockState state = event.getLevel().getBlockState(pos);
		Block block = state.getBlock();
		if (!(block instanceof IWrenchable || AllBlockTags.WRENCH_PICKUP.matches(state))) return;
		BlockHitResult result = ClientUtil.getBlockHitResult();
		if (result == null) return;
		event.setCanceled(true);
		if (pendingRemovals.containsKey(pos)) return;
		if (!MouseInputEvents.consumeClick() && dismantleCooldown > 0 && dismantleDistanceCredit < DISMANTLE_DISTANCE) return;
		boolean sneaking = player.isShiftKeyDown();
		ClientUtil.sendAction(Action.PRESS_SHIFT_KEY);
		isShiftKeyDown = true;
		ClientUtil.mc.gameMode.useItemOn(player, handWithWrench, result);
		isShiftKeyDown = false;
		ClientUtil.sendAction(sneaking ? Action.PRESS_SHIFT_KEY : Action.RELEASE_SHIFT_KEY);
		if (dismantleDistanceCredit >= DISMANTLE_DISTANCE) dismantleDistanceCredit -= DISMANTLE_DISTANCE;
		else dismantleDistanceCredit = 0;
		dismantleCooldown = Math.max(DISMANTLE_COOLDOWN_MIN_TICKS,
			DISMANTLE_COOLDOWN_START_TICKS - attackHoldTicks / DISMANTLE_RAMP_TICKS);
		pendingRemovals.put(pos.immutable(), System.currentTimeMillis());
	}
	public static void rightClick(RightClickBlock event) {
		if (CommonUtil.isServer()) return;
		if (isShiftKeyDown) event.setCanceled(true);
		enacesdPipe(event);
		encasedCogWheel(event);
		chassis(event);
	}
	private static void enacesdPipe(RightClickBlock event) {
		if (!CCG.config.misc.wrench.betterEncasedPipe) return;
		BlockPos pos = event.getPos();
		BlockState state = event.getLevel().getBlockState(pos);
		if (!(state.getBlock() instanceof EncasedPipeBlock)
			|| event.getHand() != InteractionHand.MAIN_HAND
			|| ClientUtil.mc.player == null
			|| ClientUtil.hasItemInHand()) return;
		Direction clickedFace = event.getHitVec().getDirection();
		if (CCGKey.interactOpposite.isDown()) clickedFace = clickedFace.getOpposite();
		BooleanProperty booleanProperty = EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(clickedFace);
		ClientUtil.sendToServer(new RadialWrenchMenuSubmitPacket(pos, state.cycle(booleanProperty)));
		ClientUtil.mc.player.swing(ClientUtil.mc.player.getUsedItemHand());
	}
	private static void encasedCogWheel(RightClickBlock event) {
		if (!CCG.config.misc.wrench.betterEncasedCogwheel) return;
		BlockPos pos = event.getPos();
		BlockState state = event.getLevel().getBlockState(pos);
		if (!(state.getBlock() instanceof EncasedCogwheelBlock)
			|| event.getHand() != InteractionHand.MAIN_HAND
			|| ClientUtil.mc.player == null
			|| ClientUtil.hasItemInHand()) return;
		Direction clickedFace = event.getHitVec().getDirection();
		if (CCGKey.interactOpposite.isDown()) clickedFace = clickedFace.getOpposite();
		Axis axis = state.getValue(RotatedPillarBlock.AXIS);
		if (clickedFace.getAxis() != axis) return;
		BooleanProperty booleanProperty = clickedFace.getAxisDirection() == AxisDirection.POSITIVE
			? EncasedCogwheelBlock.TOP_SHAFT
			: EncasedCogwheelBlock.BOTTOM_SHAFT;
		ClientUtil.sendToServer(new RadialWrenchMenuSubmitPacket(pos, state.cycle(booleanProperty)));
		ClientUtil.mc.player.swing(ClientUtil.mc.player.getUsedItemHand());
	}
	private static void chassis(RightClickBlock event) {
		if (!CCG.config.misc.wrench.betterChassis) return;
		if (ClientUtil.hasActivedValueBox()) return;
		BlockPos pos = event.getPos();
		BlockState state = event.getLevel().getBlockState(pos);
		if (!(state.getBlock() instanceof AbstractChassisBlock acb)) return;
		if (event.getHand() != InteractionHand.MAIN_HAND) return;
		if (ClientUtil.mc.player == null) return;
		if (ClientUtil.mc.player.isShiftKeyDown()) return;
		if (ClientUtil.hasItemInHand()) return;
		Direction clickedFace = event.getHitVec().getDirection();
		if (CCGKey.interactOpposite.isDown()) {
			clickedFace = clickedFace.getOpposite();
			Level level = event.getLevel();
			EnumProperty<Axis> axisProp = RotatedPillarBlock.AXIS;
			Axis baseAxis = state.hasProperty(axisProp) ? state.getValue(axisProp) : null;
			BlockPos probePos = pos.relative(clickedFace);
			BlockState probeState = level.getBlockState(probePos);
			AbstractChassisBlock targetAcb = acb;
			if (LinearChassisBlock.isChassis(state) && LinearChassisBlock.sameKind(state, probeState))
				while (probeState.getBlock() instanceof LinearChassisBlock lcb) {
					Axis probeAxis = probeState.hasProperty(axisProp) ? probeState.getValue(axisProp) : null;
					if (probeAxis == null || probeAxis != baseAxis) break;
					pos = probePos;
					state = probeState;
					targetAcb = lcb;
					probePos = probePos.relative(clickedFace);
					probeState = level.getBlockState(probePos);
				}
			acb = targetAcb;
		}
		BooleanProperty booleanProperty = acb.getGlueableSide(state, clickedFace);
		if (booleanProperty == null) return;
		ClientUtil.sendToServer(new RadialWrenchMenuSubmitPacket(pos, state.cycle(booleanProperty)));
		ClientUtil.mc.player.swing(ClientUtil.mc.player.getUsedItemHand());
	}
}
