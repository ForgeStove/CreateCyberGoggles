package io.github.forgestove.create_cyber_goggles.compat.jade;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import net.createmod.catnip.levelWrappers.WrappedLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;
public final class ServerContraptionWorld extends WrappedLevel {
	private final ServerLevel serverLevel;
	private final Contraption contraption;
	private final Map<BlockPos, BlockEntity> blockEntities = new HashMap<>();
	public ServerContraptionWorld(ServerLevel level, Contraption contraption) {
		super(level);
		serverLevel = level;
		this.contraption = contraption;
	}
	@Override
	public @NonNull BlockState getBlockState(@Nullable BlockPos pos) {
		if (pos == null) return Blocks.AIR.defaultBlockState();
		var info = contraption.getBlocks().get(pos);
		return info != null ? info.state() : Blocks.AIR.defaultBlockState();
	}
	@Override
	public @Nullable BlockEntity getBlockEntity(@NotNull BlockPos pos) {
		if (blockEntities.containsKey(pos)) return blockEntities.get(pos);
		BlockEntity be = createBlockEntity(pos);
		blockEntities.put(pos, be);
		return be;
	}
	@Override
	public boolean setBlock(@NotNull BlockPos pos, @NotNull BlockState newState, int flags) {
		return false;
	}
	@Override
	public void sendBlockUpdated(@NotNull BlockPos pos, @NotNull BlockState oldState, @NotNull BlockState newState, int flags) {}
	private @Nullable BlockEntity createBlockEntity(BlockPos pos) {
		var info = contraption.getBlocks().get(pos);
		if (info == null || !info.state().hasBlockEntity()) return null;
		BlockEntity be = null;
		try {
			CompoundTag nbt = info.nbt() == null ? null : info.nbt().copy();
			if (nbt != null && info.state().getBlock() instanceof BeltBlock && nbt.contains("Controller", Tag.TAG_COMPOUND))
				NbtUtils.readBlockPos(nbt, "Controller")
					.ifPresent(controller -> nbt.put("Controller", NbtUtils.writeBlockPos(controller.subtract(contraption.anchor))));
			if (nbt != null) be = BlockEntity.loadStatic(pos, info.state(), nbt, registryAccess());
			if (be == null && info.state().getBlock() instanceof EntityBlock entityBlock)
				be = entityBlock.newBlockEntity(pos, info.state());
			if (be != null) {
				be.setLevel(this);
				be.clearRemoved();
			}
			return be;
		} catch (Throwable ignored) {
			return null;
		}
	}
	@Override
	public @NotNull MinecraftServer getServer() {
		return serverLevel.getServer();
	}
	@Override
	public boolean isLoaded(@NotNull BlockPos pos) {
		return true;
	}
	@Override
	public void blockEntityChanged(@NotNull BlockPos pos) {}
}
