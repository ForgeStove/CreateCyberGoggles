package io.github.forgestove.create_cyber_goggles.api;
import io.github.forgestove.create_cyber_goggles.content.goggles.tooltip.ItemTooltip;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
/** 标记 {@link TooltipRenderer} 实现类，使得 {@link ItemTooltip} 通过 NeoForge ASM 扫描自动发现并注册 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface AutoTooltipRenderer {}
