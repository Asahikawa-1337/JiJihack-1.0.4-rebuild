/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_1799
 *  net.minecraft.class_1835
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2664
 *  net.minecraft.class_2708
 *  net.minecraft.class_2743
 *  net.minecraft.class_2824
 *  net.minecraft.class_2824$class_5907
 *  net.minecraft.class_2828
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_3489
 *  net.minecraft.class_9362
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.ducks.network.IPlayerMovePacket;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.combat.KillAuraModule;
import me.alpha432.oyvey.features.modules.misc.KeyPearlModule;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1799;
import net.minecraft.class_1835;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2664;
import net.minecraft.class_2708;
import net.minecraft.class_2743;
import net.minecraft.class_2824;
import net.minecraft.class_2828;
import net.minecraft.class_3489;
import net.minecraft.class_9362;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class CriticalsModule
extends Module {
    public static CriticalsModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.OldNCP);
    public final Setting<Boolean> onlyGround = this.bool("OnlyGround", true);
    public final Setting<Boolean> onlyAuraActive = this.bool("OnlyAuraActive", false);
    public final Setting<Boolean> movePause = this.bool("MovePause", false);
    public final Setting<Boolean> setNoGround = this.bool("SetNoGround", false);
    public final Setting<Boolean> autoJump = this.bool("AutoJump", false);
    public final Setting<Boolean> mini = this.bool("Mini", true);
    public final Setting<Double> motionY = this.num("MotionY", Double.valueOf(0.05), Double.valueOf(0.0), Double.valueOf(1.0), 0.001);
    public final Setting<Boolean> airStuck = this.bool("AirStuck", false);
    public final Setting<Double> stuckTicks = this.num("StuckTicks", Double.valueOf(10.0), Double.valueOf(1.0), Double.valueOf(20.0), 1.0);
    public final Setting<Boolean> autoDisable = this.bool("AutoDisable", true);
    public final Setting<Boolean> crawlingDisable = this.bool("CrawlingDisable", true);
    public final Setting<Boolean> autoMode = this.bool("AutoMode", false);
    private boolean requireJump;
    private boolean wasHoldingWeapon;
    private boolean isStucking;
    private int currentStuckTicks;

    public CriticalsModule() {
        super("Criticals", "Forces critical hits using packet or ground modes.", Module.Category.PLAYER);
        INSTANCE = this;
        this.onlyGround.setVisibility(value -> this.mode.getValue() != Mode.Ground);
        this.setNoGround.setVisibility(value -> this.mode.getValue() == Mode.Ground);
        this.autoJump.setVisibility(value -> this.mode.getValue() == Mode.Ground);
        this.mini.setVisibility(value -> this.mode.getValue() == Mode.Ground && this.autoJump.getValue() != false);
        this.motionY.setVisibility(value -> this.mode.getValue() == Mode.Ground && this.autoJump.getValue() != false);
        this.airStuck.setVisibility(value -> this.mode.getValue() == Mode.Ground);
        this.stuckTicks.setVisibility(value -> this.mode.getValue() == Mode.Ground && this.airStuck.getValue() != false);
        this.autoDisable.setVisibility(value -> this.mode.getValue() == Mode.Ground);
        this.crawlingDisable.setVisibility(value -> this.mode.getValue() == Mode.Ground);
        this.mini.setParent(this.autoJump);
        this.motionY.setParent(this.autoJump);
        this.stuckTicks.setParent(this.airStuck);
    }

    @Override
    @Oa7hExclude
    public String getDisplayInfo() {
        if (this.autoMode.getValue().booleanValue()) {
            return this.mode.getValue().name() + (this.isHoldingWeapon() ? " [Active]" : " [Idle]");
        }
        return this.mode.getValue().name();
    }

    @Override
    public void onEnable() {
        this.isStucking = false;
        this.currentStuckTicks = 0;
        this.wasHoldingWeapon = this.isHoldingWeapon();
        this.requireJump = true;
        if (CriticalsModule.nullCheck()) {
            return;
        }
        if (this.mode.getValue() == Mode.Ground && this.shouldDisableGroundMode()) {
            if (this.autoDisable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        if (this.mode.getValue() == Mode.Ground && this.autoJump.getValue().booleanValue() && CriticalsModule.mc.field_1724.method_24828()) {
            this.jump();
        }
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.isStucking = false;
        this.currentStuckTicks = 0;
        this.requireJump = false;
    }

    @Subscribe
    @Oa7hExclude
    private void onPacketReceive(PacketEvent.Receive event) {
        class_2743 packet;
        if (CriticalsModule.nullCheck()) {
            return;
        }
        if (event.getPacket() instanceof class_2708) {
            this.isStucking = false;
            this.currentStuckTicks = 0;
        }
        if (this.mode.getValue() != Mode.Ground || !this.airStuck.getValue().booleanValue() || !this.isStucking) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2743 && (packet = (class_2743)class_25962).method_11818() == CriticalsModule.mc.field_1724.method_5628()) {
            event.cancel();
        } else if (event.getPacket() instanceof class_2664) {
            event.cancel();
        }
    }

    @Subscribe
    @Oa7hExclude
    private void onPacketSend(PacketEvent.Send event) {
        class_2824 packet;
        if (CriticalsModule.nullCheck() || KeyPearlModule.isThrowing() || this.isPausedByConditions()) {
            return;
        }
        if (this.autoMode.getValue().booleanValue() && !this.isHoldingWeapon()) {
            return;
        }
        if (this.mode.getValue() == Mode.Ground) {
            class_2596<?> class_25962;
            if (this.setNoGround.getValue().booleanValue() && event.getPacket() instanceof class_2828 && (class_25962 = event.getPacket()) instanceof IPlayerMovePacket) {
                IPlayerMovePacket packet2 = (IPlayerMovePacket)class_25962;
                packet2.lalahack$setOnGround(false);
            }
            return;
        }
        class_2596<?> class_25963 = event.getPacket();
        if (!(class_25963 instanceof class_2824) || !this.isAttack(packet = (class_2824)class_25963)) {
            return;
        }
        class_1297 entity = CriticalsModule.mc.field_1687.method_8469(packet.field_12870);
        if (entity == null || entity instanceof class_1511) {
            return;
        }
        if (this.onlyGround.getValue().booleanValue() && !CriticalsModule.mc.field_1724.method_24828() && !CriticalsModule.mc.field_1724.method_31549().field_7479) {
            return;
        }
        if (CriticalsModule.mc.field_1724.method_5771() || CriticalsModule.mc.field_1724.method_5799()) {
            return;
        }
        this.doCrit(entity);
    }

    @Subscribe
    @Oa7hExclude
    private void onPreTick(TickEvent.Pre event) {
        if (CriticalsModule.nullCheck()) {
            return;
        }
        if (this.autoMode.getValue().booleanValue()) {
            boolean holding = this.isHoldingWeapon();
            if (!holding) {
                this.wasHoldingWeapon = false;
                return;
            }
            if (!this.wasHoldingWeapon) {
                this.requireJump = true;
                this.wasHoldingWeapon = true;
            }
        }
        if (this.mode.getValue() != Mode.Ground || this.isPausedByConditions()) {
            return;
        }
        if (CriticalsModule.mc.field_1724.method_24828()) {
            this.isStucking = false;
            this.currentStuckTicks = 0;
        }
        if (this.isStucking && this.airStuck.getValue().booleanValue()) {
            ++this.currentStuckTicks;
            if (this.currentStuckTicks > this.stuckTicks.getValue().intValue()) {
                this.isStucking = false;
            } else {
                CriticalsModule.mc.field_1724.method_18799(class_243.field_1353);
            }
        }
        if (this.shouldDisableGroundMode()) {
            if (this.autoDisable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        if (CriticalsModule.mc.field_1724.method_24828() && this.autoJump.getValue().booleanValue() && this.requireJump) {
            this.jump();
            this.requireJump = false;
            if (this.airStuck.getValue().booleanValue()) {
                this.isStucking = true;
                this.currentStuckTicks = 0;
            }
        }
    }

    @Oa7hExclude
    private boolean isHoldingWeapon() {
        if (CriticalsModule.mc.field_1724 == null) {
            return false;
        }
        class_1799 stack = CriticalsModule.mc.field_1724.method_6047();
        return stack.method_31573(class_3489.field_42611) || stack.method_31573(class_3489.field_42612) || stack.method_7909() instanceof class_9362 || stack.method_7909() instanceof class_1835;
    }

    @Oa7hExclude
    private boolean isPausedByConditions() {
        Module maceSpoof;
        Module module = maceSpoof = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByName("MaceSpoof");
        if (maceSpoof != null && maceSpoof.isEnabled()) {
            return true;
        }
        if (this.onlyAuraActive.getValue().booleanValue()) {
            KillAuraModule killAura;
            KillAuraModule killAuraModule = killAura = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(KillAuraModule.class);
            if (killAura == null || !killAura.isEnabled()) {
                return true;
            }
        }
        return this.movePause.getValue() != false && this.isMoving();
    }

    @Oa7hExclude
    private boolean shouldDisableGroundMode() {
        return this.crawlingDisable.getValue() != false && CriticalsModule.mc.field_1724.method_20448() || this.isMoving() && this.autoDisable.getValue() != false;
    }

    @Oa7hExclude
    private boolean isMoving() {
        return CriticalsModule.mc.field_1724 != null && (CriticalsModule.mc.field_1724.field_6212 != 0.0f || CriticalsModule.mc.field_1724.field_6250 != 0.0f);
    }

    @Oa7hExclude
    private boolean isStatic() {
        if (CriticalsModule.mc.field_1724 == null) {
            return true;
        }
        class_243 motion = CriticalsModule.mc.field_1724.method_18798();
        return motion.field_1352 == 0.0 && CriticalsModule.mc.field_1724.method_24828() && motion.field_1350 == 0.0;
    }

    @Oa7hExclude
    private void jump() {
        if (this.mini.getValue().booleanValue()) {
            class_243 motion = CriticalsModule.mc.field_1724.method_18798();
            CriticalsModule.mc.field_1724.method_18800(motion.field_1352, this.motionY.getValue().doubleValue(), motion.field_1350);
        } else {
            CriticalsModule.mc.field_1724.method_6043();
        }
    }

    private void doCrit(class_1297 entity) {
        switch (this.mode.getValue().ordinal()) {
            case 0: {
                this.sendCrit(entity, 2.71875E-7, 0.0);
                break;
            }
            case 1: {
                CriticalsModule.mc.field_1724.method_7277(entity);
                this.sendPosition(0.062600301692775, false);
                this.sendPosition(0.07260029960661, false);
                this.sendPosition(0.0, false);
                this.sendPosition(0.0, false);
                break;
            }
            case 2: {
                this.sendCrit(entity, 0.0625, 0.0);
                break;
            }
            case 3: {
                CriticalsModule.mc.field_1724.method_7277(entity);
                this.sendPosition(1.058293536E-5, false);
                this.sendPosition(9.16580235E-6, false);
                this.sendPosition(1.0371854E-7, false);
                break;
            }
            case 4: {
                CriticalsModule.mc.field_1724.method_7277(entity);
                this.sendPosition(0.0045, true);
                this.sendPosition(1.52121E-4, false);
                this.sendPosition(0.3, false);
                this.sendPosition(0.025, false);
                break;
            }
            case 5: {
                this.sendCrit(entity, 5.0E-4, 1.0E-4);
                break;
            }
            case 7: {
                if (this.isMoving() || !this.isStatic()) {
                    return;
                }
                this.sendPosition(0.0, true);
                this.sendPosition(0.0625, false);
                this.sendPosition(0.045, false);
                break;
            }
        }
    }

    @Oa7hExclude
    private void sendCrit(class_1297 entity, double first, double second) {
        CriticalsModule.mc.field_1724.method_7277(entity);
        this.sendPosition(first, false);
        this.sendPosition(second, false);
    }

    @Oa7hExclude
    private void sendPosition(double yOffset, boolean onGround) {
        CriticalsModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(CriticalsModule.mc.field_1724.method_23317(), CriticalsModule.mc.field_1724.method_23318() + yOffset, CriticalsModule.mc.field_1724.method_23321(), onGround, CriticalsModule.mc.field_1724.field_5976));
    }

    @Oa7hExclude
    private boolean isAttack(class_2824 packet) {
        return packet.field_12871.method_34211() == class_2824.class_5907.field_29172;
    }

    public static enum Mode {
        UpdatedNCP,
        Strict,
        NCP,
        OldNCP,
        Hypixel2K22,
        Packet,
        Ground,
        BBTT;

    }
}

