package io.github.forgestove.create_cyber_goggles.mixin.misc.patches;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.simibubi.create.content.logistics.filter.AbstractFilterScreen;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.FilterPreview;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(AbstractFilterScreen.class)
public abstract class AbstractFilterScreenMixin implements Self<AbstractFilterScreen<?>> {
	@WrapWithCondition(
		method = "containerTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;closeContainer()V")
	)
	public boolean containerTick(Player instance) {
		return !CCGClient.config.misc.preventAutoCloseFilter && thiz().getMenu().containerId != FilterPreview.previewId;
	}
}
