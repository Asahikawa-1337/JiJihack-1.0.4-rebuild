/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.github.humbleui.skija.Font
 *  net.minecraft.class_1041
 *  net.minecraft.class_332
 *  net.minecraft.class_634
 *  net.minecraft.class_640
 */
package me.alpha432.oyvey.features.modules.hud;

import io.github.humbleui.skija.Font;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.font.HudIcons;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import me.alpha432.oyvey.util.render.skia.SkiaFonts;
import me.alpha432.oyvey.util.render.skia.SkiaRuntime;
import me.alpha432.oyvey.util.render.skia.SkiaTextGlow;
import net.minecraft.class_1041;
import net.minecraft.class_332;
import net.minecraft.class_634;
import net.minecraft.class_640;

public final class WatermarkHudModule
extends HudModule {
    private static final float MIN_FADE_OPACITY = 0.25f;
    public final Setting<Mode> mode = this.mode("Mode", Mode.MODERN);
    public final Setting<ColorMode> colorMode = this.mode("ColorMode", ColorMode.NORMAL);
    public final Setting<Color> color = this.color("Color", new Color(116, 222, 222, 255));
    public final Setting<Color> secondColor = this.color("SecondColor", new Color(136, 65, 219, 255));
    public final Setting<Double> rainbowSpeed = this.num("RainbowSpeed", Double.valueOf(2.6), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Double> fadeSpeed = this.num("FadeSpeed", Double.valueOf(1.0), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Double> doubleSpeed = this.num("DoubleSpeed", Double.valueOf(0.7000000000000001), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Boolean> animation = this.bool("Animation", true);
    public final Setting<Double> animSpeed = this.num("AnimSpeed", Double.valueOf(200.0), Double.valueOf(50.0), Double.valueOf(800.0), 10.0);
    public final Setting<IconStyle> icon = this.mode("Icon", IconStyle.BOLT);
    public final Setting<IconPosition> iconPosition = this.mode("IconPosition", IconPosition.OUTSIDE);
    public final Setting<Boolean> background = this.bool("Background", true);
    public final Setting<Color> bgColor = this.color("BgColor", new Color(12, 8, 8, 91));
    public final Setting<Double> leftRadius = this.num("LeftRadius", Double.valueOf(5.0), Double.valueOf(0.0), Double.valueOf(20.0), 0.5);
    public final Setting<Double> rightRadius = this.num("RightRadius", Double.valueOf(5.0), Double.valueOf(0.0), Double.valueOf(20.0), 0.5);
    public final Setting<Boolean> blur = this.bool("Blur", true);
    public final Setting<Integer> blurRadius = this.num("BlurRadius", 8, 1, 20);
    public final Setting<Boolean> bloom = this.bool("Bloom", true);
    public final Setting<Color> bloomColor = this.color("BloomColor", new Color(9, 11, 12, 110));
    public final Setting<Integer> bloomRadius = this.num("BloomRadius", 10, 2, 24);
    public final Setting<Boolean> glow = this.bool("Glow", true);
    public final Setting<Double> glowRadius = this.num("GlowRadius", Double.valueOf(3.0), Double.valueOf(1.0), Double.valueOf(12.0), 0.5);
    public final Setting<Boolean> showVersion = this.bool("ShowVersion", true);
    public final Setting<Boolean> showFps = this.bool("ShowFPS", true);
    public final Setting<Boolean> showPing = this.bool("ShowPing", true);
    public final Setting<Double> modern2Radius = this.num("Modern2Radius", Double.valueOf(2.0), Double.valueOf(0.0), Double.valueOf(12.0), 0.5);
    private long modern2StatsTime;
    private String modern2Fps = "0";
    private String modern2Ping = "--";
    private final Timer animTimer = new Timer();
    private int charIndex = 1;
    private boolean deleting = false;
    private long pauseEndTime = 0L;
    private final Set<String> reportedRenderFailures = ConcurrentHashMap.newKeySet();

    public WatermarkHudModule() {
        super("Watermark", "Displays client watermark.", 100.0f, 10.0f);
        this.secondColor.setVisibility(value -> this.colorMode.getValue() == ColorMode.DOUBLE);
        this.rainbowSpeed.setVisibility(value -> this.colorMode.getValue() == ColorMode.RAINBOW);
        this.fadeSpeed.setVisibility(value -> this.colorMode.getValue() == ColorMode.FADE);
        this.doubleSpeed.setVisibility(value -> this.colorMode.getValue() == ColorMode.DOUBLE);
        this.animSpeed.setVisibility(value -> this.animation.getValue());
        this.icon.setVisibility(value -> this.mode.getValue() == Mode.MODERN);
        this.iconPosition.setVisibility(value -> this.mode.getValue() == Mode.MODERN && this.icon.getValue() != IconStyle.NONE);
        this.background.setVisibility(value -> this.mode.getValue() != Mode.LEGACY);
        this.bgColor.setVisibility(value -> this.mode.getValue() != Mode.LEGACY && this.background.getValue() != false);
        this.leftRadius.setVisibility(value -> this.mode.getValue() == Mode.MODERN && this.background.getValue() != false);
        this.rightRadius.setVisibility(value -> this.mode.getValue() == Mode.MODERN && this.background.getValue() != false);
        this.blur.setVisibility(value -> this.mode.getValue() != Mode.LEGACY && this.background.getValue() != false);
        this.blurRadius.setVisibility(value -> this.mode.getValue() != Mode.LEGACY && this.background.getValue() != false && this.blur.getValue() != false);
        this.bloom.setVisibility(value -> this.mode.getValue() == Mode.MODERN && this.background.getValue() != false);
        this.bloomColor.setVisibility(value -> this.mode.getValue() == Mode.MODERN && this.bloom.getValue() != false);
        this.bloomRadius.setVisibility(value -> this.mode.getValue() == Mode.MODERN && this.bloom.getValue() != false);
        this.glow.setVisibility(value -> this.mode.getValue() == Mode.MODERN);
        this.glowRadius.setVisibility(value -> this.mode.getValue() == Mode.MODERN && this.glow.getValue() != false);
        this.showVersion.setVisibility(value -> this.mode.getValue() == Mode.MODERN2);
        this.showFps.setVisibility(value -> this.mode.getValue() == Mode.MODERN2);
        this.showPing.setVisibility(value -> this.mode.getValue() == Mode.MODERN2);
        this.modern2Radius.setVisibility(value -> this.mode.getValue() == Mode.MODERN2 && this.background.getValue() != false);
    }

    @Override
    protected void render(Render2DEvent event) {
        super.render(event);
        if (WatermarkHudModule.nullCheck()) {
            return;
        }
        if (this.mode.getValue() == Mode.MODERN2) {
            this.renderModern2(event);
            return;
        }
        if (this.mode.getValue() == Mode.MODERN && SkiaRuntime.isAvailable() && this.renderModern(event)) {
            return;
        }
        this.renderLegacy(event);
    }

    private void renderModern2(Render2DEvent event) {
        this.updateModern2Stats();
        String fullName = "JiJihack" == null || "JiJihack".isEmpty() ? "JiJihack" : "JiJihack";
        String name = this.getAnimatedName();
        String version = "v1.0.4";
        float pad = 6.0f;
        float gap = 8.0f;
        float lineHeight = FontRenderUtil.height();
        float panelHeight = lineHeight + 8.0f;
        float brandWidth = FontRenderUtil.width(fullName);
        float versionWidth = this.showVersion.getValue() != false ? 5.0f + (float)FontRenderUtil.width(version) : 0.0f;
        float digitWidth = 0.0f;
        for (int digit = 0; digit <= 9; ++digit) {
            digitWidth = Math.max(digitWidth, (float)FontRenderUtil.width(Integer.toString(digit)));
        }
        float fpsNumberWidth = Math.max(digitWidth * 4.0f, (float)FontRenderUtil.width(this.modern2Fps));
        float pingNumberWidth = Math.max(digitWidth * 4.0f, (float)FontRenderUtil.width(this.modern2Ping));
        float fpsWidth = this.showFps.getValue() != false ? fpsNumberWidth + 3.0f + (float)FontRenderUtil.width("fps") : 0.0f;
        float pingWidth = this.showPing.getValue() != false ? pingNumberWidth + 3.0f + (float)FontRenderUtil.width("ms") : 0.0f;
        boolean stats = this.showFps.getValue() != false || this.showPing.getValue() != false;
        float statsWidth = fpsWidth + pingWidth + (this.showFps.getValue() != false && this.showPing.getValue() != false ? gap : 0.0f);
        float panelWidth = pad * 2.0f + brandWidth + versionWidth + (stats ? gap * 2.0f + 1.0f + statsWidth : 0.0f);
        this.setWidth(panelWidth);
        this.setHeight(panelHeight);
        float x = Math.round(this.getX());
        float y = Math.round(this.getY());
        class_332 context = event.getContext();
        if (this.background.getValue().booleanValue()) {
            float radius = Math.min(this.modern2Radius.getValue().floatValue(), Math.min(panelWidth, panelHeight) * 0.5f);
            if (this.blur.getValue().booleanValue()) {
                StrinovaBlur.drawRoundedRect(context, this.blurRadius.getValue(), x, y, panelWidth, panelHeight, radius, this.bgColor.getValue().getRGB());
            } else {
                RoundedRect.fill(context, x, y, panelWidth, panelHeight, radius, this.bgColor.getValue().getRGB());
            }
        }
        float textY = y + 4.0f;
        float cursor = x + pad;
        boolean shadow = this.background.getValue() == false;
        FontRenderUtil.draw(context, name, (double)cursor, (double)textY, this.colorFor(), shadow);
        cursor += brandWidth;
        if (this.showVersion.getValue().booleanValue()) {
            FontRenderUtil.draw(context, version, (double)(cursor + 5.0f), (double)textY, -6445650, shadow);
            cursor += versionWidth;
        }
        if (stats) {
            RenderUtil.rect(context, cursor += gap, y + 4.0f, cursor + 1.0f, y + panelHeight - 4.0f, 0x40FFFFFF);
            cursor += gap + 1.0f;
        }
        if (this.showFps.getValue().booleanValue()) {
            this.drawModern2Stat(event, this.modern2Fps, "fps", cursor, textY, fpsNumberWidth, shadow);
            cursor += fpsWidth + gap;
        }
        if (this.showPing.getValue().booleanValue()) {
            this.drawModern2Stat(event, this.modern2Ping, "ms", cursor, textY, pingNumberWidth, shadow);
        }
    }

    private void drawModern2Stat(Render2DEvent event, String value, String unit, float x, float y, float numberWidth, boolean shadow) {
        FontRenderUtil.draw(event.getContext(), value, (double)(x + numberWidth - (float)FontRenderUtil.width(value)), (double)y, -1512465, shadow);
        FontRenderUtil.draw(event.getContext(), unit, (double)(x + numberWidth + 3.0f), (double)y, -6445650, shadow);
    }

    private void updateModern2Stats() {
        long now = System.nanoTime();
        if (this.modern2StatsTime != 0L && now - this.modern2StatsTime < 250000000L) {
            return;
        }
        this.modern2StatsTime = now;
        this.modern2Fps = Integer.toString(Math.max(0, mc.method_47599()));
        class_634 connection = mc.method_1562();
        class_640 info = connection == null ? null : connection.method_2871(WatermarkHudModule.mc.field_1724.method_5667());
        this.modern2Ping = info == null || info.method_2959() < 0 ? "--" : Integer.toString(info.method_2959());
    }

    private boolean renderModern(Render2DEvent event) {
        try {
            float totalW;
            float panelW;
            float textX;
            float panelX;
            boolean iconInside;
            int textColor;
            class_1041 window = mc.method_22683();
            float scale = (float)window.method_4489() / (float)window.method_4486();
            if (scale <= 0.0f) {
                return false;
            }
            float invScale = 1.0f / scale;
            Font textFont = SkiaFonts.font(scale);
            String glyph = this.icon.getValue() == IconStyle.NONE ? null : WatermarkHudModule.glyphOf(this.icon.getValue());
            String name = this.getAnimatedName();
            String info = "4ca8bd2 1.0.4";
            int textGlow = textColor = this.colorFor();
            int infoColor = WatermarkHudModule.withAlpha(textColor, 190);
            float glowRadiusPx = this.glow.getValue() != false ? this.glowRadius.getValue().floatValue() : 0.0f;
            float lineHeight = FontRenderUtil.height();
            float iconGui = lineHeight * 1.7f;
            Font iconFont = SkiaFonts.iconFontAt(Math.max(6, Math.round(iconGui * scale)));
            float textBox = (textFont.getMetrics().getDescent() - textFont.getMetrics().getAscent()) * invScale;
            float iconBox = (iconFont.getMetrics().getDescent() - iconFont.getMetrics().getAscent()) * invScale;
            float gap = 3.0f;
            float padLeft = 4.0f;
            float padRight = 8.0f;
            float padY = 2.0f;
            float nameW = textFont.measureTextWidth(name) * invScale;
            float infoW = textFont.measureTextWidth(" " + info) * invScale;
            float iconW = glyph == null ? 0.0f : iconFont.measureTextWidth(glyph) * invScale;
            boolean bl = iconInside = glyph != null && this.iconPosition.getValue() == IconPosition.INSIDE;
            if (glyph == null) {
                panelX = this.getX();
                textX = panelX + padLeft;
                totalW = panelW = padLeft + nameW + infoW + padRight;
            } else if (iconInside) {
                panelX = this.getX();
                textX = panelX + padLeft + iconW + gap;
                totalW = panelW = padLeft + iconW + gap + nameW + infoW + padRight;
            } else {
                panelX = this.getX() + iconW + gap;
                textX = panelX + padLeft;
                panelW = padLeft + nameW + infoW + padRight;
                totalW = iconW + gap + panelW;
            }
            float panelY = this.getY();
            float panelH = iconGui + padY * 2.0f;
            this.setWidth(totalW);
            this.setHeight(panelH);
            float cornerNear = this.leftRadius.getValue().floatValue();
            float cornerFar = this.rightRadius.getValue().floatValue();
            if (this.background.getValue().booleanValue()) {
                int bgArgb = this.bgColor.getValue().getRGB();
                if (this.bloom.getValue().booleanValue()) {
                    StrinovaBlur.drawBloom(event.getContext(), this.bloomRadius.getValue(), this.bloomColor.getValue().getRGB(), List.of(new StrinovaBlur.BloomRect(panelX, panelY, panelW, panelH, cornerNear, cornerFar, cornerFar, cornerNear)));
                }
                if (this.blur.getValue().booleanValue()) {
                    StrinovaBlur.drawRoundedRectCorners(event.getContext(), this.blurRadius.getValue(), panelX, panelY, panelW, panelH, cornerNear, cornerFar, cornerFar, cornerNear, bgArgb);
                } else {
                    RoundedRect.fillCorners(event.getContext(), panelX, panelY, panelW, panelH, cornerNear, cornerFar, cornerFar, cornerNear, bgArgb);
                }
            }
            if (glyph != null) {
                float iconTop = panelY + (panelH - iconBox) * 0.5f;
                float iconX = iconInside ? panelX + padLeft : this.getX();
                SkiaTextGlow.drawText(event.getContext(), iconFont, glyph, iconX, iconTop, textColor, textGlow, glowRadiusPx, 1.0f, scale, "icon");
            }
            float fontOffset = OyVey.fontManager != null ? OyVey.fontManager.offset() : 0.0f;
            float glyphTop = panelY + (panelH - textBox) * 0.5f + fontOffset;
            float legacyTop = panelY + (panelH - lineHeight) * 0.5f + fontOffset;
            float cursor = textX;
            if (this.glow.getValue().booleanValue()) {
                SkiaTextGlow.drawText(event.getContext(), name, cursor, glyphTop, textColor, textGlow, glowRadiusPx, 1.0f, scale);
            } else {
                FontRenderUtil.draw(event.getContext(), name, (double)cursor, (double)legacyTop, textColor, true);
            }
            cursor += nameW;
            if (this.glow.getValue().booleanValue()) {
                SkiaTextGlow.drawText(event.getContext(), " " + info, cursor, glyphTop, infoColor, infoColor, glowRadiusPx, 0.7f, scale);
            } else {
                FontRenderUtil.draw(event.getContext(), " " + info, (double)cursor, (double)legacyTop, infoColor, true);
            }
            return true;
        }
        catch (Throwable t) {
            if (this.reportedRenderFailures.add(t.toString())) {
                OyVey.LOGGER.warn("Watermark modern path failed, falling back to legacy", t);
            }
            return false;
        }
    }

    private static String glyphOf(IconStyle style) {
        return switch (style.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> HudIcons.FLASH;
            case 1 -> HudIcons.WHATSHOT;
            case 2 -> HudIcons.FLARE;
            case 3 -> HudIcons.GRAPHIC_EQ;
            case 4 -> HudIcons.SPEED;
            case 5 -> HudIcons.STARS;
            case 6 -> HudIcons.SECURITY;
            case 7 -> HudIcons.ALL_INCLUSIVE;
            case 8 -> null;
        };
    }

    private void renderLegacy(Render2DEvent event) {
        String clientName = this.getAnimatedName();
        String watermarkText = clientName + "_4ca8bd2 1.0.4";
        this.setWidth(FontRenderUtil.width(watermarkText));
        this.setHeight(FontRenderUtil.height());
        FontRenderUtil.draw(event.getContext(), watermarkText, (double)this.getX(), (double)this.getY(), this.colorFor(), true);
    }

    private String getAnimatedName() {
        String fullName = "JiJihack";
        if (fullName == null || fullName.isEmpty()) {
            fullName = "JiJihack";
        }
        if (!this.animation.getValue().booleanValue() || fullName.length() <= 1) {
            return fullName;
        }
        long now = System.currentTimeMillis();
        long stepDelay = this.animSpeed.getValue().longValue();
        if (this.animTimer.passedMs(stepDelay) && now >= this.pauseEndTime) {
            if (this.deleting) {
                --this.charIndex;
                if (this.charIndex <= 1) {
                    this.charIndex = 1;
                    this.deleting = false;
                    this.pauseEndTime = now + stepDelay * 3L;
                }
            } else {
                ++this.charIndex;
                if (this.charIndex >= fullName.length()) {
                    this.charIndex = fullName.length();
                    this.deleting = true;
                    this.pauseEndTime = now + stepDelay * 6L;
                }
            }
            this.animTimer.reset();
        }
        int safeIndex = Math.max(1, Math.min(fullName.length(), this.charIndex));
        return fullName.substring(0, safeIndex);
    }

    private int colorFor() {
        Color first = this.color.getValue();
        Color second = this.secondColor.getValue();
        return switch (this.colorMode.getValue().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> first.getRGB();
            case 1 -> {
                float hue = (float)((double)System.currentTimeMillis() / 5000.0 * this.rainbowSpeed.getValue() % 1.0);
                yield WatermarkHudModule.withAlpha(Color.HSBtoRGB(hue, 0.85f, 1.0f), first.getAlpha());
            }
            case 2 -> {
                float opacity = 0.25f + 0.75f * WatermarkHudModule.pulse(this.fadeSpeed.getValue());
                yield WatermarkHudModule.withAlpha(first.getRGB(), Math.round(opacity * 255.0f));
            }
            case 3 -> WatermarkHudModule.blend(first, second, WatermarkHudModule.pulse(this.doubleSpeed.getValue()));
        };
    }

    private static float pulse(double speed) {
        double seconds = (double)System.currentTimeMillis() / 1000.0;
        return (float)((Math.sin(seconds * speed * Math.PI * 2.0) + 1.0) * 0.5);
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

    public static enum Mode {
        LEGACY,
        MODERN,
        MODERN2;

    }

    public static enum ColorMode {
        NORMAL,
        RAINBOW,
        FADE,
        DOUBLE;

    }

    public static enum IconStyle {
        BOLT,
        FLAME,
        FLARE,
        EQUALIZER,
        SPEED,
        STARS,
        SHIELD,
        INFINITY,
        NONE;

    }

    public static enum IconPosition {
        OUTSIDE,
        INSIDE;

    }
}

