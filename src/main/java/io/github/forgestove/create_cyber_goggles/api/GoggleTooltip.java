package io.github.forgestove.create_cyber_goggles.api;
import com.mojang.logging.LogUtils;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.content.goggles.GoggleTooltipRegistry;
import io.github.forgestove.create_cyber_goggles.foundation.util.Mods;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
public class GoggleTooltip {
	public static final ResourceLocation NATIVE = Mods.create.rl("native");
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final GoggleTooltipRegistry<Context> REGISTRY = new GoggleTooltipRegistry<>(
		NATIVE.toString(), CCG.ID, (message, t) -> {
		if (t == null) LOGGER.warn(message);
		else LOGGER.warn(message, t);
	}
	);
	/** 在目标类型的条目列表末尾追加条目。 */
	public static <T extends BlockEntity> void register(Class<T> target, ResourceLocation id, Provider<? super T> provider) {
		REGISTRY.register(target, check(id), wrap(target, provider));
	}
	/** 在目标类型的条目列表末尾追加不关心 Shift 状态的条目。 */
	public static <T extends BlockEntity> void register(Class<T> target, ResourceLocation id, SimpleProvider<? super T> provider) {
		Objects.requireNonNull(provider, "provider");
		register(target, id, (tooltip, be, sneaking) -> provider.add(tooltip, be));
	}
	private static String check(ResourceLocation id) {
		if (id.equals(NATIVE)) throw new IllegalArgumentException(NATIVE + " is a reserved placeholder id");
		return id.toString();
	}
	private static <T extends BlockEntity> Function<Context, Boolean> wrap(Class<T> target, Provider<? super T> provider) {
		Objects.requireNonNull(provider, "provider");
		return context -> provider.add(context.tooltip(), target.cast(context.be()), context.isPlayerSneaking());
	}
	/** 在指定锚点条目之前插入；锚点不存在时追加到末尾并记录 WARN。 */
	public static <T extends BlockEntity> void registerBefore(
		Class<T> target,
		ResourceLocation anchorId,
		ResourceLocation id,
		Provider<? super T> provider
	) {
		REGISTRY.registerBefore(target, anchorId.toString(), check(id), wrap(target, provider));
	}
	/** 在指定锚点条目之前插入不关心 Shift 状态的条目。 */
	public static <T extends BlockEntity> void registerBefore(
		Class<T> target,
		ResourceLocation anchorId,
		ResourceLocation id,
		SimpleProvider<? super T> provider
	) {
		Objects.requireNonNull(provider, "provider");
		registerBefore(target, anchorId, id, (tooltip, be, sneaking) -> provider.add(tooltip, be));
	}
	/** 在指定锚点条目之后插入；锚点不存在时追加到末尾并记录 WARN。 */
	public static <T extends BlockEntity> void registerAfter(
		Class<T> target,
		ResourceLocation anchorId,
		ResourceLocation id,
		Provider<? super T> provider
	) {
		REGISTRY.registerAfter(target, anchorId.toString(), check(id), wrap(target, provider));
	}
	/** 在指定锚点条目之后插入不关心 Shift 状态的条目。 */
	public static <T extends BlockEntity> void registerAfter(
		Class<T> target,
		ResourceLocation anchorId,
		ResourceLocation id,
		SimpleProvider<? super T> provider
	) {
		Objects.requireNonNull(provider, "provider");
		registerAfter(target, anchorId, id, (tooltip, be, sneaking) -> provider.add(tooltip, be));
	}
	/** 内部用：为指定类型注册 {@link #NATIVE} 占位。 */
	@Internal
	public static void registerNative(Class<? extends BlockEntity> target) {
		REGISTRY.register(target, NATIVE.toString(), null);
	}
	/** 内部用：mixin 覆写体内的分发入口，仅限客户端调用；{@link #NATIVE} 处调用 {@code nativeFallback}。 */
	@Internal
	public static boolean dispatch(
		List<Component> tooltip,
		BlockEntity be,
		boolean isPlayerSneaking,
		@Nullable BooleanSupplier nativeFallback
	) {
		return dispatch(be.getClass(), tooltip, be, isPlayerSneaking, nativeFallback);
	}
	/** 内部用：以指定类查表，仅限客户端调用。父类注册的条目只能由以该类分发的 mixin 命中。 */
	@Internal
	public static boolean dispatch(
		Class<?> target,
		List<Component> tooltip,
		BlockEntity be,
		boolean isPlayerSneaking,
		@Nullable BooleanSupplier nativeFallback
	) {
		return REGISTRY.dispatch(new Context(tooltip, be, isPlayerSneaking), target, nativeFallback);
	}
	@FunctionalInterface
	public interface Provider<T extends BlockEntity> {
		/** 向 tooltip 追加内容；返回 {@code true} 表示添加了内容。 */
		boolean add(List<Component> tooltip, T be, boolean isPlayerSneaking);
	}
	@FunctionalInterface
	public interface SimpleProvider<T extends BlockEntity> {
		/** 向 tooltip 追加内容；返回 {@code true} 表示添加了内容。 */
		boolean add(List<Component> tooltip, T be);
	}
	private record Context(List<Component> tooltip, BlockEntity be, boolean isPlayerSneaking) {}
}
