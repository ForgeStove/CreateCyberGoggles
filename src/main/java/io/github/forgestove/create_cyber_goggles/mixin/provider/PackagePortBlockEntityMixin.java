package io.github.forgestove.create_cyber_goggles.mixin.provider;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import io.github.forgestove.create_cyber_goggles.core.api.OutlineRenderable;
import io.github.forgestove.create_cyber_goggles.core.api.Self;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.outliner;
@Mixin(PackagePortBlockEntity.class)
public abstract class PackagePortBlockEntityMixin implements OutlineRenderable, Self<PackagePortBlockEntity> {
	@Override
	public void ccg$render() {
		var ppbe = self();
		var target = ppbe.target;
		if (target == null) return;
		var pos = ppbe.getBlockPos();
		var source = Vec3.atBottomCenterOf(pos);
		var exactTarget = target.getExactTargetLocation(ppbe, ppbe.getLevel(), pos);
		if (exactTarget == Vec3.ZERO) return;
		var color = 0x9EDE73;
		outliner.showLine("PackagePortConnection" + this, source, exactTarget).lineWidth(1 / 8f).colored(color);
		outliner.showAABB("ChainPointSelected" + this, new AABB(exactTarget, exactTarget))
			.colored(color)
			.lineWidth(1 / 5f)
			.disableLineNormals();
	}
}
