package io.github.forgestove.create_cyber_goggles.mixin.misc.contraption;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.simibubi.create.content.contraptions.ContraptionCollider;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(value = ContraptionCollider.class, remap = false)
public abstract class ContraptionColliderMixin {
	@WrapWithCondition(
		method = "handleDamageFromTrain", at = @At(
		value = "INVOKE", target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V"
	)
	)
	private static boolean removeTrainDamage(SimpleChannel channel, Object packet) {
		return !CCG.config.misc.removeTrainDamage;
	}
}
