package io.github.forgestove.create_cyber_goggles.compat.jade;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorage;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.ContraptionHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.impl.BlockAccessorImpl;
import snownee.jade.impl.WailaCommonRegistration;
import snownee.jade.util.WailaExceptionHandler;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
public final class JadeContraptionServer {
	private static final double MAX_MATCH_DISTANCE_SQR = 4.0;
	private JadeContraptionServer() {}
	public static @Nullable Target find(ServerLevel level, BlockHitResult hit, BlockState state) {
		Vec3 location = hit.getLocation();
		Target best = null;
		double bestDist = MAX_MATCH_DISTANCE_SQR;
		for (WeakReference<AbstractContraptionEntity> ref : ContraptionHandler.loadedContraptions.get(level).values()) {
			AbstractContraptionEntity entity = ref.get();
			if (entity == null || !entity.isAliveOrStale()) continue;
			Contraption contraption = entity.getContraption();
			if (contraption == null) continue;
			BlockPos local = BlockPos.containing(entity.toLocalVector(location, 0F));
			Map<BlockPos, StructureBlockInfo> blocks = contraption.getBlocks();
			for (int dx = -2; dx <= 2; dx++)
				for (int dy = -2; dy <= 2; dy++)
					for (int dz = -2; dz <= 2; dz++) {
						BlockPos pos = local.offset(dx, dy, dz);
						StructureBlockInfo info = blocks.get(pos);
						if (info == null || !info.state().equals(state)) continue;
						double dist = entity.toGlobalVector(Vec3.atCenterOf(pos), 0F).distanceToSqr(location);
						if (dist >= bestDist) continue;
						bestDist = dist;
						best = new Target(entity, pos, state);
					}
		}
		return best;
	}
	public static void append(
		CompoundTag tag,
		BlockAccessor serverAccessor,
		Target target,
		List<IServerDataProvider<BlockAccessor>> requestedProviders
	) {
		Contraption contraption = target.entity().getContraption();
		if (contraption != null && serverAccessor.getLevel() instanceof ServerLevel serverLevel) {
			try {
				appendVirtualWorld(tag, serverAccessor, target, contraption, serverLevel, requestedProviders);
			} catch (Throwable e) {
				WailaExceptionHandler.handleErr(e, null, null);
			}
		}
		BlockPos worldPos = serverAccessor.getPosition();
		tag.putInt("x", worldPos.getX());
		tag.putInt("y", worldPos.getY());
		tag.putInt("z", worldPos.getZ());
		tag.putString("BlockId", BuiltInRegistries.BLOCK.getKey(target.state().getBlock()).toString());
	}
	private static void appendVirtualWorld(
		CompoundTag tag,
		BlockAccessor serverAccessor,
		Target target,
		Contraption contraption,
		ServerLevel serverLevel,
		List<IServerDataProvider<BlockAccessor>> requestedProviders
	) {
		var world = new ServerContraptionWorld(serverLevel, contraption);
		refreshStoredContents(world, contraption);
		BlockPos localPos = target.localPos();
		var localHit = new BlockHitResult(Vec3.atCenterOf(localPos), serverAccessor.getHitResult().getDirection(), localPos, false);
		BlockAccessor virtualAccessor = new BlockAccessorImpl.Builder()
			.level(world)
			.player(serverAccessor.getPlayer())
			.serverData(new CompoundTag())
			.serverConnected(serverAccessor.isServerConnected())
			.showDetails(serverAccessor.showDetails())
			.hit(localHit)
			.blockState(target.state())
			.blockEntity(() -> world.getBlockEntity(localPos))
			.fakeBlock(serverAccessor.getFakeBlock())
			.build();
		var providers = WailaCommonRegistration.instance()
			.getBlockNBTProviders(virtualAccessor.getBlock(), virtualAccessor.getBlockEntity());
		for (var provider : providers) {
			if (!requestedProviders.contains(provider)) continue;
			try {
				provider.appendServerData(virtualAccessor.getServerData(), virtualAccessor);
			} catch (Exception e) {
				WailaExceptionHandler.handleErr(e, provider, null);
			}
		}
		tag.merge(virtualAccessor.getServerData());
	}
	private static void refreshStoredContents(ServerContraptionWorld world, Contraption contraption) {
		var storage = contraption.getStorage();
		if (storage == null) return;
		var items = storage.getAllItemStorages();
		if (items != null) items.forEach((pos, mounted) -> applyItemStorage(world, pos, mounted));
		var fluids = storage.getFluids();
		if (fluids != null) fluids.storages.forEach((pos, mounted) -> applyFluidStorage(world, pos, mounted));
	}
	private static void applyItemStorage(ServerContraptionWorld world, BlockPos pos, MountedItemStorage mounted) {
		BlockEntity be = world.getBlockEntity(pos);
		if (be == null) return;
		try {
			if (be instanceof Container container) {
				copySlots(container.getContainerSize(), mounted.getSlots(), i -> mounted.getStackInSlot(i), (i, stack) -> container.setItem(i, stack));
				return;
			}
			if (be instanceof ItemVaultBlockEntity vault) {
				var inventory = vault.getInventoryOfBlock();
				copySlots(inventory.getSlots(), mounted.getSlots(), i -> mounted.getStackInSlot(i), inventory::setStackInSlot);
				return;
			}
			IItemHandler handler = world.getCapability(Capabilities.ItemHandler.BLOCK, pos, world.getBlockState(pos), be, null);
			if (handler instanceof IItemHandlerModifiable modifiable && handler.getSlots() == mounted.getSlots()) {
				copySlots(handler.getSlots(), mounted.getSlots(), i -> mounted.getStackInSlot(i), modifiable::setStackInSlot);
			}
		} catch (Throwable ignored) {}
	}
	private static void copySlots(int targetSize, int sourceSize, java.util.function.IntFunction<ItemStack> getter, java.util.function.BiConsumer<Integer, ItemStack> setter) {
		int size = Math.min(targetSize, sourceSize);
		for (int i = 0; i < size; i++) setter.accept(i, getter.apply(i).copy());
	}
	private static void applyFluidStorage(ServerContraptionWorld world, BlockPos pos, MountedFluidStorage mounted) {
		BlockEntity be = world.getBlockEntity(pos);
		if (be == null) return;
		try {
			IFluidHandler handler = world.getCapability(Capabilities.FluidHandler.BLOCK, pos, world.getBlockState(pos), be, null);
			if (handler == null) return;
			for (int i = 0; i < 32; i++) {
				FluidStack drained = handler.drain(Integer.MAX_VALUE, FluidAction.EXECUTE);
				if (drained.isEmpty()) break;
			}
			for (int i = 0; i < mounted.getTanks(); i++) {
				FluidStack fluid = mounted.getFluidInTank(i);
				if (fluid.isEmpty()) continue;
				handler.fill(fluid.copy(), FluidAction.EXECUTE);
			}
		} catch (Throwable ignored) {}
	}
	public record Target(AbstractContraptionEntity entity, BlockPos localPos, BlockState state) {}
}
