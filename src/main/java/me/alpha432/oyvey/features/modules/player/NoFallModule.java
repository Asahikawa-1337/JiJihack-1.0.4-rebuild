/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2596
 *  net.minecraft.class_2828$class_2830
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class NoFallModule
extends Module {
    public NoFallModule() {
        super("NoFall", "Removes fall damage", Module.Category.PLAYER);
    }

    @Override
    @Oa7hExclude
    public void onTick() {
        if (!NoFallModule.mc.field_1724.method_24828() && OyVey.positionManager.getFallDistance() > 3.0) {
            this.sendNoFallPacket();
        }
    }

    private void sendNoFallPacket() {
        boolean bl = NoFallModule.mc.field_1724.field_5976;
        class_2828.class_2830 packet = new class_2828.class_2830(NoFallModule.mc.field_1724.method_23317(), NoFallModule.mc.field_1724.method_23318() + 1.0E-9, NoFallModule.mc.field_1724.method_23321(), NoFallModule.mc.field_1724.method_36454(), NoFallModule.mc.field_1724.method_36455(), false, bl);
        NoFallModule.mc.field_1724.field_3944.method_52787((class_2596)packet);
    }
}

