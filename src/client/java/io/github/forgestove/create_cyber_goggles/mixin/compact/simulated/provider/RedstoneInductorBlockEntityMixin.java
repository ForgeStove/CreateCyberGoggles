package io.github.forgestove.create_cyber_goggles.mixin.compact.simulated.provider;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_inductor.RedstoneInductorBlock;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_inductor.RedstoneInductorBlockEntity;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
@Pseudo
@Mixin(RedstoneInductorBlockEntity.class)
public abstract class RedstoneInductorBlockEntityMixin extends SmartBlockEntity
	implements IHaveGoggleInformation, Self<RedstoneInductorBlockEntity> {
	@Shadow protected ScrollValueBehaviour inputDelay;
	@Shadow int delayTicks;
	@Shadow int outputSignal;
	public RedstoneInductorBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	@Inject(method = "tick", at = @At("TAIL"))
	private void tickClient(CallbackInfo ci) {
		if (level == null || !level.isClientSide) return;
		int delay = inputDelay.getValue();
		boolean powered = getBlockState().getValue(RedstoneInductorBlock.POWERED);
		if (outputSignal == 0 && !powered) delayTicks = 0;
		if (delay > 0 && delayTicks >= delay) delayTicks = 0;
		else if (delay == 0 && delayTicks > 2) delayTicks = 0;
		delayTicks++;
	}
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		if (!CCGClient.config.goggles.enhancedInfo) return false;
		CCGLang.of().add(getBlockState().getBlock().getName()).forGoggles(tooltip);
		int delay = inputDelay.getValue();
		boolean inverted = getBlockState().getValue(RedstoneInductorBlock.INVERTED);
		if (delay > 0) CCGLang.of()
			.translate("tooltip.redstoneInductor.progress", ChatFormatting.GRAY)
			.fraction(delayTicks, delay)
			.forGoggles(tooltip);
		else CCGLang.of()
			.translate("tooltip.redstoneInductor.mode", ChatFormatting.GRAY)
			.add(inverted
				? Component.translatable("block.simulated.redstone_inductor.invert")
				: Component.translatable("block.simulated.redstone_inductor.copy"))
			.forGoggles(tooltip);
		int signal = inverted ? 15 - outputSignal : outputSignal;
		CCGLang.of().translate("tooltip.redstoneInductor.output", ChatFormatting.GRAY).fraction(signal, 15).forGoggles(tooltip);
		return true;
	}
}
