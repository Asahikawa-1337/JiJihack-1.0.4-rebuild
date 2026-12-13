/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.github.humbleui.skija.Data
 *  io.github.humbleui.skija.Font
 *  io.github.humbleui.skija.FontEdging
 *  io.github.humbleui.skija.FontStyle
 *  io.github.humbleui.skija.Typeface
 */
package me.alpha432.oyvey.util.render.skia;

import io.github.humbleui.skija.Data;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontEdging;
import io.github.humbleui.skija.FontStyle;
import io.github.humbleui.skija.Typeface;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.client.FontModule;

public final class SkiaFonts {
    private static final String FONT_DIR = "assets/lalahack/font/";
    private static final String ICON_FONT_PATH = "next/material-symbols-rounded-fill.ttf";
    private static final Map<String, Typeface> TYPEFACES = new ConcurrentHashMap<String, Typeface>();
    private static final Map<String, Font> FONTS = new ConcurrentHashMap<String, Font>();

    private SkiaFonts() {
    }

    public static Font font(float scale) {
        String path = SkiaFonts.currentPath();
        int px = Math.max(6, Math.round(SkiaFonts.logicalSize() * scale));
        return FONTS.computeIfAbsent(path + "@" + px, ignored -> SkiaFonts.make(path, px));
    }

    public static Font iconFontAt(int sizePx) {
        int px = Math.max(6, sizePx);
        return FONTS.computeIfAbsent("icon@" + px, ignored -> SkiaFonts.make(ICON_FONT_PATH, px));
    }

    public static Typeface typeface() {
        return SkiaFonts.typeface(SkiaFonts.currentPath());
    }

    public static Typeface typeface(String resourcePath) {
        Typeface typeface = TYPEFACES.computeIfAbsent(resourcePath, SkiaFonts::load);
        if (typeface != null) {
            return typeface;
        }
        typeface = TYPEFACES.computeIfAbsent("<system>", ignored -> Typeface.makeFromName((String)"Segoe UI", (FontStyle)FontStyle.NORMAL));
        if (typeface != null) {
            return typeface;
        }
        return TYPEFACES.values().stream().filter(Objects::nonNull).findFirst().orElseThrow(() -> new IllegalStateException("No Skia typeface available; assets/lalahack/font is broken"));
    }

    private static Font make(String path, int px) {
        Font font = new Font(SkiaFonts.typeface(path), (float)px);
        font.setSubpixel(true);
        font.setEdging(FontEdging.ANTI_ALIAS);
        return font;
    }

    public static String currentPath() {
        FontModule module = SkiaFonts.fontModule();
        return module == null ? FontModule.Mode.MISANS.path() : module.mode.getValue().path();
    }

    private static float logicalSize() {
        FontModule module = SkiaFonts.fontModule();
        return module == null ? 9.0f : module.sizeMode.getValue().pixels(module.size.getValue().floatValue());
    }

    private static FontModule fontModule() {
        if (OyVey.moduleManager == null) {
            return null;
        }
        return OyVey.moduleManager.getModuleByClass(FontModule.class);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static Typeface load(String resourcePath) {
        try (InputStream in = SkiaFonts.class.getClassLoader().getResourceAsStream(FONT_DIR + resourcePath);){
            if (in == null) {
                Typeface typeface2 = null;
                return typeface2;
            }
            Typeface typeface = Typeface.makeFromData((Data)Data.makeFromBytes((byte[])in.readAllBytes()));
            return typeface;
        }
        catch (Exception e) {
            return null;
        }
    }
}

