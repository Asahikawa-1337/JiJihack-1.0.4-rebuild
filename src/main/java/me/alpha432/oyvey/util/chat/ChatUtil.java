/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_303
 *  net.minecraft.class_5250
 *  net.minecraft.class_7469
 *  net.minecraft.class_7591
 */
package me.alpha432.oyvey.util.chat;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.ducks.render.IChatComponent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.util.TextUtil;
import me.alpha432.oyvey.util.chat.Signature;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_303;
import net.minecraft.class_5250;
import net.minecraft.class_7469;
import net.minecraft.class_7591;

public class ChatUtil {
    public static class_5250 prefix() {
        return ChatUtil.withPrefix((class_2561)null);
    }

    public static class_5250 withPrefix(String string) {
        return ChatUtil.withPrefix(string, new Object[0]);
    }

    public static class_5250 withPrefix(String string, Object ... o) {
        return ChatUtil.withPrefix((class_2561)TextUtil.text(string, o));
    }

    public static class_5250 withPrefix(class_2561 component) {
        class_5250 text = class_2561.method_43473().method_10862(class_2583.field_24360.method_10977(class_124.field_1080)).method_10852((class_2561)class_2561.method_43470((String)"<")).method_10852(ChatUtil.getClientNameComponent()).method_10852((class_2561)class_2561.method_43470((String)">"));
        if (component != null) {
            text.method_27693(" ").method_10852(component);
        }
        return text;
    }

    public static void sendMessage(class_2561 message, Signature identifier) {
        ChatUtil.sendClientSideMessage((class_2561)ChatUtil.withPrefix(message), identifier);
    }

    public static void sendClientSideMessage(class_2561 message, Signature sig) {
        if (Command.nullCheck()) {
            return;
        }
        IChatComponent chat = (IChatComponent)Util.mc.field_1705.method_1743();
        class_7469 signature = new class_7469(sig.getByteSignature());
        chat.lalahack$removeMessage(signature);
        chat.lalahack$addMessage(new class_303(Util.mc.field_1705.method_1738(), message, signature, ChatUtil.getMessageTag()));
    }

    public static class_2561 getClientNameComponent() {
        return class_2561.method_43473().method_54663(OyVey.colorManager.getColorAsInt()).method_27693("JiJihack");
    }

    private static class_7591 getMessageTag() {
        return new class_7591(OyVey.colorManager.getColorAsInt(), null, null, null);
    }
}

