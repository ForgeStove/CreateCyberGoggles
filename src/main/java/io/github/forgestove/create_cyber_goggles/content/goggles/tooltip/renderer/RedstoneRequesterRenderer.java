package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockItem;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
@AutoTooltipRenderer
public class RedstoneRequesterRenderer extends AbstractItemGridRenderer {
	private CompoundTag lastBeData;
	private @Nullable OverlayData cachedGrid;
	@Override
	public boolean supports(ItemStack stack) {
		return CCG.config.tooltip.redstoneRequester && stack.getItem() instanceof RedstoneRequesterBlockItem;
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		if (tag == null || !tag.contains("EncodedRequest", Tag.TAG_COMPOUND)) return null;
		if (tag == lastBeData) return cachedGrid;
		OverlayData grid = decodeGrid(tag.getCompound("EncodedRequest"));
		if (grid != null) {
			lastBeData = tag;
			cachedGrid = grid;
		}
		return grid;
	}
	private @Nullable OverlayData decodeGrid(CompoundTag encodedRequestTag) {
		PackageOrderWithCrafts encodedRequest = PackageOrderWithCrafts.read(encodedRequestTag);
		if (encodedRequest.isEmpty()) return null;
		var items = new ArrayList<ItemStack>();
		encodedRequest.stacks().forEach(bigStack -> items.add(bigStack.stack.copyWithCount(bigStack.count)));
		if (!items.isEmpty()) return new OverlayData(items, items.size() > 9 ? 9 : 3);
		return null;
	}
}
