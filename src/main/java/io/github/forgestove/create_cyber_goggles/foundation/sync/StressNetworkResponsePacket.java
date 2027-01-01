package io.github.forgestove.create_cyber_goggles.foundation.sync;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;
public record StressNetworkResponsePacket(
	BlockPos pos, Direction face, float stress, float capacity
) implements CustomPacketPayload {
	public static final Type<StressNetworkResponsePacket> TYPE = new Type<>(Mods.ccg.rl("stress_network_response"));
	public static final StreamCodec<RegistryFriendlyByteBuf, StressNetworkResponsePacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		StressNetworkResponsePacket::pos,
		Direction.STREAM_CODEC,
		StressNetworkResponsePacket::face,
		ByteBufCodecs.FLOAT,
		StressNetworkResponsePacket::stress,
		ByteBufCodecs.FLOAT,
		StressNetworkResponsePacket::capacity,
		StressNetworkResponsePacket::new
	);
	@Override
	public @NotNull Type<StressNetworkResponsePacket> type() {
		return TYPE;
	}
}
