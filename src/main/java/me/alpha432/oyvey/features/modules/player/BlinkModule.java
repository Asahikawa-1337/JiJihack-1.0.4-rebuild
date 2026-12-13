/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2828
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  net.minecraft.class_7833
 *  org.joml.Quaternionfc
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Quaternionfc;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class BlinkModule
extends Module {
    public final Setting<Mode> mode = this.mode("Mode", Mode.PULSE);
    public final Setting<Integer> maxPackets = this.num("MaxPackets", 10, 10, 300);
    public final Setting<Integer> pulseDelay = this.num("PulseDelay", 12, 5, 100);
    public final Setting<Boolean> cancel = this.bool("CancelOnDisable", false);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> fillColor = this.color("FillColor", 80, 255, 217, 27);
    public final Setting<Color> outlineColor = this.color("OutlineColor", 120, 245, 255, 220);
    public final Setting<Boolean> filled = this.bool("Filled", true);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    public final Setting<Float> lineWidth = this.num("LineWidth", Float.valueOf(1.5f), Float.valueOf(0.5f), Float.valueOf(5.0f), Float.valueOf(0.1f));
    private final Queue<class_2596<?>> packetQueue = new ConcurrentLinkedQueue();
    private boolean ghostActive;
    private double ghostX;
    private double ghostY;
    private double ghostZ;
    private float ghostYaw;
    private float ghostPitch;
    private double targetX;
    private double targetY;
    private double targetZ;
    private float targetYaw;
    private float targetPitch;
    private boolean targetOnGround;
    private int pulseTicks;
    private boolean sending;

    public BlinkModule() {
        super("Blink", "Buffers movement packets to simulate fake lag and instant teleportation.", Module.Category.PLAYER);
        this.pulseDelay.setVisibility(v -> this.mode.getValue() == Mode.PULSE);
        this.fillColor.setVisibility(v -> this.filled.getValue());
        this.outlineColor.setVisibility(v -> this.outline.getValue());
        this.lineWidth.setVisibility(v -> this.outline.getValue());
    }

    @Override
    public void onEnable() {
        this.packetQueue.clear();
        this.pulseTicks = 0;
        this.sending = false;
        boolean bl = this.ghostActive = BlinkModule.mc.field_1724 != null && BlinkModule.mc.field_1687 != null && this.render.getValue() != false;
        if (this.ghostActive) {
            this.ghostX = BlinkModule.mc.field_1724.method_23317();
            this.ghostY = BlinkModule.mc.field_1724.method_23318();
            this.ghostZ = BlinkModule.mc.field_1724.method_23321();
            this.ghostYaw = BlinkModule.mc.field_1724.method_36454();
            this.ghostPitch = BlinkModule.mc.field_1724.method_36455();
            this.setTarget((class_1657)BlinkModule.mc.field_1724);
        }
    }

    @Override
    public void onDisable() {
        this.ghostActive = false;
        if (this.cancel.getValue().booleanValue()) {
            this.packetQueue.clear();
        } else {
            this.flushPackets();
        }
    }

    @Override
    public void onTick() {
        if (BlinkModule.nullCheck()) {
            this.ghostActive = false;
            this.packetQueue.clear();
            return;
        }
        this.updateGhost();
        if (this.mode.getValue() == Mode.PULSE) {
            ++this.pulseTicks;
            if (this.pulseTicks >= this.pulseDelay.getValue()) {
                this.flushPackets();
                this.pulseTicks = 0;
                this.setTarget((class_1657)BlinkModule.mc.field_1724);
            }
            return;
        }
        if (this.mode.getValue() == Mode.MANUAL && this.packetQueue.size() >= this.maxPackets.getValue()) {
            this.disable();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        class_2596<?> oldPacket;
        if (BlinkModule.nullCheck() || this.sending) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (!(class_25962 instanceof class_2828)) {
            return;
        }
        class_2828 packet = (class_2828)class_25962;
        if (this.mode.getValue() == Mode.SLOW_RELEASE && this.packetQueue.size() >= this.maxPackets.getValue() && (oldPacket = this.packetQueue.poll()) instanceof class_2828) {
            class_2828 moveOld = (class_2828)oldPacket;
            if (BlinkModule.mc.field_1724.field_3944 != null) {
                this.sending = true;
                try {
                    BlinkModule.mc.field_1724.field_3944.method_52787((class_2596)moveOld);
                    this.updateTarget(moveOld);
                }
                finally {
                    this.sending = false;
                }
            }
        }
        this.packetQueue.add((class_2596<?>)packet);
        event.cancel();
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        Color line;
        if (!this.ghostActive || !this.render.getValue().booleanValue() || BlinkModule.nullCheck()) {
            return;
        }
        if (BlinkModule.mc.field_1690.method_31044().method_31034() && this.distanceToGhost((class_1657)BlinkModule.mc.field_1724) <= 1.0) {
            return;
        }
        Color fill = this.filled.getValue() != false ? this.fillColor.getValue() : new Color(0, 0, 0, 0);
        Color color = line = this.outline.getValue() != false ? this.outlineColor.getValue() : new Color(0, 0, 0, 0);
        if (fill.getAlpha() <= 0 && line.getAlpha() <= 0) {
            return;
        }
        class_4587 pose = event.getMatrix();
        class_243 camera = BlinkModule.mc.field_1773.method_19418().method_71156();
        pose.method_22903();
        pose.method_22904(this.ghostX - camera.field_1352, this.ghostY - camera.field_1351, this.ghostZ - camera.field_1350);
        pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(-this.ghostYaw));
        pose.method_22904(-(this.ghostX - camera.field_1352), -(this.ghostY - camera.field_1351), -(this.ghostZ - camera.field_1350));
        this.renderMannequin(pose, fill, line);
        pose.method_22909();
    }

    private void flushPackets() {
        if (BlinkModule.mc.field_1724 == null || BlinkModule.mc.field_1724.field_3944 == null || this.packetQueue.isEmpty()) {
            return;
        }
        this.sending = true;
        try {
            while (!this.packetQueue.isEmpty()) {
                BlinkModule.mc.field_1724.field_3944.method_52787(this.packetQueue.poll());
            }
        }
        finally {
            this.sending = false;
        }
    }

    private void setTarget(class_1657 player) {
        this.targetX = player.method_23317();
        this.targetY = player.method_23318();
        this.targetZ = player.method_23321();
        this.targetYaw = player.method_36454();
        this.targetPitch = player.method_36455();
        this.targetOnGround = player.method_24828();
    }

    private void updateTarget(class_2828 packet) {
        this.targetX = packet.method_12269(this.targetX);
        this.targetY = packet.method_12268(this.targetY);
        this.targetZ = packet.method_12274(this.targetZ);
        this.targetYaw = packet.method_12271(this.targetYaw);
        this.targetPitch = packet.method_12270(this.targetPitch);
        this.targetOnGround = packet.method_12273();
    }

    private void updateGhost() {
        if (!this.ghostActive) {
            return;
        }
        double previousX = this.ghostX;
        double previousY = this.ghostY;
        double previousZ = this.ghostZ;
        this.ghostX = class_3532.method_16436((double)0.35, (double)previousX, (double)this.targetX);
        this.ghostY = class_3532.method_16436((double)0.35, (double)previousY, (double)this.targetY);
        this.ghostZ = class_3532.method_16436((double)0.35, (double)previousZ, (double)this.targetZ);
        if (Math.abs(this.ghostX - this.targetX) < 0.002) {
            this.ghostX = this.targetX;
        }
        if (Math.abs(this.ghostY - this.targetY) < 0.002) {
            this.ghostY = this.targetY;
        }
        if (Math.abs(this.ghostZ - this.targetZ) < 0.002) {
            this.ghostZ = this.targetZ;
        }
        this.ghostYaw = class_3532.method_17821((float)0.35f, (float)this.ghostYaw, (float)this.targetYaw);
        this.ghostPitch = class_3532.method_17821((float)0.35f, (float)this.ghostPitch, (float)this.targetPitch);
    }

    private double distanceToGhost(class_1657 player) {
        return Math.sqrt(player.method_5649(this.ghostX, this.ghostY, this.ghostZ));
    }

    private void renderMannequin(class_4587 pose, Color fill, Color line) {
        this.renderBox(pose, new class_238(this.ghostX - 0.22, this.ghostY + 0.72, this.ghostZ - 0.12, this.ghostX + 0.22, this.ghostY + 1.42, this.ghostZ + 0.12), fill, line);
        this.renderBox(pose, new class_238(this.ghostX - 0.34, this.ghostY + 0.72, this.ghostZ - 0.1, this.ghostX - 0.22, this.ghostY + 1.4, this.ghostZ + 0.1), fill, line);
        this.renderBox(pose, new class_238(this.ghostX + 0.22, this.ghostY + 0.72, this.ghostZ - 0.1, this.ghostX + 0.34, this.ghostY + 1.4, this.ghostZ + 0.1), fill, line);
        this.renderBox(pose, new class_238(this.ghostX - 0.21, this.ghostY, this.ghostZ - 0.1, this.ghostX - 0.01, this.ghostY + 0.72, this.ghostZ + 0.1), fill, line);
        this.renderBox(pose, new class_238(this.ghostX + 0.01, this.ghostY, this.ghostZ - 0.1, this.ghostX + 0.21, this.ghostY + 0.72, this.ghostZ + 0.1), fill, line);
        class_243 camera = BlinkModule.mc.field_1773.method_19418().method_71156();
        pose.method_22903();
        pose.method_22904(this.ghostX - camera.field_1352, this.ghostY + 1.42 - camera.field_1351, this.ghostZ - camera.field_1350);
        pose.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(this.ghostPitch));
        pose.method_22904(-(this.ghostX - camera.field_1352), -(this.ghostY + 1.42 - camera.field_1351), -(this.ghostZ - camera.field_1350));
        this.renderBox(pose, new class_238(this.ghostX - 0.24, this.ghostY + 1.42, this.ghostZ - 0.24, this.ghostX + 0.24, this.ghostY + 1.9, this.ghostZ + 0.24), fill, line);
        pose.method_22909();
    }

    private void renderBox(class_4587 pose, class_238 box, Color fill, Color line) {
        if (fill.getAlpha() > 0) {
            RenderUtil.drawBoxFilled(pose, box, fill);
        }
        if (line.getAlpha() > 0) {
            RenderUtil.drawBox(pose, box, line, this.lineWidth.getValue().floatValue());
        }
    }

    @Override
    public String getInfo() {
        return Integer.toString(this.packetQueue.size());
    }

    public static enum Mode {
        MANUAL,
        PULSE,
        SLOW_RELEASE;

    }
}

