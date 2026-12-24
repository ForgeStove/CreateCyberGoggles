package io.github.forgestove.create_cyber_goggles.content.contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
public class DeployerServerData {
	public static CompoundTag capture(MovementContext context) {
		ItemStack held = readHeld(context);
		var tag = new CompoundTag();
		tag.put("HeldItem", held.saveOptional(context.world.registryAccess()));
		return tag;
	}
	private static ItemStack readHeld(MovementContext context) {
		if (context.temporaryData instanceof DeployerFakePlayer fake) return fake.getMainHandItem().copy();
		if (context.world == null) return ItemStack.EMPTY;
		CompoundTag tag = context.data.contains("HeldItem") ? context.data : context.blockEntityData;
		if (tag == null || !tag.contains("HeldItem")) return ItemStack.EMPTY;
		return ItemStack.parseOptional(context.world.registryAccess(), tag.getCompound("HeldItem"));
	}
}
