package io.github.forgestove.create_cyber_goggles.content.replenish;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.List;
public interface ReplenishTree {
	List<ReplenishGroup> ccg$buildGroups();
	void ccg$setRecipeChoice(Item item, ResourceLocation recipeId);
	@Nullable InventorySummary ccg$summary();
	void ccg$sendOrder(PackageOrderWithCrafts order, String address);
}
