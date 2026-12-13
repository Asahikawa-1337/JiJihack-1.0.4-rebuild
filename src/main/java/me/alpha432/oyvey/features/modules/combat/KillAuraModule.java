/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1421
 *  net.minecraft.class_1429
 *  net.minecraft.class_1588
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_2596
 *  net.minecraft.class_2879
 *  net.minecraft.class_3489
 *  net.minecraft.class_5321
 *  net.minecraft.class_5354
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.EnchantmentUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1421;
import net.minecraft.class_1429;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_2596;
import net.minecraft.class_2879;
import net.minecraft.class_3489;
import net.minecraft.class_5321;
import net.minecraft.class_5354;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class KillAuraModule
extends Module {
    public static final int ROTATION_PRIORITY = 600;
    private final Setting<Float> delay = this.num("Delay", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(1.0f));
    private final Setting<Float> range = this.num("Range", Float.valueOf(4.7f), Float.valueOf(1.0f), Float.valueOf(6.0f));
    private final Setting<Boolean> onlyWeapon = this.bool("OnlyWeapon", true);
    private final Setting<Boolean> sync = this.bool("MovementSync", false);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.NONE);
    public final Setting<SwingMode> swingMode = this.mode("SwingMode", SwingMode.NONE);
    public final Setting<Boolean> targetPlayers = this.bool("Players", true);
    public final Setting<Boolean> targetHostiles = this.bool("Hostiles", true);
    public final Setting<Boolean> targetAnimals = this.bool("Animals", false);
    public final Setting<Boolean> targetNeutral = this.bool("Neutral", false);
    public final Setting<Boolean> targetInvisibles = this.bool("Invisibles", true);
    private final Timer attackTimer = new Timer();

    public KillAuraModule() {
        super("KillAura", "Attacks nearby players and mobs with player priority.", Module.Category.COMBAT);
    }

    @Override
    public void onDisable() {
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revert();
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (KillAuraModule.nullCheck()) {
            return;
        }
        if (this.onlyWeapon.getValue().booleanValue() && !this.isWeapon(KillAuraModule.mc.field_1724.method_6047())) {
            return;
        }
        class_1799 weapon = this.getTargetWeapon();
        if (weapon.method_7960()) {
            return;
        }
        if (this.isOnCooldown(weapon)) {
            return;
        }
        class_1309 target = this.findTarget();
        if (target == null) {
            return;
        }
        Angles angles = Angles.entity((class_1297)target);
        Runnable attackAction = () -> {
            AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
            if (OyVey.switchManager != null) {
                boolean switched = OyVey.switchManager.switchTo(this::isWeapon, mode);
                if (switched) {
                    try {
                        this.attack((class_1297)target);
                    }
                    finally {
                        OyVey.switchManager.revert();
                    }
                } else {
                    this.attack((class_1297)target);
                }
            } else {
                this.attack((class_1297)target);
            }
        };
        RotateMode activeRotate = this.resolveRotateMode();
        if (activeRotate == RotateMode.NONE) {
            attackAction.run();
        } else if (activeRotate == RotateMode.C06) {
            OyVey.rotationManager.rotateC06(angles, 600, attackAction);
        } else if (this.sync.getValue().booleanValue()) {
            OyVey.rotationManager.sync(angles, 600, attackAction, activeRotate.toClientMode(), this, () -> this.isEnabled() && this.isValidTarget(target));
        } else {
            OyVey.rotationManager.motion(angles, 600, attackAction);
        }
    }

    private void attack(class_1297 entity) {
        KillAuraModule.mc.field_1761.method_2918((class_1657)KillAuraModule.mc.field_1724, entity);
        this.swing(class_1268.field_5808);
        this.attackTimer.reset();
    }

    private void swing(class_1268 hand) {
        if (KillAuraModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                KillAuraModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                KillAuraModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (KillAuraModule.mc.field_1724.field_3944 == null) break;
                KillAuraModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                KillAuraModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    private boolean isOnCooldown(class_1799 weapon) {
        double cooldownMs = this.getWeaponCooldownMs(weapon);
        return !this.attackTimer.passedMs((long)(cooldownMs * (double)this.delay.getValue().floatValue()));
    }

    private class_1799 getTargetWeapon() {
        if (this.onlyWeapon.getValue().booleanValue()) {
            class_1799 held = KillAuraModule.mc.field_1724.method_6047();
            return this.isWeapon(held) ? held : class_1799.field_8037;
        }
        SwitchMode mode = this.switchMode.getValue();
        int searchRange = mode == SwitchMode.INVENTORY ? 36 : 9;
        class_1799 bestWeapon = class_1799.field_8037;
        double highestDmg = -1.0;
        class_1799 held = KillAuraModule.mc.field_1724.method_6047();
        if (this.isWeapon(held)) {
            bestWeapon = held;
            highestDmg = this.getWeaponDamage(held);
        }
        for (int i = 0; i < searchRange; ++i) {
            double dmg;
            class_1799 stack = KillAuraModule.mc.field_1724.method_31548().method_5438(i);
            if (!this.isWeapon(stack) || !((dmg = this.getWeaponDamage(stack)) > highestDmg)) continue;
            highestDmg = dmg;
            bestWeapon = stack;
        }
        return bestWeapon;
    }

    private boolean isWeapon(class_1799 stack) {
        if (stack == null || stack.method_7960()) {
            return false;
        }
        String name = stack.method_7909().method_7876().toLowerCase();
        return name.contains("sword") || name.contains("axe") || name.contains("spear") || name.contains("mace") || name.contains("trident") || stack.method_31573(class_3489.field_42611) || stack.method_31573(class_3489.field_42612);
    }

    private double getWeaponDamage(class_1799 stack) {
        if (stack == null || stack.method_7960()) {
            return 1.0;
        }
        String name = stack.method_7909().method_7876().toLowerCase();
        double baseDmg = 1.0;
        if (name.contains("sword")) {
            baseDmg = name.contains("netherite") ? 8.0 : (name.contains("diamond") ? 7.0 : (name.contains("iron") ? 6.0 : (name.contains("stone") ? 5.0 : 4.0)));
        } else if (name.contains("axe")) {
            baseDmg = name.contains("netherite") || name.contains("diamond") ? 10.0 : 9.0;
        } else if (name.contains("mace")) {
            baseDmg = 6.0;
        } else if (name.contains("trident")) {
            baseDmg = 9.0;
        }
        int sharpLvl = EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9118, stack);
        if (sharpLvl > 0) {
            baseDmg += 0.5 * (double)sharpLvl + 0.5;
        }
        return baseDmg;
    }

    private double getWeaponCooldownMs(class_1799 stack) {
        if (stack == null || stack.method_7960()) {
            return 250.0;
        }
        String name = stack.method_7909().method_7876().toLowerCase();
        double baseSpeed = 4.0;
        if (name.contains("sword")) {
            baseSpeed = 1.6;
        } else if (name.contains("axe")) {
            baseSpeed = name.contains("wooden") || name.contains("stone") ? 0.8 : 1.0;
        } else if (name.contains("mace")) {
            baseSpeed = 0.6;
        } else if (name.contains("trident") || name.contains("spear")) {
            baseSpeed = 1.1;
        } else if (name.contains("hoe")) {
            baseSpeed = name.contains("netherite") || name.contains("diamond") ? 4.0 : (name.contains("iron") ? 3.0 : (name.contains("stone") ? 2.0 : 1.0));
        }
        if (KillAuraModule.mc.field_1724 != null) {
            int amp;
            if (KillAuraModule.mc.field_1724.method_6059(class_1294.field_5917)) {
                amp = KillAuraModule.mc.field_1724.method_6112(class_1294.field_5917).method_5578() + 1;
                baseSpeed *= 1.0 + 0.1 * (double)amp;
            }
            if (KillAuraModule.mc.field_1724.method_6059(class_1294.field_5901)) {
                amp = KillAuraModule.mc.field_1724.method_6112(class_1294.field_5901).method_5578();
                baseSpeed *= Math.pow(0.3, amp + 1);
            }
        }
        return 1.0 / baseSpeed * 1000.0;
    }

    private boolean hasWeaponInInventory() {
        for (int i = 0; i < 9; ++i) {
            if (!this.isWeapon(KillAuraModule.mc.field_1724.method_31548().method_5438(i))) continue;
            return true;
        }
        return false;
    }

    private class_1309 findTarget() {
        class_1309 bestPlayer = null;
        float minPlayerDist = this.range.getValue().floatValue();
        class_1309 bestMob = null;
        float minMobDist = this.range.getValue().floatValue();
        float maxRange = this.range.getValue().floatValue();
        for (class_1309 entity : KillAuraModule.mc.field_1687.method_8390(class_1309.class, KillAuraModule.mc.field_1724.method_5829().method_1014((double)maxRange), class_1297::method_5805)) {
            float dist;
            if (entity == KillAuraModule.mc.field_1724 || !this.isValidTarget(entity) || (dist = entity.method_5739((class_1297)KillAuraModule.mc.field_1724)) > maxRange) continue;
            if (entity instanceof class_1657) {
                if (!(dist < minPlayerDist)) continue;
                minPlayerDist = dist;
                bestPlayer = entity;
                continue;
            }
            if (!(dist < minMobDist)) continue;
            minMobDist = dist;
            bestMob = entity;
        }
        return bestPlayer != null ? bestPlayer : bestMob;
    }

    private boolean isValidTarget(class_1309 entity) {
        class_1657 player;
        if (entity == null || entity == KillAuraModule.mc.field_1724 || !entity.method_5805()) {
            return false;
        }
        if (entity instanceof class_1657 && ((player = (class_1657)entity).method_68878() || player.method_7325())) {
            return false;
        }
        if (!this.targetInvisibles.getValue().booleanValue() && entity.method_5767()) {
            return false;
        }
        if (entity instanceof class_1657) {
            player = (class_1657)entity;
            if (OyVey.friendManager != null && OyVey.friendManager.isFriend(player)) {
                return false;
            }
            return this.targetPlayers.getValue();
        }
        if (entity instanceof class_1588) {
            return this.targetHostiles.getValue();
        }
        if (entity instanceof class_1429 || entity instanceof class_1421 || entity.method_5864() == class_1299.field_6114 || entity.method_5864() == class_1299.field_28402) {
            return this.targetAnimals.getValue();
        }
        if (entity instanceof class_5354) {
            return this.targetNeutral.getValue();
        }
        return false;
    }

    private RotateMode resolveRotateMode() {
        if (this.rotateMode.getValue() != RotateMode.DEFAULT) {
            return this.rotateMode.getValue();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        if (settings == null) {
            return RotateMode.NONE;
        }
        return switch (settings.rotateMode.getValue()) {
            default -> throw new MatchException(null, null);
            case AntiCheatModule.RotateMode.SMOOTH -> RotateMode.SMOOTH;
            case AntiCheatModule.RotateMode.ONTICK -> RotateMode.ONTICK;
            case AntiCheatModule.RotateMode.C06 -> RotateMode.C06;
            case AntiCheatModule.RotateMode.NONE -> RotateMode.NONE;
        };
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        if (this.switchMode.getValue() != SwitchMode.DEFAULT) {
            return this.switchMode.getValue().toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        private AntiCheatModule.RotateMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.RotateMode.SMOOTH;
                case 3 -> AntiCheatModule.RotateMode.ONTICK;
                case 4 -> AntiCheatModule.RotateMode.C06;
                case 0, 1 -> AntiCheatModule.RotateMode.NONE;
            };
        }
    }

    public static enum SwitchMode {
        DEFAULT,
        NONE,
        NORMAL,
        SILENT,
        INVENTORY;


        private AntiCheatModule.SwitchMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.SwitchMode.NORMAL;
                case 3 -> AntiCheatModule.SwitchMode.SILENT;
                case 4 -> AntiCheatModule.SwitchMode.INVENTORY;
                case 0, 1 -> AntiCheatModule.SwitchMode.NONE;
            };
        }
    }

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }
}

