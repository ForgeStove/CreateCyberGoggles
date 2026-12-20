package io.github.forgestove.create_cyber_goggles.compat.jade;
import com.mojang.logging.LogUtils;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import org.slf4j.Logger;
import snownee.jade.api.Accessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.ui.IBoxElement;
import snownee.jade.api.ui.TooltipRect;
@SuppressWarnings("unused")
@WailaPlugin(CCG.ID)
public class CCGJadePlugin implements IWailaPlugin {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static boolean renderFailed;
	private static boolean beforeRender(IBoxElement box, TooltipRect rect, GuiGraphics gui, Accessor<?> accessor) {
		if (renderFailed || !CCG.config.goggles.jadeTakeover) return false;
		if (ClientUtil.isInGUI()) return false;
		try {
			return JadeTooltipRenderer.render(box, gui);
		} catch (Throwable e) {
			renderFailed = true;
			LOGGER.error("Failed to render Jade tooltip takeover, falling back to Jade", e);
			return false;
		}
	}
	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.addBeforeRenderCallback(CCGJadePlugin::beforeRender);
	}
}
