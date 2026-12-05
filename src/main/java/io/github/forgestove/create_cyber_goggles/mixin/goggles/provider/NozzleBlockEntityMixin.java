package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.fan.NozzleBlockEntity;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.api.OutlineRenderable;
import io.github.forgestove.create_cyber_goggles.content.goggles.Outliner;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.data.NozzleTooltipData;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
@Mixin(value = NozzleBlockEntity.class, remap = false)
public abstract class NozzleBlockEntityMixin
	implements IHaveGoggleInformation, OutlineRenderable, NozzleTooltipData, Self<NozzleBlockEntity> {
	@Shadow private boolean pushing;
	@Shadow private float range;
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, null);
	}
	@Override
	public boolean ccg$getPushing() {
		return pushing;
	}
	@Override
	public float ccg$getRange() {
		return range;
	}
	@Override
	public void ccg$render() {
		Vec3 center = thiz().getBlockPos().getCenter();
		int color = Outliner.getColor(pushing);
		float range = this.range / 2F;
		ClientUtil.outliner.chaseAABB("NozzleAirBox" + this, new AABB(center, center).inflate(range))
			.withFaceTextures(AllSpecialTextures.CHECKERED, AllSpecialTextures.HIGHLIGHT_CHECKERED)
			.lineWidth(1 / 16F)
			.colored(color);
		int numberOfFlowBoxes = Outliner.getNumberOfFlowBoxes(this.range);
		long now = System.currentTimeMillis();
		for (var i = 0; i < numberOfFlowBoxes; i++) {
			double offsetScale = Outliner.getOffsetScale(now, i, numberOfFlowBoxes);
			String id = "NozzleAirFlowBox%s_%d_%d".formatted(this, i, Outliner.getCycleIndex(now, i, numberOfFlowBoxes));
			double radius = (pushing ? offsetScale : 1 - offsetScale) * range;
			AABB flowBound = new AABB(center, center).inflate(radius);
			ClientUtil.outliner.chaseAABB(id, flowBound)
				.withFaceTextures(AllSpecialTextures.CHECKERED, AllSpecialTextures.HIGHLIGHT_CHECKERED)
				.lineWidth(1 / 16F)
				.colored(color);
		}
	}
}
