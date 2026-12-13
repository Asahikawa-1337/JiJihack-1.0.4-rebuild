/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_437
 */
package me.alpha432.oyvey.features.modules.client;

import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.Module;
import net.minecraft.class_437;

public class HudEditorModule
extends Module {
    public HudEditorModule() {
        super("HudEditor", "Edit HUD element positions", Module.Category.CLIENT);
    }

    @Override
    public void onEnable() {
        if (HudEditorModule.nullCheck()) {
            this.disable();
            return;
        }
        mc.method_1507((class_437)HudEditorScreen.getInstance());
        this.disable();
    }
}

