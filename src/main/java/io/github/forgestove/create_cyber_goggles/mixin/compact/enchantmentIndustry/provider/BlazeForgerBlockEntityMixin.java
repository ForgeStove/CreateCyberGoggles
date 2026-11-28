package io.github.forgestove.create_cyber_goggles.mixin.compact.enchantmentIndustry.provider;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createenchantmentindustry.common.processing.forger.BlazeForgerBlockEntity;

import java.util.List;
@Pseudo
@Mixin(BlazeForgerBlockEntity.class)
public abstract class BlazeForgerBlockEntityMixin {
	@Shadow protected int processingTime;
	@Inject(method = "addToGoggleTooltip", at = @At("RETURN"))
	private void ccg$addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.goggles.enhancedInfo || processingTime <= 0) return;
		CCGLang.of()
			.translate("tooltip.leftTime", ChatFormatting.GRAY)
			.number(processingTime / 20, ChatFormatting.GOLD)
			.space()
			.seconds(ChatFormatting.GRAY)
			.forGoggles(tooltip);
	}
}
