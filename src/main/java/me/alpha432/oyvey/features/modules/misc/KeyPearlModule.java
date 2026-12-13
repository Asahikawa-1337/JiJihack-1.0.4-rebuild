/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 */
package me.alpha432.oyvey.features.modules.misc;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class KeyPearlModule
extends Module {
    private static boolean throwing;

    public KeyPearlModule() {
        super("KeyPearl", "Throws a pearl when enabled.", Module.Category.COMBAT);
    }

    @Override
    @Oa7hExclude
    public void onEnable() {
        AntiCheatModule.SwitchMode mode;
        this.disable();
        if (KeyPearlModule.nullCheck()) {
            return;
        }
        if (KeyPearlModule.mc.field_1724.method_6079().method_31574(class_1802.field_8634)) {
            this.usePearl(class_1268.field_5810);
            return;
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        AntiCheatModule.SwitchMode switchMode = mode = settings == null ? AntiCheatModule.SwitchMode.NORMAL : settings.switchMode.getValue();
        if (!OyVey.switchManager.switchTo(stack -> stack.method_31574(class_1802.field_8634), mode)) {
            return;
        }
        try {
            this.usePearl(class_1268.field_5808);
        }
        finally {
            if (mode == AntiCheatModule.SwitchMode.SILENT || mode == AntiCheatModule.SwitchMode.INVENTORY) {
                OyVey.switchManager.revert();
            }
        }
    }

    @Oa7hExclude
    public static boolean isThrowing() {
        return throwing;
    }

    private void usePearl(class_1268 hand) {
        throwing = true;
        try {
            KeyPearlModule.mc.field_1761.method_2919((class_1657)KeyPearlModule.mc.field_1724, hand);
        }
        finally {
            throwing = false;
        }
    }
}

