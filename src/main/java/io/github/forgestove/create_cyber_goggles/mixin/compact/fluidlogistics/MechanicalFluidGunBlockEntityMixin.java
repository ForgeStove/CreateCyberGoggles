package io.github.forgestove.create_cyber_goggles.mixin.compact.fluidlogistics;
import com.simibubi.create.AllSpecialTextures;
import com.yision.fluidlogistics.content.equipment.mechanicalFluidGun.MechanicalFluidGunBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.OutlineRenderable;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
@MixinCondition(require = Mods.fluidlogistics)
@Pseudo
@Mixin(MechanicalFluidGunBlockEntity.class)
public abstract class MechanicalFluidGunBlockEntityMixin implements OutlineRenderable, Self<MechanicalFluidGunBlockEntity> {
	@Override
	public void ccg$render() {
		MechanicalFluidGunBlockEntity thiz = thiz();
		Level level = thiz.getLevel();
		int color = CCG.config.outliner.outColor;
		Vec3 center = thiz().getBlockPos().getCenter();
		thiz.getTargets().forEach(target -> {
			BlockPos pos = target.absoluteFrom(thiz.gunPos());
			if (level == null) return;
			ClientUtil.outliner.showAABB("FluidGunIOBox" + pos, level.getBlockState(pos).getShape(level, pos).bounds().move(pos))
				.withFaceTextures(AllSpecialTextures.CHECKERED, AllSpecialTextures.HIGHLIGHT_CHECKERED)
				.lineWidth(1 / 16F)
				.colored(color);
			ClientUtil.outliner.showLine("FluidGunIOLine" + pos, center, pos.getCenter()).lineWidth(1 / 16F).colored(color);
		});
	}
}
