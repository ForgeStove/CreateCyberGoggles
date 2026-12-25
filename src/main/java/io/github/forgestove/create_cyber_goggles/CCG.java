package io.github.forgestove.create_cyber_goggles;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import io.github.forgestove.create_cyber_goggles.content.contraption.DeployerServerData;
import io.github.forgestove.create_cyber_goggles.foundation.sync.ContraptionDataSync;
import io.github.forgestove.flexconfig.api.registration.ConfigHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
@Mod(CCG.ID)
public class CCG {
	public static final String ID = "create_cyber_goggles";
	public static final CCGConfig config = ConfigHandler.builder(CCGConfig.class).lockable(true).build().getConfig();
	public CCG() {
		ContraptionDataSync.register(DeployerBlock.class, DeployerServerData::capture);
		IEventBus gameBus = NeoForge.EVENT_BUS;
		gameBus.addListener(ContraptionDataSync::onServerTick);
	}
}
