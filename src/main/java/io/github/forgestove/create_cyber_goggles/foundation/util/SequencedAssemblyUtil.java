package io.github.forgestove.create_cyber_goggles.foundation.util;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.WeakHashMap;
public class SequencedAssemblyUtil {
	public static final int JUNK_X = 143;
	public static final int JUNK_Y = 90;
	public static final long AUTO_ROTATE_INTERVAL_MS = 1200L;
	private static final Map<SequencedAssemblyRecipe, long[]> STATES = new WeakHashMap<>();
	public static boolean shouldEnable(SequencedAssemblyRecipe recipe) {
		return recipe.getOutputChance() != 1 && getJunkCount(recipe) > 0;
	}
	public static int getJunkCount(SequencedAssemblyRecipe recipe) {
		return Math.max(recipe.resultPool.size() - 1, 0);
	}
	public static boolean isOverJunkSlot(double mouseX, double mouseY) {
		return mouseX >= JUNK_X && mouseX < JUNK_X + SlotUtil.SIZE && mouseY >= JUNK_Y && mouseY < JUNK_Y + SlotUtil.SIZE;
	}
	public static IJeiInputHandler createInputHandler(SequencedAssemblyRecipe recipe) {
		return new IJeiInputHandler() {
			@Override
			@NotNull
			public ScreenRectangle getArea() {
				return new ScreenRectangle(JUNK_X, JUNK_Y, SlotUtil.SIZE, SlotUtil.SIZE);
			}
			@Override
			public boolean handleMouseScrolled(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
				return scrollJunk(recipe, scrollDeltaY);
			}
		};
	}
	public static boolean scrollJunk(SequencedAssemblyRecipe recipe, double scrollDeltaY) {
		if (scrollDeltaY == 0) return false;
		int junkCount = getJunkCount(recipe);
		if (junkCount <= 0) return false;
		long[] state = getState(recipe);
		state[0] = Math.floorMod((int) state[0] + (scrollDeltaY > 0 ? -1 : 1), junkCount);
		state[1] = System.currentTimeMillis();
		return true;
	}
	public static long[] getState(SequencedAssemblyRecipe recipe) {
		return STATES.computeIfAbsent(recipe, r -> new long[2]);
	}
}
