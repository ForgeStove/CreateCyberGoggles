package io.github.forgestove.create_cyber_goggles.content.goggles;
import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.NozzleBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.redstone.diodes.BrassDiodeBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.compat.enchantmentIndustry.CEIGoggleEntries;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
public class CCGGoggleEntries {
	public static void register() {
		GoggleTooltip.register(BlazeBurnerBlockEntity.class, Mods.ccg.rl("burner"), GoggleTooltipUtil::burner);
		GoggleTooltip.register(RedstoneRequesterBlockEntity.class, Mods.ccg.rl("redstone_requester"), GoggleTooltipUtil::redstoneRequester);
		GoggleTooltip.register(NozzleBlockEntity.class, Mods.ccg.rl("nozzle"), GoggleTooltipUtil::nozzle);
		GoggleTooltip.register(BrassDiodeBlockEntity.class, Mods.ccg.rl("pulse"), GoggleTooltipUtil::pulse);
		GoggleTooltip.register(
			CrushingWheelControllerBlockEntity.class,
			Mods.ccg.rl("crushing_controller"),
			GoggleTooltipUtil::crushingController
		);
		GoggleTooltip.register(DepotBlockEntity.class, Mods.ccg.rl("depot"), GoggleTooltipUtil::depot);
		GoggleTooltip.register(SchematicannonBlockEntity.class, Mods.ccg.rl("cannon"), GoggleTooltipUtil::cannon);
		GoggleTooltip.register(BacktankBlockEntity.class, Mods.ccg.rl("backtank"), GoggleTooltipUtil::backtank);
		GoggleTooltip.registerNative(BacktankBlockEntity.class);
		GoggleTooltip.register(EncasedFanBlockEntity.class, Mods.ccg.rl("fan"), GoggleTooltipUtil::fan);
		GoggleTooltip.registerNative(EncasedFanBlockEntity.class);
		GoggleTooltip.registerNative(BeltBlockEntity.class);
		GoggleTooltip.register(BeltBlockEntity.class, Mods.ccg.rl("belt"), GoggleTooltipUtil::belt);
		GoggleTooltip.registerNative(MillstoneBlockEntity.class);
		GoggleTooltip.register(MillstoneBlockEntity.class, Mods.ccg.rl("millstone"), GoggleTooltipUtil::millstone);
		GoggleTooltip.register(FluidPipeBlockEntity.class, Mods.ccg.rl("fluid_pipe"), GoggleTooltipUtil::fluidTransport);
		GoggleTooltip.register(StraightPipeBlockEntity.class, Mods.ccg.rl("straight_pipe"), GoggleTooltipUtil::fluidTransport);
		GoggleTooltip.register(SmartFluidPipeBlockEntity.class, Mods.ccg.rl("smart_pipe"), GoggleTooltipUtil::fluidTransport);
		GoggleTooltip.registerNative(PumpBlockEntity.class);
		GoggleTooltip.register(PumpBlockEntity.class, Mods.ccg.rl("pump"), GoggleTooltipUtil::fluidTransport);
		GoggleTooltip.registerNative(FluidValveBlockEntity.class);
		GoggleTooltip.register(FluidValveBlockEntity.class, Mods.ccg.rl("fluid_valve"), GoggleTooltipUtil::fluidTransport);
		GoggleTooltip.registerNative(FluidTankBlockEntity.class);
		GoggleTooltip.registerAfter(
			FluidTankBlockEntity.class,
			GoggleTooltip.NATIVE,
			Mods.ccg.rl("fluid_tank"),
			GoggleTooltipUtil::fluidTank
		);
		GoggleTooltip.register(BasinBlockEntity.class, Mods.ccg.rl("basin"), GoggleTooltipUtil::basin);
		GoggleTooltip.register(BrassTunnelBlockEntity.class, Mods.ccg.rl("brass_tunnel"), GoggleTooltipUtil::brassTunnel);
		GoggleTooltip.register(ChuteBlockEntity.class, Mods.ccg.rl("chute"), GoggleTooltipUtil::chute);
		GoggleTooltip.register(PackagerBlockEntity.class, Mods.ccg.rl("packager"), GoggleTooltipUtil::packager);
		GoggleTooltip.register(StockTickerBlockEntity.class, Mods.ccg.rl("stock_ticker"), GoggleTooltipUtil::stockTicker);
		GoggleTooltip.registerNative(HosePulleyBlockEntity.class);
		GoggleTooltip.registerAfter(
			HosePulleyBlockEntity.class,
			GoggleTooltip.NATIVE,
			Mods.ccg.rl("hose_pulley"),
			GoggleTooltipUtil::hosePulley
		);
		GoggleTooltip.registerNative(DeployerBlockEntity.class);
		GoggleTooltip.registerBefore(DeployerBlockEntity.class, GoggleTooltip.NATIVE, Mods.ccg.rl("deployer"), GoggleTooltipUtil::deployer);
		GoggleTooltip.register(KineticBlockEntity.class, Mods.ccg.rl("kinetic"), GoggleTooltipUtil::kinetic);
		GoggleTooltip.registerNative(SawBlockEntity.class);
		GoggleTooltip.registerAfter(SawBlockEntity.class, GoggleTooltip.NATIVE, Mods.ccg.rl("saw"), GoggleTooltipUtil::saw);
		Mods.create_enchantment_industry.executeIfInstalled(CEIGoggleEntries::register);
	}
}
