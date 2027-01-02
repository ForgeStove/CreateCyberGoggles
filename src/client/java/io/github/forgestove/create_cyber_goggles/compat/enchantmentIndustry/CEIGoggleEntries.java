package io.github.forgestove.create_cyber_goggles.compat.enchantmentIndustry;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import plus.dragons.createenchantmentindustry.common.processing.enchanter.BlazeEnchanterBlockEntity;
import plus.dragons.createenchantmentindustry.common.processing.forger.BlazeForgerBlockEntity;

import java.util.List;
public class CEIGoggleEntries {
	public static void register() {
		GoggleTooltip.registerNative(BlazeEnchanterBlockEntity.class);
		GoggleTooltip.registerAfter(
			BlazeEnchanterBlockEntity.class,
			GoggleTooltip.NATIVE,
			Mods.ccg.rl("blaze_enchanter"),
			CEIGoggleEntries::enchanter
		);
		GoggleTooltip.registerNative(BlazeForgerBlockEntity.class);
		GoggleTooltip.registerAfter(
			BlazeForgerBlockEntity.class,
			GoggleTooltip.NATIVE,
			Mods.ccg.rl("blaze_forger"),
			CEIGoggleEntries::forger
		);
	}
	private static boolean enchanter(List<Component> tooltip, BlazeEnchanterBlockEntity be) {
		return leftTime(tooltip, ((ProcessingTimeTooltipData) be).ccg$getProcessingTime());
	}
	private static boolean forger(List<Component> tooltip, BlazeForgerBlockEntity be) {
		return leftTime(tooltip, ((ProcessingTimeTooltipData) be).ccg$getProcessingTime());
	}
	private static boolean leftTime(List<Component> tooltip, int processingTime) {
		if (!CCGClient.config.goggles.enhancedInfo || processingTime <= 0) return false;
		CCGLang.of()
			.translate("tooltip.leftTime", ChatFormatting.GRAY)
			.number(processingTime / 20, ChatFormatting.GOLD)
			.space()
			.seconds(ChatFormatting.GRAY)
			.forGoggles(tooltip);
		return true;
	}
}
