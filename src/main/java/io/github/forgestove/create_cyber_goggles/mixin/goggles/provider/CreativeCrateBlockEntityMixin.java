package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.content.logistics.crate.CreativeCrateBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(value = CreativeCrateBlockEntity.class, remap = false)
public abstract class CreativeCrateBlockEntityMixin implements ItemRenderable {
	@Shadow FilteringBehaviour filtering;
	@Override
	public ItemStack ccg$getItemStack() {
		return filtering.getFilter();
	}
}
