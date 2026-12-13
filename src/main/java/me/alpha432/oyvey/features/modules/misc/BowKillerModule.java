/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2708
 *  net.minecraft.class_2793
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_2828$class_2830
 *  net.minecraft.class_2828$class_5911
 *  net.minecraft.class_2833
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_2848
 *  net.minecraft.class_2848$class_2849
 *  net.minecraft.class_2886
 *  net.minecraft.class_3532
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2708;
import net.minecraft.class_2793;
import net.minecraft.class_2828;
import net.minecraft.class_2833;
import net.minecraft.class_2846;
import net.minecraft.class_2848;
import net.minecraft.class_2886;
import net.minecraft.class_3532;

public class BowKillerModule
extends Module {
    public static BowKillerModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.Default);
    public final Setting<Double> runs = this.num("Runs", Double.valueOf(10.0), Double.valueOf(0.0), Double.valueOf(200.0), 1.0);
    public final Setting<Double> buffer = this.num("Buffer", Double.valueOf(70.0), Double.valueOf(0.0), Double.valueOf(200.0), 1.0);
    public final Setting<Integer> teleports = this.num("Teleports", 0, 0, 100);
    public final Setting<Integer> interval = this.num("Interval", 25, 0, 100);
    public final Setting<Boolean> always = this.bool("Always", false);
    public final Setting<Boolean> rotate = this.bool("Rotate", false);
    public final Setting<Boolean> predict = this.bool("Predict", false);
    public final Setting<Integer> ticks = this.num("Ticks", 1, 0, 5);
    public final Setting<Integer> height = this.num("Height", 10, 0, 170);
    private int packets = 0;
    private boolean cancelling = false;
    private int teleportID = 0;

    public BowKillerModule() {
        super("BowKiller", "Instant bow exploit that deals insane damage.", Module.Category.MISC);
        INSTANCE = this;
        this.height.setVisibility(v -> this.mode.getValue() == Mode.Height);
        this.predict.setVisibility(v -> this.rotate.getValue());
        this.ticks.setVisibility(v -> this.rotate.getValue());
    }

    @Override
    public void onEnable() {
        this.packets = 0;
        this.cancelling = false;
        this.teleportID = 0;
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (BowKillerModule.nullCheck()) {
            return;
        }
        if (!BowKillerModule.mc.field_1724.method_5998(class_1268.field_5808).method_31574(class_1802.field_8102) && !BowKillerModule.mc.field_1724.method_5998(class_1268.field_5810).method_31574(class_1802.field_8102)) {
            this.cancelling = false;
            this.packets = 0;
            return;
        }
        if (BowKillerModule.mc.field_1724.method_6115()) {
            if (this.cancelling) {
                ++this.packets;
            }
        } else {
            this.packets = 0;
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        if (BowKillerModule.nullCheck()) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2708) {
            class_2708 packet = (class_2708)class_25962;
            this.teleportID = packet.comp_3133();
        }
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        class_2846 packet;
        class_2596<?> class_25962;
        if (BowKillerModule.nullCheck()) {
            return;
        }
        if (event.getPacket() instanceof class_2886 && BowKillerModule.mc.field_1724.method_24828() && (BowKillerModule.mc.field_1724.method_5998(class_1268.field_5808).method_31574(class_1802.field_8102) || BowKillerModule.mc.field_1724.method_5998(class_1268.field_5810).method_31574(class_1802.field_8102))) {
            this.cancelling = true;
        }
        if ((class_25962 = event.getPacket()) instanceof class_2846 && (packet = (class_2846)class_25962).method_12363() == class_2846.class_2847.field_12974 && (BowKillerModule.mc.field_1724.method_5998(class_1268.field_5808).method_31574(class_1802.field_8102) || BowKillerModule.mc.field_1724.method_5998(class_1268.field_5810).method_31574(class_1802.field_8102))) {
            this.cancelling = false;
            this.sendPacket((class_2596<?>)new class_2848((class_1297)BowKillerModule.mc.field_1724, class_2848.class_2849.field_12981));
            if ((double)this.packets < this.runs.getValue() * 2.0 && !this.always.getValue().booleanValue()) {
                return;
            }
            boolean collision = BowKillerModule.mc.field_1724.field_5976;
            int totalRuns = (int)(this.runs.getValue() + this.buffer.getValue());
            for (int n = 0; n < totalRuns; ++n) {
                float pitch;
                float[] rotations;
                if (this.interval.getValue() != 0 && n != 0 && n % this.interval.getValue() == 0) {
                    for (int i = 0; i < this.teleports.getValue(); ++i) {
                        this.sendPacket((class_2596<?>)new class_2793(this.teleportID));
                    }
                }
                float yaw = (rotations = this.aim()) != null ? rotations[0] : BowKillerModule.mc.field_1724.method_36454();
                float f = pitch = rotations != null ? rotations[1] : BowKillerModule.mc.field_1724.method_36455();
                if (this.mode.getValue() == Mode.Default) {
                    this.sendPacket((class_2596<?>)new class_2828.class_2830(BowKillerModule.mc.field_1724.method_23317(), BowKillerModule.mc.field_1724.method_23318() + 1.3E-13, BowKillerModule.mc.field_1724.method_23321(), yaw, pitch, true, collision));
                    this.sendPacket((class_2596<?>)new class_2828.class_2830(BowKillerModule.mc.field_1724.method_23317(), BowKillerModule.mc.field_1724.method_23318() + 2.7E-13, BowKillerModule.mc.field_1724.method_23321(), yaw, pitch, false, collision));
                    continue;
                }
                if (this.mode.getValue() != Mode.Height) continue;
                this.shift(this.height.getValue());
                BowKillerModule.mc.field_1724.method_24830(true);
            }
            this.packets = 0;
        }
    }

    private void shift(int heightValue) {
        int i;
        int chargeY = this.charge(heightValue);
        int n4 = (int)Math.abs((double)chargeY / 10.0);
        n4 = n4 > 20 ? 1 : n4;
        class_2338 currentPos = BowKillerModule.mc.field_1724.method_24515();
        class_2338 targetPos1 = currentPos.method_10069(0, chargeY, 0);
        class_2338 targetPos2 = currentPos.method_10069(0, chargeY + 1, 0);
        class_243 startPos = BowKillerModule.mc.field_1724.method_73189();
        boolean collision = BowKillerModule.mc.field_1724.field_5976;
        if (!this.empty(targetPos1, targetPos2)) {
            return;
        }
        class_1297 vehicle = BowKillerModule.mc.field_1724.method_5854();
        if (vehicle != null) {
            for (int i2 = 0; i2 < n4 - 1; ++i2) {
                this.sendPacket((class_2596<?>)class_2833.method_65307((class_1297)vehicle));
            }
            double x = vehicle.method_23317();
            double y = vehicle.method_23318();
            double z = vehicle.method_23321();
            vehicle.method_5814(x, y + (double)chargeY, z);
            this.sendPacket((class_2596<?>)class_2833.method_65307((class_1297)vehicle));
            for (int i3 = 0; i3 < 2; ++i3) {
                vehicle.method_33574(startPos);
                this.sendPacket((class_2596<?>)class_2833.method_65307((class_1297)vehicle));
            }
            return;
        }
        for (i = 0; i < n4 - 1; ++i) {
            this.sendPacket((class_2596<?>)new class_2828.class_5911(false, collision));
        }
        this.sendPacket((class_2596<?>)new class_2828.class_2829(BowKillerModule.mc.field_1724.method_23317(), BowKillerModule.mc.field_1724.method_23318() + (double)chargeY, BowKillerModule.mc.field_1724.method_23321(), false, collision));
        for (i = 0; i < 2; ++i) {
            this.sendPacket((class_2596<?>)new class_2828.class_2829(startPos.field_1352, startPos.field_1351, startPos.field_1350, false, collision));
        }
    }

    private int charge(int heightValue) {
        class_2338 pos = BowKillerModule.mc.field_1724.method_24515();
        for (int targetY = pos.method_10264() + heightValue; targetY > pos.method_10264(); --targetY) {
            class_2338 checkPos = new class_2338(pos.method_10263(), targetY, pos.method_10260());
            if (!this.empty(checkPos, checkPos.method_10084())) continue;
            return targetY - pos.method_10264();
        }
        return 0;
    }

    private boolean empty(class_2338 pos1, class_2338 pos2) {
        return this.empty(pos1) && this.empty(pos2);
    }

    private boolean empty(class_2338 pos) {
        class_2680 state = BowKillerModule.mc.field_1687.method_8320(pos);
        return state.method_45474() && BowKillerModule.mc.field_1687.method_8316(pos).method_15769() && !state.method_27852(class_2246.field_27879);
    }

    private float[] aim() {
        if (!this.rotate.getValue().booleanValue()) {
            return null;
        }
        class_1657 targetEnemy = this.getClosestEnemy();
        if (targetEnemy == null) {
            return null;
        }
        class_243 targetPos = targetEnemy.method_73189().method_1031(0.0, (double)targetEnemy.method_5751() / 2.0, 0.0);
        if (this.predict.getValue().booleanValue()) {
            class_243 velocity = targetEnemy.method_18798();
            targetPos = targetPos.method_1019(velocity.method_1021((double)this.ticks.getValue().intValue()));
        }
        return this.getRotations(BowKillerModule.mc.field_1724.method_33571(), targetPos);
    }

    private class_1657 getClosestEnemy() {
        double closestDistance = Double.MAX_VALUE;
        class_1657 closestPlayer = null;
        for (class_1657 p : BowKillerModule.mc.field_1687.method_18456()) {
            double dist;
            if (p == BowKillerModule.mc.field_1724 || !p.method_5805() || p.method_7325() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !((dist = BowKillerModule.mc.field_1724.method_5858((class_1297)p)) < closestDistance)) continue;
            closestDistance = dist;
            closestPlayer = p;
        }
        return closestPlayer;
    }

    private float[] getRotations(class_243 from, class_243 to) {
        double diffX = to.field_1352 - from.field_1352;
        double diffY = to.field_1351 - from.field_1351;
        double diffZ = to.field_1350 - from.field_1350;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ)));
        return new float[]{BowKillerModule.mc.field_1724.method_36454() + class_3532.method_15393((float)(yaw - BowKillerModule.mc.field_1724.method_36454())), BowKillerModule.mc.field_1724.method_36455() + class_3532.method_15393((float)(pitch - BowKillerModule.mc.field_1724.method_36455()))};
    }

    private void sendPacket(class_2596<?> packet) {
        if (BowKillerModule.mc.field_1724 != null && BowKillerModule.mc.field_1724.field_3944 != null) {
            BowKillerModule.mc.field_1724.field_3944.method_52787(packet);
        }
    }

    public static enum Mode {
        Default,
        Height;

    }
}

