package io.github.forgestove.create_cyber_goggles.config.annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
/**
 * Marks an integer field as a color value.
 * This will display a color picker in the config GUI.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ColorValue {
	/**
	 * Whether the color includes an alpha channel.
	 *
	 * @return true if the color has alpha (ARGB), false for RGB only
	 */
	boolean hasAlpha() default false;
}
