package io.github.forgestove.create_cyber_goggles.foundation.util;
import io.github.forgestove.create_cyber_goggles.CCG;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.loading.LoadingModList;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
public enum Mods {
	ae2,
	aeronautics,
	ars_nouveau,
	ccg(CCG.ID),
	create,
	create_enchantment_industry,
	create_hypertube,
	create_mobile_packages,
	createphantom,
	emi,
	extra_gauges,
	fluidlogistics,
	flywheel,
	jade,
	jei,
	minecraft,
	modernui,
	obscure_tooltips,
	offroad,
	ponder,
	sable,
	simulated,
	sophisticatedcore,
	thirst;
	private final String id;
	Mods() {
		id = name().toLowerCase(Locale.ROOT);
	}
	Mods(String id) {
		this.id = id;
	}
	public String id() {
		return id;
	}
	public Block getBlock(String id) {
		return BuiltInRegistries.BLOCK.get(rl(id));
	}
	public ResourceLocation rl(String path) {
		return ResourceLocation.fromNamespaceAndPath(id, path);
	}
	public Item getItem(String id) {
		return BuiltInRegistries.ITEM.get(rl(id));
	}
	public boolean contains(ItemLike entry) {
		if (!isLoaded()) return false;
		Item asItem = entry.asItem();
		return RegisteredObjectsHelper.getKeyOrThrow(asItem).getNamespace().equals(id);
	}
	public boolean isLoaded() {
		return LoadingModList.get().getModFileById(id) != null;
	}
	public <T> Optional<T> runIfInstalled(Supplier<T> toRun) {
		if (isLoaded()) return Optional.ofNullable(toRun.get());
		return Optional.empty();
	}
	public void executeIfInstalled(Runnable toExecute) {
		if (isLoaded()) toExecute.run();
	}
}
