package io.github.forgestove.create_cyber_goggles.mixin.compact.simulated;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllTags.AllItemTags;
import dev.simulated_team.simulated.content.blocks.rope.strand.client.ZiplineClientManager;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo
@Mixin(ZiplineClientManager.class)
public abstract class ZiplineClientManagerMixin {
	@WrapOperation(
		method = "*",
		at = @At(value = "INVOKE", target = "Lcom/simibubi/create/AllTags$AllItemTags;matches(Lnet/minecraft/world/item/ItemStack;)Z")
	)
	private static boolean ridingTick(AllItemTags instance, ItemStack stack, Operation<Boolean> original) {
		if (AllItemTags.CHAIN_RIDEABLE.equals(instance) && CCGClient.config.aeronautics.alwaysAllowRidingRope) return true;
		return original.call(instance, stack);
	}
}
