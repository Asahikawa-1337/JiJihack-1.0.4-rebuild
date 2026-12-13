/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1657
 *  net.minecraft.class_1671
 *  net.minecraft.class_1713
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2708
 *  net.minecraft.class_2848
 *  net.minecraft.class_2848$class_2849
 *  net.minecraft.class_2886
 *  net.minecraft.class_3532
 *  net.minecraft.class_5321
 *  net.minecraft.class_7202
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.player.AutoArmorModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.EnchantmentUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import mixin.entity.AccessorFireworkRocketEntity;
import mixin.render.AccessorClientLevel;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1671;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2708;
import net.minecraft.class_2848;
import net.minecraft.class_2886;
import net.minecraft.class_3532;
import net.minecraft.class_5321;
import net.minecraft.class_7202;

public class ElytraFlyPlusModule
extends Module {
    private static final int ROTATION_PRIORITY = 900;
    private static final double MIN_FALL_SPEED = -3.0E-11;
    private static ElytraFlyPlusModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.Grim);
    public final Setting<Double> fireworkDelayGrim = this.num("FireWorkDelay", Double.valueOf(1500.0), Double.valueOf(200.0), Double.valueOf(10000.0), 50.0);
    public final Setting<Integer> packetDelay = this.num("PacketDelay", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(20), 1);
    public final Setting<Boolean> noAnimation = this.bool("NoAnimation", false);
    public final Setting<Boolean> setFlag = this.bool("SetFlag", false);
    public final Setting<Double> defaultPitch = this.num("DefaultPitch", Double.valueOf(-10.0), Double.valueOf(-90.0), Double.valueOf(90.0), 1.0);
    public final Setting<Double> upPitch = this.num("UpPitch", Double.valueOf(-45.0), Double.valueOf(-90.0), Double.valueOf(90.0), 1.0);
    public final Setting<Double> downPitch = this.num("DownPitch", Double.valueOf(45.0), Double.valueOf(-90.0), Double.valueOf(90.0), 1.0);
    public final Setting<Boolean> controlRotation = this.bool("ControlRotation", false);
    public final Setting<Boolean> airStop = this.bool("AirStop", false);
    public final Setting<Double> fireworkDelayNcp = this.num("NCPFireWorkDelay", Double.valueOf(1500.0), Double.valueOf(200.0), Double.valueOf(10000.0), 50.0);
    public final Setting<Boolean> firework = this.bool("Firework", true);
    public final Setting<Double> upFactor = this.num("UpFactor", Double.valueOf(1.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.01);
    public final Setting<Double> fallSpeed = this.num("FallSpeed", Double.valueOf(1.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.01);
    public final Setting<Double> speed = this.num("Speed", Double.valueOf(1.0), Double.valueOf(0.1), Double.valueOf(10.0), 0.01);
    public final Setting<Boolean> speedBypass = this.bool("SpeedBypass", false);
    public final Setting<Double> startSpeed = this.num("InitialSpeed", Double.valueOf(0.7), Double.valueOf(0.01), Double.valueOf(5.0), 0.01);
    public final Setting<Double> targetSpeed = this.num("TargetSpeed", Double.valueOf(2.5), Double.valueOf(0.01), Double.valueOf(20.0), 0.01);
    public final Setting<AccelerationUnit> accelerationUnit = this.mode("AccelerationUnit", AccelerationUnit.Milliseconds);
    public final Setting<Double> accelPerSec = this.num("AccelPerSec", Double.valueOf(0.1), Double.valueOf(0.01), Double.valueOf(10.0), 1.0E-4);
    public final Setting<Double> accelPerMs = this.num("AccelPerMs", Double.valueOf(1.0E-4), Double.valueOf(1.0E-5), Double.valueOf(0.01), 1.0E-7);
    public final Setting<Boolean> speedLimit = this.bool("SpeedLimit", true);
    public final Setting<Double> maxSpeed = this.num("MaxSpeed", Double.valueOf(2.5), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Boolean> noDrag = this.bool("NoDrag", false);
    public final Setting<Double> downSpeed = this.num("DownSpeed", Double.valueOf(1.0), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Boolean> autoElytra = this.bool("AutoElytra", true);
    public final Setting<Double> elytraThreshold = this.num("ElytraThreshold", Double.valueOf(10.0), Double.valueOf(1.0), Double.valueOf(90.0), 1.0);
    public final Setting<Integer> elytraDelay = this.num("ElytraDelay", Integer.valueOf(2), Integer.valueOf(0), Integer.valueOf(40), 1);
    public final Setting<Boolean> autoMend = this.bool("AutoMend", false);
    public final Setting<Double> mendThreshold = this.num("MendThreshold", Double.valueOf(30.0), Double.valueOf(10.0), Double.valueOf(90.0), 1.0);
    public final Setting<Double> mendDelay = this.num("MendDelay", Double.valueOf(3.0), Double.valueOf(0.0), Double.valueOf(10.0), 1.0);
    private final Timer fireworkTimer = new Timer();
    private final Timer mendTimer = new Timer();
    private final Timer elytraTimer = new Timer();
    private boolean hasElytraItem;
    private int packetTicks;
    private float controlYaw;
    private float controlPitch;
    private boolean hasControlYaw;
    private boolean hasControlPitch;
    private boolean mending;
    private double bypassSpeed;
    private boolean turtleState;
    private long bypassLastNanos = System.nanoTime();
    private AccelerationUnit activeAccelerationUnit = AccelerationUnit.Milliseconds;
    private final FlightRamp takeoffRamp = new FlightRamp();
    private volatile boolean ncpCorrectionPending;
    private double vanillaMotionX;
    private double vanillaMotionY;
    private double vanillaMotionZ;
    private boolean vanillaMotionValid;

    public ElytraFlyPlusModule() {
        super("ElytraFly+", "Grim/NCP elytra flight (ported from PeakHack ElytraFly-).", Module.Category.MOVEMENT);
        INSTANCE = this;
        this.displayName.setValueNoEvent("\u9798\u7fc5\u98de\u884c+");
        this.configureVisibility();
    }

    public static ElytraFlyPlusModule getInstance() {
        return INSTANCE;
    }

    private void configureVisibility() {
        this.fireworkDelayGrim.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.packetDelay.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.noAnimation.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.setFlag.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.defaultPitch.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.upPitch.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.downPitch.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.controlRotation.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.airStop.setVisibility(v -> this.mode.getValue() == Mode.Grim);
        this.fireworkDelayNcp.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.firework.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.upFactor.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.fallSpeed.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.speed.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.speedBypass.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.startSpeed.setParent(this.speedBypass);
        this.targetSpeed.setParent(this.speedBypass);
        this.accelerationUnit.setParent(this.speedBypass);
        this.accelPerSec.setParent(this.accelerationUnit);
        this.accelPerSec.setVisibility(v -> this.mode.getValue() == Mode.NCP && this.speedBypass.getValue() != false && this.accelerationUnit.getValue() == AccelerationUnit.Seconds);
        this.accelPerMs.setParent(this.accelerationUnit);
        this.accelPerMs.setVisibility(v -> this.mode.getValue() == Mode.NCP && this.speedBypass.getValue() != false && this.accelerationUnit.getValue() == AccelerationUnit.Milliseconds);
        this.speedLimit.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.maxSpeed.setParent(this.speedLimit);
        this.maxSpeed.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.noDrag.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.downSpeed.setVisibility(v -> this.mode.getValue() == Mode.NCP);
        this.mendThreshold.setParent(this.autoMend);
        this.mendDelay.setParent(this.autoMend);
        this.elytraThreshold.setParent(this.autoElytra);
        this.elytraDelay.setParent(this.autoElytra);
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == MoveEvent.class ? 1150 : 0;
    }

    @Override
    public void onEnable() {
        this.hasElytraItem = false;
        this.packetTicks = 0;
        this.fireworkTimer.setMs(99999999L);
        this.hasControlPitch = false;
        this.hasControlYaw = false;
        this.ncpCorrectionPending = false;
        this.mending = false;
        this.resetSpeedBypass();
        this.resetNcpTakeoff();
        this.captureVanillaMotion();
        this.elytraTimer.reset();
    }

    @Override
    public void onDisable() {
        if (!ElytraFlyPlusModule.nullCheck() && this.mode.getValue() == Mode.NCP && ElytraFlyPlusModule.mc.field_1724.method_6128()) {
            this.restoreVanillaMotion();
        }
        this.hasElytraItem = false;
        this.hasControlPitch = false;
        this.hasControlYaw = false;
        this.ncpCorrectionPending = false;
        this.mending = false;
        this.resetSpeedBypass();
        this.resetNcpTakeoff();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    public String getInfo() {
        return this.mending ? "Mending" : this.mode.getValue().name();
    }

    @Override
    public String getDisplayInfo() {
        return this.getInfo();
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (ElytraFlyPlusModule.nullCheck()) {
            return;
        }
        try {
            this.handleAutoElytraSwap();
            this.handleAutoMend();
            if (this.mode.getValue() == Mode.Grim) {
                this.handleGrimTick();
            } else {
                this.handleNcpTick();
            }
        }
        catch (Throwable throwable) {
            this.log("onTick", throwable);
        }
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        if (ElytraFlyPlusModule.nullCheck()) {
            return;
        }
        try {
            if (this.mode.getValue() == Mode.NCP) {
                this.handleNcpTravel(event);
            } else {
                this.handleGrimAirStop(event);
            }
        }
        catch (Throwable throwable) {
            this.log("onMove", throwable);
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        try {
            if (this.mode.getValue() == Mode.NCP && event.getPacket() instanceof class_2708) {
                this.ncpCorrectionPending = true;
            }
        }
        catch (Throwable throwable) {
            this.log("onPacketReceive", throwable);
        }
    }

    private void handleGrimTick() {
        if (ElytraFlyPlusModule.mc.field_1724.method_24828()) {
            this.packetTicks = 0;
            return;
        }
        boolean bl = this.hasElytraItem = this.findUsableElytra(0, 36) != -1;
        if (!this.hasElytraItem) {
            this.releaseRotation();
            return;
        }
        if (ElytraFlyPlusModule.mc.field_1755 != null) {
            return;
        }
        if (++this.packetTicks <= this.packetDelay.getValue()) {
            return;
        }
        this.packetTicks = 0;
        int hotbar = this.findUsableElytra(0, 9);
        if (hotbar != -1) {
            this.clickSlot(6, hotbar, class_1713.field_7791);
            this.sendStartFlying();
            if (this.hasMovementInput()) {
                this.autoFireworkGrim();
            }
            this.clickSlot(6, hotbar, class_1713.field_7791);
        } else {
            int invSlot = this.findUsableElytra(9, 36);
            if (invSlot == -1) {
                return;
            }
            this.clickSlot(invSlot, 0, class_1713.field_7790);
            this.clickSlot(6, 0, class_1713.field_7790);
            this.sendStartFlying();
            if (this.hasMovementInput()) {
                this.autoFireworkGrim();
            }
            this.clickSlot(6, 0, class_1713.field_7790);
            this.clickSlot(invSlot, 0, class_1713.field_7790);
        }
        if (this.controlRotation.getValue().booleanValue() && this.isFlying()) {
            this.updateControlRotation();
            this.applyControlRotation();
        } else {
            this.hasControlPitch = false;
            this.hasControlYaw = false;
            this.releaseRotation();
        }
    }

    private void applyControlRotation() {
        if (OyVey.rotationManager == null) {
            return;
        }
        float yaw = this.hasControlYaw ? this.controlYaw : ElytraFlyPlusModule.mc.field_1724.method_36454();
        float pitch = this.hasControlPitch ? this.controlPitch : ElytraFlyPlusModule.mc.field_1724.method_36455();
        OyVey.rotationManager.sync(new Angles(yaw, pitch), 900, () -> {}, AntiCheatModule.RotateMode.ONTICK, this, () -> this.isEnabled() && !ElytraFlyPlusModule.nullCheck() && this.isFlying());
    }

    private void releaseRotation() {
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    private void handleGrimAirStop(MoveEvent event) {
        boolean pressing;
        if (!this.airStop.getValue().booleanValue() || !this.isFlying()) {
            return;
        }
        boolean bl = pressing = ElytraFlyPlusModule.mc.field_1690.field_1894.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1881.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1913.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1849.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1903.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1832.method_1434();
        if (pressing) {
            return;
        }
        ElytraFlyPlusModule.mc.field_1724.method_18800(0.0, 0.0, 0.0);
        event.setVec(class_243.field_1353);
    }

    private void sendStartFlying() {
        if (mc.method_1562() == null) {
            return;
        }
        mc.method_1562().method_52787((class_2596)new class_2848((class_1297)ElytraFlyPlusModule.mc.field_1724, class_2848.class_2849.field_12982));
        if (this.setFlag.getValue().booleanValue()) {
            ElytraFlyPlusModule.mc.field_1724.method_23669();
        }
    }

    private void updateControlRotation() {
        boolean vertical;
        boolean forward = ElytraFlyPlusModule.mc.field_1690.field_1894.method_1434();
        boolean back = ElytraFlyPlusModule.mc.field_1690.field_1881.method_1434();
        boolean left = ElytraFlyPlusModule.mc.field_1690.field_1913.method_1434();
        boolean right = ElytraFlyPlusModule.mc.field_1690.field_1849.method_1434();
        boolean jump = ElytraFlyPlusModule.mc.field_1690.field_1903.method_1434();
        boolean sneak = ElytraFlyPlusModule.mc.field_1690.field_1832.method_1434();
        boolean horizontal = forward || back || left || right;
        boolean bl = vertical = jump || sneak;
        if (horizontal) {
            this.hasControlYaw = true;
            this.controlYaw = ElytraFlyPlusModule.computeMovementYaw(ElytraFlyPlusModule.mc.field_1724.method_36454());
        } else {
            this.hasControlYaw = false;
        }
        this.hasControlPitch = true;
        this.controlPitch = vertical ? (horizontal ? (jump && !sneak ? this.upPitch.getValue().floatValue() : (sneak && !jump ? this.downPitch.getValue().floatValue() : this.defaultPitch.getValue().floatValue())) : (jump && !sneak ? -90.0f : (sneak && !jump ? 90.0f : this.defaultPitch.getValue().floatValue()))) : this.defaultPitch.getValue().floatValue();
    }

    private static float computeMovementYaw(float yaw) {
        float result = yaw;
        boolean forward = ElytraFlyPlusModule.mc.field_1690.field_1894.method_1434();
        boolean back = ElytraFlyPlusModule.mc.field_1690.field_1881.method_1434();
        boolean left = ElytraFlyPlusModule.mc.field_1690.field_1913.method_1434();
        boolean right = ElytraFlyPlusModule.mc.field_1690.field_1849.method_1434();
        if (forward && !back) {
            if (left && !right) {
                result -= 45.0f;
            } else if (right && !left) {
                result += 45.0f;
            }
        } else if (back && !forward) {
            result += 180.0f;
            if (left && !right) {
                result += 45.0f;
            } else if (right && !left) {
                result -= 45.0f;
            }
        } else if (left && !right) {
            result -= 90.0f;
        } else if (right && !left) {
            result += 90.0f;
        }
        return class_3532.method_15393((float)result);
    }

    private void autoFireworkGrim() {
        if (ElytraFlyPlusModule.mc.field_1724.method_6115() || !this.fireworkTimer.passedMs(this.fireworkDelayGrim.getValue().longValue()) || this.hasOwnFirework()) {
            return;
        }
        this.useFirework();
        this.fireworkTimer.reset();
    }

    private void handleNcpTick() {
        boolean flying;
        if (!this.hasElytraEquipped()) {
            this.resetNcpTakeoff();
            return;
        }
        boolean sneaking = this.isSneaking();
        if (!ElytraFlyPlusModule.mc.field_1724.method_6128() && !ElytraFlyPlusModule.mc.field_1724.method_24828() && ElytraFlyPlusModule.mc.field_1724.method_18798().field_1351 < -0.1 && ElytraFlyPlusModule.mc.field_1724.field_6017 > (double)0.2f && !sneaking) {
            this.sendStartFlying();
        }
        if (!(flying = ElytraFlyPlusModule.mc.field_1724.method_6128())) {
            this.resetNcpTakeoff();
        }
        if (flying && this.isMoving()) {
            this.autoFireworkNcp();
        }
    }

    private void handleNcpTravel(MoveEvent event) {
        double launchLimit;
        if (!this.hasElytraEquipped() || !ElytraFlyPlusModule.mc.field_1724.method_6128() || this.mending) {
            return;
        }
        if (this.ncpCorrectionPending) {
            this.ncpCorrectionPending = false;
            this.resetNcpTakeoff();
            this.resetSpeedBypass();
        }
        if (!this.takeoffRamp.started()) {
            this.resetSpeedBypass();
            this.captureVanillaMotion();
        }
        this.updateSpeedBypass();
        class_243 velocity = ElytraFlyPlusModule.mc.field_1724.method_18798();
        double x = velocity.field_1352;
        double y = velocity.field_1351;
        double z = velocity.field_1350;
        this.takeoffRamp.advance(Math.hypot(x, z), this.getSpeed());
        this.advanceVanillaElytraMotion();
        boolean jumping = this.isJumping();
        boolean sneaking = this.isSneaking();
        boolean horizontalInput = this.hasHorizontalMovementInput();
        if (!ElytraFlyPlusModule.mc.field_1724.method_24828() && y < -0.05) {
            y = 0.0;
        }
        if (this.firework.getValue().booleanValue()) {
            y = sneaking && jumping ? 0.0 : (sneaking ? -this.downSpeed.getValue().doubleValue() : (jumping ? this.upFactor.getValue() : -3.0E-11 * this.fallSpeed.getValue()));
            double[] direction = this.directionSpeed(this.getSpeed());
            x = direction[0];
            z = direction[1];
        } else {
            class_243 look = this.getForwardVector();
            double lookDistance = Math.sqrt(look.field_1352 * look.field_1352 + look.field_1350 * look.field_1350);
            double motionDistance = Math.sqrt(x * x + z * z);
            if (sneaking) {
                y = -this.downSpeed.getValue().doubleValue();
            } else if (!jumping) {
                y = -3.0E-11 * this.fallSpeed.getValue();
            }
            if (jumping) {
                if (motionDistance > this.upFactor.getValue() / this.upFactor.getMax()) {
                    double d3 = motionDistance * 0.01325;
                    y += d3 * 3.2;
                    if (lookDistance > 1.0E-6) {
                        x -= look.field_1352 * d3 / lookDistance;
                        z -= look.field_1350 * d3 / lookDistance;
                    }
                } else {
                    double[] direction = this.directionSpeed(this.getSpeed());
                    x = direction[0];
                    z = direction[1];
                }
            }
            if (lookDistance > 0.0) {
                x += (look.field_1352 / lookDistance * motionDistance - x) * 0.1;
                z += (look.field_1350 / lookDistance * motionDistance - z) * 0.1;
            }
            if (!jumping) {
                double[] direction = this.directionSpeed(this.getSpeed());
                x = direction[0];
                z = direction[1];
            }
        }
        if (jumping && !sneaking && !horizontalInput) {
            this.applyNcpForwardMotion(this.getSpeed());
            class_243 current = ElytraFlyPlusModule.mc.field_1724.method_18798();
            x = current.field_1352;
            y = current.field_1351;
            z = current.field_1350;
        }
        if (jumping && !sneaking && this.takeoffRamp.progress() < 1.0 && y > 0.0) {
            y = Math.min(y, this.takeoffRamp.climbLimit(this.upFactor.getValue()));
        }
        double launchHorizontal = Math.hypot(x, z);
        double d = launchLimit = this.speedBypass.getValue() != false ? this.getSpeed() : this.takeoffRamp.horizontalLimit(this.getSpeed());
        if ((this.speedBypass.getValue().booleanValue() || this.takeoffRamp.progress() < 1.0) && launchHorizontal > launchLimit) {
            x *= launchLimit / launchHorizontal;
            z *= launchLimit / launchHorizontal;
        }
        if (!this.noDrag.getValue().booleanValue()) {
            y *= 0.99;
            x *= 0.98;
            z *= 0.99;
        }
        double horizontal = Math.sqrt(x * x + z * z);
        if (this.speedLimit.getValue().booleanValue() && horizontal > this.maxSpeed.getValue()) {
            x *= this.maxSpeed.getValue() / horizontal;
            z *= this.maxSpeed.getValue() / horizontal;
        }
        class_243 movement = new class_243(x, y, z);
        ElytraFlyPlusModule.mc.field_1724.method_18799(movement);
        event.setVec(movement);
    }

    private void autoFireworkNcp() {
        if (ElytraFlyPlusModule.mc.field_1724.method_6115() || !this.fireworkTimer.passedMs(this.fireworkDelayNcp.getValue().longValue()) || this.hasOwnFirework()) {
            return;
        }
        this.useFirework();
        this.fireworkTimer.reset();
    }

    private void applyNcpForwardMotion(double movementSpeed) {
        class_243 forward = this.getForwardVector();
        double horizontal = Math.sqrt(forward.field_1352 * forward.field_1352 + forward.field_1350 * forward.field_1350);
        if (horizontal <= 1.0E-6) {
            return;
        }
        ElytraFlyPlusModule.mc.field_1724.method_18800(forward.field_1352 / horizontal * movementSpeed, ElytraFlyPlusModule.mc.field_1724.method_18798().field_1351, forward.field_1350 / horizontal * movementSpeed);
    }

    private void resetNcpTakeoff() {
        this.takeoffRamp.reset();
        this.vanillaMotionValid = false;
    }

    private void captureVanillaMotion() {
        if (ElytraFlyPlusModule.mc.field_1724 == null) {
            this.vanillaMotionValid = false;
            return;
        }
        class_243 velocity = ElytraFlyPlusModule.mc.field_1724.method_18798();
        this.vanillaMotionX = velocity.field_1352;
        this.vanillaMotionY = velocity.field_1351;
        this.vanillaMotionZ = velocity.field_1350;
        this.vanillaMotionValid = Double.isFinite(this.vanillaMotionX) && Double.isFinite(this.vanillaMotionY) && Double.isFinite(this.vanillaMotionZ);
    }

    private void advanceVanillaElytraMotion() {
        if (!this.vanillaMotionValid) {
            this.captureVanillaMotion();
        }
        if (!this.vanillaMotionValid) {
            return;
        }
        double pitch = (double)ElytraFlyPlusModule.mc.field_1724.method_36455() * Math.PI / 180.0;
        double yaw = (double)(-ElytraFlyPlusModule.mc.field_1724.method_36454()) * Math.PI / 180.0;
        double cosPitch = Math.cos(pitch);
        double lookX = Math.sin(yaw) * cosPitch;
        double lookY = -Math.sin(pitch);
        double lookZ = Math.cos(yaw) * cosPitch;
        double horizontalLook = Math.sqrt(lookX * lookX + lookZ * lookZ);
        double lookLength = Math.sqrt(lookX * lookX + lookY * lookY + lookZ * lookZ);
        double horizontalSpeed = Math.sqrt(this.vanillaMotionX * this.vanillaMotionX + this.vanillaMotionZ * this.vanillaMotionZ);
        double lift = cosPitch * cosPitch * Math.min(1.0, lookLength / 0.4);
        this.vanillaMotionY += -0.08 + lift * 0.06;
        if (this.vanillaMotionY < 0.0 && horizontalLook > 1.0E-6) {
            double diveTransfer = this.vanillaMotionY * -0.1 * lift;
            this.vanillaMotionX += lookX * diveTransfer / horizontalLook;
            this.vanillaMotionY += diveTransfer;
            this.vanillaMotionZ += lookZ * diveTransfer / horizontalLook;
        }
        if (pitch < 0.0 && horizontalLook > 1.0E-6) {
            double climbTransfer = horizontalSpeed * -Math.sin(pitch) * 0.04;
            this.vanillaMotionX -= lookX * climbTransfer / horizontalLook;
            this.vanillaMotionY += climbTransfer * 3.2;
            this.vanillaMotionZ -= lookZ * climbTransfer / horizontalLook;
        }
        if (horizontalLook > 1.0E-6) {
            this.vanillaMotionX += (lookX / horizontalLook * horizontalSpeed - this.vanillaMotionX) * 0.1;
            this.vanillaMotionZ += (lookZ / horizontalLook * horizontalSpeed - this.vanillaMotionZ) * 0.1;
        }
        this.vanillaMotionX *= 0.99;
        this.vanillaMotionY *= 0.98;
        this.vanillaMotionZ *= 0.99;
    }

    private void restoreVanillaMotion() {
        if (!this.vanillaMotionValid || ElytraFlyPlusModule.mc.field_1724 == null) {
            return;
        }
        if (!(Double.isFinite(this.vanillaMotionX) && Double.isFinite(this.vanillaMotionY) && Double.isFinite(this.vanillaMotionZ))) {
            return;
        }
        ElytraFlyPlusModule.mc.field_1724.method_18800(this.vanillaMotionX, this.vanillaMotionY, this.vanillaMotionZ);
        this.vanillaMotionValid = false;
    }

    private boolean hasOwnFirework() {
        if (ElytraFlyPlusModule.mc.field_1687 == null) {
            return false;
        }
        for (class_1297 entity : ElytraFlyPlusModule.mc.field_1687.method_18112()) {
            class_1671 rocket;
            if (!(entity instanceof class_1671) || ((AccessorFireworkRocketEntity)(rocket = (class_1671)entity)).lalahack$getAttachedEntity() != ElytraFlyPlusModule.mc.field_1724) continue;
            return true;
        }
        return false;
    }

    private void useFirework() {
        if (ElytraFlyPlusModule.mc.field_1724.method_6047().method_31574(class_1802.field_8639)) {
            this.sendFireworkPacket();
            return;
        }
        if (OyVey.switchManager == null) {
            return;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8639), AntiCheatModule.SwitchMode.INVENTORY, this);
        if (lease.isUsable()) {
            try {
                this.sendFireworkPacket();
            }
            finally {
                OyVey.switchManager.revert(lease);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void sendFireworkPacket() {
        if (mc.method_1562() == null) {
            return;
        }
        float yaw = this.serverYaw();
        float pitch = this.serverPitch();
        class_7202 prediction = ((AccessorClientLevel)ElytraFlyPlusModule.mc.field_1687).lalahack$getBlockStatePredictionHandler();
        try (class_7202 pending = prediction.method_41937();){
            mc.method_1562().method_52787((class_2596)new class_2886(class_1268.field_5808, prediction.method_41942(), yaw, pitch));
        }
    }

    private float serverYaw() {
        return OyVey.rotationManager == null ? ElytraFlyPlusModule.mc.field_1724.method_36454() : OyVey.rotationManager.getServerYaw();
    }

    private float serverPitch() {
        return OyVey.rotationManager == null ? ElytraFlyPlusModule.mc.field_1724.method_36455() : OyVey.rotationManager.getServerPitch();
    }

    private void handleAutoMend() {
        boolean hasElytra = this.hasElytraEquipped();
        if (!this.autoMend.getValue().booleanValue() || !hasElytra) {
            this.mending = false;
            return;
        }
        class_1799 chest = ElytraFlyPlusModule.mc.field_1724.method_6118(class_1304.field_6174);
        double durability = ElytraFlyPlusModule.durabilityPercent(chest);
        int bottles = this.countItem(class_1802.field_8287);
        boolean hasMending = this.hasMendingEnchant(chest);
        if (durability < this.mendThreshold.getValue() && bottles > 0 && hasMending && !this.mending) {
            this.mending = true;
            ElytraFlyPlusModule.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)("\u00a76[\u9798\u7fc5\u98de\u884c+] \u9798\u7fc5\u8010\u4e45\u8fc7\u4f4e (" + (int)durability + "%)\uff0c\u964d\u843d\u7ef4\u4fee\u3002")), false);
        }
        if (!this.mending) {
            return;
        }
        if (ElytraFlyPlusModule.mc.field_1724.method_24828()) {
            ElytraFlyPlusModule.mc.field_1724.method_18800(0.0, ElytraFlyPlusModule.mc.field_1724.method_18798().field_1351, 0.0);
            if (durability >= 99.0 || bottles == 0 || !hasMending) {
                this.mending = false;
                ElytraFlyPlusModule.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)("\u00a7a[\u9798\u7fc5\u98de\u884c+] \u7ef4\u4fee\u5b8c\u6210\uff0c\u8010\u4e45: " + (int)durability + "%\u3002")), false);
            } else if (this.mendTimer.passedMs((long)(this.mendDelay.getValue() * 50.0))) {
                this.throwExpBottle();
                this.mendTimer.reset();
            }
        }
    }

    private boolean hasMendingEnchant(class_1799 stack) {
        try {
            return EnchantmentUtil.has((class_5321<class_1887>)class_1893.field_9101, stack);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void throwExpBottle() {
        if (mc.method_1562() == null || OyVey.switchManager == null) {
            return;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8287), AntiCheatModule.SwitchMode.INVENTORY, this);
        if (!lease.isUsable()) {
            return;
        }
        try {
            class_7202 prediction = ((AccessorClientLevel)ElytraFlyPlusModule.mc.field_1687).lalahack$getBlockStatePredictionHandler();
            try (class_7202 pending = prediction.method_41937();){
                mc.method_1562().method_52787((class_2596)new class_2886(class_1268.field_5808, prediction.method_41942(), this.serverYaw(), 88.0f));
                ElytraFlyPlusModule.mc.field_1724.method_6104(class_1268.field_5808);
            }
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    public static boolean isAutoElytraActive() {
        ElytraFlyPlusModule module = INSTANCE;
        return module != null && module.isEnabled() && module.mode.getValue() == Mode.NCP;
    }

    private void handleAutoElytraSwap() {
        if (!this.autoElytra.getValue().booleanValue() || ElytraFlyPlusModule.mc.field_1724 == null || ElytraFlyPlusModule.mc.field_1761 == null) {
            return;
        }
        if (ElytraFlyPlusModule.mc.field_1755 != null || ElytraFlyPlusModule.mc.field_1724.field_7512 != ElytraFlyPlusModule.mc.field_1724.field_7498) {
            return;
        }
        if (this.mode.getValue() != Mode.NCP) {
            return;
        }
        if (AutoArmorModule.INSTANCE != null && AutoArmorModule.INSTANCE.isEnabled() && AutoArmorModule.INSTANCE.autoElytra.getValue().booleanValue()) {
            return;
        }
        long delayMs = (long)Math.max(0, this.elytraDelay.getValue()) * 50L;
        if (!this.elytraTimer.passedMs(delayMs)) {
            return;
        }
        class_1799 worn = ElytraFlyPlusModule.mc.field_1724.method_6118(class_1304.field_6174);
        boolean wornElytra = ElytraFlyPlusModule.isUsableElytra(worn);
        if (wornElytra && ElytraFlyPlusModule.durabilityPercent(worn) > this.elytraThreshold.getValue()) {
            return;
        }
        int slot = this.findReplacementElytra();
        if (slot == -1) {
            return;
        }
        if (this.equipElytra(slot)) {
            this.elytraTimer.reset();
        }
    }

    private int findReplacementElytra() {
        return this.findUsableElytra(0, 36);
    }

    private boolean equipElytra(int inventorySlot) {
        if (ElytraFlyPlusModule.mc.field_1724 == null || ElytraFlyPlusModule.mc.field_1761 == null || ElytraFlyPlusModule.mc.field_1724.field_7512 != ElytraFlyPlusModule.mc.field_1724.field_7498) {
            return false;
        }
        int syncId = ElytraFlyPlusModule.mc.field_1724.field_7512.field_7763;
        if (inventorySlot >= 0 && inventorySlot < 9) {
            ElytraFlyPlusModule.mc.field_1761.method_2906(syncId, 6, inventorySlot, class_1713.field_7791, (class_1657)ElytraFlyPlusModule.mc.field_1724);
            return true;
        }
        if (inventorySlot >= 9 && inventorySlot < 36) {
            ElytraFlyPlusModule.mc.field_1761.method_2906(syncId, inventorySlot, 0, class_1713.field_7790, (class_1657)ElytraFlyPlusModule.mc.field_1724);
            ElytraFlyPlusModule.mc.field_1761.method_2906(syncId, 6, 0, class_1713.field_7790, (class_1657)ElytraFlyPlusModule.mc.field_1724);
            ElytraFlyPlusModule.mc.field_1761.method_2906(syncId, inventorySlot, 0, class_1713.field_7790, (class_1657)ElytraFlyPlusModule.mc.field_1724);
            return true;
        }
        return false;
    }

    private static boolean isUsableElytra(class_1799 stack) {
        return stack != null && stack.method_31574(class_1802.field_8833) && (!stack.method_7963() || stack.method_7919() < stack.method_7936() - 1);
    }

    private boolean isFlying() {
        if (ElytraFlyPlusModule.mc.field_1724 == null) {
            return false;
        }
        if (this.mode.getValue() == Mode.Grim) {
            return ElytraFlyPlusModule.mc.field_1724.method_6128() || this.hasElytraItem && !ElytraFlyPlusModule.mc.field_1724.method_24828();
        }
        return ElytraFlyPlusModule.mc.field_1724.method_6128();
    }

    private boolean hasElytraEquipped() {
        if (ElytraFlyPlusModule.mc.field_1724 == null) {
            return false;
        }
        return ElytraFlyPlusModule.mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833);
    }

    private boolean isJumping() {
        return ElytraFlyPlusModule.mc.field_1724.field_3913.field_54155.comp_3163() || ElytraFlyPlusModule.mc.field_1690.field_1903.method_1434();
    }

    private boolean isSneaking() {
        return ElytraFlyPlusModule.mc.field_1724.field_3913.field_54155.comp_3164() || ElytraFlyPlusModule.mc.field_1690.field_1832.method_1434();
    }

    private boolean isMoving() {
        class_241 input = ElytraFlyPlusModule.mc.field_1724.field_3913.method_3128();
        return Math.abs(input.field_1343) > 1.0E-5f || Math.abs(input.field_1342) > 1.0E-5f;
    }

    private boolean hasMovementInput() {
        return ElytraFlyPlusModule.mc.field_1690.field_1894.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1881.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1913.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1849.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1903.method_1434();
    }

    private boolean hasHorizontalMovementInput() {
        class_241 input = ElytraFlyPlusModule.mc.field_1724.field_3913.method_3128();
        return ElytraFlyPlusModule.mc.field_1690.field_1894.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1881.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1913.method_1434() || ElytraFlyPlusModule.mc.field_1690.field_1849.method_1434() || Math.abs(input.field_1343) > 1.0E-4f || Math.abs(input.field_1342) > 1.0E-4f;
    }

    private class_243 getForwardVector() {
        float yaw = ElytraFlyPlusModule.mc.field_1724.method_36454();
        float radians = -yaw * ((float)Math.PI / 180);
        float sin = class_3532.method_15374((double)radians);
        float cos = class_3532.method_15362((double)radians);
        return new class_243((double)sin, 0.0, (double)cos);
    }

    private double[] directionSpeed(double movementSpeed) {
        class_241 input = ElytraFlyPlusModule.mc.field_1724.field_3913.method_3128();
        float forward = input.field_1342;
        float side = input.field_1343;
        float yaw = ElytraFlyPlusModule.mc.field_1724.method_36454();
        if (forward != 0.0f) {
            if (side > 0.0f) {
                yaw += forward > 0.0f ? -45.0f : 45.0f;
            } else if (side < 0.0f) {
                yaw += forward > 0.0f ? 45.0f : -45.0f;
            }
            side = 0.0f;
            forward = forward > 0.0f ? 1.0f : -1.0f;
        }
        double sin = Math.sin(Math.toRadians(yaw + 90.0f));
        double cos = Math.cos(Math.toRadians(yaw + 90.0f));
        return new double[]{(double)forward * movementSpeed * cos + (double)side * movementSpeed * sin, (double)forward * movementSpeed * sin - (double)side * movementSpeed * cos};
    }

    private boolean hasSlowness() {
        return ElytraFlyPlusModule.mc.field_1724 != null && ElytraFlyPlusModule.mc.field_1724.method_6112(class_1294.field_5909) != null;
    }

    private double rampFloor() {
        return this.turtleState ? 0.0 : FlightRamp.initialSpeed(Math.min(this.startSpeed.getMax(), this.startSpeed.getValue()), this.targetSpeed.getValue());
    }

    private void resetSpeedBypass() {
        this.turtleState = this.hasSlowness();
        this.bypassSpeed = this.rampFloor();
        this.bypassLastNanos = System.nanoTime();
    }

    private void updateSpeedBypass() {
        this.switchAccelerationUnit();
        long now = System.nanoTime();
        double elapsedMs = (double)(now - this.bypassLastNanos) / 1000000.0;
        this.bypassLastNanos = now;
        if (this.mode.getValue() != Mode.NCP || !this.speedBypass.getValue().booleanValue() || !ElytraFlyPlusModule.mc.field_1724.method_6128()) {
            this.resetSpeedBypass();
            return;
        }
        boolean turtle = this.hasSlowness();
        if (turtle != this.turtleState) {
            this.turtleState = turtle;
            this.bypassSpeed = this.rampFloor();
            return;
        }
        if (!this.hasFlightAccelerationInput()) {
            return;
        }
        double target = Math.max(this.rampFloor(), Math.min(this.targetSpeed.getMax(), this.targetSpeed.getValue()));
        if (this.bypassSpeed >= target) {
            this.bypassSpeed = target;
            return;
        }
        if (elapsedMs <= 0.0) {
            return;
        }
        Setting<Double> rate = this.accelerationUnit.getValue() == AccelerationUnit.Milliseconds ? this.accelPerMs : this.accelPerSec;
        double acceleration = this.accelerationUnit.getValue().perMillisecond(Math.max(rate.getMin(), Math.min(rate.getMax(), rate.getValue())));
        this.bypassSpeed = FlightRamp.accelerateMillis(this.bypassSpeed, target, acceleration *= this.takeoffRamp.progress(), elapsedMs);
    }

    private void switchAccelerationUnit() {
        AccelerationUnit selected = this.accelerationUnit.getValue();
        if (selected == this.activeAccelerationUnit) {
            return;
        }
        Setting<Double> previous = this.activeAccelerationUnit == AccelerationUnit.Milliseconds ? this.accelPerMs : this.accelPerSec;
        Setting<Double> next = selected == AccelerationUnit.Milliseconds ? this.accelPerMs : this.accelPerSec;
        next.setValue(this.activeAccelerationUnit.convert(previous.getValue(), selected));
        this.activeAccelerationUnit = selected;
        this.bypassLastNanos = System.nanoTime();
    }

    private boolean hasFlightAccelerationInput() {
        return this.hasHorizontalMovementInput() || this.isJumping();
    }

    private double getSpeed() {
        return this.speedBypass.getValue() != false ? this.bypassSpeed : this.speed.getValue();
    }

    private int findUsableElytra(int from, int to) {
        if (ElytraFlyPlusModule.mc.field_1724 == null) {
            return -1;
        }
        int bestSlot = -1;
        double bestDurability = -1.0;
        for (int slot = from; slot < to; ++slot) {
            double durability;
            class_1799 stack = ElytraFlyPlusModule.mc.field_1724.method_31548().method_5438(slot);
            if (!ElytraFlyPlusModule.isUsableElytra(stack) || !((durability = ElytraFlyPlusModule.durabilityPercent(stack)) > bestDurability)) continue;
            bestDurability = durability;
            bestSlot = slot;
        }
        return bestSlot;
    }

    private int findItem(class_1792 item, int from, int to) {
        if (ElytraFlyPlusModule.mc.field_1724 == null) {
            return -1;
        }
        for (int slot = from; slot < to; ++slot) {
            class_1799 stack = ElytraFlyPlusModule.mc.field_1724.method_31548().method_5438(slot);
            if (stack.method_7960() || !stack.method_31574(item)) continue;
            return slot;
        }
        return -1;
    }

    private int countItem(class_1792 item) {
        int count = 0;
        for (int slot = 0; slot < 36; ++slot) {
            class_1799 stack = ElytraFlyPlusModule.mc.field_1724.method_31548().method_5438(slot);
            if (stack.method_7960() || !stack.method_31574(item)) continue;
            count += stack.method_7947();
        }
        return count;
    }

    private void clickSlot(int slot, int button, class_1713 actionType) {
        if (ElytraFlyPlusModule.mc.field_1761 == null || ElytraFlyPlusModule.mc.field_1724 == null) {
            return;
        }
        ElytraFlyPlusModule.mc.field_1761.method_2906(ElytraFlyPlusModule.mc.field_1724.field_7512.field_7763, slot, button, actionType, (class_1657)ElytraFlyPlusModule.mc.field_1724);
    }

    private static double durabilityPercent(class_1799 stack) {
        if (stack.method_7963() && stack.method_7936() > 0) {
            if (stack.method_7919() == stack.method_7936()) {
                return 100.0;
            }
            return (double)(stack.method_7936() - stack.method_7919()) / Math.max(0.1, (double)stack.method_7936()) * 100.0;
        }
        return 100.0;
    }

    private void log(String where, Throwable throwable) {
        System.out.println("[ElytraFly+] " + where + " error: " + String.valueOf(throwable));
    }

    public static enum Mode {
        Grim,
        NCP;

    }

    public static enum AccelerationUnit {
        Milliseconds(1.0),
        Seconds(1000.0);

        private final double milliseconds;

        private AccelerationUnit(double milliseconds) {
            this.milliseconds = milliseconds;
        }

        public double perMillisecond(double value) {
            return value / this.milliseconds;
        }

        public double convert(double value, AccelerationUnit destination) {
            return this.perMillisecond(value) * destination.milliseconds;
        }
    }

    private static final class FlightRamp {
        private static final int LAUNCH_TICKS = 10;
        private int ticks;
        private double launchSpeed;

        private FlightRamp() {
        }

        void reset() {
            this.ticks = 0;
            this.launchSpeed = 0.0;
        }

        boolean started() {
            return this.ticks != 0;
        }

        void advance(double actualHorizontalSpeed, double requestedSpeed) {
            if (this.ticks == 0) {
                this.launchSpeed = Math.min(Math.max(0.0, actualHorizontalSpeed), Math.max(0.0, requestedSpeed));
            }
            if (this.ticks < 10) {
                ++this.ticks;
            }
        }

        double progress() {
            return Math.max(0.0, Math.min(1.0, ((double)this.ticks - 1.0) / 9.0));
        }

        double horizontalLimit(double requestedSpeed) {
            double requested = Math.max(0.0, requestedSpeed);
            double baseline = Math.min(this.launchSpeed, requested);
            return baseline + (requested - baseline) * this.progress();
        }

        double climbLimit(double requestedClimb) {
            return Math.max(0.0, requestedClimb) * this.progress();
        }

        static double initialSpeed(double configuredInitialSpeed, double targetSpeed) {
            return Math.min(Math.max(0.0, configuredInitialSpeed), Math.max(0.0, targetSpeed));
        }

        static double accelerateMillis(double current, double target, double perMillisecond, double elapsedMs) {
            double elapsed = Math.max(0.0, Math.min(50.0, elapsedMs));
            return Math.min(Math.max(0.0, target), Math.max(0.0, current) + Math.max(0.0, perMillisecond) * elapsed);
        }
    }
}

