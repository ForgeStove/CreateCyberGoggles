package io.github.forgestove.create_cyber_goggles.content.schematic;
import com.simibubi.create.foundation.utility.CreatePaths;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
public class SchematicFolderUtil {
	private static final String ROOT = "";
	private static String selectedFolder = ROOT;
	public static synchronized String getSelectedFolder() {
		return selectedFolder;
	}
	public static synchronized void setSelectedFolder(String folder) {
		String normalized = normalize(folder);
		Path selectedDir = CreatePaths.SCHEMATICS_DIR.resolve(normalized).normalize();
		if (!selectedDir.startsWith(CreatePaths.SCHEMATICS_DIR) || !Files.isDirectory(selectedDir)) {
			selectedFolder = ROOT;
			return;
		}
		selectedFolder = normalized;
	}
	private static String normalize(String folder) {
		if (folder == null) return ROOT;
		String normalized = folder.replace('\\', '/').trim();
		if (normalized.isEmpty() || normalized.equals(".")) return ROOT;
		while (normalized.startsWith("/")) normalized = normalized.substring(1);
		return normalized;
	}
	public static synchronized Path getSelectedDirectory() {
		Path selectedDir = CreatePaths.SCHEMATICS_DIR.resolve(selectedFolder).normalize();
		if (!selectedDir.startsWith(CreatePaths.SCHEMATICS_DIR) || !Files.isDirectory(selectedDir)) {
			selectedFolder = ROOT;
			return CreatePaths.SCHEMATICS_DIR;
		}
		return selectedDir;
	}
	public static List<String> listSelectableFolders() {
		List<String> folders = new ArrayList<>();
		folders.add(ROOT);
		try (Stream<@NotNull Path> paths = Files.walk(CreatePaths.SCHEMATICS_DIR)) {
			paths.filter(Files::isDirectory)
				.filter(path -> !path.equals(CreatePaths.SCHEMATICS_DIR))
				.filter(SchematicFolderUtil::hasDirectSchematic)
				.map(CreatePaths.SCHEMATICS_DIR::relativize)
				.map(Path::toString)
				.map(path -> path.replace('\\', '/'))
				.filter(path -> !path.equalsIgnoreCase("uploaded") && !path.startsWith("uploaded/"))
				.sorted(Comparator.naturalOrder())
				.forEach(folders::add);
		} catch (IOException ignored) {
		}
		return folders;
	}
	private static boolean hasDirectSchematic(Path folder) {
		try (Stream<@NotNull Path> children = Files.list(folder)) {
			return children.anyMatch(path -> !Files.isDirectory(path) && path.getFileName().toString().endsWith(".nbt"));
		} catch (IOException ignored) {
			return false;
		}
	}
	public static @NotNull String normalizeUploadName(String schematic) {
		String normalized = schematic == null ? "" : schematic.replace('\\', '/').trim();
		while (normalized.startsWith("/")) normalized = normalized.substring(1);
		if (normalized.isEmpty() || normalized.endsWith("/")) normalized = normalized + "upload.nbt";
		if (!normalized.endsWith(".nbt")) normalized = normalized + ".nbt";
		var encoded = new StringBuilder(normalized.length());
		for (var i = 0; i < normalized.length(); i++) {
			char c = normalized.charAt(i);
			if (c == '%' || c < 0x20 || "\"/:*<>?\\|".indexOf(c) >= 0) encoded.append(String.format("%%%02X", (int) c));
			else encoded.append(c);
		}
		return encoded.toString();
	}
	private static @Nullable String decodeUploadName(String uploadName) {
		var decoded = new StringBuilder(uploadName.length());
		for (var i = 0; i < uploadName.length(); i++) {
			char c = uploadName.charAt(i);
			if (c != '%') {
				decoded.append(c);
				continue;
			}
			if (i + 2 >= uploadName.length()) return null;
			try {
				decoded.append((char) Integer.parseInt(uploadName.substring(i + 1, i + 3), 16));
			} catch (NumberFormatException e) {
				return null;
			}
			i += 2;
		}
		return decoded.toString();
	}
	public static @NotNull String displayUploadName(String uploadName) {
		String raw = uploadName == null ? "" : uploadName;
		String decoded = decodeUploadName(raw);
		return decoded == null ? raw : decoded;
	}
	private static @NotNull String legacyUploadName(String schematic) {
		String normalized = schematic == null ? "" : schematic.replace('\\', '/').trim();
		if (normalized.isEmpty()) return "upload.nbt";
		int slash = normalized.lastIndexOf('/');
		String dir = slash >= 0 ? normalized.substring(0, slash) : "";
		String file = slash >= 0 ? normalized.substring(slash + 1) : normalized;
		if (file.isEmpty()) file = "upload.nbt";
		dir = dir.replaceAll("[\\\\/:*?\"<>|]+", "_");
		file = file.replaceAll("[\\\\/:*?\"<>|]+", "_");
		String uploadName = dir.isEmpty() ? file : dir + "_" + file;
		if (!uploadName.endsWith(".nbt")) return uploadName + ".nbt";
		return uploadName;
	}
	public static @Nullable Path resolveUploadPath(String uploadName) {
		String normalized = uploadName == null ? "" : uploadName.replace('\\', '/').trim();
		if (normalized.isEmpty()) return null;
		String decoded = decodeUploadName(normalized);
		if (decoded != null) {
			Path direct = CreatePaths.SCHEMATICS_DIR.resolve(decoded).normalize();
			if (direct.startsWith(CreatePaths.SCHEMATICS_DIR) && Files.isRegularFile(direct)) return direct;
		}
		try (Stream<@NotNull Path> paths = Files.walk(CreatePaths.SCHEMATICS_DIR)) {
			return paths.filter(Files::isRegularFile)
				.filter(path -> path.getFileName().toString().endsWith(".nbt"))
				.filter(path -> legacyUploadName(CreatePaths.SCHEMATICS_DIR.relativize(path).toString()).equals(normalized))
				.findFirst()
				.orElse(null);
		} catch (IOException ignored) {
			return null;
		}
	}
}
