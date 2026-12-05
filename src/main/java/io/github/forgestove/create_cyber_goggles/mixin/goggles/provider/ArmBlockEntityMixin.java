package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.api.OutlineRenderable;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
@Mixin(value = ArmBlockEntity.class, remap = false)
public abstract class ArmBlockEntityMixin implements ItemRenderable, OutlineRenderable, Self<ArmBlockEntity> {
	@Shadow ItemStack heldItem;
	@Shadow List<ArmInteractionPoint> inputs;
	@Shadow List<ArmInteractionPoint> outputs;
	@Override
	public ItemStack ccg$getItemStack() {
		return heldItem;
	}
	@Override
	public void ccg$render() {
		Vec3 center = thiz().getBlockPos().getCenter();
		List.of(inputs, outputs).forEach(points -> {
			for (ArmInteractionPoint point : points) {
				if (!point.isValid()) continue;
				Level level = point.getLevel();
				BlockPos pos = point.getPos();
				int color = point.getMode().getColor();
				ClientUtil.outliner.showAABB("ArmIOBox" + point, level.getBlockState(pos).getShape(level, pos).bounds().move(pos))
					.withFaceTextures(AllSpecialTextures.CHECKERED, AllSpecialTextures.HIGHLIGHT_CHECKERED)
					.lineWidth(1 / 16F)
					.colored(color);
				ClientUtil.outliner.showLine("ArmIOLine" + point, center, point.getPos().getCenter()).lineWidth(1 / 16F).colored(color);
			}
		});
	}
}
