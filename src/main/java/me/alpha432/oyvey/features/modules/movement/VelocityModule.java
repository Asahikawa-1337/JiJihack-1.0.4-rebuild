/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2664
 *  net.minecraft.class_2743
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import java.util.Optional;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.UnsafeUtil;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2664;
import net.minecraft.class_2743;

public class VelocityModule
extends Module {
    public static VelocityModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.Modify);
    public final Setting<Boolean> entityMotion = this.bool("EntityMotion", true);
    public final Setting<Boolean> explosions = this.bool("Explosions", true);

    public VelocityModule() {
        super("Velocity", "Modifies or cancels incoming velocity packets", Module.Category.MOVEMENT);
        INSTANCE = this;
    }

    @Subscribe
    public void onPacket(PacketEvent.Receive event) {
        if (VelocityModule.nullCheck()) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2664) {
            class_2664 packet = (class_2664)class_25962;
            if (this.explosions.getValue().booleanValue() && this.mode.getValue() == Mode.Modify) {
                UnsafeUtil.setField(packet, "playerKnockback", Optional.empty());
            }
        } else {
            class_2743 packet;
            class_25962 = event.getPacket();
            if (class_25962 instanceof class_2743 && this.handleEntityMotion(packet = (class_2743)class_25962)) {
                event.cancel();
            }
        }
    }

    public static boolean handleTranslatedExplosion(class_2664 packet) {
        VelocityModule module;
        block5: {
            block4: {
                module = INSTANCE;
                if (module == null || !module.isEnabled()) break block4;
                if (!module.nullCheck() && module.explosions.getValue().booleanValue()) break block5;
            }
            return false;
        }
        if (module.mode.getValue() == Mode.Modify) {
            UnsafeUtil.setField(packet, "playerKnockback", Optional.empty());
            return false;
        }
        return module.mode.getValue() == Mode.Cancel;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean handleTranslatedEntityMotion(class_2743 packet) {
        VelocityModule module = INSTANCE;
        if (module == null) return false;
        if (!module.isEnabled()) return false;
        if (module.nullCheck()) return false;
        if (!module.handleEntityMotion(packet)) return false;
        return true;
    }

    private boolean handleEntityMotion(class_2743 packet) {
        if (!this.entityMotion.getValue().booleanValue() || VelocityModule.mc.field_1724 == null || packet.method_11818() != VelocityModule.mc.field_1724.method_5628()) {
            return false;
        }
        if (this.mode.getValue() == Mode.Cancel) {
            return true;
        }
        if (this.mode.getValue() == Mode.Modify) {
            UnsafeUtil.setField(packet, "movement", class_243.field_1353);
            return false;
        }
        return false;
    }

    public static enum Mode {
        Cancel,
        Modify;

    }
}

