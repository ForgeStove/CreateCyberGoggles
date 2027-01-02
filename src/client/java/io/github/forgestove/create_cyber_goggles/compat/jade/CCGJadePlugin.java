package io.github.forgestove.create_cyber_goggles.compat.jade;
import com.mojang.logging.LogUtils;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.contraption.ContraptionHitResult;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.slf4j.Logger;
import snownee.jade.api.Accessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.ui.IBoxElement;
import snownee.jade.api.ui.TooltipRect;
import snownee.jade.impl.WailaClientRegistration;
import snownee.jade.overlay.RayTracing;
@SuppressWarnings("unused")
@WailaPlugin(CCG.ID)
public class CCGJadePlugin implements IWailaPlugin {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static boolean renderFailed;
	private static boolean beforeRender(IBoxElement box, TooltipRect rect, GuiGraphics gui, Accessor<?> accessor) {
		if (renderFailed || !CCGClient.config.ui.jadeTakeover) return false;
		if (ClientUtil.isInGUI()) return false;
		try {
			return JadeTooltipRenderer.render(box, gui);
		} catch (Throwable e) {
			renderFailed = true;
			LOGGER.error("Failed to render Jade tooltip takeover, falling back to Jade", e);
			return false;
		}
	}
	private static Accessor<?> resolveContraption(HitResult target, Accessor<?> accessor, Accessor<?> originalAccessor) {
		if (!CCGClient.config.contraption.selectContraptionBlock || !(target instanceof ContraptionHitResult hit)) return accessor;
		var contraption = hit.getEntity().getContraption();
		BlockState state = hit.getLocalState();
		if (contraption == null || state == null) return accessor;
		return WailaClientRegistration.instance()
			.blockAccessor()
			.serverConnected(CCGClient.config.contraption.jadeContraptionStorage && WailaClientRegistration.instance().isServerConnected())
			.hit(hit)
			.blockState(state)
			.blockEntity(() -> contraption.getBlockEntityClientSide(hit.getLocalPos()))
			.requireVerification()
			.build();
	}
	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.addBeforeRenderCallback(CCGJadePlugin::beforeRender);
		RayTracing.ENTITY_FILTER = RayTracing.ENTITY_FILTER.and(entity -> !(
			CCGClient.config.contraption.selectContraptionBlock && entity instanceof AbstractContraptionEntity
		));
		registration.addRayTraceCallback(CCGJadePlugin::resolveContraption);
	}
}
