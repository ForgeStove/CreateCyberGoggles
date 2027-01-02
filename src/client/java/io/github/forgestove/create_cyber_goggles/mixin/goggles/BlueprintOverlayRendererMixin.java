package io.github.forgestove.create_cyber_goggles.mixin.goggles;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.content.goggles.TableClothUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
@Mixin(BlueprintOverlayRenderer.class)
public abstract class BlueprintOverlayRendererMixin {
	@Shadow static List<ItemStack> results;
	@Inject(method = "renderOverlay", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z", ordinal = 1), cancellable = true)
	private static void renderOverlay(
		GuiGraphics gui,
		DeltaTracker deltaTracker,
		CallbackInfo ci,
		@Local(name = "x") int x,
		@Local(name = "y") int y
	) {
		if (!CCGClient.config.goggles.betterStoreInfo) return;
		ci.cancel();
		TableClothUtil.clothStoreOverlay(gui, x, y, results);
		RenderSystem.disableBlend();
	}
	@Inject(
		method = "renderOverlay", at = @At(
		value = "FIELD",
		target = "Lcom/simibubi/create/content/equipment/blueprint/BlueprintOverlayRenderer;active:Z",
		opcode = Opcodes.GETSTATIC
	)
	)
	private static void resetTCBE(GuiGraphics gui, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (!CCGClient.config.goggles.betterStoreInfo) return;
		TableClothUtil.tableOverlay(gui);
	}
}
