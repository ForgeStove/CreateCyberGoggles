package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.TableClothUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Index;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
@Mixin(BrassTunnelBlockEntity.class)
public abstract class BrassTunnelBlockEntityMixin implements IHaveGoggleInformation, ItemRenderable, Index, Self<BrassTunnelBlockEntity> {
	@Unique public int ccg$index;
	@Override
	public ItemStack ccg$getItemStack() {
		if (!CCG.config.tooltip.brassTunnel) return null;
		List<ItemStack> stacks = thiz().grabAllStacksOfGroup(true);
		if (stacks == null || stacks.isEmpty()) return null;
		return stacks.get(TableClothUtil.getIndex(stacks.size(), this));
	}
	@Override
	public int ccg$getIndex() {
		return ccg$index;
	}
	@Override
	public void ccg$setIndex(int index) {
		ccg$index = index;
	}
	@Inject(method = "addToGoggleTooltip", at = @At("HEAD"), cancellable = true)
	public void addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, CallbackInfoReturnable<Boolean> cir) {
		if (!CCG.config.tooltip.brassTunnel) return;
		cir.setReturnValue(GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, null));
	}
}
