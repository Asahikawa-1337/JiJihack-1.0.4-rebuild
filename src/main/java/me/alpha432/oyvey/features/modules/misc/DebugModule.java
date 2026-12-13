/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_243
 *  net.minecraft.class_2547
 *  net.minecraft.class_2596
 *  net.minecraft.class_2598
 *  net.minecraft.class_2626
 *  net.minecraft.class_2664
 *  net.minecraft.class_2670
 *  net.minecraft.class_2743
 *  net.minecraft.class_2827
 *  net.minecraft.class_2846
 *  net.minecraft.class_2868
 *  net.minecraft.class_2879
 *  net.minecraft.class_2885
 *  net.minecraft.class_2886
 *  net.minecraft.class_310
 *  net.minecraft.class_6373
 *  net.minecraft.class_6374
 *  net.minecraft.class_8143
 *  net.minecraft.class_9094
 *  net.minecraft.class_9145
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import java.io.BufferedWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.debug.PacketDebugLog;
import me.alpha432.oyvey.util.debug.PacketDescriber;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_243;
import net.minecraft.class_2547;
import net.minecraft.class_2596;
import net.minecraft.class_2598;
import net.minecraft.class_2626;
import net.minecraft.class_2664;
import net.minecraft.class_2670;
import net.minecraft.class_2743;
import net.minecraft.class_2827;
import net.minecraft.class_2846;
import net.minecraft.class_2868;
import net.minecraft.class_2879;
import net.minecraft.class_2885;
import net.minecraft.class_2886;
import net.minecraft.class_310;
import net.minecraft.class_6373;
import net.minecraft.class_6374;
import net.minecraft.class_8143;
import net.minecraft.class_9094;
import net.minecraft.class_9145;

