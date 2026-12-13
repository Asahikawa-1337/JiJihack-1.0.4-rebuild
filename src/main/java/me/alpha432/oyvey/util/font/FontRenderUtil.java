/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_332
 */
package me.alpha432.oyvey.util.font;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.manager.FontManager;
import me.alpha432.oyvey.util.render.ScissorUtil;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_332;

public final class FontRenderUtil {
    private FontRenderUtil() {
    }

    private static boolean isWideScript(int codePoint) {
        return codePoint >= 11904 && codePoint <= 40959 || codePoint >= 44032 && codePoint <= 55215 || codePoint >= 63744 && codePoint <= 64255 || codePoint >= 65280 && codePoint <= 65519;
    }

    private static boolean hasWideScript(String text) {
        int codePoint;
        for (int i = 0; i < text.length(); i += Character.charCount(codePoint)) {
            codePoint = text.codePointAt(i);
            if (!FontRenderUtil.isWideScript(codePoint)) continue;
            return true;
        }
        return false;
    }

    private static void eachRun(String text, BiConsumer<String, Boolean> sink) {
        int step;
        int start = 0;
        Boolean runWide = null;
        for (int i = 0; i < text.length(); i += step) {
            int codePoint = text.codePointAt(i);
            step = Character.charCount(codePoint);
            boolean wide = FontRenderUtil.isWideScript(codePoint);
            if (runWide == null) {
                runWide = wide;
                continue;
            }
            if (wide == runWide) continue;
            sink.accept(text.substring(start, i), runWide);
            start = i;
            runWide = wide;
        }
        if (runWide != null) {
            sink.accept(text.substring(start), runWide);
        }
    }

    private static int vanillaBaseline(double y, FontManager manager) {
        int n = (int)y;
        int n2 = manager.renderer().height();
        Objects.requireNonNull(Util.mc.field_1772);
        return n + Math.round((float)(n2 - 9) / 2.0f);
    }

    public static void draw(class_332 graphics, String text, double x, double y, int color, boolean shadow) {
        FontManager manager = OyVey.fontManager;
        if (manager == null || manager.useMinecraftFont()) {
            graphics.method_51433(Util.mc.field_1772, text, (int)x, (int)y, color, shadow);
            return;
        }
        if (!FontRenderUtil.hasWideScript(text)) {
            FontRenderUtil.drawCustom(graphics, manager, text, x, y, color, shadow);
            return;
        }
        double[] cursor = new double[]{x};
        FontRenderUtil.eachRun(text, (run, wide) -> {
            if (wide.booleanValue()) {
                graphics.method_51433(Util.mc.field_1772, run, (int)cursor[0], FontRenderUtil.vanillaBaseline(y, manager), color, shadow);
                cursor[0] = cursor[0] + (double)Util.mc.field_1772.method_1727(run);
            } else {
                FontRenderUtil.drawCustom(graphics, manager, run, cursor[0], y, color, shadow);
                cursor[0] = cursor[0] + (double)manager.renderer().width((String)run);
            }
        });
    }

    private static void drawCustom(class_332 graphics, FontManager manager, String text, double x, double y, int color, boolean shadow) {
        int drawY = (int)y + Math.round(manager.customOffset());
        if (ScissorUtil.isEnabled()) {
            manager.renderer().drawImmediately(graphics, text, (int)x, drawY, color, shadow);
        } else {
            manager.renderer().draw(graphics, text, (int)x, drawY, color, shadow);
        }
    }

    public static void drawImmediately(class_332 graphics, String text, double x, double y, int color, boolean shadow) {
        FontManager manager = OyVey.fontManager;
        if (manager == null || manager.useMinecraftFont()) {
            graphics.method_51433(Util.mc.field_1772, text, (int)x, (int)y, color, shadow);
            return;
        }
        if (!FontRenderUtil.hasWideScript(text)) {
            manager.renderer().drawImmediately(graphics, text, (int)x, (int)y + Math.round(manager.customOffset()), color, shadow);
            return;
        }
        double[] cursor = new double[]{x};
        FontRenderUtil.eachRun(text, (run, wide) -> {
            if (wide.booleanValue()) {
                graphics.method_51433(Util.mc.field_1772, run, (int)cursor[0], FontRenderUtil.vanillaBaseline(y, manager), color, shadow);
                cursor[0] = cursor[0] + (double)Util.mc.field_1772.method_1727(run);
            } else {
                manager.renderer().drawImmediately(graphics, (String)run, (int)cursor[0], (int)y + Math.round(manager.customOffset()), color, shadow);
                cursor[0] = cursor[0] + (double)manager.renderer().width((String)run);
            }
        });
    }

    public static void draw(class_332 graphics, class_2561 component, double x, double y, int color, boolean shadow) {
        if (component == null) {
            return;
        }
        double[] cursor = new double[]{x};
        component.method_27658((style, text) -> {
            if (!text.isEmpty()) {
                FontRenderUtil.draw(graphics, text, cursor[0], y, FontRenderUtil.colorFor(style, color), shadow);
                cursor[0] = cursor[0] + (double)FontRenderUtil.width(text);
            }
            return Optional.empty();
        }, class_2583.field_24360);
    }

    public static int width(String text) {
        FontManager manager = OyVey.fontManager;
        if (manager == null || manager.useMinecraftFont()) {
            return Util.mc.field_1772.method_1727(text);
        }
        if (!FontRenderUtil.hasWideScript(text)) {
            return manager.renderer().width(text);
        }
        int[] total = new int[]{0};
        FontRenderUtil.eachRun(text, (run, wide) -> {
            total[0] = total[0] + (wide != false ? Util.mc.field_1772.method_1727(run) : manager.renderer().width((String)run));
        });
        return total[0];
    }

    public static int width(class_2561 component) {
        return component == null ? 0 : FontRenderUtil.width(component.getString());
    }

    public static int height() {
        int n;
        FontManager manager = OyVey.fontManager;
        if (manager == null || manager.useMinecraftFont()) {
            Objects.requireNonNull(Util.mc.field_1772);
            n = 9;
        } else {
            n = manager.renderer().height();
        }
        return n;
    }

    private static int colorFor(class_2583 style, int fallbackColor) {
        if (style.method_10973() == null) {
            return fallbackColor;
        }
        return fallbackColor & 0xFF000000 | style.method_10973().method_27716();
    }
}

