package io.github.forgestove.create_cyber_goggles.mixin.tooltip;
import com.simibubi.create.content.logistics.box.PackageItem;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
@Mixin(value = PackageItem.class)
public abstract class PackageItemMixin extends Item {
	public PackageItemMixin(Properties properties) {
		super(properties);
	}
	@Inject(method = "appendHoverText", at = @At("HEAD"), cancellable = true)
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag,
		CallbackInfo ci) {
		if (!CCG.config.tooltip.packageItem) return;
		ci.cancel();
		super.appendHoverText(stack, level, tooltipComponents, tooltipFlag);
		CompoundTag tag = stack.getOrCreateTag();
		String address = tag.getString("Address");
		if (tag.contains("Address", Tag.TAG_STRING) && !address.isBlank())
			tooltipComponents.add(Component.literal("-> " + address).withStyle(ChatFormatting.GOLD));
	}
}
