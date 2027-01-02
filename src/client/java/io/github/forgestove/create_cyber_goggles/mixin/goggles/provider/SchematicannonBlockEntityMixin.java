package io.github.forgestove.create_cyber_goggles.mixin.goggles.provider;
import com.simibubi.create.AllSpecialTextures;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity.State;
import io.github.forgestove.create_cyber_goggles.CCGClient;
import io.github.forgestove.create_cyber_goggles.api.GoggleTooltip;
import io.github.forgestove.create_cyber_goggles.api.ItemRenderable;
import io.github.forgestove.create_cyber_goggles.api.OutlineRenderable;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
@Mixin(SchematicannonBlockEntity.class)
public abstract class SchematicannonBlockEntityMixin
	implements IHaveGoggleInformation, ItemRenderable, OutlineRenderable, Self<SchematicannonBlockEntity> {
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return GoggleTooltip.dispatch(tooltip, thiz(), isPlayerSneaking, null);
	}
	@Override
	public ItemStack ccg$getItemStack() {
		SchematicannonBlockEntity sbe = thiz();
		if (sbe.state == State.STOPPED) return null;
		if (sbe.missingItem != null) return sbe.missingItem;
		if (sbe.flyingBlocks.isEmpty()) return null;
		return sbe.flyingBlocks.getLast().stack;
	}
	@Override
	public void ccg$render() {
		SchematicannonBlockEntity sbe = thiz();
		BlockPos currentTarget = sbe.printer.getCurrentTarget();
		if (currentTarget == null) return;
		if (sbe.state == State.PAUSED && sbe.blocksPlaced == 0 && ("ready".equals(sbe.statusMsg) || "noGunpowder".equals(sbe.statusMsg)))
			currentTarget = currentTarget.east();
		ClientUtil.outliner.chaseAABB("SchematiCannonTargetBox" + this, ClientUtil.getBounds(currentTarget))
			.withFaceTextures(AllSpecialTextures.HIGHLIGHT_CHECKERED, AllSpecialTextures.HIGHLIGHT_CHECKERED)
			.lineWidth(1 / 16F)
			.colored(CCGClient.config.outliner.outColor);
	}
}
