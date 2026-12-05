package io.github.forgestove.create_cyber_goggles.mixin.provider;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import io.github.forgestove.create_cyber_goggles.core.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.core.api.Self;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(SawBlockEntity.class)
public abstract class SawBlockEntityMixin implements ItemRenderable, Self<SawBlockEntity> {
	@Override
	public ItemStack ccg$getItemStack() {
		var thiz = self();
		var inventory = thiz.inventory;
		for (var i = 0; i < inventory.getSlots(); i++) {
			var stackInSlot = inventory.getStackInSlot(i);
			if (!stackInSlot.isEmpty()) return stackInSlot;
		}
		return null;
	}
}
