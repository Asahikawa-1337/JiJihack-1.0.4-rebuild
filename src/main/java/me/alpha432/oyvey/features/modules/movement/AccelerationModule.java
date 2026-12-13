/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2664
 *  net.minecraft.class_2708
 *  net.minecraft.class_746
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.player.NoEffectModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.chat.ChatUtil;
import me.alpha432.oyvey.util.chat.SimpleSignature;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_124;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2664;
import net.minecraft.class_2708;
import net.minecraft.class_746;

public class AccelerationModule
extends Module {
    private static final double CRYSTAL_EFFECT_RADIUS_SQR = 144.0;
    private static final double KNOCKBACK_EPSILON_SQR = 1.0E-6;
    private static final double SPEED_EPSILON = 1.0E-6;
    private static final DecimalFormat DF = new DecimalFormat("0.00");
    private static final int DEBUG_SIG = 707809;
    private static AccelerationModule INSTANCE;
    public final Setting<Boolean> stop = this.bool("Stop", true);
    public final Setting<Boolean> move = this.bool("Move", true);
    public final Setting<Boolean> air = this.bool("Air", true);
    public final Setting<Boolean> damageBoost = this.bool("DamageBoost", true);
    public final Setting<Double> boostSpeed = this.num("BoostSpeed", Double.valueOf(0.53), Double.valueOf(0.0), Double.valueOf(2.0), 0.01);
    public final Setting<Double> boostFactor = this.num("BoostFactor", Double.valueOf(0.04), Double.valueOf(0.01), Double.valueOf(1.0), 0.01);
    public final Setting<Long> boostDelay = this.num("BoostDelay", Long.valueOf(200L), Long.valueOf(0L), Long.valueOf(2000L), 25L);
    public final Setting<Boolean> distanceFix = this.bool("DistanceFix", true);
    public final Setting<Boolean> paperKbFix = this.bool("PaperKBFix", true);
    public final Setting<Boolean> lagCoolDown = this.bool("LagCoolDown", true);
    public final Setting<Double> coolDownTime = this.num("CoolDownTime", Double.valueOf(3000.0), Double.valueOf(0.0), Double.valueOf(5000.0), 50.0);
    public final Setting<Integer> lagbackThreshold = this.num("LagbackCount", 3, 1, 10);
    public final Setting<Long> lagbackWindow = this.num("LagbackWindow", Long.valueOf(1000L), Long.valueOf(200L), Long.valueOf(5000L), 100L);
    public final Setting<Boolean> debug = this.bool("Debug", true);
    private BoostPhase boostPhase = BoostPhase.IDLE;
    private double currentBoost;
    private volatile class_2664 lastBoostPacket;
    private final Timer lagTimer = new Timer();
    private final Timer lagBackCooldownTimer = new Timer();
    private final Timer boostCooldownTimer = new Timer();
    private final Deque<Long> lagbackHistory = new ArrayDeque<Long>();

    public AccelerationModule() {
        super("Acceleration", "Makes you strafe", Module.Category.MOVEMENT);
        INSTANCE = this;
        this.boostSpeed.setParent(this.damageBoost);
        this.boostFactor.setParent(this.damageBoost);
        this.boostDelay.setParent(this.damageBoost);
        this.distanceFix.setParent(this.damageBoost);
        this.paperKbFix.setParent(this.damageBoost);
        this.lagCoolDown.setParent(this.damageBoost);
        this.coolDownTime.setParent(this.lagCoolDown);
        this.lagbackThreshold.setParent(this.lagCoolDown);
        this.lagbackWindow.setParent(this.lagCoolDown);
        this.boostSpeed.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded());
        this.boostFactor.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded());
        this.boostDelay.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded());
        this.distanceFix.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded());
        this.paperKbFix.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded());
        this.lagCoolDown.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded());
        this.coolDownTime.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded() && this.lagCoolDown.getValue() != false && this.lagCoolDown.isExpanded());
        this.lagbackThreshold.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded() && this.lagCoolDown.getValue() != false && this.lagCoolDown.isExpanded());
        this.lagbackWindow.setVisibility(v -> this.damageBoost.getValue() != false && this.damageBoost.isExpanded() && this.lagCoolDown.getValue() != false && this.lagCoolDown.isExpanded());
        this.lagTimer.reset();
        this.lagBackCooldownTimer.setMs(System.currentTimeMillis() - 100000L);
        this.boostCooldownTimer.setMs(System.currentTimeMillis() - 100000L);
    }

    public static AccelerationModule getInstance() {
        return INSTANCE;
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        if (eventType == PacketEvent.Receive.class) {
            return 100;
        }
        return eventType == MoveEvent.class ? 1000 : 0;
    }

    @Override
    public void onEnable() {
        this.resetDamageBoost();
        this.lagTimer.reset();
        this.lagbackHistory.clear();
        this.lagBackCooldownTimer.setMs(System.currentTimeMillis() - 100000L);
        this.boostCooldownTimer.setMs(System.currentTimeMillis() - 100000L);
    }

    @Override
    public void onDisable() {
        this.resetDamageBoost();
        this.lastBoostPacket = null;
        this.lagbackHistory.clear();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AccelerationModule.nullCheck() || !this.damageBoost.getValue().booleanValue()) {
            this.resetDamageBoost();
            return;
        }
        if (this.isLagCoolingDown()) {
            this.resetDamageBoost();
            return;
        }
        if (this.boostPhase == BoostPhase.IDLE) {
            return;
        }
        double baseSpeed = this.getBaseSpeed(AccelerationModule.mc.field_1724);
        switch (this.boostPhase.ordinal()) {
            case 1: {
                this.currentBoost += this.boostFactor.getValue().doubleValue();
                if (!(this.currentBoost >= this.boostSpeed.getValue())) break;
                this.currentBoost = this.boostSpeed.getValue();
                this.boostPhase = BoostPhase.DECAYING;
                break;
            }
            case 2: {
                this.currentBoost -= this.boostFactor.getValue().doubleValue();
                if (!(this.currentBoost <= baseSpeed + 1.0E-6)) break;
                this.resetDamageBoost();
                break;
            }
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        this.lagTimer.reset();
        if (event.getPacket() instanceof class_2708) {
            long now = System.currentTimeMillis();
            long window = this.lagbackWindow.getValue();
            while (!this.lagbackHistory.isEmpty() && now - this.lagbackHistory.peekFirst() > window) {
                this.lagbackHistory.pollFirst();
            }
            this.lagbackHistory.addLast(now);
            int currentCount = this.lagbackHistory.size();
            if (this.debug.getValue().booleanValue()) {
                this.sendDebug("Lagback packet received. Window count: " + currentCount + "/" + String.valueOf(this.lagbackThreshold.getValue()));
            }
            if (currentCount >= this.lagbackThreshold.getValue()) {
                this.lagBackCooldownTimer.reset();
                this.lagbackHistory.clear();
                if (this.damageBoost.getValue().booleanValue() && this.lagCoolDown.getValue().booleanValue()) {
                    this.resetDamageBoost();
                    if (this.debug.getValue().booleanValue()) {
                        this.sendDebug(String.valueOf(class_124.field_1061) + "Lagback threshold exceeded! Cooldown triggered for " + String.valueOf(this.coolDownTime.getValue()) + "ms");
                    }
                }
            }
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2664) {
            class_2664 explosion = (class_2664)class_25962;
            this.processExplosion(explosion, "PacketReceive");
        }
    }

    public static void onDistanceFixExplosion(class_2664 explosion) {
        AccelerationModule module;
        block3: {
            block2: {
                module = INSTANCE;
                if (module == null || !module.isEnabled()) break block2;
                if (!module.nullCheck()) break block3;
            }
            return;
        }
        module.processExplosion(explosion, "DistanceFix");
    }

    public void processExplosion(class_2664 explosion, String source) {
        boolean hasValidKnockback;
        boolean isDelayBlocked;
        if (!this.damageBoost.getValue().booleanValue() || AccelerationModule.nullCheck()) {
            return;
        }
        boolean coolingDown = this.isLagCoolingDown();
        double distSqr = AccelerationModule.mc.field_1724.method_73189().method_1025(explosion.comp_2883());
        double dist = Math.sqrt(distSqr);
        long delay = this.boostDelay.getValue();
        boolean bl = isDelayBlocked = delay > 0L && !this.boostCooldownTimer.passedMs(delay);
        if (this.distanceFix.getValue().booleanValue() && distSqr > 144.0) {
            if (this.debug.getValue().booleanValue()) {
                this.sendDebug("[" + source + "] Dist: " + DF.format(dist) + "m => BLOCKED (DistanceFix: > 12m)");
            }
            return;
        }
        Optional<class_243> knockbackOpt = explosion.comp_2884();
        boolean hasKnockbackOpt = knockbackOpt.isPresent();
        class_243 kbVec = knockbackOpt.orElse(class_243.field_1353);
        double kbLenSqr = kbVec.method_1027();
        boolean isPaperKbBypass = this.paperKbFix.getValue() != false && dist <= 6.0;
        boolean bl2 = hasValidKnockback = hasKnockbackOpt && kbLenSqr > 1.0E-6 || isPaperKbBypass;
        if (this.debug.getValue().booleanValue()) {
            String kbInfo = hasKnockbackOpt ? "present (len=" + DF.format(Math.sqrt(kbLenSqr)) + ")" : "EMPTY";
            Object status = "OK";
            if (coolingDown) {
                status = "BLOCKED (LagCooldown active)";
            } else if (isDelayBlocked) {
                status = "BLOCKED (Delay: " + (delay - this.boostCooldownTimer.getPassedTimeMs()) + "ms left)";
            } else if (!hasValidKnockback) {
                status = "BLOCKED (No Knockback)";
            } else if (isPaperKbBypass && kbLenSqr <= 1.0E-6) {
                status = "OK (PaperKBFix Bypass)";
            }
            this.sendDebug("[" + source + "] Dist: " + DF.format(dist) + "m | KB: " + kbInfo + " => " + (String)status);
        }
        if (coolingDown || isDelayBlocked || !hasValidKnockback) {
            return;
        }
        this.boostCooldownTimer.reset();
        this.queueDamageBoost(explosion);
    }

    private void sendDebug(String message) {
        ChatUtil.sendClientSideMessage((class_2561)class_2561.method_43470((String)("[Acc-Debug] " + message)).method_27692(class_124.field_1080), SimpleSignature.fromInt(707809));
    }

    public double getCurrentSpeed() {
        if (!this.isEnabled()) {
            return this.getBaseSpeed(AccelerationModule.mc.field_1724);
        }
        return this.isBoosting() ? this.currentBoost : this.getBaseSpeed(AccelerationModule.mc.field_1724);
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        boolean boosting;
        if (AccelerationModule.nullCheck()) {
            return;
        }
        class_746 player = AccelerationModule.mc.field_1724;
        if (player.method_5715() || player.method_31549().field_7479 || event.isStop()) {
            return;
        }
        if (!this.air.getValue().booleanValue() && !player.method_24828()) {
            return;
        }
        class_241 input = player.field_3913.method_3128();
        boolean moving = Math.abs(input.field_1343) > 1.0E-5f || Math.abs(input.field_1342) > 1.0E-5f;
        boolean bl = boosting = this.isBoosting() && !this.isLagCoolingDown();
        if ((this.move.getValue().booleanValue() || boosting) && moving && !this.shouldSkipMovement(player)) {
            float lenSqr = input.field_1343 * input.field_1343 + input.field_1342 * input.field_1342;
            float factor = lenSqr > 1.0f ? (float)(1.0 / Math.sqrt(lenSqr)) : 1.0f;
            float normX = input.field_1343 * factor;
            float normY = input.field_1342 * factor;
            double speed = boosting ? this.currentBoost : this.getBaseSpeed(player);
            double yaw = Math.toRadians(player.method_36454());
            double x = (double)normY * -Math.sin(yaw) + (double)normX * Math.cos(yaw);
            double z = (double)normY * Math.cos(yaw) + (double)normX * Math.sin(yaw);
            class_243 accelerated = new class_243(x * speed, player.method_18798().field_1351, z * speed);
            player.method_18799(accelerated);
            event.setVec(accelerated);
        }
        if (this.hasMovementKeys(player) || !this.stop.getValue().booleanValue()) {
            return;
        }
        player.method_18800(0.0, player.method_18798().field_1351, 0.0);
    }

    private boolean isLagCoolingDown() {
        if (!this.damageBoost.getValue().booleanValue() || !this.lagCoolDown.getValue().booleanValue()) {
            return false;
        }
        long cd = this.coolDownTime.getValue().longValue();
        boolean isLagBacked = !this.lagBackCooldownTimer.passedMs(cd);
        boolean isServerLagging = this.lagTimer.passedMs(1000L);
        return isLagBacked || isServerLagging;
    }

    private void queueDamageBoost(class_2664 packet) {
        if (this.lastBoostPacket == packet) {
            return;
        }
        this.lastBoostPacket = packet;
        mc.execute(this::beginDamageBoost);
    }

    private void beginDamageBoost() {
        if (!this.isEnabled() || !this.damageBoost.getValue().booleanValue() || AccelerationModule.nullCheck() || this.isLagCoolingDown()) {
            return;
        }
        double baseSpeed = this.getBaseSpeed(AccelerationModule.mc.field_1724);
        if (this.boostSpeed.getValue() <= baseSpeed + 1.0E-6) {
            return;
        }
        this.currentBoost = baseSpeed;
        this.boostPhase = BoostPhase.RAMPING;
    }

    private boolean isBoosting() {
        return this.boostPhase != BoostPhase.IDLE;
    }

    private void resetDamageBoost() {
        this.boostPhase = BoostPhase.IDLE;
        this.currentBoost = 0.0;
    }

    private boolean hasMovementKeys(class_746 player) {
        return player.field_3913.field_54155.comp_3159() || player.field_3913.field_54155.comp_3160() || player.field_3913.field_54155.comp_3161() || player.field_3913.field_54155.comp_3162();
    }

    private boolean shouldSkipMovement(class_746 player) {
        return player.field_6017 > 5.0 || player.method_5869() || player.method_5771() || player.method_6101() || player.method_6128() || player.field_27857;
    }

    private double getBaseSpeed(class_746 player) {
        class_1293 slownessEffect;
        if (player == null) {
            return 0.287;
        }
        double speed = 0.287;
        class_1293 speedEffect = player.method_6112(class_1294.field_5904);
        if (speedEffect != null) {
            speed *= 1.0 + 0.2 * ((double)speedEffect.method_5578() + 1.0);
        }
        if ((slownessEffect = player.method_6112(class_1294.field_5909)) != null && !NoEffectModule.disablesSlowness()) {
            speed /= 1.0 + 0.2 * ((double)slownessEffect.method_5578() + 1.0);
        }
        return speed;
    }

    private static enum BoostPhase {
        IDLE,
        RAMPING,
        DECAYING;

    }
}

