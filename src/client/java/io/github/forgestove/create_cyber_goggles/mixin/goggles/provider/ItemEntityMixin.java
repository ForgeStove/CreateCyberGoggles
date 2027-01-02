package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin implements ItemRenderable, Self<ItemEntity> {
	@Override
	public ItemStack ccg$getItemStack() {
		if (!CCGClient.config.tooltip.itemEntity) return null;
		return thiz().getItem();
	}
}
