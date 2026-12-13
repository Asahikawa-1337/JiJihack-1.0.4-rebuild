/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_10865
 *  net.minecraft.class_10868
 *  net.minecraft.class_276
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_6367
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.lwjgl.opengl.GL33C
 *  org.lwjgl.system.MemoryUtil
 */
package me.alpha432.oyvey.util.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import me.alpha432.oyvey.util.render.IrisHandShaderCompat;
import me.alpha432.oyvey.util.render.sky.SkyFramebuffer;
import me.alpha432.oyvey.util.render.sky.SkyGL;
import me.alpha432.oyvey.util.render.sky.SkyRenderState;
import me.alpha432.oyvey.util.render.sky.SkyShader;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import net.minecraft.class_276;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_6367;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryUtil;

public final class PeakSkyRenderer
implements AutoCloseable {
    private static class_6367 capturingTarget;
    private final Map<String, SkyShader> programs = new HashMap<String, SkyShader>();
    private class_6367 source;
    private SkyFramebuffer first;
    private SkyFramebuffer second;
    private int width;
    private int height;
    private int vao;
    private int panorama;
    private AmbienceModule.NewSkyStyle selected;
    private Object level;
    private boolean failed;
    private long lastNanos;
    private double animationTime;
    private double realTime;

    public void prepare(AmbienceModule module, Object currentLevel) {
        AmbienceModule.NewSkyStyle next;
        AmbienceModule.NewSkyStyle newSkyStyle = next = module != null && module.isEnabled() && module.isNewSkySelected() ? module.newSkyStyle.getValue() : null;
        if (next != this.selected || currentLevel != this.level) {
            this.close();
            this.selected = next;
            this.level = currentLevel;
        }
    }

    public boolean available() {
        return this.selected != null && !this.failed;
    }

    public static class_6367 captureTarget() {
        return capturingTarget;
    }

    public void report(RuntimeException error) {
        if (!this.failed) {
            OyVey.LOGGER.error("Could not render Ambience New/{}; using vanilla sky", (Object)this.selected, (Object)error);
        }
        this.closeResources();
        this.failed = true;
    }

    public void render(AmbienceModule module, Matrix4f view, Matrix4f projection, Runnable vanillaSky) {
        class_310 mc = class_310.method_1551();
        class_276 main = mc.method_1522();
        GpuTextureView outputColor = RenderSystem.outputColorTextureOverride;
        GpuTextureView outputDepth = RenderSystem.outputDepthTextureOverride;
        class_10868 color = (class_10868)(outputColor == null ? main.method_30277() : outputColor.texture());
        class_10868 depth = (class_10868)(outputDepth == null ? main.method_30278() : outputDepth.texture());
        if (color == null || main.field_1482 < 1 || main.field_1481 < 1) {
            throw new IllegalStateException("No sky output target");
        }
        try (SkyRenderState ignored = new SkyRenderState();){
            int destination = color.method_68426(((class_10865)RenderSystem.getDevice()).method_68401(), (GpuTexture)depth);
            int w = main.field_1482;
            int h = main.field_1481;
            if (this.vao == 0) {
                this.vao = GL33C.glGenVertexArrays();
            }
            this.updateTime(module.newSkySpeed.getValue().floatValue());
            if (this.selected == AmbienceModule.NewSkyStyle.Nebula) {
                SkyShader shader = this.program("nebula");
                if (this.panorama == 0) {
                    this.loadPanorama();
                }
                this.bindDestination(destination, w, h);
                shader.bind();
                SkyGL.bindTexture(this.panorama, 0);
                shader.set("Panorama", 0);
                shader.set("InverseProjection", new Matrix4f((Matrix4fc)projection).invert());
                shader.set("InverseView", new Matrix4f((Matrix4fc)view).setTranslation(0.0f, 0.0f, 0.0f).invert());
                shader.set("Brightness", module.nebulaBrightness.getValue().floatValue());
                shader.set("Rotation", Math.toRadians(module.nebulaRotation.getValue().floatValue()));
                this.draw();
                return;
            }
            this.ensureTargets(w, h);
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.source.method_30277(), -16777216, this.source.method_30278(), 1.0);
            class_6367 previousCapture = capturingTarget;
            try (IrisHandShaderCompat.Scope pause = IrisHandShaderCompat.pauseShaderOverrides();){
                capturingTarget = this.source;
                RenderSystem.outputColorTextureOverride = this.source.method_71639();
                RenderSystem.outputDepthTextureOverride = this.source.method_71640();
                vanillaSky.run();
            }
            catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Could not isolate sky capture", error);
            }
            finally {
                capturingTarget = previousCapture;
                RenderSystem.outputColorTextureOverride = outputColor;
                RenderSystem.outputDepthTextureOverride = outputDepth;
            }
            String name = switch (this.selected) {
                case AmbienceModule.NewSkyStyle.Cine -> "cine";
                case AmbienceModule.NewSkyStyle.Aurora -> "aurora";
                case AmbienceModule.NewSkyStyle.BlackHole -> "black_hole";
                case AmbienceModule.NewSkyStyle.Dusk -> "dusk_sky";
                case AmbienceModule.NewSkyStyle.Local -> "local";
                default -> throw new IllegalStateException("Unexpected sky mode " + String.valueOf((Object)this.selected));
            };
            SkyShader shader = this.program(name);
            this.first.bind(w, h);
            this.configureDraw();
            shader.bind();
            SkyGL.bindTexture(((class_10868)this.source.method_30277()).method_68427(), 0);
            GL33C.glBindSampler((int)0, (int)0);
            this.setup(shader, module, view, projection, w, h);
            this.draw();
            if (this.selected == AmbienceModule.NewSkyStyle.Cine || this.selected == AmbienceModule.NewSkyStyle.Aurora || this.selected == AmbienceModule.NewSkyStyle.Local) {
                if (this.second == null) {
                    this.second = new SkyFramebuffer(w, h, 32856);
                }
                this.blur("bloom_blur_h", this.first, this.second, 8);
                this.blur("bloom_blur_v", this.second, this.first, 8);
                this.blur("bloom_blur_h", this.first, this.second, 4);
                this.blur("bloom_blur_v", this.second, this.first, 4);
            }
            this.bindDestination(destination, w, h);
            SkyShader copy = this.program("copy");
            copy.bind();
            copy.set("DiffuseSampler", 0);
            SkyGL.bindTexture(this.first.texture(), 0);
            this.draw();
        }
    }

    private void setup(SkyShader shader, AmbienceModule module, Matrix4f view, Matrix4f projection, int w, int h) {
        Color tint = module.newSkyColor.getValue();
        Color background = module.newSkyBackground.getValue();
        double r = (double)tint.getRed() / 255.0;
        double g = (double)tint.getGreen() / 255.0;
        double b = (double)tint.getBlue() / 255.0;
        double alpha = (double)tint.getAlpha() / 255.0;
        Matrix4f inverse = new Matrix4f((Matrix4fc)view).setTranslation(0.0f, 0.0f, 0.0f).invert();
        Vector3f forward = inverse.transformDirection(new Vector3f(0.0f, 0.0f, -1.0f)).normalize();
        Vector3f up = inverse.transformDirection(new Vector3f(0.0f, 1.0f, 0.0f)).normalize();
        Vector3f left = inverse.transformDirection(new Vector3f(-1.0f, 0.0f, 0.0f)).normalize();
        shader.set("DiffuseSampler", 0);
        shader.set("u_Resolution", w, h);
        shader.set("resolution", w, h);
        shader.set("u_Time", this.animationTime);
        shader.set("time", this.animationTime);
        shader.set("u_RealTime", this.realTime);
        shader.set("mixFactor", alpha);
        shader.set("u_Mix", alpha);
        shader.set("u_Color", r, g, b, 1.0);
        shader.set("color", r, g, b);
        shader.set("u_Tint", r, g, b);
        shader.set("u_BackgroundColor", (double)background.getRed() / 255.0, (double)background.getGreen() / 255.0, (double)background.getBlue() / 255.0, (double)background.getAlpha() / 255.0);
        shader.set("u_Scale", 1.0);
        shader.set("u_SkyMode", 1.0);
        shader.set("u_Mouse", 0.0, 0.0);
        shader.set("u_Fixed", module.localSkyMode.getValue() == AmbienceModule.LocalSkyMode.Fixed ? 1.0 : 0.0);
        shader.set("u_Forward", forward.x, forward.y, forward.z);
        shader.set("u_Up", up.x, up.y, up.z);
        shader.set("u_Left", left.x, left.y, left.z);
        shader.set("u_Focal", Math.abs(projection.m11()));
        shader.set("minAlpha", 0.0);
        shader.set("radius", 1.0);
        shader.set("quality", 1.0);
        shader.set("divider", 1.0);
        shader.set("maxSample", 1.0);
    }

    private void updateTime(float speed) {
        long now = System.nanoTime();
        double delta = this.lastNanos == 0L ? 0.0 : Math.clamp((double)(now - this.lastNanos) / 1.0E9, 0.0, 0.1);
        this.lastNanos = now;
        this.realTime += delta;
        this.animationTime += delta * (double)Math.clamp(speed, 0.0f, 20.0f) * 0.8;
    }

    private void ensureTargets(int w, int h) {
        if (this.width != w || this.height != h) {
            this.closeTargets();
        }
        if (this.source == null) {
            this.source = new class_6367("lalahack peak sky mask", w, h, true);
        }
        if (this.first == null) {
            this.first = new SkyFramebuffer(w, h, 32856);
        }
        this.width = w;
        this.height = h;
    }

    private SkyShader program(String name) {
        return this.programs.computeIfAbsent(name, key -> new SkyShader("peak_sky/fullscreen.vsh", "peak_sky/" + key + ".fsh"));
    }

    private void blur(String name, SkyFramebuffer input, SkyFramebuffer output, int radius) {
        output.bind(this.width, this.height);
        SkyShader shader = this.program(name);
        shader.bind();
        shader.set("DiffuseSampler", 0);
        shader.set("OutSize", this.width, this.height);
        shader.set("BlurRadius", (double)radius);
        SkyGL.bindTexture(input.texture(), 0);
        this.draw();
    }

    private void bindDestination(int framebuffer, int w, int h) {
        SkyGL.bindFramebuffer(framebuffer);
        SkyGL.viewport(0, 0, w, h);
        if (GL33C.glCheckFramebufferStatus((int)36160) != 36053) {
            throw new IllegalStateException("Incomplete Peak sky destination");
        }
        this.configureDraw();
    }

    private void configureDraw() {
        SkyGL.disableDepth();
        SkyGL.depthMask(false);
        SkyGL.disableBlend();
        SkyGL.disableCull();
        SkyGL.disableScissor();
        SkyGL.colorMask(true, true, true, true);
        SkyGL.bindVertexArray(this.vao);
        GL33C.glBindSampler((int)0, (int)0);
    }

    private void draw() {
        GL33C.glDrawArrays((int)4, (int)0, (int)3);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loadPanorama() {
        class_2960 id = class_2960.method_60655((String)"lalahack", (String)"textures/sky/peak/nebula_sn3636.jpg");
        try (InputStream input = ((class_3298)class_310.method_1551().method_1478().method_14486(id).orElseThrow()).method_14482();){
            int i;
            BufferedImage image = ImageIO.read(input);
            if (image == null) {
                throw new IOException("Invalid nebula panorama");
            }
            int w = image.getWidth();
            int h = image.getHeight();
            int limit = GL33C.glGetInteger((int)3379);
            if (w < 2 || h < 2 || w != h * 2 || (long)w * (long)h > 0x800000L || w > limit || h > limit) {
                throw new IOException("Invalid panorama dimensions: " + w + "x" + h);
            }
            ByteBuffer pixels = MemoryUtil.memAlloc((int)(w * h * 4));
            int unpack = GL33C.glGetInteger((int)35055);
            int[] stores = new int[]{3317, 3314, 3315, 3316};
            int[] saved = new int[stores.length];
            for (i = 0; i < stores.length; ++i) {
                saved[i] = GL33C.glGetInteger((int)stores[i]);
            }
            try {
                for (int y = 0; y < h; ++y) {
                    for (int x = 0; x < w; ++x) {
                        int rgb = image.getRGB(x, y);
                        pixels.put((byte)(rgb >> 16)).put((byte)(rgb >> 8)).put((byte)rgb).put((byte)-1);
                    }
                }
                pixels.flip();
                GlStateManager._glBindBuffer((int)35052, (int)0);
                GL33C.glPixelStorei((int)3317, (int)1);
                for (i = 1; i < stores.length; ++i) {
                    GL33C.glPixelStorei((int)stores[i], (int)0);
                }
                this.panorama = SkyGL.genTexture();
                SkyGL.bindTexture(this.panorama, 0);
                GL33C.glTexParameteri((int)3553, (int)10241, (int)9729);
                GL33C.glTexParameteri((int)3553, (int)10240, (int)9729);
                GL33C.glTexParameteri((int)3553, (int)10242, (int)10497);
                GL33C.glTexParameteri((int)3553, (int)10243, (int)33071);
                GL33C.glTexParameteri((int)3553, (int)33085, (int)0);
                GL33C.glTexImage2D((int)3553, (int)0, (int)32856, (int)w, (int)h, (int)0, (int)6408, (int)5121, (ByteBuffer)pixels);
            }
            finally {
                MemoryUtil.memFree((Buffer)pixels);
                GlStateManager._glBindBuffer((int)35052, (int)unpack);
                for (i = 0; i < stores.length; ++i) {
                    GL33C.glPixelStorei((int)stores[i], (int)saved[i]);
                }
            }
        }
        catch (IOException error) {
            throw new IllegalStateException("Could not load Peak nebula panorama", error);
        }
    }

    private void closeTargets() {
        if (this.source != null) {
            this.source.method_1238();
        }
        if (this.first != null) {
            this.first.close();
        }
        if (this.second != null) {
            this.second.close();
        }
        this.source = null;
        this.second = null;
        this.first = null;
        this.height = 0;
        this.width = 0;
    }

    private void closeResources() {
        this.closeTargets();
        for (SkyShader shader : this.programs.values()) {
            shader.close();
        }
        this.programs.clear();
        if (this.panorama != 0) {
            SkyGL.deleteTexture(this.panorama);
        }
        if (this.vao != 0) {
            GL33C.glDeleteVertexArrays((int)this.vao);
        }
        this.vao = 0;
        this.panorama = 0;
    }

    @Override
    public void close() {
        this.closeResources();
        this.selected = null;
        this.level = null;
        this.failed = false;
        this.lastNanos = 0L;
        this.realTime = 0.0;
        this.animationTime = 0.0;
    }
}

