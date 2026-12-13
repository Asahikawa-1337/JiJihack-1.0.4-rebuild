/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2680
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_2246;
import net.minecraft.class_2680;

public class GhostHandModule
extends Module {
    private static GhostHandModule INSTANCE;
    public final Setting<Boolean> entity = this.bool("Entity", true);
    public final Setting<Boolean> block = this.bool("Block", true);
    public final Setting<Boolean> bedRock = this.bool("BedRock", true);
    public final Setting<Boolean> web = this.bool("Web", true);

    public GhostHandModule() {
        super("GhostHand", "Ignores selected targets during the crosshair raycast.", Module.Category.PLAYER);
        INSTANCE = this;
        this.bedRock.setParent(this.block);
        this.web.setParent(this.block);
    }

    public static boolean ignoresEntities() {
        return INSTANCE != null && INSTANCE.isEnabled() && GhostHandModule.INSTANCE.entity.getValue() != false;
    }

    public static boolean ignoresBlocks() {
        return INSTANCE != null && INSTANCE.isEnabled() && GhostHandModule.INSTANCE.block.getValue() != false && (GhostHandModule.INSTANCE.bedRock.getValue() != false || GhostHandModule.INSTANCE.web.getValue() != false);
    }

    public static boolean shouldIgnore(class_2680 state) {
        if (!GhostHandModule.ignoresBlocks()) {
            return false;
        }
        return GhostHandModule.INSTANCE.bedRock.getValue() != false && state.method_27852(class_2246.field_9987) || GhostHandModule.INSTANCE.web.getValue() != false && state.method_27852(class_2246.field_10343);
    }
}

