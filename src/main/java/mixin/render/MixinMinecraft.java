/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  org.lwjgl.glfw.GLFW
 *  org.lwjgl.glfw.GLFWImage
 *  org.lwjgl.glfw.GLFWImage$Buffer
 *  org.lwjgl.system.Struct
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.RunGameLoopEvent;
import me.alpha432.oyvey.features.modules.client.SilentDisconnectModule;
import me.alpha432.oyvey.features.modules.player.SwitchEatModule;
import me.alpha432.oyvey.features.modules.render.DeadESPModule;
import me.alpha432.oyvey.features.modules.render.ShaderModule;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.Struct;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_310.class})
public abstract class MixinMinecraft {
    @Unique
    private static final String LALAHACK$FULL_TEXT = "JiJihack";
    @Unique
    private static final long LALAHACK$TYPE_SPEED = 280L;
    @Unique
    private static final long LALAHACK$STAY_TIME = 1600L;
    @Unique
    private static final long LALAHACK$DELETE_SPEED = 280L;
    @Unique
    private static final long LALAHACK$EMPTY_TIME = 400L;
    @Unique
    private String lalahack$currentTitlePart = "JiJihack";
    @Unique
    private boolean lalahack$iconApplied = false;

    @Inject(method={"method_76795(Lnet/minecraft/class_437;Z)V"}, at={@At(value="HEAD")})
    private void lalahack$markManualDisconnshouldEntityAppearGlowect(class_437 screen, boolean waitForServer, CallbackInfo ci) {
        SilentDisconnectModule.markManualDisconnect((class_310)(Object)this);
    }

    @Inject(method={"method_18096(Lnet/minecraft/class_437;ZZ)V"}, at={@At(value="HEAD")})
    private void lalahack$markManualDisconnectWithProgress(class_437 screen, boolean waitForServer, boolean closeConnection, CallbackInfo ci) {
        SilentDisconnectModule.markManualDisconnect((class_310)(Object)this);
    }

    @Shadow
    public abstract void method_24288();

    @Inject(method={"method_1523"}, at={@At(value="HEAD")})
    private void lalahack$runTickPre(boolean tick, CallbackInfo ci) {
        Util.EVENT_BUS.post(new RunGameLoopEvent.Pre());
        class_310 mc = (class_310)(Object)this;
        if (mc.method_22683() != null) {
            String newText;
            if (!this.lalahack$iconApplied) {
                this.lalahack$iconApplied = true;
                MixinMinecraft.lalahack$applyCustomIcon(mc.method_22683().method_4490());
            }
            if (!(newText = MixinMinecraft.lalahack$computeTypewriterText(System.currentTimeMillis())).equals(this.lalahack$currentTitlePart)) {
                this.lalahack$currentTitlePart = newText;
                this.method_24288();
            }
        }
    }

    @Inject(method={"method_1523"}, at={@At(value="RETURN")})
    private void lalahack$runTickPost(boolean tick, CallbackInfo ci) {
        Util.EVENT_BUS.post(new RunGameLoopEvent.Post());
    }

    @Inject(method={"method_24287"}, at={@At(value="RETURN")}, cancellable=true)
    private void didahack$windowTitle(CallbackInfoReturnable<String> cir) {
        String animatedPrefix = this.lalahack$currentTitlePart;
        if (animatedPrefix == null) {
            animatedPrefix = LALAHACK$FULL_TEXT;
        }
        cir.setReturnValue((animatedPrefix + "-4ca8bd2-1.0.4"));
    }

    @Inject(method={"method_1583"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$switchEatImmediately(CallbackInfo ci) {
        if (SwitchEatModule.tryStartEating()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_15993"}, at={@At(value="TAIL")})
    private void lalahack$resizeBlurTargets(CallbackInfo ci) {
        StrinovaBlur.onResize();
    }

    @Inject(method={"method_27022"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$selectShaderEntities(class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
        if (DeadESPModule.isFakeEntity(entity)) {
            cir.setReturnValue(false);
            return;
        }
        class_310 mc = (class_310)(Object)this;
        if (mc.field_1755 != null && entity == mc.field_1724) {
            cir.setReturnValue(false);
            return;
        }
        ShaderModule module = ShaderModule.getInstance();
        if (module != null && module.isEnabled()) {
            boolean selected = module.apply(entity);
            if (selected && OyVey.shaderManager != null) {
                OyVey.shaderManager.markEntityMaskRequested();
            }
            cir.setReturnValue(selected);
        }
    }

    @Unique
    private static void lalahack$applyCustomIcon(long windowHandle) {
        if (windowHandle == 0L) {
            return;
        }
        try {
            InputStream stream = class_310.class.getResourceAsStream("/assets/lalahack/textures/title.png");
            if (stream == null) {
                stream = class_310.class.getClassLoader().getResourceAsStream("assets/lalahack/textures/title.png");
            }
            if (stream == null) {
                return;
            }
            BufferedImage image = ImageIO.read(stream);
            stream.close();
            if (image == null) {
                return;
            }
            int width = image.getWidth();
            int height = image.getHeight();
            int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
            ByteBuffer buffer = ByteBuffer.allocateDirect(width * height * 4);
            for (int y = 0; y < height; ++y) {
                for (int x = 0; x < width; ++x) {
                    int pixel = pixels[y * width + x];
                    buffer.put((byte)(pixel >> 16 & 0xFF));
                    buffer.put((byte)(pixel >> 8 & 0xFF));
                    buffer.put((byte)(pixel & 0xFF));
                    buffer.put((byte)(pixel >> 24 & 0xFF));
                }
            }
            buffer.flip();
            GLFWImage.Buffer imageBuffer = GLFWImage.malloc((int)1);
            GLFWImage glfwImage = GLFWImage.malloc();
            glfwImage.set(width, height, buffer);
            imageBuffer.put(0, glfwImage);
            GLFW.glfwSetWindowIcon((long)windowHandle, (GLFWImage.Buffer)imageBuffer);
            imageBuffer.free();
            glfwImage.free();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @Unique
    private static String lalahack$computeTypewriterText(long now) {
        long deletingTotal;
        int len = LALAHACK$FULL_TEXT.length();
        long typingTotal = (long)len * 280L;
        long cycleTotal = typingTotal + 1600L + (deletingTotal = (long)len * 280L) + 400L;
        long time = now % cycleTotal;
        if (time < typingTotal) {
            int count = (int)(time / 280L) + 1;
            return LALAHACK$FULL_TEXT.substring(0, Math.min(len, count));
        }
        if ((time -= typingTotal) < 1600L) {
            return LALAHACK$FULL_TEXT;
        }
        if ((time -= 1600L) < deletingTotal) {
            int deleted = (int)(time / 280L) + 1;
            int remaining = Math.max(0, len - deleted);
            return LALAHACK$FULL_TEXT.substring(0, remaining);
        }
        return "";
    }
}

