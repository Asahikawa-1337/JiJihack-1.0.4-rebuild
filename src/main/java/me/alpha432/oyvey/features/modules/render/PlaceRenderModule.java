/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.animation.Easing;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_2338;
import net.minecraft.class_238;

public class PlaceRenderModule
extends Module {
    public static PlaceRenderModule INSTANCE;
    private final Map<class_2338, PlaceEntry> entries = new LinkedHashMap<class_2338, PlaceEntry>();
    public final Setting<Integer> fadeTime = this.num("FadeTime", 777, 0, 3000);
    public final Setting<Integer> timeout = this.num("Timeout", 500, 0, 3000);
    public final Setting<Color> box = this.color("Box", 105, 216, 216, 255);
    public final Setting<Boolean> boxDraw = this.bool("BoxDraw", true);
    public final Setting<Color> fill = this.color("Fill", 98, 207, 216, 21);
    public final Setting<Boolean> fillDraw = this.bool("FillDraw", true);
    public final Setting<Color> tryPlaceBox = this.color("TryPlaceBox", 178, 178, 178, 255);
    public final Setting<Boolean> tryBoxDraw = this.bool("TryBoxDraw", false);
    public final Setting<Color> tryPlaceFill = this.color("TryPlaceFill", 255, 119, 119, 157);
    public final Setting<Boolean> tryFillDraw = this.bool("TryFillDraw", false);
    public final Setting<Boolean> noFail = this.bool("NoFail", false);
    public final Setting<Boolean> through = this.bool("Through", true);
    public final Setting<Easing> ease = this.mode("Ease", Easing.OUT_CUBIC);
    public final Setting<Mode> mode = this.mode("Mode", Mode.SHRINK);

    public PlaceRenderModule() {
        super("PlaceRender", "Renders recently placed blocks.", Module.Category.RENDER);
        INSTANCE = this;
        this.enabled.setValue(true);
    }

    public static void notifyPlaced(class_2338 pos) {
        if (INSTANCE != null && INSTANCE.isEnabled()) {
            INSTANCE.create(pos);
        }
    }

    public void create(class_2338 pos) {
        if (pos != null) {
            this.entries.put(pos.method_10062(), new PlaceEntry(pos.method_10062()));
        }
    }

    @Override
    public void onDisable() {
        this.entries.clear();
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (PlaceRenderModule.nullCheck() || this.entries.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<class_2338, PlaceEntry>> iterator = this.entries.entrySet().iterator();
        while (iterator.hasNext()) {
            PlaceEntry entry = iterator.next().getValue();
            if (!entry.draw(event, now)) continue;
            iterator.remove();
        }
    }

    private static Color withAlpha(Color color, float factor) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * factor))));
    }

    public static enum Mode {
        FADE,
        SHRINK,
        ALL;

    }

    private final class PlaceEntry {
        private final class_2338 pos;
        private final long created = System.currentTimeMillis();
        private long becameSolid;
        private boolean solid;

        private PlaceEntry(class_2338 pos) {
            this.pos = pos;
        }

        private boolean draw(Render3DEvent event, long now) {
            boolean air = Util.mc.field_1687.method_8320(this.pos).method_26215();
            if (!this.solid) {
                if (air) {
                    if (!PlaceRenderModule.this.noFail.getValue().booleanValue() && now - this.created <= (long)PlaceRenderModule.this.timeout.getValue().intValue()) {
                        class_238 aabb = new class_238(this.pos);
                        if (PlaceRenderModule.this.tryFillDraw.getValue().booleanValue()) {
                            RenderUtil.drawBoxFilled(event.getMatrix(), aabb, PlaceRenderModule.this.tryPlaceFill.getValue());
                        }
                        if (PlaceRenderModule.this.tryBoxDraw.getValue().booleanValue()) {
                            RenderUtil.drawBox(event.getMatrix(), aabb, PlaceRenderModule.this.tryPlaceBox.getValue(), 1.0f);
                        }
                        return false;
                    }
                    return true;
                }
                this.solid = true;
                this.becameSolid = now;
            }
            float progress = PlaceRenderModule.this.fadeTime.getValue() == 0 ? 1.0f : Easing.toDelta(this.becameSolid, PlaceRenderModule.this.fadeTime.getValue().floatValue());
            float eased = PlaceRenderModule.this.ease.getValue().inc(progress);
            if (eased >= 1.0f) {
                return true;
            }
            float alpha = PlaceRenderModule.this.mode.getValue() == Mode.SHRINK ? 1.0f : 1.0f - eased;
            float shrink = PlaceRenderModule.this.mode.getValue() == Mode.FADE ? 0.0f : eased;
            class_238 aabb = new class_238(this.pos).method_1014((double)(-shrink) * 0.5);
            if (PlaceRenderModule.this.fillDraw.getValue().booleanValue()) {
                RenderUtil.drawBoxFilled(event.getMatrix(), aabb, PlaceRenderModule.withAlpha(PlaceRenderModule.this.fill.getValue(), alpha));
            }
            if (PlaceRenderModule.this.boxDraw.getValue().booleanValue()) {
                RenderUtil.drawBox(event.getMatrix(), aabb, PlaceRenderModule.withAlpha(PlaceRenderModule.this.box.getValue(), alpha), 1.0f);
            }
            return false;
        }
    }
}

