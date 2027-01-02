package io.github.forgestove.create_cyber_goggles.compat.jei;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;
@JeiPlugin
@SuppressWarnings("unused")
public class CCGJeiPlugin implements IModPlugin {
	@Override
	public @NonNull ResourceLocation getPluginUid() {
		return Mods.ccg.rl("jei_plugin");
	}
	@Override
	public void registerRecipeTransferHandlers(@NonNull IRecipeTransferRegistration registration) {
		if (CCGClient.config.recipeViewer.redstoneRequesterJEIRequest)
			registration.addUniversalRecipeTransferHandler(new RedstoneRequesterTransferHandler());
	}
}
