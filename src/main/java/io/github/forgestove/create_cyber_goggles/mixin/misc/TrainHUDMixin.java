package io.github.forgestove.create_cyber_goggles.mixin.misc;
import com.simibubi.create.content.trains.TrainHUD;
import io.github.forgestove.create_cyber_goggles.CCG;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(value = TrainHUD.class, remap = false)
public abstract class TrainHUDMixin {
	@ModifyConstant(method = "onScroll", constant = @Constant(doubleValue = (double) (1 / 18F)))
	private static double onScroll(double minSpeed) {
		return CCG.config.misc.enableNegativeInfThrottle ? Float.NEGATIVE_INFINITY : minSpeed;
	}
}
