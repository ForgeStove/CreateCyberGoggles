package io.github.forgestove.create_cyber_goggles.mixin.compact.jade;
import io.github.forgestove.create_cyber_goggles.compat.jade.JadeContraptionServer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.impl.BlockAccessorImpl;
import snownee.jade.impl.WailaCommonRegistration;
import snownee.jade.network.RequestBlockPacket;
import snownee.jade.network.ServerPayloadContext;
import snownee.jade.util.CommonProxy;
import snownee.jade.util.WailaExceptionHandler;

import java.util.List;
import java.util.function.Consumer;
@Pseudo
@Mixin(BlockAccessorImpl.class)
public abstract class BlockAccessorImplMixin {
	@Inject(method = "handleRequest", at = @At("HEAD"), cancellable = true)
	private static void handleContraptionRequest(
		RequestBlockPacket packet,
		ServerPayloadContext context,
		Consumer<CompoundTag> responseSender,
		CallbackInfo ci
	) {
		ci.cancel();
		ServerPlayer player = context.player();
		context.execute(() -> {
			BlockAccessor accessor = packet.data().unpack(player);
			if (accessor == null) return;
			BlockPos pos = accessor.getPosition();
			ServerLevel level = player.serverLevel();
			if (pos.distSqr(player.blockPosition()) > Mth.square(player.blockInteractionRange() + 21.0D) || !level.isLoaded(pos)) return;
			CompoundTag tag = accessor.getServerData();
			var target = level.getBlockState(pos).equals(accessor.getBlockState())
				? null
				: JadeContraptionServer.find(level, accessor.getHitResult(), accessor.getBlockState());
			if (target != null) JadeContraptionServer.append(tag, accessor, target, packet.dataProviders());
			else {
				List<IServerDataProvider<BlockAccessor>> providers = WailaCommonRegistration.instance()
					.getBlockNBTProviders(accessor.getBlock(), accessor.getBlockEntity());
				for (var provider : providers) {
					if (!packet.dataProviders().contains(provider)) continue;
					try {
						provider.appendServerData(tag, accessor);
					} catch (Exception e) {
						WailaExceptionHandler.handleErr(e, provider, null);
					}
				}
				tag.putInt("x", pos.getX());
				tag.putInt("y", pos.getY());
				tag.putInt("z", pos.getZ());
				tag.putString("BlockId", CommonProxy.getId(accessor.getBlock()).toString());
			}
			responseSender.accept(tag);
		});
	}
}
