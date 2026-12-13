/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 */
package me.alpha432.oyvey.util.render.sky;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

final class SkyViewAnchor {
    static final int GUARD_PIXELS = 32;
    private final Matrix4f view = new Matrix4f();
    private final Matrix4f projection = new Matrix4f();
    private final Matrix4f sourceProjection = new Matrix4f();
    private final Matrix4f viewProjection = new Matrix4f();
    private final Matrix4f inverseViewProjection = new Matrix4f();
    private final Matrix4f currentInverse = new Matrix4f();
    private final Vector4f direction = new Vector4f();

    SkyViewAnchor() {
    }

    void update(Matrix4f currentView, Matrix4f currentProjection, int width, int height, boolean historyValid) {
        if (historyValid && this.contains(currentView, currentProjection, width, height)) {
            return;
        }
        this.view.set((Matrix4fc)currentView);
        this.sourceProjection.set((Matrix4fc)currentProjection);
        this.projection.set((Matrix4fc)currentProjection);
        this.projection.m00(this.projection.m00() * (float)width / (float)(width + 64));
        this.projection.m11(this.projection.m11() * (float)height / (float)(height + 64));
        this.viewProjection.set((Matrix4fc)this.projection).mul((Matrix4fc)this.view);
        this.inverseViewProjection.set((Matrix4fc)this.viewProjection).invert();
    }

    boolean contains(Matrix4f currentView, Matrix4f currentProjection, int width, int height) {
        if (!currentProjection.equals((Matrix4fc)this.sourceProjection, 1.0E-5f)) {
            return false;
        }
        this.direction.set(-currentView.m02(), -currentView.m12(), -currentView.m22(), 0.0f);
        this.viewProjection.transform(this.direction);
        if (this.direction.w <= 0.0f || Math.abs(this.direction.x) * (float)(width + 64) > this.direction.w * 32.0f || Math.abs(this.direction.y) * (float)(height + 64) > this.direction.w * 32.0f) {
            return false;
        }
        this.currentInverse.set((Matrix4fc)currentProjection).mul((Matrix4fc)currentView).invert();
        float limitX = 1.0f - 2.0f / (float)(width + 64);
        float limitY = 1.0f - 2.0f / (float)(height + 64);
        for (int x = -1; x <= 1; x += 2) {
            for (int y = -1; y <= 1; y += 2) {
                this.direction.set((float)x, (float)y, 1.0f, 1.0f);
                this.currentInverse.transform(this.direction);
                this.direction.w = 0.0f;
                this.viewProjection.transform(this.direction);
                if (!(this.direction.w <= 0.0f) && !(Math.abs(this.direction.x) > this.direction.w * limitX) && !(Math.abs(this.direction.y) > this.direction.w * limitY)) continue;
                return false;
            }
        }
        return true;
    }

    Matrix4f view() {
        return this.view;
    }

    Matrix4f projection() {
        return this.projection;
    }

    Matrix4f viewProjection() {
        return this.viewProjection;
    }

    Matrix4f inverseViewProjection() {
        return this.inverseViewProjection;
    }
}

