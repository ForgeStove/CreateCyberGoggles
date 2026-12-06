package io.github.forgestove.create_cyber_goggles.mixin.compact.createMobilePackages;
import de.theidler.create_mobile_packages.compat.jei.DroneControllerTransferHandler;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@MixinCondition(require = Mods.create_mobile_packages)
@Pseudo
@Mixin(value = DroneControllerTransferHandler.class, remap = false)
public abstract class DroneControllerTransferHandlerMixin {
	@ModifyConstant(method = "transferRecipeOnClient", constant = @Constant(intValue = 9))
	private int allowLargeCrafting(int constant) {
		return CCG.config.misc.jei.allowLargeCrafting ? 81 : constant;
	}
	@ModifyConstant(method = "transferRecipeOnClient", constant = @Constant(longValue = 9L))
	private long allowLargeCraftingLong(long constant) {
		return CCG.config.misc.jei.allowLargeCrafting ? 81L : constant;
	}
}
