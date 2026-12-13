/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1934
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2703
 *  net.minecraft.class_2703$class_2705
 *  net.minecraft.class_2703$class_5893
 *  net.minecraft.class_7828
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1657;
import net.minecraft.class_1934;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2703;
import net.minecraft.class_7828;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;

public class LogESPModule
extends Module {
    public static LogESPModule INSTANCE;
    public final Setting<Color> box = this.color("Box", 105, 216, 216, 255);
    public final Setting<Color> fill = this.color("Fill", 98, 207, 216, 21);
    public final Setting<Color> text = this.color("Text", 255, 255, 255, 255);
    public final Setting<Boolean> health = this.bool("Health", true);
    public final Setting<Boolean> totem = this.bool("Totem", true);
    public final Setting<Boolean> message = this.bool("Message", true);
    private final Map<UUID, class_1657> playerCache = new ConcurrentHashMap<UUID, class_1657>();
    private final Map<UUID, Spot> logoutCache = new ConcurrentHashMap<UUID, Spot>();

    public LogESPModule() {
        super("LogESP", "Renders boxes and labels at the positions where players logged out.", Module.Category.RENDER);
        INSTANCE = this;
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.playerCache.clear();
        this.logoutCache.clear();
    }

    @Subscribe
    @Oa7hExclude
    private void onTick(TickEvent.Pre event) {
        if (LogESPModule.nullCheck()) {
            return;
        }
        this.playerCache.clear();
        for (class_1657 player : LogESPModule.mc.field_1687.method_18456()) {
            if (player == null || player == LogESPModule.mc.field_1724) continue;
            this.playerCache.put(player.method_5667(), player);
        }
    }

    @Subscribe
    @Oa7hExclude
    private void onPacketReceive(PacketEvent.Receive event) {
        if (LogESPModule.nullCheck()) {
            return;
        }
        Object object = event.getPacket();
        if (object instanceof class_2703) {
            class_2703 packet = (class_2703)object;
            if (packet.method_46327().contains(class_2703.class_5893.field_29136)) {
                for (class_2703.class_2705 entry : packet.method_46329()) {
                    Spot spot;
                    if (entry.comp_1110() == class_1934.field_9219 || (spot = this.logoutCache.remove(entry.comp_1106())) == null || !this.message.getValue().booleanValue()) continue;
                    Command.sendMessage("{white}%s {gray}logged back at {white}(%d, %d, %d).", MessageSignatures.GENERAL, spot.name(), Math.round(spot.pos().field_1352), Math.round(spot.pos().field_1351), Math.round(spot.pos().field_1350));
                }
            }
            return;
        }
        object = event.getPacket();
        if (object instanceof class_7828) {
            class_7828 remove = (class_7828)object;
            for (UUID uuid : remove.comp_1105()) {
                class_1657 player = this.playerCache.get(uuid);
                if (player == null || this.logoutCache.containsKey(uuid)) continue;
                Spot spot = Spot.from(player);
                this.logoutCache.put(uuid, spot);
                if (!this.message.getValue().booleanValue()) continue;
                Command.sendMessage("{white}%s {gray}logged out at {white}(%d, %d, %d).", MessageSignatures.GENERAL, spot.name(), Math.round(spot.pos().field_1352), Math.round(spot.pos().field_1351), Math.round(spot.pos().field_1350));
            }
        }
    }

    @Override
    @Subscribe
    @Oa7hExclude
    public void onRender3D(Render3DEvent event) {
        if (LogESPModule.nullCheck()) {
            return;
        }
        for (Spot spot : this.logoutCache.values()) {
            if (this.fill.getValue().getAlpha() > 0) {
                RenderUtil.drawBoxFilled(event.getMatrix(), spot.box(), this.fill.getValue());
            }
            if (this.box.getValue().getAlpha() > 0) {
                RenderUtil.drawBox(event.getMatrix(), spot.box(), this.box.getValue(), 1.0f);
            }
            if (this.text.getValue().getAlpha() <= 0) continue;
            RenderUtil.drawText3D(new class_243(spot.pos().field_1352, spot.box().field_1325 + 0.5, spot.pos().field_1350), this.label(spot), 1.0f, 21.5f, this.text.getValue().getRGB(), true);
        }
    }

    private String label(Spot spot) {
        String label = spot.name();
        if (this.health.getValue().booleanValue()) {
            label = (String)label + " " + Math.round(spot.health() + spot.absorption());
        }
        if (this.totem.getValue().booleanValue() && spot.pops() > 0) {
            label = (String)label + " -" + spot.pops();
        }
        return label;
    }

    private record Spot(String name, class_243 pos, class_238 box, float health, float absorption, int pops) {
        private static Spot from(class_1657 player) {
            int pops = OyVey.popManager == null ? 0 : OyVey.popManager.getPop(player);
            return new Spot(player.method_7334().name(), player.method_73189(), player.method_5829(), player.method_6032(), player.method_6067(), pops);
        }
    }
}

