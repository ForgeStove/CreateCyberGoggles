package io.github.forgestove.create_cyber_goggles.mixin.compact.createMobilePackages;
import de.theidler.create_mobile_packages.compat.jei.DroneControllerTransferHandler;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Pseudo
@Mixin(DroneControllerTransferHandler.class)
public abstract class DroneControllerTransferHandlerMixin {
	@ModifyConstant(method = "transferRecipeOnClient", constant = @Constant(intValue = 9))
	private int allowLargeCrafting(int constant) {
		return CCGClient.config.requests.allowLargeCrafting ? 81 : constant;
	}
	@ModifyConstant(method = "transferRecipeOnClient", constant = @Constant(longValue = 9L))
	private long allowLargeCraftingLong(long constant) {
		return CCGClient.config.requests.allowLargeCrafting ? 81L : constant;
	}
	@ModifyConstant(method = "canFitNewTypes", constant = @Constant(intValue = 9))
	private int largeTypeLimit(int constant) {
		return CCGClient.config.requests.allowLargeCrafting ? 81 : constant;
	}
}
