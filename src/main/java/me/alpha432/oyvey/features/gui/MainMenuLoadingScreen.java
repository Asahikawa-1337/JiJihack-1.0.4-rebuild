/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_3532
 *  net.minecraft.class_437
 */
package me.alpha432.oyvey.features.gui;

import me.alpha432.oyvey.util.render.menu.MainMenuShaderRenderer;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_437;

public final class MainMenuLoadingScreen
extends class_437 {
    private static final long HOLD_TIME_MS = 6000L;
    private static final long TOTAL_TIME_MS = 8000L;
    private final class_437 titleScreen;
    private final long startTime = System.currentTimeMillis();
    private long previousFrameNanos = System.nanoTime();
    private float animationAlpha;
    private boolean finished;

    public MainMenuLoadingScreen(class_437 titleScreen) {
        super((class_2561)class_2561.method_43473());
        this.titleScreen = titleScreen;
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        long elapsed = System.currentTimeMillis() - this.startTime;
        long nowNanos = System.nanoTime();
        float frameDuration = this.previousFrameNanos == 0L ? 0.0f : class_3532.method_15363((float)((float)(nowNanos - this.previousFrameNanos) / 1.0E9f), (float)0.0f, (float)0.25f);
        this.previousFrameNanos = nowNanos;
        float target = elapsed < 6000L ? 1.0f : 0.0f;
        float distance = Math.abs(target - this.animationAlpha);
        float frameTicks = frameDuration * 60.0f;
        float step = Math.min(10.0f, distance * 0.02f) * 6.7f * frameTicks;
        this.animationAlpha = step >= distance ? target : (target > this.animationAlpha ? (this.animationAlpha += step) : (this.animationAlpha -= step));
        if (!MainMenuShaderRenderer.drawLoading(graphics, this.animationAlpha)) {
            graphics.method_25294(0, 0, graphics.method_51421(), graphics.method_51443(), -16777216);
        }
        if (!this.finished && elapsed >= 8000L) {
            this.finished = true;
            class_310.method_1551().method_1507(this.titleScreen);
        }
    }

    public boolean method_25422() {
        return false;
    }

    public boolean method_25421() {
        return false;
    }
}

