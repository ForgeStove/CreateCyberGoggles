package io.github.forgestove.create_cyber_goggles.mixin.compact.createMobilePackages;
import com.mojang.logging.LogUtils;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import de.theidler.create_mobile_packages.items.portable_stock_ticker.PortableStockTickerMenu;
import de.theidler.create_mobile_packages.items.portable_stock_ticker.PortableStockTickerScreen;
import de.theidler.create_mobile_packages.items.portable_stock_ticker.SendPackage;
import de.theidler.create_mobile_packages.index.CMPPackets;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishGroup;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishPlanner;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishScreen;
import io.github.forgestove.create_cyber_goggles.content.replenish.ReplenishTree;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import io.github.forgestove.create_cyber_goggles.mixin.MixinCondition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.zznty.create_factory_abstractions.generic.support.BigGenericStack;
import ru.zznty.create_factory_abstractions.generic.support.GenericOrder;

import java.util.List;
@MixinCondition(require = {Mods.create_mobile_packages, Mods.create_factory_abstractions})
@Pseudo
@Mixin(PortableStockTickerScreen.class)
public abstract class PortableStockTickerScreenMixin extends AbstractSimiContainerScreen<PortableStockTickerMenu>
	implements Self<PortableStockTickerScreen>, ReplenishTree {
	@Unique private static final Logger CCG$LOGGER = LogUtils.getLogger();
	@Unique private boolean ccg$schematicPending;
	public PortableStockTickerScreenMixin(PortableStockTickerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
	}
	@Inject(method = "init", at = @At("TAIL"))
	private void portableReplenishInit(CallbackInfo ci) {
		if (ReplenishPlanner.clipboardOf(ClientUtil.mc.player) == null) return;
		ccg$schematicPending = true;
		if (!CCG.config.misc.autoReplenishStock) return;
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
		return ReplenishPlanner.build(ReplenishPlanner.clipboardOf(ClientUtil.mc.player), ccg$summary());
	}
	@Unique
	@Override
	public void ccg$setRecipeChoice(Item item, ResourceLocation recipeId) {
		ReplenishPlanner.setRecipeChoice(item, recipeId);
	}
	@Unique
	@Override
	public InventorySummary ccg$summary() {
		return thiz().stockSnapshot().asSummary();
	}
	@Unique
	@Override
	public void ccg$sendOrder(PackageOrderWithCrafts order, String address) {
		CMPPackets.getChannel().sendToServer(new SendPackage(GenericOrder.of(order), address, false));
	}
	@Inject(method = "containerTick", at = @At("TAIL"))
	private void applySchematicOrder(CallbackInfo ci) {
		if (!ccg$schematicPending) return;
		InventorySummary summary = ccg$summary();
		if (summary != null && summary.isEmpty()) return;
		ccg$schematicPending = false;
		List<BigItemStack> orders = ReplenishPlanner.schematicOrders(ReplenishPlanner.clipboardOf(ClientUtil.mc.player), summary);
		if (orders.isEmpty()) return;
		thiz().itemsToOrder.clear();
		thiz().itemsToOrder.addAll(orders.stream().map(BigGenericStack::of).toList());
		CCG$LOGGER.info("Schematic: filled {} order entries from clipboard", orders.size());
	}
}
