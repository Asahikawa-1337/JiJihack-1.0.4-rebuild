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
 *  net.minecraft.class_442
 *  net.minecraft.class_500
 *  net.minecraft.class_526
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL30C
 */
package me.alpha432.oyvey.util.render.menu;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.client.ClientSetting;
import me.alpha432.oyvey.util.render.strinova.PostProcessRenderer;
import me.alpha432.oyvey.util.render.strinova.Shader;
import net.minecraft.class_1041;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_526;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;

public final class MainMenuShaderRenderer {
    private static final class_310 MC = class_310.method_1551();
    private static final long START_NANOS = System.nanoTime();
    private static Shader backgroundShader;
    private static Shader buttonShader;
    private static Shader loadingShader;
    private static boolean backgroundUnavailable;
    private static boolean buttonUnavailable;
    private static boolean loadingUnavailable;
    private static boolean loadingScreenShown;
    private static boolean enabled;

    private MainMenuShaderRenderer() {
    }

    public static boolean isEnabled() {
        ClientSetting settings = ClientSetting.getInstance();
        return enabled && (settings == null || settings.theme.getValue() != false);
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isTitleScreenActive() {
        return MainMenuShaderRenderer.isEnabled() && MainMenuShaderRenderer.MC.field_1755 instanceof class_442;
    }

    public static boolean isMenuBackgroundActive() {
        return MainMenuShaderRenderer.isEnabled() && MainMenuShaderRenderer.MC.field_1687 == null && MainMenuShaderRenderer.MC.field_1755 != null;
    }

    public static boolean claimLoadingScreen() {
        if (!MainMenuShaderRenderer.isEnabled() || loadingScreenShown) {
            return false;
        }
        loadingScreenShown = true;
        return true;
    }

    public static boolean drawTitleBackground(class_332 graphics) {
        if (!MainMenuShaderRenderer.isMenuBackgroundActive()) {
            return false;
        }
        Shader shader = MainMenuShaderRenderer.background();
        return shader != null && MainMenuShaderRenderer.draw(graphics, shader, 0, 0, graphics.method_51421(), graphics.method_51443(), 1.0f, false);
    }

    public static boolean isMenuButtonScreen() {
        return MainMenuShaderRenderer.isEnabled() && (MainMenuShaderRenderer.MC.field_1755 instanceof class_442 || MainMenuShaderRenderer.MC.field_1755 instanceof class_526 || MainMenuShaderRenderer.MC.field_1755 instanceof class_500);
    }

    public static boolean drawButton(class_332 graphics, int x, int y, int width, int height, float alpha) {
        if (!MainMenuShaderRenderer.isMenuButtonScreen()) {
            return false;
        }
        Shader shader = MainMenuShaderRenderer.button();
        return shader != null && MainMenuShaderRenderer.draw(graphics, shader, x, y, width, height, alpha, true);
    }

    public static boolean drawLoading(class_332 graphics, float alpha) {
        if (!MainMenuShaderRenderer.isEnabled()) {
            return false;
        }
        Shader shader = MainMenuShaderRenderer.loading();
        return shader != null && MainMenuShaderRenderer.draw(graphics, shader, 0, 0, graphics.method_51421(), graphics.method_51443(), alpha, true);
    }

    private static Shader background() {
        if (backgroundShader == null && !backgroundUnavailable) {
            try {
                backgroundShader = new Shader("earthhack_menu.vert", "earthhack_menu.frag");
            }
            catch (Throwable throwable) {
                backgroundUnavailable = true;
                MainMenuShaderRenderer.logLoadFailure("menu", throwable);
            }
        }
        return backgroundShader;
    }

    private static Shader button() {
        if (buttonShader == null && !buttonUnavailable) {
            try {
                buttonShader = new Shader("earthhack_menu.vert", "earthhack_menu_button.frag");
            }
            catch (Throwable throwable) {
                buttonUnavailable = true;
                MainMenuShaderRenderer.logLoadFailure("menu button", throwable);
            }
        }
        return buttonShader;
    }

    private static Shader loading() {
        if (loadingShader == null && !loadingUnavailable) {
            try {
                loadingShader = new Shader("earthhack_menu.vert", "earthhack_loading.frag");
            }
            catch (Throwable throwable) {
                loadingUnavailable = true;
                MainMenuShaderRenderer.logLoadFailure("loading", throwable);
            }
        }
        return loadingShader;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean draw(class_332 graphics, Shader shader, int x, int y, int width, int height, float alpha, boolean useColor) {
        if (width <= 0 || height <= 0) {
            return false;
        }
        int previousProgram = 0;
        boolean programCaptured = false;
        try {
            graphics.method_73199();
            previousProgram = GL11C.glGetInteger((int)35725);
            programCaptured = true;
            if (!MainMenuShaderRenderer.bindMainTarget()) {
                boolean bl = false;
                return bl;
            }
            class_1041 window = MC.method_22683();
            float scaleX = (float)window.method_4489() / (float)window.method_4486();
            float scaleY = (float)window.method_4506() / (float)window.method_4502();
            GlStateManager._disableDepthTest();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
            shader.bind();
            shader.set("InputResolution", window.method_4489(), window.method_4506());
            shader.set("time", MainMenuShaderRenderer.elapsedSeconds());
            if (useColor) {
                shader.set("color", 1.0, 1.0, 1.0, MainMenuShaderRenderer.clamp(alpha));
            }
            PostProcessRenderer.renderRect((float)x * scaleX, (float)y * scaleY, (float)width * scaleX, (float)height * scaleY, window.method_4489(), window.method_4506());
            boolean bl = true;
            return bl;
        }
        catch (Throwable throwable) {
            OyVey.LOGGER.error("Failed to render Earthhack menu shader", throwable);
            boolean bl = false;
            return bl;
        }
        finally {
            if (programCaptured) {
                GlStateManager._glUseProgram((int)previousProgram);
            }
            GlStateManager._enableBlend();
        }
    }

    private static boolean bindMainTarget() {
        GpuTexture gpuTexture = MC.method_1522().method_30277();
        if (!(gpuTexture instanceof class_10868)) {
            return false;
        }
        class_10868 texture = (class_10868)gpuTexture;
        int framebuffer = texture.method_68426(((class_10865)RenderSystem.getDevice()).method_68401(), null);
        if (framebuffer <= 0) {
            return false;
        }
        class_1041 window = MC.method_22683();
        GL30C.glBindFramebuffer((int)36160, (int)framebuffer);
        GlStateManager._viewport((int)0, (int)0, (int)window.method_4489(), (int)window.method_4506());
        return true;
    }

    private static float elapsedSeconds() {
        return (float)(System.nanoTime() - START_NANOS) / 1.0E9f * 0.6f;
    }

    private static float clamp(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    private static void logLoadFailure(String shader, Throwable throwable) {
        OyVey.LOGGER.error("Unable to compile Earthhack {} shader; vanilla rendering will be used for that surface", (Object)shader, (Object)throwable);
    }

    static {
        enabled = true;
    }
}

