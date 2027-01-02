package io.github.forgestove.create_cyber_goggles.api;
import io.github.forgestove.create_cyber_goggles.CCGClient;
public interface OutlineRenderable {
	void ccg$render();
	default int ccg$getRenderDelay() {
		return CCGClient.config.outliner.delayRenderDuration;
	}
}
