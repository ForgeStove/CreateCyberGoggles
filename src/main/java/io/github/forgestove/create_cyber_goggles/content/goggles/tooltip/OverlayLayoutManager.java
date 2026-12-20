package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import java.util.ArrayList;
import java.util.List;
public class OverlayLayoutManager implements OverlayLayout {
	public static final OverlayLayoutManager INSTANCE = new OverlayLayoutManager();
	private final List<Area> areas = new ArrayList<>();
	private final List<Area> tooltipAreas = new ArrayList<>();
	private List<Area> lastAreas = List.of();
	private static boolean overlaps(Area area, int x, int y, int width, int height) {
		return x < area.x() + area.width() && x + width > area.x() && y < area.bottom() && y + height > area.y();
	}
	@Override
	public RenderSnapshot beginRender() {
		var all = new ArrayList<Area>(areas.size() + tooltipAreas.size());
		all.addAll(areas);
		all.addAll(tooltipAreas);
		RenderSnapshot snapshot = new Snapshot(List.copyOf(all));
		lastAreas = List.copyOf(areas);
		areas.clear();
		tooltipAreas.clear();
		return snapshot;
	}
	@Override
	public void reserve(int x, int y, int width, int height) {
		areas.add(new Area(x, y, width, height));
	}
	public void reserveTooltip(int x, int y, int width, int height) {
		tooltipAreas.add(new Area(x, y, width, height));
	}
	private List<Area> avoidanceAreas() {
		return areas.isEmpty() ? lastAreas : areas;
	}
	private Area topmostOverlap(int x, int y, int width, int height) {
		Area top = null;
		for (Area area : avoidanceAreas()) {
			if (!overlaps(area, x, y, width, height)) continue;
			if (top == null || area.y() < top.y()) top = area;
		}
		return top;
	}
	public int avoidY(int x, int y, int width, int height, int gap, int minY) {
		int result = y;
		for (var i = 0; i < 32; i++) {
			Area hit = topmostOverlap(x, result, width, height);
			if (hit == null) break;
			result = hit.y() - gap - height;
		}
		return Math.max(minY, result);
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
