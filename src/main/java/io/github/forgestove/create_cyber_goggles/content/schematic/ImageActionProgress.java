package io.github.forgestove.create_cyber_goggles.content.schematic;
import com.demonwav.mcdev.annotations.Translatable;
import io.github.forgestove.create_cyber_goggles.CCG;
import io.github.forgestove.create_cyber_goggles.foundation.lang.CCGLang;
import io.github.forgestove.create_cyber_goggles.foundation.util.ClientUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicReference;
public enum ImageActionProgress {
	EXPORTED("exported", 1F, Type.FINAL, SchematicLang.LIGHT_GREEN),
	EXPORT_FAILED("exportFailed", 1F, Type.FAIL, SchematicLang.ERROR_PRIMARY),
	RENDER_FAILED("renderFailed", 1F, Type.FAIL, SchematicLang.ERROR_PRIMARY),
	EXPORTING("exporting", 0.8F),
	RENDERING("rendering", 0.4F),
	BAKING("baking", 0F),
	INACTIVE(0F);
	private static final int BAR_SEGMENTS = 10;
	private static final long LINGER_MILLIS = 1500L;
	private static final ProgressState INACTIVE_STATE = new ProgressState(INACTIVE, "");
	private static final AtomicReference<ProgressState> PROGRESS_STATE = new AtomicReference<>(INACTIVE_STATE);
	public final float fraction;
	public final int barColor;
	public final Type type;
	public final String messageKey;
	ImageActionProgress(float fraction) {
		messageKey = "";
		this.fraction = Math.clamp(fraction, 0F, 1F);
		barColor = SchematicLang.LIGHT_BLUE;
		type = Type.INTERMEDIATE;
	}
	ImageActionProgress(@Translatable(prefix = CCG.ID + ".message.actionProgress.", foldMethod = true) String messageKey, float fraction) {
		this(messageKey, fraction, Type.INTERMEDIATE, SchematicLang.LIGHT_BLUE);
	}
	ImageActionProgress(
		@Translatable(prefix = CCG.ID + ".message.actionProgress.", foldMethod = true) String messageKey,
		float fraction,
		Type type,
		int barColor
	) {
		this.messageKey = messageKey;
		this.fraction = Math.clamp(fraction, 0F, 1F);
		this.barColor = barColor;
		this.type = type;
	}
	public static void start(@NotNull String fileName) {
		PROGRESS_STATE.set(new ProgressState(BAKING, fileName));
	}
	public static void setState(ImageActionProgress progress) {
		ProgressState progressState = PROGRESS_STATE.get();
		String fileName = progressState.fileName;
		if (fileName == null) throw new NullPointerException("Failed to set intermediary progress state. Image file name cannot be null.");
		if (progress.type == Type.INTERMEDIATE) PROGRESS_STATE.set(new ProgressState(progress, fileName));
		else PROGRESS_STATE.set(new ProgressState(progress, fileName, now() + LINGER_MILLIS));
	}
	private static long now() {
		return System.currentTimeMillis();
	}
	public static void cancel() {
		PROGRESS_STATE.set(INACTIVE_STATE);
	}
	public static void onClientTick(Post ignoredEvent) {
		ProgressState state = PROGRESS_STATE.get();
		ImageActionProgress progress = state.progress;
		Player player = ClientUtil.mc.player;
		if (progress == INACTIVE) return;
		if (progress.type != Type.INTERMEDIATE && now() >= state.clearAt) {
			PROGRESS_STATE.compareAndSet(state, INACTIVE_STATE);
			return;
		}
		if (player != null) player.displayClientMessage(buildMessage(state), true);
	}
	private static Component buildMessage(ProgressState state) {
		ImageActionProgress progress = state.progress;
		float clamped = Math.clamp(progress.fraction, 0F, 1F);
		int filled = Math.round(clamped * BAR_SEGMENTS);
		var bar = new StringBuilder();
		for (var i = 0; i < BAR_SEGMENTS; i++) bar.append(i < filled ? '█' : '▒');
		boolean failed = progress.type == Type.FAIL;
		MutableComponent message = CCGLang.translateDirect("message.actionProgress." + progress.messageKey, state.fileName)
			.withColor(failed ? SchematicLang.ERROR_DARKER : SchematicLang.DARK_BLUE)
			.append(Component.literal(" " + bar).withStyle(Style.EMPTY.withColor(progress.barColor)));
		if (!failed) message.append(Component.literal(" " + Math.round(clamped * 100F) + "%").withColor(SchematicLang.LIGHT_BLUE));
		return message;
	}
	public enum Type {
		FINAL,
		FAIL,
		INTERMEDIATE
	}
	record ProgressState(ImageActionProgress progress, String fileName, long clearAt) {
		ProgressState(ImageActionProgress progress, String fileName) {
			this(progress, fileName, 0);
		}
	}
}
