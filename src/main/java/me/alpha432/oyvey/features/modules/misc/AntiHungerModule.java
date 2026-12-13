/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2596
 *  net.minecraft.class_2828
 *  net.minecraft.class_2848
 *  net.minecraft.class_2848$class_2849
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.ducks.network.IPlayerMovePacket;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.misc.KeyPearlModule;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import net.minecraft.class_2848;

public class AntiHungerModule
extends Module {
    public static AntiHungerModule INSTANCE;
    public final Setting<Boolean> sprint = this.bool("Sprint", false);
    public final Setting<Boolean> ground = this.bool("Ground", true);

    public AntiHungerModule() {
        super("AntiHunger", "Reduces hunger loss by spoofing sprint and ground state.", Module.Category.MISC);
        INSTANCE = this;
    }

    @Subscribe
    private void onPacketSend(PacketEvent.Send event) {
        class_2848 packet;
        class_2596<?> class_25962;
        if (AntiHungerModule.nullCheck() || AntiHungerModule.mc.field_1761 == null || KeyPearlModule.isThrowing()) {
            return;
        }
        if (this.sprint.getValue().booleanValue() && (class_25962 = event.getPacket()) instanceof class_2848 && (packet = (class_2848)class_25962).method_12365() == class_2848.class_2849.field_12981) {
            event.cancel();
            return;
        }
        if (this.ground.getValue().booleanValue() && (class_25962 = event.getPacket()) instanceof class_2828) {
            class_2828 movementPacket = (class_2828)class_25962;
            if (AntiHungerModule.mc.field_1724.field_6017 <= 0.0 && !AntiHungerModule.mc.field_1761.method_2923()) {
                ((IPlayerMovePacket)movementPacket).lalahack$setOnGround(false);
            }
        }
    }
}

