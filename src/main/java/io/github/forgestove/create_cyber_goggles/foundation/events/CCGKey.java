package io.github.forgestove.create_cyber_goggles.foundation.events;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.util.Lazy;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
public enum CCGKey {
	clickPenetrate(Type.KEYSYM, InputConstants.KEY_LCONTROL),
	clipboardPageScroll(Type.KEYSYM, InputConstants.KEY_LCONTROL),
	correctionSublevel(Type.KEYSYM, InputConstants.KEY_LCONTROL, Mods.simulated),
	handleMoveSublevel(Type.KEYSYM, InputConstants.KEY_LCONTROL, Mods.simulated),
	interactOpposite(Type.KEYSYM, InputConstants.KEY_TAB),
	openConfig(Type.KEYSYM, InputConstants.KEY_BACKSLASH),
	previewFilter,
	showHoneyGlue(Mods.simulated),
	showStress(Type.KEYSYM, InputConstants.KEY_LSHIFT),
	showSuperGlue,
	stockRequestSelectAll(Type.KEYSYM, InputConstants.KEY_LALT),
	stockRequestSetter(Type.MOUSE, InputConstants.MOUSE_BUTTON_MIDDLE),
	toggleItemOverlay(Type.KEYSYM, InputConstants.KEY_LCONTROL),
	usePhysicsStaff(Mods.simulated),
	useSchematic;
	public final Lazy<KeyMapping> keyMapping;
	private final Mods requiredMod;
	CCGKey() {
		this(InputConstants.UNKNOWN, null);
	}
	CCGKey(@NotNull Key key, Mods requiredMod) {
		this.requiredMod = requiredMod;
		keyMapping = Lazy.of(() -> new KeyMapping(
			CCG.ID + ".key." + name(),
			key.getType(),
			key.getValue(),
			"key.categories.create_cyber_goggles"
		));
	}
	CCGKey(@NotNull Mods requiredMod) {
		this(InputConstants.UNKNOWN, requiredMod);
	}
	CCGKey(@NotNull Type type, int key) {
		this(type.getOrCreate(key), null);
	}
	CCGKey(@NotNull Type type, int key, Mods requiredMod) {
		this(type.getOrCreate(key), requiredMod);
	}
	public static void register(RegisterKeyMappingsEvent event) {
		for (CCGKey key : values()) if (key.shouldRegister()) event.register(key.keyMapping.get());
	}
	public static @NotNull Component getFancyName(@NotNull KeyMapping keyMapping) {
		return keyMapping.getKey().getDisplayName().copy().withStyle(keyMapping.isDown() ? ChatFormatting.GREEN : ChatFormatting.GRAY);
	}
	public static @NotNull Component hint(@NotNull Component text) {
		return text.copy().withStyle(ChatFormatting.DARK_GRAY);
	}
	public static @NotNull Component keyName(@NotNull String name, boolean down) {
		return Component.literal(name).withStyle(down ? ChatFormatting.WHITE : ChatFormatting.GRAY);
	}
	public boolean shouldRegister() {
		return requiredMod == null || requiredMod.isLoaded();
	}
	public boolean isDown() {
		Key key = getKey();
		if (key.equals(InputConstants.UNKNOWN)) return false;
		long window = ClientUtil.mc.getWindow().getWindow();
		return switch (key.getType()) {
			case MOUSE -> GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
			case KEYSYM, SCANCODE -> InputConstants.isKeyDown(window, key.getValue());
		};
	}
	public @NotNull Key getKey() {
		return keyMapping.get().getKey();
	}
	public @NotNull Component getFancyName() {
		return getFancyName(keyMapping.get());
	}
}
