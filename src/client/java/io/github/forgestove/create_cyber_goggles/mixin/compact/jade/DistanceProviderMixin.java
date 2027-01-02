package io.github.forgestove.create_cyber_goggles.mixin.compact.jade;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.contraption.ContraptionHitResult;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.addon.core.DistanceProvider;
import snownee.jade.api.Accessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;
@Pseudo
@Mixin(DistanceProvider.class)
public abstract class DistanceProviderMixin {
	@Inject(method = "append", at = @At("HEAD"), cancellable = true)
	private static void contraptionCoordinates(
		ITooltip tooltip,
		Accessor<?> accessor,
		BlockPos pos,
		IPluginConfig config,
		CallbackInfo ci
	) {
		if (!CCGClient.config.contraption.jadeContraptionCoordinates) return;
		if (!(accessor.getHitResult() instanceof ContraptionHitResult hit)) return;
		float partialTick = ClientUtil.mc.getTimer().getGameTimeDeltaPartialTick(true);
		BlockPos worldPos = BlockPos.containing(hit.getEntity().toGlobalVector(Vec3.atCenterOf(hit.getLocalPos()), partialTick));
		boolean distance = config.get(JadeIds.CORE_DISTANCE);
		String distanceVal = distance ? DistanceProvider.distance(accessor) : null;
		String distanceMsg = distance ? I18n.get("narration.jade.distance", distanceVal) : null;
		if (config.get(JadeIds.CORE_COORDINATES)) {
			if (config.get(JadeIds.CORE_REL_COORDINATES) && Screen.hasControlDown())
				worldPos = worldPos.subtract(BlockPos.containing(accessor.getPlayer().getEyePosition()));
			DistanceProvider.xyz(tooltip, worldPos);
			if (distance) tooltip.append(IElementHelper.get()
				.text(Component.translatable("jade.distance1", distanceVal))
				.message(distanceMsg));
		} else if (distance) tooltip.add(IElementHelper.get()
			.text(Component.translatable("jade.distance2", distanceVal))
			.message(distanceMsg));
		ci.cancel();
	}
}
