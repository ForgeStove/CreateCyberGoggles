package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.Nullable;
public record MarkerSplit(TooltipComponent data, @Nullable Component remaining) {}
