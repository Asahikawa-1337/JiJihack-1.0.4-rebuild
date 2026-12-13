/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2824
 */
package me.alpha432.oyvey.util;

import mixin.network.AccessorServerboundInteractPacket;
import net.minecraft.class_2824;

public final class ServerboundInteractPacketFactory {
    private ServerboundInteractPacketFactory() {
    }

    public static class_2824 createAttack(int entityId, boolean usingSecondaryAction) {
        return AccessorServerboundInteractPacket.lalahack$create(entityId, usingSecondaryAction, AccessorServerboundInteractPacket.lalahack$attackAction());
    }
}

