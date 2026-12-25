package io.github.forgestove.create_cyber_goggles.mixin.misc.replenish;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.stockTicker.CraftableBigItemStack;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.content.factoryPanel.MultiplyScreen;
import io.github.forgestove.create_cyber_goggles.content.factoryPanel.RequestAmountScreen;
import io.github.forgestove.create_cyber_goggles.foundation.events.CCGKey;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Self;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Function;
@Mixin(StockKeeperRequestScreen.class)
public abstract class StockKeeperRequestScreenMixin extends AbstractSimiContainerScreen<StockKeeperRequestMenu>
	implements Self<StockKeeperRequestScreen> {
	@Shadow public List<List<BigItemStack>> displayedItems;
	@Shadow @Final int cols;
	@Shadow int windowHeight;
	@Shadow StockTickerBlockEntity blockEntity;
	@Shadow @Final Couple<Integer> noneHovered;
	public StockKeeperRequestScreenMixin(StockKeeperRequestMenu container, Inventory inv, Component title) {
		super(container, inv, title);
	}
	@WrapOperation(
		method = "mouseScrolled", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/stockTicker/StockKeeperRequestScreen;"
			+ "requestCraftable(Lcom/simibubi/create/content/logistics/stockTicker/CraftableBigItemStack;I)V"
	)
	)
	private static void adjustRecipeScrollFromOne(
		StockKeeperRequestScreen thiz,
		CraftableBigItemStack cbis,
		int transfer,
		Operation<Void> original
	) {
		if (!CCG.config.requests.quickRequestActions) {
			original.call(thiz, cbis, transfer);
			return;
		}
		// 当前恰好为 1 次配方的产物量时修正步进（产出>1 的配方首次请求后为 outputCount，而非 1）
		if (cbis.count == cbis.getOutputCount(ClientUtil.mc.level) && transfer > 1) transfer--;
		original.call(thiz, cbis, transfer);
	}
	@Inject(method = "init", at = @At("TAIL"))
	private void addMultiplier(CallbackInfo ci) {
		if (!CCG.config.requests.multiplyAllValues) return;
		addRenderableWidget(MultiplyScreen.createButton(getGuiLeft() + 179, getGuiTop() + windowHeight - 21, this::ccg$multiplyAll));
	}
	@Unique
	private void ccg$multiplyAll(double factor) {
		StockKeeperRequestScreen thiz = thiz();
		for (BigItemStack entry : thiz.itemsToOrder)
			entry.count = MultiplyScreen.scale(entry.count, factor, 1, ccg$getAvailableMax(entry));
		for (CraftableBigItemStack cbis : List.copyOf(thiz.recipesToOrder)) {
			int target = MultiplyScreen.scale(cbis.count, factor, 0, ccg$getMaxCraftable(cbis));
			if (target != cbis.count) thiz.requestCraftable(cbis, target - cbis.count);
		}
	}
	@WrapWithCondition(
		method = "containerTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;closeContainer()V")
	)
	public boolean containerTick(Player instance) {
		return thiz().getMenu().containerId != -1;
	}
	@WrapOperation(
		method = "mouseScrolled",
		at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/stockTicker/StockKeeperRequestScreen;hasShiftDown()Z")
	)
	private boolean modifyMaxScroll(Operation<Boolean> original) {
		if (!CCG.config.requests.quickRequestActions) return original.call();
		return hasControlDown() || original.call() || hasAltDown();
	}
	@ModifyVariable(method = "mouseScrolled", at = @At("STORE"), name = "transfer")
	private int modifyScrollAmount(int transfer, @Local(name = "scrollY") double scrollY) {
		if (!CCG.config.requests.quickRequestActions) return transfer;
		return Mth.ceil(Math.abs(scrollY)) * ClientUtil.getModifiedScrollAmount();
	}
	@WrapOperation(method = "mouseScrolled", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I"))
	private int adjustFromOne(int transfer, int stockAvailable, Operation<Integer> original, @Local(name = "current") int current) {
		if (!CCG.config.requests.quickRequestActions) return original.call(transfer, stockAvailable);
		if (current == 1 && transfer > 1) transfer--;
		return original.call(transfer, stockAvailable);
	}
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void openPopup(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (button == InputConstants.MOUSE_BUTTON_LEFT && CCGKey.stockRequestSelectAll.isDown() && ccg$applyFullAmount(mouseX, mouseY)) {
			cir.setReturnValue(true);
			return;
		}
		if (!CCGKey.stockRequestSetter.isDown()) return;
		if (ccg$openPopupForHoveredItem(mouseX, mouseY)) cir.setReturnValue(true);
	}
	@Unique
	private boolean ccg$applyFullAmount(double mouseX, double mouseY) {
		Couple<Integer> hoveredSlot = getHoveredSlot((int) mouseX, (int) mouseY);
		if (hoveredSlot == noneHovered) return false;
		int group = hoveredSlot.getFirst();
		int index = hoveredSlot.getSecond();
		if (group == -2) {
			CraftableBigItemStack cbis = thiz().recipesToOrder.get(index);
			if (cbis == null || cbis.stack.isEmpty()) return false;
			// 配方请求满量：按可用材料最大可合成量
			thiz().requestCraftable(cbis, ccg$getMaxCraftable(cbis) - cbis.count);
			return true;
		}
		BigItemStack entry = group == -1 ? thiz().itemsToOrder.get(index) : displayedItems.get(group).get(index);
		if (entry == null || entry.stack.isEmpty()) return false;
		if (group == -1) {
			ccg$setOrRemoveOrder(entry.stack, 0);
			return true;
		}
		ccg$setOrRemoveOrder(entry.stack, ccg$getAvailableMax(entry));
		return true;
	}
	@Unique
	private boolean ccg$openPopupForHoveredItem(double mouseX, double mouseY) {
		BigItemStack result = null;
		Couple<Integer> hoveredSlot = getHoveredSlot((int) mouseX, (int) mouseY);
		if (hoveredSlot != noneHovered) {
			int group = hoveredSlot.getFirst();
			int index = hoveredSlot.getSecond();
			if (group == -2) {
				CraftableBigItemStack cbis = thiz().recipesToOrder.get(index);
				result = cbis == null || cbis.stack.isEmpty() ? null : cbis;
			} else {
				BigItemStack entry1 = group == -1 ? thiz().itemsToOrder.get(index) : displayedItems.get(group).get(index);
				result = entry1 == null || entry1.stack.isEmpty() ? null : entry1;
			}
		}
		final BigItemStack entry = result;
		if (entry == null) return false;
		if (entry instanceof CraftableBigItemStack cbis) {
			// 配方请求：上限按可用材料可合成量，应用时经 requestCraftable 对齐配方产量
			ClientUtil.mc.setScreen(new RequestAmountScreen(
				thiz(),
				entry.stack,
				cbis.count,
				ccg$getMaxCraftable(cbis),
				count -> thiz().requestCraftable(cbis, count - cbis.count)
			));
			return true;
		}
		int max = ccg$getAvailableMax(entry);
		BigItemStack existing = getOrderForItem(entry.stack);
		ClientUtil.mc.setScreen(new RequestAmountScreen(
			thiz(),
			entry.stack,
			existing == null ? 0 : existing.count,
			max,
			count -> ccg$setOrRemoveOrder(entry.stack, count)
		));
		return true;
	}
	@Shadow
	protected abstract Couple<Integer> getHoveredSlot(int x, int y);
	@Unique
	private int ccg$getAvailableMax(BigItemStack entry) {
		var max = 0;
		InventorySummary summary = blockEntity.getLastClientsideStockSnapshotAsSummary();
		if (summary != null) {
			int summaryCount = summary.getCountOf(entry.stack);
			if (summaryCount == BigItemStack.INF) return Integer.MAX_VALUE;
			if (summaryCount > 0) max = summaryCount;
		}
		if (max == 0) return Math.max(1, entry.count);
		return max;
	}
	@Unique
	private int ccg$getMaxCraftable(CraftableBigItemStack cbis) {
		InventorySummary summary = blockEntity.getLastClientsideStockSnapshotAsSummary();
		if (summary == null) return Math.max(1, cbis.count);
		// 与 requestCraftable 增加方向一致：扣除已订购材料量
		Function<ItemStack, Integer> countModifier = stack -> {
			BigItemStack ordered = getOrderForItem(stack);
			return ordered == null ? 0 : -ordered.count;
		};
		return maxCraftable(cbis, summary, countModifier, -1).getFirst();
	}
	@Shadow
	private Pair<Integer, List<List<BigItemStack>>> maxCraftable(
		CraftableBigItemStack cbis,
		InventorySummary summary,
		Function<ItemStack, Integer> countModifier,
		int newTypeLimit
	) {
		throw new UnsupportedOperationException();
	}
	@Unique
	private void ccg$setOrRemoveOrder(ItemStack stack, int count) {
		BigItemStack existing = getOrderForItem(stack);
		StockKeeperRequestScreen thiz = thiz();
		if (count <= 0) {
			if (existing != null) thiz.itemsToOrder.remove(existing);
			return;
		}
		if (existing == null) {
			if (thiz.itemsToOrder.size() < cols) thiz.itemsToOrder.add(new BigItemStack(stack.copyWithCount(1), count));
		} else existing.count = count;
	}
	@Shadow
	protected abstract BigItemStack getOrderForItem(ItemStack stack);
}
