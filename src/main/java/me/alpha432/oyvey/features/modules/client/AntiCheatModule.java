/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.client;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public final class AntiCheatModule
extends Module {
    private static AntiCheatModule INSTANCE;
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<Float> rotateSpeed = this.num("RotateSpeed", Float.valueOf(180.0f), Float.valueOf(1.0f), Float.valueOf(180.0f), Float.valueOf(5.0f));
    public final Setting<Boolean> moveFix = this.bool("MoveFix", false);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("SwingMode", SwingMode.MAIN);
    public final Setting<Integer> placeRange = this.num("PlaceRange", 2, 1, 5);
    public final Setting<Boolean> prediction = this.bool("Prediction", true);
    public final Setting<Double> predictionFactor = this.num("PredictionFactor", Double.valueOf(1.4), Double.valueOf(0.1), Double.valueOf(3.0), 0.1);
    public final Setting<Boolean> oldVersion = this.bool("1.12", false);
    public final Setting<Boolean> accurate = this.bool("Accurate", false);
    public final Setting<Boolean> splitter = this.bool("Splitter", false);

    public AntiCheatModule() {
        super("AntiCheat", "Global interaction policy shared by combat modules.", Module.Category.CLIENT);
        this.drawn.setValueNoEvent(false);
        this.enabled.setValueNoEvent(true);
        INSTANCE = this;
        this.rotateMode.description("\u9879\u76ee\u6240\u6709\u8bf7\u6c42\u8f6c\u5934\u6a21\u5757\u5171\u7528\u7684\u8f6c\u5934\u65b9\u5f0f\u3002NONE \u4e0d\u8f6c\u5934\uff0cSMOOTH \u5e73\u6ed1\u8f6c\u5934\uff0cONTICK \u5728 tick \u4e2d\u8f6c\u5934\uff0cC06 \u4f7f\u7528\u65cb\u8f6c\u6570\u636e\u5305\u3002");
        this.rotateSpeed.description("RotateMode \u4e3a SMOOTH \u65f6\uff0c\u6bcf\u6b21\u66f4\u65b0\u5141\u8bb8\u8f6c\u5411\u7684\u6700\u5927\u89d2\u5ea6\u3002\u6570\u503c\u8d8a\u9ad8\u8f6c\u5934\u8d8a\u5feb\u3002");
        this.moveFix.description("\u8f6c\u5934\u4f2a\u88c5\u671f\u95f4\u6309\u670d\u52a1\u5668\u671d\u5411\u4fee\u6b63\u79fb\u52a8\u8f93\u5165\uff0c\u907f\u514d\u524d\u540e\u5de6\u53f3\u65b9\u5411\u4e0e\u753b\u9762\u671d\u5411\u4e0d\u4e00\u81f4\u3002");
        this.switchMode.description("\u9879\u76ee\u6240\u6709\u7269\u54c1\u5207\u6362\u6a21\u5757\u5171\u7528\u7684\u5207\u6362\u65b9\u5f0f\u3002NONE \u4e0d\u81ea\u52a8\u5207\u6362\uff1bNORMAL \u5207\u6362\u53ef\u89c1\u70ed\u952e\u680f\uff1bSILENT \u9759\u9ed8\u70ed\u952e\u680f\uff1bINVENTORY \u4ece\u80cc\u5305\u4e34\u65f6\u5207\u6362\u3002");
        this.swingMode.description("\u5168\u5c40\u9ed8\u8ba4\u6325\u624b\u65b9\u5f0f\u3002AUTO \u672c\u5730\u4e0e\u670d\u52a1\u7aef\u53cc\u5411\u6325\u624b\uff1bMAIN \u5f3a\u5236\u4e3b\u624b\uff1bOFF \u5f3a\u5236\u526f\u624b\uff1bPACKET \u53ea\u53d1\u9001\u6325\u624b\u5305\uff08\u672c\u5730\u624b\u90e8\u9759\u6b62\uff09\uff1bNONE \u5f7b\u5e95\u9759\u9ed8\u3002");
        this.placeRange.description("\u8f85\u52a9\u653e\u7f6e\u5bfb\u627e\u4f9d\u8d56\u65b9\u5757\u65f6\u5141\u8bb8\u5ef6\u4f38\u7684\u6700\u5927\u65b9\u5757\u6570\u3002");
        this.enabled.description("AntiCheat \u662f\u5168\u5c40\u7b56\u7565\u6a21\u5757\uff0c\u59cb\u7ec8\u4fdd\u6301\u542f\u7528\uff1b\u6b64\u9879\u4ec5\u7528\u4e8e\u914d\u7f6e\u517c\u5bb9\u3002");
        this.drawn.description("\u662f\u5426\u5728 ArrayList \u4e2d\u663e\u793a AntiCheat\u3002\u9ed8\u8ba4\u9690\u85cf\uff0c\u56e0\u4e3a\u5b83\u59cb\u7ec8\u5904\u4e8e\u5de5\u4f5c\u72b6\u6001\u3002");
        this.bind.description("AntiCheat \u6ca1\u6709\u53ef\u5207\u6362\u7684\u542f\u7528\u72b6\u6001\uff0c\u6b64\u5feb\u6377\u952e\u4ec5\u4fdd\u7559\u7528\u4e8e\u914d\u7f6e\u517c\u5bb9\u3002");
        this.bindMode.description("AntiCheat \u6ca1\u6709\u53ef\u5207\u6362\u7684\u542f\u7528\u72b6\u6001\uff0c\u6b64\u6a21\u5f0f\u4ec5\u4fdd\u7559\u7528\u4e8e\u914d\u7f6e\u517c\u5bb9\u3002");
        this.displayName.description("AntiCheat \u5728 ClickGUI \u548c ArrayList \u4e2d\u663e\u793a\u7684\u540d\u79f0\u3002");
        this.rotateSpeed.setVisibility(value -> this.rotateMode.getValue() == RotateMode.SMOOTH);
        this.prediction.description("Uses EarthHack-style remote interpolation snapshots for combat prediction.");
        this.predictionFactor.description("Scales each server interpolation delta before prediction snapshots are built.");
        this.predictionFactor.setVisibility(value -> this.prediction.getValue());
        this.predictionFactor.setParent(this.prediction);
        this.oldVersion.description("Uses the pre-1.13 two-block crystal clearance check.");
        this.accurate.description("Do not ignore the age of dropped entities during placement checks.");
        this.splitter.description("Check all crystal hitbox points when selecting wall range.");
    }

    @Override
    public void enable() {
        this.enabled.setValueNoEvent(true);
    }

    @Override
    public void disable() {
        this.enabled.setValueNoEvent(true);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public static AntiCheatModule getInstance() {
        return INSTANCE;
    }

    public static RotateMode globalRotateMode() {
        AntiCheatModule module = INSTANCE;
        return module == null ? RotateMode.NONE : module.rotateMode.getValue();
    }

    public static float globalRotateSpeed() {
        AntiCheatModule module = INSTANCE;
        return module == null ? 45.0f : module.rotateSpeed.getValue().floatValue();
    }

    public static boolean globalMoveFix() {
        AntiCheatModule module = INSTANCE;
        return module != null && module.moveFix.getValue() != false;
    }

    public static SwitchMode globalSwitchMode() {
        AntiCheatModule module = INSTANCE;
        return module == null ? SwitchMode.NONE : module.switchMode.getValue();
    }

    public static SwingMode globalSwingMode() {
        AntiCheatModule module = INSTANCE;
        return module == null ? SwingMode.AUTO : module.swingMode.getValue();
    }

    public static int globalPlaceRange() {
        AntiCheatModule module = INSTANCE;
        return module == null ? 1 : module.placeRange.getValue();
    }

    public static boolean predictionEnabled() {
        AntiCheatModule module = INSTANCE;
        return module == null || module.prediction.getValue() != false;
    }

    public static double predictionFactor() {
        AntiCheatModule module = INSTANCE;
        return module == null ? 1.0 : module.predictionFactor.getValue();
    }

    public static boolean oldVersion() {
        AntiCheatModule module = INSTANCE;
        return module != null && module.oldVersion.getValue() != false;
    }

    public static boolean accurate() {
        AntiCheatModule module = INSTANCE;
        return module != null && module.accurate.getValue() != false;
    }

    public static boolean splitter() {
        AntiCheatModule module = INSTANCE;
        return module != null && module.splitter.getValue() != false;
    }

    public static enum RotateMode {
        NONE,
        SMOOTH,
        ONTICK,
        C06;

    }

    public static enum SwitchMode {
        NONE,
        NORMAL,
        SILENT,
        INVENTORY;

    }

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }
}

