package io.github.forgestove.create_cyber_goggles.impl.filterPreview;
import io.github.forgestove.create_cyber_goggles.content.filterPreview.FilterPreviewUtil;
import com.simibubi.create.content.logistics.filter.PackageFilterMenu;
import com.simibubi.create.content.logistics.filter.PackageFilterScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
public class ReadOnlyPackageFilterScreen extends PackageFilterScreen {
	public ReadOnlyPackageFilterScreen(int id, Inventory inv, ItemStack stack) {
		super(PackageFilterMenu.create(id, inv, stack), inv, stack.getHoverName());
	}
	@Override
	protected void init() {
		super.init();
		FilterPreviewUtil.lock(this);
	}
	@Override
	protected void slotClicked(@Nullable Slot slot, int slotId, int mouseButton, @NonNull ClickType type) {}
}
