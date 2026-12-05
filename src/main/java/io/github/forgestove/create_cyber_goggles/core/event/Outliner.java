package io.github.forgestove.create_cyber_goggles.core.event;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.core.api.OutlineRenderable;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Map.Entry;

import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.getBlockEntity;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.isInGUI;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.mc;
public class Outliner {
	public static final Map<BlockEntity, Integer> cachedBE = new Object2IntOpenHashMap<>();
	public static void tick(ClientTickEvent ignoredEvent) {
		if (!CCG.config.outliner.renderAnalogBox) return;
		if (mc.isPaused() || isInGUI()) return;
		var be = getBlockEntity();
		if (be instanceof OutlineRenderable) cachedBE.put(be, CCG.config.outliner.delayRenderDuration);
		if (cachedBE.isEmpty()) return;
		cachedBE.entrySet().removeIf(Outliner::render);
	}
	private static boolean render(@NotNull Entry<BlockEntity, Integer> entry) {
		var nextDelay = entry.getValue() - 1;
		entry.setValue(nextDelay);
		var be = entry.getKey();
		if (!be.isRemoved() && be instanceof OutlineRenderable or) or.ccg$render();
		return nextDelay <= 0;
	}
	@Contract(pure = true)
	public static int getColor(boolean pushing) {
		return pushing ? CCG.config.outliner.outColor : CCG.config.outliner.inColor;
	}
	public static double getOffset(int i, int numberOfFlowBoxes) {
		return (System.currentTimeMillis() + i * (3000D / numberOfFlowBoxes)) % 3000 / 3000.0;
	}
	@Contract(pure = true)
	public static int getNumberOfFlowBoxes(float range) {
		return (int) (Math.log(range) + 1);
	}
}
