package io.github.forgestove.create_cyber_goggles.content.chainConveyor;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity.ConnectionStats;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.goggles.Outliner;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
public class ChainConveyorFlowRenderer {
	private static final double SEGMENT_LENGTH = 0.25;
	private static final double SEGMENT_GAP = 0.5;
	private static final double PERIOD = SEGMENT_LENGTH + SEGMENT_GAP;
	public static void render(RenderLevelStageEvent event) {
		if (!CCGClient.config.outliner.renderAnalogBox) return;
		if (event.getStage() != Stage.AFTER_LEVEL) return;
		if (ClientUtil.shouldSuppressInfo()
			|| ClientUtil.mc.isPaused()
			|| ClientUtil.isInGUI()
			|| ClientUtil.mc.level == null
			|| ClientUtil.mc.player == null) return;
		BlockPos liftPos = ChainConveyorInteractionHandler.selectedLift;
		BlockPos connection = ChainConveyorInteractionHandler.selectedConnection;
		if (liftPos == null || connection == null) return;
		if (ClientUtil.mc.level.getBlockEntity(liftPos) instanceof ChainConveyorBlockEntity conveyor) renderFlow(conveyor, connection);
	}
	private static void renderFlow(ChainConveyorBlockEntity ccbe, BlockPos connection) {
		ConnectionStats stats = ccbe.connectionStats.get(connection);
		if (stats == null) return;
		float speed = ccbe.getSpeed();
		if (speed == 0) return;
		Vec3 start = stats.start();
		Vec3 direction = stats.end().subtract(start).normalize();
		float length = stats.chainLength();
		var segmentCount = (int) Math.floor(length / PERIOD);
		if (segmentCount <= 0) return;
		double blocksPerTick = Math.clamp(Math.abs(speed) / 360.0, 0.05, 0.1);
		double ticksPerCycle = PERIOD / blocksPerTick;
		double elapsedTicks = System.currentTimeMillis() / 50.0;
		double offsetInPeriod = elapsedTicks / ticksPerCycle % 1.0 * PERIOD;
		String id = "ChainConveyorFlow_%s_%s".formatted(ccbe.getBlockPos().toShortString(), connection.toShortString());
		int color = Outliner.getColor(!ccbe.reversed);
		for (var i = 0; i < segmentCount; i++) {
			double offset = i * PERIOD + offsetInPeriod;
			if (offset + SEGMENT_LENGTH > length) continue;
			Vec3 segmentStart = start.add(direction.scale(offset));
			ClientUtil.outliner.showLine(id + "_" + i, segmentStart, segmentStart.add(direction.scale(SEGMENT_LENGTH))).lineWidth(1 / 8F).colored(color);
		}
	}
}
