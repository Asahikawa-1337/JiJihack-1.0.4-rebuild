/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_10865
 *  net.minecraft.class_10868
 *  net.minecraft.class_238
 *  net.minecraft.class_276
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_6367
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL13C
 *  org.lwjgl.opengl.GL15C
 *  org.lwjgl.opengl.GL20C
 *  org.lwjgl.opengl.GL30C
 *  org.lwjgl.opengl.GL33C
 *  org.lwjgl.system.MemoryStack
 */
package me.alpha432.oyvey.manager;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.EnumMap;
import java.util.Map;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.ShaderModule;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.shader.MaskOccupancyCache;
import me.alpha432.oyvey.util.render.shader.ShaderProgram;
import me.alpha432.oyvey.util.render.strinova.Framebuffer;
import me.alpha432.oyvey.util.render.strinova.PostProcessRenderer;
import me.alpha432.oyvey.util.render.strinova.ShaderHelper;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import net.minecraft.class_238;
import net.minecraft.class_276;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_6367;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;

public final class ShaderManager {
    private static final class_310 MC = class_310.method_1551();
    private static final class_2960 TEXTURE_SHADER = class_2960.method_60655((String)"lalahack", (String)"textures/shader");
    private static final Map<ShaderModule.ShaderMode, String> FRAGMENTS = Map.ofEntries(Map.entry(ShaderModule.ShaderMode.COLOR, "color.fsh"), Map.entry(ShaderModule.ShaderMode.GRADIENT, "gradient.fsh"), Map.entry(ShaderModule.ShaderMode.TRUCHET, "truchet.fsh"), Map.entry(ShaderModule.ShaderMode.LINES, "lines.fsh"), Map.entry(ShaderModule.ShaderMode.FLOWERS, "flowers.fsh"), Map.entry(ShaderModule.ShaderMode.SOUP, "soup.fsh"), Map.entry(ShaderModule.ShaderMode.FLUID, "fluid.fsh"), Map.entry(ShaderModule.ShaderMode.CIRCLE, "circle.fsh"), Map.entry(ShaderModule.ShaderMode.NEON, "neon.fsh"), Map.entry(ShaderModule.ShaderMode.TEXTURE, "texture.fsh"), Map.entry(ShaderModule.ShaderMode.SMOOTH, "smooth.fsh"));
    private final Map<ShaderModule.ShaderMode, ShaderProgram> programs = new EnumMap<ShaderModule.ShaderMode, ShaderProgram>(ShaderModule.ShaderMode.class);
    private ShaderProgram holeGlowProgram;
    private ShaderProgram ambienceBloomProgram;
    private Framebuffer ambienceBloomBuffer;
    private Framebuffer holeGlowMask;
    private class_276 handMaskTarget;
    private boolean handMaskReady;
    private boolean entityMaskRequested;
    private boolean entityFailureLogged;
    private final MaskOccupancyCache occupancyCache = new MaskOccupancyCache();
    private ShaderProgram handMaskMergeProgram;
    private float ticks;
    private static float offset;
    private int adaptiveSampleStep = 1;
    private int lowFpsFrames;
    private int stableFpsFrames;

