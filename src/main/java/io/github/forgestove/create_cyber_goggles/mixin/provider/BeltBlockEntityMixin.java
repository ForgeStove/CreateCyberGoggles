package io.github.forgestove.create_cyber_goggles.mixin.provider;
import com.zurrtum.create.content.kinetics.belt.BeltBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.core.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.core.api.Self;
import io.github.forgestove.create_cyber_goggles.core.util.Rate;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;
@Mixin(BeltBlockEntity.class)
public abstract class BeltBlockEntityMixin implements ItemRenderable, Rate, Self<BeltBlockEntity> {
	@Unique public final Deque<Integer> ccg$itemHistory = new ArrayDeque<>();
	@Unique public double ccg$rate;
	@Unique public int ccg$lastTotalItems;
	@Inject(method = "tick", at = @At("TAIL"))
	private void tick(CallbackInfo ci) {
		var bbe = thiz();
		var level = bbe.getLevel();
		if (level == null || !level.isClientSide()) return;
		if (bbe.index != 0) return;
		int currentTotalItems;
		var inventory = bbe.getInventory();
		if (inventory == null) return;
		currentTotalItems = inventory.getTransportedItems().stream().mapToInt(tis -> tis.stack.getCount()).sum();
		var itemsPassed = Math.max(0, ccg$lastTotalItems - currentTotalItems);
		ccg$lastTotalItems = currentTotalItems;
		ccg$itemHistory.addLast(itemsPassed);
		if (ccg$itemHistory.size() > 60) ccg$itemHistory.pollFirst();
		ccg$rate = (ccg$rate + ccg$itemHistory.stream().mapToInt(Integer::intValue).average().orElse(0) * 20) / 2;
	}
	@Override
	public double ccg$getRate() {
		var controllerBE = thiz().getControllerBE();
		if (controllerBE == null) return 0;
		if (!CCG.config.goggles.enhancedInfo || thiz().getSpeed() == 0) return 0;
		return ((BeltBlockEntityMixin) (Object) controllerBE).ccg$rate;
	}
	@Override
	public ItemStack ccg$getItemStack() {
		var inventory = thiz().getInventory();
		if (inventory == null) return null;
		var stackAtOffset = inventory.getStackAtOffset(thiz().index);
		return stackAtOffset == null ? null : stackAtOffset.stack;
	}
}
