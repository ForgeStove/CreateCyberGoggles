package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
/** HUD 覆盖层布局：每次渲染记录占用区域，供下一次渲染避让 */
public interface OverlayLayout {
	/** 开始下一次渲染，返回上一次渲染记录的区域 */
	RenderSnapshot beginRender();
	/** 记录本次渲染占用的屏幕区域 */
	void reserve(int x, int y, int width, int height);
	interface RenderSnapshot {
		/** 上一次渲染占用区域的包围盒；没有区域时为零尺寸 */
		Area bounds();
	}
	record Area(int x, int y, int width, int height) {
		public static final Area EMPTY = new Area(0, 0, 0, 0);
		public int bottom() {
			return y + height;
		}
	}
}
