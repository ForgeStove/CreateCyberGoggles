package io.github.forgestove.create_cyber_goggles;
import com.mojang.logging.LogUtils;
import io.github.forgestove.create_cyber_goggles.config.Config;
import io.github.forgestove.create_cyber_goggles.core.event.CCGKey;
import io.github.forgestove.create_cyber_goggles.core.event.ItemTooltip;
import io.github.forgestove.create_cyber_goggles.core.event.KeyInput;
import io.github.forgestove.create_cyber_goggles.core.event.KineticDebugger;
import io.github.forgestove.create_cyber_goggles.core.event.KineticParticle;
import io.github.forgestove.create_cyber_goggles.core.event.Outliner;
import io.github.forgestove.create_cyber_goggles.core.event.PlayerInteract;
import io.github.forgestove.create_cyber_goggles.core.event.TipOverlay;
import io.github.forgestove.create_cyber_goggles.core.event.TooltipOverlay;
import io.github.forgestove.create_cyber_goggles.core.util.CCGUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping.Category;
import org.slf4j.Logger;
public class CCG implements ClientModInitializer {
	public static final String ID = "create_cyber_goggles";
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final Category CATEGORY = Category.register(CCGUtil.getCCGRes("main"));
	public static final CCGConfig config = Config.getConfig(CCGConfig.class, LOGGER);
	@Override
	public void onInitializeClient() {
		CCGKey.register();
		ClientTickEvents.START_CLIENT_TICK.register(KeyInput::register);
		ClientTickEvents.START_CLIENT_TICK.register(KineticParticle::tick);
		ClientTickEvents.START_CLIENT_TICK.register(Outliner::tick);
		ClientTickEvents.START_CLIENT_TICK.register(PlayerInteract::leftClick);
		ClientTickEvents.START_CLIENT_TICK.register(KineticDebugger::tick);
		ClientTickEvents.END_CLIENT_TICK.register(TipOverlay::tick);
		HudElementRegistry.addLast(CCGUtil.getCCGRes("tooltip_overlay"), TooltipOverlay::renderOverlay);
		HudElementRegistry.addLast(CCGUtil.getCCGRes("tip_overlay"), TipOverlay::renderOverlay);
		UseBlockCallback.EVENT.register(PlayerInteract::rightClick);
		ItemTooltipCallback.EVENT.register(ItemTooltip::itemTooltip);
	}
}
