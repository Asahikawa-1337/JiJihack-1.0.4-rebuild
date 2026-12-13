/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.manager;

import java.awt.Font;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.client.FontModule;
import me.alpha432.oyvey.util.font.FontRenderer;
import net.minecraft.class_310;

public class FontManager {
    private static final String FONT_DIR = "assets/lalahack/font/";
    private static final String FALLBACK_FONT = "next/mi-sans-regular.ttf";
    private static final String ICON_FONT = "next/material-symbols-rounded-fill.ttf";
    public static final float WORLD_FONT_OVERSAMPLE = 4.0f;
    private final Map<String, Font> fonts = new ConcurrentHashMap<String, Font>();
    private final Map<String, FontRenderer> renderers = new ConcurrentHashMap<String, FontRenderer>();
    private FontModule.Mode lastMode;
    private int lastPhysicalSize;
    private FontRenderer lastRenderer;

    public void init() {
        this.fonts.computeIfAbsent("default.ttf", this::load);
        this.fonts.computeIfAbsent("jura-light.ttf", this::load);
        this.fonts.computeIfAbsent("lexenddeca-regular.ttf", this::load);
        this.fonts.computeIfAbsent(FALLBACK_FONT, this::load);
        this.fonts.computeIfAbsent("next/google-sans-regular.ttf", this::load);
        this.fonts.computeIfAbsent("next/google-sans-medium.ttf", this::load);
        this.fonts.computeIfAbsent("next/google-sans-semibold.ttf", this::load);
        this.fonts.computeIfAbsent("next/google-sans-bold.ttf", this::load);
        this.fonts.computeIfAbsent("next/harmony.ttf", this::load);
        this.fonts.computeIfAbsent("next/lira.ttf", this::load);
        this.fonts.computeIfAbsent("next/regular.otf", this::load);
        this.fonts.computeIfAbsent("next/regular_medium.otf", this::load);
        this.fonts.computeIfAbsent("next/regular_semi.otf", this::load);
        this.fonts.computeIfAbsent("next/regular_bold.otf", this::load);
        this.fonts.computeIfAbsent("next/minecraft-regular.ttf", this::load);
        this.fonts.computeIfAbsent("next/minecraft-bold.otf", this::load);
        this.fonts.computeIfAbsent("next/minecraft-italic.otf", this::load);
    }

    public Font get(String fileName, float size) {
        Font font = this.fonts.computeIfAbsent(fileName, this::load);
        if (font == null) {
            return new Font("SansSerif", 0, Math.round(size));
        }
        return font.deriveFont(size);
    }

    public FontRenderer renderer() {
        FontModule module = this.getFontModule();
        return this.renderer(module, FontManager.logicalSize(module));
    }

    public FontRenderer worldRenderer() {
        FontModule module = this.getFontModule();
        return this.renderer(module, FontManager.logicalSize(module) * 4.0f);
    }

    public FontRenderer renderer(float logicalSize) {
        return this.renderer(this.getFontModule(), logicalSize);
    }

    public FontRenderer misansRenderer(float logicalSize) {
        int physicalSize = this.physicalFontSize(logicalSize);
        return this.renderers.computeIfAbsent("misans_pinned_" + physicalSize, ignored -> {
            Font misans = this.get(FontModule.Mode.MISANS.path(), physicalSize);
            return new FontRenderer(misans, misans, "misans_pinned", physicalSize);
        });
    }

    public FontRenderer iconRenderer(float logicalSize) {
        int physicalSize = this.physicalFontSize(logicalSize);
        return this.renderers.computeIfAbsent("icons_" + physicalSize, ignored -> {
            Font icons = this.get(ICON_FONT, physicalSize);
            return new FontRenderer(icons, icons, "icons", physicalSize);
        });
    }

    private FontRenderer renderer(FontModule module, float logicalSize) {
        FontModule.Mode mode = module == null ? FontModule.Mode.MISANS : module.mode.getValue();
        String file = mode.path();
        int physicalSize = this.physicalFontSize(logicalSize);
        if (mode == this.lastMode && physicalSize == this.lastPhysicalSize && this.lastRenderer != null) {
            return this.lastRenderer;
        }
        String key = mode.name().toLowerCase() + "_" + physicalSize;
        FontRenderer result = this.renderers.computeIfAbsent(key, ignored -> {
            Font primary = this.get(file, physicalSize);
            Font fallback = this.get(FALLBACK_FONT, physicalSize);
            return new FontRenderer(primary, fallback, mode.name().toLowerCase(), physicalSize);
        });
        this.lastMode = mode;
        this.lastPhysicalSize = physicalSize;
        this.lastRenderer = result;
        return result;
    }

    public boolean useMinecraftFont() {
        FontModule module = this.getFontModule();
        return module == null || !module.isEnabled();
    }

    public float offset() {
        FontModule module = this.getFontModule();
        if (module == null || !module.isEnabled()) {
            return 0.0f;
        }
        return module.offset.getValue().floatValue();
    }

    public float customOffset() {
        FontModule module = this.getFontModule();
        return module == null ? 0.0f : module.offset.getValue().floatValue();
    }

    private FontModule getFontModule() {
        if (OyVey.moduleManager == null) {
            return null;
        }
        return OyVey.moduleManager.getModuleByClass(FontModule.class);
    }

    private static float logicalSize(FontModule module) {
        return module == null ? 9.0f : module.sizeMode.getValue().pixels(module.size.getValue().floatValue());
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private Font load(String fileName) {
        try (InputStream stream = FontManager.class.getClassLoader().getResourceAsStream(FONT_DIR + fileName);){
            if (stream == null) {
                Font font2 = null;
                return font2;
            }
            Font font = Font.createFont(0, stream);
            return font;
        }
        catch (Exception ignored) {
            return null;
        }
    }

    private int physicalFontSize(float logicalSize) {
        double guiScale = class_310.method_1551().method_22683().method_4495();
        return Math.max(8, Math.min(96, Math.round(logicalSize * (float)Math.max(1.0, guiScale))));
    }
}

