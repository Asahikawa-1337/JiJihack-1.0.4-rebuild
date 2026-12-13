/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 *  net.minecraft.class_1267
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1893
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_3489
 *  net.minecraft.class_3532
 *  net.minecraft.class_3965
 *  net.minecraft.class_408
 *  net.minecraft.class_429
 *  net.minecraft.class_433
 *  net.minecraft.class_490
 *  net.minecraft.class_5134
 *  net.minecraft.class_6880
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import me.alpha432.oyvey.event.impl.entity.TotemEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.inventory.InventoryUtil;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1267;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2846;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_408;
import net.minecraft.class_429;
import net.minecraft.class_433;
import net.minecraft.class_490;
import net.minecraft.class_5134;
import net.minecraft.class_6880;

public class OffhandModule
extends Module {
    private static final float CRYSTAL_RADIUS = 12.0f;
    private static final float HARD_BLOCK_RESISTANCE = 600.0f;
    public final Setting<OffhandItem> item = this.mode("Item", OffhandItem.TOTEM);
    public final Setting<Boolean> safe = this.bool("Safe", true);
    public final Setting<Double> safeHealth = this.num("Health", Double.valueOf(36.0), Double.valueOf(0.0), Double.valueOf(36.0), 0.1);
    public final Setting<Boolean> lethalCrystal = this.bool("LethalCrystal", true);
    public final Setting<Boolean> gapSwitch = this.bool("GapSwitch", false);
    public final Setting<Boolean> always = this.bool("Always", false);
    public final Setting<Boolean> gapOnTotem = this.bool("Gap-Totem", false);
    public final Setting<Boolean> gapOnSword = this.bool("Gap-Sword", true);
    public final Setting<Boolean> gapOnPick = this.bool("Gap-Pickaxe", false);
    public final Setting<Boolean> mainHandTotem = this.bool("MainHandTotem", false);
    public final Setting<Integer> slot = this.num("Slot", 1, 1, 9);
    public final Setting<Boolean> forceUpdate = this.bool("ForceUpdate", false);
    public final Setting<Boolean> withOffhand = this.bool("WithOffhand", false);
    public final Setting<SwapMode> swapMode = this.mode("SwapMode", SwapMode.CLICK_SLOT);
    public final Setting<Long> delay = this.num("Delay", Long.valueOf(50L), Long.valueOf(0L), Long.valueOf(500L), 1L);
    public final Setting<Timing> timing = this.mode("Timing", Timing.PRE);
    private final Timer timer = new Timer();

    public OffhandModule() {
        super("Offhand", "Manages offhand items using ForeverHack's safety rules.", Module.Category.COMBAT);
        this.safeHealth.setParent(this.safe);
        this.lethalCrystal.setParent(this.safe);
        this.always.setParent(this.gapSwitch);
        this.gapOnTotem.setParent(this.gapSwitch);
        this.gapOnSword.setParent(this.gapSwitch);
        this.gapOnPick.setParent(this.gapSwitch);
        this.slot.setParent(this.mainHandTotem);
        this.forceUpdate.setParent(this.mainHandTotem);
        this.withOffhand.setParent(this.mainHandTotem);
        this.timer.reset();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (this.timing.getValue() != Timing.POST) {
            this.tick();
        }
    }

    @Override
    public void onTick() {
        if (this.timing.getValue() != Timing.PRE) {
            this.tick();
        }
    }

    @Subscribe
    public void onTotem(TotemEvent event) {
        if (OffhandModule.nullCheck() || event.getPlayer() != OffhandModule.mc.field_1724) {
            return;
        }
        if (OffhandModule.mc.field_1724.method_6047().method_31574(class_1802.field_8288)) {
            OffhandModule.mc.field_1724.method_31548().method_5434(0, 1);
        } else if (OffhandModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            OffhandModule.mc.field_1724.method_31548().method_5447(40, class_1799.field_8037);
        }
    }

    private void tick() {
        class_1792 offhandTarget;
        if (OffhandModule.nullCheck() || OffhandModule.mc.field_1761 == null || !this.timer.passedMs(this.delay.getValue()) || !this.isInventoryContext()) {
            return;
        }
        if (this.mainHandTotem.getValue().booleanValue()) {
            int totemSrc;
            int targetHotbarSlot = this.slot.getValue() - 1;
            if (!OffhandModule.mc.field_1724.method_31548().method_5438(targetHotbarSlot).method_31574(class_1802.field_8288) && (totemSrc = this.findTotemToRestock(targetHotbarSlot)) != -1) {
                this.moveToHotbar(totemSrc, targetHotbarSlot);
                this.timer.reset();
                return;
            }
        }
        if (this.shouldGapSwitch()) {
            offhandTarget = class_1802.field_8463;
        } else {
            switch (this.item.getValue().ordinal()) {
                default: {
                    throw new MatchException(null, null);
                }
                case 0: {
                    offhandTarget = null;
                    break;
                }
                case 1: {
                    offhandTarget = class_1802.field_8288;
                    break;
                }
                case 2: {
                    offhandTarget = class_1802.field_8301;
                    break;
                }
                case 3: {
                    offhandTarget = class_1802.field_8463;
                    break;
                }
                case 4: {
                    offhandTarget = class_1802.field_8255;
                    break;
                }
                case 5: {
                    offhandTarget = class_1802.field_8233;
                }
            }
        }
        if (offhandTarget != null && !this.isHoldingInOffhand(offhandTarget) && this.swap(offhandTarget)) {
            this.timer.reset();
        }
        if (this.mainHandTotem.getValue().booleanValue() && this.safe.getValue().booleanValue()) {
            boolean unsafe;
            boolean bl = unsafe = (double)this.health() < this.safeHealth.getValue() || this.hasLethalCrystal();
            if (unsafe) {
                int hotbarTotemSlot;
                int targetHotbarSlot = this.slot.getValue() - 1;
                int currentSelected = OffhandModule.mc.field_1724.method_31548().method_67532();
                int n = hotbarTotemSlot = OffhandModule.mc.field_1724.method_31548().method_5438(targetHotbarSlot).method_31574(class_1802.field_8288) ? targetHotbarSlot : this.findHotbarItem(class_1802.field_8288);
                if (hotbarTotemSlot != -1 && (hotbarTotemSlot != currentSelected || this.forceUpdate.getValue().booleanValue())) {
                    InventoryUtil.swap(hotbarTotemSlot);
                }
            }
        }
    }

    private boolean isHoldingInOffhand(class_1792 target) {
        class_1799 offhand = OffhandModule.mc.field_1724.method_6079();
        if (offhand.method_31574(target)) {
            return true;
        }
        return target == class_1802.field_8463 && offhand.method_31574(class_1802.field_8367);
    }

    private boolean shouldGapSwitch() {
        if (!this.gapSwitch.getValue().booleanValue() || !OffhandModule.mc.field_1690.field_1904.method_1434()) {
            return false;
        }
        class_1792 main = OffhandModule.mc.field_1724.method_6047().method_7909();
        return this.gapOnSword.getValue() != false && OffhandModule.mc.field_1724.method_6047().method_31573(class_3489.field_42611) || this.always.getValue() != false && main != class_1802.field_8463 && main != class_1802.field_8367 || this.gapOnPick.getValue() != false && OffhandModule.mc.field_1724.method_6047().method_31573(class_3489.field_42614) || this.gapOnTotem.getValue() != false && main == class_1802.field_8288;
    }

    private boolean swap(class_1792 target) {
        int source;
        int n = source = target == class_1802.field_8463 ? this.getGAppleSlot() : this.findOffhandSwapSlot(target);
        if (source == -1) {
            return false;
        }
        switch (this.swapMode.getValue().ordinal()) {
            case 0: {
                this.click(source, 0, class_1713.field_7790);
                this.click(45, 0, class_1713.field_7790);
                this.click(source, 0, class_1713.field_7790);
                break;
            }
            case 1: {
                this.click(source, 40, class_1713.field_7791);
                break;
            }
            case 2: {
                this.pickSwap(source);
            }
        }
        return true;
    }

    private void moveToHotbar(int source, int targetHotbarSlot) {
        switch (this.swapMode.getValue().ordinal()) {
            case 0: {
                this.click(source, 0, class_1713.field_7790);
                this.click(targetHotbarSlot + 36, 0, class_1713.field_7790);
                this.click(source, 0, class_1713.field_7790);
                break;
            }
            case 1: 
            case 2: {
                this.click(source, targetHotbarSlot, class_1713.field_7791);
            }
        }
    }

    private void pickSwap(int source) {
        int selected = OffhandModule.mc.field_1724.method_31548().method_67532();
        this.click(source, selected, class_1713.field_7791);
        OffhandModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2846(class_2846.class_2847.field_12969, class_2338.field_10980, class_2350.field_11033));
        this.click(source, selected, class_1713.field_7791);
    }

    private void click(int menuSlot, int button, class_1713 type) {
        OffhandModule.mc.field_1761.method_2906(OffhandModule.mc.field_1724.field_7498.field_7763, menuSlot, button, type, (class_1657)OffhandModule.mc.field_1724);
    }

    private int getGAppleSlot() {
        int enchanted = this.findRawInventorySlot(class_1802.field_8367);
        return enchanted != -1 ? enchanted : this.findRawInventorySlot(class_1802.field_8463);
    }

    private int findOffhandSwapSlot(class_1792 target) {
        if (this.isHoldingInOffhand(target)) {
            return -1;
        }
        return this.findRawInventorySlot(target);
    }

    private int findTotemToRestock(int excludeHotbarSlot) {
        int slot;
        for (slot = 9; slot < 36; ++slot) {
            if (!OffhandModule.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8288)) continue;
            return slot;
        }
        for (slot = 0; slot < 9; ++slot) {
            if (slot == excludeHotbarSlot || !OffhandModule.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8288)) continue;
            return slot + 36;
        }
        return -1;
    }

    private int findRawInventorySlot(class_1792 target) {
        for (int rawSlot = 35; rawSlot >= 0; --rawSlot) {
            if (!OffhandModule.mc.field_1724.method_31548().method_5438(rawSlot).method_31574(target)) continue;
            return rawSlot < 9 ? rawSlot + 36 : rawSlot;
        }
        return -1;
    }

    private int findHotbarItem(class_1792 target) {
        for (int hotbarSlot = 0; hotbarSlot < 9; ++hotbarSlot) {
            if (!OffhandModule.mc.field_1724.method_31548().method_5438(hotbarSlot).method_31574(target)) continue;
            return hotbarSlot;
        }
        return -1;
    }

    private float health() {
        return OffhandModule.mc.field_1724.method_6032() + OffhandModule.mc.field_1724.method_6067();
    }

    private boolean hasLethalCrystal() {
        if (!this.lethalCrystal.getValue().booleanValue() || OffhandModule.mc.field_1687 == null) {
            return false;
        }
        for (class_1511 crystal : OffhandModule.mc.field_1687.method_8390(class_1511.class, OffhandModule.mc.field_1724.method_5829().method_1014(12.0), class_1297::method_5805)) {
            if (!(this.calculateCrystalDamage(crystal.method_73189(), (class_1309)OffhandModule.mc.field_1724, OffhandModule.mc.field_1724.method_5829()) >= this.health())) continue;
            return true;
        }
        return false;
    }

    private float calculateCrystalDamage(class_243 explosionPos, class_1309 target, class_238 predictedBox) {
        class_1657 player;
        if (target instanceof class_1657 && (player = (class_1657)target).method_68878()) {
            return 0.0f;
        }
        class_243 predictedFeet = new class_243(class_3532.method_16436((double)0.5, (double)predictedBox.field_1323, (double)predictedBox.field_1320), predictedBox.field_1322, class_3532.method_16436((double)0.5, (double)predictedBox.field_1321, (double)predictedBox.field_1324));
        double distance = predictedFeet.method_1022(explosionPos);
        if (distance > 12.0) {
            return 0.0f;
        }
        float exposure = this.exposure(explosionPos, predictedBox);
        double impact = (1.0 - distance / 12.0) * (double)exposure;
        float damage = (int)((impact * impact + impact) / 2.0 * 7.0 * 12.0 + 1.0);
        return this.applyExplosionReductions(damage, target);
    }

    private float exposure(class_243 explosionPos, class_238 box) {
        double xStep = 1.0 / ((box.field_1320 - box.field_1323) * 2.0 + 1.0);
        double yStep = 1.0 / ((box.field_1325 - box.field_1322) * 2.0 + 1.0);
        double zStep = 1.0 / ((box.field_1324 - box.field_1321) * 2.0 + 1.0);
        if (xStep <= 0.0 || yStep <= 0.0 || zStep <= 0.0) {
            return 0.0f;
        }
        double xOffset = (1.0 - Math.floor(1.0 / xStep) * xStep) * 0.5;
        double zOffset = (1.0 - Math.floor(1.0 / zStep) * zStep) * 0.5;
        int misses = 0;
        int samples = 0;
        for (double x = 0.0; x <= 1.0; x += xStep) {
            for (double y = 0.0; y <= 1.0; y += yStep) {
                for (double z = 0.0; z <= 1.0; z += zStep) {
                    class_243 sample = new class_243(class_3532.method_16436((double)x, (double)box.field_1323, (double)box.field_1320) + xOffset, class_3532.method_16436((double)y, (double)box.field_1322, (double)box.field_1325), class_3532.method_16436((double)z, (double)box.field_1321, (double)box.field_1324) + zOffset);
                    if (this.raycast(sample, explosionPos) == class_239.class_240.field_1333) {
                        ++misses;
                    }
                    ++samples;
                }
            }
        }
        return samples == 0 ? 0.0f : (float)misses / (float)samples;
    }

    private class_239.class_240 raycast(class_243 start, class_243 end) {
        class_3965 result = (class_3965)class_1922.method_17744((class_243)start, (class_243)end, OffhandModule.mc.field_1687, (level, pos) -> {
            class_2680 state = level.method_8320(pos);
            if (state.method_26204().method_9520() < 600.0f) {
                return null;
            }
            class_265 shape = state.method_26220((class_1922)level, pos);
            return shape.method_1092(start, end, pos);
        }, level -> null);
        return result == null ? class_239.class_240.field_1333 : result.method_17783();
    }

    private float applyExplosionReductions(float damage, class_1309 target) {
        class_1267 difficulty = OffhandModule.mc.field_1687.method_8407();
        if (difficulty == class_1267.field_5805) {
            damage = Math.min(damage / 2.0f + 1.0f, damage);
        } else if (difficulty == class_1267.field_5807) {
            damage *= 1.5f;
        }
        float armor = (float)Math.floor(target.method_45325(class_5134.field_23724));
        float toughness = (float)target.method_45325(class_5134.field_23725);
        float armorFactor = class_3532.method_15363((float)(armor - damage / (2.0f + toughness / 4.0f)), (float)(armor * 0.2f), (float)20.0f);
        damage *= 1.0f - armorFactor / 25.0f;
        class_1293 resistance = target.method_6112(class_1294.field_5907);
        if (resistance != null) {
            damage *= 1.0f - (float)(resistance.method_5578() + 1) * 0.2f;
        }
        int protection = 0;
        for (class_1304 equipmentSlot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            class_1799 stack = target.method_6118(equipmentSlot);
            if (stack.method_7960()) continue;
            for (Object2IntMap.Entry enchantment : stack.method_58657().method_57539()) {
                if (((class_6880)enchantment.getKey()).method_40225(class_1893.field_9107)) {
                    protection += enchantment.getIntValue() * 2;
                    continue;
                }
                if (!((class_6880)enchantment.getKey()).method_40225(class_1893.field_9111)) continue;
                protection += enchantment.getIntValue();
            }
        }
        return Math.max(damage *= 1.0f - class_3532.method_15363((float)((float)protection * 0.04f), (float)0.0f, (float)0.8f), 0.0f);
    }

    private boolean isInventoryContext() {
        return OffhandModule.mc.field_1755 == null || OffhandModule.mc.field_1755 instanceof class_408 || OffhandModule.mc.field_1755 instanceof class_490 || OffhandModule.mc.field_1755 instanceof class_429 || OffhandModule.mc.field_1755 instanceof class_433 || OffhandModule.mc.field_1755 instanceof OyVeyGui;
    }

    @Override
    public String getInfo() {
        return this.item.getValue().name();
    }

    public static enum OffhandItem {
        NONE,
        TOTEM,
        CRYSTAL,
        GAPPLE,
        SHIELD,
        CHORUS;

    }

    public static enum SwapMode {
        CLICK_SLOT,
        OFFHAND_SWAP,
        PICK;

    }

    public static enum Timing {
        ALL,
        PRE,
        POST;

    }
}

