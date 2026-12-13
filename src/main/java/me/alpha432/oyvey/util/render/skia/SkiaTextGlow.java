/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.github.humbleui.skija.Bitmap
 *  io.github.humbleui.skija.Canvas
 *  io.github.humbleui.skija.ColorAlphaType
 *  io.github.humbleui.skija.ColorType
 *  io.github.humbleui.skija.FilterBlurMode
 *  io.github.humbleui.skija.Font
 *  io.github.humbleui.skija.FontMetrics
 *  io.github.humbleui.skija.ImageInfo
 *  io.github.humbleui.skija.MaskFilter
 *  io.github.humbleui.skija.Paint
 *  io.github.humbleui.skija.Path
 *  io.github.humbleui.skija.Surface
 *  io.github.humbleui.types.RRect
 *  io.github.humbleui.types.Rect
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_1060
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  org.lwjgl.system.MemoryUtil
 */
package me.alpha432.oyvey.util.render.skia;

import io.github.humbleui.skija.Bitmap;
import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.ColorAlphaType;
import io.github.humbleui.skija.ColorType;
import io.github.humbleui.skija.FilterBlurMode;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMetrics;
import io.github.humbleui.skija.ImageInfo;
import io.github.humbleui.skija.MaskFilter;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.Path;
import io.github.humbleui.skija.Surface;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.util.render.skia.SkiaFonts;
import me.alpha432.oyvey.util.render.skia.SkiaRuntime;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_1060;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.lwjgl.system.MemoryUtil;

