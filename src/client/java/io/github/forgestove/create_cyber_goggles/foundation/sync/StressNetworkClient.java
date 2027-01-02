package io.github.forgestove.create_cyber_goggles.foundation.sync;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.KineticBlockEntityAccessor;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.jspecify.annotations.Nullable;
@OnlyIn(Dist.CLIENT)
public class StressNetworkClient {
	private static @Nullable BlockPos lastPos;
	private static @Nullable Direction lastFace;
	private static @Nullable KineticBlockEntity lastTarget;
	public static void tick(Post ignoredEvent) {
		if (!isShowing()) {
			clearTarget();
			return;
		}
		BlockHitResult hit = ClientUtil.getBlockHitResult();
		ClientLevel level = ClientUtil.mc.level;
		if (hit == null || level == null || !(level.getBlockEntity(hit.getBlockPos()) instanceof KineticBlockEntity be)) {
			clearTarget();
			return;
		}
		BlockPos pos = hit.getBlockPos();
		Direction face = hit.getDirection();
		if (be == lastTarget && face == lastFace && pos.equals(lastPos)) return;
		ClientPacketListener connection = ClientUtil.mc.getConnection();
		if (connection == null || !connection.hasChannel(StressNetworkRequestPacket.TYPE)) return;
		lastPos = pos.immutable();
		lastFace = face;
		lastTarget = be;
		CatnipServices.NETWORK.sendToServer(new StressNetworkRequestPacket(lastPos, face));
	}
	private static boolean isShowing() {
		return CCGClient.config.goggles.enhancedInfo
			&& CCGKey.showStress.isDown()
			&& !ClientUtil.shouldSuppressInfo()
			&& ClientUtil.isInGame()
			&& ClientUtil.mc.player != null
			&& ClientUtil.mc.level != null;
	}
	private static void clearTarget() {
		lastPos = null;
		lastFace = null;
		lastTarget = null;
	}
	public static void handle(StressNetworkResponsePacket payload, Player player) {
		if (player instanceof LocalPlayer) apply(payload.pos(), payload.face(), payload.stress(), payload.capacity());
	}
	public static void apply(BlockPos pos, Direction face, float stress, float capacity) {
		ClientLevel level = ClientUtil.mc.level;
		if (level == null || !(level.getBlockEntity(pos) instanceof KineticBlockEntity be)) return;
		KineticBlockEntity shown = StressNetworkSync.resolveShown(be, face);
		var accessor = (KineticBlockEntityAccessor) shown;
		accessor.setStress(stress);
		accessor.setCapacity(capacity);
	}
}
