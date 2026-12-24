package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
public class ContraptionHitResult extends BlockHitResult {
	private final AbstractContraptionEntity entity;
	private final BlockPos localPos;
	public ContraptionHitResult(AbstractContraptionEntity entity, BlockPos localPos, Vec3 location, Direction direction) {
		super(location, direction, BlockPos.containing(location), false);
		this.entity = entity;
		this.localPos = localPos;
	}
	public AbstractContraptionEntity getEntity() {
		return entity;
	}
	public BlockPos getLocalPos() {
		return localPos;
	}
	public BlockState getLocalState() {
		Contraption contraption = entity.getContraption();
		if (contraption == null) return null;
		var info = contraption.getBlocks().get(localPos);
		return info == null ? null : info.state();
	}
}
