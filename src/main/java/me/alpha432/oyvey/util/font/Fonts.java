/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11719
 *  net.minecraft.class_11719$class_11721
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_5348
 */
package me.alpha432.oyvey.util.font;

import java.util.Objects;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.util.font.FontRenderer;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_11719;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_5348;

public final class Fonts {
    private static final class_2583 MISANS = class_2583.field_24360.method_27704((class_11719)new class_11719.class_11721(class_2960.method_60655((String)"lalahack", (String)"misans")));

    private Fonts() {
    }

    public static class_2561 text(String value) {
        return class_2561.method_43470((String)(value == null ? "" : value)).method_10862(MISANS);
    }

    public static int width(String value) {
        return Util.mc.field_1772.method_27525((class_5348)Fonts.text(value));
    }

    public static int height() {
        Objects.requireNonNull(Util.mc.field_1772);
        return 9;
    }

    public static void draw(class_332 graphics, String value, float x, float y, int argb, boolean shadow) {
        graphics.method_51439(Util.mc.field_1772, Fonts.text(value), Math.round(x), Math.round(y), argb, shadow);
    }

    public static void drawCentred(class_332 graphics, String value, float centreX, float y, int argb, boolean shadow) {
        Fonts.draw(graphics, value, centreX - (float)Fonts.width(value) / 2.0f, y, argb, shadow);
    }

    public static String ellipsize(String value, int maxWidth) {
        int codePoint;
        int advance;
        int end;
        int size;
        if (value == null || value.isEmpty()) {
            return "";
        }
        if (Fonts.width(value) <= maxWidth) {
            return value;
        }
        int ellipsis = Fonts.width("...");
        if (maxWidth <= ellipsis) {
            return "";
        }
        int budget = maxWidth - ellipsis;
        int used = 0;
        for (end = 0; end < value.length() && used + (advance = Fonts.width(value.substring(end, end + (size = Character.charCount(codePoint = value.codePointAt(end)))))) <= budget; end += size) {
            used += advance;
        }
        return value.substring(0, end) + "...";
    }

    public static void drawSized(class_332 graphics, String value, float x, float y, float logicalSize, int argb, boolean shadow) {
        FontRenderer renderer = Fonts.sized(logicalSize);
        if (renderer == null) {
            Fonts.draw(graphics, value, x, y, argb, shadow);
            return;
        }
        renderer.drawImmediately(graphics, value, Math.round(x), Math.round(y), argb, shadow);
    }

    public static void drawSizedCentred(class_332 graphics, String value, float centreX, float y, float logicalSize, int argb, boolean shadow) {
        Fonts.drawSized(graphics, value, centreX - (float)Fonts.sizedWidth(value, logicalSize) / 2.0f, y, logicalSize, argb, shadow);
    }

    public static int sizedWidth(String value, float logicalSize) {
        FontRenderer renderer = Fonts.sized(logicalSize);
        return renderer == null ? Fonts.width(value) : renderer.width(value);
    }

    public static int sizedHeight(float logicalSize) {
        FontRenderer renderer = Fonts.sized(logicalSize);
        return renderer == null ? Fonts.height() : renderer.height();
    }

    public static FontRenderer sized(float logicalSize) {
        return OyVey.fontManager == null ? null : OyVey.fontManager.misansRenderer(logicalSize);
    }

    public static FontRenderer icons(float logicalSize) {
        return OyVey.fontManager == null ? null : OyVey.fontManager.iconRenderer(logicalSize);
    }

    public static int iconWidth(String glyph, float logicalSize) {
        FontRenderer renderer = Fonts.icons(logicalSize);
        return renderer == null ? 0 : renderer.width(glyph);
    }

    public static void icon(class_332 graphics, String glyph, float centreX, float centreY, float logicalSize, int argb) {
        FontRenderer renderer = Fonts.icons(logicalSize);
        if (renderer == null) {
            return;
        }
        renderer.drawImmediately(graphics, glyph, Math.round(centreX - (float)renderer.width(glyph) / 2.0f), Math.round(centreY - (float)renderer.height() / 2.0f), argb, false);
    }
}

