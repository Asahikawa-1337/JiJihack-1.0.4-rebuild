/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1671
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2848
 *  net.minecraft.class_2848$class_2849
 *  net.minecraft.class_2886
 *  net.minecraft.class_3532
 *  net.minecraft.class_7202
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.FireworkShooterRotationEvent;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoSpearModule;
import me.alpha432.oyvey.features.modules.misc.FollowerModule;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.movement.FireworkFlightRotation;
import me.alpha432.oyvey.util.movement.FlightAscentReset;
import mixin.entity.AccessorFireworkRocketEntity;
import mixin.render.AccessorClientLevel;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1671;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2848;
import net.minecraft.class_2886;
import net.minecraft.class_3532;
import net.minecraft.class_7202;

public class ElytraFlyModule
extends Module {
    private static ElytraFlyModule INSTANCE;
    public final Setting<Boolean> ncpControlRotation = this.bool("NCPControlRotation", true);
    public final Setting<Double> ncpHalfPitch = this.num("NCPHalfPitch", Double.valueOf(-45.0), Double.valueOf(-90.0), Double.valueOf(90.0), 1.0);
    public final Setting<Boolean> fireworkRotation = this.bool("FireworkRotation", true);
    public final Setting<Boolean> fireworkRotationOnlyUp = this.bool("FireworkRotationOnlyUp", true);
    public final Setting<Boolean> firework = this.bool("Firework", true);
    public final Setting<Boolean> fireworkOnlyUp = this.bool("FireworkOnlyUp", true);
    public final Setting<Double> fireworkDelay = this.num("FireworkDelay", Double.valueOf(200.0), Double.valueOf(200.0), Double.valueOf(10000.0), 50.0);
    public final Setting<UpMode> upMode = this.mode("UpMode", UpMode.Vanilla);
    public final Setting<Double> liftRate = this.num("LiftRate", Double.valueOf(0.04), Double.valueOf(0.005), Double.valueOf(0.2), 0.005);
    public final Setting<Double> upMultiplier = this.num("UpMultiplier", Double.valueOf(1.1), Double.valueOf(0.5), Double.valueOf(10.0), 0.1);
    public final Setting<Double> horizLoss = this.num("HorizLoss", Double.valueOf(0.5), Double.valueOf(0.0), Double.valueOf(2.0), 0.05);
    public final Setting<Double> downFactor = this.num("FallSpeed", Double.valueOf(10.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Double> speed = this.num("Speed", Double.valueOf(1.8000000000000003), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Bind> boostBind = this.key("BoostBind", Bind.none());
    public final Setting<Boolean> normalBoost = this.bool("NormalBoost", true);
    public final Setting<Double> normalStartSpeed = this.num("NormalStartSpeed", Double.valueOf(1.8000000000000003), Double.valueOf(0.1), Double.valueOf(5.0), 0.1);
    public final Setting<Double> normalBoostRate = this.num("NormalBypassRate", Double.valueOf(0.02), Double.valueOf(0.01), Double.valueOf(0.2), 0.01);
    public final Setting<Double> normalRateTime = this.num("NormalRateTime", Double.valueOf(10.0), Double.valueOf(10.0), Double.valueOf(1000.0), 10.0);
    public final Setting<Boolean> resetBoostOnAscent = this.bool("ResetBoostOnAscent", true);
    public final Setting<Long> ascentDelay = this.num("AscentDelay", Long.valueOf(100L), Long.valueOf(0L), Long.valueOf(500L), 10L);
    public final Setting<Boolean> slownessBypass = this.bool("SlownessBypass", true);
    public final Setting<Double> bypassStartSpeed = this.num("StartSpeed", Double.valueOf(0.4), Double.valueOf(0.1), Double.valueOf(5.0), 0.1);
    public final Setting<Double> bypassRate = this.num("BypassRate", Double.valueOf(0.02), Double.valueOf(0.01), Double.valueOf(0.2), 0.01);
    public final Setting<Double> rateTime = this.num("RateTime", Double.valueOf(10.0), Double.valueOf(10.0), Double.valueOf(1000.0), 10.0);
    public final Setting<Boolean> speedLimit = this.bool("SpeedLimit", true);
    public final Setting<Double> maxSpeed = this.num("MaxSpeed", Double.valueOf(7.3), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Double> maxSlowSpeed = this.num("MaxSlowSpeed", Double.valueOf(4.0), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Setting<Boolean> noDrag = this.bool("NoDrag", true);
    public final Setting<Double> sneakDownSpeed = this.num("DownSpeed", Double.valueOf(1.9000000000000001), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    private final Timer speedIncrementTimer = new Timer();
    private final Timer fireworkTimer = new Timer();
    private final FlightAscentReset ascentReset = new FlightAscentReset();
    private double pendingAscentSpeed = -1.0;
    private static final int FLIGHT_ROTATION_PRIORITY = 100;
    private float fireworkYaw;
    private float fireworkPitch;
    private final Timer ascentDelayTimer = new Timer();
    private boolean isAscending = false;
    private class_2338 gotoTarget;
    private float autoPilotYaw;
    private float autoPilotPitch;
    private double currentBoostSpeed;
    private boolean isBoostHeld;
    private boolean climbActive = false;

    public ElytraFlyModule() {
        super("ElytraFly", "ForeverHack Elytra flight.", Module.Category.MOVEMENT);
        INSTANCE = this;
        this.configureVisibility();
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        if (eventType == FireworkShooterRotationEvent.class) {
            return 1000;
        }
        return eventType == MoveEvent.class ? 1200 : 0;
    }

    private void configureVisibility() {
        this.ncpHalfPitch.setParent(this.ncpControlRotation);
        this.fireworkRotationOnlyUp.setParent(this.fireworkRotation);
        this.fireworkOnlyUp.setParent(this.firework);
        this.fireworkDelay.setParent(this.firework);
        this.liftRate.setVisibility(v -> this.upMode.getValue() == UpMode.Custom);
        this.upMultiplier.setVisibility(v -> this.upMode.getValue() == UpMode.Custom);
        this.horizLoss.setVisibility(v -> this.upMode.getValue() == UpMode.Custom);
        this.normalStartSpeed.setParent(this.normalBoost);
        this.normalBoostRate.setParent(this.normalBoost);
        this.normalRateTime.setParent(this.normalBoost);
        this.ascentDelay.setParent(this.resetBoostOnAscent);
        this.bypassStartSpeed.setParent(this.slownessBypass);
        this.bypassRate.setParent(this.slownessBypass);
        this.rateTime.setParent(this.slownessBypass);
        this.maxSpeed.setParent(this.speedLimit);
        this.maxSlowSpeed.setParent(this.speedLimit);
    }

    public static ElytraFlyModule getInstance() {
        return INSTANCE;
    }

    public void startGoto(class_2338 target) {
        if (target == null) {
            return;
        }
        this.gotoTarget = target.method_10062();
        this.enable();
    }

    public void stopGoto() {
        this.gotoTarget = null;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Override
    public void onEnable() {
        this.climbActive = false;
        this.resetBypassState();
        this.fireworkTimer.reset();
        if (!ElytraFlyModule.nullCheck()) {
            this.fireworkYaw = ElytraFlyModule.mc.field_1724.method_36454();
            this.fireworkPitch = ElytraFlyModule.mc.field_1724.method_36455();
        }
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Override
    public void onDisable() {
        this.gotoTarget = null;
        this.climbActive = false;
        this.resetBypassState();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    public String getInfo() {
        return this.gotoTarget != null ? "AutoPilot" : this.upMode.getValue().name();
    }

    @Override
    public String getDisplayInfo() {
        return this.getInfo();
    }

    private boolean isAscentSuppressed() {
        return this.resetBoostOnAscent.getValue() != false && this.isAscending && !this.hasSlownessEffect() && !this.ascentDelayTimer.passedMs(this.ascentDelay.getValue());
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        boolean isClimbing;
        if (ElytraFlyModule.nullCheck()) {
            return;
        }
        this.handleAscentSpeedReset(ElytraFlyModule.mc.field_1690.field_1903.method_1434() && !ElytraFlyModule.mc.field_1690.field_1832.method_1434());
        this.handleAutoPilot();
        this.handleNcpMode();
        double motionDistance = Math.hypot(ElytraFlyModule.mc.field_1724.method_18798().field_1352, ElytraFlyModule.mc.field_1724.method_18798().field_1350);
        boolean suppressed = this.isAscentSuppressed();
        boolean jumping = ElytraFlyModule.mc.field_1690.field_1903.method_1434() && !suppressed;
        boolean forward = ElytraFlyModule.mc.field_1690.field_1894.method_1434();
        float pitch = ElytraFlyModule.mc.field_1724.method_36455();
        boolean bl = isClimbing = this.isFallFlying() && jumping && forward && pitch < 0.0f && motionDistance > 0.05;
        if (isClimbing) {
            this.climbActive = true;
        }
        if (this.climbActive && !jumping) {
            if (this.isBoostHeld()) {
                this.isBoostHeld = false;
            }
            this.climbActive = false;
        }
        this.updateBoostLogic(jumping && forward);
        this.handleAutomaticFirework();
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        double limitValue;
        float f;
        if (ElytraFlyModule.nullCheck() || !this.isElytraEquipped() || !ElytraFlyModule.mc.field_1724.method_6128()) {
            return;
        }
        boolean suppressed = this.isAscentSuppressed();
        boolean jumping = ElytraFlyModule.mc.field_1690.field_1903.method_1434() && !suppressed;
        boolean sneaking = ElytraFlyModule.mc.field_1690.field_1832.method_1434();
        boolean forward = ElytraFlyModule.mc.field_1690.field_1894.method_1434();
        boolean autoPilot = this.gotoTarget != null;
        class_243 velocity = ElytraFlyModule.mc.field_1724.method_18798();
        double x = velocity.field_1352;
        double y = velocity.field_1351;
        double z = velocity.field_1350;
        double ascentSpeed = this.pendingAscentSpeed;
        this.pendingAscentSpeed = -1.0;
        if (ascentSpeed >= 0.0) {
            double[] limited = FlightAscentReset.limitHorizontal(x, z, ascentSpeed);
            x = limited[0];
            z = limited[1];
        }
        double movementSpeed = this.getEffectiveNcpSpeed();
        boolean rocketRotation = this.canApplyFireworkRotation();
        float effectivePitch = rocketRotation ? this.fireworkPitch : (autoPilot ? this.autoPilotPitch : (jumping && forward ? this.ncpHalfPitch.getValue().floatValue() : ElytraFlyModule.mc.field_1724.method_36455()));
        float effectiveYaw = rocketRotation ? this.fireworkYaw : (autoPilot ? this.autoPilotYaw : (OyVey.rotationManager != null && OyVey.rotationManager.isRotating() ? OyVey.rotationManager.getServerYaw() : ElytraFlyModule.mc.field_1724.method_36454()));
        class_243 look = ElytraFlyModule.rotationVector(effectivePitch, effectiveYaw);
        double lookDistance = Math.sqrt(look.field_1352 * look.field_1352 + look.field_1350 * look.field_1350);
        double motionDistance = Math.sqrt(x * x + z * z);
        if (!autoPilot) {
            if (sneaking) {
                y = -this.sneakDownSpeed.getValue().doubleValue();
            } else if (!jumping) {
                y = -3.0E-11 * this.downFactor.getValue();
            }
        }
        if (jumping && !autoPilot && (f = effectivePitch * ((float)Math.PI / 180)) < 0.0f && lookDistance > 0.0) {
            boolean isCustom = this.upMode.getValue() == UpMode.Custom;
            double rate = isCustom ? this.liftRate.getValue() : 0.04;
            double upMult = isCustom ? this.upMultiplier.getValue() : 3.2;
            double loss = isCustom ? this.horizLoss.getValue() : 1.0;
            double i = motionDistance * (double)(-class_3532.method_15374((double)f)) * rate;
            x -= look.field_1352 * i / lookDistance * loss;
            y += i * upMult;
            z -= look.field_1350 * i / lookDistance * loss;
        }
        if (lookDistance > 0.0) {
            x += (look.field_1352 / lookDistance * motionDistance - x) * 0.1;
            z += (look.field_1350 / lookDistance * motionDistance - z) * 0.1;
        }
        if (!jumping) {
            if (autoPilot) {
                x = -Math.sin(Math.toRadians(this.autoPilotYaw)) * movementSpeed;
                z = Math.cos(Math.toRadians(this.autoPilotYaw)) * movementSpeed;
            } else {
                double[] direction = this.flightDirectionSpeed(movementSpeed, effectiveYaw, rocketRotation);
                x = direction[0];
                z = direction[1];
            }
        }
        if (!this.noDrag.getValue().booleanValue()) {
            y *= 0.99;
            x *= 0.98;
            z *= 0.99;
        }
        double horizontal = Math.sqrt(x * x + z * z);
        if (this.speedLimit.getValue().booleanValue() && horizontal > (limitValue = (this.hasSlownessEffect() ? this.maxSlowSpeed.getValue() : this.maxSpeed.getValue()).doubleValue())) {
            x *= limitValue / horizontal;
            z *= limitValue / horizontal;
        }
        if (ascentSpeed >= 0.0) {
            double[] limited = FlightAscentReset.limitHorizontal(x, z, ascentSpeed);
            x = limited[0];
            z = limited[1];
        }
        class_243 movement = new class_243(x, y, z);
        ElytraFlyModule.mc.field_1724.method_18799(movement);
        event.setVec(movement);
    }

    private void handleNcpMode() {
        if (!this.isElytraEquipped()) {
            return;
        }
        if (!ElytraFlyModule.mc.field_1724.method_6128() && !ElytraFlyModule.mc.field_1724.method_24828() && ElytraFlyModule.mc.field_1724.method_18798().field_1351 < -0.1 && ElytraFlyModule.mc.field_1724.field_6017 > (double)0.2f && this.gotoTarget == null && !ElytraFlyModule.mc.field_1690.field_1832.method_1434()) {
            this.startFallFlying(true);
        }
        if (this.gotoTarget == null && this.fireworkRotation.getValue().booleanValue()) {
            if (this.shouldApplyFireworkRotation()) {
                this.updateFireworkRotation();
                if (OyVey.rotationManager != null) {
                    OyVey.rotationManager.sync(new Angles(this.fireworkYaw, this.fireworkPitch), 100, () -> {}, AntiCheatModule.RotateMode.ONTICK, this, () -> this.isEnabled() && !ElytraFlyModule.nullCheck() && this.shouldApplyFireworkRotation());
                }
            } else if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
            return;
        }
        if (this.ncpControlRotation.getValue().booleanValue() && ElytraFlyModule.mc.field_1724.method_6128() && this.gotoTarget == null) {
            if (ElytraFlyModule.mc.field_1690.field_1903.method_1434() && ElytraFlyModule.mc.field_1690.field_1894.method_1434() && !this.isAscentSuppressed()) {
                this.requestRotation(ElytraFlyModule.mc.field_1724.method_36454(), this.ncpHalfPitch.getValue().floatValue(), 100);
            } else if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
        } else if (this.gotoTarget == null && OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    private void handleAutoPilot() {
        if (this.gotoTarget == null) {
            return;
        }
        class_243 target = class_243.method_24953((class_2382)this.gotoTarget);
        class_243 position = ElytraFlyModule.mc.field_1724.method_73189();
        if (position.method_1022(target) < 2.0) {
            this.gotoTarget = null;
            ElytraFlyModule.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)"[AutoPilot] Destination reached."), false);
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
            return;
        }
        double x = target.field_1352 - position.field_1352;
        double y = target.field_1351 - position.field_1351;
        double z = target.field_1350 - position.field_1350;
        double horizontal = Math.sqrt(x * x + z * z);
        this.autoPilotYaw = (float)Math.toDegrees(Math.atan2(z, x)) - 90.0f;
        this.autoPilotPitch = (float)(-Math.toDegrees(Math.atan2(y, horizontal)));
        if (!this.isElytraEquipped()) {
            return;
        }
        if (!ElytraFlyModule.mc.field_1724.method_6128()) {
            if (ElytraFlyModule.mc.field_1724.method_24828()) {
                ElytraFlyModule.mc.field_1724.method_6043();
            } else {
                this.startFallFlying(true);
            }
        }
        if (ElytraFlyModule.mc.field_1724.method_6128()) {
            this.requestRotation(this.autoPilotYaw, this.autoPilotPitch, 100);
        }
    }

    private void startFallFlying(boolean setClientFlag) {
        ElytraFlyModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2848((class_1297)ElytraFlyModule.mc.field_1724, class_2848.class_2849.field_12982));
        if (setClientFlag) {
            ElytraFlyModule.mc.field_1724.method_23669();
        }
    }

    private boolean shouldApplyFireworkRotation() {
        if (ElytraFlyModule.nullCheck() || this.gotoTarget != null || !this.isElytraEquipped()) {
            return false;
        }
        FollowerModule follower = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(FollowerModule.class);
        boolean jumpEffective = ElytraFlyModule.mc.field_1690.field_1903.method_1434() && !this.isAscentSuppressed();
        return FireworkFlightRotation.shouldRotate(this.fireworkRotation.getValue(), this.isFallFlying(), this.fireworkRotationOnlyUp.getValue(), follower != null && follower.isEnabled(), jumpEffective, ElytraFlyModule.mc.field_1690.field_1832.method_1434());
    }

    private boolean canApplyFireworkRotation() {
        return this.shouldApplyFireworkRotation() && (OyVey.rotationManager == null || !OyVey.rotationManager.hasHigherPriorityActive(100));
    }

    private void updateFireworkRotation() {
        FireworkFlightRotation.Heading heading = FireworkFlightRotation.heading(ElytraFlyModule.mc.field_1724.method_36454(), this.fireworkYaw, this.fireworkPitch, ElytraFlyModule.mc.field_1690.field_1894.method_1434(), ElytraFlyModule.mc.field_1690.field_1881.method_1434(), ElytraFlyModule.mc.field_1690.field_1913.method_1434(), ElytraFlyModule.mc.field_1690.field_1849.method_1434(), ElytraFlyModule.mc.field_1690.field_1903.method_1434() && !this.isAscentSuppressed(), ElytraFlyModule.mc.field_1690.field_1832.method_1434());
        this.fireworkYaw = heading.yaw();
        this.fireworkPitch = heading.pitch();
    }

    @Subscribe
    public void onFireworkRotation(FireworkShooterRotationEvent event) {
        if (ElytraFlyModule.nullCheck() || event.shooter != ElytraFlyModule.mc.field_1724 || !this.canApplyFireworkRotation()) {
            return;
        }
        this.updateFireworkRotation();
        event.yaw = this.fireworkYaw;
        event.pitch = this.fireworkPitch;
        event.cancel();
    }

    private double[] flightDirectionSpeed(double movementSpeed, float yaw, boolean rocketRotation) {
        return rocketRotation ? FireworkFlightRotation.horizontal(movementSpeed, yaw, this.isMoving()) : this.directionSpeed(movementSpeed, yaw);
    }

    private void handleAutomaticFirework() {
        if (!this.firework.getValue().booleanValue() || ElytraFlyModule.nullCheck() || !this.isFallFlying() || !this.isElytraEquipped() || ElytraFlyModule.mc.field_1755 != null || ElytraFlyModule.mc.field_1724.method_6115()) {
            return;
        }
        if (this.fireworkOnlyUp.getValue().booleanValue() && (!ElytraFlyModule.mc.field_1690.field_1903.method_1434() || this.isAscentSuppressed() || ElytraFlyModule.mc.field_1690.field_1832.method_1434())) {
            return;
        }
        if (!this.fireworkTimer.passedMs(this.fireworkDelay.getValue().longValue())) {
            return;
        }
        for (class_1297 entity : ElytraFlyModule.mc.field_1687.method_18112()) {
            class_1671 rocket;
            if (!(entity instanceof class_1671) || (rocket = (class_1671)entity).method_31481() || ((AccessorFireworkRocketEntity)rocket).lalahack$getAttachedEntity() != ElytraFlyModule.mc.field_1724) continue;
            return;
        }
        if (this.useFirework()) {
            this.fireworkTimer.reset();
        }
    }

    private boolean useFirework() {
        if (ElytraFlyModule.mc.field_1724.method_6047().method_31574(class_1802.field_8639)) {
            this.sendFireworkPacket();
            return true;
        }
        if (OyVey.switchManager == null) {
            return false;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8639), AntiCheatModule.SwitchMode.INVENTORY, this);
        if (!lease.isUsable()) {
            return false;
        }
        try {
            this.sendFireworkPacket();
            boolean bl = true;
            return bl;
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private void sendFireworkPacket() {
        boolean rotate = this.canApplyFireworkRotation();
        if (rotate) {
            this.updateFireworkRotation();
        }
        float yaw = rotate ? this.fireworkYaw : this.serverYaw();
        float pitch = rotate ? this.fireworkPitch : this.serverPitch();
        class_7202 prediction = ((AccessorClientLevel)ElytraFlyModule.mc.field_1687).lalahack$getBlockStatePredictionHandler();
        try (class_7202 ignored = prediction.method_41937();){
            ElytraFlyModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2886(class_1268.field_5808, prediction.method_41942(), yaw, pitch));
        }
    }

    private void resetBypassState() {
        this.currentBoostSpeed = this.speed.getValue();
        this.isBoostHeld = false;
        this.speedIncrementTimer.reset();
        this.ascentReset.reset();
        this.pendingAscentSpeed = -1.0;
        this.isAscending = false;
        this.ascentDelayTimer.reset();
    }

    private void handleAscentSpeedReset(boolean upwardCommand) {
        boolean ascending;
        if (this.hasSlownessEffect()) {
            this.pendingAscentSpeed = -1.0;
            this.isAscending = false;
            return;
        }
        boolean bl = ascending = this.resetBoostOnAscent.getValue() != false && this.gotoTarget == null && this.isElytraEquipped() && this.isFallFlying() && upwardCommand;
        if (!ascending) {
            this.pendingAscentSpeed = -1.0;
            this.isAscending = false;
            return;
        }
        if (!this.isAscending) {
            boolean spearBoostActive;
            this.isAscending = true;
            this.ascentDelayTimer.reset();
            AutoSpearModule spear = AutoSpearModule.getInstance();
            boolean bl2 = spearBoostActive = spear != null && spear.isBoosting();
            this.currentBoostSpeed = spearBoostActive ? Math.min(this.bypassStartSpeed.getValue(), this.speed.getValue()) : (this.normalBoost.getValue() != false ? this.normalStartSpeed.getValue().doubleValue() : this.speed.getValue().doubleValue());
            this.pendingAscentSpeed = this.currentBoostSpeed;
            this.speedIncrementTimer.reset();
        }
    }

    private boolean hasSlownessEffect() {
        return ElytraFlyModule.mc.field_1724 != null && ElytraFlyModule.mc.field_1724.method_6112(class_1294.field_5909) != null;
    }

    private void requestRotation(float yaw, float pitch, int priority) {
        if (OyVey.rotationManager == null) {
            return;
        }
        OyVey.rotationManager.sync(new Angles(yaw, pitch), priority, () -> {}, AntiCheatModule.RotateMode.ONTICK, this, () -> this.isEnabled() && !ElytraFlyModule.nullCheck());
    }

    private boolean isElytraEquipped() {
        return ElytraFlyModule.mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833);
    }

    public boolean isFallFlying() {
        if (ElytraFlyModule.nullCheck()) {
            return false;
        }
        return ElytraFlyModule.mc.field_1724.method_6128();
    }

    private boolean isMoving() {
        class_241 input = ElytraFlyModule.mc.field_1724.field_3913.method_3128();
        return Math.abs(input.field_1343) > 1.0E-5f || Math.abs(input.field_1342) > 1.0E-5f;
    }

    private boolean isBoostHeld() {
        Bind bind = this.boostBind.getValue();
        return bind != null && !bind.isEmpty() && bind.isDown();
    }

    private void updateBoostLogic(boolean pauseIncrement) {
        long intervalParam;
        boolean useNormalBoost;
        AutoSpearModule spear = AutoSpearModule.getInstance();
        boolean spearBoostActive = spear != null && spear.isBoosting();
        boolean hasSlowness = this.hasSlownessEffect();
        boolean bindHeld = this.isBoostHeld();
        boolean useSlownessBoost = hasSlowness && this.slownessBypass.getValue() != false;
        boolean bl = useNormalBoost = !hasSlowness && this.normalBoost.getValue() != false;
        if (!(spearBoostActive || bindHeld && (useSlownessBoost || useNormalBoost))) {
            this.isBoostHeld = false;
            this.speedIncrementTimer.reset();
            return;
        }
        double startSpeedParam = useSlownessBoost || spearBoostActive ? this.bypassStartSpeed.getValue() : this.normalStartSpeed.getValue();
        double rateParam = useSlownessBoost || spearBoostActive ? this.bypassRate.getValue() : this.normalBoostRate.getValue();
        long l = intervalParam = useSlownessBoost || spearBoostActive ? this.rateTime.getValue().longValue() : this.normalRateTime.getValue().longValue();
        if (!this.isBoostHeld) {
            this.isBoostHeld = true;
            this.currentBoostSpeed = useSlownessBoost || spearBoostActive ? Math.min(startSpeedParam, this.speed.getValue()) : startSpeedParam;
            this.speedIncrementTimer.reset();
            return;
        }
        if (pauseIncrement) {
            this.speedIncrementTimer.reset();
            return;
        }
        double maxTargetSpeed = spearBoostActive || useSlownessBoost ? (this.speedLimit.getValue() != false ? this.maxSlowSpeed.getValue() : 10.0) : (useNormalBoost ? (this.speedLimit.getValue() != false ? this.maxSpeed.getValue() : 10.0) : this.speed.getValue());
        if (this.currentBoostSpeed >= maxTargetSpeed) {
            this.currentBoostSpeed = maxTargetSpeed;
            this.speedIncrementTimer.reset();
            return;
        }
        long intervalMs = Math.max(1L, intervalParam);
        long elapsedMs = this.speedIncrementTimer.getPassedTimeMs();
        if (elapsedMs < intervalMs) {
            return;
        }
        long increments = elapsedMs / intervalMs;
        this.currentBoostSpeed = Math.min(maxTargetSpeed, this.currentBoostSpeed + rateParam * (double)increments);
        this.speedIncrementTimer.setMs(elapsedMs % intervalMs);
    }

    private double getEffectiveNcpSpeed() {
        boolean useNormalBoost;
        AutoSpearModule spear = AutoSpearModule.getInstance();
        boolean spearBoostActive = spear != null && spear.isBoosting();
        boolean hasSlowness = this.hasSlownessEffect();
        boolean bindHeld = this.isBoostHeld();
        boolean useSlownessBoost = hasSlowness && this.slownessBypass.getValue() != false;
        boolean bl = useNormalBoost = !hasSlowness && this.normalBoost.getValue() != false;
        if (spearBoostActive || bindHeld && (useSlownessBoost || useNormalBoost)) {
            return this.currentBoostSpeed;
        }
        if (useSlownessBoost) {
            return Math.min(this.bypassStartSpeed.getValue(), this.speed.getValue());
        }
        return this.speed.getValue();
    }

    private static class_243 rotationVector(float pitch, float yaw) {
        float pitchRadians = pitch * ((float)Math.PI / 180);
        float yawRadians = -yaw * ((float)Math.PI / 180);
        float cosYaw = class_3532.method_15362((double)yawRadians);
        float sinYaw = class_3532.method_15374((double)yawRadians);
        float cosPitch = class_3532.method_15362((double)pitchRadians);
        float sinPitch = class_3532.method_15374((double)pitchRadians);
        return new class_243((double)(sinYaw * cosPitch), (double)(-sinPitch), (double)(cosYaw * cosPitch));
    }

    private double[] directionSpeed(double movementSpeed, float yaw) {
        class_241 input = ElytraFlyModule.mc.field_1724.field_3913.method_3128();
        float forward = input.field_1342;
        float side = input.field_1343;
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

    private float serverYaw() {
        return OyVey.rotationManager == null ? ElytraFlyModule.mc.field_1724.method_36454() : OyVey.rotationManager.getServerYaw();
    }

    private float serverPitch() {
        return OyVey.rotationManager == null ? ElytraFlyModule.mc.field_1724.method_36455() : OyVey.rotationManager.getServerPitch();
    }

    public static enum UpMode {
        Vanilla,
        Custom;

    }
}

