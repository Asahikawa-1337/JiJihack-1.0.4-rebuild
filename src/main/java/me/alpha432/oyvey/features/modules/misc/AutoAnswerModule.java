/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2596
 *  net.minecraft.class_7439
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import java.util.HashMap;
import java.util.Map;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.misc.ChatModule;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2596;
import net.minecraft.class_7439;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class AutoAnswerModule
extends Module {
    public static AutoAnswerModule INSTANCE;
    public final Setting<Boolean> autoAnswer = this.bool("AutoAnswer", true);
    private static final String[] ABC;
    private static final Map<String, String> ASKS;
    private boolean inQueueServer;

    public AutoAnswerModule() {
        super("AutoAnswer", "Answers queue-server questions automatically", Module.Category.MISC);
        INSTANCE = this;
    }

    @Subscribe
    @Oa7hExclude
    private void onTick(TickEvent.Pre event) {
        if (AutoAnswerModule.nullCheck()) {
            this.inQueueServer = false;
            return;
        }
        this.inQueueServer = this.findItem(class_1802.field_8251, false) != -1;
    }

    @Subscribe
    @Oa7hExclude
    private void onPacketReceive(PacketEvent.Receive event) {
        if (AutoAnswerModule.nullCheck() || mc.method_1562() == null) {
            return;
        }
        if (!this.autoAnswer.getValue().booleanValue()) {
            return;
        }
        if (!this.inQueueServer) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_7439) {
            class_7439 packet = (class_7439)class_25962;
            String msg = packet.comp_763().getString();
            for (Map.Entry<String, String> entry : ASKS.entrySet()) {
                if (!msg.contains(entry.getKey())) continue;
                for (String s : ABC) {
                    if (!msg.contains(s + "." + entry.getValue())) continue;
                    this.sendAnswerWithoutSuffix(s.toLowerCase());
                    return;
                }
            }
        }
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.inQueueServer = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Oa7hExclude
    private void sendAnswerWithoutSuffix(String answer) {
        boolean oldSuffix;
        ChatModule chat = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(ChatModule.class);
        boolean bl = oldSuffix = chat != null && chat.suffix.getValue() != false;
        if (chat != null) {
            chat.suffix.setValueNoEvent(false);
        }
        try {
            mc.method_1562().method_45729(answer);
        }
        finally {
            if (chat != null) {
                chat.suffix.setValueNoEvent(oldSuffix);
            }
        }
    }

    @Oa7hExclude
    private int findItem(class_1792 item, boolean hotbarOnly) {
        int bound = hotbarOnly ? 9 : AutoAnswerModule.mc.field_1724.method_31548().method_5439();
        for (int i = 0; i < bound; ++i) {
            if (!AutoAnswerModule.mc.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            return i;
        }
        return -1;
    }

    static {
        ABC = new String[]{"A", "B", "C"};
        ASKS = new HashMap<String, String>();
        ASKS.put("\u7ea2\u77f3\u706b\u628a", "15");
        ASKS.put("\u732a\u88ab\u95ea\u7535", "\u50f5\u5c38\u732a\u4eba");
        ASKS.put("\u5c0f\u7bb1\u5b50\u80fd", "27");
        ASKS.put("\u5f00\u670d\u5e74\u4efd", "2020");
        ASKS.put("\u5b9a\u4f4d\u672b\u5730\u9057\u8ff9", "0");
        ASKS.put("\u722c\u884c\u8005\u88ab\u95ea\u7535", "\u9ad8\u538b\u722c\u884c\u8005");
        ASKS.put("\u5927\u7bb1\u5b50\u80fd", "54");
        ASKS.put("\u7f8a\u9a7c\u4f1a\u4e3b\u52a8", "\u4e0d\u4f1a");
        ASKS.put("\u65e0\u9650\u6c34", "3");
        ASKS.put("\u6316\u6398\u901f\u5ea6\u6700\u5feb", "\u91d1\u9550");
        ASKS.put("\u51cb\u7075\u6b7b\u540e", "\u4e0b\u754c\u4e4b\u661f");
        ASKS.put("\u82e6\u529b\u6015\u7684\u5b98\u65b9", "\u722c\u884c\u8005");
        ASKS.put("\u5357\u74dc\u7684\u751f\u957f", "\u4e0d\u9700\u8981");
        ASKS.put("\u5b9a\u4f4d\u672b\u5730", "0");
    }
}

