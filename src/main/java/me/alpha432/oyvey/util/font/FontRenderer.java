/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_11659
 *  net.minecraft.class_12137
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package me.alpha432.oyvey.util.font;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.util.render.Layers;
import me.alpha432.oyvey.util.render.batch.BatchRenderer;
import me.alpha432.oyvey.util.render.state.FontRunRenderState;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_11659;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public class FontRenderer
implements AutoCloseable {
    private static final int ATLAS_SIZE = 1024;
    private static final int PADDING = 2;
    private final Font font;
    private final Font fallbackFont;
    private final String name;
    private final int physicalSize;
    private final BufferedImage image;
    private final Graphics2D graphics;
    private final FontMetrics metrics;
    private final FontMetrics fallbackMetrics;
    private final int renderHeight;
    private final class_1011 nativeImage;
    private final class_1043 texture;
    private final class_2960 textureId;
    private final Map<Integer, Glyph> glyphs = new HashMap<Integer, Glyph>();
    private final Map<String, Layout> layouts = new LinkedHashMap<String, Layout>(64, 0.75f, true);
    private int cachedCharacters;
    private static final int MAX_LAYOUTS = 512;
    private static final int MAX_CACHED_CHARACTERS = 16384;
    private static final Map<Character, Integer> COLOR_CODES = new HashMap<Character, Integer>();
    private int cursorX = 2;
    private int cursorY = 2;
    private int rowHeight;
    private boolean dirty;
    private int dirtyX0 = 1024;
    private int dirtyY0 = 1024;
    private int dirtyX1;
    private int dirtyY1;

    private static boolean isFormatCode(char c) {
        return (c = Character.toLowerCase(c)) >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'k' && c <= 'o' || c == 'r';
    }

    public FontRenderer(Font font, Font fallbackFont, String name, int physicalSize) {
        this.font = font.deriveFont(0, physicalSize);
        this.fallbackFont = (fallbackFont == null ? font : fallbackFont).deriveFont(0, physicalSize);
        this.name = name;
        this.physicalSize = physicalSize;
        this.image = new BufferedImage(1024, 1024, 2);
        this.graphics = this.image.createGraphics();
        this.graphics.setColor(Color.WHITE);
        this.graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        this.graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        this.graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        this.graphics.setFont(this.font);
        this.metrics = this.graphics.getFontMetrics(this.font);
        this.fallbackMetrics = this.graphics.getFontMetrics(this.fallbackFont);
        this.renderHeight = Math.max(this.metrics.getHeight(), this.fallbackMetrics.getHeight());
        this.rowHeight = this.renderHeight + 4;
        this.nativeImage = new class_1011(1024, 1024, true);
        this.texture = new class_1043(() -> "lalahack font " + name + " " + physicalSize, this.nativeImage);
        this.textureId = class_2960.method_60655((String)"lalahack", (String)("font/runtime/" + name + "_" + physicalSize));
        Util.mc.method_1531().method_4616(this.textureId, (class_1044)this.texture);
        this.ensureGlyphs("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 .,:;!?/\\_-+[]()<>|");
        this.upload();
    }

    public void draw(class_332 gui, String text, int x, int y, int color, boolean shadow) {
        BatchRenderer batch;
        if (text == null || text.isEmpty()) {
            return;
        }
        this.layout(text);
        if (this.dirty) {
            this.upload();
        }
        int baseArgb = color == 0 ? -1 : color;
        BatchRenderer batchRenderer = batch = OyVey.fontRenderManager == null ? null : OyVey.fontRenderManager.batch();
        if (batch != null && batch.isActive()) {
            float guiScale = this.guiScale();
            if (shadow) {
                int shadowAlpha = Math.max(48, (int)((float)(baseArgb >>> 24 & 0xFF) * 0.38f));
                this.emitBatch(batch, text, (float)x + 0.6f, (float)y + 0.7f, shadowAlpha << 24, true, guiScale, null);
            }
            this.emitBatch(batch, text, x, y, baseArgb, false, guiScale, null);
            return;
        }
        this.drawPreparedImmediately(gui, text, x, y, color, shadow);
    }

    public void drawImmediately(class_332 gui, String text, int x, int y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        this.layout(text);
        if (this.dirty) {
            this.upload();
        }
        this.drawPreparedImmediately(gui, text, x, y, color, shadow);
    }

    private void drawPreparedImmediately(class_332 gui, String text, int x, int y, int color, boolean shadow) {
        int baseArgb = color == 0 ? -1 : color;
        float guiScale = this.guiScale();
        gui.method_51448().pushMatrix();
        gui.method_51448().scale(1.0f / guiScale);
        if (shadow) {
            int shadowAlpha = Math.max(48, (int)((float)(baseArgb >>> 24 & 0xFF) * 0.38f));
            this.drawPhysical(gui, text, Math.round(((float)x + 0.6f) * guiScale), Math.round(((float)y + 0.7f) * guiScale), shadowAlpha << 24, true);
        }
        this.drawPhysical(gui, text, Math.round((float)x * guiScale), Math.round((float)y * guiScale), baseArgb, false);
        gui.method_51448().popMatrix();
    }

    public void drawGradient(class_332 gui, String text, int x, int y, int leftColor, int rightColor, boolean shadow) {
        BatchRenderer batch;
        if (text == null || text.isEmpty()) {
            return;
        }
        this.layout(text);
        if (this.dirty) {
            this.upload();
        }
        float total = Math.max(1.0f, this.physicalWidth(text));
        Gradient gradient = new Gradient(leftColor, rightColor, total);
        BatchRenderer batchRenderer = batch = OyVey.fontRenderManager == null ? null : OyVey.fontRenderManager.batch();
        if (batch != null && batch.isActive()) {
            float guiScale = this.guiScale();
            if (shadow) {
                int shadowAlpha = Math.max(48, (int)((float)(leftColor >>> 24 & 0xFF) * 0.38f));
                this.emitBatch(batch, text, (float)x + 0.6f, (float)y + 0.7f, shadowAlpha << 24, true, guiScale, null);
            }
            this.emitBatch(batch, text, x, y, leftColor, false, guiScale, gradient);
            return;
        }
        float guiScale = this.guiScale();
        gui.method_51448().pushMatrix();
        gui.method_51448().scale(1.0f / guiScale);
        if (shadow) {
            int shadowAlpha = Math.max(48, (int)((float)(leftColor >>> 24 & 0xFF) * 0.38f));
            this.drawPhysical(gui, text, Math.round(((float)x + 0.6f) * guiScale), Math.round(((float)y + 0.7f) * guiScale), shadowAlpha << 24, true);
        }
        int originX = Math.round((float)x * guiScale);
        int originY = Math.round((float)y * guiScale);
        this.submitGuiRun(gui, this.layout(text), originX, originY, leftColor, false, gradient);
        gui.method_51448().popMatrix();
    }

    public class_2960 atlasId() {
        return this.textureId;
    }

    public void submitWorldText(class_4587 pose, class_11659 collector, String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        this.layout(text);
        if (this.dirty) {
            this.upload();
        }
        int baseArgb = color == 0 ? -1 : color;
        collector.method_73483(pose, Layers.worldFont(this.textureId), (worldPose, buffer) -> {
            if (shadow) {
                int shadowAlpha = Math.max(48, (int)((float)(baseArgb >>> 24 & 0xFF) * 0.38f));
                this.emitWorld(buffer, worldPose, text, x + 0.6f, y + 0.7f, shadowAlpha << 24);
            }
            this.emitWorld(buffer, worldPose, text, x, y, baseArgb);
        });
    }

    public void submitWorldText(class_4587 pose, class_4597.class_4598 buffers, String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        this.layout(text);
        if (this.dirty) {
            this.upload();
        }
        int baseArgb = color == 0 ? -1 : color;
        class_4588 buffer = buffers.method_73477(Layers.worldFont(this.textureId));
        class_4587.class_4665 entry = pose.method_23760();
        if (shadow) {
            int shadowAlpha = Math.max(48, (int)((float)(baseArgb >>> 24 & 0xFF) * 0.38f));
            this.emitWorld(buffer, entry, text, x + 0.6f, y + 0.7f, shadowAlpha << 24);
        }
        this.emitWorld(buffer, entry, text, x, y, baseArgb);
    }

    private void emitBatch(BatchRenderer batch, String text, float originX, float originY, int baseArgb, boolean shadow, float guiScale, Gradient gradient) {
        float inv = 1.0f / guiScale;
        this.walkGlyphs(text, baseArgb, shadow, (glyph, cursor, lineY, argb) -> {
            float drawX = cursor + (float)glyph.xOffset;
            float drawY = lineY + (float)glyph.yOffset;
            float lx0 = originX + drawX * inv;
            float ly0 = originY + drawY * inv;
            float lx1 = originX + (drawX + (float)glyph.width) * inv;
            float ly1 = originY + (drawY + (float)glyph.height) * inv;
            float u0 = glyph.u / 1024.0f;
            float v0 = glyph.v / 1024.0f;
            float u1 = (glyph.u + (float)glyph.width) / 1024.0f;
            float v1 = (glyph.v + (float)glyph.height) / 1024.0f;
            int leftColor = gradient == null ? argb : gradient.at(cursor);
            int rightColor = gradient == null ? argb : gradient.at(cursor + glyph.advance);
            batch.submitGlyph(this.textureId, lx0, ly0, lx1, ly1, u0, v0, u1, v1, leftColor, rightColor);
        });
    }

    private void emitWorld(class_4588 buffer, class_4587.class_4665 pose, String text, float originX, float originY, int baseArgb) {
        float inverseScale = 1.0f / this.guiScale();
        this.walkGlyphs(text, baseArgb, false, (glyph, cursor, lineY, argb) -> {
            float x0 = originX + (cursor + (float)glyph.xOffset) * inverseScale;
            float y0 = originY + (lineY + (float)glyph.yOffset) * inverseScale;
            float x1 = originX + (cursor + (float)glyph.xOffset + (float)glyph.width) * inverseScale;
            float y1 = originY + (lineY + (float)glyph.yOffset + (float)glyph.height) * inverseScale;
            float u0 = glyph.u / 1024.0f;
            float v0 = glyph.v / 1024.0f;
            float u1 = (glyph.u + (float)glyph.width) / 1024.0f;
            float v1 = (glyph.v + (float)glyph.height) / 1024.0f;
            buffer.method_56824(pose, x0, y0, 0.0f).method_22913(u0, v0).method_39415(argb);
            buffer.method_56824(pose, x0, y1, 0.0f).method_22913(u0, v1).method_39415(argb);
            buffer.method_56824(pose, x1, y1, 0.0f).method_22913(u1, v1).method_39415(argb);
            buffer.method_56824(pose, x1, y0, 0.0f).method_22913(u1, v0).method_39415(argb);
        });
    }

    private void drawPhysical(class_332 gui, String text, int x, int y, int color, boolean shadow) {
        int baseArgb = color == 0 ? -1 : color;
        this.submitGuiRun(gui, this.layout(text), x, y, baseArgb, shadow, null);
    }

    private void submitGuiRun(class_332 gui, Layout layout, int x, int y, int argb, boolean shadow, Gradient gradient) {
        if (layout.glyphs.length == 0) {
            return;
        }
        int lineHeight = this.height();
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (PositionedGlyph placed : layout.glyphs) {
            Glyph g = placed.glyph;
            int gx = Math.round((float)x + placed.x + (float)g.xOffset);
            int gy = y + placed.line * lineHeight + g.yOffset;
            minX = Math.min(minX, gx);
            minY = Math.min(minY, gy);
            maxX = Math.max(maxX, gx + g.width);
            maxY = Math.max(maxY, gy + g.height);
        }
        Matrix3x2f pose = new Matrix3x2f((Matrix3x2fc)gui.method_51448());
        class_8030 scissor = gui.field_44659.method_70863();
        class_8030 bounds = new class_8030(minX, minY, maxX - minX, maxY - minY).method_71523((Matrix3x2fc)pose);
        if (scissor != null) {
            bounds = scissor.method_49701(bounds);
        }
        if (bounds == null) {
            return;
        }
        gui.field_59826.method_70919((class_11244)new FontRunRenderState(class_11231.method_70900((GpuTextureView)this.texture.method_71659(), (class_12137)this.texture.method_75484()), scissor, bounds, buffer -> {
            for (PositionedGlyph placed : layout.glyphs) {
                Glyph g = placed.glyph;
                float x0 = Math.round((float)x + placed.x + (float)g.xOffset);
                float y0 = y + placed.line * lineHeight + g.yOffset;
                float x1 = x0 + (float)g.width;
                float y1 = y0 + (float)g.height;
                float u0 = g.u / 1024.0f;
                float v0 = g.v / 1024.0f;
                float u1 = (g.u + (float)g.width) / 1024.0f;
                float v1 = (g.v + (float)g.height) / 1024.0f;
                int color = gradient == null ? placed.color(argb, shadow) : gradient.at(placed.x + g.advance * 0.5f);
                buffer.method_70815((Matrix3x2fc)pose, x0, y0).method_22913(u0, v0).method_39415(color);
                buffer.method_70815((Matrix3x2fc)pose, x0, y1).method_22913(u0, v1).method_39415(color);
                buffer.method_70815((Matrix3x2fc)pose, x1, y1).method_22913(u1, v1).method_39415(color);
                buffer.method_70815((Matrix3x2fc)pose, x1, y0).method_22913(u1, v0).method_39415(color);
            }
        }));
    }

    private void walkGlyphs(String text, int baseArgb, boolean shadow, GlyphSink sink) {
        int lineHeight = this.height();
        for (PositionedGlyph placed : this.layout((String)text).glyphs) {
            sink.glyph(placed.glyph, placed.x, placed.line * lineHeight, placed.color(baseArgb, shadow));
        }
    }

    private Layout layout(String text) {
        Layout cached = this.layouts.get(text);
        if (cached != null) {
            return cached;
        }
        this.ensureGlyphs(text);
        ArrayList<PositionedGlyph> placed = new ArrayList<PositionedGlyph>();
        float cursor = 0.0f;
        float max = 0.0f;
        int line = 0;
        int rgb = -1;
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            if (cp == 167 && i + 1 < text.length() && FontRenderer.isFormatCode(text.charAt(i + 1))) {
                char code = Character.toLowerCase(text.charAt(i + 1));
                if (code == 'r') {
                    rgb = -1;
                } else if (COLOR_CODES.containsKey(Character.valueOf(code))) {
                    rgb = COLOR_CODES.get(Character.valueOf(code));
                }
                i += 2;
                continue;
            }
            i += Character.charCount(cp);
            if (cp == 10) {
                max = Math.max(max, cursor);
                cursor = 0.0f;
                ++line;
                continue;
            }
            Glyph glyph = this.glyphs.get(cp);
            if (glyph == null) continue;
            if (glyph.width > 0 && glyph.height > 0) {
                placed.add(new PositionedGlyph(glyph, cursor, line, rgb));
            }
            cursor += glyph.advance;
        }
        Layout result = new Layout((PositionedGlyph[])placed.toArray(PositionedGlyph[]::new), Math.max(max, cursor));
        if (text.length() <= 1024) {
            this.layouts.put(text, result);
            this.cachedCharacters += text.length();
            while (this.layouts.size() > 512 || this.cachedCharacters > 16384) {
                Iterator<Map.Entry<String, Layout>> iterator = this.layouts.entrySet().iterator();
                this.cachedCharacters -= iterator.next().getKey().length();
                iterator.remove();
            }
        }
        return result;
    }

    private float physicalWidth(String text) {
        return this.layout((String)text).width;
    }

    public float inkCenterShift(String text) {
        float advance = this.physicalWidth(text);
        if (advance <= 0.0f) {
            return 0.0f;
        }
        float inkMin = Float.MAX_VALUE;
        float inkMax = -3.4028235E38f;
        float cursor = 0.0f;
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            if (cp == 167 && i + 1 < text.length() && FontRenderer.isFormatCode(text.charAt(i + 1))) {
                i += 2;
                continue;
            }
            i += Character.charCount(cp);
            if (cp == 10) {
                cursor = 0.0f;
                continue;
            }
            Glyph glyph = this.glyphs.get(cp);
            if (glyph == null) continue;
            if (glyph.width > 0) {
                inkMin = Math.min(inkMin, cursor + (float)glyph.xOffset);
                inkMax = Math.max(inkMax, cursor + (float)glyph.xOffset + (float)glyph.width);
            }
            cursor += glyph.advance;
        }
        if (inkMin > inkMax) {
            return 0.0f;
        }
        return ((inkMin + inkMax) * 0.5f - advance * 0.5f) / this.guiScale();
    }

    public int width(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return Math.round(this.layout((String)text).width / this.guiScale());
    }

    public int height() {
        return Math.round((float)this.renderHeight / this.guiScale());
    }

    @Override
    public void close() {
        this.layouts.clear();
        this.cachedCharacters = 0;
        this.graphics.dispose();
        Util.mc.method_1531().method_4615(this.textureId);
        this.nativeImage.close();
    }

    private void ensureGlyphs(String text) {
        int cp;
        for (int i = 0; i < text.length(); i += Character.charCount(cp)) {
            cp = text.codePointAt(i);
            if (cp == 10 || this.glyphs.containsKey(cp)) continue;
            this.addGlyph(cp);
        }
    }

    private void addGlyph(int codePoint) {
        if (Character.isWhitespace(codePoint)) {
            FontMetrics fm = this.chooseMetrics(codePoint);
            this.glyphs.put(codePoint, new Glyph(0.0f, 0.0f, 0, 0, Math.max(4.0f, (float)fm.charWidth(' ')), 0, 0));
            return;
        }
        Font chosenFont = this.chooseFont(codePoint);
        FontMetrics chosenMetrics = chosenFont == this.fallbackFont ? this.fallbackMetrics : this.metrics;
        String value = new String(Character.toChars(codePoint));
        FontRenderContext context = this.graphics.getFontRenderContext();
        Rectangle2D bounds = chosenFont.getStringBounds(value, context);
        int glyphWidth = Math.max(1, (int)Math.ceil(bounds.getWidth()) + 4);
        int glyphHeight = Math.max(1, (int)Math.ceil(bounds.getHeight()) + 4);
        if (this.cursorX + glyphWidth >= 1024) {
            this.cursorX = 2;
            this.cursorY += this.rowHeight;
            this.rowHeight = glyphHeight;
        }
        if (this.cursorY + glyphHeight >= 1024) {
            this.glyphs.put(codePoint, new Glyph(0.0f, 0.0f, 0, 0, Math.max(0.0f, (float)chosenMetrics.stringWidth(value)), 0, 0));
            return;
        }
        this.graphics.setFont(chosenFont);
        this.graphics.setColor(Color.WHITE);
        this.graphics.drawString(value, this.cursorX + 2, this.cursorY + 2 + chosenMetrics.getAscent());
        float advance = (float)chosenMetrics.getStringBounds(value, this.graphics).getWidth();
        this.glyphs.put(codePoint, new Glyph(this.cursorX, this.cursorY, glyphWidth, glyphHeight, advance, -2, -2));
        this.cursorX += glyphWidth + 2;
        this.rowHeight = Math.max(this.rowHeight, glyphHeight);
        this.dirtyX0 = Math.min(this.dirtyX0, this.cursorX - glyphWidth - 2);
        this.dirtyY0 = Math.min(this.dirtyY0, this.cursorY);
        this.dirtyX1 = Math.max(this.dirtyX1, this.cursorX - 2);
        this.dirtyY1 = Math.max(this.dirtyY1, this.cursorY + glyphHeight);
        this.dirty = true;
    }

    private Font chooseFont(int codePoint) {
        if (this.font.canDisplay(codePoint)) {
            return this.font;
        }
        if (this.fallbackFont != null && this.fallbackFont.canDisplay(codePoint)) {
            return this.fallbackFont;
        }
        return this.font;
    }

    private FontMetrics chooseMetrics(int codePoint) {
        Font chosenFont = this.chooseFont(codePoint);
        return chosenFont == this.fallbackFont ? this.fallbackMetrics : this.metrics;
    }

    private void upload() {
        if (!this.dirty) {
            return;
        }
        int[] pixels = ((DataBufferInt)this.image.getRaster().getDataBuffer()).getData();
        for (int y = this.dirtyY0; y < this.dirtyY1; ++y) {
            for (int x = this.dirtyX0; x < this.dirtyX1; ++x) {
                this.nativeImage.method_61941(x, y, pixels[y * 1024 + x]);
            }
        }
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(this.texture.method_68004(), this.nativeImage, 0, 0, this.dirtyX0, this.dirtyY0, this.dirtyX1 - this.dirtyX0, this.dirtyY1 - this.dirtyY0, this.dirtyX0, this.dirtyY0);
        this.dirty = false;
        this.dirtyY0 = 1024;
        this.dirtyX0 = 1024;
        this.dirtyY1 = 0;
        this.dirtyX1 = 0;
    }

    private float guiScale() {
        return Math.max(1.0f, (float)Util.mc.method_22683().method_4495());
    }

    static {
        COLOR_CODES.put(Character.valueOf('0'), 0);
        COLOR_CODES.put(Character.valueOf('1'), 170);
        COLOR_CODES.put(Character.valueOf('2'), 43520);
        COLOR_CODES.put(Character.valueOf('3'), 43690);
        COLOR_CODES.put(Character.valueOf('4'), 0xAA0000);
        COLOR_CODES.put(Character.valueOf('5'), 0xAA00AA);
        COLOR_CODES.put(Character.valueOf('6'), 0xFFAA00);
        COLOR_CODES.put(Character.valueOf('7'), 0xAAAAAA);
        COLOR_CODES.put(Character.valueOf('8'), 0x555555);
        COLOR_CODES.put(Character.valueOf('9'), 0x5555FF);
        COLOR_CODES.put(Character.valueOf('a'), 0x55FF55);
        COLOR_CODES.put(Character.valueOf('b'), 0x55FFFF);
        COLOR_CODES.put(Character.valueOf('c'), 0xFF5555);
        COLOR_CODES.put(Character.valueOf('d'), 0xFF55FF);
        COLOR_CODES.put(Character.valueOf('e'), 0xFFFF55);
        COLOR_CODES.put(Character.valueOf('f'), 0xFFFFFF);
    }

    private record Layout(PositionedGlyph[] glyphs, float width) {
    }

    private record Gradient(int leftColor, int rightColor, float total) {
        private int at(float x) {
            float t = Math.max(0.0f, Math.min(1.0f, x / this.total));
            int a = Gradient.lerp(this.leftColor >>> 24 & 0xFF, this.rightColor >>> 24 & 0xFF, t);
            int r = Gradient.lerp(this.leftColor >>> 16 & 0xFF, this.rightColor >>> 16 & 0xFF, t);
            int g = Gradient.lerp(this.leftColor >>> 8 & 0xFF, this.rightColor >>> 8 & 0xFF, t);
            int b = Gradient.lerp(this.leftColor & 0xFF, this.rightColor & 0xFF, t);
            return a << 24 | r << 16 | g << 8 | b;
        }

        private static int lerp(int from, int to, float t) {
            return from + Math.round((float)(to - from) * t);
        }
    }

    @FunctionalInterface
    private static interface GlyphSink {
        public void glyph(Glyph var1, float var2, float var3, int var4);
    }

    private record PositionedGlyph(Glyph glyph, float x, int line, int rgb) {
        private int color(int base, boolean shadow) {
            return shadow || this.rgb == -1 ? base : base & 0xFF000000 | this.rgb;
        }
    }

    private record Glyph(float u, float v, int width, int height, float advance, int xOffset, int yOffset) {
    }
}

