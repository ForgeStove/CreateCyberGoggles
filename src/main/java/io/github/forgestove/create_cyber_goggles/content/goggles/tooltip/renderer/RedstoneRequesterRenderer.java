package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockItem;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.createmod.catnip.codecs.CatnipCodecUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
@AutoTooltipRenderer
public class RedstoneRequesterRenderer extends AbstractItemGridRenderer {
	private CustomData lastBeData;
	private @Nullable OverlayData cachedGrid;
	@Override
	public boolean supports(ItemStack stack) {
		return CCG.config.tooltip.redstoneRequester && stack.getItem() instanceof RedstoneRequesterBlockItem;
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		CustomData beData = stack.getComponents().get(DataComponents.BLOCK_ENTITY_DATA);
		if (beData == null) return null;
		if (beData == lastBeData) return cachedGrid;
		OverlayData grid = decodeGrid(beData);
		if (grid != null) {
			lastBeData = beData;
			cachedGrid = grid;
		}
		return grid;
	}
	private @Nullable OverlayData decodeGrid(CustomData beData) {
		if (!beData.contains("EncodedRequest") || ClientUtil.mc.level == null) return null;
		CompoundTag encodedRequestTag = beData.copyTag().getCompound("EncodedRequest");
		PackageOrderWithCrafts encodedRequest = CatnipCodecUtils.decode(
			PackageOrderWithCrafts.CODEC, ClientUtil.mc.level.registryAccess(),
			encodedRequestTag
		).orElse(PackageOrderWithCrafts.empty());
		if (encodedRequest.isEmpty()) return null;
		var items = new ArrayList<ItemStack>();
		encodedRequest.stacks().forEach(bigStack -> items.add(bigStack.stack.copyWithCount(bigStack.count)));
		if (!items.isEmpty()) return new OverlayData(items, items.size() > 9 ? 9 : 3);
		return null;
	}
}
