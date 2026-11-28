package io.github.forgestove.create_cyber_goggles.content.goggles.tooltip;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.world.item.TooltipFlag.Default;
import org.jetbrains.annotations.Nullable;
public enum TooltipFlagType {
	Default,
	Normal(false),
	Advanced(true);
	private final @Nullable Default flag;
	TooltipFlagType(boolean advanced) {
		flag = new Default(advanced, false);
	}
	TooltipFlagType() {
		flag = null;
	}
	public Default getFlag() {
		return flag == null ? new Default(ClientUtil.mc.options.advancedItemTooltips, false) : flag;
	}
}
