package io.github.forgestove.create_cyber_goggles.mixin.misc.config;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import io.github.forgestove.create_cyber_goggles.foundation.util.CatnipConfigLocalization;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.LabeledEntryAccessor;
import io.github.forgestove.flexconfig.api.ConfigTranslationKeys;
import net.createmod.catnip.config.ui.ConfigScreen;
import net.createmod.catnip.config.ui.SubMenuConfigScreen;
import net.createmod.catnip.config.ui.entries.SubMenuEntry;
import net.minecraft.client.resources.language.I18n;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value = SubMenuEntry.class, remap = false)
public abstract class SubMenuEntryMixin {
	@Inject(method = "<init>", at = @At("RETURN"))
	private void localize(SubMenuConfigScreen parent, String label, ForgeConfigSpec spec, UnmodifiableConfig group, CallbackInfo ci) {
		var modId = ConfigScreen.modID;
		if (modId == null) return;
		var path = CatnipConfigLocalization.findGroupPath(spec, group);
		if (path == null || path.isEmpty()) return;
		var key = ConfigTranslationKeys.category(modId, path);
		if (!I18n.exists(key)) return;
		((LabeledEntryAccessor) this).getLabel().withText(I18n.get(key));
	}
}
