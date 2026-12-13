/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.misc;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class NoSoundModule
extends Module {
    public static NoSoundModule INSTANCE;
    public final Setting<Boolean> swing = this.bool("Swing", true);
    public final Setting<Boolean> explode = this.bool("Explode", false);
    public final Setting<Boolean> armor = this.bool("Armor", false);

    public NoSoundModule() {
        super("NoSound", "Mutes specific annoying game sounds.", Module.Category.MISC);
        INSTANCE = this;
    }

    public static boolean shouldMute(String soundPath) {
        if (INSTANCE == null || !INSTANCE.isEnabled() || soundPath == null) {
            return false;
        }
        if (NoSoundModule.INSTANCE.swing.getValue().booleanValue() && (soundPath.contains("attack") || soundPath.contains("player.attack"))) {
            return true;
        }
        if (NoSoundModule.INSTANCE.explode.getValue().booleanValue() && (soundPath.contains("explode") || soundPath.contains("explosion"))) {
            return true;
        }
        return NoSoundModule.INSTANCE.armor.getValue() != false && (soundPath.contains("armor.equip") || soundPath.contains("item.armor.equip"));
    }
}

