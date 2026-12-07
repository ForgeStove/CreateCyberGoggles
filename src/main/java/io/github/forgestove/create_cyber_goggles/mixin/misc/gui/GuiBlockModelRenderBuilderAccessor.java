package io.github.forgestove.create_cyber_goggles.mixin.misc.gui;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(targets = "net.createmod.catnip.gui.element.GuiGameElement$GuiBlockModelRenderBuilder")
public interface GuiBlockModelRenderBuilderAccessor {
	@Accessor
	BlockState getBlockState();
	@Accessor
	@Nullable BlockEntity getBlockEntity();
	@Accessor
	BakedModel getBlockModel();
}
