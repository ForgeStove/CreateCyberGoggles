package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(value = PackagerBlockEntity.class)
public abstract class PackagerBlockEntityMixin implements ItemRenderable, Self<PackagerBlockEntity> {
	@Override
	public ItemStack ccg$getItemStack() {
		return thiz().heldBox;
	}
}
