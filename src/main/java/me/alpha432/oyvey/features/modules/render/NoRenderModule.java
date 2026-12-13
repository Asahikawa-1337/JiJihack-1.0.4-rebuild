/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1294
 *  net.minecraft.class_2596
 *  net.minecraft.class_2783
 *  net.minecraft.class_5888
 *  net.minecraft.class_5904
 *  net.minecraft.class_5905
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1294;
import net.minecraft.class_2596;
import net.minecraft.class_2783;
import net.minecraft.class_5888;
import net.minecraft.class_5904;
import net.minecraft.class_5905;

public class NoRenderModule
extends Module {
    private static NoRenderModule INSTANCE;
    public final Setting<Boolean> potionsIcon = this.bool("PotionsIcon", true);
    public final Setting<Boolean> portal = this.bool("Portal", true);
    public final Setting<Boolean> nausea = this.bool("Nausea", true);
    public final Setting<Boolean> guiToast = this.bool("GuiToast", false);
    public final Setting<Boolean> fireOverlay = this.bool("FireOverlay", true);
    public final Setting<Boolean> waterOverlay = this.bool("WaterOverlay", true);
    public final Setting<Boolean> blockOverlay = this.bool("BlockOverlay", true);
    public final Setting<Boolean> hurtCam = this.bool("HurtCam", true);
    public final Setting<Boolean> totem = this.bool("Totem", true);
    public final Setting<Boolean> weather = this.bool("Weather", false);
    public final Setting<Boolean> darkness = this.bool("Darkness", true);
    public final Setting<Boolean> fog = this.bool("Fog", false);
    public final Setting<Boolean> blindness = this.bool("Blindness", true);
    public final Setting<Boolean> entityFire = this.bool("EntityFire", true);
    public final Setting<Boolean> invisible = this.bool("Invisible", false);
    public final Setting<Boolean> potions = this.bool("Potions", true);
    public final Setting<Boolean> xp = this.bool("XP", true);
    public final Setting<Boolean> arrows = this.bool("Arrows", false);
    public final Setting<Boolean> eggs = this.bool("Eggs", false);
    public final Setting<Boolean> items = this.bool("Items", false);
    public final Setting<Boolean> armorParts = this.bool("ArmorParts", true);
    public final Setting<Boolean> armorTrim = this.bool("ArmorTrim", true);
    public final Setting<Boolean> armorGlint = this.bool("ArmorGlint", true);
    public final Setting<Boolean> witherHearts = this.bool("WitherHearts", true);
    public final Setting<Boolean> effect = this.bool("Effect", true);
    public final Setting<Boolean> guardian = this.bool("Guardian", true);
    public final Setting<Boolean> explosions = this.bool("Explosions", true);
    public final Setting<Boolean> campFire = this.bool("CampFire", false);
    public final Setting<Boolean> fireworks = this.bool("Fireworks", true);
    public final Setting<Boolean> title = this.bool("Title", false);
    public final Setting<Boolean> bossBar = this.bool("BossBar", true);
    public final Setting<Boolean> containerBackground = this.bool("ContainerBg", true, "Disables dark background gradient when viewing inventory and containers.");
    public final Setting<Boolean> pauseBackground = this.bool("PauseMenuBg", false, "Disables dark background mask and texture in ESC pause menu.");

    public NoRenderModule() {
        super("NoRender", "Disables overlays, particles and entity visuals.", Module.Category.RENDER);
        INSTANCE = this;
    }

    public static NoRenderModule getInstance() {
        return INSTANCE;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static boolean option(Setting<Boolean> option) {
        return NoRenderModule.isActive() && option.getValue() != false;
    }

    public static boolean noContainerBackground() {
        return INSTANCE != null && NoRenderModule.option(NoRenderModule.INSTANCE.containerBackground);
    }

    public static boolean noPauseBackground() {
        return INSTANCE != null && NoRenderModule.option(NoRenderModule.INSTANCE.pauseBackground);
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (NoRenderModule.nullCheck()) {
            return;
        }
        if (NoRenderModule.option(this.darkness) && NoRenderModule.mc.field_1724.method_6059(class_1294.field_38092)) {
            NoRenderModule.mc.field_1724.method_6111(class_1294.field_38092);
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        class_2596<?> class_25962;
        if (NoRenderModule.option(this.title) && (event.getPacket() instanceof class_5904 || event.getPacket() instanceof class_5905 || event.getPacket() instanceof class_5888)) {
            event.cancel();
            return;
        }
        if (NoRenderModule.option(this.darkness) && (class_25962 = event.getPacket()) instanceof class_2783) {
            class_2783 packet = (class_2783)class_25962;
            if (NoRenderModule.mc.field_1724 != null && packet.method_11943() == NoRenderModule.mc.field_1724.method_5628() && packet.method_11946().equals((Object)class_1294.field_38092)) {
                event.cancel();
            }
        }
    }
}

