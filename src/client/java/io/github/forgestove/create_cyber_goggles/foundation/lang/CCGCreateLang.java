package io.github.forgestove.create_cyber_goggles.foundation.lang;
import com.demonwav.mcdev.annotations.Translatable;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.NonNull;
public class CCGCreateLang {
	public static @NonNull LangBuilder translate(
		@Translatable(prefix = Create.ID + '.', foldMethod = true) String langKey,
		Object... args
	) {
		return CreateLang.translate(langKey, args);
	}
	public static @NonNull MutableComponent translateDirect(
		@Translatable(prefix = Create.ID + '.', foldMethod = true) String langKey,
		Object... args
	) {
		return CreateLang.translateDirect(langKey, args);
	}
	public static @NonNull LangBuilder builder() {
		return CreateLang.builder();
	}
	public static @NonNull LangBuilder number(double number) {
		return CreateLang.number(number);
	}
	public static @NonNull LangBuilder text(String text) {
		return CreateLang.text(text);
	}
}
