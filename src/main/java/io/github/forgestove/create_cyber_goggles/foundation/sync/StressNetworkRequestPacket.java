package io.github.forgestove.create_cyber_goggles.foundation.sync;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;
public record StressNetworkRequestPacket(BlockPos pos, Direction face) implements CustomPacketPayload {
	public static final Type<StressNetworkRequestPacket> TYPE = new Type<>(Mods.ccg.rl("stress_network_request"));
	public static final StreamCodec<RegistryFriendlyByteBuf, StressNetworkRequestPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		StressNetworkRequestPacket::pos,
		Direction.STREAM_CODEC,
		StressNetworkRequestPacket::face,
		StressNetworkRequestPacket::new
	);
	@Override
	public @NotNull Type<StressNetworkRequestPacket> type() {
		return TYPE;
	}
}
