/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_1041
 *  net.minecraft.class_10865
 *  net.minecraft.class_10868
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL14C
 *  org.lwjgl.opengl.GL30C
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.strinova.Framebuffer;
import me.alpha432.oyvey.util.render.strinova.PostProcessRenderer;
import me.alpha432.oyvey.util.render.strinova.Shader;
import me.alpha432.oyvey.util.render.strinova.ShaderHelper;
import net.minecraft.class_1041;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL14C;
import org.lwjgl.opengl.GL30C;

public final class StrinovaBlur {
    private static final class_310 MC = class_310.method_1551();
    private static Shader kawase;
    private static Shader copy;
    private static Shader screenCopy;
    private static Shader roundedPanel;
    private static Shader roundedPanelCorners;
    private static Shader bloomMaskShader;
    private static Shader bloomCompositeShader;
    private static Framebuffer source;
    private static Framebuffer bloomMask;
    private static BlurChain bloomChain;
    private static final Map<Integer, BlurChain> chains;
    private static long capturedSourceFrame;
    private static long frameId;

    private StrinovaBlur() {
    }

    public static void beginFrame() {
        ++frameId;
    }

    public static void drawRect(class_332 graphics, int radius, int x, int y, int width, int height, int overlayColor) {
        StrinovaBlur.drawRect(graphics, radius, x, y, width, height, overlayColor, 1.0f);
    }

    public static void drawRect(class_332 graphics, int radius, int x, int y, int width, int height, int overlayColor, float strength) {
        if (width <= 1 || height <= 1) {
            return;
        }
        if ((strength = Math.max(0.0f, Math.min(1.0f, strength))) <= 0.0f) {
            graphics.method_25294(x, y, x + width, y + height, overlayColor);
            return;
        }
        int mainFramebuffer = 0;
        try {
            graphics.method_73199();
            StrinovaBlur.ensure();
            mainFramebuffer = StrinovaBlur.mainFramebuffer();
            if (mainFramebuffer == 0) {
                graphics.method_25294(x, y, x + width, y + height, overlayColor);
                return;
            }
            Framebuffer pong = StrinovaBlur.captureAndBlur((int)mainFramebuffer, (int)radius).pong;
            StrinovaBlur.bindFramebuffer(mainFramebuffer, MC.method_22683().method_4489(), MC.method_22683().method_4506());
            StrinovaBlur.drawBlurredRect(x, y, width, height, strength, pong.texture);
            graphics.method_25294(x, y, x + width, y + height, overlayColor);
        }
        catch (Throwable ignored) {
            StrinovaBlur.bindFramebuffer(StrinovaBlur.mainFramebufferFallback(), MC.method_22683().method_4489(), MC.method_22683().method_4506());
            graphics.method_25294(x, y, x + width, y + height, overlayColor);
        }
    }

    public static void drawRoundedRect(class_332 graphics, int blurRadius, float x, float y, float width, float height, float cornerRadius, int tintColor) {
        if (width <= 1.0f || height <= 1.0f) {
            return;
        }
        try {
            int mainFramebuffer;
            graphics.method_73199();
            StrinovaBlur.ensure();
            if (roundedPanel == null) {
                roundedPanel = new Shader("passthrough.vert", "rounded_panel.frag");
            }
            if ((mainFramebuffer = StrinovaBlur.mainFramebuffer()) == 0) {
                RoundedRect.fill(graphics, x, y, width, height, cornerRadius, tintColor);
                return;
            }
            Framebuffer pong = StrinovaBlur.captureAndBlur((int)mainFramebuffer, (int)blurRadius).pong;
            StrinovaBlur.bindFramebuffer(mainFramebuffer, MC.method_22683().method_4489(), MC.method_22683().method_4506());
            StrinovaBlur.drawRoundedPanel(x, y, width, height, cornerRadius, tintColor, pong.texture);
        }
        catch (Throwable ignored) {
            StrinovaBlur.bindFramebuffer(StrinovaBlur.mainFramebufferFallback(), MC.method_22683().method_4489(), MC.method_22683().method_4506());
            RoundedRect.fill(graphics, x, y, width, height, cornerRadius, tintColor);
        }
    }

