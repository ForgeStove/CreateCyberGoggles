package io.github.forgestove.create_cyber_goggles.foundation.sync;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import io.github.forgestove.create_cyber_goggles.compat.simulated.ExtraKineticsHelper;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.KineticBlockEntityAccessor;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
public class StressNetworkSync {
	private static final String NETWORK_VERSION = "1";
	private static final Map<ServerPlayer, Subscription> SUBSCRIPTIONS = new WeakHashMap<>();
	private static volatile BiConsumer<StressNetworkResponsePacket, Player> clientHandler = (payload, player) -> {};
	public static void setClientHandler(BiConsumer<StressNetworkResponsePacket, Player> handler) {
		clientHandler = handler;
	}
	public static void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(NETWORK_VERSION).optional();
		registrar.playToServer(
			StressNetworkRequestPacket.TYPE,
			StressNetworkRequestPacket.STREAM_CODEC,
			(payload, context) -> handleRequest((ServerPlayer) context.player(), payload.pos(), payload.face())
		);
		registrar.playToClient(
			StressNetworkResponsePacket.TYPE,
			StressNetworkResponsePacket.STREAM_CODEC,
			(payload, context) -> clientHandler.accept(payload, context.player())
		);
	}
	public static void handleRequest(ServerPlayer player, BlockPos pos, Direction face) {
		if (player == null) return;
		Level level = player.level();
		if (!level.isLoaded(pos)) return;
		if (!(level.getBlockEntity(pos) instanceof KineticBlockEntity be)) return;
		KineticBlockEntity shown = resolveShown(be, face);
		SUBSCRIPTIONS.put(player, new Subscription(pos, face, shown));
		send(player, pos, face, shown);
	}
	public static void onStressChanged(KineticBlockEntity be) {
		if (!(be.getLevel() instanceof ServerLevel) || SUBSCRIPTIONS.isEmpty()) return;
		for (var iterator = SUBSCRIPTIONS.entrySet().iterator(); iterator.hasNext(); ) {
			var entry = iterator.next();
			ServerPlayer player = entry.getKey();
			if (player == null || player.isRemoved()) {
				iterator.remove();
				continue;
			}
			Subscription subscription = entry.getValue();
			if (subscription.target() != be || player.level() != be.getLevel()) continue;
			send(player, subscription.pos(), subscription.face(), be);
		}
	}
	public static void onPlayerLogout(PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) SUBSCRIPTIONS.remove(player);
	}
	private static void send(ServerPlayer player, BlockPos pos, Direction face, KineticBlockEntity shown) {
		var accessor = (KineticBlockEntityAccessor) shown;
		CatnipServices.NETWORK.sendToClient(
			player,
			new StressNetworkResponsePacket(pos, face, accessor.getStress(), accessor.getCapacity())
		);
	}
	public static KineticBlockEntity resolveShown(KineticBlockEntity be, Direction face) {
		if (!Mods.simulated.isLoaded()) return be;
		KineticBlockEntity extra = ExtraKineticsHelper.forFace(be, face);
		return extra == null ? be : extra;
	}
	private record Subscription(BlockPos pos, Direction face, KineticBlockEntity target) {}
}
