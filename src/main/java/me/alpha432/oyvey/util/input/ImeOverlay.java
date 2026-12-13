/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 *  net.minecraft.class_3742
 *  net.minecraft.class_408
 *  net.minecraft.class_437
 *  net.minecraft.class_463
 *  net.minecraft.class_471
 *  net.minecraft.class_473
 *  net.minecraft.class_497
 *  net.minecraft.class_7743
 */
package me.alpha432.oyvey.util.input;

import java.util.Objects;
import me.alpha432.oyvey.features.modules.client.ClientSetting;
import me.alpha432.oyvey.util.font.Fonts;
import me.alpha432.oyvey.util.input.ImeUtils;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_3742;
import net.minecraft.class_408;
import net.minecraft.class_437;
import net.minecraft.class_463;
import net.minecraft.class_471;
import net.minecraft.class_473;
import net.minecraft.class_497;
import net.minecraft.class_7743;

public final class ImeOverlay {
    private static final float PADDING = 4.0f;
    private static final float CANDIDATE_GAP = 2.0f;
    private static final float SCREEN_MARGIN = 2.0f;
    private static final float CHAT_CLEARANCE = 16.0f;
    private static boolean typing = true;
    private static boolean suppressing;
    private static boolean monitoring;

    private ImeOverlay() {
    }

    public static void tick() {
        boolean wantMonitor;
        ClientSetting setting = ClientSetting.getInstance();
        boolean wantSuppress = setting != null && setting.inputFix.getValue() != false;
        boolean bl = wantMonitor = wantSuppress && ImeUtils.isAvailable();
        if (wantMonitor != monitoring) {
            monitoring = wantMonitor;
            if (wantMonitor) {
                ImeUtils.startImeMonitor();
            } else {
                ImeUtils.stopImeMonitor();
            }
        }
        if (wantSuppress != suppressing) {
            suppressing = wantSuppress;
            if (!wantSuppress) {
                ImeUtils.setImeAllowed(true);
                typing = true;
                return;
            }
        }
        ImeOverlay.syncTypingState();
    }

    public static void shutdown() {
        if (monitoring) {
            monitoring = false;
            ImeUtils.stopImeMonitor();
        }
        if (suppressing) {
            suppressing = false;
            ImeUtils.setImeAllowed(true);
            typing = true;
        }
    }

    private static void syncTypingState() {
        if (!suppressing) {
            return;
        }
        boolean typingNow = ImeOverlay.isTypingScreen(Util.mc.field_1755);
        if (typingNow != typing) {
            typing = typingNow;
            ImeUtils.setImeAllowed(typingNow);
        }
    }

    public static void render(class_332 graphics) {
        try {
            ImeOverlay.syncTypingState();
            ClientSetting setting = ClientSetting.getInstance();
            if (!(setting != null && setting.inputFix.getValue().booleanValue() && monitoring && typing)) {
                return;
            }
            ImeUtils.ImeData ime = ImeUtils.getImeData();
            if (ime.composition == null || ime.composition.isEmpty()) {
                return;
            }
            if (setting.inputFixHorizontal.getValue().booleanValue()) {
                ImeOverlay.renderHorizontal(graphics, setting, ime);
            } else {
                ImeOverlay.renderVertical(graphics, setting, ime);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void renderHorizontal(class_332 graphics, ClientSetting setting, ImeUtils.ImeData ime) {
        Objects.requireNonNull(Util.mc.field_1772);
        float lineHeight = 9.0f;
        float candidateRow = 0.0f;
        for (String candidate : ime.candidates) {
            candidateRow += (float)Fonts.width(candidate + "  ");
        }
        float boxWidth = Math.max((float)Fonts.width(ime.composition), candidateRow) + 8.0f;
        float boxHeight = lineHeight * 2.0f + 12.0f;
        if (boxWidth > (float)Util.mc.method_22683().method_4486() - 4.0f) {
            ImeOverlay.renderVertical(graphics, setting, ime);
            return;
        }
        float[] origin = ImeOverlay.anchor(setting, boxWidth, boxHeight);
        ImeOverlay.drawBackground(graphics, setting, origin[0], origin[1], boxWidth, boxHeight);
        Fonts.draw(graphics, ime.composition, Math.round(origin[0] + 4.0f), Math.round(origin[1] + 4.0f), setting.inputFixCompositionColor.getValue().getRGB(), true);
        float cursorX = origin[0] + 4.0f;
        float candidateY = origin[1] + 8.0f + lineHeight;
        for (String candidate : ime.candidates) {
            Fonts.draw(graphics, candidate, Math.round(cursorX), Math.round(candidateY), setting.inputFixTextColor.getValue().getRGB(), true);
            cursorX += (float)Fonts.width(candidate + "  ");
        }
    }

    private static void renderVertical(class_332 graphics, ClientSetting setting, ImeUtils.ImeData ime) {
        Objects.requireNonNull(Util.mc.field_1772);
        float lineHeight = 9.0f;
        float widest = Fonts.width(ime.composition);
        for (String candidate : ime.candidates) {
            widest = Math.max(widest, (float)Fonts.width(candidate));
        }
        float boxWidth = widest + 8.0f;
        float boxHeight = lineHeight + (float)ime.candidates.size() * (lineHeight + 2.0f) + 8.0f;
        float[] origin = ImeOverlay.anchor(setting, boxWidth, boxHeight);
        ImeOverlay.drawBackground(graphics, setting, origin[0], origin[1], boxWidth, boxHeight);
        Fonts.draw(graphics, ime.composition, Math.round(origin[0] + 4.0f), Math.round(origin[1] + 4.0f), setting.inputFixCompositionColor.getValue().getRGB(), true);
        float candidateY = origin[1] + 4.0f + lineHeight + 2.0f;
        for (String candidate : ime.candidates) {
            Fonts.draw(graphics, candidate, Math.round(origin[0] + 4.0f), Math.round(candidateY), setting.inputFixTextColor.getValue().getRGB(), true);
            candidateY += lineHeight + 2.0f;
        }
    }

    private static float[] anchor(ClientSetting setting, float boxWidth, float boxHeight) {
        float y;
        float x;
        float screenWidth = Util.mc.method_22683().method_4486();
        float screenHeight = Util.mc.method_22683().method_4502();
        if (setting.inputFixAutoPosition.getValue().booleanValue()) {
            x = (screenWidth - boxWidth) / 2.0f;
            y = screenHeight - boxHeight - 16.0f;
        } else {
            x = setting.inputFixX.getValue().floatValue();
            y = setting.inputFixY.getValue().floatValue();
        }
        x = ImeOverlay.clamp(x, 2.0f, screenWidth - boxWidth - 2.0f);
        y = ImeOverlay.clamp(y, 2.0f, screenHeight - boxHeight - 2.0f);
        return new float[]{x, y};
    }

    private static float clamp(float value, float min, float max) {
        if (max < min) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static void drawBackground(class_332 graphics, ClientSetting setting, float x, float y, float width, float height) {
        RoundedRect.fill(graphics, x, y, width, height, setting.inputFixRadius.getValue().floatValue(), setting.inputFixBackgroundColor.getValue().getRGB());
    }

    private static boolean isTypingScreen(class_437 screen) {
        if (screen == null) {
            return false;
        }
        if (screen.method_25399() instanceof class_342) {
            return true;
        }
        return screen instanceof class_408 || screen instanceof class_7743 || screen instanceof class_471 || screen instanceof class_473 || screen instanceof class_463 || screen instanceof class_3742 || screen instanceof class_497;
    }
}

