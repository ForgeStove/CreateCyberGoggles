package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.DeployerTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(DeployerBlockEntity.class)
public abstract class DeployerBlockEntityMixin implements ItemRenderable, DeployerTooltipData, Self<DeployerBlockEntity> {
	@Shadow protected ItemStack heldItem;
	@Override
	public ItemStack ccg$getItemStack() {
		if (!CCGClient.config.tooltip.deployer) return null;
		return heldItem;
	}
	@Override
	public ItemStack ccg$getHeldItem() {
		return heldItem;
	}
	@Override
	public boolean ccg$isUsing() {
		return thiz().getHandPose() != AllPartialModels.DEPLOYER_HAND_PUNCHING;
	}
}
