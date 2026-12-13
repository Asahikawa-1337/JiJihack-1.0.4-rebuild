/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_6367
 *  org.joml.Matrix4f
 */
package me.alpha432.oyvey.util.render.sky;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.util.render.IrisHandShaderCompat;
import me.alpha432.oyvey.util.render.sky.BlackHoleSkyRenderer;
import me.alpha432.oyvey.util.render.sky.SkyGL;
import me.alpha432.oyvey.util.render.sky.SkyRenderState;
import net.minecraft.class_6367;
import net.minecraft.class_310;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import static org.lwjgl.opengl.GL30C.*;
import org.joml.Matrix4f;

public final class IrisSkyRenderer
implements AutoCloseable {
    private class_6367 skyTarget;
    private boolean failureLogged;

    public boolean isActive() {
        try {
            return IrisHandShaderCompat.isShaderPackActive();
        }
        catch (ReflectiveOperationException exception) {
            this.report(exception);
            return false;
        }
    }

    public boolean renderCube(Matrix4f view, Runnable draw) {
        var main = class_310.method_1551().method_1522();
        var oldColor = RenderSystem.outputColorTextureOverride;
        var oldDepth = RenderSystem.outputDepthTextureOverride;
        var modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        try (SkyRenderState state = new SkyRenderState();
             var ignored = IrisHandShaderCompat.pauseShaderOverrides()) {
            if (IrisHandShaderCompat.isShadowPass()) return true;
            if (skyTarget == null) skyTarget = new class_6367("lalahack iris sky", main.field_1482, main.field_1481, true);
            else if (skyTarget.field_1482 != main.field_1482 || skyTarget.field_1481 != main.field_1481) skyTarget.method_1234(main.field_1482, main.field_1481);
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(
                    skyTarget.method_30277(), 0, skyTarget.method_30278(), 1.0);
            RenderSystem.outputColorTextureOverride = skyTarget.method_71639();
            RenderSystem.outputDepthTextureOverride = skyTarget.method_71640();
            modelView.set(view).setTranslation(0, 0, 0);
            draw.run();

            if (!IrisHandShaderCompat.bindWorldTarget()) return false;
            if (glCheckFramebufferStatus(GL_DRAW_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                throw new IllegalStateException("Incomplete Iris sky destination");
            }
            int destination = glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
            var color = (class_10868) skyTarget.method_30277();
            var depth = (class_10868) skyTarget.method_30278();
            int source = color.method_68426(((class_10865) RenderSystem.getDevice()).method_68401(), depth);
            GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, destination);
            GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, source);
            SkyGL.disableScissor();
            glBlitFramebuffer(0, 0, main.field_1482, main.field_1481, 0, 0, main.field_1482, main.field_1481,
                    GL_COLOR_BUFFER_BIT, GL_NEAREST);
            failureLogged = false;
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            report(exception);
            return false;
        } finally {
            RenderSystem.outputColorTextureOverride = oldColor;
            RenderSystem.outputDepthTextureOverride = oldDepth;
            modelView.popMatrix();
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean renderBlackHole(BlackHoleSkyRenderer renderer, int width, int height, int depth, Matrix4f view, Matrix4f projection, double speed, double budget) {
        try (SkyRenderState state = new SkyRenderState();){
            if (!IrisHandShaderCompat.bindWorldTarget()) {
                boolean bl = false;
                return bl;
            }
            SkyGL.viewport(0, 0, width, height);
            boolean bl = renderer.render(width, height, depth, view, projection, speed, budget, true);
            return bl;
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            this.report(exception);
            return false;
        }
    }

    private void report(Exception exception) {
        if (!this.failureLogged) {
            this.failureLogged = true;
            OyVey.LOGGER.error("Could not render Ambience sky into Iris", (Throwable)exception);
        }
    }

    @Override
    public void close() {
        if (this.skyTarget != null) {
            this.skyTarget.method_1238();
        }
        this.skyTarget = null;
        this.failureLogged = false;
    }
}