    public static void drawRoundedRectCorners(class_332 graphics, int blurRadius, float x, float y, float width, float height, float radiusTopLeft, float radiusTopRight, float radiusBottomRight, float radiusBottomLeft, int overlayColor) {
        if (width <= 1.0f || height <= 1.0f) {
            return;
        }
        try {
            int mainFramebuffer;
            graphics.method_73199();
            StrinovaBlur.ensure();
            if (roundedPanelCorners == null) {
                roundedPanelCorners = new Shader("passthrough.vert", "rounded_panel_corners.frag");
            }
            if ((mainFramebuffer = StrinovaBlur.mainFramebuffer()) == 0) {
                RoundedRect.fill(graphics, x, y, width, height, radiusTopLeft, overlayColor);
                return;
            }
            Framebuffer pong = StrinovaBlur.captureAndBlur((int)mainFramebuffer, (int)blurRadius).pong;
            StrinovaBlur.bindFramebuffer(mainFramebuffer, MC.method_22683().method_4489(), MC.method_22683().method_4506());
            StrinovaBlur.drawRoundedPanelCorners(x, y, width, height, radiusTopLeft, radiusTopRight, radiusBottomRight, radiusBottomLeft, overlayColor, pong.texture);
        }
        catch (Throwable ignored) {
            StrinovaBlur.bindFramebuffer(StrinovaBlur.mainFramebufferFallback(), MC.method_22683().method_4489(), MC.method_22683().method_4506());
            RoundedRect.fill(graphics, x, y, width, height, radiusTopLeft, overlayColor);
        }
    }

