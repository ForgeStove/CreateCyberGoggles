package io.github.forgestove.create_cyber_goggles.mixin.misc.config;
import io.github.forgestove.create_cyber_goggles.foundation.util.CatnipConfigLocalization;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.EntryAccessor;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.LabeledEntryAccessor;
import io.github.forgestove.flexconfig.api.ConfigTranslationKeys;
import net.createmod.catnip.config.ui.ConfigScreen;
import net.createmod.catnip.config.ui.entries.ValueEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value = ValueEntry.class, remap = false)
public abstract class ValueEntryMixin {
	@Shadow protected ConfigValue<?> value;
	@Inject(method = "<init>", at = @At("TAIL"))
	private void localize(CallbackInfo ci) {
		var modId = ConfigScreen.modID;
		if (modId == null) return;
		var path = value.getPath();
		var key = CatnipConfigLocalization.optionKey(modId, path);
		if (key == null) return;
		var labeled = (LabeledEntryAccessor) this;
		var tooltip = labeled.getLabelTooltip();
		var header = tooltip.isEmpty() ? Component.empty() : tooltip.get(0);
		if (I18n.exists(key)) {
			var text = I18n.get(key);
			labeled.getLabel().withText(text);
			header = Component.literal(text).withStyle(ChatFormatting.WHITE);
			if (!tooltip.isEmpty()) tooltip.set(0, header);
		}
		var tooltipKey = ConfigTranslationKeys.tooltip(key);
		if (I18n.exists(tooltipKey)) {
			var text = I18n.get(tooltipKey);
			if (!text.isBlank())
				CatnipConfigLocalization.applyTooltip(tooltip, header, text, modId, path, ((EntryAccessor) this).getAnnotations());
		}
		var unitKey = ConfigTranslationKeys.unit(key);
		if (I18n.exists(unitKey)) labeled.setUnit(I18n.get(unitKey));
	}
}
