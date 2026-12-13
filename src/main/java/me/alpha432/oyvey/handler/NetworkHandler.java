/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1291
 *  net.minecraft.class_1294
 *  net.minecraft.class_2781
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.handler;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.network.ChatEvent;
import me.alpha432.oyvey.features.modules.misc.ChatModule;
import me.alpha432.oyvey.features.modules.player.NoEffectModule;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1291;
import net.minecraft.class_1294;
import net.minecraft.class_2781;
import net.minecraft.class_310;

public class NetworkHandler {
    public static void handleUpdateAttributes(class_2781 packet) {
        class_310 minecraft = class_310.method_1551();
        if (!NoEffectModule.disablesSlowness() || minecraft.field_1724 == null || packet.method_11937() != minecraft.field_1724.method_5628()) {
            return;
        }
        ((class_1291)class_1294.field_5909.comp_349()).method_5562(minecraft.field_1724.method_6127());
    }

    public static boolean handleSendChat(String content) {
        return Util.EVENT_BUS.post(new ChatEvent(content));
    }

    public static String handleAppendChatSuffix(String message) {
        ChatModule module = OyVey.moduleManager.getModuleByClass(ChatModule.class);
        if (module != null && module.isEnabled() && !((String)message).startsWith("/") && !((String)message).startsWith(".")) {
            if (module.prefix.getValue().booleanValue()) {
                String p = module.prefixMode.getValue().getText();
                if (!((String)message).startsWith("!") && !((String)message).startsWith(">")) {
                    message = p + (String)message;
                }
            }
            if (module.suffix.getValue().booleanValue()) {
                message = (String)message + ChatModule.LALAHACK_SUFFIX;
            }
        }
        return message;
    }
}

