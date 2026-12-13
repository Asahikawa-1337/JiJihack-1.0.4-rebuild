/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.opengl.GL32C
 */
package me.alpha432.oyvey.util.render.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.util.render.sky.SkyAnimationClock;
import me.alpha432.oyvey.util.render.sky.SkyCube;
import me.alpha432.oyvey.util.render.sky.SkyDirectionalCache;
import me.alpha432.oyvey.util.render.sky.SkyFramebuffer;
import me.alpha432.oyvey.util.render.sky.SkyGL;
import me.alpha432.oyvey.util.render.sky.SkyGpuTimer;
import me.alpha432.oyvey.util.render.sky.SkyRenderState;
import me.alpha432.oyvey.util.render.sky.SkyShader;
import me.alpha432.oyvey.util.render.sky.SkyTraceBudget;
import me.alpha432.oyvey.util.render.sky.SkyUpdateSchedule;
import me.alpha432.oyvey.util.render.sky.SkyViewAnchor;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL32C;

public final class BlackHoleSkyRenderer
implements AutoCloseable {
    private static final int MAX_ATTEMPTS = 3;
    private static final long RETRY_DELAY_NANOS = 5000000000L;
    private static final String DIRECTORY = "sky/blackhole/";
    private final SkyAnimationClock clock = new SkyAnimationClock();
    private final Matrix4f rotation = new Matrix4f();
    private final Matrix4f previousViewProjection = new Matrix4f();
    private final Matrix4f viewProjection = new Matrix4f();
    private final SkyViewAnchor anchor = new SkyViewAnchor();
    private final SkyTraceBudget budget = new SkyTraceBudget();
    private final SkyUpdateSchedule schedule = new SkyUpdateSchedule();
    private final SkyFramebuffer[] scene = new SkyFramebuffer[2];
    private SkyFramebuffer samples;
    private SkyFramebuffer cache;
    private SkyFramebuffer combined;
    private SkyDirectionalCache directionalCache;
    private SkyFramebuffer bloomHorizontal;
    private final SkyFramebuffer[] bloom = new SkyFramebuffer[2];
    private SkyShader traceShader;
    private SkyShader reconstructionShader;
    private SkyShader bloomShader;
    private SkyShader bloomHorizontalShader;
    private SkyShader blurShader;
    private SkyShader compositeShader;
    private SkyShader cachedShader;
    private SkyShader layerShader;
    private SkyCube cube;
    private SkyGpuTimer timer;
    private int width;
    private int height;
    private int writeIndex;
    private boolean historyValid;
    private double previousTime;
    private int failures;
    private long retryAfterNanos;

    public boolean prepare(int destinationWidth, int destinationHeight) {
        RenderSystem.assertOnRenderThread();
        if (destinationWidth <= 0 || destinationHeight <= 0) {
            return false;
        }
        long now = System.nanoTime();
        if (this.failures >= 3 || this.failures > 0 && now - this.retryAfterNanos < 0L) {
            return false;
        }
        int targetWidth = destinationWidth + 64;
        int targetHeight = destinationHeight + 64;
        if (this.cube != null && this.width == targetWidth && this.height == targetHeight) {
            return true;
        }
        SkyRenderState ignored = new SkyRenderState();
        try {
            SkyGL.disableScissor();
            SkyGL.colorMask(true, true, true, true);
            if (this.traceShader == null) {
                this.traceShader = new SkyShader("sky/blackhole/fullscreen.vert", "sky/blackhole/sparse.frag");
            }
            if (this.reconstructionShader == null) {
                this.reconstructionShader = new SkyShader("sky/star.vert", "sky/blackhole/reconstruct.frag");
            }
            if (this.bloomShader == null) {
                this.bloomShader = new SkyShader("sky/blackhole/fullscreen.vert", "sky/blackhole/bloom-vertical.frag");
            }
            if (this.bloomHorizontalShader == null) {
                this.bloomHorizontalShader = new SkyShader("sky/blackhole/fullscreen.vert", "sky/blackhole/bloom-horizontal.frag");
            }
            if (this.blurShader == null) {
                this.blurShader = new SkyShader("sky/blackhole/fullscreen.vert", "sky/blackhole/blur.frag");
            }
            if (this.compositeShader == null) {
                this.compositeShader = new SkyShader("sky/star.vert", "sky/blackhole/cache-bloom.frag");
            }
            if (this.cachedShader == null) {
                this.cachedShader = new SkyShader("sky/star.vert", "sky/blackhole/cached.frag");
            }
            if (this.layerShader == null) {
                this.layerShader = new SkyShader("sky/star.vert", "sky/blackhole/compose.frag");
            }
            if (this.cube == null) {
                this.cube = SkyCube.create();
            }
            if (this.directionalCache == null) {
                SkyGL.disableDepth();
                SkyGL.disableBlend();
                SkyGL.disableCull();
                this.cube.bind();
                this.directionalCache = new SkyDirectionalCache();
            }
            if (this.timer == null) {
                this.timer = new SkyGpuTimer();
            }
            this.resize(targetWidth, targetHeight);
            boolean bl = true;
            ignored.close();
            return bl;
        }
        catch (Throwable throwable) {
            try {
                try {
                    ignored.close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (RuntimeException exception) {
                this.onFailure(now, exception);
                return false;
            }
        }
    }

    public void resetHistory() {
        this.historyValid = false;
        this.previousTime = 0.0;
        this.previousViewProjection.identity();
        this.writeIndex = 0;
        this.budget.reset();
        this.schedule.reset();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean render(int destinationWidth, int destinationHeight, int depthTexture, Matrix4f view, Matrix4f projection, double speed, double budgetMillis, boolean useDepth) {
        RenderSystem.assertOnRenderThread();
        long now = System.nanoTime();
        double time = this.clock.advance(now, speed);
        if (!this.prepare(destinationWidth, destinationHeight)) {
            return false;
        }
        try (SkyRenderState state = new SkyRenderState();){
            budgetMillis = Double.isFinite(budgetMillis) ? Math.max(0.25, Math.min(8.0, budgetMillis)) : 1.25;
            this.timer.poll(this.budget, this.schedule, budgetMillis);
            SkyGL.disableScissor();
            SkyGL.disableBlend();
            SkyGL.disableCull();
            SkyGL.depthMask(false);
            SkyGL.colorMask(true, true, true, true);
            GL32C.glEnable((int)34895);
            this.rotation.set((Matrix4fc)view).setTranslation(0.0f, 0.0f, 0.0f);
            this.viewProjection.set((Matrix4fc)projection).mul((Matrix4fc)this.rotation);
            this.cube.bind();
            boolean cacheCoversView = this.historyValid && this.anchor.contains(this.rotation, projection, destinationWidth, destinationHeight);
            if (!this.schedule.update(now, budgetMillis, !this.historyValid || !cacheCoversView)) {
                this.timer.begin(0);
                this.timer.endTrace();
                this.drawCached(projection, useDepth);
                this.timer.end();
                boolean bl = true;
                return bl;
            }
            int stride = this.budget.stride();
            int offsetX = this.budget.offsetX();
            int offsetY = this.budget.offsetY();
            this.anchor.update(this.rotation, projection, destinationWidth, destinationHeight, this.historyValid);
            this.timer.begin(stride);
            this.samples.bind((this.width + stride - 1) / stride, (this.height + stride - 1) / stride);
            SkyGL.disableDepth();
            this.traceShader.bind();
            this.traceShader.set("iResolution", this.width, this.height);
            this.traceShader.set("u_InverseViewProjection", this.anchor.inverseViewProjection());
            this.traceShader.set("u_DepthViewProjection", this.viewProjection);
            this.traceShader.set("u_Time", time);
            this.traceShader.set("u_Stride", stride);
            this.traceShader.set("u_Offset", offsetX, offsetY);
            this.traceShader.set("u_Depth", 0);
            this.traceShader.set("u_UseDepth", useDepth && depthTexture > 0);
            SkyGL.bindTexture(useDepth ? depthTexture : 0, 0);
            this.traceShader.set("u_LensCube", 1);
            this.directionalCache.bindLens(1);
            GL32C.glDrawArrays((int)4, (int)0, (int)3);
            this.timer.endTrace();
            SkyFramebuffer current = this.scene[this.writeIndex];
            current.bind(this.width, this.height);
            current.clear();
            this.reconstructionShader.bind();
            this.setAnchorView(this.reconstructionShader);
            this.reconstructionShader.set("u_Current", 0);
            this.reconstructionShader.set("u_History", 1);
            this.reconstructionShader.set("u_CurrentMap", 2);
            this.reconstructionShader.set("u_HistoryMap", 3);
            this.reconstructionShader.set("u_Stride", stride);
            this.reconstructionShader.set("u_Offset", offsetX, offsetY);
            this.reconstructionShader.set("u_DetailRetention", Math.exp(-Math.min(1.0, Math.abs(time - this.previousTime)) * 0.75));
            this.reconstructionShader.set("u_HistoryValid", this.historyValid);
            this.reconstructionShader.set("u_StableGrid", this.historyValid && this.anchor.viewProjection().equals((Object)this.previousViewProjection));
            this.reconstructionShader.set("u_PreviousViewProjection", this.previousViewProjection);
            SkyGL.bindTexture(this.samples.texture(), 0);
            SkyGL.bindTexture(this.scene[this.writeIndex ^ 1].texture(), 1);
            SkyGL.bindTexture(this.samples.auxiliary(), 2);
            SkyGL.bindTexture(this.scene[this.writeIndex ^ 1].auxiliary(), 3);
            this.cube.draw();
            SkyGL.disableDepth();
            this.combined.bind(this.width, this.height);
            this.layerShader.bind();
            this.setAnchorView(this.layerShader);
            this.layerShader.set("u_StarPixelAngle", 2.0 / (double)(Math.abs(this.anchor.projection().m11()) * (float)this.height));
            this.bindLayers(this.layerShader, current, 0);
            this.cube.draw();
            this.bloomHorizontal.bind((this.width + 1) / 2 + 8, this.height);
            this.bloomHorizontalShader.bind();
            this.bloomHorizontalShader.set("iChannel0", 0);
            this.bloomHorizontalShader.set("iResolution", this.width, this.height);
            SkyGL.bindTexture(this.combined.texture(), 0);
            GL32C.glDrawArrays((int)4, (int)0, (int)3);
            this.bloomShader.bind();
            this.bloomShader.set("u_Horizontal", 1);
            SkyGL.bindTexture(this.bloomHorizontal.texture(), 1);
            this.drawPass(this.bloomShader, this.combined, this.bloom[0]);
            this.blurShader.bind();
            this.blurShader.set("u_Direction", 0.5, 0.0);
            this.drawPass(this.blurShader, this.bloom[0], this.bloom[1]);
            this.blurShader.set("u_Direction", 0.0, 0.5);
            this.drawPass(this.blurShader, this.bloom[1], this.bloom[0]);
            this.cache.bind(this.width, this.height);
            this.compositeShader.bind();
            this.setAnchorView(this.compositeShader);
            this.compositeShader.set("iChannel3", 1);
            SkyGL.bindTexture(this.bloom[0].texture(), 1);
            this.cube.draw();
            this.previousViewProjection.set((Matrix4fc)this.anchor.viewProjection());
            this.previousTime = time;
            this.historyValid = true;
            this.writeIndex ^= 1;
            this.budget.advance();
            state.bindDestination();
            this.drawCached(projection, useDepth);
            this.timer.end();
            this.failures = 0;
            boolean bl = true;
            return bl;
        }
        catch (RuntimeException exception) {
            this.onFailure(now, exception);
            return false;
        }
    }

    private void setView(SkyShader shader, Matrix4f projection) {
        shader.set("u_SkyView", this.rotation);
        shader.set("u_SkyProjection", projection);
        shader.set("iResolution", this.width, this.height);
    }

    private void setAnchorView(SkyShader shader) {
        shader.set("u_SkyView", this.anchor.view());
        shader.set("u_SkyProjection", this.anchor.projection());
        shader.set("iResolution", this.width, this.height);
    }

    private void drawCached(Matrix4f projection, boolean useDepth) {
        BlackHoleSkyRenderer.setDepth(useDepth);
        this.cachedShader.bind();
        this.setView(this.cachedShader, projection);
        this.cachedShader.set("u_CacheViewProjection", this.previousViewProjection);
        this.cachedShader.set("u_Cache", 0);
        this.cachedShader.set("u_StarPixelAngle", 2.0 / (double)(Math.abs(projection.m11()) * (float)(this.height - 64)));
        SkyGL.bindTexture(this.cache.texture(), 0);
        this.bindLayers(this.cachedShader, this.scene[this.writeIndex ^ 1], 1);
        this.cube.draw();
    }

    private void bindLayers(SkyShader shader, SkyFramebuffer disk, int firstSlot) {
        shader.set("u_Disk", firstSlot);
        shader.set("u_RayMap", firstSlot + 1);
        shader.set("u_LensCube", firstSlot + 2);
        shader.set("u_StarCube", firstSlot + 3);
        shader.set("u_StarFieldHeight", 1080.0);
        SkyGL.bindTexture(disk.texture(), firstSlot);
        SkyGL.bindTexture(disk.auxiliary(), firstSlot + 1);
        this.directionalCache.bindLens(firstSlot + 2);
        this.directionalCache.bindStars(firstSlot + 3);
    }

    private void drawPass(SkyShader shader, SkyFramebuffer input, SkyFramebuffer output) {
        output.bind(this.width, this.height);
        shader.bind();
        shader.set("iChannel0", 0);
        shader.set("iResolution", this.width, this.height);
        SkyGL.bindTexture(input.texture(), 0);
        GL32C.glDrawArrays((int)4, (int)0, (int)3);
    }

    private static void setDepth(boolean enabled) {
        if (enabled) {
            SkyGL.enableDepth();
            SkyGL.depthFunc(515);
        } else {
            SkyGL.disableDepth();
        }
    }

    private void resize(int newWidth, int newHeight) {
        if (this.width == newWidth && this.height == newHeight) {
            return;
        }
        this.releaseTargets();
        int maxSize = GL32C.glGetInteger((int)3379);
        if (newWidth > maxSize || newHeight > maxSize) {
            throw new IllegalStateException("Sky dimensions exceed GPU texture limit: " + newWidth + "x" + newHeight);
        }
        for (int i = 0; i < this.scene.length; ++i) {
            this.scene[i] = new SkyFramebuffer(newWidth, newHeight);
            this.scene[i].addAuxiliary(newWidth, newHeight);
            this.bloom[i] = new SkyFramebuffer(newWidth, newHeight);
        }
        this.samples = new SkyFramebuffer((newWidth + 2 - 1) / 2, (newHeight + 2 - 1) / 2);
        this.samples.addAuxiliary((newWidth + 2 - 1) / 2, (newHeight + 2 - 1) / 2);
        this.cache = new SkyFramebuffer(newWidth, newHeight);
        this.combined = new SkyFramebuffer(newWidth, newHeight);
        this.bloomHorizontal = new SkyFramebuffer((newWidth + 1) / 2 + 8, newHeight, 34836);
        this.width = newWidth;
        this.height = newHeight;
    }

    private void releaseTargets() {
        for (int i = 0; i < this.scene.length; ++i) {
            if (this.scene[i] != null) {
                this.scene[i].close();
            }
            if (this.bloom[i] != null) {
                this.bloom[i].close();
            }
            this.scene[i] = null;
            this.bloom[i] = null;
        }
        if (this.samples != null) {
            this.samples.close();
        }
        if (this.cache != null) {
            this.cache.close();
        }
        if (this.combined != null) {
            this.combined.close();
        }
        if (this.bloomHorizontal != null) {
            this.bloomHorizontal.close();
        }
        this.combined = null;
        this.cache = null;
        this.samples = null;
        this.bloomHorizontal = null;
        this.writeIndex = 0;
        this.height = 0;
        this.width = 0;
        this.resetHistory();
    }

    private void onFailure(long now, RuntimeException exception) {
        ++this.failures;
        this.retryAfterNanos = now + 5000000000L;
        this.releaseResources();
        OyVey.LOGGER.error("BlackHole2 sky rendering failed (attempt {}/{}); using the existing sky fallback.", (Object)this.failures, (Object)3, (Object)exception);
    }

    private void releaseResources() {
        this.releaseTargets();
        if (this.cube != null) {
            this.cube.close();
        }
        if (this.traceShader != null) {
            this.traceShader.close();
        }
        if (this.reconstructionShader != null) {
            this.reconstructionShader.close();
        }
        if (this.bloomShader != null) {
            this.bloomShader.close();
        }
        if (this.bloomHorizontalShader != null) {
            this.bloomHorizontalShader.close();
        }
        if (this.blurShader != null) {
            this.blurShader.close();
        }
        if (this.compositeShader != null) {
            this.compositeShader.close();
        }
        if (this.cachedShader != null) {
            this.cachedShader.close();
        }
        if (this.layerShader != null) {
            this.layerShader.close();
        }
        if (this.directionalCache != null) {
            this.directionalCache.close();
        }
        if (this.timer != null) {
            this.timer.close();
        }
        this.timer = null;
        this.cube = null;
        this.cachedShader = null;
        this.compositeShader = null;
        this.blurShader = null;
        this.bloomShader = null;
        this.reconstructionShader = null;
        this.traceShader = null;
        this.bloomHorizontalShader = null;
        this.layerShader = null;
        this.directionalCache = null;
    }

    @Override
    public void close() {
        RenderSystem.assertOnRenderThread();
        this.releaseResources();
        this.clock.reset();
        this.failures = 0;
        this.retryAfterNanos = 0L;
    }
}

