/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_5250
 *  net.minecraft.class_9812
 */
package me.alpha432.oyvey.features.modules.client;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_5250;
import net.minecraft.class_9812;

public final class SilentDisconnectModule
extends Module {
    private static SilentDisconnectModule INSTANCE;
    private static Object manualConnection;
    public final Setting<Boolean> showReason = this.bool("ShowReason", true);

    public SilentDisconnectModule() {
        super("SilentDisconnect", "Keeps the client world visible after a server disconnect and shows the reason in chat.", Module.Category.CLIENT);
        INSTANCE = this;
    }

    public static void markManualDisconnect(class_310 client) {
        manualConnection = client == null ? null : client.method_1562();
    }

    public static boolean handleServerDisconnect(Object listener, class_9812 details) {
        SilentDisconnectModule module = INSTANCE;
        if (module == null || !module.isEnabled()) {
            return false;
        }
        if (listener == manualConnection) {
            manualConnection = null;
            return false;
        }
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null) {
            return false;
        }
        class_2561 reason = details == null || details.comp_2853() == null ? class_2561.method_43470((String)"The server closed the connection.") : details.comp_2853();
        client.execute(() -> SilentDisconnectModule.handleDisconnectOnClient(module, client, (class_2561)reason));
        OyVey.LOGGER.warn("Server disconnected while SilentDisconnect was enabled: {}", (Object)reason.getString());
        return true;
    }

    private static /* synthetic */ void handleDisconnectOnClient(SilentDisconnectModule module, class_310 client, class_2561 reason) {
        if (module.showReason.getValue().booleanValue() && client.field_1705 != null) {
            client.field_1705.method_1743().method_1812((class_2561)class_2561.method_43470((String)"[SilentDisconnect] ").method_27692(class_124.field_1061).method_10852(reason));
        }
    }
}

