/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.client;

import java.awt.Color;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.input.ImeOverlay;
import me.alpha432.oyvey.util.lang.Translations;

public class ClientSetting
extends Module {
    private static ClientSetting INSTANCE;
    public final Setting<Translations.Language> language = this.mode("Language", Translations.Language.ENGLISH);
    public final Setting<Boolean> theme = this.bool("Theme", true);
    public final Setting<Boolean> mainMenuBottomLeft = this.bool("MainMenuBottomLeft", false, "Moves the title-screen button column to the bottom-left corner; off keeps the vanilla centered layout.");
    public final Setting<Boolean> autoConfig = this.bool("AutoConfig", true);
    public final Setting<Boolean> inputFix = this.bool("InputFix", false, "Shows the Windows IME candidate window and suppresses the IME while not typing.");
    public final Setting<Boolean> inputFixHorizontal = this.bool("InputFixHorizontal", true);
    public final Setting<Boolean> inputFixAutoPosition = this.bool("InputFixAutoPos", false);
    public final Setting<Float> inputFixX = this.num("InputFixX", Float.valueOf(218.0f), Float.valueOf(0.0f), Float.valueOf(1000.0f), Float.valueOf(1.0f));
    public final Setting<Float> inputFixY = this.num("InputFixY", Float.valueOf(170.0f), Float.valueOf(0.0f), Float.valueOf(1000.0f), Float.valueOf(1.0f));
    public final Setting<Float> inputFixRadius = this.num("InputFixRadius", Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(10.0f), Float.valueOf(1.0f));
    public final Setting<Color> inputFixBackgroundColor = this.color("InputFixBackground", 30, 30, 40, 42);
    public final Setting<Color> inputFixCompositionColor = this.color("InputFixComposition", 80, 200, 120, 255);
    public final Setting<Color> inputFixTextColor = this.color("InputFixText", 255, 255, 255, 255);
    public final Setting<Boolean> portalGui = this.bool("PortalGui", true, "Allows opening Chat and ClickGUI while standing inside Nether Portals.");
    public final Setting<Boolean> itemPhysics = this.bool("ItemPhysics", true, "Applies realistic tumbling in the air and flat laying on the ground for dropped items.");
    public final Setting<Float> itemPhysicsWeight = this.num("ItemWeight", Float.valueOf(0.5f), Float.valueOf(0.1f), Float.valueOf(2.0f), Float.valueOf(0.1f));
    public final Setting<Float> itemPhysicsSpeed = this.num("ItemRotSpeed", Float.valueOf(5.0f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.1f));

    public ClientSetting() {
        super("ClientSetting", "Global client settings.", Module.Category.CLIENT);
        this.enabled.setValueNoEvent(true);
        this.inputFixHorizontal.setParent(this.inputFix);
        this.inputFixAutoPosition.setParent(this.inputFix);
        this.inputFixRadius.setParent(this.inputFix);
        this.inputFixBackgroundColor.setParent(this.inputFix);
        this.inputFixCompositionColor.setParent(this.inputFix);
        this.inputFixTextColor.setParent(this.inputFix);
        this.inputFixX.setParent(this.inputFix);
        this.inputFixY.setParent(this.inputFix);
        this.inputFixX.setVisibility(value -> this.inputFix.getValue() != false && this.inputFixAutoPosition.getValue() == false);
        this.inputFixY.setVisibility(value -> this.inputFix.getValue() != false && this.inputFixAutoPosition.getValue() == false);
        this.itemPhysicsWeight.setParent(this.itemPhysics);
        this.itemPhysicsSpeed.setParent(this.itemPhysics);
        INSTANCE = this;
    }

    @Override
    public void onTick() {
        ImeOverlay.tick();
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

    public static Translations.Language nameLanguage() {
        return INSTANCE == null ? Translations.Language.ENGLISH : ClientSetting.INSTANCE.language.getValue();
    }

    public static ClientSetting getInstance() {
        return INSTANCE;
    }

    public static boolean portalGui() {
        return INSTANCE != null && ClientSetting.INSTANCE.portalGui.getValue() != false;
    }

    public static boolean isItemPhysics() {
        return INSTANCE != null && ClientSetting.INSTANCE.itemPhysics.getValue() != false;
    }

    public static boolean isMainMenuBottomLeft() {
        return INSTANCE != null && ClientSetting.INSTANCE.mainMenuBottomLeft.getValue() != false;
    }

    public static float getItemPhysicsWeight() {
        return INSTANCE == null ? 0.5f : ClientSetting.INSTANCE.itemPhysicsWeight.getValue().floatValue();
    }

    public static float getItemPhysicsSpeed() {
        return INSTANCE == null ? 1.0f : ClientSetting.INSTANCE.itemPhysicsSpeed.getValue().floatValue();
    }

    public static void saveAutoConfig() {
        ClientSetting setting = INSTANCE;
        if (setting != null && setting.autoConfig.getValue().booleanValue() && OyVey.configManager != null) {
            OyVey.configManager.saveModules();
        }
    }
}

