package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.ParametersAreNonnullByDefault;
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ContraptionOutlineState extends BlockState {
	private final VoxelShape shape;
	public ContraptionOutlineState(BlockState delegate, VoxelShape shape) {
		super(delegate.getBlock(), new Reference2ObjectArrayMap<>(delegate.getValues()), MapCodec.unit(delegate));
		this.shape = shape;
	}
	@Override
	public VoxelShape getShape(BlockGetter level, BlockPos pos) {
		return shape;
	}
	@Override
	public VoxelShape getShape(BlockGetter level, BlockPos pos, CollisionContext context) {
		return shape;
	}
}
