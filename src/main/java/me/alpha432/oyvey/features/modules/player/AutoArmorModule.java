/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10192
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_2561
 *  net.minecraft.class_3489
 *  net.minecraft.class_408
 *  net.minecraft.class_429
 *  net.minecraft.class_433
 *  net.minecraft.class_490
 *  net.minecraft.class_5134
 *  net.minecraft.class_5321
 *  net.minecraft.class_9285
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.movement.ElytraFlyModule;
import me.alpha432.oyvey.features.modules.movement.ElytraFlyPlusModule;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.EnchantmentUtil;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_10192;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_2561;
import net.minecraft.class_3489;
import net.minecraft.class_408;
import net.minecraft.class_429;
import net.minecraft.class_433;
import net.minecraft.class_490;
import net.minecraft.class_5134;
import net.minecraft.class_5321;
import net.minecraft.class_9285;
import net.minecraft.class_9334;

public class AutoArmorModule
extends Module {
    public static AutoArmorModule INSTANCE;
    public final Setting<EnchantPriority> head = this.mode("Head", EnchantPriority.PROTECTION);
    public final Setting<EnchantPriority> body = this.mode("Body", EnchantPriority.PROTECTION);
    public final Setting<EnchantPriority> tights = this.mode("Tights", EnchantPriority.BLAST);
    public final Setting<FeetPriority> feet = this.mode("Feet", FeetPriority.BLAST);
    public final Setting<Boolean> ignoreCurse = this.bool("IgnoreCurse", true);
    public final Setting<Boolean> noMove = this.bool("NoMove", false);
    public final Setting<Integer> delay = this.num("Delay", 1, 0, 10);
    public final Setting<Boolean> autoElytra = this.bool("AutoElytra", true);
    public final Setting<HotbarSwapMode> hotbarSwap = this.mode("HotbarSwap", HotbarSwapMode.SWAP);
    public final Setting<InventorySwapMode> inventorySwap = this.mode("InventorySwap", InventorySwapMode.CLICK_SLOT);
    public final Setting<Boolean> antiBroken = this.bool("AntiBroken", false);
    public final Setting<Double> antiBrokenThreshold = this.num("Threshold", Double.valueOf(5.0), Double.valueOf(1.0), Double.valueOf(10.0), 1.0);
    public final Setting<Double> safeRange = this.num("SafeRange", Double.valueOf(20.0), Double.valueOf(1.0), Double.valueOf(20.0), 0.5);
    public final Setting<Boolean> switchArmor = this.bool("SwitchArmor", false);
    public final Setting<NotifyMode> notifyMode = this.mode("NotifyMode", NotifyMode.HUD);
    public final Setting<Double> hudX = this.num("HudX", Double.valueOf(50.0), Double.valueOf(0.0), Double.valueOf(100.0), 0.1);
    public final Setting<Double> hudY = this.num("HudY", Double.valueOf(85.0), Double.valueOf(0.0), Double.valueOf(100.0), 0.1);
    public final Setting<Boolean> autoSwitch = this.bool("AutoSwitch", false);
    public final Setting<AutoSwitchMode> switchMode = this.mode("SwitchMode", AutoSwitchMode.ITEM);
    public final Setting<Double> switchRange = this.num("EnemySwordRange", Double.valueOf(10.0), Double.valueOf(1.0), Double.valueOf(20.0), 0.1);
    public final Setting<Bind> switchArmorKey = this.key("SwitchArmorKey", Bind.none());
    public final Setting<Boolean> switchHead = this.bool("SwitchHead", true);
    public final Setting<Boolean> switchChest = this.bool("SwitchChest", true);
    public final Setting<Boolean> switchLegs = this.bool("SwitchLegs", true);
    public final Setting<Boolean> switchFeet = this.bool("SwitchFeet", true);
    public final Setting<Integer> switchDelay = this.num("SwitchDelay", 1, 0, 5);
    private final Deque<SwitchTask> switchTasks = new ArrayDeque<SwitchTask>();
    private final Timer fullInventoryWarnTimer = new Timer();
    private int armorTickDelay;
    private int switchTickDelay;
    private boolean switchKeyPressed;
    private EnchantType switchTargetType = EnchantType.NONE;
    private EnchantType currentAutoSwitchType = EnchantType.NONE;
    private EnchantType currentDisplayType = EnchantType.NONE;

    public AutoArmorModule() {
        super("AutoArmor", "Automatically equips the best armor, switches protection sets, and prevents broken armor.", Module.Category.PLAYER);
        INSTANCE = this;
        this.antiBrokenThreshold.setParent(this.antiBroken);
        this.safeRange.setParent(this.antiBroken);
        this.notifyMode.setParent(this.switchArmor);
        this.hudX.setParent(this.switchArmor);
        this.hudY.setParent(this.switchArmor);
        this.autoSwitch.setParent(this.switchArmor);
        this.switchMode.setParent(this.switchArmor);
        this.switchRange.setParent(this.switchArmor);
        this.switchArmorKey.setParent(this.switchArmor);
        this.switchHead.setParent(this.switchArmor);
        this.switchChest.setParent(this.switchArmor);
        this.switchLegs.setParent(this.switchArmor);
        this.switchFeet.setParent(this.switchArmor);
        this.switchDelay.setParent(this.switchArmor);
        this.hudX.setVisibility(value -> this.notifyMode.getValue() == NotifyMode.HUD);
        this.hudY.setVisibility(value -> this.notifyMode.getValue() == NotifyMode.HUD);
        this.switchMode.setVisibility(value -> this.autoSwitch.getValue());
        this.switchRange.setVisibility(value -> this.autoSwitch.getValue() != false && this.switchMode.getValue() == AutoSwitchMode.ITEM);
        this.switchArmorKey.setVisibility(value -> this.autoSwitch.getValue() == false);
    }

    @Override
    public void onDisable() {
        this.switchTasks.clear();
        this.armorTickDelay = 0;
        this.switchTickDelay = 0;
        this.switchKeyPressed = false;
        this.switchTargetType = EnchantType.NONE;
        this.currentAutoSwitchType = EnchantType.NONE;
        this.currentDisplayType = EnchantType.NONE;
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoArmorModule.nullCheck()) {
            return;
        }
        if (this.antiBroken.getValue().booleanValue() && this.isInventoryContext() && this.isPlayerInventoryOpen() && this.handleAntiBroken()) {
            this.armorTickDelay = this.delay.getValue();
            return;
        }
        if (this.switchArmor.getValue().booleanValue()) {
            this.currentDisplayType = this.detectCurrentArmorType();
            this.handleSwitchBinding();
        } else {
            this.switchKeyPressed = false;
        }
        if (this.shouldHandleAutoElytra() || AutoArmorModule.mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)) {
            this.switchTasks.removeIf(task -> task.slot() == class_1304.field_6174);
        }
        if (!this.switchTasks.isEmpty()) {
            this.tickSwitchQueue();
            return;
        }
        if (!this.isInventoryContext() || !this.isPlayerInventoryOpen()) {
            return;
        }
        if (this.noMove.getValue().booleanValue() && this.isMoving()) {
            return;
        }
        if (this.armorTickDelay-- > 0) {
            return;
        }
        this.armorTickDelay = this.delay.getValue();
        this.equipBestArmor();
    }

    private boolean handleAntiBroken() {
        for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            class_1799 worn = AutoArmorModule.mc.field_1724.method_6118(slot);
            if (!this.isDurabilityLow(worn) || this.countArmorForSlot(slot) > 1 || !this.hasEnemyNearby()) continue;
            int emptySlot = this.findEmptyInventorySlot();
            if (emptySlot == -1) {
                if (this.fullInventoryWarnTimer.passedMs(2500L)) {
                    this.sendRedMessage("AntiBroken Failed.Inventory Fully\uff01\uff01\uff01");
                    this.fullInventoryWarnTimer.reset();
                }
                return false;
            }
            int menuSlot = AutoArmorModule.armorMenuSlot(slot);
            AutoArmorModule.mc.field_1761.method_2906(AutoArmorModule.mc.field_1724.field_7498.field_7763, menuSlot, 0, class_1713.field_7794, (class_1657)AutoArmorModule.mc.field_1724);
            String itemName = worn.method_7964().getString();
            this.sendRedMessage("Take Off " + itemName + " to void broken\uff01");
            return true;
        }
        return false;
    }

    private int countArmorForSlot(class_1304 slot) {
        int count = 0;
        class_1799 worn = AutoArmorModule.mc.field_1724.method_6118(slot);
        if (!worn.method_7960() && this.fitsSlot(worn, slot)) {
            ++count;
        }
        for (int i = 0; i < 36; ++i) {
            class_1799 stack = AutoArmorModule.mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7960() || !this.fitsSlot(stack, slot)) continue;
            ++count;
        }
        return count;
    }

    private boolean isDurabilityLow(class_1799 stack) {
        int cur;
        if (stack.method_7960() || !stack.method_7963()) {
            return false;
        }
        int max = stack.method_7936();
        int percent = Math.round((float)(max - (cur = stack.method_7919())) * 100.0f / (float)max);
        return percent <= this.antiBrokenThreshold.getValue().intValue();
    }

    private boolean hasEnemyNearby() {
        if (AutoArmorModule.mc.field_1687 == null || AutoArmorModule.mc.field_1724 == null) {
            return false;
        }
        double rangeSq = this.safeRange.getValue() * this.safeRange.getValue();
        for (class_1657 player : AutoArmorModule.mc.field_1687.method_18456()) {
            if (player == AutoArmorModule.mc.field_1724 || !player.method_5805() || player.method_7325() || player.method_68878() || OyVey.friendManager != null && OyVey.friendManager.isFriend(player) || !(AutoArmorModule.mc.field_1724.method_5858((class_1297)player) <= rangeSq)) continue;
            return true;
        }
        return false;
    }

    private int findEmptyInventorySlot() {
        for (int i = 0; i < 36; ++i) {
            if (!AutoArmorModule.mc.field_1724.method_31548().method_5438(i).method_7960()) continue;
            return i;
        }
        return -1;
    }

    private void sendRedMessage(String text) {
        if (AutoArmorModule.mc.field_1724 != null) {
            AutoArmorModule.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)("\u00a7c" + text)), false);
        }
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (!this.switchArmor.getValue().booleanValue() || this.notifyMode.getValue() != NotifyMode.HUD || this.currentDisplayType == EnchantType.NONE) {
            return;
        }
        String text = "Armor: " + (this.currentDisplayType == EnchantType.PROTECTION ? "Protection" : "Blast Protection");
        int color = this.currentDisplayType == EnchantType.PROTECTION ? -11141291 : -43691;
        int width = AutoArmorModule.mc.field_1772.method_1727(text);
        int screenWidth = mc.method_22683().method_4486();
        int screenHeight = mc.method_22683().method_4502();
        int x = (int)((double)screenWidth * (this.hudX.getValue() / 100.0)) - width / 2;
        int y = (int)((double)screenHeight * (this.hudY.getValue() / 100.0));
        x = Math.max(0, Math.min(x, screenWidth - width));
        Objects.requireNonNull(AutoArmorModule.mc.field_1772);
        y = Math.max(0, Math.min(y, screenHeight - 9));
        event.getContext().method_51433(AutoArmorModule.mc.field_1772, text, x, y, color, true);
    }

    private void handleSwitchBinding() {
        if (this.autoSwitch.getValue().booleanValue()) {
            this.handleAutoSwitch();
            return;
        }
        if (AutoArmorModule.mc.field_1755 != null || this.switchArmorKey.getValue().isEmpty()) {
            this.switchKeyPressed = false;
            return;
        }
        boolean pressed = this.switchArmorKey.getValue().isDown();
        if (pressed && !this.switchKeyPressed) {
            this.startSwitchArmor(null);
        }
        this.switchKeyPressed = pressed;
    }

    private void handleAutoSwitch() {
        if (!this.switchTasks.isEmpty() || !this.isPlayerInventoryOpen()) {
            return;
        }
        EnchantType desired = EnchantType.BLAST_PROTECTION;
        if (this.switchMode.getValue() == AutoSwitchMode.ITEM) {
            if (this.isHoldingWeapon() || this.isNearbyEnemyUsingSword()) {
                desired = EnchantType.PROTECTION;
            }
        } else if (this.isInsideBlock()) {
            desired = EnchantType.PROTECTION;
        }
        if (desired == this.currentAutoSwitchType) {
            return;
        }
        if (this.detectCurrentArmorType() == desired) {
            this.currentAutoSwitchType = desired;
            return;
        }
        this.currentAutoSwitchType = desired;
        this.startSwitchArmor(desired);
    }

    private void startSwitchArmor(EnchantType forcedType) {
        if (!this.isPlayerInventoryOpen()) {
            return;
        }
        this.switchTasks.clear();
        EnchantType target = forcedType != null ? forcedType : (this.detectCurrentArmorType() == EnchantType.BLAST_PROTECTION ? EnchantType.PROTECTION : EnchantType.BLAST_PROTECTION);
        this.addSwitchTask(class_1304.field_6169, target, this.switchHead.getValue());
        this.addSwitchTask(class_1304.field_6174, target, this.switchChest.getValue());
        this.addSwitchTask(class_1304.field_6172, target, this.switchLegs.getValue());
        this.addSwitchTask(class_1304.field_6166, target, this.switchFeet.getValue());
        if (this.switchTasks.isEmpty()) {
            return;
        }
        this.switchTargetType = target;
        this.switchTickDelay = 0;
        this.updatePriorities(target);
    }

    private void tickSwitchQueue() {
        if (!this.isPlayerInventoryOpen()) {
            return;
        }
        if (this.switchTickDelay-- > 0) {
            return;
        }
        SwitchTask task = this.switchTasks.pollFirst();
        if (task == null) {
            return;
        }
        this.equip(task.inventorySlot(), task.slot());
        this.switchTickDelay = this.switchDelay.getValue();
        if (this.switchTasks.isEmpty() && this.notifyMode.getValue() == NotifyMode.CHAT) {
            AutoArmorModule.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)("[AutoArmor] Switched to " + AutoArmorModule.displayName(this.switchTargetType))), false);
        }
    }

    private void addSwitchTask(class_1304 slot, EnchantType target, boolean enabled) {
        if (!enabled || slot == class_1304.field_6174 && this.shouldHandleAutoElytra()) {
            return;
        }
        class_1799 worn = AutoArmorModule.mc.field_1724.method_6118(slot);
        if (worn.method_31574(class_1802.field_8833) || !AutoArmorModule.isArmorForSlot(worn, slot)) {
            return;
        }
        if (this.mainEnchantType(worn) == target) {
            return;
        }
        int bestSlot = -1;
        int bestProtection = Integer.MIN_VALUE;
        for (int inventorySlot = 0; inventorySlot < 36; ++inventorySlot) {
            int protection;
            class_1799 candidate = AutoArmorModule.mc.field_1724.method_31548().method_5438(inventorySlot);
            if (candidate.method_31574(class_1802.field_8833) || !AutoArmorModule.isArmorForSlot(candidate, slot) || this.mainEnchantType(candidate) != target || this.isCursed(candidate) || this.antiBroken.getValue().booleanValue() && this.countArmorForSlot(slot) <= 1 && this.isDurabilityLow(candidate) && this.hasEnemyNearby() || (protection = this.rawProtection(candidate)) <= bestProtection) continue;
            bestProtection = protection;
            bestSlot = inventorySlot;
        }
        if (bestSlot != -1) {
            this.switchTasks.addLast(new SwitchTask(slot, bestSlot));
        }
    }

    private void updatePriorities(EnchantType target) {
        EnchantPriority priority;
        EnchantPriority enchantPriority = priority = target == EnchantType.BLAST_PROTECTION ? EnchantPriority.BLAST : EnchantPriority.PROTECTION;
        if (this.switchHead.getValue().booleanValue()) {
            this.head.setValue(priority);
        }
        if (this.switchChest.getValue().booleanValue()) {
            this.body.setValue(priority);
        }
        if (this.switchLegs.getValue().booleanValue()) {
            this.tights.setValue(priority);
        }
        if (this.switchFeet.getValue().booleanValue()) {
            this.feet.setValue(FeetPriority.PROTECTION);
        }
    }

    private void equipBestArmor() {
        int elytraSlot;
        if (this.shouldHandleAutoElytra() && (elytraSlot = this.findUsableElytraSlot()) != -1 && !AutoArmorModule.isUsableElytra(AutoArmorModule.mc.field_1724.method_6118(class_1304.field_6174))) {
            this.equip(elytraSlot, class_1304.field_6174);
            return;
        }
        for (class_1304 slot : new class_1304[]{class_1304.field_6166, class_1304.field_6172, class_1304.field_6174, class_1304.field_6169}) {
            class_1799 worn = AutoArmorModule.mc.field_1724.method_6118(slot);
            if (slot == class_1304.field_6174 && (this.shouldHandleAutoElytra() || this.isElytraFlyActive() && worn.method_31574(class_1802.field_8833))) continue;
            int currentScore = this.protectionScore(worn);
            int candidateSlot = -1;
            int bestScore = currentScore;
            for (int inventorySlot = 0; inventorySlot < 36; ++inventorySlot) {
                int score;
                class_1799 candidate = AutoArmorModule.mc.field_1724.method_31548().method_5438(inventorySlot);
                if (!this.fitsSlot(candidate, slot) || this.isCursed(candidate) || this.antiBroken.getValue().booleanValue() && this.countArmorForSlot(slot) <= 1 && this.isDurabilityLow(candidate) && this.hasEnemyNearby() || (score = this.protectionScore(candidate)) <= bestScore) continue;
                bestScore = score;
                candidateSlot = inventorySlot;
            }
            if (candidateSlot == -1) continue;
            this.equip(candidateSlot, slot);
            return;
        }
    }

    private int findUsableElytraSlot() {
        for (int inventorySlot = 0; inventorySlot < 36; ++inventorySlot) {
            class_1799 candidate = AutoArmorModule.mc.field_1724.method_31548().method_5438(inventorySlot);
            if (!candidate.method_31574(class_1802.field_8833) || !AutoArmorModule.isUsableElytra(candidate)) continue;
            return inventorySlot;
        }
        return -1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void equip(int inventorySlot, class_1304 armorSlot) {
        if (inventorySlot < 0 || inventorySlot >= 36 || !this.isPlayerInventoryOpen()) {
            return;
        }
        int armorMenuSlot = AutoArmorModule.armorMenuSlot(armorSlot);
        if (armorMenuSlot < 0) {
            return;
        }
        if (inventorySlot < 9) {
            if (this.hotbarSwap.getValue() == HotbarSwapMode.SWAP) {
                AutoArmorModule.mc.field_1761.method_2906(AutoArmorModule.mc.field_1724.field_7498.field_7763, armorMenuSlot, inventorySlot, class_1713.field_7791, (class_1657)AutoArmorModule.mc.field_1724);
            } else {
                this.useHotbarArmor(inventorySlot);
            }
            return;
        }
        if (this.inventorySwap.getValue() == InventorySwapMode.CLICK_SLOT) {
            int inventoryMenuSlot = inventorySlot;
            AutoArmorModule.mc.field_1761.method_2906(AutoArmorModule.mc.field_1724.field_7498.field_7763, inventoryMenuSlot, 0, class_1713.field_7790, (class_1657)AutoArmorModule.mc.field_1724);
            AutoArmorModule.mc.field_1761.method_2906(AutoArmorModule.mc.field_1724.field_7498.field_7763, armorMenuSlot, 0, class_1713.field_7790, (class_1657)AutoArmorModule.mc.field_1724);
            AutoArmorModule.mc.field_1761.method_2906(AutoArmorModule.mc.field_1724.field_7498.field_7763, inventoryMenuSlot, 0, class_1713.field_7790, (class_1657)AutoArmorModule.mc.field_1724);
        } else {
            int selected = AutoArmorModule.mc.field_1724.method_31548().method_67532();
            AutoArmorModule.mc.field_1761.method_2906(AutoArmorModule.mc.field_1724.field_7498.field_7763, inventorySlot, selected, class_1713.field_7791, (class_1657)AutoArmorModule.mc.field_1724);
            try {
                AutoArmorModule.mc.field_1761.method_2919((class_1657)AutoArmorModule.mc.field_1724, class_1268.field_5808);
            }
            finally {
                AutoArmorModule.mc.field_1761.method_2906(AutoArmorModule.mc.field_1724.field_7498.field_7763, inventorySlot, selected, class_1713.field_7791, (class_1657)AutoArmorModule.mc.field_1724);
            }
        }
    }

    private void useHotbarArmor(int slot) {
        int previous = AutoArmorModule.mc.field_1724.method_31548().method_67532();
        AutoArmorModule.mc.field_1724.method_31548().method_61496(slot);
        AutoArmorModule.mc.field_1761.method_2911();
        try {
            AutoArmorModule.mc.field_1761.method_2919((class_1657)AutoArmorModule.mc.field_1724, class_1268.field_5808);
        }
        finally {
            AutoArmorModule.mc.field_1724.method_31548().method_61496(previous);
            AutoArmorModule.mc.field_1761.method_2911();
        }
    }

    private int protectionScore(class_1799 stack) {
        if (stack.method_7960()) {
            return -1;
        }
        if (this.isCursed(stack)) {
            return Integer.MIN_VALUE;
        }
        if (stack.method_31574(class_1802.field_8833)) {
            return AutoArmorModule.isUsableElytra(stack) && this.shouldHandleAutoElytra() ? 1 : 0;
        }
        class_10192 equippable = (class_10192)stack.method_58694(class_9334.field_54196);
        if (equippable == null || !AutoArmorModule.isHumanoidArmorSlot(equippable.comp_3174())) {
            return 0;
        }
        int protectionMultiplier = this.priorityFor(equippable.comp_3174()) == EnchantPriority.PROTECTION ? 2 : 1;
        int blastMultiplier = this.priorityFor(equippable.comp_3174()) == EnchantPriority.BLAST ? 2 : 1;
        return AutoArmorModule.armorValue(stack, equippable.comp_3174()) + EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9111, stack) * protectionMultiplier + EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9107, stack) * blastMultiplier;
    }

    private int rawProtection(class_1799 stack) {
        class_10192 equippable = (class_10192)stack.method_58694(class_9334.field_54196);
        if (equippable == null || !AutoArmorModule.isHumanoidArmorSlot(equippable.comp_3174())) {
            return 0;
        }
        return AutoArmorModule.armorValue(stack, equippable.comp_3174()) + EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9111, stack) + EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9107, stack);
    }

    private EnchantType mainEnchantType(class_1799 stack) {
        int protection = EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9111, stack);
        int blast = EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9107, stack);
        if (blast > protection) {
            return EnchantType.BLAST_PROTECTION;
        }
        if (protection > 0) {
            return EnchantType.PROTECTION;
        }
        if (blast > 0) {
            return EnchantType.BLAST_PROTECTION;
        }
        return EnchantType.NONE;
    }

    private EnchantType detectCurrentArmorType() {
        EnchantType type;
        int protection = 0;
        int blast = 0;
        if (this.switchHead.getValue().booleanValue()) {
            type = this.mainEnchantType(AutoArmorModule.mc.field_1724.method_6118(class_1304.field_6169));
            if (type == EnchantType.PROTECTION) {
                ++protection;
            } else if (type == EnchantType.BLAST_PROTECTION) {
                ++blast;
            }
        }
        if (this.switchChest.getValue().booleanValue()) {
            type = this.mainEnchantType(AutoArmorModule.mc.field_1724.method_6118(class_1304.field_6174));
            if (type == EnchantType.PROTECTION) {
                ++protection;
            } else if (type == EnchantType.BLAST_PROTECTION) {
                ++blast;
            }
        }
        if (this.switchLegs.getValue().booleanValue()) {
            type = this.mainEnchantType(AutoArmorModule.mc.field_1724.method_6118(class_1304.field_6172));
            if (type == EnchantType.PROTECTION) {
                ++protection;
            } else if (type == EnchantType.BLAST_PROTECTION) {
                ++blast;
            }
        }
        if (this.switchFeet.getValue().booleanValue()) {
            type = this.mainEnchantType(AutoArmorModule.mc.field_1724.method_6118(class_1304.field_6166));
            if (type == EnchantType.PROTECTION) {
                ++protection;
            } else if (type == EnchantType.BLAST_PROTECTION) {
                ++blast;
            }
        }
        return blast > protection ? EnchantType.BLAST_PROTECTION : EnchantType.PROTECTION;
    }

    private boolean fitsSlot(class_1799 stack, class_1304 slot) {
        if (stack.method_31574(class_1802.field_8833)) {
            return slot == class_1304.field_6174 && this.shouldHandleAutoElytra() && AutoArmorModule.isUsableElytra(stack);
        }
        return AutoArmorModule.isArmorForSlot(stack, slot);
    }

    private boolean isCursed(class_1799 stack) {
        return this.ignoreCurse.getValue() != false && EnchantmentUtil.has((class_5321<class_1887>)class_1893.field_9113, stack);
    }

    private EnchantPriority priorityFor(class_1304 slot) {
        return switch (slot) {
            case class_1304.field_6169 -> this.head.getValue();
            case class_1304.field_6174 -> this.body.getValue();
            case class_1304.field_6172 -> this.tights.getValue();
            case class_1304.field_6166 -> {
                if (this.feet.getValue() == FeetPriority.PROTECTION) {
                    yield EnchantPriority.PROTECTION;
                }
                yield EnchantPriority.BLAST;
            }
            default -> EnchantPriority.PROTECTION;
        };
    }

    private static boolean isArmorForSlot(class_1799 stack, class_1304 slot) {
        class_10192 equippable = (class_10192)stack.method_58694(class_9334.field_54196);
        return equippable != null && equippable.comp_3174() == slot && AutoArmorModule.isHumanoidArmorSlot(slot);
    }

    private static boolean isHumanoidArmorSlot(class_1304 slot) {
        return slot == class_1304.field_6169 || slot == class_1304.field_6174 || slot == class_1304.field_6172 || slot == class_1304.field_6166;
    }

    private static int armorValue(class_1799 stack, class_1304 slot) {
        class_9285 modifiers = (class_9285)stack.method_58695(class_9334.field_49636, (Object)class_9285.field_49326);
        return (int)Math.round(modifiers.method_57481(class_5134.field_23724, 0.0, slot));
    }

    private static boolean isUsableElytra(class_1799 stack) {
        return stack.method_31574(class_1802.field_8833) && (!stack.method_7963() || stack.method_7919() < stack.method_7936() - 1);
    }

    private boolean isHoldingWeapon() {
        class_1799 held = AutoArmorModule.mc.field_1724.method_6047();
        return held.method_31573(class_3489.field_42611) || held.method_31573(class_3489.field_42612) || held.method_31574(class_1802.field_49814) || held.method_31574(class_1802.field_8547);
    }

    private boolean isNearbyEnemyUsingSword() {
        if (!AutoArmorModule.mc.field_1724.method_6115()) {
            return false;
        }
        double maxDistance = this.switchRange.getValue() * this.switchRange.getValue();
        for (class_1657 player : AutoArmorModule.mc.field_1687.method_18456()) {
            if (player == AutoArmorModule.mc.field_1724 || !player.method_5805() || OyVey.friendManager.isFriend(player) || AutoArmorModule.mc.field_1724.method_5858((class_1297)player) > maxDistance || !player.method_6047().method_31573(class_3489.field_42611) && !player.method_6079().method_31573(class_3489.field_42611)) continue;
            return true;
        }
        return false;
    }

    private boolean shouldHandleAutoElytra() {
        return this.autoElytra.getValue() != false && (ElytraFlyPlusModule.isAutoElytraActive() || ElytraFlyModule.getInstance() != null && ElytraFlyModule.getInstance().isEnabled());
    }

    private boolean isElytraFlyActive() {
        return ElytraFlyPlusModule.isAutoElytraActive() || ElytraFlyModule.getInstance() != null && ElytraFlyModule.getInstance().isEnabled();
    }

    private boolean isInsideBlock() {
        return AutoArmorModule.mc.field_1687.method_20812((class_1297)AutoArmorModule.mc.field_1724, AutoArmorModule.mc.field_1724.method_5829().method_1011(1.0E-7)).iterator().hasNext();
    }

    private boolean isPlayerInventoryOpen() {
        return AutoArmorModule.mc.field_1724.field_7512 == AutoArmorModule.mc.field_1724.field_7498;
    }

    private boolean isInventoryContext() {
        return AutoArmorModule.mc.field_1755 == null || AutoArmorModule.mc.field_1755 instanceof class_429 || AutoArmorModule.mc.field_1755 instanceof class_408 || AutoArmorModule.mc.field_1755 instanceof class_490 || AutoArmorModule.mc.field_1755 instanceof class_433;
    }

    private boolean isMoving() {
        return AutoArmorModule.mc.field_1724.method_18798().method_37268() > 1.0E-6;
    }

    private static int armorMenuSlot(class_1304 slot) {
        return switch (slot) {
            case class_1304.field_6169 -> 5;
            case class_1304.field_6174 -> 6;
            case class_1304.field_6172 -> 7;
            case class_1304.field_6166 -> 8;
            default -> -1;
        };
    }

    private static String displayName(EnchantType type) {
        return type == EnchantType.BLAST_PROTECTION ? "Blast Protection" : "Protection";
    }

    @Override
    public String getInfo() {
        return this.switchArmor.getValue() != false && this.currentDisplayType != EnchantType.NONE ? AutoArmorModule.displayName(this.currentDisplayType) : null;
    }

    public static enum EnchantPriority {
        BLAST,
        PROTECTION;

    }

    public static enum FeetPriority {
        BLAST,
        PROTECTION;

    }

    public static enum HotbarSwapMode {
        SWAP,
        SWITCH;

    }

    public static enum InventorySwapMode {
        CLICK_SLOT,
        PICK;

    }

    public static enum NotifyMode {
        CHAT,
        HUD,
        NONE;

    }

    public static enum AutoSwitchMode {
        ITEM,
        INSIDE_BLOCK;

    }

    private static enum EnchantType {
        PROTECTION,
        BLAST_PROTECTION,
        NONE;

    }

    private record SwitchTask(class_1304 slot, int inventorySlot) {
    }
}

