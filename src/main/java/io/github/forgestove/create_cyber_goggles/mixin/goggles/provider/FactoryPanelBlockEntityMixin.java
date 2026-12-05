package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionHandler;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.OutlineRenderable;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.CommonUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.EnumMap;
@Mixin(value = FactoryPanelBlockEntity.class, remap = false)
public abstract class FactoryPanelBlockEntityMixin implements OutlineRenderable, Self<FactoryPanelBlockEntity> {
	@Unique private AttachFace ccg$lastFace;
	@Unique private Direction ccg$lastFacing;
	@Override
	public void ccg$render() {
		FactoryPanelBlockEntity thiz = thiz();
		Level level = thiz.getLevel();
		if (level == null) return;
		EnumMap<PanelSlot, FactoryPanelBehaviour> panels = thiz.panels;
		if (panels == null || panels.isEmpty()) return;
		BlockHitResult hitResult = ClientUtil.getBlockHitResult();
		if (hitResult == null) return;
		PanelSlot panelSlot = FactoryPanelBlock.getTargetedSlot(thiz.getBlockPos(), thiz.getBlockState(), hitResult.getLocation());
		FactoryPanelBehaviour behaviour = panels.get(panelSlot);
		if (behaviour == null || !behaviour.isActive()) return;
		var hashMap = new Object2IntOpenHashMap<AABB>();
		for (FactoryPanelConnection targetedBy : behaviour.targetedBy.values()) {
			FactoryPanelPosition panelPosition = targetedBy.from;
			BlockPos pos = panelPosition.pos();
			AABB box = FactoryPanelConnectionHandler.getBB(level.getBlockState(pos), panelPosition);
			hashMap.put(box, CCG.config.outliner.inColor);
		}
		for (FactoryPanelPosition panelPosition : behaviour.targeting) {
			BlockPos pos = panelPosition.pos();
			AABB box = FactoryPanelConnectionHandler.getBB(level.getBlockState(pos), panelPosition);
			int newColor = CCG.config.outliner.outColor;
			hashMap.compute(box, (k, old) -> old == null ? newColor : CommonUtil.blendColors(old, newColor));
		}
		hashMap.object2IntEntrySet().forEach(entry -> {
			int color = entry.getIntValue();
			AABB box = entry.getKey();
			ClientUtil.outliner.showAABB("FactoryPanelIOBox" + box.getCenter(), box)
				.withFaceTextures(AllSpecialTextures.CHECKERED, AllSpecialTextures.HIGHLIGHT_CHECKERED)
				.lineWidth(1 / 16F)
				.colored(color);
		});
	}
	@Override
	public int ccg$getRenderDelay() {
		return 0;
	}
	@Inject(method = "getShape", at = @At("HEAD"))
	private void recomputeShapeIfFacingChanged(CallbackInfoReturnable<VoxelShape> cir) {
		BlockState state = thiz().getBlockState();
		if (!(state.getBlock() instanceof FactoryPanelBlock)) return;
		AttachFace face = state.getValue(FactoryPanelBlock.FACE);
		Direction facing = state.getValue(FactoryPanelBlock.FACING);
		if (ccg$lastFace != face || ccg$lastFacing != facing) {
			thiz().lastShape = null;
			ccg$lastFace = face;
			ccg$lastFacing = facing;
		}
	}
}
