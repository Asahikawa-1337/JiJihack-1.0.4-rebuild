/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_238
 *  net.minecraft.class_638
 */
package me.alpha432.oyvey.features.modules.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.HoleManager;
import me.alpha432.oyvey.util.render.PhobosHoleRenderer;
import me.alpha432.oyvey.util.render.TrollHoleRenderer;
import net.minecraft.class_238;
import net.minecraft.class_638;

public class HoleESPModule
extends Module {
    public final Setting<RenderMode> renderMode = this.mode("RenderMode", RenderMode.Phobos);
    public final Setting<TrollHoleRenderer.Style> trollStyle = this.mode("TrollStyle", TrollHoleRenderer.Style.Glow);
    public final Setting<Boolean> filled = this.bool("Filled", true);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    public final Setting<Boolean> flatOutline = this.bool("FlatOutline", true);
    public final Setting<Double> range = this.num("Range", 12.3, 1.0, 100.0);
    public final Setting<Integer> limit = this.num("Limit", 31, 0, 300);
    public final Setting<Float> glowAlpha = this.num("GlowAlpha", Float.valueOf(1.2f), Float.valueOf(0.1f), Float.valueOf(8.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> safe = this.bool("Safe", true);
    public final Setting<Color> safeBox = this.color("SafeBox", 85, 150, 85, 75);
    public final Setting<Color> safeLine = this.color("SafeLine", 0, 255, 0, 255);
    public final Setting<Float> safeWidth = this.num("SafeWidth", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f));
    public final Setting<Float> safeHeight = this.num("SafeHeight", Float.valueOf(0.8f), Float.valueOf(0.0f), Float.valueOf(2.0f));
    public final Setting<Boolean> safeGlow = this.bool("SafeGlow", true);
    public final Setting<Color> safeGlowColor = this.color("SafeGlowColor", 0, 255, 0, 30);
    public final Setting<Boolean> unsafe = this.bool("Unsafe", false);
    public final Setting<Color> unsafeBox = this.color("UnsafeBox", 108, 43, 43, 50);
    public final Setting<Color> unsafeLine = this.color("UnsafeLine", 255, 0, 0, 255);
    public final Setting<Float> unsafeWidth = this.num("UnsafeWidth", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f));
    public final Setting<Float> unsafeHeight = this.num("UnsafeHeight", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(2.0f));
    public final Setting<Boolean> unsafeGlow = this.bool("UnsafeGlow", true);
    public final Setting<Color> unsafeGlowColor = this.color("UnsafeGlowColor", 255, 0, 0, 30);
    public final Setting<Boolean> longHoles = this.bool("Long", false);
    public final Setting<Color> longBox = this.color("LongBox", 255, 0, 255, 50);
    public final Setting<Color> longLine = this.color("LongLine", 255, 0, 255, 255);
    public final Setting<Float> longWidth = this.num("LongWidth", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f));
    public final Setting<Float> longHeight = this.num("LongHeight", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(2.0f));
    public final Setting<Boolean> longGlow = this.bool("LongGlow", true);
    public final Setting<Color> longGlowColor = this.color("LongGlowColor", 255, 0, 255, 30);
    public final Setting<Boolean> wide = this.bool("Wide", false);
    public final Setting<Color> wideBox = this.color("WideBox", 0, 255, 255, 50);
    public final Setting<Color> wideLine = this.color("WideLine", 0, 255, 255, 255);
    public final Setting<Float> wideWidth = this.num("WideWidth", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f));
    public final Setting<Float> wideHeight = this.num("WideHeight", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(2.0f));
    public final Setting<Boolean> wideGlow = this.bool("WideGlow", true);
    public final Setting<Color> wideGlowColor = this.color("WideGlowColor", 0, 255, 255, 30);
    public final Setting<Boolean> fade = this.bool("Fade", true);
    public final Setting<Double> minRange = this.num("MinRange", 5.2, 1.0, 64.0);
    public final Setting<Double> maxRange = this.num("MaxRange", 8.8, 2.0, 128.0);
    private List<TrollHoleRenderer.Entry> trollEntries = List.of();
    private class_638 trollLevel;
    private TrollHoleRenderer.Style cachedStyle;
    private long trollUpdateTime;
    private final List<PhobosHoleRenderer.Entry> phobosEntries = new ArrayList<PhobosHoleRenderer.Entry>();

    public HoleESPModule() {
        super("HoleESP", "Shows safe and unsafe holes", Module.Category.RENDER);
        this.trollStyle.setVisibility(v -> this.renderMode.getValue() == RenderMode.TrollHack);
        this.filled.setVisibility(v -> this.renderMode.getValue() == RenderMode.TrollHack);
        this.outline.setVisibility(v -> this.renderMode.getValue() == RenderMode.TrollHack);
        this.flatOutline.setVisibility(v -> this.renderMode.getValue() == RenderMode.TrollHack && this.trollStyle.getValue() == TrollHoleRenderer.Style.Glow && this.outline.getValue() != false);
        this.glowAlpha.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos);
        this.safeBox.setParent(this.safe);
        this.safeLine.setParent(this.safe);
        this.safeWidth.setParent(this.safe);
        this.safeHeight.setParent(this.safe);
        this.safeGlow.setParent(this.safe);
        this.safeGlowColor.setParent(this.safeGlow);
        this.unsafeBox.setParent(this.unsafe);
        this.unsafeLine.setParent(this.unsafe);
        this.unsafeWidth.setParent(this.unsafe);
        this.unsafeHeight.setParent(this.unsafe);
        this.unsafeGlow.setParent(this.unsafe);
        this.unsafeGlowColor.setParent(this.unsafeGlow);
        this.longBox.setParent(this.longHoles);
        this.longLine.setParent(this.longHoles);
        this.longWidth.setParent(this.longHoles);
        this.longHeight.setParent(this.longHoles);
        this.longGlow.setParent(this.longHoles);
        this.longGlowColor.setParent(this.longGlow);
        this.wideBox.setParent(this.wide);
        this.wideLine.setParent(this.wide);
        this.wideWidth.setParent(this.wide);
        this.wideHeight.setParent(this.wide);
        this.wideGlow.setParent(this.wide);
        this.wideGlowColor.setParent(this.wideGlow);
        this.safeBox.setVisibility(v -> this.safe.getValue() != false && this.safe.isExpanded());
        this.safeLine.setVisibility(v -> this.safe.getValue() != false && this.safe.isExpanded());
        this.safeWidth.setVisibility(v -> this.safe.getValue() != false && this.safe.isExpanded());
        this.safeHeight.setVisibility(v -> this.safe.getValue() != false && this.safe.isExpanded() && this.usesHeight());
        this.safeGlow.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.safe.getValue() != false && this.safe.isExpanded());
        this.safeGlowColor.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.safe.getValue() != false && this.safe.isExpanded() && this.safeGlow.getValue() != false);
        this.unsafeBox.setVisibility(v -> this.unsafe.getValue() != false && this.unsafe.isExpanded());
        this.unsafeLine.setVisibility(v -> this.unsafe.getValue() != false && this.unsafe.isExpanded());
        this.unsafeWidth.setVisibility(v -> this.unsafe.getValue() != false && this.unsafe.isExpanded());
        this.unsafeHeight.setVisibility(v -> this.unsafe.getValue() != false && this.unsafe.isExpanded() && this.usesHeight());
        this.unsafeGlow.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.unsafe.getValue() != false && this.unsafe.isExpanded());
        this.unsafeGlowColor.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.unsafe.getValue() != false && this.unsafe.isExpanded() && this.unsafeGlow.getValue() != false);
        this.longBox.setVisibility(v -> this.longHoles.getValue() != false && this.longHoles.isExpanded());
        this.longLine.setVisibility(v -> this.longHoles.getValue() != false && this.longHoles.isExpanded());
        this.longWidth.setVisibility(v -> this.longHoles.getValue() != false && this.longHoles.isExpanded());
        this.longHeight.setVisibility(v -> this.longHoles.getValue() != false && this.longHoles.isExpanded() && this.usesHeight());
        this.longGlow.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.longHoles.getValue() != false && this.longHoles.isExpanded());
        this.longGlowColor.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.longHoles.getValue() != false && this.longHoles.isExpanded() && this.longGlow.getValue() != false);
        this.wideBox.setVisibility(v -> this.wide.getValue() != false && this.wide.isExpanded());
        this.wideLine.setVisibility(v -> this.wide.getValue() != false && this.wide.isExpanded());
        this.wideWidth.setVisibility(v -> this.wide.getValue() != false && this.wide.isExpanded());
        this.wideHeight.setVisibility(v -> this.wide.getValue() != false && this.wide.isExpanded() && this.usesHeight());
        this.wideGlow.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.wide.getValue() != false && this.wide.isExpanded());
        this.wideGlowColor.setVisibility(v -> this.renderMode.getValue() == RenderMode.Phobos && this.wide.getValue() != false && this.wide.isExpanded() && this.wideGlow.getValue() != false);
        this.minRange.setVisibility(v -> this.fade.getValue());
        this.maxRange.setVisibility(v -> this.fade.getValue());
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (HoleESPModule.nullCheck()) {
            this.clearTrollCache();
            this.phobosEntries.clear();
            return;
        }
        if (this.renderMode.getValue() == RenderMode.TrollHack) {
            this.phobosEntries.clear();
            this.renderTroll(event);
            return;
        }
        this.clearTrollCache();
        this.renderPhobos(event);
    }

    private void renderPhobos(Render3DEvent event) {
        this.phobosEntries.clear();
        int maxHoles = this.limit.getValue();
        if (maxHoles <= 0) {
            return;
        }
        double rangeSq = this.range.getValue() * this.range.getValue();
        boolean fading = this.fade.getValue();
        double far = this.maxRange.getValue();
        double span = far - this.minRange.getValue();
        float glowFactor = this.glowAlpha.getValue().floatValue();
        EnumMap<HoleManager.HoleType, Profile> profiles = new EnumMap<HoleManager.HoleType, Profile>(HoleManager.HoleType.class);
        int visited = 0;
        for (HoleManager.Hole hole : OyVey.holeManager.getHoles()) {
            int glowColor;
            if (visited++ >= maxHoles) break;
            double distanceSq = HoleESPModule.mc.field_1724.method_5649((double)hole.pos().method_10263() + 0.5, (double)hole.pos().method_10264() + 0.5, (double)hole.pos().method_10260() + 0.5);
            if (distanceSq > rangeSq) continue;
            Profile p = profiles.computeIfAbsent(hole.holeType(), this::profile);
            if (!p.enabled) continue;
            float opacity = fading ? (float)Math.max(0.0, Math.min(1.0, (far - Math.sqrt(distanceSq)) / span)) : 1.0f;
            int boxColor = HoleESPModule.scaledColor(p.box, opacity);
            int lineColor = p.width > 0.0f ? HoleESPModule.scaledColor(p.line, opacity) : 0;
            int n = glowColor = p.glow && p.height > 0.0f ? HoleESPModule.scaledColor(p.glowColor, opacity * glowFactor) : 0;
            if ((boxColor | lineColor | glowColor) >>> 24 == 0) continue;
            class_238 box = new class_238((double)hole.pos().method_10263(), (double)hole.pos().method_10264(), (double)hole.pos().method_10260(), (double)(hole.pos().method_10263() + hole.width()), (double)((float)hole.pos().method_10264() + p.height), (double)(hole.pos().method_10260() + hole.depth()));
            this.phobosEntries.add(new PhobosHoleRenderer.Entry(box, boxColor, lineColor, glowColor, p.width, p.glow));
        }
        PhobosHoleRenderer.render(event.getMatrix(), HoleESPModule.mc.method_1561().field_4686.method_71156(), this.phobosEntries);
    }

    private void renderTroll(Render3DEvent event) {
        if (this.limit.getValue() <= 0 || !this.filled.getValue().booleanValue() && !this.outline.getValue().booleanValue()) {
            this.clearTrollCache();
            return;
        }
        long now = System.nanoTime();
        TrollHoleRenderer.Style style = this.trollStyle.getValue();
        if (this.trollLevel != HoleESPModule.mc.field_1687 || this.cachedStyle != style || now - this.trollUpdateTime >= 41000000L) {
            ArrayList<TrollHoleRenderer.Entry> entries = new ArrayList<TrollHoleRenderer.Entry>();
            EnumMap<HoleManager.HoleType, Profile> profiles = new EnumMap<HoleManager.HoleType, Profile>(HoleManager.HoleType.class);
            for (HoleManager.HoleType type : HoleManager.HoleType.values()) {
                profiles.put(type, this.profile(type));
            }
            double rangeSq = this.range.getValue() * this.range.getValue();
            double near = Math.min(this.minRange.getValue(), this.maxRange.getValue());
            double far = Math.max(this.minRange.getValue(), this.maxRange.getValue());
            for (HoleManager.Hole hole : OyVey.holeManager.getHoles()) {
                
                double distanceSq;
                Profile p = (Profile)profiles.get((Object)hole.holeType());
                if (!p.enabled || (distanceSq = HoleESPModule.mc.field_1724.method_5649((double)hole.pos().method_10263() + (double)hole.width() * 0.5, (double)hole.pos().method_10264() + 0.5, (double)hole.pos().method_10260() + (double)hole.depth() * 0.5)) > rangeSq) continue;
                double distance = Math.sqrt(distanceSq);
                float opacity = !this.fade.getValue().booleanValue() ? 1.0f : (far == near ? (distance < far ? 1.0f : 0.0f) : ((float)Math.clamp((far - distance) / (far - near), 0.0, 1.0)));
                if (opacity <= 0.0f) continue;
                int fillColor = HoleESPModule.alpha(p.box, opacity).getRGB();
                int lineColor = HoleESPModule.alpha(p.line, opacity).getRGB();
                if (!(this.filled.getValue() != false && fillColor >>> 24 != 0 || this.outline.getValue() != false && lineColor >>> 24 != 0 && !(p.width <= 0.0f))) continue;
                double y = (double)hole.pos().method_10264() - (style == TrollHoleRenderer.Style.BlockFloor ? 1.0 : 0.0);
                double height = style == TrollHoleRenderer.Style.Glow ? (double)p.height : 1.0;
                class_238 box = new class_238((double)hole.pos().method_10263(), y, (double)hole.pos().method_10260(), (double)(hole.pos().method_10263() + hole.width()), y + height, (double)(hole.pos().method_10260() + hole.depth()));
                entries.add(new TrollHoleRenderer.Entry(box, fillColor, lineColor, p.width));
                if (entries.size() < this.limit.getValue()) continue;
                break;
            }
            this.trollEntries = entries;
            this.trollLevel = HoleESPModule.mc.field_1687;
            this.cachedStyle = style;
            this.trollUpdateTime = now;
        }
        TrollHoleRenderer.render(event.getMatrix(), HoleESPModule.mc.field_1773.method_19418().method_71156(), this.trollEntries, style, this.filled.getValue(), this.outline.getValue(), this.flatOutline.getValue());
    }

    @Override
    public void onDisable() {
        this.clearTrollCache();
        this.phobosEntries.clear();
    }

    private void clearTrollCache() {
        this.trollEntries = List.of();
        this.trollLevel = null;
        this.cachedStyle = null;
        this.trollUpdateTime = 0L;
    }

    private boolean usesHeight() {
        return this.renderMode.getValue() == RenderMode.Phobos || this.trollStyle.getValue() == TrollHoleRenderer.Style.Glow;
    }

    private Profile profile(HoleManager.HoleType type) {
        if (type == HoleManager.HoleType.SAFE) {
            return new Profile(this.safe.getValue(), this.safeBox.getValue(), this.safeLine.getValue(), this.safeGlowColor.getValue(), this.safeGlow.getValue(), this.safeHeight.getValue().floatValue(), this.safeWidth.getValue().floatValue());
        }
        if (type == HoleManager.HoleType.UNSAFE) {
            return new Profile(this.unsafe.getValue(), this.unsafeBox.getValue(), this.unsafeLine.getValue(), this.unsafeGlowColor.getValue(), this.unsafeGlow.getValue(), this.unsafeHeight.getValue().floatValue(), this.unsafeWidth.getValue().floatValue());
        }
        if (type == HoleManager.HoleType.LONG_SAFE || type == HoleManager.HoleType.LONG_UNSAFE) {
            return new Profile(this.longHoles.getValue(), this.longBox.getValue(), this.longLine.getValue(), this.longGlowColor.getValue(), this.longGlow.getValue(), this.longHeight.getValue().floatValue(), this.longWidth.getValue().floatValue());
        }
        return new Profile(this.wide.getValue(), this.wideBox.getValue(), this.wideLine.getValue(), this.wideGlowColor.getValue(), this.wideGlow.getValue(), this.wideHeight.getValue().floatValue(), this.wideWidth.getValue().floatValue());
    }

    private static Color alpha(Color c, float factor) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, Math.round((float)c.getAlpha() * factor))));
    }

    private static int scaledColor(Color color, float factor) {
        int opacity = Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * factor)));
        return color.getRGB() & 0xFFFFFF | opacity << 24;
    }

    public static enum RenderMode {
        Phobos,
        TrollHack;

    }

    private record Profile(boolean enabled, Color box, Color line, Color glowColor, boolean glow, float height, float width) {
    }
}

