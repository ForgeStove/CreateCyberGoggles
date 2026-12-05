package io.github.forgestove.create_cyber_goggles;
import io.github.forgestove.flexconfig.api.registration.ConfigHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@Mod(CCG.ID)
public class CCG {
	public static final String ID = "create_cyber_goggles";
	public static final CCGConfig config = ConfigHandler.builder(CCGConfig.class).lockable(true).build().getConfig();
	public CCG(FMLJavaModLoadingContext context) {
		IEventBus mod = context.getModEventBus();
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CCGClient.init(mod));
	}
}
