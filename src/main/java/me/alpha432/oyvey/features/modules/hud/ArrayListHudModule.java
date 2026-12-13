/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.github.humbleui.skija.Font
 *  net.minecraft.class_1041
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import io.github.humbleui.skija.Font;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import me.alpha432.oyvey.util.render.skia.SkiaFonts;
import me.alpha432.oyvey.util.render.skia.SkiaRuntime;
import me.alpha432.oyvey.util.render.skia.SkiaTextGlow;
import net.minecraft.class_1041;
import org.joml.Vector2f;

public final class ArrayListHudModule
extends HudModule {
    private static final long ANIMATION_MS = 180L;
    private static final float MIN_FADE_OPACITY = 0.25f;
    public final Setting<ColorMode> colorMode = this.mode("ColorMode", ColorMode.ASTOLFO);
    public final Setting<Color> color = this.color("Color", new Color(98, 228, 228, 255));
    public final Setting<Color> secondColor = this.color("SecondColor", new Color(116, 222, 222, 115));
    public final Setting<Double> rainbowSpeed = this.num("RainbowSpeed", Double.valueOf(3.5000000000000004), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Double> fadeSpeed = this.num("FadeSpeed", Double.valueOf(0.6), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Double> doubleSpeed = this.num("DoubleSpeed", Double.valueOf(0.8), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<AnimationMode> animationMode = this.mode("AnimationMode", AnimationMode.SLIDE);
    public final Setting<Double> spacing = this.num("Spacing", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.5);
    public final Setting<Boolean> rect = this.bool("Rect", true);
    public final Setting<Double> rectWidth = this.num("RectWidth", Double.valueOf(1.0), Double.valueOf(0.5), Double.valueOf(5.0), 0.5);
    public final Setting<Boolean> glow = this.bool("Glow", true);
    public final Setting<Double> glowRadius = this.num("GlowRadius", Double.valueOf(3.0), Double.valueOf(1.0), Double.valueOf(16.0), 0.5);
    public final Setting<Double> glowIntensity = this.num("GlowIntensity", Double.valueOf(0.5), Double.valueOf(0.1), Double.valueOf(3.0), 0.1);
    public final Setting<Boolean> glowMatchText = this.bool("GlowMatchText", true);
    public final Setting<Color> glowColor = this.color("GlowColor", new Color(255, 255, 255, 160));
    public final Setting<SuffixColorMode> suffixColorMode = this.mode("SuffixColorMode", SuffixColorMode.CUSTOM);
    public final Setting<Color> suffixColor = this.color("SuffixColor", new Color(170, 170, 170, 255));
    public final Setting<Boolean> background = this.bool("Background", true);
    public final Setting<Color> bgColor = this.color("BgColor", new Color(0, 0, 0, 97));
    public final Setting<Double> bgRadius = this.num("BgRadius", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(12.0), 0.5);
    public final Setting<Boolean> blur = this.bool("Blur", true);
    public final Setting<Integer> blurRadius = this.num("BlurRadius", 8, 1, 20);
    public final Setting<Boolean> bloom = this.bool("Bloom", true);
    public final Setting<Color> bloomColor = this.color("BloomColor", new Color(10, 11, 12, 255));
    public final Setting<Integer> bloomRadius = this.num("BloomRadius", 11, 2, 24);
    private final Map<Module, Entry> entries = new IdentityHashMap<Module, Entry>();
    private final Set<String> reportedRenderFailures = ConcurrentHashMap.newKeySet();

    public ArrayListHudModule() {
        super("ArrayList", "Displays enabled modules from longest name to shortest.", 64.0f, 10.0f);
        this.pos.setValueNoEvent(new Vector2f(0.9458333f, 0.087037034f));
        this.secondColor.setVisibility(value -> this.colorMode.getValue() == ColorMode.DOUBLE);
        this.rainbowSpeed.setVisibility(value -> this.colorMode.getValue() == ColorMode.RAINBOW || this.colorMode.getValue() == ColorMode.ASTOLFO);
        this.fadeSpeed.setVisibility(value -> this.colorMode.getValue() == ColorMode.FADE);
        this.doubleSpeed.setVisibility(value -> this.colorMode.getValue() == ColorMode.DOUBLE);
        this.rectWidth.setVisibility(value -> this.rect.getValue());
        this.glowRadius.setParent(this.glow);
        this.glowIntensity.setParent(this.glow);
        this.glowMatchText.setParent(this.glow);
        this.glowColor.setVisibility(value -> this.glow.getValue() != false && this.glowMatchText.getValue() == false);
        this.suffixColor.setVisibility(value -> this.suffixColorMode.getValue() == SuffixColorMode.CUSTOM);
        this.bgColor.setParent(this.background);
        this.bgRadius.setParent(this.background);
        this.blur.setParent(this.background);
        this.blurRadius.setParent(this.blur);
        this.bloom.setParent(this.background);
        this.bloomColor.setParent(this.bloom);
        this.bloomRadius.setParent(this.bloom);
    }

    @Override
    protected boolean isRightAligned() {
        return true;
    }

    @Override
    protected void render(Render2DEvent event) {
        boolean skiaPath;
        float rWidth;
        List<Entry> visible = this.collectEntries();
        int lineHeight = FontRenderUtil.height();
        float rowSpacing = this.spacing.getValue().floatValue();
        float rowHeight = (float)lineHeight + rowSpacing;
        float f = rWidth = this.rect.getValue() != false ? this.rectWidth.getValue().floatValue() : 0.0f;
        if (visible.isEmpty() && ArrayListHudModule.mc.field_1755 instanceof HudEditorScreen) {
            String preview = "ArrayList";
            this.setWidth(FontRenderUtil.width(preview) + (int)Math.ceil(rWidth + 2.0f));
            this.setHeight((int)Math.ceil(rowHeight));
            super.render(event);
            FontRenderUtil.draw(event.getContext(), preview, (double)this.getX(), (double)this.getY(), this.color.getValue().getRGB(), true);
            if (this.rect.getValue().booleanValue()) {
                float right = this.getX() + (float)FontRenderUtil.width(preview) + 2.0f;
                event.getContext().method_25294((int)right, (int)this.getY(), (int)(right + rWidth), (int)(this.getY() + (float)lineHeight), this.color.getValue().getRGB());
            }
            return;
        }
        boolean bl = skiaPath = SkiaRuntime.isAvailable() && (this.glow.getValue() != false || this.background.getValue() != false);
        if (skiaPath && this.renderModern(event, visible, lineHeight, rowHeight, rWidth)) {
            return;
        }
        this.renderLegacy(event, visible, lineHeight, rowHeight, rWidth);
    }

    private boolean renderModern(Render2DEvent event, List<Entry> visible, int lineHeight, float rowHeight, float rWidth) {
        try {
            class_1041 window = mc.method_22683();
            float scale = (float)window.method_4489() / (float)window.method_4486();
            if (scale <= 0.0f) {
                return false;
            }
            Font font = SkiaFonts.font(scale);
            float invScale = 1.0f / scale;
            float glowRadiusPx = this.glow.getValue() != false ? this.glowRadius.getValue().floatValue() : 0.0f;
            float intensity = this.glow.getValue() != false ? this.glowIntensity.getValue().floatValue() : 0.0f;
            float insetX = 3.0f;
            float rectAllowance = this.rect.getValue() != false ? rWidth + 2.0f : 0.0f;
            float fontOffset = OyVey.fontManager != null ? OyVey.fontManager.offset() : 0.0f;
            int maxTextWidth = 0;
            for (Entry entry : visible) {
                maxTextWidth = Math.max(maxTextWidth, Math.round(font.measureTextWidth(entry.text) * invScale));
            }
            float x = this.getX();
            float y = this.getY();
            float contentWidth = (float)maxTextWidth + rectAllowance;
            this.setWidth(Math.round(contentWidth));
            this.setHeight(Math.max(lineHeight, Math.round(rowHeight * (float)visible.size())));
            super.render(event);
            float right = x + contentWidth - rectAllowance;
            int customGlow = this.glowColor.getValue().getRGB();
            ArrayList<RowLayout> rows = new ArrayList<RowLayout>(visible.size());
            int firstDrawn = -1;
            int lastDrawn = -1;
            float rowY = y;
            for (Entry entry : visible) {
                if (entry.progress > 0.001f) {
                    float textWidth = font.measureTextWidth(entry.text) * invScale;
                    float layoutX = right - textWidth;
                    int alpha = 255;
                    if (this.animationMode.getValue() == AnimationMode.FADE) {
                        alpha = Math.round(255.0f * entry.progress);
                    }
                    int textColor = ArrayListHudModule.withAlpha(this.colorFor(rows.size()), alpha);
                    rows.add(new RowLayout(entry, textWidth, layoutX, alpha, textColor));
                    if (firstDrawn == -1) {
                        firstDrawn = rows.size() - 1;
                    }
                    lastDrawn = rows.size() - 1;
                }
                rowY += rowHeight;
            }
            if (this.background.getValue().booleanValue() && !rows.isEmpty()) {
                Color bgColorValue = this.bgColor.getValue();
                float cornerRadius = this.bgRadius.getValue().floatValue();
                rowY = y;
                List<StrinovaBlur.BloomRect> bloomRects = this.bloom.getValue() != false ? new ArrayList<StrinovaBlur.BloomRect>(rows.size()) : List.of();
                for (int index = 0; index < rows.size(); ++index) {
                    RowLayout row = (RowLayout)rows.get(index);
                    int bgAlpha = Math.round((float)bgColorValue.getAlpha() * ((float)row.alpha() / 255.0f));
                    int bgArgb = ArrayListHudModule.withAlpha(bgColorValue.getRGB(), bgAlpha);
                    float bgX = row.layoutX() - insetX;
                    float bgWidth = row.textWidth() + rectAllowance + insetX + (this.rect.getValue() != false ? 0.0f : 2.0f);
                    float topLeft = cornerRadius;
                    float topRight = index == firstDrawn ? cornerRadius : 0.0f;
                    float bottomRight = index == lastDrawn ? cornerRadius : 0.0f;
                    float bottomLeft = cornerRadius;
                    if (this.blur.getValue().booleanValue()) {
                        StrinovaBlur.drawRoundedRectCorners(event.getContext(), this.blurRadius.getValue(), bgX, rowY, bgWidth, rowHeight, topLeft, topRight, bottomRight, bottomLeft, bgArgb);
                    } else {
                        RoundedRect.fillCorners(event.getContext(), bgX, rowY, bgWidth, rowHeight, topLeft, topRight, bottomRight, bottomLeft, bgArgb);
                    }
                    if (bloomRects instanceof ArrayList) {
                        List<StrinovaBlur.BloomRect> list = bloomRects;
                        list.add(new StrinovaBlur.BloomRect(bgX, rowY, bgWidth, rowHeight, topLeft, topRight, bottomRight, bottomLeft));
                    }
                    rowY += rowHeight;
                }
                if (!bloomRects.isEmpty()) {
                    StrinovaBlur.drawBloom(event.getContext(), this.bloomRadius.getValue(), this.bloomColor.getValue().getRGB(), bloomRects);
                }
            }
            rowY = y;
            for (int index = 0; index < rows.size(); ++index) {
                RowLayout row = (RowLayout)rows.get(index);
                float tx = row.layoutX();
                if (this.animationMode.getValue() == AnimationMode.SLIDE) {
                    tx += row.textWidth() * (1.0f - row.entry().progress);
                }
                int textColor = row.textColor();
                if (this.rect.getValue().booleanValue()) {
                    int barGlow = this.glowMatchText.getValue() != false ? textColor : ArrayListHudModule.withAlpha(customGlow, row.alpha());
                    SkiaTextGlow.drawBar(event.getContext(), right + 2.0f, rowY, rWidth, lineHeight, rWidth * 0.5f, textColor, barGlow, glowRadiusPx, intensity, scale);
                }
                if (this.glow.getValue().booleanValue()) {
                    int nameGlow = this.glowMatchText.getValue() != false ? textColor : ArrayListHudModule.withAlpha(customGlow, row.alpha());
                    int suffixArgb = this.suffixColorMode.getValue() == SuffixColorMode.CUSTOM ? ArrayListHudModule.withAlpha(this.suffixColor.getValue().getRGB(), row.alpha()) : textColor;
                    int suffixGlow = this.glowMatchText.getValue() != false ? suffixArgb : ArrayListHudModule.withAlpha(customGlow, row.alpha());
                    float glyphTop = SkiaTextGlow.glyphTop(font, scale, rowY, lineHeight, fontOffset);
                    float cursor = tx;
                    SkiaTextGlow.drawText(event.getContext(), row.entry().name, cursor, glyphTop, textColor, nameGlow, glowRadiusPx, intensity, scale);
                    if (row.entry().suffix != null) {
                        SkiaTextGlow.drawText(event.getContext(), row.entry().suffix, cursor += font.measureTextWidth(row.entry().name) * invScale, glyphTop, suffixArgb, suffixGlow, glowRadiusPx, intensity, scale);
                    }
                } else {
                    int suffixArgb = this.suffixColorMode.getValue() == SuffixColorMode.CUSTOM ? ArrayListHudModule.withAlpha(this.suffixColor.getValue().getRGB(), row.alpha()) : textColor;
                    float cursor = tx;
                    FontRenderUtil.draw(event.getContext(), row.entry().name, (double)cursor, (double)(rowY + fontOffset), textColor, true);
                    if (row.entry().suffix != null) {
                        FontRenderUtil.draw(event.getContext(), row.entry().suffix, (double)(cursor += (float)FontRenderUtil.width(row.entry().name)), (double)(rowY + fontOffset), suffixArgb, true);
                    }
                }
                rowY += rowHeight;
            }
            return true;
        }
        catch (Throwable t) {
            if (this.reportedRenderFailures.add(t.toString())) {
                OyVey.LOGGER.warn("ArrayList modern path failed, falling back to legacy rendering", t);
            }
            return false;
        }
    }

    private void renderLegacy(Render2DEvent event, List<Entry> visible, int lineHeight, float rowHeight, float rWidth) {
        int maxTextWidth = 0;
        for (Entry entry : visible) {
            maxTextWidth = Math.max(maxTextWidth, FontRenderUtil.width(entry.text));
        }
        this.setWidth(maxTextWidth + (this.rect.getValue() != false ? (int)Math.ceil(rWidth + 2.0f) : 0));
        this.setHeight(Math.max(lineHeight, (int)Math.ceil(rowHeight * (float)visible.size())));
        super.render(event);
        float y = this.getY();
        float right = this.getX() + this.getWidth() - (this.rect.getValue() != false ? rWidth + 2.0f : 0.0f);
        for (int index = 0; index < visible.size(); ++index) {
            Entry entry = visible.get(index);
            int textWidth = FontRenderUtil.width(entry.text);
            float progress = entry.progress;
            float x = right - (float)textWidth;
            int alpha = 255;
            switch (this.animationMode.getValue().ordinal()) {
                case 1: {
                    alpha = Math.round(255.0f * progress);
                    break;
                }
                case 2: {
                    x += (float)textWidth * (1.0f - progress);
                    break;
                }
            }
            if (progress > 0.001f) {
                int currentColor = ArrayListHudModule.withAlpha(this.colorFor(index), alpha);
                if (this.background.getValue().booleanValue()) {
                    int bgAlpha = Math.round((float)this.bgColor.getValue().getAlpha() * ((float)alpha / 255.0f));
                    int currentBg = ArrayListHudModule.withAlpha(this.bgColor.getValue().getRGB(), bgAlpha);
                    event.getContext().method_25294((int)(x - 2.0f), (int)y, (int)(right + (this.rect.getValue() != false ? rWidth + 2.0f : 0.0f)), (int)(y + (float)lineHeight), currentBg);
                }
                FontRenderUtil.draw(event.getContext(), entry.text, (double)x, (double)y, currentColor, true);
                if (this.rect.getValue().booleanValue()) {
                    float rectX = right + 2.0f;
                    event.getContext().method_25294((int)rectX, (int)y, (int)(rectX + rWidth), (int)(y + (float)lineHeight), currentColor);
                }
            }
            y += rowHeight;
        }
    }

    private List<Entry> collectEntries() {
        long now = System.currentTimeMillis();
        if (OyVey.moduleManager == null) {
            return List.of();
        }
        for (Module module : OyVey.moduleManager.getModules()) {
            if (module == this) continue;
            Entry entry2 = this.entries.computeIfAbsent(module, Entry::new);
            entry2.updateText(module);
            entry2.update(module.isEnabled() && module.isDrawn() && !module.hidden, this.animationMode.getValue(), now);
        }
        this.entries.entrySet().removeIf(entry -> entry.getKey() == this || !OyVey.moduleManager.getModules().contains(entry.getKey()) || !((Entry)entry.getValue()).active && ((Entry)entry.getValue()).progress <= 0.001f);
        ArrayList<Entry> result = new ArrayList<Entry>();
        for (Entry entry2 : this.entries.values()) {
            if (!entry2.active && !(entry2.progress > 0.001f)) continue;
            result.add(entry2);
        }
        result.sort(Comparator.comparingInt((Entry entry) -> FontRenderUtil.width(entry.text)).reversed().thenComparing(entry -> entry.text));
        return result;
    }

    private int colorFor(int index) {
        Color first = this.color.getValue();
        Color second = this.secondColor.getValue();
        return switch (this.colorMode.getValue().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> first.getRGB();
            case 1 -> {
                float hue = (float)(((double)System.currentTimeMillis() / 5000.0 * this.rainbowSpeed.getValue() + (double)index * 0.075) % 1.0);
                int rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f);
                yield ArrayListHudModule.withAlpha(rgb, first.getAlpha());
            }
            case 2 -> {
                double speed = Math.max(0.1, this.rainbowSpeed.getValue()) * 1000.0;
                float hue = (float)((double)((System.currentTimeMillis() + (long)index * 130L) % (long)((int)speed)) / speed);
                if (hue > 0.5f) {
                    hue = 1.0f - hue;
                }
                int rgb = Color.HSBtoRGB(hue += 0.5f, 0.65f, 1.0f);
                yield ArrayListHudModule.withAlpha(rgb, first.getAlpha());
            }
            case 3 -> {
                float pulse = ArrayListHudModule.pulse(this.fadeSpeed.getValue(), 0.0f);
                float opacity = 0.25f + 0.75f * pulse;
                yield ArrayListHudModule.withAlpha(first.getRGB(), Math.round(opacity * 255.0f));
            }
            case 4 -> ArrayListHudModule.blend(first, second, ArrayListHudModule.pulse(this.doubleSpeed.getValue(), (float)index * 0.16f));
        };
    }

    private static float pulse(double speed, float offset) {
        double seconds = (double)System.currentTimeMillis() / 1000.0;
        return (float)((Math.sin((seconds * speed + (double)offset) * Math.PI * 2.0) + 1.0) * 0.5);
    }

    private static int blend(Color first, Color second, float amount) {
        float progress = Math.max(0.0f, Math.min(1.0f, amount));
        int red = Math.round((float)first.getRed() + (float)(second.getRed() - first.getRed()) * progress);
        int green = Math.round((float)first.getGreen() + (float)(second.getGreen() - first.getGreen()) * progress);
        int blue = Math.round((float)first.getBlue() + (float)(second.getBlue() - first.getBlue()) * progress);
        int alpha = Math.round((float)first.getAlpha() + (float)(second.getAlpha() - first.getAlpha()) * progress);
        return new Color(red, green, blue, alpha).getRGB();
    }

    private static int withAlpha(int color, int alphaMultiplier) {
        int originalAlpha = color >>> 24;
        int alpha = Math.round((float)(originalAlpha * Math.max(0, Math.min(255, alphaMultiplier))) / 255.0f);
        return color & 0xFFFFFF | alpha << 24;
    }

    public static enum ColorMode {
        NORMAL,
        RAINBOW,
        ASTOLFO,
        FADE,
        DOUBLE;

    }

    public static enum AnimationMode {
        NONE,
        FADE,
        SLIDE;

    }

    public static enum SuffixColorMode {
        FOLLOW,
        CUSTOM;

    }

    private static final class Entry {
        private String text;
        private String name;
        private String suffix;
        private boolean active;
        private float progress;
        private long lastUpdate;

        private Entry(Module module) {
            this.updateText(module);
            this.lastUpdate = System.currentTimeMillis();
        }

        private void updateText(Module module) {
            this.name = module.getDisplayName();
            String info = module.getDisplayInfo();
            this.suffix = info == null || info.isBlank() ? null : " [" + info + "]";
            this.text = this.suffix == null ? this.name : this.name + this.suffix;
        }

        private void update(boolean targetActive, AnimationMode animation, long now) {
            float target;
            long elapsed = Math.max(0L, now - this.lastUpdate);
            this.lastUpdate = now;
            this.active = targetActive;
            float f = target = targetActive ? 1.0f : 0.0f;
            if (animation == AnimationMode.NONE) {
                this.progress = target;
                return;
            }
            float step = Math.min(1.0f, (float)elapsed / 180.0f);
            if (this.progress < target) {
                this.progress = Math.min(target, this.progress + step);
            } else if (this.progress > target) {
                this.progress = Math.max(target, this.progress - step);
            }
        }
    }

    private record RowLayout(Entry entry, float textWidth, float layoutX, int alpha, int textColor) {
    }
}

