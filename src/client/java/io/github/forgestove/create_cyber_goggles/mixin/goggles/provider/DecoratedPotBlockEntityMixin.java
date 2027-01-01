package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(DecoratedPotBlockEntity.class)
public abstract class DecoratedPotBlockEntityMixin implements ItemRenderable {
	@Shadow private ItemStack item;
	@Override
	public ItemStack ccg$getItemStack() {
		return item;
	}
}
