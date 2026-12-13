/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2374
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_3965
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.event.impl.render.RenderBlockOutlineEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.combat.AutoCrystalModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1922;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3965;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;

public class BlockHighlightModule
extends Module {
    public static BlockHighlightModule INSTANCE;
    public final Setting<Color> box = this.color("Box", 255, 255, 255, 16);
    public final Setting<Color> line = this.color("Line", 248, 239, 239, 255);
    public final Setting<Float> width = this.num("Width", Float.valueOf(1.2f), Float.valueOf(0.0f), Float.valueOf(2.0f));
    public final Setting<Boolean> depth = this.bool("Depth", false);
    public final Setting<Boolean> fade = this.bool("Fade", true);
    public final Setting<Long> time = this.num("Time", Long.valueOf(500L), Long.valueOf(0L), Long.valueOf(1000L), 1L);
    public final Setting<Boolean> animation = this.bool("Animation", true);
    public final Setting<Float> speed = this.num("Speed", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(1.0f));
    private final AnimatedBox animatedBox = new AnimatedBox();
    private final List<FadeBox> fadingBoxes = new ArrayList<FadeBox>();
    private class_2248 target;
    private long lastFrameTime;

    public BlockHighlightModule() {
        super("BlockHighlight", "Highlights the block you're looking at", Module.Category.RENDER);
        INSTANCE = this;
        this.speed.setParent(this.animation);
        this.speed.setVisibility(v -> this.animation.getValue() != false && this.animation.isExpanded());
        this.time.setParent(this.fade);
        this.time.setVisibility(v -> this.fade.getValue() != false && this.fade.isExpanded());
    }

    @Override
    @Oa7hExclude
    public String getDisplayInfo() {
        return this.target != null ? this.target.method_9518().getString() : null;
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.target = null;
        this.fadingBoxes.clear();
    }

    @Subscribe
    @Oa7hExclude
    public void onRenderBlockOutline(RenderBlockOutlineEvent event) {
        event.cancel();
    }

    @Override
    @Subscribe
    @Oa7hExclude
    public void onRender3D(Render3DEvent event) {
        if (BlockHighlightModule.nullCheck()) {
            return;
        }
        long nowNs = System.nanoTime();
        float frameSeconds = this.lastFrameTime == 0L ? 0.0f : Math.min((float)(nowNs - this.lastFrameTime) * 1.0E-9f, 0.25f);
        this.lastFrameTime = nowNs;
        this.animatedBox.update(this.speed.getValue().floatValue() * 20.0f, frameSeconds);
        long now = System.currentTimeMillis();
        this.fadingBoxes.removeIf(fadeBox -> fadeBox.expired(now));
        class_2338 hitPos = this.hitBlock();
        if (hitPos == null) {
            this.target = null;
            this.drawFadingBoxes(event, now);
            return;
        }
        if (hitPos.equals((Object)class_2338.method_49638((class_2374)BlockHighlightModule.mc.method_1561().field_4686.method_71156()))) {
            this.drawFadingBoxes(event, now);
            return;
        }
        class_2338 breakPos = SpeedMineModule.getBreakPos();
        if (breakPos != null && breakPos.equals((Object)hitPos)) {
            this.drawFadingBoxes(event, now);
            return;
        }
        class_2338 renderPos = AutoCrystalModule.getRenderPos();
        if (renderPos != null && renderPos.equals((Object)hitPos)) {
            this.drawFadingBoxes(event, now);
            return;
        }
        class_2680 state = BlockHighlightModule.mc.field_1687.method_8320(hitPos);
        class_265 shape = state.method_26218((class_1922)BlockHighlightModule.mc.field_1687, hitPos);
        if (shape.method_1110()) {
            this.target = state.method_26204();
            this.drawFadingBoxes(event, now);
            return;
        }
        this.target = state.method_26204();
        class_238 exactBox = shape.method_1107().method_989((double)hitPos.method_10263(), (double)hitPos.method_10264(), (double)hitPos.method_10260());
        this.animatedBox.set(exactBox, false);
        if (this.fade.getValue().booleanValue()) {
            this.fadingBoxes.removeIf(fadeBox -> hitPos.equals((Object)fadeBox.pos));
            class_238 drawnBox = this.animation.getValue() != false ? this.animatedBox.get() : exactBox;
            this.fadingBoxes.add(new FadeBox(hitPos, drawnBox, this.box.getValue(), this.line.getValue(), this.width.getValue().floatValue(), this.depth.getValue(), now, this.time.getValue()));
        } else if (this.animation.getValue().booleanValue()) {
            this.drawBox(event, this.animatedBox.get(), this.box.getValue(), this.line.getValue(), this.width.getValue().floatValue(), this.depth.getValue());
        } else {
            this.drawBox(event, exactBox, this.box.getValue(), this.line.getValue(), this.width.getValue().floatValue(), this.depth.getValue());
        }
        this.drawFadingBoxes(event, now);
    }

    @Oa7hExclude
    private class_2338 hitBlock() {
        class_2338 class_23382;
        if (BlockHighlightModule.mc.field_1765 == null || BlockHighlightModule.mc.field_1765.method_17783() != class_239.class_240.field_1332) {
            return null;
        }
        class_239 class_2392 = BlockHighlightModule.mc.field_1765;
        if (class_2392 instanceof class_3965) {
            class_3965 result = (class_3965)class_2392;
            class_23382 = result.method_17777();
        } else {
            class_23382 = null;
        }
        return class_23382;
    }

    @Oa7hExclude
    private void drawFadingBoxes(Render3DEvent event, long now) {
        for (FadeBox fadeBox : this.fadingBoxes) {
            Color fill = fadeBox.color(fadeBox.fill, now);
            Color outline = fadeBox.color(fadeBox.line, now);
            this.drawBox(event, fadeBox.box, fill, outline, fadeBox.width, fadeBox.depth);
        }
    }

    @Oa7hExclude
    private void drawBox(Render3DEvent event, class_238 box, Color fill, Color outline, float width, boolean depth) {
        RenderUtil.drawBoxFilled(event.getMatrix(), box, fill, depth);
        RenderUtil.drawBox(event.getMatrix(), box, outline, width, depth);
    }

    private static final class AnimatedBox {
        private final AnimationValue minX = new AnimationValue();
        private final AnimationValue minY = new AnimationValue();
        private final AnimationValue minZ = new AnimationValue();
        private final AnimationValue maxX = new AnimationValue();
        private final AnimationValue maxY = new AnimationValue();
        private final AnimationValue maxZ = new AnimationValue();
        private final AnimationValue[] values = new AnimationValue[]{this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ};

        private AnimatedBox() {
        }

        void update(float speed, float frameSeconds) {
            for (AnimationValue value : this.values) {
                value.update(speed, frameSeconds);
            }
        }

        void set(class_238 box, boolean snap) {
            if (snap) {
                this.minX.setCurrent((float)box.field_1323);
                this.minY.setCurrent((float)box.field_1322);
                this.minZ.setCurrent((float)box.field_1321);
                this.maxX.setCurrent((float)box.field_1320);
                this.maxY.setCurrent((float)box.field_1325);
                this.maxZ.setCurrent((float)box.field_1324);
            } else {
                this.minX.setTarget((float)box.field_1323);
                this.minY.setTarget((float)box.field_1322);
                this.minZ.setTarget((float)box.field_1321);
                this.maxX.setTarget((float)box.field_1320);
                this.maxY.setTarget((float)box.field_1325);
                this.maxZ.setTarget((float)box.field_1324);
            }
        }

        class_238 get() {
            return new class_238((double)this.minX.getCurrent(), (double)this.minY.getCurrent(), (double)this.minZ.getCurrent(), (double)this.maxX.getCurrent(), (double)this.maxY.getCurrent(), (double)this.maxZ.getCurrent());
        }
    }

    private record FadeBox(class_2338 pos, class_238 box, Color fill, Color line, float width, boolean depth, long time, long fadeTime) {
        boolean expired(long now) {
            return this.fadeTime <= 0L || this.time + this.fadeTime < now;
        }

        Color color(Color source, long now) {
            if (this.fadeTime <= 0L) {
                return source;
            }
            float sourceAlpha = source.getAlpha();
            int alpha = (int)Math.max(0.0f, Math.min(sourceAlpha, sourceAlpha / (float)this.fadeTime * (float)(this.time + this.fadeTime - now)));
            return new Color(source.getRed(), source.getGreen(), source.getBlue(), alpha);
        }
    }

    private static final class AnimationValue {
        private float target;
        private float current;

        private AnimationValue() {
        }

        void setCurrent(float value) {
            this.current = value;
        }

        void setTarget(float value) {
            this.target = value;
        }

        float getCurrent() {
            return this.current;
        }

        void update(float speed, float frameSeconds) {
            if (frameSeconds <= 0.0f) {
                return;
            }
            float alpha = 1.0f - (float)Math.exp(-speed * frameSeconds);
            float next = this.current + (this.target - this.current) * alpha;
            if (Math.abs(this.target - next) < 1.0E-4f) {
                next = this.target;
            }
            this.current = next;
        }
    }
}