public class DebugModule
extends Module {
    public final Setting<Page> page = this.mode("Page", Page.SERVER);
    public final Setting<Boolean> chat = this.bool("Chat", true);
    public final Setting<Boolean> file = this.bool("FileLog", false);
    public final Setting<Boolean> ignoreKeepAlive = this.bool("IgnoreKeepAlive", true);
    public final Setting<Boolean> enableAllServer = this.bool("EnableAllServer", false);
    public final Setting<Boolean> enableAllClient = this.bool("EnableAllClient", false);
    private final Map<class_9145<?>, PacketControl> serverControls = new LinkedHashMap();
    private final Map<class_9145<?>, PacketControl> clientControls = new LinkedHashMap();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "PacketDebug-Scheduler");
        t.setDaemon(true);
        return t;
    });
    private final Set<class_2596<?>> bypassedSendPackets = Collections.newSetFromMap(new ConcurrentHashMap());
    private final PacketDebugLog logger = new PacketDebugLog("debug");

    public DebugModule() {
        super("Debug", "Exhaustive packet inspector with cancel & delay control.", Module.Category.MISC);
        this.chat.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.file.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.ignoreKeepAlive.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.enableAllServer.setVisibility(v -> this.page.getValue() == Page.SERVER || this.page.getValue() == Page.GENERAL);
        this.enableAllClient.setVisibility(v -> this.page.getValue() == Page.CLIENT || this.page.getValue() == Page.GENERAL);
        this.registerAndDumpAllPackets();
    }

    private void registerAndDumpAllPackets() {
        Field[] fields = class_9094.class.getDeclaredFields();
        ArrayList<String> serverDumpList = new ArrayList<String>();
        ArrayList<String> clientDumpList = new ArrayList<String>();
        for (Field field : fields) {
            try {
                Setting<Integer> d;
                Setting<PacketMode> m;
                Setting<Boolean> s;
                field.setAccessible(true);
                Object val = field.get(null);
                if (!(val instanceof class_9145)) continue;
                class_9145 packetType = (class_9145)val;
                class_2598 flow = packetType.comp_2230();
                String settingName = packetType.comp_2231().method_12832();
                if (flow == class_2598.field_11942) {
                    s = this.bool(settingName, false);
                    s.setVisibility(v -> this.page.getValue() == Page.SERVER);
                    m = this.mode(settingName + "_Mode", PacketMode.NONE);
                    m.setParent(s);
                    m.setVisibility(v -> this.page.getValue() == Page.SERVER && (Boolean)s.getValue() != false && s.isExpanded());
                    d = this.num(settingName + "_Delay", Integer.valueOf(100), Integer.valueOf(10), Integer.valueOf(5000), 10);
                    d.setParent(s);
                    d.setVisibility(v -> this.page.getValue() == Page.SERVER && (Boolean)s.getValue() != false && s.isExpanded() && m.getValue() == PacketMode.DELAY);
                    this.serverControls.put(packetType, new PacketControl(s, m, d));
                    serverDumpList.add(String.format(Locale.ROOT, "[ServerPacket] %-35s -> ID: %s", settingName, packetType.comp_2231()));
                    continue;
                }
                if (flow != class_2598.field_11941) continue;
                s = this.bool(settingName, false);
                s.setVisibility(v -> this.page.getValue() == Page.CLIENT);
                m = this.mode(settingName + "_Mode", PacketMode.NONE);
                m.setParent(s);
                m.setVisibility(v -> this.page.getValue() == Page.CLIENT && (Boolean)s.getValue() != false && s.isExpanded());
                d = this.num(settingName + "_Delay", Integer.valueOf(100), Integer.valueOf(10), Integer.valueOf(5000), 10);
                d.setParent(s);
                d.setVisibility(v -> this.page.getValue() == Page.CLIENT && (Boolean)s.getValue() != false && s.isExpanded() && m.getValue() == PacketMode.DELAY);
                this.clientControls.put(packetType, new PacketControl(s, m, d));
                clientDumpList.add(String.format(Locale.ROOT, "[ClientPacket] %-35s -> ID: %s", settingName, packetType.comp_2231()));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        Collections.sort(serverDumpList);
        Collections.sort(clientDumpList);
        this.dumpRegistryToFile(serverDumpList, clientDumpList);
        System.out.println("[DebugModule] Successfully loaded " + this.serverControls.size() + " Server packets and " + this.clientControls.size() + " Client packets.");
    }

    private void dumpRegistryToFile(List<String> serverList, List<String> clientList) {
        try {
            Path directory = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("packetlog");
            Files.createDirectories(directory, new FileAttribute[0]);
            Path dumpFile = directory.resolve("all_packets_registry.log");
            try (BufferedWriter writer = Files.newBufferedWriter(dumpFile, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);){
                writer.write("================================================================================");
                writer.newLine();
                writer.write("          Minecraft 1.21.11 \u5b98\u65b9\u7f51\u7edc\u6570\u636e\u5305\u5b8c\u6574\u6ce8\u518c\u8868 (\u5171 " + (serverList.size() + clientList.size()) + " \u4e2a)");
                writer.newLine();
                writer.write("================================================================================");
                writer.newLine();
                writer.newLine();
                writer.write("------------------ \u3010CLIENT \u5ba2\u6237\u7aef\u4e0a\u4f20\u5305 (\u5171 " + clientList.size() + " \u4e2a)\u3011 ------------------");
                writer.newLine();
                for (String line : clientList) {
                    writer.write(line);
                    writer.newLine();
                }
                writer.newLine();
                writer.write("------------------ \u3010SERVER \u670d\u52a1\u7aef\u4e0b\u53d1\u5305 (\u5171 " + serverList.size() + " \u4e2a)\u3011 ------------------");
                writer.newLine();
                for (String line : serverList) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @Override
    public void onEnable() {
        this.bypassedSendPackets.clear();
        this.logger.open(this.chat.getValue(), this.file.getValue());
    }

    @Override
    public void onDisable() {
        this.bypassedSendPackets.clear();
        this.logger.close();
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        boolean isExplicitlyEnabled;
        if (!this.isEnabled()) {
            return;
        }
        class_2596<?> packet = event.getPacket();
        if (this.ignoreKeepAlive.getValue().booleanValue() && (packet instanceof class_2670 || packet instanceof class_6373)) {
            return;
        }
        PacketControl control = this.serverControls.get(packet.method_65080());
        boolean bl = isExplicitlyEnabled = control != null && control.enabled.getValue() != false;
        if (this.enableAllServer.getValue().booleanValue() || isExplicitlyEnabled) {
            String tag = "RECV";
            if (isExplicitlyEnabled && control.mode.getValue() != PacketMode.NONE) {
                tag = control.mode.getValue() == PacketMode.CANCEL ? "DROP" : "HOLD";
            }
            this.logger.line(tag, this.describePacket(packet));
        }
        if (isExplicitlyEnabled && control.mode.getValue() != PacketMode.NONE) {
            if (control.mode.getValue() == PacketMode.CANCEL) {
                event.cancel();
            } else if (control.mode.getValue() == PacketMode.DELAY) {
                event.cancel();
                int delayMs = control.delayTime.getValue();
                this.scheduler.schedule(() -> class_310.method_1551().execute(() -> {
                    if (mc.method_1562() != null) {
                        try {
                            ((class_2596)packet).method_65081(mc.method_1562());
                        }
                        catch (Throwable throwable) {
                            // empty catch block
                        }
                    }
                }), (long)delayMs, TimeUnit.MILLISECONDS);
            }
        }
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        boolean isExplicitlyEnabled;
        if (!this.isEnabled()) {
            return;
        }
        class_2596<?> packet = event.getPacket();
        if (this.bypassedSendPackets.remove(packet)) {
            return;
        }
        if (this.ignoreKeepAlive.getValue().booleanValue() && (packet instanceof class_2827 || packet instanceof class_6374)) {
            return;
        }
        PacketControl control = this.clientControls.get(packet.method_65080());
        boolean bl = isExplicitlyEnabled = control != null && control.enabled.getValue() != false;
        if (this.enableAllClient.getValue().booleanValue() || isExplicitlyEnabled) {
            String tag = "SEND";
            if (isExplicitlyEnabled && control.mode.getValue() != PacketMode.NONE) {
                tag = control.mode.getValue() == PacketMode.CANCEL ? "DROP" : "HOLD";
            }
            this.logger.line(tag, this.describePacket(packet));
        }
        if (isExplicitlyEnabled && control.mode.getValue() != PacketMode.NONE) {
            if (control.mode.getValue() == PacketMode.CANCEL) {
                event.cancel();
            } else if (control.mode.getValue() == PacketMode.DELAY) {
                event.cancel();
                int delayMs = control.delayTime.getValue();
                this.scheduler.schedule(() -> {
                    if (mc.method_1562() != null) {
                        this.bypassedSendPackets.add(packet);
                        mc.method_1562().method_52787(packet);
                    }
                }, (long)delayMs, TimeUnit.MILLISECONDS);
            }
        }
    }

    private String describePacket(class_2596<?> packet) {
        String baseDesc = PacketDescriber.describe(packet);
        if (!baseDesc.startsWith(packet.getClass().getSimpleName())) {
            return baseDesc;
        }
        if (packet instanceof class_2664) {
            class_2664 explode = (class_2664)packet;
            class_243 center = explode.comp_2883();
            String kbStr = explode.comp_2884().map(v -> String.format(Locale.ROOT, " kb=(%.2f, %.2f, %.2f)", v.field_1352, v.field_1351, v.field_1350)).orElse("");
            return String.format(Locale.ROOT, "%-22s pos=(%.2f, %.2f, %.2f) radius=%.2f blocks=%d%s", "Explode", center.field_1352, center.field_1351, center.field_1350, Float.valueOf(explode.comp_4594()), explode.comp_4595(), kbStr);
        }
        if (packet instanceof class_2743) {
            class_2743 motion = (class_2743)packet;
            class_243 vec = motion.method_73085();
            return String.format(Locale.ROOT, "%-22s entity=%d motion=(%.3f, %.3f, %.3f)", "EntityMotion", motion.method_11818(), vec.field_1352, vec.field_1351, vec.field_1350);
        }
        if (packet instanceof class_2886) {
            class_2886 useItem = (class_2886)packet;
            return String.format(Locale.ROOT, "%-22s hand=%s seq=%d rot=(%.1f, %.1f)", "UseItem", useItem.method_12551(), useItem.method_42081(), Float.valueOf(useItem.method_60586()), Float.valueOf(useItem.method_60587()));
        }
        if (packet instanceof class_2885) {
            class_2885 useOn = (class_2885)packet;
            return String.format(Locale.ROOT, "%-22s hand=%s pos=%s side=%s seq=%d", "UseItemOn", useOn.method_12546(), useOn.method_12543().method_17777().method_23854(), useOn.method_12543().method_17780(), useOn.method_42080());
        }
        if (packet instanceof class_2846) {
            class_2846 action = (class_2846)packet;
            return String.format(Locale.ROOT, "%-22s action=%s pos=%s dir=%s seq=%d", "PlayerAction", action.method_12363(), action.method_12362().method_23854(), action.method_12360(), action.method_42079());
        }
        if (packet instanceof class_2868) {
            class_2868 slot = (class_2868)packet;
            return String.format(Locale.ROOT, "%-22s slot=%d", "SetCarriedItem", slot.method_12442());
        }
        if (packet instanceof class_2879) {
            class_2879 swing = (class_2879)packet;
            return String.format(Locale.ROOT, "%-22s hand=%s", "Swing", swing.method_12512());
        }
        if (packet instanceof class_2626) {
            class_2626 blockUpdate = (class_2626)packet;
            return String.format(Locale.ROOT, "%-22s pos=%s block=%s", "BlockUpdate", blockUpdate.method_11309().method_23854(), blockUpdate.method_11308().method_26204().method_9518().getString());
        }
        if (packet instanceof class_8143) {
            class_8143 damage = (class_8143)packet;
            return String.format(Locale.ROOT, "%-22s entity=%d", "DamageEvent", damage.comp_1267());
        }
        return String.format(Locale.ROOT, "%-22s", packet.method_65080().comp_2231().method_12832());
    }

    public static enum Page {
        GENERAL,
        SERVER,
        CLIENT;

    }

    public static enum PacketMode {
        NONE,
        CANCEL,
        DELAY;

    }

    private static class PacketControl {
        final Setting<Boolean> enabled;
        final Setting<PacketMode> mode;
        final Setting<Integer> delayTime;

        PacketControl(Setting<Boolean> enabled, Setting<PacketMode> mode, Setting<Integer> delayTime) {
            this.enabled = enabled;
            this.mode = mode;
            this.delayTime = delayTime;
        }
    }
}

