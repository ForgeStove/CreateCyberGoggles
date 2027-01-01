package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.marker;
import net.minecraft.network.chat.Component;
record MarkerResult<T>(T data, int indent, Component marker) {}
