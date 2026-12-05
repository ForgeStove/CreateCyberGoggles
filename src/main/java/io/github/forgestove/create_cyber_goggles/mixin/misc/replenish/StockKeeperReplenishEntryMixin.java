package io.github.forgestove.create_cyber_goggles.mixin.misc.replenish;
import com.mojang.logging.LogUtils;
import com.simibubi.create.AllPackets;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderRequestPacket;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishGroup;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishPlanner;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishScreen;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishTree;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
/** 在 Create {@link StockKeeperRequestScreen} 右下角加「自动补齐缺货」入口；需求取自剪贴板，求解交给 {@link ReplenishPlanner}。 */
@Mixin(value = StockKeeperRequestScreen.class, remap = false)
public abstract class StockKeeperReplenishEntryMixin extends AbstractSimiContainerScreen<StockKeeperRequestMenu>
	implements Self<StockKeeperRequestScreen>, ReplenishTree {
	@Unique private static final Logger CCG$LOGGER = LogUtils.getLogger();
	@Shadow List<List<ClipboardEntry>> clipboardItem;
	@Shadow StockTickerBlockEntity blockEntity;
	public StockKeeperReplenishEntryMixin(StockKeeperRequestMenu container, Inventory inv, Component title) {
		super(container, inv, title);
	}
	@Inject(method = "init", at = @At("TAIL"))
	private void addAutoReplenishButton(CallbackInfo ci) {
		if (!CCG.config.misc.autoReplenishStock || !thiz().isSchematicListMode()) return;
		var btn = new IconButton(leftPos + imageWidth - 10, topPos + 20, AllIcons.I_ADD);
		btn.withCallback(() -> {
			List<ReplenishGroup> groups = ccg$buildGroups();
			CCG$LOGGER.info("AutoReplenish opened with {} groups", groups.size());
			ClientUtil.mc.setScreen(new ReplenishScreen(thiz(), this, groups));
		});
		btn.setToolTip(CCGLang.translateDirect("gui.autoReplenish.title"));
		addRenderableWidget(btn);
	}
	@Unique
	@Override
	public List<ReplenishGroup> ccg$buildGroups() {
		return ReplenishPlanner.build(clipboardItem, ccg$summary());
	}
	@Unique
	@Override
	public void ccg$setRecipeChoice(Item item, ResourceLocation recipeId) {
		ReplenishPlanner.setRecipeChoice(item, recipeId);
	}
	@Unique
	@Override
	public InventorySummary ccg$summary() {
		return blockEntity.getLastClientsideStockSnapshotAsSummary();
	}
	@Unique
	@Override
	public void ccg$sendOrder(PackageOrderWithCrafts order, String address) {
		AllPackets.getChannel().sendToServer(new PackageOrderRequestPacket(blockEntity.getBlockPos(), order, address, false));
	}
}
