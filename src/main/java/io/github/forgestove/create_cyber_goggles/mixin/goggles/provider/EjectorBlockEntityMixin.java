package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;
import com.simibubi.create.content.logistics.depot.EntityLauncher;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.api.OutlineRenderable;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(value = EjectorBlockEntity.class, remap = false)
public abstract class EjectorBlockEntityMixin implements ItemRenderable, OutlineRenderable, Self<EjectorBlockEntity> {
	@Shadow DepotBehaviour depotBehaviour;
	@Override
	public ItemStack ccg$getItemStack() {
		return depotBehaviour.getHeldItemStack();
	}
	@Override
	public void ccg$render() {
		EjectorBlockEntity ebe = thiz();
		BlockPos targetPos = ebe.getTargetPosition();
		BlockPos blockPos = ebe.getBlockPos();
		ClientUtil.outliner.showAABB("EjectorTargetBox" + this, ClientUtil.getBounds(targetPos))
			.lineWidth(1 / 16F)
			.colored(CCG.config.outliner.outColor);
		int color = cannotLaunch() ? 0xFFFF7171 : 0xFF9EDE73;
		ClientUtil.outliner.showAABB("EjectorFromBox" + this, new AABB(0, 0, 0, 1, 0, 1).move(blockPos)).lineWidth(1 / 16F).colored(color);
		int xDiff = targetPos.getX() - blockPos.getX();
		int yDiff = targetPos.getY() - blockPos.getY();
		int zDiff = targetPos.getZ() - blockPos.getZ();
		var launcher = new EntityLauncher(Math.abs(xDiff + zDiff), yDiff);
		double totalFlyingTicks = launcher.getTotalFlyingTicks() + 3;
		int segments = (int) totalFlyingTicks / 3 + 1;
		double tickOffset = totalFlyingTicks / segments;
		var data = new DustParticleOptions(new Color(color).asVectorF(), 1);
		if (ClientUtil.mc.level == null) return;
		for (var i = 0; i < segments; i++) {
			double ticks = (AnimationTickHolder.getRenderTime() / 3) % tickOffset + i * tickOffset;
			Vec3 vec = launcher.getGlobalPos(ticks, getFacing().getOpposite(), blockPos);
			ClientUtil.mc.level.addParticle(data, vec.x, vec.y, vec.z, 0, 0, 0);
		}
	}
	@Shadow
	protected abstract boolean cannotLaunch();
	@Shadow
	protected abstract Direction getFacing();
}
