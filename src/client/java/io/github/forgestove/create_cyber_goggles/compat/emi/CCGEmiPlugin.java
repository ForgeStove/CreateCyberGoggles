package io.github.forgestove.create_cyber_goggles.compat.emi;
import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterMenu;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.registry.EmiRecipeFiller;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import net.minecraft.world.inventory.MenuType;

import java.util.List;
@EmiEntrypoint
@SuppressWarnings("unused")
public class CCGEmiPlugin implements EmiPlugin {
	@Override
	public void register(EmiRegistry registry) {
		if (!CCGClient.config.recipeViewer.redstoneRequesterJEIRequest) return;
		MenuType<RedstoneRequesterMenu> type = AllMenuTypes.REDSTONE_REQUESTER.get();
		registry.addRecipeHandler(type, RedstoneRequesterEmiHandler.INSTANCE);
		List<EmiRecipeHandler<?>> handlers = EmiRecipeFiller.handlers.get(type);
		if (handlers == null) return;
		handlers.remove(RedstoneRequesterEmiHandler.INSTANCE);
		handlers.addFirst(RedstoneRequesterEmiHandler.INSTANCE);
	}
}
