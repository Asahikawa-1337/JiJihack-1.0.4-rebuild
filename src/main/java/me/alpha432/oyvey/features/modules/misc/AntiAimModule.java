/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Angles;
import net.minecraft.class_3532;

public class AntiAimModule
extends Module {
    public static AntiAimModule INSTANCE;
    private static final int ANTI_AIM_PRIORITY = 1;
    public final Setting<Double> rotateSpeed = this.num("RotateSpeed", Double.valueOf(50.0), Double.valueOf(1.0), Double.valueOf(50.0), 1.0);
    public final Setting<Double> pitch = this.num("Pitch", Double.valueOf(90.0), Double.valueOf(-90.0), Double.valueOf(90.0), 1.0);
    private float currentYaw = 0.0f;

    public AntiAimModule() {
        super("AntiAim", "Smoothly spinbots your player silently.", Module.Category.MISC);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        if (AntiAimModule.mc.field_1724 != null) {
            this.currentYaw = AntiAimModule.mc.field_1724.method_36454();
        }
    }

    @Override
    public void onDisable() {
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AntiAimModule.nullCheck() || OyVey.rotationManager == null) {
            return;
        }
        if (OyVey.rotationManager.hasHigherPriorityActive(1)) {
            return;
        }
        this.currentYaw = class_3532.method_15393((float)(this.currentYaw + this.rotateSpeed.getValue().floatValue()));
        float targetPitch = class_3532.method_15363((float)this.pitch.getValue().floatValue(), (float)-90.0f, (float)90.0f);
        Angles targetAngles = new Angles(this.currentYaw, targetPitch);
        OyVey.rotationManager.sync(targetAngles, 1, null, AntiCheatModule.RotateMode.SMOOTH, this, this::isEnabled);
    }
}

