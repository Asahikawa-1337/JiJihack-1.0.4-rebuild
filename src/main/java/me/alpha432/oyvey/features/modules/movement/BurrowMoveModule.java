/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_241
 *  net.minecraft.class_2596
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_2828$class_2831
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import java.util.Random;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_241;
import net.minecraft.class_2596;
import net.minecraft.class_2828;

public class BurrowMoveModule
extends Module {
    public final Setting<Double> speed = this.num("Speed", Double.valueOf(15.0), Double.valueOf(0.0), Double.valueOf(20.0), 1.0);
    public final Setting<Boolean> antiSlowFalling = this.bool("AntiSlowFalling", true);
    public final Setting<AntiSlowFallingMode> antiSlowFallingMode = this.mode("ASFMode", AntiSlowFallingMode.NCP_ALIGN);
    public final Setting<Double> asfPushUp = this.num("ASFPushUp", Double.valueOf(0.2), Double.valueOf(0.01), Double.valueOf(0.2), 0.001);
    public final Setting<Double> asfPushDown = this.num("ASFPushDown", Double.valueOf(0.2), Double.valueOf(0.01), Double.valueOf(0.2), 0.001);
    public final Setting<Integer> asfPushDelay = this.num("ASFPushDelay", 8, 1, 50);
    public final Setting<Boolean> asfExtraPackets = this.bool("ASFExtraPackets", true);
    public final Setting<Double> asfAlignY = this.num("ASFAlignY", Double.valueOf(0.001), Double.valueOf(0.001), Double.valueOf(0.1), 1.0E-6);
    public final Setting<Boolean> asfAutoJump = this.bool("ASFAutoJump", true);
    public final Setting<Double> asfJumpHeight = this.num("ASFJumpHeight", Double.valueOf(0.11), Double.valueOf(0.01), Double.valueOf(0.42), 0.01);
    public final Setting<Boolean> asfAutoSneak = this.bool("ASFAutoSneak", true);
    private boolean asfWasActive;
    private boolean asfSneakForced;
    private int asfPushSequenceCounter;
    private boolean asfInPushSequence;
    private Random asfRandom = new Random();

    public BurrowMoveModule() {
        super("BurrowMove", "Moves freely while inside a block.", Module.Category.MOVEMENT);
        this.antiSlowFallingMode.setVisibility(value -> this.antiSlowFalling.getValue());
        this.asfPushUp.setVisibility(value -> this.usesOffsetPackets());
        this.asfPushDown.setVisibility(value -> this.usesOffsetPackets());
        this.asfPushDelay.setVisibility(value -> this.usesOffsetPackets());
        this.asfExtraPackets.setVisibility(value -> this.usesOffsetPackets());
        this.asfAlignY.setVisibility(value -> this.usesNcpAlign());
        this.asfAutoJump.setVisibility(value -> this.usesNcpAlign());
        this.asfJumpHeight.setVisibility(value -> this.usesNcpAlign() && this.asfAutoJump.getValue() != false);
        this.asfAutoSneak.setVisibility(value -> this.antiSlowFalling.getValue());
    }

    @Override
    public void onEnable() {
        this.asfWasActive = false;
        this.asfSneakForced = false;
        this.asfInPushSequence = false;
        this.asfPushSequenceCounter = 0;
        this.asfRandom = new Random();
    }

    @Override
    public void onDisable() {
        if (this.asfWasActive) {
            this.sendNormalPacket();
        }
        if (this.asfSneakForced) {
            this.forceSneak(false);
        }
        this.asfWasActive = false;
        this.asfInPushSequence = false;
        this.asfPushSequenceCounter = 0;
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        if (BurrowMoveModule.nullCheck() || !this.isInsideBlock()) {
            return;
        }
        double moveSpeed = 0.002873 * this.speed.getValue();
        class_241 input = BurrowMoveModule.mc.field_1724.field_3913.method_3128();
        double forward = input.field_1342;
        double strafe = input.field_1343;
        double yaw = BurrowMoveModule.mc.field_1724.method_36454();
        if (forward == 0.0 && strafe == 0.0) {
            event.setX(0.0);
            event.setZ(0.0);
            return;
        }
        if (forward != 0.0 && strafe != 0.0) {
            forward *= Math.sin(0.7853981633974483);
            strafe *= Math.cos(0.7853981633974483);
        }
        double radians = Math.toRadians(yaw);
        event.setX(forward * moveSpeed * -Math.sin(radians) + strafe * moveSpeed * Math.cos(radians));
        event.setZ(forward * moveSpeed * Math.cos(radians) - strafe * moveSpeed * -Math.sin(radians));
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (BurrowMoveModule.nullCheck() || !this.antiSlowFalling.getValue().booleanValue()) {
            return;
        }
        if (BurrowMoveModule.mc.field_1724.method_6112(class_1294.field_5906) != null && this.isInsideBlock()) {
            this.handleActiveSlowFalling();
        } else {
            this.handleInactiveSlowFalling();
        }
        if (this.asfSneakForced && !BurrowMoveModule.mc.field_1690.field_1832.method_1434()) {
            BurrowMoveModule.mc.field_1690.field_1832.method_23481(true);
        }
    }

    @Override
    public String getInfo() {
        return this.antiSlowFalling.getValue() != false && this.asfWasActive ? "ASF:" + String.valueOf((Object)this.antiSlowFallingMode.getValue()) : null;
    }

    private void handleActiveSlowFalling() {
        if (!this.asfWasActive) {
            this.asfWasActive = true;
            this.asfPushSequenceCounter = 0;
            this.asfInPushSequence = false;
            if (this.asfAutoSneak.getValue().booleanValue()) {
                this.forceSneak(true);
            }
            if (this.antiSlowFallingMode.getValue() == AntiSlowFallingMode.SEND_OFFSET_PACKET) {
                this.sendNormalPacket();
                this.executePushSequence();
                this.asfInPushSequence = true;
            }
        }
        if (this.antiSlowFallingMode.getValue() == AntiSlowFallingMode.SEND_OFFSET_PACKET) {
            if (this.asfInPushSequence && this.asfPushSequenceCounter++ >= this.asfPushDelay.getValue()) {
                this.executePushSequence();
                this.asfPushSequenceCounter = 0;
            }
        } else {
            this.executeNcpAlign();
        }
    }

    private void handleInactiveSlowFalling() {
        if (this.asfWasActive) {
            this.sendNormalPacket();
            if (this.asfAutoSneak.getValue().booleanValue() && this.asfSneakForced) {
                this.forceSneak(false);
            }
            this.asfWasActive = false;
            this.asfInPushSequence = false;
        }
        this.asfPushSequenceCounter = 0;
    }

    private void executeNcpAlign() {
        double alignedY;
        if (this.asfAutoJump.getValue().booleanValue() && this.isPlayerMoving() && BurrowMoveModule.mc.field_1724.method_24828()) {
            BurrowMoveModule.mc.field_1724.method_18800(BurrowMoveModule.mc.field_1724.method_18798().field_1352, this.asfJumpHeight.getValue().doubleValue(), BurrowMoveModule.mc.field_1724.method_18798().field_1350);
            return;
        }
        double offset = this.asfAlignY.getValue();
        double y = BurrowMoveModule.mc.field_1724.method_23318();
        double difference = y - (alignedY = Math.floor(y / offset) * offset);
        if (difference > offset * 0.6 && difference < 0.05) {
            BurrowMoveModule.mc.field_1724.method_5814(BurrowMoveModule.mc.field_1724.method_23317(), alignedY, BurrowMoveModule.mc.field_1724.method_23321());
            this.sendPosition(BurrowMoveModule.mc.field_1724.method_23317(), alignedY, BurrowMoveModule.mc.field_1724.method_23321(), BurrowMoveModule.mc.field_1724.method_24828());
        }
    }

    private void executePushSequence() {
        double x = BurrowMoveModule.mc.field_1724.method_23317();
        double y = BurrowMoveModule.mc.field_1724.method_23318();
        double z = BurrowMoveModule.mc.field_1724.method_23321();
        double up = this.asfPushUp.getValue();
        double down = this.asfPushDown.getValue();
        this.sendPosition(x, y + up, z, false);
        if (this.asfRandom.nextBoolean()) {
            BurrowMoveModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2831(BurrowMoveModule.mc.field_1724.method_36454(), BurrowMoveModule.mc.field_1724.method_36455(), false, BurrowMoveModule.mc.field_1724.field_5976));
        }
        this.sendPosition(x, y - down, z, true);
        if (this.asfExtraPackets.getValue().booleanValue()) {
            int extraCount = this.asfRandom.nextInt(3);
            for (int index = 0; index < extraCount; ++index) {
                double offsetX = (this.asfRandom.nextDouble() - 0.5) * up * 0.3;
                double offsetZ = (this.asfRandom.nextDouble() - 0.5) * up * 0.3;
                double offsetY = this.asfRandom.nextBoolean() ? this.asfRandom.nextDouble() * up * 0.5 : -this.asfRandom.nextDouble() * down * 0.3;
                boolean onGround = this.asfRandom.nextDouble() < 0.3;
                this.sendPosition(x + offsetX, y + offsetY, z + offsetZ, onGround);
                if (!(this.asfRandom.nextFloat() < 0.4f)) continue;
                BurrowMoveModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2831(BurrowMoveModule.mc.field_1724.method_36454() + (this.asfRandom.nextFloat() - 0.5f) * 10.0f, BurrowMoveModule.mc.field_1724.method_36455() + (this.asfRandom.nextFloat() - 0.5f) * 10.0f, onGround, BurrowMoveModule.mc.field_1724.field_5976));
            }
        }
        this.sendPosition(x, y - down * 0.2, z, true);
    }

    private void sendNormalPacket() {
        if (BurrowMoveModule.nullCheck()) {
            return;
        }
        this.sendPosition(BurrowMoveModule.mc.field_1724.method_23317(), BurrowMoveModule.mc.field_1724.method_23318(), BurrowMoveModule.mc.field_1724.method_23321(), BurrowMoveModule.mc.field_1724.method_24828());
    }

    private void sendPosition(double x, double y, double z, boolean onGround) {
        if (BurrowMoveModule.mc.field_1724 == null || BurrowMoveModule.mc.field_1724.field_3944 == null) {
            return;
        }
        BurrowMoveModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(x, y, z, onGround, BurrowMoveModule.mc.field_1724.field_5976));
    }

    private void forceSneak(boolean pressed) {
        if (BurrowMoveModule.mc.field_1690 == null) {
            return;
        }
        BurrowMoveModule.mc.field_1690.field_1832.method_23481(pressed);
        this.asfSneakForced = pressed;
    }

    private boolean isInsideBlock() {
        return BurrowMoveModule.mc.field_1687 != null && BurrowMoveModule.mc.field_1687.method_20812((class_1297)BurrowMoveModule.mc.field_1724, BurrowMoveModule.mc.field_1724.method_5829().method_1011(1.0E-7)).iterator().hasNext();
    }

    private boolean isPlayerMoving() {
        return BurrowMoveModule.mc.field_1690.field_1894.method_1434() || BurrowMoveModule.mc.field_1690.field_1881.method_1434() || BurrowMoveModule.mc.field_1690.field_1913.method_1434() || BurrowMoveModule.mc.field_1690.field_1849.method_1434();
    }

    private boolean usesOffsetPackets() {
        return this.antiSlowFalling.getValue() != false && this.antiSlowFallingMode.getValue() == AntiSlowFallingMode.SEND_OFFSET_PACKET;
    }

    private boolean usesNcpAlign() {
        return this.antiSlowFalling.getValue() != false && this.antiSlowFallingMode.getValue() == AntiSlowFallingMode.NCP_ALIGN;
    }

    public static enum AntiSlowFallingMode {
        SEND_OFFSET_PACKET,
        NCP_ALIGN;

    }
}

