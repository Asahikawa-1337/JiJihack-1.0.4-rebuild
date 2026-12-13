/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1723
 *  net.minecraft.class_1735
 *  net.minecraft.class_1799
 *  net.minecraft.class_2596
 *  net.minecraft.class_2645
 *  net.minecraft.class_2649
 *  net.minecraft.class_2653
 *  net.minecraft.class_2813
 *  net.minecraft.class_408
 *  net.minecraft.class_429
 *  net.minecraft.class_433
 *  net.minecraft.class_490
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Timer;
import mixin.inventory.AccessorAbstractContainerMenu;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2596;
import net.minecraft.class_2645;
import net.minecraft.class_2649;
import net.minecraft.class_2653;
import net.minecraft.class_2813;
import net.minecraft.class_408;
import net.minecraft.class_429;
import net.minecraft.class_433;
import net.minecraft.class_490;

public class NoPacketModule
extends Module {
    public static NoPacketModule INSTANCE;
    public final Setting<Boolean> closeScreen = this.bool("S2CCloseScreen", true);
    public final Setting<Boolean> serverRotate = this.bool("S2CRotate", true);
    public final Setting<Boolean> applyYaw = this.bool("ApplyYaw", true);
    public final Setting<Boolean> serverInventory = this.bool("S2CInventory", false);
    public final Setting<Long> timeout = this.num("Timeout", Long.valueOf(500L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Boolean> autoSync = this.bool("AutoSync", false);
    public final Setting<Long> delay = this.num("Delay", Long.valueOf(2000L), Long.valueOf(0L), Long.valueOf(5000L), 50L);
    public final Setting<Boolean> antiDecodeKick = this.bool("AntiDecodeKick", true);
    public final Setting<Boolean> decodeLog = this.bool("DecodeLog", true);
    private final Timer clickTimer = new Timer();
    private final Timer syncTimer = new Timer();
    private boolean sendingSyncPacket;

    public NoPacketModule() {
        super("NoPacket", "Blocks selected server packet corrections.", Module.Category.MISC);
        INSTANCE = this;
        this.applyYaw.setParent(this.serverRotate);
        this.timeout.setParent(this.serverInventory);
        this.autoSync.setParent(this.serverInventory);
        this.delay.setParent(this.autoSync);
        this.decodeLog.setParent(this.antiDecodeKick);
        this.antiDecodeKick.description("\u8de8\u7248\u672c(ViaFabricPlus)\u65f6\u4e22\u5f03\u65e0\u6cd5\u89e3\u6790\u7684\u670d\u52a1\u7aef\u6570\u636e\u5305\uff0c\u9632\u6b62 DecoderException \u5bfc\u81f4\u65ad\u5f00\u8fde\u63a5\u3002");
        this.decodeLog.description("\u4e22\u5f03\u6570\u636e\u5305\u65f6\u5728\u63a7\u5236\u53f0\u8f93\u51fa\u539f\u56e0\u3002");
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        if (event.getPacket() instanceof class_2813 && !this.sendingSyncPacket) {
            this.clickTimer.reset();
            this.syncTimer.reset();
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        if (NoPacketModule.nullCheck()) {
            return;
        }
        if (this.closeScreen.getValue().booleanValue() && event.getPacket() instanceof class_2645 && this.isInventoryContext()) {
            event.cancel();
            return;
        }
        if (!this.serverInventory.getValue().booleanValue() || NoPacketModule.mc.field_1724.method_68878()) {
            return;
        }
        class_1723 inventory = NoPacketModule.mc.field_1724.field_7498;
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2649) {
            class_2649 packet = (class_2649)class_25962;
            if (packet.comp_3837() != inventory.field_7763) {
                return;
            }
            this.applyContentSync((class_1703)inventory, packet);
            event.cancel();
        } else {
            class_2653 packet;
            class_25962 = event.getPacket();
            if (class_25962 instanceof class_2653 && (packet = (class_2653)class_25962).method_11452() == inventory.field_7763) {
                event.cancel();
            }
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (NoPacketModule.nullCheck() || !this.serverInventory.getValue().booleanValue() || !this.autoSync.getValue().booleanValue() || NoPacketModule.mc.field_1724.method_68878()) {
            return;
        }
        if (!this.clickTimer.passedMs(this.timeout.getValue()) || !this.syncTimer.passedMs(this.delay.getValue())) {
            return;
        }
        this.sendingSyncPacket = true;
        try {
            NoPacketModule.mc.field_1761.method_2906(NoPacketModule.mc.field_1724.field_7498.field_7763, -1, 0, class_1713.field_7790, (class_1657)NoPacketModule.mc.field_1724);
        }
        finally {
            this.sendingSyncPacket = false;
        }
        this.syncTimer.reset();
    }

    private void applyContentSync(class_1703 inventory, class_2649 packet) {
        boolean allowSync = this.clickTimer.passedMs(this.timeout.getValue());
        List items = packet.comp_3839();
        for (int index = 0; index < items.size() && index < inventory.field_7761.size(); ++index) {
            class_1735 slot = inventory.method_7611(index);
            class_1799 incoming = (class_1799)items.get(index);
            class_1799 current = slot.method_7677();
            if (!allowSync && current.method_7909() != incoming.method_7909() && (!incoming.method_7960() || !current.method_7946())) continue;
            slot.method_7673(incoming);
        }
        if (allowSync) {
            inventory.method_34254(packet.comp_3840());
            ((AccessorAbstractContainerMenu)inventory).lalahack$setStateId(packet.comp_3838());
            this.clickTimer.reset();
        }
    }

    private boolean isInventoryContext() {
        return NoPacketModule.mc.field_1755 == null || NoPacketModule.mc.field_1755 instanceof class_429 || NoPacketModule.mc.field_1755 instanceof class_408 || NoPacketModule.mc.field_1755 instanceof class_490 || NoPacketModule.mc.field_1755 instanceof class_433;
    }

    public static boolean blocksServerRotation() {
        NoPacketModule module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(NoPacketModule.class);
        return module != null && module.isEnabled() && module.serverRotate.getValue() != false;
    }

    public static boolean applyServerYaw() {
        NoPacketModule module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(NoPacketModule.class);
        return module != null && module.isEnabled() && module.applyYaw.getValue() != false;
    }

    public static boolean antiDecodeKick() {
        NoPacketModule module = INSTANCE;
        return module != null && module.isEnabled() && module.antiDecodeKick.getValue() != false;
    }

    public static boolean decodeLog() {
        NoPacketModule module = INSTANCE;
        return module != null && module.decodeLog.getValue() != false;
    }
}

