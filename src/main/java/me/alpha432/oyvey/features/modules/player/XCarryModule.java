/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1844
 *  net.minecraft.class_2480
 *  net.minecraft.class_2815
 *  net.minecraft.class_2960
 *  net.minecraft.class_408
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 *  net.minecraft.class_6880$class_6883
 *  net.minecraft.class_7923
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_2480;
import net.minecraft.class_2815;
import net.minecraft.class_2960;
import net.minecraft.class_408;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_490;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class XCarryModule
extends Module {
    public static XCarryModule INSTANCE;
    private class_437 lastScreen = null;
    public final Setting<Boolean> sorter = this.bool("Sorter", true);
    public final Setting<Integer> sorterDelay = this.num("Delay", 50, 0, 500);
    public final Setting<Boolean> useKitPosition = this.bool("UseKitPosition", false);
    public final Setting<String> kitName = new Setting<String>("KitName", "default");
    public final Setting<Boolean> slot1Enable = this.bool("Slot1", true);
    public final Setting<SlotItem> slot1Item = this.mode("Slot1Item", SlotItem.Crystal);
    public final Setting<Integer> slot1Amount = this.num("Slot1Amount", 4, 0, 10);
    public final Setting<Boolean> slot2Enable = this.bool("Slot2", true);
    public final Setting<SlotItem> slot2Item = this.mode("Slot2Item", SlotItem.TurtlePotion);
    public final Setting<Integer> slot2Amount = this.num("Slot2Amount", 4, 0, 10);
    public final Setting<Boolean> slot3Enable = this.bool("Slot3", true);
    public final Setting<SlotItem> slot3Item = this.mode("Slot3Item", SlotItem.Totem);
    public final Setting<Integer> slot3Amount = this.num("Slot3Amount", 2, 0, 10);
    public final Setting<Boolean> slot4Enable = this.bool("Slot4", true);
    public final Setting<SlotItem> slot4Item = this.mode("Slot4Item", SlotItem.NetheriteHelmet);
    public final Setting<Integer> slot4Amount = this.num("Slot4Amount", 2, 0, 10);
    private final Timer sorterTimer = new Timer();
    private final Map<Integer, class_1792> loadedKit = new HashMap<Integer, class_1792>();
    private String lastLoadedKitName = "";

    public XCarryModule() {
        super("XCarry", "Stores items in crafting slots and auto-sorts inventory.", Module.Category.PLAYER);
        INSTANCE = this;
        this.sorterDelay.setParent(this.sorter);
        this.useKitPosition.setParent(this.sorter);
        this.kitName.setParent(this.useKitPosition);
        this.slot1Item.setParent(this.slot1Enable);
        this.slot1Amount.setParent(this.slot1Enable);
        this.slot2Item.setParent(this.slot2Enable);
        this.slot2Amount.setParent(this.slot2Enable);
        this.slot3Item.setParent(this.slot3Enable);
        this.slot3Amount.setParent(this.slot3Enable);
        this.slot4Item.setParent(this.slot4Enable);
        this.slot4Amount.setParent(this.slot4Enable);
    }

    @Override
    public void onDisable() {
        this.lastScreen = null;
        this.loadedKit.clear();
        this.lastLoadedKitName = "";
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        String currentKitName;
        if (XCarryModule.nullCheck()) {
            return;
        }
        if (!(XCarryModule.mc.field_1755 == null || XCarryModule.mc.field_1755 instanceof class_433 || XCarryModule.mc.field_1755 instanceof class_408 || XCarryModule.mc.field_1755 instanceof OyVeyGui)) {
            this.lastScreen = XCarryModule.mc.field_1755;
        }
        if (!this.sorter.getValue().booleanValue()) {
            return;
        }
        if (XCarryModule.mc.field_1724.field_7512 != XCarryModule.mc.field_1724.field_7498) {
            return;
        }
        if (this.useKitPosition.getValue().booleanValue() && !(currentKitName = this.kitName.getValue()).equals(this.lastLoadedKitName)) {
            this.loadKit(currentKitName);
            this.lastLoadedKitName = currentKitName;
        }
        if (this.sorterTimer.passedMs(this.sorterDelay.getValue().intValue()) && this.tickSorter()) {
            this.sorterTimer.reset();
        }
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        if (XCarryModule.nullCheck()) {
            return;
        }
        if (this.lastScreen instanceof class_490 && event.getPacket() instanceof class_2815) {
            event.cancel();
        }
    }

    private void loadKit(String name) {
        this.loadedKit.clear();
        if (name == null || name.isEmpty()) return;
        Path path = AutoRegearModule.getKitPath(name);
        if (path == null || !Files.isRegularFile(path)) return;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split(":");
                if (parts.length < 3) continue;
                try {
                    int slot = Integer.parseInt(parts[0].trim());
                    if (slot < 0 || slot >= 36) continue;
                    class_2960 id = class_2960.method_60654(parts[1].trim() + ":" + parts[2].trim());
                    class_1792 item = class_7923.field_41178.method_10223(id).map(class_6880.class_6883::comp_349).orElse(class_1802.field_8162);
                    if (item != class_1802.field_8162) this.loadedKit.put(slot, item);
                } catch (NumberFormatException ignored) { }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private boolean tickSorter() {
        Setting[] enables = new Setting[]{this.slot1Enable, this.slot2Enable, this.slot3Enable, this.slot4Enable};
        Setting[] items = new Setting[]{this.slot1Item, this.slot2Item, this.slot3Item, this.slot4Item};
        Setting[] amounts = new Setting[]{this.slot1Amount, this.slot2Amount, this.slot3Amount, this.slot4Amount};
        for (int idx = 0; idx < 4; ++idx) {
            int amount;
            SlotItem type;
            int craftSlot;
            if (!((Boolean)enables[idx].getValue()).booleanValue() || !this.handleSlot(craftSlot = idx + 1, type = (SlotItem)((Object)items[idx].getValue()), amount = ((Integer)amounts[idx].getValue()).intValue())) continue;
            return true;
        }
        return false;
    }

    private boolean handleSlot(int craftSlot, SlotItem type, int amount) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.handleStackableItem(craftSlot, class_1802.field_8301, amount);
            case 2 -> this.handleStackableItem(craftSlot, class_1802.field_8287, amount);
            case 3 -> this.handleStackableItem(craftSlot, class_1802.field_8786, amount);
            case 1 -> this.handleTurtlePotion(craftSlot, amount);
            case 4 -> this.handleTotem(craftSlot, amount);
            case 5 -> this.handleArmor(craftSlot, class_1802.field_22027, amount);
            case 6 -> this.handleArmor(craftSlot, class_1802.field_22028, amount);
            case 7 -> this.handleArmor(craftSlot, class_1802.field_22029, amount);
            case 8 -> this.handleArmor(craftSlot, class_1802.field_22030, amount);
            case 9 -> this.handleShulkerBox(craftSlot, amount);
        };
    }

    private boolean retrieveFromCraft(int craftSlot, class_1792 item) {
        if (!this.useKitPosition.getValue().booleanValue() || this.loadedKit.isEmpty()) {
            this.shiftClick(craftSlot);
            return true;
        }
        for (Map.Entry<Integer, class_1792> entry : this.loadedKit.entrySet()) {
            int uiSlot;
            if (entry.getValue() != item || (uiSlot = this.invIndexToUiSlot(entry.getKey())) == -1 || !XCarryModule.mc.field_1724.field_7498.method_7611(uiSlot).method_7677().method_7960()) continue;
            this.moveFromCraftToSlot(craftSlot, uiSlot);
            return true;
        }
        this.shiftClick(craftSlot);
        return true;
    }

    private boolean handleArmor(int craftSlot, class_1792 targetItem, int amount) {
        class_1799 craftStack = this.getCraftStack(craftSlot);
        int armorSlot = this.getArmorSlotForItem(targetItem);
        if (armorSlot == -1) {
            return false;
        }
        if (armorSlot == 6) {
            int chestEquipped = this.countChestEquipmentInSlot();
            if (chestEquipped == 0) {
                int srcInBag = this.findItemInInv(targetItem);
                if (srcInBag != -1) {
                    this.moveToArmorSlot(srcInBag, armorSlot);
                    return true;
                }
                if (craftStack.method_31574(targetItem)) {
                    this.moveToArmorSlot(craftSlot, armorSlot);
                    return true;
                }
                if (!craftStack.method_7960()) {
                    this.shiftClick(craftSlot);
                    return true;
                }
                return false;
            }
        } else {
            int equippedCount = this.countInRange(targetItem, 5, 8);
            if (equippedCount == 0) {
                int srcInBag = this.findItemInInv(targetItem);
                if (srcInBag != -1) {
                    this.moveToArmorSlot(srcInBag, armorSlot);
                    return true;
                }
                if (craftStack.method_31574(targetItem)) {
                    this.moveToArmorSlot(craftSlot, armorSlot);
                    return true;
                }
                if (!craftStack.method_7960()) {
                    this.shiftClick(craftSlot);
                    return true;
                }
                return false;
            }
        }
        int bagCount = this.countInRange(targetItem, 9, 44);
        if (amount == 0) {
            if (bagCount > 0) {
                int src;
                if (!craftStack.method_7960() && !craftStack.method_31574(targetItem)) {
                    this.shiftClick(craftSlot);
                    return true;
                }
                if (craftStack.method_7960() && (src = this.findItemInInv(targetItem)) != -1) {
                    this.moveToCraft(src, craftSlot);
                    return true;
                }
            } else if (!craftStack.method_7960() && !craftStack.method_31574(targetItem)) {
                this.shiftClick(craftSlot);
                return true;
            }
        } else if (bagCount < amount) {
            if (craftStack.method_31574(targetItem)) {
                return this.retrieveFromCraft(craftSlot, targetItem);
            }
            if (!craftStack.method_7960()) {
                this.shiftClick(craftSlot);
                return true;
            }
        } else if (bagCount > amount) {
            int src;
            if (!craftStack.method_7960() && !craftStack.method_31574(targetItem)) {
                this.shiftClick(craftSlot);
                return true;
            }
            if (craftStack.method_7960() && (src = this.findItemInInv(targetItem)) != -1) {
                this.moveToCraft(src, craftSlot);
                return true;
            }
        } else if (!craftStack.method_7960() && !craftStack.method_31574(targetItem)) {
            this.shiftClick(craftSlot);
            return true;
        }
        return false;
    }

    private boolean isChestEquipment(class_1792 item) {
        return item == class_1802.field_8577 || item == class_1802.field_8873 || item == class_1802.field_8523 || item == class_1802.field_8678 || item == class_1802.field_8058 || item == class_1802.field_22028 || item == class_1802.field_8833;
    }

    private int countChestEquipmentInSlot() {
        class_1799 stack = XCarryModule.mc.field_1724.field_7498.method_7611(6).method_7677();
        return this.isChestEquipment(stack.method_7909()) ? 1 : 0;
    }

    private int getArmorSlotForItem(class_1792 item) {
        if (item == class_1802.field_8267 || item == class_1802.field_8283 || item == class_1802.field_8743 || item == class_1802.field_8862 || item == class_1802.field_8805 || item == class_1802.field_22027 || item == class_1802.field_8090) {
            return 5;
        }
        if (this.isChestEquipment(item)) {
            return 6;
        }
        if (item == class_1802.field_8570 || item == class_1802.field_8218 || item == class_1802.field_8396 || item == class_1802.field_8416 || item == class_1802.field_8348 || item == class_1802.field_22029) {
            return 7;
        }
        if (item == class_1802.field_8370 || item == class_1802.field_8313 || item == class_1802.field_8660 || item == class_1802.field_8753 || item == class_1802.field_8285 || item == class_1802.field_22030) {
            return 8;
        }
        return -1;
    }

    private void moveToArmorSlot(int srcSlot, int armorSlot) {
        int id = XCarryModule.mc.field_1724.field_7498.field_7763;
        XCarryModule.mc.field_1761.method_2906(id, srcSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
        XCarryModule.mc.field_1761.method_2906(id, armorSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
    }

    private boolean handleStackableItem(int craftSlot, class_1792 targetItem, int keepStacks) {
        int targetCount = keepStacks * 64;
        int total = this.countTotalInInv(targetItem);
        class_1799 craftStack = this.getCraftStack(craftSlot);
        if (total < targetCount) {
            if (craftStack.method_31574(targetItem)) {
                return this.retrieveFromCraft(craftSlot, targetItem);
            }
            if (!craftStack.method_7960()) {
                this.shiftClick(craftSlot);
                return true;
            }
        } else if (total > targetCount) {
            int src;
            if (!craftStack.method_7960() && !craftStack.method_31574(targetItem)) {
                this.shiftClick(craftSlot);
                return true;
            }
            if (craftStack.method_7960()) {
                int src2 = this.findSafeStackToPush(targetItem, total, targetCount);
                if (src2 != -1) {
                    this.moveToCraft(src2, craftSlot);
                    return true;
                }
            } else if (craftStack.method_7947() < craftStack.method_7914() && (src = this.findSafeStackToPush(targetItem, total, targetCount, craftStack)) != -1) {
                this.mergeToCraft(src, craftSlot);
                return true;
            }
        } else if (!craftStack.method_7960() && !craftStack.method_31574(targetItem)) {
            this.shiftClick(craftSlot);
            return true;
        }
        return false;
    }

    private boolean handleTurtlePotion(int craftSlot, int keepCount) {
        int count = this.countTurtlePotionInInv();
        class_1799 craftStack = this.getCraftStack(craftSlot);
        boolean isTurtle = this.isTurtlePotion(craftStack);
        if (count < keepCount) {
            if (isTurtle) {
                return this.retrieveFromCraft(craftSlot, class_1802.field_8574);
            }
            if (!craftStack.method_7960()) {
                this.shiftClick(craftSlot);
                return true;
            }
        } else if (count > keepCount) {
            int src;
            if (!craftStack.method_7960() && !isTurtle) {
                this.shiftClick(craftSlot);
                return true;
            }
            if (craftStack.method_7960() && (src = this.findTurtlePotionInInv()) != -1) {
                this.moveToCraft(src, craftSlot);
                return true;
            }
        } else if (!craftStack.method_7960() && !isTurtle) {
            this.shiftClick(craftSlot);
            return true;
        }
        return false;
    }

    private boolean handleTotem(int craftSlot, int keepCount) {
        int count = this.countInRange(class_1802.field_8288, 9, 44);
        class_1799 craftStack = this.getCraftStack(craftSlot);
        boolean isTotem = craftStack.method_31574(class_1802.field_8288);
        if (count < keepCount) {
            if (isTotem) {
                return this.retrieveFromCraft(craftSlot, class_1802.field_8288);
            }
            if (!craftStack.method_7960()) {
                this.shiftClick(craftSlot);
                return true;
            }
        } else if (count > keepCount) {
            int src;
            if (!craftStack.method_7960() && !isTotem) {
                this.shiftClick(craftSlot);
                return true;
            }
            if (craftStack.method_7960() && (src = this.findItemInInv(class_1802.field_8288)) != -1) {
                this.moveToCraft(src, craftSlot);
                return true;
            }
        } else if (!craftStack.method_7960() && !isTotem) {
            this.shiftClick(craftSlot);
            return true;
        }
        return false;
    }

    private boolean handleShulkerBox(int craftSlot, int keepCount) {
        int count = this.countShulkerBoxInInv();
        class_1799 craftStack = this.getCraftStack(craftSlot);
        boolean isShulker = this.isShulkerBox(craftStack.method_7909());
        if (count < keepCount) {
            if (isShulker) {
                return this.retrieveFromCraft(craftSlot, craftStack.method_7909());
            }
            if (!craftStack.method_7960()) {
                this.shiftClick(craftSlot);
                return true;
            }
        } else if (count > keepCount) {
            int src;
            if (!craftStack.method_7960() && !isShulker) {
                this.shiftClick(craftSlot);
                return true;
            }
            if (craftStack.method_7960() && (src = this.findShulkerBoxInInv()) != -1) {
                this.moveToCraft(src, craftSlot);
                return true;
            }
        } else if (!craftStack.method_7960() && !isShulker) {
            this.shiftClick(craftSlot);
            return true;
        }
        return false;
    }

    private int invIndexToUiSlot(int invIndex) {
        if (invIndex < 0 || invIndex > 35) {
            return -1;
        }
        if (invIndex < 9) {
            return 36 + invIndex;
        }
        return invIndex;
    }

    private void moveFromCraftToSlot(int craftSlot, int targetUiSlot) {
        int id = XCarryModule.mc.field_1724.field_7498.field_7763;
        XCarryModule.mc.field_1761.method_2906(id, craftSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
        XCarryModule.mc.field_1761.method_2906(id, targetUiSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
    }

    private class_1799 getCraftStack(int craftSlot) {
        return XCarryModule.mc.field_1724.field_7498.method_7611(craftSlot).method_7677();
    }

    private void shiftClick(int slot) {
        XCarryModule.mc.field_1761.method_2906(XCarryModule.mc.field_1724.field_7498.field_7763, slot, 0, class_1713.field_7794, (class_1657)XCarryModule.mc.field_1724);
    }

    private void moveToCraft(int invSlot, int craftSlot) {
        int id = XCarryModule.mc.field_1724.field_7498.field_7763;
        XCarryModule.mc.field_1761.method_2906(id, invSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
        XCarryModule.mc.field_1761.method_2906(id, craftSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
    }

    private void mergeToCraft(int invSlot, int craftSlot) {
        int id = XCarryModule.mc.field_1724.field_7498.field_7763;
        XCarryModule.mc.field_1761.method_2906(id, invSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
        XCarryModule.mc.field_1761.method_2906(id, craftSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
        XCarryModule.mc.field_1761.method_2906(id, invSlot, 0, class_1713.field_7790, (class_1657)XCarryModule.mc.field_1724);
    }

    private int countTotalInInv(class_1792 item) {
        int total = 0;
        for (int i = 9; i <= 44; ++i) {
            class_1799 s = XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677();
            if (!s.method_31574(item)) continue;
            total += s.method_7947();
        }
        return total;
    }

    private int countInRange(class_1792 item, int from, int to) {
        int count = 0;
        for (int i = from; i <= to; ++i) {
            if (!XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677().method_31574(item)) continue;
            ++count;
        }
        return count;
    }

    private int countTurtlePotionInInv() {
        int count = 0;
        for (int i = 9; i <= 44; ++i) {
            if (!this.isTurtlePotion(XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677())) continue;
            ++count;
        }
        return count;
    }

    private int countShulkerBoxInInv() {
        int count = 0;
        for (int i = 9; i <= 44; ++i) {
            if (!this.isShulkerBox(XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677().method_7909())) continue;
            ++count;
        }
        return count;
    }

    private int findItemInInv(class_1792 item) {
        for (int i = 9; i <= 44; ++i) {
            if (!XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677().method_31574(item)) continue;
            return i;
        }
        return -1;
    }

    private int findTurtlePotionInInv() {
        for (int i = 9; i <= 44; ++i) {
            if (!this.isTurtlePotion(XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677())) continue;
            return i;
        }
        return -1;
    }

    private int findShulkerBoxInInv() {
        for (int i = 9; i <= 44; ++i) {
            if (!this.isShulkerBox(XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677().method_7909())) continue;
            return i;
        }
        return -1;
    }

    private int findSafeStackToPush(class_1792 item, int total, int targetCount) {
        return this.findSafeStackToPush(item, total, targetCount, null);
    }

    private int findSafeStackToPush(class_1792 item, int total, int targetCount, class_1799 mergeTarget) {
        int bestSlot = -1;
        int maxCount = -1;
        for (int i = 9; i <= 44; ++i) {
            class_1799 s = XCarryModule.mc.field_1724.field_7498.method_7611(i).method_7677();
            if (!s.method_31574(item) || !this.canMoveStackToCraft(s, mergeTarget) || total - s.method_7947() < targetCount || s.method_7947() <= maxCount) continue;
            maxCount = s.method_7947();
            bestSlot = i;
        }
        return bestSlot;
    }

    private boolean canMoveStackToCraft(class_1799 stack, class_1799 mergeTarget) {
        return mergeTarget == null || mergeTarget.method_7960() || class_1799.method_31577((class_1799)stack, (class_1799)mergeTarget);
    }

    private boolean isTurtlePotion(class_1799 stack) {
        if (stack.method_7960()) {
            return false;
        }
        if (!(stack.method_31574(class_1802.field_8574) || stack.method_31574(class_1802.field_8436) || stack.method_31574(class_1802.field_8150))) {
            return false;
        }
        class_1844 comp = (class_1844)stack.method_58694(class_9334.field_49651);
        if (comp == null) {
            return false;
        }
        for (class_1293 effect : comp.method_57397()) {
            if (effect.method_5579() != class_1294.field_5907 && effect.method_5579().comp_349() != class_1294.field_5907.comp_349()) continue;
            return true;
        }
        return false;
    }

    private boolean isShulkerBox(class_1792 item) {
        class_1747 blockItem;
        return item instanceof class_1747 && (blockItem = (class_1747)item).method_7711() instanceof class_2480;
    }

    public static enum SlotItem {
        Crystal,
        TurtlePotion,
        ExpBottle,
        Cobweb,
        Totem,
        NetheriteHelmet,
        NetheriteChestplate,
        NetheriteLeggings,
        NetheriteBoots,
        ShulkerBox;

    }
}

