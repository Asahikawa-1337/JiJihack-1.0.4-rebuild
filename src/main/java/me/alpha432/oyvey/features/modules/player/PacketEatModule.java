/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2596
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_2886
 *  net.minecraft.class_7202
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import mixin.render.AccessorClientLevel;
import net.minecraft.class_2596;
import net.minecraft.class_2846;
import net.minecraft.class_2886;
import net.minecraft.class_7202;
import net.minecraft.class_9334;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;

public class PacketEatModule
extends Module {
    public static PacketEatModule INSTANCE;
    public final Setting<Boolean> deSync = this.bool("DeSync", false);
    public final Setting<Boolean> noRelease = this.bool("NoRelease", true);

    public PacketEatModule() {
        super("PacketEat", "Sends eating packets directly, bypassing the client animation state.", Module.Category.PLAYER);
        INSTANCE = this;
    }

    @Override
    @Oa7hExclude
    public void onTick() {
        if (PacketEatModule.nullCheck() || mc.method_1562() == null) {
            return;
        }
        if (!this.deSync.getValue().booleanValue() || !PacketEatModule.mc.field_1724.method_6115()) {
            return;
        }
        if (!PacketEatModule.mc.field_1724.method_6030().method_57826(class_9334.field_50075)) {
            return;
        }
        try (class_7202 predictions = ((AccessorClientLevel)PacketEatModule.mc.field_1687).lalahack$getBlockStatePredictionHandler().method_41937();){
            mc.method_1562().method_52787((class_2596)new class_2886(PacketEatModule.mc.field_1724.method_6058(), predictions.method_41942(), OyVey.rotationManager.getServerYaw(), OyVey.rotationManager.getServerPitch()));
        }
    }

    @Subscribe
    @Oa7hExclude
    private void onPacketSend(PacketEvent.Send event) {
        if (PacketEatModule.nullCheck()) {
            return;
        }
        if (!this.noRelease.getValue().booleanValue()) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (!(class_25962 instanceof class_2846)) {
            return;
        }
        class_2846 packet = (class_2846)class_25962;
        if (packet.method_12363() != class_2846.class_2847.field_12974) {
            return;
        }
        if (!PacketEatModule.mc.field_1724.method_6115() || !PacketEatModule.mc.field_1724.method_6030().method_57826(class_9334.field_50075)) {
            return;
        }
        event.cancel();
    }
}

