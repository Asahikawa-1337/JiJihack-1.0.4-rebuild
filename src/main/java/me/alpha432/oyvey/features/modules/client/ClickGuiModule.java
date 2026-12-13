/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_408
 *  net.minecraft.class_437
 */
package me.alpha432.oyvey.features.modules.client;

import bichi.event.system.Subscribe;
import java.awt.Color;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.ClientEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.ClientSetting;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_408;
import net.minecraft.class_437;

public class ClickGuiModule
extends Module {
    private static ClickGuiModule INSTANCE;
    private boolean openPending = false;
    public final Setting<String> prefix = this.str("Prefix", ".");
    public final Setting<Color> color = this.color("Color", 101, 202, 219, 130, "Accent color.");
    public final Setting<Color> topColor = this.color("TopColor", 171, 225, 240, 118, "Header bar color.");
    public final Setting<Color> backgroundColor = this.color("BackgroundColor", 6, 6, 6, 0, "Panel body background color.");
    public final Setting<Color> moduleColor = this.color("ModuleColor", 0, 0, 0, 0, "Single module idle background color.");
    public final Setting<EnableRenderMode> enableRenderMode = this.mode("RenderMode", EnableRenderMode.FILL);
    public final Setting<Double> fadeLength = this.num("FadeLength", Double.valueOf(0.2), Double.valueOf(0.1), Double.valueOf(1.0), 0.05);
    public final Setting<Color> activeColor = this.color("ActiveColor", 133, 185, 206, 0, "Color when module is enabled.");
    public final Setting<Color> enabledTextColor = this.color("EnabledText", 137, 211, 231, 255, "Text color when enabled.");
    public final Setting<Color> disabledTextColor = this.color("DisabledText", 137, 137, 137, 255, "Text color when disabled.");
    public final Setting<Color> subIndicatorColor = this.color("SubIndicatorColor", 243, 243, 243, 255, "Color for the + / - expansion icons.");
    public final Setting<Boolean> subArrow = this.bool("SubArrow", false, "Shows a > / v indicator for modules with settings.");
    public final Setting<Boolean> centerText = this.bool("CenterText", false, "Centers module and setting labels horizontally.");
    public final Setting<Boolean> background = this.bool("DarkenScreen", false, "Darkens the game screen behind the ClickGUI.");
    public final Setting<Boolean> rainbow = this.bool("Rainbow", false);
    public final Setting<Integer> rainbowHue = this.num("Delay", 240, 0, 600);
    public final Setting<Float> rainbowBrightness = this.num("Brightness", Float.valueOf(139.7f), Float.valueOf(1.0f), Float.valueOf(255.0f));
    public final Setting<Float> rainbowSaturation = this.num("Saturation", Float.valueOf(150.0f), Float.valueOf(1.0f), Float.valueOf(255.0f));
    public final Setting<Boolean> blur = this.bool("Blur", true);
    public final Setting<Integer> blurRadius = this.num("BlurRadius", 5, 1, 20);
    public final Setting<Integer> blurStrength = this.num("BlurStrength", 100, 0, 100);
    public final Setting<Boolean> outline = this.bool("Outline", true, "Draw a thin border around each ClickGUI panel.");
    public final Setting<Color> outlineColor = this.color("OutlineColor", 99, 193, 219, 166, "Color used by ClickGUI borders.");
    public final Setting<Integer> fontOffset = this.num("FontOffset", Integer.valueOf(-6), Integer.valueOf(-20), Integer.valueOf(20), 1);
    public final Setting<AnimationMode> animation = this.mode("Animation", AnimationMode.CUBIC);

    public ClickGuiModule() {
        super("ClickGui", "Opens the ClickGui", Module.Category.CLIENT);
        this.setBind(344);
        this.drawn.setValueNoEvent(false);
        this.fadeLength.setVisibility(v -> this.enableRenderMode.getValue() == EnableRenderMode.FADE);
        this.rainbowHue.setVisibility(v -> this.rainbow.getValue());
        this.rainbowBrightness.setVisibility(v -> this.rainbow.getValue());
        this.rainbowSaturation.setVisibility(v -> this.rainbow.getValue());
        this.blurRadius.setVisibility(v -> this.blur.getValue());
        this.blurStrength.setVisibility(v -> this.blur.getValue());
        this.outlineColor.setVisibility(v -> this.outline.getValue());
        INSTANCE = this;
    }

    @Subscribe
    public void onSettingChange(ClientEvent event) {
        if (event.getType() == ClientEvent.Type.SETTING_UPDATE && event.getSetting().getFeature().equals(this)) {
            if (event.getSetting().equals(this.prefix)) {
                OyVey.commandManager.setCommandPrefix(this.prefix.getPlannedValue());
                Command.sendMessage("Prefix set to {global} %s", MessageSignatures.GENERAL, OyVey.commandManager.getCommandPrefix());
            }
            if (event.getSetting().equals(this.color)) {
                OyVey.colorManager.setColor(this.color.getPlannedValue());
            }
        }
    }

    @Override
    public void onEnable() {
        if (ClickGuiModule.nullCheck()) {
            return;
        }
        if (ClickGuiModule.mc.field_1755 instanceof class_408) {
            this.openPending = true;
            return;
        }
        this.openPending = false;
        mc.method_1507((class_437)OyVeyGui.getClickGui());
        ClientSetting.saveAutoConfig();
    }

    @Override
    public void onDisable() {
        this.openPending = false;
        ClientSetting.saveAutoConfig();
    }

    @Override
    public void onLoad() {
        OyVey.colorManager.setColor(this.color.getValue());
        OyVey.commandManager.setCommandPrefix(this.prefix.getValue());
    }

    @Override
    public void onTick() {
        if (this.openPending) {
            if (ClickGuiModule.mc.field_1755 instanceof class_408) {
                return;
            }
            this.openPending = false;
            mc.method_1507((class_437)OyVeyGui.getClickGui());
            ClientSetting.saveAutoConfig();
            return;
        }
        if (!(ClickGuiModule.mc.field_1755 instanceof OyVeyGui)) {
            this.disable();
        }
    }

    public static ClickGuiModule getInstance() {
        return INSTANCE;
    }

    public static enum EnableRenderMode {
        FILL,
        FADE;

    }

    public static enum AnimationMode {
        NONE,
        CUBIC,
        EXPO;

    }
}

