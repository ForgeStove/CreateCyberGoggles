package io.github.forgestove.create_cyber_goggles.mixin.goggles;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.DeployerTooltipBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.item.TooltipHelper;
import com.zurrtum.create.content.kinetics.deployer.DeployerBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.core.util.CCGLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
@Mixin(DeployerTooltipBehaviour.class)
public abstract class DeployerBlockEntityMixin extends KineticTooltipBehaviour<DeployerBlockEntity> {
	public DeployerBlockEntityMixin(DeployerBlockEntity be) {
		super(be);
	}
	@Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
	public void addToTooltip(List<Component> tooltip, boolean isPlayerSneaking, CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.goggles.enhancedInfo) return;
		var overflowItems = blockEntity.overflowItems;
		if (overflowItems.isEmpty()) {
			cir.setReturnValue(false);
			return;
		}
		super.addToTooltip(tooltip, isPlayerSneaking);
		TooltipHelper.addHint(tooltip, "hint.full_deployer");
		CCGLang.translate("tooltip.content").style(ChatFormatting.GRAY).forGoggles(tooltip);
		CCGLang.itemList(overflowItems, 9).forGoggles(tooltip.size(), tooltip);
		cir.setReturnValue(true);
	}
	@Inject(
		method = "addToGoggleTooltip",
		at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/kinetics/deployer/DeployerBlockEntity;calculateStressApplied()F"),
		cancellable = true
	)
	public void addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.goggles.enhancedInfo) return;
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		cir.setReturnValue(true);
	}
}
