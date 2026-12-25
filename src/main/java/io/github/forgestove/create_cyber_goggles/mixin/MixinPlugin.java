package io.github.forgestove.create_cyber_goggles.mixin;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.LoadingModList;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
public class MixinPlugin implements IMixinConfigPlugin {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String DESCRIPTOR = Type.getDescriptor(MixinCondition.class);
	private static final Map<String, Result> CACHE = new ConcurrentHashMap<>();
	private final Map<GroupKey, List<String>> groups = new LinkedHashMap<>();
	private String mixinPackage;
	private static List<String> dedupe(List<String> values) {
		var result = new ArrayList<String>();
		for (var id : values)
			if (!result.contains(id)) result.add(id);
		return result;
	}
	private static @Nullable ModConditions readAnnotation(String className, boolean warnIfMissing) {
		String path = "/" + className.replace('.', '/') + ".class";
		try (InputStream in = MixinPlugin.class.getResourceAsStream(path)) {
			if (in == null) {
				if (warnIfMissing) LOGGER.warn("Failed to read mixin class bytes: {}", className);
				return null;
			}
			var node = new ClassNode();
			new ClassReader(in).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
			if (node.visibleAnnotations == null) return null;
			for (AnnotationNode annotation : node.visibleAnnotations) {
				if (!DESCRIPTOR.equals(annotation.desc)) continue;
				if (annotation.values == null) return new ModConditions(List.of(), List.of());
				Map<String, List<String>> values = new HashMap<>(annotation.values.size() / 2);
				for (var i = 0; i < annotation.values.size(); i += 2)
					values.put((String) annotation.values.get(i), enumConstants(annotation.values.get(i + 1)));
				return new ModConditions(values.getOrDefault("require", List.of()), values.getOrDefault("conflict", List.of()));
			}
			return null;
		} catch (IOException e) {
			LOGGER.warn("Failed to read mixin class bytes: {}", className, e);
			return null;
		}
	}
	private static List<String> enumConstants(Object value) {
		if (value instanceof String[] constant) return List.of(constant[1]);
		if (!(value instanceof List<?> array)) return List.of();
		List<String> constants = new ArrayList<>(array.size());
		for (Object element : array)
			if (element instanceof String[] constant) constants.add(constant[1]);
		return constants;
	}
	private Result evaluate(String mixinClassName) {
		ModConditions condition = readModCondition(mixinClassName);
		if (condition == null) return new Result(true, null);
		List<String> overlap = condition.require().stream().filter(condition.conflict()::contains).toList();
		if (!overlap.isEmpty()) {
			LOGGER.error("Conditional Mixin {} has the same mods in require and conflict: {}", mixinClassName, overlap);
			return new Result(false, condition);
		}
		boolean applied = condition.require().stream().allMatch(id -> LoadingModList.get().getModFileById(id) != null)
			&& condition.conflict().stream().noneMatch(id -> LoadingModList.get().getModFileById(id) != null);
		return new Result(applied, condition);
	}
	private @Nullable ModConditions readModCondition(String mixinClassName) {
		var require = new ArrayList<String>();
		var conflict = new ArrayList<String>();
		var found = false;
		ModConditions own = readAnnotation(mixinClassName, true);
		if (own != null) {
			require.addAll(own.require());
			conflict.addAll(own.conflict());
			found = true;
		}
		int separator = mixinClassName.lastIndexOf('.');
		while (separator >= 0) {
			String pkg = mixinClassName.substring(0, separator);
			if (mixinPackage != null && !pkg.equals(mixinPackage) && !pkg.startsWith(mixinPackage + ".")) break;
			ModConditions fromPackage = readAnnotation(pkg + ".package-info", false);
			if (fromPackage != null) {
				require.addAll(fromPackage.require());
				conflict.addAll(fromPackage.conflict());
				found = true;
			}
			separator = pkg.lastIndexOf('.');
		}
		if (!found) return null;
		return new ModConditions(dedupe(require), dedupe(conflict));
	}
	private synchronized void record(String mixinClassName, @Nullable ModConditions condition, boolean applied) {
		String shortName = mixinPackage != null && mixinClassName.startsWith(mixinPackage + ".")
			? mixinClassName.substring(mixinPackage.length() + 1)
			: mixinClassName;
		int dot = shortName.lastIndexOf('.');
		String pkg = dot < 0 ? "" : shortName.substring(0, dot);
		String name = shortName.substring(dot + 1);
		List<String> require = condition == null ? List.of() : condition.require();
		List<String> conflict = condition == null ? List.of() : condition.conflict();
		List<String> names = groups.computeIfAbsent(new GroupKey(pkg, require, conflict, applied), key -> new ArrayList<>());
		if (!names.contains(name)) names.add(name);
	}
	private synchronized void flush() {
		if (groups.isEmpty()) return;
		var snapshot = new LinkedHashMap<>(groups);
		groups.clear();
		snapshot.forEach((key, names) -> {
			String summary = names.size() == 1 ? names.getFirst() : names.size() + " mixins";
			String conditions = key.require().isEmpty() && key.conflict().isEmpty()
				? ""
				: " (require=" + key.require() + " conflict=" + key.conflict() + ")";
			String line = "Mixin [" + key.pkg() + "] " + (key.applied() ? "applied" : "skipped") + conditions + ": " + summary;
			if (key.applied()) LOGGER.debug(line);
			else LOGGER.info(line);
		});
	}
	@Override
	public void onLoad(String mixinPackage) {
		this.mixinPackage = mixinPackage;
	}
	@Override
	public String getRefMapperConfig() {
		return null;
	}
	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		Result result = CACHE.computeIfAbsent(mixinClassName, this::evaluate);
		record(mixinClassName, result.condition(), result.applied());
		return result.applied();
	}
	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
		flush();
	}
	@Override
	public List<String> getMixins() {
		return null;
	}
	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
		flush();
	}
	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
	private record ModConditions(List<String> require, List<String> conflict) {}
	private record Result(boolean applied, @Nullable ModConditions condition) {}
	private record GroupKey(String pkg, List<String> require, List<String> conflict, boolean applied) {}
}
