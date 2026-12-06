package io.github.forgestove.create_cyber_goggles.foundation.util;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
public enum Mods {
	ae2,
	ars_nouveau,
	ccg(CCG.ID),
	create,
	create_enchantment_industry,
	create_factory_abstractions,
	create_mobile_packages,
	extra_gauges,
	fluidlogistics,
	flywheel,
	jei,
	minecraft,
	modernui,
	obscure_tooltips,
	ponder,
	simulated,
	sophisticatedcore,
	thirst;
	private final String id;
	private volatile boolean loaded;
	Mods() {
		id = name().toLowerCase(Locale.ROOT);
	}
	Mods(String id) {
		this.id = id;
	}
	public String id() {
		return id;
	}
	public @Nullable Block getBlock(String id) {
		return ForgeRegistries.BLOCKS.getValue(rl(id));
	}
	public ResourceLocation rl(String path) {
		return CommonUtil.getRes(id, path);
	}
	public @Nullable Item getItem(String id) {
		return ForgeRegistries.ITEMS.getValue(rl(id));
	}
	public boolean contains(ItemLike entry) {
		if (!isLoaded()) return false;
		Item asItem = entry.asItem();
		ResourceLocation key = ForgeRegistries.ITEMS.getKey(asItem);
		return key != null && key.getNamespace().equals(id);
	}
	public boolean isLoaded() {
		if (!loaded) loaded = LoadingModList.get().getModFileById(id) != null;
		return loaded;
	}
	public <T> Optional<T> runIfInstalled(Supplier<T> toRun) {
		if (isLoaded()) return Optional.ofNullable(toRun.get());
		return Optional.empty();
	}
	public void executeIfInstalled(Runnable toExecute) {
		if (isLoaded()) toExecute.run();
	}
}
