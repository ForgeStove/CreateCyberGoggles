package io.github.forgestove.create_cyber_goggles;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.forgestove.create_cyber_goggles.config.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
public class CCGModMenu implements ModMenuApi {
	@Override
	@Environment(EnvType.CLIENT)
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return _ -> Config.createConfigScreen(CCG.ID);
	}
}
