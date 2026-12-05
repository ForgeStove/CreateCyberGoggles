package io.github.forgestove.create_cyber_goggles.core.event;
import com.simibubi.create.content.kinetics.base.IRotate.SpeedLevel;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticleData;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.mixin.accessor.RotationPropagatorAccessor;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import org.jetbrains.annotations.NotNull;

import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.getBlockEntity;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.isInGUI;
import static io.github.forgestove.create_cyber_goggles.core.util.CCGUtil.mc;
public class KineticParticle {
	public static void tick(ClientTickEvent ignoredEvent) {
		if (!CCG.config.goggles.enableKineticEffect || mc.level == null || isInGUI()) return;
		var kbe = getBlockEntity(KineticBlockEntity.class);
		if (kbe == null) return;
		var kbeSpeed = kbe.getSpeed();
		if (kbeSpeed == 0) return;
		var state = kbe.getBlockState();
		if (!(state.getBlock() instanceof KineticBlock kb)) return;
		var center = VecHelper.getCenterOf(kbe.getBlockPos());
		var speedLevel = SpeedLevel.of(kbeSpeed);
		var particleSpeed = Math.max(10, speedLevel.getParticleSpeed()) * Math.signum(kbeSpeed);
		if (renderShaftParticles(kbe, kb, state, center, speedLevel.getColor(), particleSpeed)) return;
		if (kb instanceof BeltBlock) return;
		renderDefaultParticles(kb, state, center, speedLevel.getColor(), particleSpeed);
	}
	private static boolean renderShaftParticles(
		KineticBlockEntity kbe,
		KineticBlock kb,
		BlockState state,
		Vec3 center,
		int color,
		float particleSpeed
	) {
		var hasRendered = false;
		for (var direction : Direction.values()) {
			if (!kb.hasShaftTowards(mc.level, kbe.getBlockPos(), state, direction)) continue;
			var axis = direction.getAxis();
			var directionSpeed = particleSpeed * RotationPropagatorAccessor.getAxisModifier(kbe, direction);
			var offset = direction.getAxisDirection().getStep() / 2D;
			var axisVec = new Vec3(axis == Axis.X ? offset : 0, axis == Axis.Y ? offset : 0, axis == Axis.Z ? offset : 0);
			var pos = center.add(axisVec);
			var initial = Mth.clamp(kb.getParticleInitialRadius() / 2, 0.2F, 0.3F);
			var target = Mth.clamp(kb.getParticleTargetRadius() / 2, 0.4F, 0.5F);
			var particleData = new RotationIndicatorParticleData(color, directionSpeed, initial, target, 10, axis.name().charAt(0));
			spawnParticles(particleData, pos);
			hasRendered = true;
		}
		if (kb instanceof EncasedCogwheelBlock) return false;
		//noinspection ConstantValue
		return hasRendered;
	}
	private static void renderDefaultParticles(@NotNull KineticBlock kb, BlockState state, Vec3 center, int color, float particleSpeed) {
		var initial = kb.getParticleInitialRadius();
		var target = kb.getParticleTargetRadius();
		var axisChar = kb.getRotationAxis(state).name().charAt(0);
		var particleData = new RotationIndicatorParticleData(color, particleSpeed, initial, target, 10, axisChar);
		spawnParticles(particleData, center);
	}
	private static void spawnParticles(RotationIndicatorParticleData particleData, Vec3 pos) {
		if (mc.level == null) return;
		for (var i = 0; i < 3; i++) mc.level.addParticle(particleData, pos.x, pos.y, pos.z, 0, 0, 0);
	}
}
