package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.renderer;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockItem;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.api.AutoTooltipRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
@AutoTooltipRenderer
public class TableClothRenderer extends AbstractItemGridRenderer {
	@Override
	public boolean supports(ItemStack stack) {
		return CCG.config.tooltip.tableCloth && stack.getItem() instanceof TableClothBlockItem;
	}
	@Override
	public @Nullable OverlayData buildItemGrid(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		if (tag == null || !tag.contains("TargetOffset")) return null;
		AutoRequestData data = AutoRequestData.read(tag);
		List<BigItemStack> bigStacks = data.encodedRequest.stacks();
		if (bigStacks.isEmpty()) return null;
		var stacks = new ArrayList<ItemStack>();
		bigStacks.forEach(bigStack -> stacks.add(bigStack.stack.copyWithCount(bigStack.count)));
		return new OverlayData(stacks, 3);
	}
}