    public static void drawBloom(class_332 graphics, int blurRadius, int argb, List<BloomRect> rects) {
        if (rects == null || rects.isEmpty() || argb >>> 24 == 0) {
            return;
        }
        try {
            graphics.method_73199();
            StrinovaBlur.ensure();
            StrinovaBlur.ensureBloom();
            class_1041 window = MC.method_22683();
            int halfWidth = Math.max(1, window.method_4489() / 2);
            int halfHeight = Math.max(1, window.method_4506() / 2);
            if (StrinovaBlur.bloomMask.width != halfWidth || StrinovaBlur.bloomMask.height != halfHeight) {
                bloomMask.resize();
                bloomChain.resize();
            }
            bloomMask.bind();
            bloomMask.setViewport();
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend();
            GL11C.glClearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
            GL11C.glClear((int)16384);
            float scaleX = (float)StrinovaBlur.bloomMask.width / (float)window.method_4486();
            float scaleY = (float)StrinovaBlur.bloomMask.height / (float)window.method_4502();
            bloomMaskShader.bind();
            for (BloomRect rect : rects) {
                float fx = rect.x() * scaleX;
                float fy = rect.y() * scaleY;
                float fw = rect.width() * scaleX;
                float fh = rect.height() * scaleY;
                float maxRadius = Math.min(rect.width(), rect.height()) * 0.5f;
                bloomMaskShader.set("uCenter", fx + fw * 0.5f, (float)StrinovaBlur.bloomMask.height - (fy + fh * 0.5f));
                bloomMaskShader.set("uHalfSize", fw * 0.5f, fh * 0.5f);
                bloomMaskShader.set("uRadii", Math.max(0.0f, Math.min(rect.radiusTopRight(), maxRadius)) * scaleX, Math.max(0.0f, Math.min(rect.radiusBottomRight(), maxRadius)) * scaleX, Math.max(0.0f, Math.min(rect.radiusTopLeft(), maxRadius)) * scaleX, Math.max(0.0f, Math.min(rect.radiusBottomLeft(), maxRadius)) * scaleX);
                PostProcessRenderer.renderRect(fx, fy, fw, fh, StrinovaBlur.bloomMask.width, StrinovaBlur.bloomMask.height);
            }
            GlStateManager._glUseProgram((int)0);
            int iterations = Math.max(2, Math.min(6, blurRadius / 3));
            StrinovaBlur.renderKawase(StrinovaBlur.bloomChain.pong, StrinovaBlur.bloomMask.texture, StrinovaBlur.bloomMask.width, StrinovaBlur.bloomMask.height, 1.0f);
            for (int i = 0; i < iterations; ++i) {
                float offset = (float)i + 1.5f;
                StrinovaBlur.renderKawase(StrinovaBlur.bloomChain.ping, StrinovaBlur.bloomChain.pong.texture, StrinovaBlur.bloomChain.pong.width, StrinovaBlur.bloomChain.pong.height, offset);
                StrinovaBlur.renderKawase(StrinovaBlur.bloomChain.pong, StrinovaBlur.bloomChain.ping.texture, StrinovaBlur.bloomChain.ping.width, StrinovaBlur.bloomChain.ping.height, offset);
            }
            StrinovaBlur.renderKawase(StrinovaBlur.bloomChain.pong, StrinovaBlur.bloomChain.ping.texture, StrinovaBlur.bloomChain.ping.width, StrinovaBlur.bloomChain.ping.height, 1.0f);
            GlStateManager._glUseProgram((int)0);
            StrinovaBlur.bindFramebuffer(StrinovaBlur.mainFramebuffer(), window.method_4489(), window.method_4506());
            GlStateManager._disableDepthTest();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)1, (int)771, (int)1, (int)771);
            bloomCompositeShader.bind();
            ShaderHelper.bindTexture(StrinovaBlur.bloomChain.pong.texture, 0);
            ShaderHelper.bindTexture(StrinovaBlur.bloomMask.texture, 1);
            bloomCompositeShader.set("uTexture", 0);
            bloomCompositeShader.set("uOcclusion", 1);
            bloomCompositeShader.set("uColor", (double)(argb >> 16 & 0xFF) / 255.0, (double)(argb >> 8 & 0xFF) / 255.0, (double)(argb & 0xFF) / 255.0, (double)(argb >>> 24 & 0xFF) / 255.0);
            PostProcessRenderer.beginRender();
            PostProcessRenderer.render();
            PostProcessRenderer.endRender();
            GlStateManager._glUseProgram((int)0);
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
        }
        catch (Throwable ignored) {
            StrinovaBlur.bindFramebuffer(StrinovaBlur.mainFramebufferFallback(), MC.method_22683().method_4489(), MC.method_22683().method_4506());
        }
    }

    private static void ensureBloom() {
        if (bloomMaskShader != null) {
            return;
        }
        bloomMaskShader = new Shader("passthrough.vert", "bloom_mask.frag");
        bloomCompositeShader = new Shader("passthrough.vert", "bloom_composite.frag");
        bloomMask = new Framebuffer(0.5);
        bloomChain = new BlurChain();
    }

    private static void drawRoundedPanel(float x, float y, float width, float height, float cornerRadius, int tintColor, int blurTexture) {
        class_1041 window = MC.method_22683();
        float scaleX = (float)window.method_4489() / (float)window.method_4486();
        float scaleY = (float)window.method_4506() / (float)window.method_4502();
        float fx = x * scaleX;
        float fy = y * scaleY;
        float fw = width * scaleX;
        float fh = height * scaleY;
        float clamped = Math.max(0.0f, Math.min(cornerRadius, Math.min(width, height) * 0.5f));
        GlStateManager._disableDepthTest();
        GlStateManager._enableBlend();
        GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
        roundedPanel.bind();
        ShaderHelper.bindTexture(blurTexture, 0);
        roundedPanel.set("uTexture", 0);
        roundedPanel.set("uCenter", fx + fw * 0.5f, (float)window.method_4506() - (fy + fh * 0.5f));
        roundedPanel.set("uHalfSize", fw * 0.5f, fh * 0.5f);
        roundedPanel.set("uRadius", clamped * scaleX);
        roundedPanel.set("uTint", (double)(tintColor >> 16 & 0xFF) / 255.0, (double)(tintColor >> 8 & 0xFF) / 255.0, (double)(tintColor & 0xFF) / 255.0, (double)(tintColor >>> 24 & 0xFF) / 255.0);
        PostProcessRenderer.renderRect(fx, fy, fw, fh, window.method_4489(), window.method_4506());
        GlStateManager._glUseProgram((int)0);
        GlStateManager._enableBlend();
    }

    private static void drawRoundedPanelCorners(float x, float y, float width, float height, float radiusTopLeft, float radiusTopRight, float radiusBottomRight, float radiusBottomLeft, int tintColor, int blurTexture) {
        class_1041 window = MC.method_22683();
        float scaleX = (float)window.method_4489() / (float)window.method_4486();
        float scaleY = (float)window.method_4506() / (float)window.method_4502();
        float fx = x * scaleX;
        float fy = y * scaleY;
        float fw = width * scaleX;
        float fh = height * scaleY;
        float maxRadius = Math.min(width, height) * 0.5f;
        GlStateManager._disableDepthTest();
        GlStateManager._enableBlend();
        GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
        roundedPanelCorners.bind();
        ShaderHelper.bindTexture(blurTexture, 0);
        roundedPanelCorners.set("uTexture", 0);
        roundedPanelCorners.set("uCenter", fx + fw * 0.5f, (float)window.method_4506() - (fy + fh * 0.5f));
        roundedPanelCorners.set("uHalfSize", fw * 0.5f, fh * 0.5f);
        roundedPanelCorners.set("uRadii", Math.max(0.0f, Math.min(radiusTopRight, maxRadius)) * scaleX, Math.max(0.0f, Math.min(radiusBottomRight, maxRadius)) * scaleX, Math.max(0.0f, Math.min(radiusTopLeft, maxRadius)) * scaleX, Math.max(0.0f, Math.min(radiusBottomLeft, maxRadius)) * scaleX);
        roundedPanelCorners.set("uTint", (double)(tintColor >> 16 & 0xFF) / 255.0, (double)(tintColor >> 8 & 0xFF) / 255.0, (double)(tintColor & 0xFF) / 255.0, (double)(tintColor >>> 24 & 0xFF) / 255.0);
        PostProcessRenderer.renderRect(fx, fy, fw, fh, window.method_4489(), window.method_4506());
        GlStateManager._glUseProgram((int)0);
        GlStateManager._enableBlend();
    }

    public static void onResize() {
        if (source != null) {
            source.resize();
        }
        for (BlurChain chain : chains.values()) {
            chain.resize();
        }
        if (bloomMask != null) {
            bloomMask.resize();
        }
        if (bloomChain != null) {
            bloomChain.resize();
        }
        capturedSourceFrame = -1L;
    }

    private static void ensure() {
        if (kawase != null) {
            return;
        }
        kawase = new Shader("passthrough.vert", "kawase_blur.frag");
        copy = new Shader("passthrough.vert", "passthrough.frag");
        screenCopy = new Shader("passthrough.vert", "screen_passthrough.frag");
        source = new Framebuffer(1.0);
    }

    private static BlurChain captureAndBlur(int mainFramebuffer, int radius) {
        class_1041 window = MC.method_22683();
        if (StrinovaBlur.source.width != window.method_4489() || StrinovaBlur.source.height != window.method_4506()) {
            source.resize();
        }
        if (capturedSourceFrame != frameId) {
            capturedSourceFrame = frameId;
            int mainTexture = StrinovaBlur.mainTexture();
            if (mainTexture > 0) {
                StrinovaBlur.copyTexture(mainTexture, source);
            } else {
                StrinovaBlur.blitFramebuffer(mainFramebuffer, source);
            }
        }
        BlurChain chain = chains.computeIfAbsent(radius, ignored -> new BlurChain());
        if (chain.cachedFrame == frameId) {
            return chain;
        }
        chain.cachedFrame = frameId;
        if (chain.ping.width != Math.max(1, window.method_4489() / 2) || chain.ping.height != Math.max(1, window.method_4506() / 2)) {
            chain.resize();
        }
        int iterations = Math.max(2, Math.min(6, radius / 3));
        StrinovaBlur.renderKawase(chain.pong, StrinovaBlur.source.texture, StrinovaBlur.source.width, StrinovaBlur.source.height, 1.0f);
        for (int i = 0; i < iterations; ++i) {
            float offset = (float)i + 1.5f;
            StrinovaBlur.renderKawase(chain.ping, chain.pong.texture, chain.pong.width, chain.pong.height, offset);
            StrinovaBlur.renderKawase(chain.pong, chain.ping.texture, chain.ping.width, chain.ping.height, offset);
        }
        StrinovaBlur.renderKawase(chain.pong, chain.ping.texture, chain.ping.width, chain.ping.height, 1.0f);
        GlStateManager._glUseProgram((int)0);
        return chain;
    }

    private static void copyTexture(int texture, Framebuffer target) {
        target.bind();
        target.setViewport();
        GlStateManager._disableDepthTest();
        GlStateManager._disableBlend();
        copy.bind();
        ShaderHelper.bindTexture(texture, 0);
        copy.set("uTexture", 0);
        PostProcessRenderer.beginRender();
        PostProcessRenderer.render();
        PostProcessRenderer.endRender();
        GlStateManager._glUseProgram((int)0);
    }

    private static void renderKawase(Framebuffer target, int texture, int textureWidth, int textureHeight, float offset) {
        target.bind();
        target.setViewport();
        GlStateManager._disableDepthTest();
        GlStateManager._disableBlend();
        kawase.bind();
        ShaderHelper.bindTexture(texture, 0);
        kawase.set("uTexture", 0);
        kawase.set("texelSize", 1.0 / (double)textureWidth, 1.0 / (double)textureHeight);
        kawase.set("offset", offset);
        PostProcessRenderer.beginRender();
        PostProcessRenderer.render();
        PostProcessRenderer.endRender();
    }

    private static void drawBlurredRect(int x, int y, int width, int height, float strength, int blurTexture) {
        boolean partialStrength;
        class_1041 window = MC.method_22683();
        float scaleX = (float)window.method_4489() / (float)window.method_4486();
        float scaleY = (float)window.method_4506() / (float)window.method_4502();
        GlStateManager._disableDepthTest();
        screenCopy.bind();
        ShaderHelper.bindTexture(blurTexture, 0);
        screenCopy.set("uTexture", 0);
        boolean bl = partialStrength = strength < 0.999f;
        if (partialStrength) {
            GlStateManager._enableBlend();
            GL14C.glBlendColor((float)0.0f, (float)0.0f, (float)0.0f, (float)strength);
            GlStateManager._blendFuncSeparate((int)32771, (int)32772, (int)0, (int)1);
        } else {
            GlStateManager._disableBlend();
        }
        PostProcessRenderer.renderRect((float)x * scaleX, (float)y * scaleY, (float)width * scaleX, (float)height * scaleY, window.method_4489(), window.method_4506());
        GlStateManager._glUseProgram((int)0);
        if (partialStrength) {
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)0);
            GL14C.glBlendColor((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
        }
        GlStateManager._enableBlend();
    }

    private static void blitFramebuffer(int sourceFramebuffer, Framebuffer target) {
        int oldRead = GL30C.glGetInteger((int)36010);
        int oldDraw = GL30C.glGetInteger((int)36006);
        GL30C.glBindFramebuffer((int)36008, (int)sourceFramebuffer);
        GL30C.glBindFramebuffer((int)36009, (int)target.id());
        GL30C.glReadBuffer((int)36064);
        GL30C.glDrawBuffer((int)36064);
        GL30C.glBlitFramebuffer((int)0, (int)0, (int)MC.method_22683().method_4489(), (int)MC.method_22683().method_4506(), (int)0, (int)0, (int)target.width, (int)target.height, (int)16384, (int)9729);
        GL30C.glBindFramebuffer((int)36008, (int)oldRead);
        GL30C.glBindFramebuffer((int)36009, (int)oldDraw);
    }

    private static int mainFramebuffer() {
        GpuTexture gpuTexture = MC.method_1522().method_30277();
        if (gpuTexture instanceof class_10868) {
            class_10868 texture = (class_10868)gpuTexture;
            return texture.method_68426(((class_10865)RenderSystem.getDevice()).method_68401(), null);
        }
        return 0;
    }

    private static int mainTexture() {
        GpuTexture gpuTexture = MC.method_1522().method_30277();
        if (gpuTexture instanceof class_10868) {
            class_10868 texture = (class_10868)gpuTexture;
            int id = texture.method_68427();
            return GL11C.glIsTexture((int)id) ? id : 0;
        }
        return 0;
    }

    private static int mainFramebufferFallback() {
        try {
            return StrinovaBlur.mainFramebuffer();
        }
        catch (Throwable ignored) {
            return 0;
        }
    }

    private static void bindFramebuffer(int framebuffer, int width, int height) {
        GL30C.glBindFramebuffer((int)36160, (int)framebuffer);
        GlStateManager._viewport((int)0, (int)0, (int)width, (int)height);
        GlStateManager._activeTexture((int)33984);
    }

    static {
        chains = new LinkedHashMap<Integer, BlurChain>(8, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, BlurChain> eldest) {
                if (this.size() <= 4) {
                    return false;
                }
                eldest.getValue().close();
                return true;
            }
        };
        capturedSourceFrame = -1L;
    }

    private static final class BlurChain {
        private final Framebuffer ping = new Framebuffer(0.5);
        private final Framebuffer pong = new Framebuffer(0.5);
        private long cachedFrame = -1L;

        private BlurChain() {
        }

        private void resize() {
            this.ping.resize();
            this.pong.resize();
        }

        private void close() {
            this.ping.close();
            this.pong.close();
        }
    }

    public record BloomRect(float x, float y, float width, float height, float radiusTopLeft, float radiusTopRight, float radiusBottomRight, float radiusBottomLeft) {
    }
}

