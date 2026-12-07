package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import java.util.ArrayList;
import java.util.List;
public class OverlayLayoutManager implements OverlayLayout {
	public static final OverlayLayoutManager INSTANCE = new OverlayLayoutManager();
	private final List<Area> areas = new ArrayList<>();
	@Override
	public RenderSnapshot beginRender() {
		RenderSnapshot snapshot = new Snapshot(List.copyOf(areas));
		areas.clear();
		return snapshot;
	}
	@Override
	public void reserve(int x, int y, int width, int height) {
		areas.add(new Area(x, y, width, height));
	}
	private record Snapshot(List<Area> areas) implements RenderSnapshot {
		@Override
		public Area bounds() {
			if (areas.isEmpty()) return Area.EMPTY;
			int left = Integer.MAX_VALUE, top = Integer.MAX_VALUE, right = Integer.MIN_VALUE, bottom = Integer.MIN_VALUE;
			for (Area area : areas) {
				left = Math.min(left, area.x());
				top = Math.min(top, area.y());
				right = Math.max(right, area.x() + area.width());
				bottom = Math.max(bottom, area.bottom());
			}
			return new Area(left, top, right - left, bottom - top);
		}
	}
}