    public void beginHandFrame() {
        this.handMaskReady = false;
        this.entityMaskRequested = false;
        ShaderModule module = ShaderModule.getInstance();
        if (module == null || !module.isEnabled() || !module.hands.getValue().booleanValue() || ShaderManager.MC.field_1724 == null || !ShaderManager.MC.field_1690.method_31044().method_31034() || ShaderManager.MC.field_1690.field_1842) {
            return;
        }
        int width = MC.method_22683().method_4489();
        int height = MC.method_22683().method_4506();
        if (width <= 0 || height <= 0) {
            return;
        }
        if (this.handMaskTarget == null) {
            this.handMaskTarget = new class_6367("lalahack hand mask", width, height, true);
        } else if (this.handMaskTarget.field_1482 != width || this.handMaskTarget.field_1481 != height) {
            this.handMaskTarget.method_1234(width, height);
        }
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.handMaskTarget.method_30277(), 0, this.handMaskTarget.method_30278(), 1.0);
    }

    public class_276 getHandMaskTarget() {
        return this.handMaskTarget;
    }

    public void markHandMaskReady() {
        this.handMaskReady = true;
    }

    public void markEntityMaskRequested() {
        this.entityMaskRequested = true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean renderEntityOutline(ShaderModule module, class_276 outlineTarget) {
        boolean hasHands;
        if (module == null) {
            return false;
        }
        boolean bl = hasHands = this.handMaskReady && module.hands.getValue() != false;
        if (!this.entityMaskRequested && !hasHands) {
            return true;
        }
        if (!this.entityMaskRequested) {
            outlineTarget = null;
        }
        if (this.handMaskReady && module.hands.getValue().booleanValue()) {
            this.handMaskReady = false;
            if (outlineTarget == null) {
                outlineTarget = this.handMaskTarget;
            } else {
                this.mergeHandMask(outlineTarget);
            }
        }
        if (outlineTarget == null) {
            return false;
        }
        int maskTexture = ShaderManager.textureId(outlineTarget);
        int mainFramebuffer = ShaderManager.framebufferId(MC.method_1522());
        if (maskTexture <= 0 || mainFramebuffer <= 0) {
            return false;
        }
        try {
            ShaderProgram program = this.program(module.shader.getValue());
            if (program == null) {
                return false;
            }
            RenderState state = RenderState.capture();
            MaskTextureState maskState = null;
            try {
                boolean useOccupancy;
                int radius = module.lineWidth.getValue();
                boolean bl2 = useOccupancy = radius >= 3;
                if (useOccupancy) {
                    this.occupancyCache.update(maskTexture, outlineTarget.field_1482, outlineTarget.field_1481, radius);
                }
                GlStateManager._glBindFramebuffer((int)36160, (int)mainFramebuffer);
                GlStateManager._viewport((int)0, (int)0, (int)MC.method_22683().method_4489(), (int)MC.method_22683().method_4506());
                GlStateManager._disableDepthTest();
                GlStateManager._disableCull();
                GlStateManager._disableScissorTest();
                GlStateManager._colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
                GlStateManager._enableBlend();
                GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)0);
                program.bind();
                program.set("MaskTileSize", 0);
                if (useOccupancy) {
                    this.occupancyCache.bind(program);
                }
                maskState = MaskTextureState.bindAndClamp(maskTexture);
                this.setup(program, module, outlineTarget.field_1482, outlineTarget.field_1481);
                PostProcessRenderer.beginRender();
                PostProcessRenderer.render();
                PostProcessRenderer.endRender();
            }
            finally {
                if (maskState != null) {
                    maskState.restore();
                }
                state.restore();
            }
            this.entityFailureLogged = false;
            return true;
        }
        catch (Throwable throwable) {
            if (!this.entityFailureLogged) {
                this.entityFailureLogged = true;
                OyVey.LOGGER.error("Failed to render entity shader {}", (Object)module.shader.getValue(), (Object)throwable);
            }
            return false;
        }
    }

    public void reload() {
        this.occupancyCache.close();
        this.entityMaskRequested = false;
        this.entityFailureLogged = false;
        this.handMaskReady = false;
        if (this.handMaskTarget != null) {
            this.handMaskTarget.method_1238();
            this.handMaskTarget = null;
        }
        if (this.handMaskMergeProgram != null) {
            this.handMaskMergeProgram.close();
            this.handMaskMergeProgram = null;
        }
        for (ShaderProgram program : this.programs.values()) {
            try {
                program.close();
            }
            catch (Throwable throwable) {}
        }
        this.programs.clear();
        if (this.holeGlowProgram != null) {
            this.holeGlowProgram.close();
            this.holeGlowProgram = null;
        }
        if (this.holeGlowMask != null) {
            this.holeGlowMask.close();
            this.holeGlowMask = null;
        }
        if (this.ambienceBloomProgram != null) {
            this.ambienceBloomProgram.close();
            this.ambienceBloomProgram = null;
        }
        if (this.ambienceBloomBuffer != null) {
            this.ambienceBloomBuffer.close();
            this.ambienceBloomBuffer = null;
        }
        this.ticks = 0.0f;
        this.adaptiveSampleStep = 1;
        this.lowFpsFrames = 0;
        this.stableFpsFrames = 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void mergeHandMask(class_276 outlineTarget) {
        int source = ShaderManager.textureId(this.handMaskTarget);
        int destination = ShaderManager.framebufferId(outlineTarget);
        if (source <= 0 || destination <= 0) {
            return;
        }
        RenderState state = RenderState.capture();
        MaskTextureState textureState = null;
        try {
            if (this.handMaskMergeProgram == null) {
                this.handMaskMergeProgram = new ShaderProgram("hand_mask_copy.fsh");
            }
            GlStateManager._glBindFramebuffer((int)36160, (int)destination);
            GlStateManager._viewport((int)0, (int)0, (int)outlineTarget.field_1482, (int)outlineTarget.field_1481);
            GlStateManager._disableDepthTest();
            GlStateManager._disableCull();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
            this.handMaskMergeProgram.bind();
            this.handMaskMergeProgram.set("DiffuseSampler", 0);
            this.handMaskMergeProgram.set("InSize", outlineTarget.field_1482, outlineTarget.field_1481);
            textureState = MaskTextureState.bindAndClamp(source);
            PostProcessRenderer.beginRender();
            PostProcessRenderer.render();
            PostProcessRenderer.endRender();
        }
        catch (Throwable throwable) {
            OyVey.LOGGER.error("Failed to merge the hand shader mask", throwable);
        }
        finally {
            if (textureState != null) {
                textureState.restore();
            }
            state.restore();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderAmbienceBloom(float blur, float intensity) {
        int mainFramebuffer;
        if (MC.method_1522() == null) {
            return;
        }
        if (this.ambienceBloomProgram == null) {
            this.ambienceBloomProgram = new ShaderProgram("bloom.fsh");
        }
        if (this.ambienceBloomBuffer == null) {
            this.ambienceBloomBuffer = new Framebuffer(1.0);
        }
        if (this.ambienceBloomBuffer.width != MC.method_22683().method_4489() || this.ambienceBloomBuffer.height != MC.method_22683().method_4506()) {
            this.ambienceBloomBuffer.resize();
        }
        if ((mainFramebuffer = ShaderManager.framebufferId(MC.method_1522())) <= 0 || this.ambienceBloomBuffer.texture <= 0) {
            return;
        }
        RenderState state = RenderState.capture();
        MaskTextureState maskState = null;
        try {
            GL30C.glBindFramebuffer((int)36008, (int)mainFramebuffer);
            GL30C.glBindFramebuffer((int)36009, (int)this.ambienceBloomBuffer.id());
            GL30C.glBlitFramebuffer((int)0, (int)0, (int)MC.method_22683().method_4489(), (int)MC.method_22683().method_4506(), (int)0, (int)0, (int)this.ambienceBloomBuffer.width, (int)this.ambienceBloomBuffer.height, (int)16384, (int)9728);
            GL30C.glBindFramebuffer((int)36160, (int)mainFramebuffer);
            GlStateManager._viewport((int)0, (int)0, (int)MC.method_22683().method_4489(), (int)MC.method_22683().method_4506());
            GlStateManager._disableDepthTest();
            GlStateManager._disableCull();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)0);
            this.ambienceBloomProgram.bind();
            maskState = MaskTextureState.bindAndClamp(this.ambienceBloomBuffer.texture);
            this.ambienceBloomProgram.set("DiffuseSampler", 0);
            this.ambienceBloomProgram.set("resolution", MC.method_22683().method_4489(), MC.method_22683().method_4506());
            this.ambienceBloomProgram.set("blur", 1.0f / Math.max(1.0f, blur));
            this.ambienceBloomProgram.set("intensity", Math.max(0.0f, Math.min(1.0f, intensity)));
            PostProcessRenderer.beginRender();
            PostProcessRenderer.render();
            PostProcessRenderer.endRender();
        }
        finally {
            if (maskState != null) {
                maskState.restore();
            }
            state.restore();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderHoleGlow(class_4587 matrices, Iterable<class_238> boxes, Color color, int quality) {
        int mainFramebuffer;
        if (boxes == null || color == null || MC.method_1522() == null) {
            return;
        }
        if (this.holeGlowProgram == null) {
            this.holeGlowProgram = new ShaderProgram("glow.fsh");
        }
        if (this.holeGlowMask == null) {
            this.holeGlowMask = new Framebuffer(1.0);
        }
        if (this.holeGlowMask.width != MC.method_22683().method_4489() || this.holeGlowMask.height != MC.method_22683().method_4506()) {
            this.holeGlowMask.resize();
        }
        if ((mainFramebuffer = ShaderManager.framebufferId(MC.method_1522())) <= 0 || this.holeGlowMask.texture <= 0) {
            return;
        }
        RenderState state = RenderState.capture();
        MaskTextureState maskState = null;
        try {
            this.holeGlowMask.bind();
            this.holeGlowMask.setViewport();
            GlStateManager._disableDepthTest();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)0);
            GL11C.glClearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
            GL11C.glClear((int)16384);
            for (class_238 box : boxes) {
                RenderUtil.drawBoxFilled(matrices, box, new Color(255, 255, 255, 255));
            }
            this.holeGlowMask.unbind();
            GlStateManager._glBindFramebuffer((int)36160, (int)mainFramebuffer);
            GlStateManager._viewport((int)0, (int)0, (int)MC.method_22683().method_4489(), (int)MC.method_22683().method_4506());
            this.holeGlowProgram.bind();
            maskState = MaskTextureState.bindAndClamp(this.holeGlowMask.texture);
            this.holeGlowProgram.set("DiffuseSampler", 0);
            this.holeGlowProgram.set("InSize", this.holeGlowMask.width, this.holeGlowMask.height);
            this.holeGlowProgram.set("quality", Math.max(1, Math.min(50, quality)));
            this.holeGlowProgram.set("alpha0", -1.0f);
            this.holeGlowProgram.set("overlay", 0);
            float red = (float)color.getRed() / 255.0f;
            float green = (float)color.getGreen() / 255.0f;
            float blue = (float)color.getBlue() / 255.0f;
            float alpha = (float)color.getAlpha() / 255.0f;
            this.holeGlowProgram.set("color", red, green, blue, alpha);
            this.holeGlowProgram.set("outlinecolor", red, green, blue, alpha);
            PostProcessRenderer.beginRender();
            PostProcessRenderer.render();
            PostProcessRenderer.endRender();
        }
        finally {
            if (maskState != null) {
                maskState.restore();
            }
            state.restore();
        }
    }

    public void tick() {
        offset += 0.01f;
    }

    public static float getOffset() {
        return offset;
    }

    public static void advanceOffset(float amount) {
        offset += amount;
    }

    public int getOutlineWorker(ShaderModule module) {
        return switch (module.outlineType.getValue()) {
            default -> throw new MatchException(null, null);
            case ShaderModule.OutlineType.SOLID, ShaderModule.OutlineType.GLOW -> 0;
            case ShaderModule.OutlineType.OVERLAY -> 1;
            case ShaderModule.OutlineType.MULTILAYER -> 2;
        };
    }

    public static boolean isGlow(ShaderModule module) {
        return module.outlineType.getValue() != ShaderModule.OutlineType.SOLID;
    }

    private ShaderProgram program(ShaderModule.ShaderMode mode) {
        ShaderProgram existing = this.programs.get((Object)mode);
        if (existing != null) {
            return existing;
        }
        String fragment = FRAGMENTS.get((Object)mode);
        if (fragment == null) {
            return null;
        }
        ShaderProgram created = new ShaderProgram(fragment);
        this.programs.put(mode, created);
        return created;
    }

    private void setup(ShaderProgram program, ShaderModule module, int width, int height) {
        Color fill = module.createFill();
        Color fill2 = module.createFill2();
        Color outline = module.createOutline();
        Color outline2 = module.createOutline2();
        float fillAlpha = module.getAlpha();
        float outlineAlpha = module.getOutlineAlpha();
        int overlay = this.getOutlineWorker(module);
        float alpha0 = ShaderManager.isGlow(module) ? -1.0f : 1.0f;
        int sampleStep = ShaderManager.outlineSampleStep(module);
        sampleStep = Math.max(sampleStep, this.adaptiveSampleStep(module));
        program.set("DiffuseSampler", 0);
        program.set("InSize", width, height);
        program.set("resolution", MC.method_22683().method_4486(), MC.method_22683().method_4502());
        program.set("quality", module.lineWidth.getValue());
        program.set("sampleStep", sampleStep);
        program.set("sampleWeight", (float)(sampleStep * sampleStep));
        program.set("overlay", overlay);
        program.set("alpha0", alpha0);
        program.set("time", this.ticks);
        program.set("color", ShaderManager.red(fill), ShaderManager.green(fill), ShaderManager.blue(fill), fillAlpha);
        program.set("outlinecolor", ShaderManager.red(outline), ShaderManager.green(outline), ShaderManager.blue(outline), outlineAlpha);
        program.set("outlineColor", ShaderManager.red(outline), ShaderManager.green(outline), ShaderManager.blue(outline), outlineAlpha);
        program.set("alpha", fillAlpha);
        program.set("alpha1", fillAlpha);
        program.set("alpha2", outlineAlpha);
        switch (module.shader.getValue()) {
            case COLOR: 
            case SMOOTH: {
                break;
            }
            case GRADIENT: {
                program.set("alpha1", outlineAlpha);
                program.set("alpha2", fillAlpha);
                program.set("oct", 10);
                program.set("factor", module.factor.getValue().floatValue());
                program.set("moreGradient", module.fractal.getValue().floatValue());
                this.advance(module);
                break;
            }
            case TRUCHET: {
                program.set("alpha1", fillAlpha);
                program.set("alpha2", outlineAlpha);
                program.set("first", 1.0f, 1.0f, 1.0f, 1.0f);
                program.set("second", 0.0f, 0.0f, 0.0f);
                program.set("third", 0.0f, 0.0f, 0.0f);
                program.set("ffirst", ShaderManager.red(outline), ShaderManager.green(outline), ShaderManager.blue(outline), outlineAlpha);
                program.set("fsecond", 0.0f, 0.0f, 0.0f);
                program.set("fthird", 0.0f, 0.0f, 0.0f);
                program.set("oct", module.count.getValue());
                this.advance(module);
                break;
            }
            case LINES: {
                program.set("alpha1", fillAlpha);
                program.set("alpha2", outlineAlpha);
                program.set("first", 0.0f, 0.0f, 0.0f, 1.0f);
                program.set("second", ShaderManager.red(fill), ShaderManager.green(fill), ShaderManager.blue(fill));
                program.set("third", ShaderManager.red(fill), ShaderManager.green(fill), ShaderManager.blue(fill));
                program.set("ffirst", ShaderManager.red(outline), ShaderManager.green(outline), ShaderManager.blue(outline), outlineAlpha);
                program.set("fsecond", ShaderManager.red(fill), ShaderManager.green(fill), ShaderManager.blue(fill));
                program.set("fthird", ShaderManager.red(fill), ShaderManager.green(fill), ShaderManager.blue(fill));
                program.set("oct", module.count.getValue());
                this.advance(module);
                break;
            }
            case FLOWERS: {
                this.advance(module);
                break;
            }
            case SOUP: {
                this.advance(module);
                break;
            }
            case FLUID: {
                program.set("alpha", fillAlpha);
                program.set("alpha2", outlineAlpha);
                program.set("color", ShaderManager.red(fill), ShaderManager.green(fill), ShaderManager.blue(fill), 1.0f);
                this.advance(module);
                break;
            }
            case CIRCLE: {
                program.set("color1", ShaderManager.red(fill), ShaderManager.green(fill), ShaderManager.blue(fill), ShaderManager.alpha(fill));
                program.set("color2", ShaderManager.red(fill2), ShaderManager.green(fill2), ShaderManager.blue(fill2), ShaderManager.alpha(fill2));
                program.set("outline1", ShaderManager.red(outline), ShaderManager.green(outline), ShaderManager.blue(outline), ShaderManager.alpha(outline));
                program.set("outline2", ShaderManager.red(outline2), ShaderManager.green(outline2), ShaderManager.blue(outline2), ShaderManager.alpha(outline2));
                program.set("steps", module.steps.getValue().floatValue());
                this.advance(module);
                break;
            }
            case NEON: {
                this.advance(module);
                break;
            }
            case TEXTURE: {
                this.bindTextureShader(program);
            }
        }
    }

    private void bindTextureShader(ShaderProgram program) {
        GpuTexture gpuTexture = MC.method_1531().method_4619(TEXTURE_SHADER).method_68004();
        if (gpuTexture instanceof class_10868) {
            class_10868 texture = (class_10868)gpuTexture;
            ShaderHelper.bindTexture(texture.method_68427(), 1);
            program.set("TextureSampler", 1);
        }
    }

    private void advance(ShaderModule module) {
        this.ticks += (float)module.speed.getValue().intValue() * 0.001f;
    }

    private static int outlineSampleStep(ShaderModule module) {
        if (!ShaderManager.isGlow(module)) {
            return 1;
        }
        int width = module.lineWidth.getValue();
        if (width >= 12) {
            return 3;
        }
        if (width >= 4) {
            return 2;
        }
        return 1;
    }

    private int adaptiveSampleStep(ShaderModule module) {
        if (!ShaderManager.isGlow(module)) {
            return 1;
        }
        int fps = MC.method_47599();
        if (fps > 0 && fps < 40) {
            ++this.lowFpsFrames;
            this.stableFpsFrames = 0;
            if (this.lowFpsFrames >= 10) {
                this.adaptiveSampleStep = Math.min(3, this.adaptiveSampleStep + 1);
                this.lowFpsFrames = 0;
            }
        } else if (fps >= 55) {
            ++this.stableFpsFrames;
            this.lowFpsFrames = 0;
            if (this.stableFpsFrames >= 60) {
                this.adaptiveSampleStep = Math.max(1, this.adaptiveSampleStep - 1);
                this.stableFpsFrames = 0;
            }
        } else {
            this.lowFpsFrames = 0;
            this.stableFpsFrames = 0;
        }
        return this.adaptiveSampleStep;
    }

    private static int textureId(class_276 target) {
        class_10868 texture;
        GpuTexture gpuTexture = target.method_30277();
        return gpuTexture instanceof class_10868 && GL11C.glIsTexture((int)(texture = (class_10868)gpuTexture).method_68427()) ? texture.method_68427() : 0;
    }

    private static int framebufferId(class_276 target) {
        if (target.method_30277() instanceof class_10868 texture && RenderSystem.getDevice() instanceof class_10865 device) {
            return texture.method_68426(device.method_68401(), null);
        }
        return 0;
    }
    private static float red(Color color) {
        return (float)color.getRed() / 255.0f;
    }

    private static float green(Color color) {
        return (float)color.getGreen() / 255.0f;
    }

    private static float blue(Color color) {
        return (float)color.getBlue() / 255.0f;
    }

    private static float alpha(Color color) {
        return (float)color.getAlpha() / 255.0f;
    }

    private record RenderState(int framebuffer, int readFramebuffer, int program, int activeTexture, int texture0, int texture1, int texture2, int sampler0, int sampler1, int sampler2, int vao, int arrayBuffer, int elementArrayBuffer, int srcRgb, int dstRgb, int srcAlpha, int dstAlpha, boolean blend, boolean depth, boolean cull, boolean scissor, int colorMask, int viewportX, int viewportY, int viewportWidth, int viewportHeight) {
        private static RenderState capture() {
            try (MemoryStack stack = MemoryStack.stackPush();){
                IntBuffer viewport = stack.mallocInt(4);
                IntBuffer mask = stack.mallocInt(4);
                GL11C.glGetIntegerv((int)3107, (IntBuffer)mask);
                GL11C.glGetIntegerv((int)2978, (IntBuffer)viewport);
                int activeTexture = GL11C.glGetInteger((int)34016);
                GlStateManager._activeTexture((int)33984);
                int texture0 = GL11C.glGetInteger((int)32873);
                int sampler0 = GL33C.glGetInteger((int)35097);
                GlStateManager._activeTexture((int)33985);
                int texture1 = GL11C.glGetInteger((int)32873);
                int sampler1 = GL33C.glGetInteger((int)35097);
                GlStateManager._activeTexture((int)33986);
                int texture2 = GL11C.glGetInteger((int)32873);
                int sampler2 = GL33C.glGetInteger((int)35097);
                GlStateManager._activeTexture((int)activeTexture);
                RenderState renderState = new RenderState(GL30C.glGetInteger((int)36006), GL30C.glGetInteger((int)36010), GL20C.glGetInteger((int)35725), activeTexture, texture0, texture1, texture2, sampler0, sampler1, sampler2, GL30C.glGetInteger((int)34229), GL15C.glGetInteger((int)34964), GL15C.glGetInteger((int)34965), GL11C.glGetInteger((int)32969), GL11C.glGetInteger((int)32968), GL11C.glGetInteger((int)32971), GL11C.glGetInteger((int)32970), GL11C.glIsEnabled((int)3042), GL11C.glIsEnabled((int)2929), GL11C.glIsEnabled((int)2884), GL11C.glIsEnabled((int)3089), mask.get(0) | mask.get(1) << 1 | mask.get(2) << 2 | mask.get(3) << 3, viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
                return renderState;
            }
        }

        private void restore() {
            GlStateManager._glUseProgram((int)this.program);
            GlStateManager._glBindFramebuffer((int)36160, (int)this.framebuffer);
            GlStateManager._glBindFramebuffer((int)36008, (int)this.readFramebuffer);
            GlStateManager._viewport((int)this.viewportX, (int)this.viewportY, (int)this.viewportWidth, (int)this.viewportHeight);
            GlStateManager._glBindVertexArray((int)this.vao);
            GlStateManager._glBindBuffer((int)34962, (int)this.arrayBuffer);
            GlStateManager._glBindBuffer((int)34963, (int)this.elementArrayBuffer);
            GlStateManager._activeTexture((int)33984);
            GlStateManager._bindTexture((int)this.texture0);
            GL33C.glBindSampler((int)0, (int)this.sampler0);
            GlStateManager._activeTexture((int)33985);
            GlStateManager._bindTexture((int)this.texture1);
            GL33C.glBindSampler((int)1, (int)this.sampler1);
            GlStateManager._activeTexture((int)33986);
            GlStateManager._bindTexture((int)this.texture2);
            GL33C.glBindSampler((int)2, (int)this.sampler2);
            GlStateManager._activeTexture((int)this.activeTexture);
            if (this.scissor) {
                GlStateManager._enableScissorTest();
            } else {
                GlStateManager._disableScissorTest();
            }
            GlStateManager._colorMask(((this.colorMask & 1) != 0 ? 1 : 0) != 0, ((this.colorMask & 2) != 0 ? 1 : 0) != 0, ((this.colorMask & 4) != 0 ? 1 : 0) != 0, ((this.colorMask & 8) != 0 ? 1 : 0) != 0);
            GlStateManager._blendFuncSeparate((int)this.srcRgb, (int)this.dstRgb, (int)this.srcAlpha, (int)this.dstAlpha);
            if (this.blend) {
                GlStateManager._enableBlend();
            } else {
                GlStateManager._disableBlend();
            }
            if (this.depth) {
                GlStateManager._enableDepthTest();
            } else {
                GlStateManager._disableDepthTest();
            }
            if (this.cull) {
                GlStateManager._enableCull();
            } else {
                GlStateManager._disableCull();
            }
        }
    }

    private record MaskTextureState(int previousActiveTexture, int previousTexture, int previousSampler, int maskTexture, int wrapS, int wrapT, int minFilter, int magFilter, float borderR, float borderG, float borderB, float borderA) {
        private static MaskTextureState bindAndClamp(int texture) {
            try (MemoryStack stack = MemoryStack.stackPush();){
                int previousActive = GL13C.glGetInteger((int)34016);
                GlStateManager._activeTexture((int)33984);
                int previousTexture = GL11C.glGetInteger((int)32873);
                int previousSampler = GL33C.glGetInteger((int)35097);
                GL33C.glBindSampler((int)0, (int)0);
                GlStateManager._bindTexture((int)texture);
                FloatBuffer border = stack.mallocFloat(4);
                GL11C.glGetTexParameterfv((int)3553, (int)4100, (FloatBuffer)border);
                MaskTextureState state = new MaskTextureState(previousActive, previousTexture, previousSampler, texture, GL11C.glGetTexParameteri((int)3553, (int)10242), GL11C.glGetTexParameteri((int)3553, (int)10243), GL11C.glGetTexParameteri((int)3553, (int)10241), GL11C.glGetTexParameteri((int)3553, (int)10240), border.get(0), border.get(1), border.get(2), border.get(3));
                GL11C.glTexParameterfv((int)3553, (int)4100, (FloatBuffer)stack.floats(0.0f, 0.0f, 0.0f, 0.0f));
                GL11C.glTexParameteri((int)3553, (int)10242, (int)33069);
                GL11C.glTexParameteri((int)3553, (int)10243, (int)33069);
                GL11C.glTexParameteri((int)3553, (int)10241, (int)9728);
                GL11C.glTexParameteri((int)3553, (int)10240, (int)9728);
                MaskTextureState maskTextureState = state;
                return maskTextureState;
            }
        }

        private void restore() {
            GlStateManager._activeTexture((int)33984);
            GlStateManager._bindTexture((int)this.maskTexture);
            try (MemoryStack stack = MemoryStack.stackPush();){
                GL11C.glTexParameterfv((int)3553, (int)4100, (FloatBuffer)stack.floats(this.borderR, this.borderG, this.borderB, this.borderA));
            }
            GL11C.glTexParameteri((int)3553, (int)10242, (int)this.wrapS);
            GL11C.glTexParameteri((int)3553, (int)10243, (int)this.wrapT);
            GL11C.glTexParameteri((int)3553, (int)10241, (int)this.minFilter);
            GL11C.glTexParameteri((int)3553, (int)10240, (int)this.magFilter);
            GlStateManager._bindTexture((int)this.previousTexture);
            GL33C.glBindSampler((int)0, (int)this.previousSampler);
            GlStateManager._activeTexture((int)this.previousActiveTexture);
        }
    }
}

