package io.github.forgestove.create_cyber_goggles.compat.jei;
import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterMenu;
import io.github.forgestove.create_cyber_goggles.compat.RedstoneRequesterFill;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import mezz.jei.library.transfer.RecipeTransferErrorTooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
public class RedstoneRequesterTransferHandler implements IUniversalRecipeTransferHandler<RedstoneRequesterMenu> {
	@Override
	public @NotNull Class<? extends RedstoneRequesterMenu> getContainerClass() {
		return RedstoneRequesterMenu.class;
	}
	@Override
	public @NotNull Optional<MenuType<RedstoneRequesterMenu>> getMenuType() {
		return Optional.of(AllMenuTypes.REDSTONE_REQUESTER.get());
	}
	@Override
	public @Nullable IRecipeTransferError transferRecipe(
		@NotNull RedstoneRequesterMenu container,
		@NotNull Object object,
		@NotNull IRecipeSlotsView recipeSlots,
		@NotNull Player player,
		boolean maxTransfer,
		boolean doTransfer
	) {
		if (!(object instanceof RecipeHolder<?> recipeHolder)) return null;
		// 按住 Alt 以原版合成器方式填入，否则默认以动力合成器方式填入
		List<ItemStack> reps = RedstoneRequesterFill.representatives(recipeHolder.value());
		List<BigItemStack> groups = Screen.hasAltDown()
			? RedstoneRequesterFill.vanillaStyleGroups(reps, maxTransfer)
			: RedstoneRequesterFill.mechanicalStyleGroups(reps, maxTransfer);
		if (groups.size() > RedstoneRequesterFill.slotCount(container))
			return new RecipeTransferErrorTooltip(CCGLang.translateDirect("gui.redstoneRequester.tooManyIngredients"));
		// 不实际转移时返回 COSMETIC 错误
		if (!doTransfer) return AltHintError.INSTANCE;
		RedstoneRequesterFill.applyGroups(container, groups);
		return null;
	}
	private static final class AltHintError implements IRecipeTransferError {
		private static final AltHintError INSTANCE = new AltHintError();
		@Override
		public @NotNull Type getType() {
			return Type.COSMETIC;
		}
		@Override
		public int getButtonHighlightColor() {
			return 0; // 禁用默认的高亮
		}
		@Override
		public void getTooltip(ITooltipBuilder tooltip) {
			tooltip.add(Component.translatable("jei.tooltip.transfer"));
			RedstoneRequesterFill.hints().forEach(tooltip::add);
		}
	}
}
