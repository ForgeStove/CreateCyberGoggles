package io.github.forgestove.create_cyber_goggles.foundation.util;
public class ScrollIndex {
	private static double accumulated;
	public static void add(double delta) {
		accumulated += delta;
	}
	public static int update(Index index, int size) {
		if (size <= 0) {
			index.ccg$setIndex(0);
			accumulated = 0;
			return 0;
		}
		var steps = (int) accumulated;
		accumulated -= steps;
		int i = Math.floorMod(index.ccg$getIndex() - steps, size);
		index.ccg$setIndex(i);
		return i;
	}
}