public final class SkiaTextGlow {
    private static final int MAX_CACHE = 128;
    private static final AtomicLong TEXTURE_SERIAL = new AtomicLong();
    private static final Set<String> REPORTED_FAILURES = ConcurrentHashMap.newKeySet();
    private static final LinkedHashMap<String, MaskPair> CACHE = new LinkedHashMap<String, MaskPair>(256, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, MaskPair> eldest) {
            if (this.size() <= 128) {
                return false;
            }
            PENDING_RELEASE.add(eldest.getValue());
            return true;
        }
    };
    private static final List<MaskPair> PENDING_RELEASE = new ArrayList<MaskPair>();
    private static final Map<String, MaskPair> ICON_CACHE = new HashMap<String, MaskPair>();

    private static void releasePending() {
        if (PENDING_RELEASE.isEmpty()) {
            return;
        }
        class_1060 textures = class_310.method_1551().method_1531();
        for (MaskPair pair : PENDING_RELEASE) {
            if (pair.glowId() != null) {
                textures.method_4615(pair.glowId());
            }
            if (pair.coreId() == null) continue;
            textures.method_4615(pair.coreId());
        }
        PENDING_RELEASE.clear();
    }

    private SkiaTextGlow() {
    }

    public static void drawText(class_332 graphics, String text, float x, float glyphBoxTop, int textColor, int glowColor, float glowRadius, float glowIntensity, float scale) {
        SkiaTextGlow.drawText(graphics, SkiaFonts.font(scale), text, x, glyphBoxTop, textColor, glowColor, glowRadius, glowIntensity, scale, SkiaFonts.currentPath());
    }

    public static void drawText(class_332 graphics, Font font, String text, float x, float glyphBoxTop, int textColor, int glowColor, float glowRadius, float glowIntensity, float scale, String fontKey) {
        if (!SkiaRuntime.isAvailable() || text == null || text.isEmpty()) {
            return;
        }
        SkiaTextGlow.releasePending();
        try {
            MaskPair pair;
            float intensity = SkiaTextGlow.clampIntensity(glowIntensity);
            boolean iconFace = "icon".equals(fontKey);
            Font face = iconFace ? font : SkiaFonts.font(scale);
            String key = (iconFace ? "icon|" : "text|") + text + "|" + fontKey + "|" + Math.round(face.getSize()) + "|" + SkiaTextGlow.parameterKey(glowRadius, intensity, scale);
            MaskPair maskPair = pair = iconFace ? ICON_CACHE.get(key) : CACHE.get(key);
            if (pair == null) {
                pair = SkiaTextGlow.rasterizeText(key, font, text, glowRadius, intensity, scale);
                if (pair == null) {
                    return;
                }
                if (iconFace) {
                    if (ICON_CACHE.size() >= 24) {
                        class_1060 textures = class_310.method_1551().method_1531();
                        for (MaskPair stale : ICON_CACHE.values()) {
                            if (stale.glowId() != null) {
                                textures.method_4615(stale.glowId());
                            }
                            if (stale.coreId() == null) continue;
                            textures.method_4615(stale.coreId());
                        }
                        ICON_CACHE.clear();
                    }
                    ICON_CACHE.put(key, pair);
                } else {
                    CACHE.put(key, pair);
                }
            }
            SkiaTextGlow.blitPair(graphics, pair, x, glyphBoxTop, textColor, glowColor);
        }
        catch (Throwable t) {
            SkiaTextGlow.reportFailure(t);
        }
    }

    public static void drawBar(class_332 graphics, float x, float y, float width, float height, float radius, int color, int glowColor, float glowRadius, float glowIntensity, float scale) {
        if (!SkiaRuntime.isAvailable() || width <= 0.0f || height <= 0.0f) {
            return;
        }
        SkiaTextGlow.releasePending();
        try {
            float intensity = SkiaTextGlow.clampIntensity(glowIntensity);
            String key = "bar|" + Math.round(width * scale) + "x" + Math.round(height * scale) + "|" + Math.round(radius * 100.0f) + "|" + SkiaTextGlow.parameterKey(glowRadius, intensity, scale);
            MaskPair pair = CACHE.get(key);
            if (pair == null) {
                pair = SkiaTextGlow.rasterizeBar(key, width, height, radius, glowRadius, intensity, scale);
                if (pair == null) {
                    return;
                }
                CACHE.put(key, pair);
            }
            SkiaTextGlow.blitPair(graphics, pair, x, y, color, glowColor);
        }
        catch (Throwable t) {
            SkiaTextGlow.reportFailure(t);
        }
    }

    public static void drawStarProgress(class_332 graphics, float centerX, float centerY, float radiusGui, float fillFraction, int fillColor, int trackColor, int glowColor, float glowRadius, float glowIntensity, float scale) {
        if (!SkiaRuntime.isAvailable() || radiusGui <= 0.0f) {
            return;
        }
        SkiaTextGlow.releasePending();
        try {
            float intensity = SkiaTextGlow.clampIntensity(glowIntensity);
            float radius = radiusGui * scale;
            float sigma = Math.max(0.5f, glowRadius * scale);
            int pad = (int)Math.ceil(sigma * 3.0f) + 2;
            int content = Math.max(1, (int)Math.ceil(radius * 2.0f));
            int width = content + pad * 2;
            int height = content + pad * 2;
            float cx = (float)width * 0.5f;
            float cy = (float)height * 0.5f;
            String base = "star|" + Math.round(radius) + "|" + SkiaTextGlow.parameterKey(glowRadius, intensity, scale);
            MaskPair full = CACHE.get(base);
            if (full == null) {
                full = SkiaTextGlow.rasterizeMasks(base, width, height, pad, scale, glowRadius, intensity, (canvas, paint) -> SkiaTextGlow.drawStarPath(canvas, paint, cx, cy, radius));
                if (full == null) {
                    return;
                }
                CACHE.put(base, full);
            }
            int steps = 240;
            float fill = Math.max(0.0f, Math.min(1.0f, fillFraction));
            int step = Math.round(fill * (float)steps);
            class_2960 fillCore = null;
            if (step > 0) {
                float sweep = (float)step / (float)steps * 360.0f;
                String fillKey = "starFill|" + Math.round(radius) + "|" + step + "|" + SkiaTextGlow.parameterKey(glowRadius, intensity, scale);
                MaskPair fillPair = CACHE.get(fillKey);
                if (fillPair == null) {
                    class_2960 core = SkiaTextGlow.rasterizeMask(fillKey + "|core", false, width, height, pad, scale, glowRadius, intensity, (canvas, paint) -> {
                        canvas.save();
                        Path wedge = new Path();
                        wedge.moveTo(cx, cy);
                        wedge.arcTo(Rect.makeLTRB((float)(cx - radius * 1.5f), (float)(cy - radius * 1.5f), (float)(cx + radius * 1.5f), (float)(cy + radius * 1.5f)), -90.0f, sweep, false);
                        wedge.closePath();
                        canvas.clipPath(wedge, true);
                        SkiaTextGlow.drawStarPath(canvas, paint, cx, cy, radius);
                        canvas.restore();
                        wedge.close();
                    });
                    if (core == null) {
                        return;
                    }
                    fillPair = new MaskPair(null, core, width, height, pad, scale);
                    CACHE.put(fillKey, fillPair);
                }
                fillCore = fillPair.coreId();
            }
            float invScale = 1.0f / scale;
            int w = Math.round((float)width * invScale);
            int h = Math.round((float)height * invScale);
            int bx = Math.round(centerX - (float)width * 0.5f * invScale);
            int by = Math.round(centerY - (float)height * 0.5f * invScale);
            if (full.glowId() != null && intensity > 0.0f) {
                graphics.method_25293(class_10799.field_56883, full.glowId(), bx, by, 0.0f, 0.0f, w, h, width, height, width, height, glowColor);
            }
            graphics.method_25293(class_10799.field_56883, full.coreId(), bx, by, 0.0f, 0.0f, w, h, width, height, width, height, trackColor);
            if (fillCore != null) {
                graphics.method_25293(class_10799.field_56883, fillCore, bx, by, 0.0f, 0.0f, w, h, width, height, width, height, fillColor);
            }
        }
        catch (Throwable t) {
            SkiaTextGlow.reportFailure(t);
        }
    }

    private static void drawStarPath(Canvas canvas, Paint paint, float cx, float cy, float radius) {
        Path path = new Path();
        for (int i = 0; i < 12; ++i) {
            double angle = Math.toRadians(-90.0 + (double)i * 30.0);
            float r = i % 2 == 0 ? radius : radius * 0.5774f;
            float x = cx + (float)Math.cos(angle) * r;
            float y = cy + (float)Math.sin(angle) * r;
            if (i == 0) {
                path.moveTo(x, y);
                continue;
            }
            path.lineTo(x, y);
        }
        path.closePath();
        canvas.drawPath(path, paint);
        path.close();
    }

    public static float glyphTop(Font font, float scale, float rowTop, float rowHeight, float fontOffset) {
        FontMetrics metrics = font.getMetrics();
        float glyphBox = (metrics.getDescent() - metrics.getAscent()) / scale;
        return rowTop + Math.max(0.0f, (rowHeight - glyphBox) * 0.5f) + fontOffset;
    }

    private static void blitPair(class_332 graphics, MaskPair pair, float x, float y, int coreColor, int glowColor) {
        float invScale = 1.0f / pair.scale();
        int w = Math.round((float)pair.width() * invScale);
        int h = Math.round((float)pair.height() * invScale);
        int bx = Math.round(x - (float)pair.pad() * invScale);
        int by = Math.round(y - (float)pair.pad() * invScale);
        graphics.method_25293(class_10799.field_56883, pair.glowId(), bx, by, 0.0f, 0.0f, w, h, pair.width(), pair.height(), pair.width(), pair.height(), glowColor);
        graphics.method_25293(class_10799.field_56883, pair.coreId(), bx, by, 0.0f, 0.0f, w, h, pair.width(), pair.height(), pair.width(), pair.height(), coreColor);
    }

    private static MaskPair rasterizeText(String key, Font font, String text, float glowRadius, float intensity, float scale) {
        float textWidth = font.measureTextWidth(text);
        FontMetrics metrics = font.getMetrics();
        float textHeight = metrics.getDescent() - metrics.getAscent();
        float sigma = Math.max(0.5f, glowRadius * scale);
        int pad = (int)Math.ceil(sigma * 3.0f) + 2;
        int width = Math.max(1, (int)Math.ceil(textWidth) + pad * 2);
        int height = Math.max(1, (int)Math.ceil(textHeight) + pad * 2);
        float baseline = (float)pad - metrics.getAscent();
        return SkiaTextGlow.rasterizeMasks(key, width, height, pad, scale, glowRadius, intensity, (canvas, paint) -> canvas.drawString(text, (float)pad, baseline, font, paint));
    }

    private static MaskPair rasterizeBar(String key, float guiWidth, float guiHeight, float guiRadius, float glowRadius, float intensity, float scale) {
        float sigma = Math.max(0.5f, glowRadius * scale);
        int pad = (int)Math.ceil(sigma * 3.0f) + 2;
        int barWidth = Math.max(1, Math.round(guiWidth * scale));
        int barHeight = Math.max(1, Math.round(guiHeight * scale));
        float radius = Math.max(0.0f, Math.min(guiRadius, Math.min(guiWidth, guiHeight) * 0.5f)) * scale;
        RRect bar = RRect.makeLTRB((float)pad, (float)pad, (float)(pad + barWidth), (float)(pad + barHeight), (float)radius);
        return SkiaTextGlow.rasterizeMasks(key, barWidth + pad * 2, barHeight + pad * 2, pad, scale, glowRadius, intensity, (canvas, paint) -> canvas.drawRRect(bar, paint));
    }

    private static MaskPair rasterizeMasks(String key, int width, int height, int pad, float scale, float glowRadius, float intensity, Shape shape) {
        class_2960 glowId = SkiaTextGlow.rasterizeMask(key + "|glow", true, width, height, pad, scale, glowRadius, intensity, shape);
        class_2960 coreId = SkiaTextGlow.rasterizeMask(key + "|core", false, width, height, pad, scale, glowRadius, intensity, shape);
        if (glowId == null || coreId == null) {
            class_1060 textures = class_310.method_1551().method_1531();
            if (glowId != null) {
                textures.method_4615(glowId);
            }
            if (coreId != null) {
                textures.method_4615(coreId);
            }
            return null;
        }
        return new MaskPair(glowId, coreId, width, height, pad, scale);
    }

    private static class_2960 rasterizeMask(String key, boolean glowPass, int width, int height, int pad, float scale, float glowRadius, float intensity, Shape shape) {
        class_2960 id;
        float sigma = Math.max(0.5f, glowRadius * scale);
        int snap = Math.max(1, Math.round(scale));
        width = (width + snap - 1) / snap * snap;
        height = (height + snap - 1) / snap * snap;
        ImageInfo info = new ImageInfo(width, height, ColorType.RGBA_8888, ColorAlphaType.PREMUL, null);
        try (Surface surface = Surface.makeRaster((ImageInfo)info);){
            Canvas canvas = surface.getCanvas();
            canvas.clear(0);
            if (glowPass) {
                if (intensity > 0.0f) {
                    int passes = intensity > 1.0f ? 2 : 1;
                    try (Paint outer = new Paint();){
                        outer.setAntiAlias(true);
                        outer.setColor(-1);
                        outer.setAlphaf(Math.min(1.0f, intensity));
                        outer.setMaskFilter(MaskFilter.makeBlur((FilterBlurMode)FilterBlurMode.OUTER, (float)(sigma * 1.25f)));
                        for (int i = 0; i < passes; ++i) {
                            shape.draw(canvas, outer);
                        }
                    }
                    try (Paint inner = new Paint();){
                        inner.setAntiAlias(true);
                        inner.setColor(-1);
                        inner.setAlphaf(Math.min(1.0f, intensity * 0.8f));
                        inner.setMaskFilter(MaskFilter.makeBlur((FilterBlurMode)FilterBlurMode.OUTER, (float)sigma));
                        shape.draw(canvas, inner);
                    }
                }
            } else {
                try (Paint fill = new Paint();){
                    fill.setAntiAlias(true);
                    fill.setColor(-1);
                    shape.draw(canvas, fill);
                }
            }
            id = SkiaTextGlow.uploadMask(surface, info, glowPass ? "glow" : "core");
        }
        return id;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static class_2960 uploadMask(Surface surface, ImageInfo info, String label) {
        byte[] pixels;
        try (Bitmap bitmap = new Bitmap();){
            if (!bitmap.allocPixels(info)) {
                class_2960 class_29602 = null;
                return class_29602;
            }
            if (!surface.readPixels(bitmap, 0, 0)) {
                class_2960 class_29603 = null;
                return class_29603;
            }
            pixels = bitmap.readPixels();
        }
        if (pixels == null) {
            return null;
        }
        class_1011 image = new class_1011(info.getWidth(), info.getHeight(), false);
        SkiaTextGlow.writeStraight(pixels, image);
        class_2960 id = class_2960.method_60655((String)"lalahack", (String)("skia_glow/" + label + "-" + TEXTURE_SERIAL.incrementAndGet()));
        class_310.method_1551().method_1531().method_4616(id, (class_1044)new class_1043(() -> "JiJihack Skia " + label + " mask", image));
        return id;
    }

    private static void writeStraight(byte[] premul, class_1011 target) {
        long pointer = target.method_67769();
        int count = target.method_4307() * target.method_4323();
        int i = 0;
        int p = 0;
        while (i < count) {
            int b;
            int g;
            int r;
            int a = premul[p + 3] & 0xFF;
            if (a == 0) {
                r = 0;
                g = 0;
                b = 0;
            } else if (a == 255) {
                r = premul[p] & 0xFF;
                g = premul[p + 1] & 0xFF;
                b = premul[p + 2] & 0xFF;
            } else {
                r = Math.min(255, (premul[p] & 0xFF) * 255 / a);
                g = Math.min(255, (premul[p + 1] & 0xFF) * 255 / a);
                b = Math.min(255, (premul[p + 2] & 0xFF) * 255 / a);
            }
            MemoryUtil.memPutInt((long)(pointer + (long)i * 4L), (int)(a << 24 | b << 16 | g << 8 | r));
            ++i;
            p += 4;
        }
    }

    private static String parameterKey(float glowRadius, float intensity, float scale) {
        return Math.round(glowRadius * 100.0f) + "|" + Math.round(intensity * 100.0f) + "|" + Math.round(scale * 100.0f);
    }

    private static float clampIntensity(float glowIntensity) {
        return Math.max(0.0f, Math.min(3.0f, glowIntensity));
    }

    private static void reportFailure(Throwable t) {
        if (REPORTED_FAILURES.add(t.toString())) {
            OyVey.LOGGER.warn("Skia glow rendering failed, suppressing repeats", t);
        }
    }

    private record MaskPair(class_2960 glowId, class_2960 coreId, int width, int height, int pad, float scale) {
    }

    private static interface Shape {
        public void draw(Canvas var1, Paint var2);
    }
}

