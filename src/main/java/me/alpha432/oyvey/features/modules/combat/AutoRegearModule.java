/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1268
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1707
 *  net.minecraft.class_1713
 *  net.minecraft.class_1733
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_2336
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2480
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_2879
 *  net.minecraft.class_2960
 *  net.minecraft.class_3965
 *  net.minecraft.class_6880$class_6883
 *  net.minecraft.class_7923
 *  net.minecraft.class_9288
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.ConfigManager;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_1733;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_2336;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2480;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2879;
import net.minecraft.class_2960;
import net.minecraft.class_3965;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_9288;
import net.minecraft.class_9334;

public class AutoRegearModule
extends Module {
    public static AutoRegearModule INSTANCE;
    public final Setting<String> kitName = this.str("KitName", "default");
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    public final Setting<Double> range = this.num("Range", Double.valueOf(3.0), Double.valueOf(1.0), Double.valueOf(6.0), 0.1);
    public final Setting<Long> regearDelay = this.num("RegearDelay", Long.valueOf(50L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Integer> perAction = this.num("PerAction", Integer.valueOf(10), Integer.valueOf(1), Integer.valueOf(10), 1);
    public final Setting<Long> openDelay = this.num("OpenDelay", Long.valueOf(200L), Long.valueOf(0L), Long.valueOf(500L), 10L);
    public final Setting<Long> placeDelay = this.num("PlaceDelay", Long.valueOf(200L), Long.valueOf(0L), Long.valueOf(500L), 10L);
    public final Setting<Long> enderChestDelay = this.num("EnderChestDelay", Long.valueOf(150L), Long.valueOf(0L), Long.valueOf(500L), 10L);
    public final Setting<Boolean> place = this.bool("Place", true);
    public final Setting<Boolean> take = this.bool("Take", true);
    public final Setting<Boolean> returnExtras = this.bool("ReturnExtras", true);
    public final Setting<Boolean> regearArmor = this.bool("RegearArmor", true);
    public final Setting<Boolean> mine = this.bool("Mine", true);
    public final Setting<Boolean> autoDisable = this.bool("AutoDisable", true);
    public final Setting<Long> disableTime = this.num("DisableTime", Long.valueOf(500L), Long.valueOf(0L), Long.valueOf(2000L), 50L);
    public final Setting<Boolean> enderChest = this.bool("EnderChest", true);
    public final Setting<Boolean> smartSearch = this.bool("SmartSearch", true);
    public final Setting<Integer> armorCoin = this.num("ArmorCoin", Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(5000), 1);
    public final Setting<Integer> weaponCoin = this.num("WeaponCoin", Integer.valueOf(10), Integer.valueOf(1), Integer.valueOf(5000), 1);
    public final Setting<Integer> regearItemCoin = this.num("RegearItemCoin", Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(5000), 1);
    public final Setting<Boolean> silentDisplay = this.bool("SilentDisplay", true);
    public final Setting<Boolean> antiAntiRegear = this.bool("AntiAntiRegear", true);
    private State state = State.IDLE;
    public class_2338 placePos;
    private class_2338 openPos;
    private boolean armorPhaseComplete;
    public boolean silentScreenActive;
    private boolean pendingAction;
    private boolean pendingSilentOpen;
    private long lastActionTime;
    private long lastOpenTime;
    private long lastPlaceTime;
    private long timeoutStart;
    private final Map<Integer, class_1792> targetKit = new HashMap<Integer, class_1792>();

    public AutoRegearModule() {
        super("AutoRegear", "Automatically regears from shulker boxes / ender chests.", Module.Category.COMBAT);
        INSTANCE = this;
    }

    public static boolean shouldSilenceContainerScreen() {
        if (INSTANCE == null || !INSTANCE.isEnabled() || !AutoRegearModule.INSTANCE.silentDisplay.getValue().booleanValue()) {
            return false;
        }
        if (AutoRegearModule.INSTANCE.silentScreenActive) {
            return true;
        }
        return AutoRegearModule.mc.field_1724 != null && (AutoRegearModule.INSTANCE.state == State.OPENING_SHULKER && AutoRegearModule.mc.field_1724.field_7512 instanceof class_1733 || AutoRegearModule.INSTANCE.state == State.OPENING_ECHEST && AutoRegearModule.mc.field_1724.field_7512 instanceof class_1707);
    }

    public static boolean shouldKeepMouseCaptured() {
        if (INSTANCE == null || !INSTANCE.isEnabled() || !AutoRegearModule.INSTANCE.silentDisplay.getValue().booleanValue()) {
            return false;
        }
        return AutoRegearModule.shouldSilenceContainerScreen() || AutoRegearModule.INSTANCE.pendingSilentOpen;
    }

    public boolean isWorking() {
        return this.isEnabled() && this.state != State.IDLE && this.state != State.DONE;
    }

    public static Path getKitsDirectory() {
        return FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("kits");
    }

    public static Path getKitPath(String name) {
        if (name == null || !name.matches("[\\p{L}\\p{N}_-]+")) {
            return null;
        }
        return AutoRegearModule.getKitsDirectory().resolve(name + ".kit").normalize();
    }

    @Override
    public void onEnable() {
        this.resetState();
        if (this.take.getValue().booleanValue() && !this.loadKit(this.kitName.getValue())) {
            Command.sendMessage("{red} [AutoRegear] Failed to load kit: %s.kit", MessageSignatures.FAIL, this.kitName.getValue());
            this.disable();
            return;
        }
        if (AutoRegearModule.nullCheck()) {
            return;
        }
        class_2338 nearby = this.findNearbyShulker();
        if (nearby != null) {
            this.placePos = nearby;
            this.state = State.OPENING_SHULKER;
        }
    }

    @Override
    public void onDisable() {
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
        this.resetState();
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        for (Setting<?> setting : this.getSettings()) {
            if ("Enabled".equals(setting.getName())) continue;
            try {
                JsonElement value = object.get(setting.getName());
                if (value == null || value.isJsonNull()) continue;
                ConfigManager.setValueFromJson(this, setting, value);
            }
            catch (Throwable throwable) {
                OyVey.LOGGER.error("Failed to load AutoRegear setting {}", (Object)setting.getName(), (Object)throwable);
            }
        }
        if (!object.has("Enabled")) {
            return;
        }
        boolean requested = object.get("Enabled").getAsBoolean();
        if (requested && !this.isEnabled()) {
            this.enable();
        } else if (!requested && this.isEnabled()) {
            this.disable();
        }
    }

    private void resetState() {
        long now;
        this.state = State.IDLE;
        this.placePos = null;
        this.openPos = null;
        this.armorPhaseComplete = false;
        this.silentScreenActive = false;
        this.pendingAction = false;
        this.pendingSilentOpen = false;
        this.lastActionTime = now = System.currentTimeMillis();
        this.lastOpenTime = now;
        this.lastPlaceTime = now;
        this.timeoutStart = now;
        this.targetKit.clear();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoRegearModule.nullCheck() || AutoRegearModule.mc.field_1761 == null) {
            return;
        }
        switch (this.state.ordinal()) {
            case 0: {
                this.tickIdle();
                break;
            }
            case 1: {
                this.tickPlacingShulker();
                break;
            }
            case 2: {
                this.tickOpeningShulker();
                break;
            }
            case 3: {
                this.tickInsideShulker();
                break;
            }
            case 4: {
                this.tickPlacingEchest();
                break;
            }
            case 5: {
                this.tickOpeningEchest();
                break;
            }
            case 6: {
                this.tickInsideEchest();
                break;
            }
            case 7: {
                this.disable();
            }
        }
    }

    private void tickIdle() {
        class_2338 nearby = this.findNearbyShulker();
        if (nearby != null) {
            this.placePos = nearby;
            this.state = State.OPENING_SHULKER;
            return;
        }
        if (this.place.getValue().booleanValue() && this.findShulkerInInventory() != -1) {
            this.state = State.PLACING_SHULKER;
            return;
        }
        if (this.enderChest.getValue().booleanValue()) {
            class_2338 nearbyEchest = this.findNearbyEnderChest();
            if (nearbyEchest != null) {
                this.placePos = nearbyEchest;
                this.openPos = nearbyEchest;
                this.state = State.OPENING_ECHEST;
                return;
            }
            if (this.place.getValue().booleanValue() && this.findItemInInventory(class_1802.field_8466) != -1) {
                this.state = State.PLACING_ECHEST;
                return;
            }
        }
        if (this.autoDisable.getValue().booleanValue()) {
            this.disable();
        }
    }

    private void tickPlacingShulker() {
        if (this.pendingAction || this.elapsed(this.lastPlaceTime) < this.placeDelay.getValue()) {
            return;
        }
        class_2338 nearby = this.findNearbyShulker();
        if (nearby != null) {
            this.placePos = nearby;
            this.state = State.OPENING_SHULKER;
            return;
        }
        if (this.findShulkerInInventory() == -1) {
            this.state = State.IDLE;
            return;
        }
        PlacementTarget target = this.findShulkerPlaceTarget();
        if (target == null) {
            return;
        }
        this.placeItem(target.pos(), target.support(), this::isShulker, () -> {
            this.placePos = target.pos();
            this.lastPlaceTime = System.currentTimeMillis();
            this.state = State.OPENING_SHULKER;
        });
    }

    private void tickOpeningShulker() {
        if (AutoRegearModule.mc.field_1724.field_7512 instanceof class_1733) {
            this.silentScreenActive = this.silentDisplay.getValue();
            this.pendingSilentOpen = false;
            this.openPos = this.placePos;
            this.state = State.INSIDE_SHULKER;
            return;
        }
        this.pendingSilentOpen = false;
        if (this.pendingAction || this.elapsed(this.lastOpenTime) < this.openDelay.getValue() || this.placePos == null) {
            return;
        }
        class_2338 target = this.placePos;
        if (!this.canOpenShulker(target)) {
            if (this.mine.getValue().booleanValue() && AutoRegearModule.mc.field_1687.method_8320(target).method_26204() instanceof class_2480) {
                this.mineShulker(target);
            }
            this.placePos = null;
            this.openPos = null;
            this.state = State.IDLE;
            return;
        }
        this.rotateAndRun(target, () -> {
            this.openBlock(target);
            this.lastOpenTime = System.currentTimeMillis();
        }, () -> this.state == State.OPENING_SHULKER && target.equals((Object)this.placePos));
    }

    private void tickInsideShulker() {
        class_1703 class_17032 = AutoRegearModule.mc.field_1724.field_7512;
        if (!(class_17032 instanceof class_1733)) {
            this.silentScreenActive = false;
            this.armorPhaseComplete = false;
            if (this.mine.getValue().booleanValue() && this.openPos != null && AutoRegearModule.mc.field_1687.method_8320(this.openPos).method_26204() instanceof class_2480) {
                this.mineShulker(this.openPos);
            }
            this.openPos = null;
            this.placePos = null;
            this.lastPlaceTime = System.currentTimeMillis();
            this.state = this.autoDisable.getValue() != false ? State.DONE : State.IDLE;
            return;
        }
        class_1733 menu = (class_1733)class_17032;
        this.silentScreenActive = this.silentDisplay.getValue();
        if (!this.take.getValue().booleanValue()) {
            this.closeContainer();
            this.lastPlaceTime = System.currentTimeMillis();
            this.state = State.DONE;
            return;
        }
        if (this.elapsed(this.lastActionTime) < this.regearDelay.getValue()) {
            return;
        }
        if (this.regearArmor.getValue().booleanValue() && !this.armorPhaseComplete) {
            if (this.processArmorPhase(menu)) {
                this.touchAction();
                return;
            }
            this.armorPhaseComplete = true;
        }
        boolean acted = false;
        for (int actions = 0; actions < this.perAction.getValue(); ++actions) {
            boolean action;
            boolean bl = action = this.returnExtras.getValue() != false && this.doReturnExtras(menu);
            if (!action) {
                action = this.doSortInventory(menu);
            }
            if (!action) {
                action = this.doTakeNeeded(menu);
            }
            if (!action) break;
            acted = true;
        }
        if (acted) {
            this.touchAction();
        } else if (this.autoDisable.getValue().booleanValue() && this.elapsed(this.timeoutStart) > this.disableTime.getValue()) {
            this.closeContainer();
            this.lastPlaceTime = System.currentTimeMillis();
        }
    }

    private void tickPlacingEchest() {
        if (this.pendingAction || this.elapsed(this.lastPlaceTime) < this.placeDelay.getValue()) {
            return;
        }
        class_2338 existing = this.findNearbyEnderChest();
        if (existing != null) {
            this.placePos = existing;
            this.openPos = existing;
            this.state = State.OPENING_ECHEST;
            return;
        }
        if (this.findItemInInventory(class_1802.field_8466) == -1) {
            this.state = State.IDLE;
            return;
        }
        class_2338 target = this.findRandomPlacePos();
        if (target == null) {
            return;
        }
        this.placeItem(target, stack -> stack.method_31574(class_1802.field_8466), () -> {
            this.placePos = target;
            this.openPos = target;
            this.lastPlaceTime = System.currentTimeMillis();
            this.state = State.OPENING_ECHEST;
        });
    }

    private void tickOpeningEchest() {
        if (AutoRegearModule.mc.field_1724.field_7512 instanceof class_1707) {
            this.silentScreenActive = this.silentDisplay.getValue();
            this.pendingSilentOpen = false;
            this.state = State.INSIDE_ECHEST;
            return;
        }
        this.pendingSilentOpen = false;
        if (this.pendingAction || this.elapsed(this.lastOpenTime) < this.openDelay.getValue()) {
            return;
        }
        class_2338 target = this.placePos;
        if (target != null && AutoRegearModule.mc.field_1687.method_8320(target).method_26204() instanceof class_2336) {
            this.rotateAndRun(target, () -> {
                this.openBlock(target);
                this.lastOpenTime = System.currentTimeMillis();
            }, () -> this.state == State.OPENING_ECHEST && target.equals((Object)this.placePos));
            return;
        }
        class_2338 nearby = this.findNearbyEnderChest();
        if (nearby != null) {
            this.placePos = nearby;
            this.openPos = nearby;
            return;
        }
        this.placePos = null;
        this.openPos = null;
        this.state = State.IDLE;
    }

    private void tickInsideEchest() {
        class_1703 class_17032 = AutoRegearModule.mc.field_1724.field_7512;
        if (!(class_17032 instanceof class_1707)) {
            this.silentScreenActive = false;
            State state = this.state = this.findShulkerInInventory() != -1 ? State.PLACING_SHULKER : State.DONE;
            if (this.state == State.PLACING_SHULKER) {
                this.placePos = null;
                this.openPos = null;
            }
            return;
        }
        class_1707 menu = (class_1707)class_17032;
        this.silentScreenActive = this.silentDisplay.getValue();
        if (this.elapsed(this.lastActionTime) < this.enderChestDelay.getValue()) {
            return;
        }
        if (this.findShulkerInInventory() != -1) {
            this.closeContainer();
            this.lastPlaceTime = System.currentTimeMillis();
            return;
        }
        int bestSlot = this.pickShulkerFromChest(menu);
        if (bestSlot == -1 || !this.hasEmptyInventorySlot()) {
            this.closeContainer();
            this.state = State.DONE;
            return;
        }
        this.windowClick(menu.field_7763, bestSlot, 0, class_1713.field_7794);
        this.touchAction();
    }

    private void placeItem(class_2338 target, Predicate<class_1799> matcher, Runnable completed) {
        this.placeItem(target, InteractionUtil.getPlaceSide(target, this.range.getValue()), matcher, completed);
    }

    private void placeItem(class_2338 target, class_2350 support, Predicate<class_1799> matcher, Runnable completed) {
        if (this.pendingAction || !InteractionUtil.isPlaceable(target, true)) {
            return;
        }
        if (support == null) {
            return;
        }
        if (InteractionUtil.getPlaceSide(target, this.range.getValue()) != support) {
            return;
        }
        class_243 hit = InteractionUtil.getPlaceHitVec(target, support);
        if (AutoRegearModule.mc.field_1724.method_33571().method_1025(hit) > this.range.getValue() * this.range.getValue()) {
            return;
        }
        this.pendingAction = true;
        Runnable action = () -> {
            try {
                if (!InteractionUtil.isPlaceable(target, true)) {
                    return;
                }
                if (InteractionUtil.getPlaceSide(target, this.range.getValue()) != support) {
                    return;
                }
                AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
                if (OyVey.switchManager == null) {
                    return;
                }
                SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(matcher, mode, this);
                if (!lease.isUsable()) {
                    return;
                }
                try {
                    if (!this.isHeld(matcher)) {
                        return;
                    }
                    if (InteractionUtil.place(target, false, class_1268.field_5808, false, support)) {
                        this.swing(class_1268.field_5808);
                        completed.run();
                    }
                }
                finally {
                    if (mode == AntiCheatModule.SwitchMode.SILENT || mode == AntiCheatModule.SwitchMode.INVENTORY) {
                        OyVey.switchManager.revert(lease);
                    }
                }
            }
            finally {
                this.pendingAction = false;
            }
        };
        switch (this.resolveRotateMode().ordinal()) {
            case 1: {
                action.run();
                break;
            }
            case 4: {
                OyVey.rotationManager.rotateC06(Angles.pos(hit), 8, action);
                break;
            }
            case 2: 
            case 3: {
                OyVey.rotationManager.sync(Angles.pos(hit), 8, action, this.resolveRotateMode().toClientMode(), this, this::isEnabled);
                break;
            }
            case 0: {
                action.run();
            }
        }
    }

    private void rotateAndRun(class_2338 target, Runnable action, BooleanSupplier validity) {
        if (this.pendingAction || target == null) {
            return;
        }
        this.pendingAction = true;
        Runnable wrapped = () -> {
            try {
                if (validity.getAsBoolean()) {
                    action.run();
                }
            }
            finally {
                this.pendingAction = false;
            }
        };
        switch (this.resolveRotateMode().ordinal()) {
            case 0: 
            case 1: {
                wrapped.run();
                break;
            }
            case 4: {
                OyVey.rotationManager.rotateC06(Angles.pos(class_243.method_24953((class_2382)target)), 8, wrapped);
                break;
            }
            case 2: 
            case 3: {
                OyVey.rotationManager.sync(Angles.pos(class_243.method_24953((class_2382)target)), 8, wrapped, this.resolveRotateMode().toClientMode(), this, this::isEnabled);
            }
        }
    }

    private void openBlock(class_2338 pos) {
        class_2350 face;
        if (AutoRegearModule.mc.field_1761 == null || AutoRegearModule.mc.field_1724 == null) {
            return;
        }
        this.pendingSilentOpen = this.silentDisplay.getValue();
        class_243 hit = class_243.method_24953((class_2382)pos).method_1031(0.0, 0.5, 0.0);
        class_2350 class_23502 = face = AutoRegearModule.mc.field_1687.method_8320(pos.method_10084()).method_26215() ? class_2350.field_11036 : class_2350.field_11043;
        if (face == class_2350.field_11043) {
            hit = class_243.method_24953((class_2382)pos);
        }
        AutoRegearModule.mc.field_1761.method_2896(AutoRegearModule.mc.field_1724, class_1268.field_5808, new class_3965(hit, face, pos, false));
        this.swing(class_1268.field_5808);
    }

    private void mineShulker(class_2338 pos) {
        if (SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
            SpeedMineModule.INSTANCE.mine(pos);
        } else if (AutoRegearModule.mc.field_1761 != null) {
            AutoRegearModule.mc.field_1761.method_2910(pos, class_2350.field_11036);
        }
    }

    private class_2338 findNearbyShulker() {
        return this.findNearbyBlock(class_2480.class, true);
    }

    private class_2338 findNearbyEnderChest() {
        return this.findNearbyBlock(class_2336.class, false);
    }

    private class_2338 findNearbyBlock(Class<?> blockType, boolean requireNoEntity) {
        class_2338 origin = AutoRegearModule.mc.field_1724.method_24515();
        int limit = this.range.getValue().intValue();
        for (int x = -limit; x <= limit; ++x) {
            for (int y = -limit; y <= limit; ++y) {
                for (int z = -limit; z <= limit; ++z) {
                    class_2338 pos = origin.method_10069(x, y, z);
                    if (!blockType.isInstance(AutoRegearModule.mc.field_1687.method_8320(pos).method_26204()) || (blockType != class_2480.class ? !AutoRegearModule.mc.field_1687.method_8320(pos.method_10084()).method_26215() : !this.canOpenShulker(pos))) continue;
                    if (requireNoEntity && !AutoRegearModule.mc.field_1687.method_8335(null, new class_238(pos)).isEmpty()) continue;
                    return pos;
                }
            }
        }
        return null;
    }

    private double getMinEnemyDistanceSq(class_2338 pos) {
        if (AutoRegearModule.mc.field_1687 == null || AutoRegearModule.mc.field_1724 == null) {
            return 10000.0;
        }
        double minDistance = 10000.0;
        class_243 blockCenter = class_243.method_24953((class_2382)pos);
        for (class_1657 player : AutoRegearModule.mc.field_1687.method_18456()) {
            double dist;
            if (player == AutoRegearModule.mc.field_1724 || !player.method_5805() || player.method_7325() || OyVey.friendManager != null && OyVey.friendManager.isFriend(player) || !((dist = player.method_5707(blockCenter)) < minDistance)) continue;
            minDistance = dist;
        }
        return minDistance;
    }

    private class_2338 findRandomPlacePos() {
        class_2338 origin = AutoRegearModule.mc.field_1724.method_24515();
        int limit = this.range.getValue().intValue();
        class_2338 best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        double maxDistance = this.range.getValue() * this.range.getValue();
        for (int x = -limit; x <= limit; ++x) {
            for (int y = -limit; y <= limit; ++y) {
                for (int z = -limit; z <= limit; ++z) {
                    double enemyDistSq;
                    double distance;
                    class_2338 pos = origin.method_10069(x, y, z);
                    if (this.isSpeedMineReserved(pos) || !InteractionUtil.isPlaceable(pos, true) || AutoRegearModule.mc.field_1687.method_8320(pos.method_10074()).method_45474() || !AutoRegearModule.mc.field_1687.method_8320(pos.method_10084()).method_26215() || InteractionUtil.getPlaceSide(pos, this.range.getValue()) == null || (distance = AutoRegearModule.mc.field_1724.method_5649((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5)) < 1.0 || distance > maxDistance) continue;
                    int surround = 0;
                    for (class_2350 direction : class_2350.class_2353.field_11062) {
                        if (AutoRegearModule.mc.field_1687.method_8320(pos.method_10093(direction)).method_45474()) continue;
                        ++surround;
                    }
                    double score = (double)surround * 0.5;
                    score = this.antiAntiRegear.getValue().booleanValue() ? ((enemyDistSq = this.getMinEnemyDistanceSq(pos)) != 10000.0 ? (score += enemyDistSq - distance * 0.01) : (score -= distance)) : (score -= distance);
                    if (!(score > bestScore)) continue;
                    bestScore = score;
                    best = pos;
                }
            }
        }
        return best;
    }

    private PlacementTarget findShulkerPlaceTarget() {
        class_2338 origin = AutoRegearModule.mc.field_1724.method_24515();
        int limit = this.range.getValue().intValue();
        PlacementTarget best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        double maxDistance = this.range.getValue() * this.range.getValue();
        for (int x = -limit; x <= limit; ++x) {
            for (int y = -limit; y <= limit; ++y) {
                for (int z = -limit; z <= limit; ++z) {
                    double enemyDistSq;
                    double distance;
                    class_2350 support;
                    class_2338 pos = origin.method_10069(x, y, z);
                    if (this.isSpeedMineReserved(pos) || !InteractionUtil.isPlaceable(pos, true) || AutoRegearModule.mc.field_1687.method_8320(pos.method_10074()).method_45474() || (support = InteractionUtil.getPlaceSide(pos, this.range.getValue())) == null || !this.isShulkerOpenSpace(pos.method_10093(support.method_10153())) || (distance = AutoRegearModule.mc.field_1724.method_5649((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5)) < 1.0 || distance > maxDistance) continue;
                    int surround = 0;
                    for (class_2350 direction : class_2350.class_2353.field_11062) {
                        if (AutoRegearModule.mc.field_1687.method_8320(pos.method_10093(direction)).method_45474()) continue;
                        ++surround;
                    }
                    double score = (double)surround * 0.5;
                    score = this.antiAntiRegear.getValue().booleanValue() ? ((enemyDistSq = this.getMinEnemyDistanceSq(pos)) != 10000.0 ? (score += enemyDistSq - distance * 0.01) : (score -= distance)) : (score -= distance);
                    if (!(score > bestScore)) continue;
                    bestScore = score;
                    best = new PlacementTarget(pos.method_10062(), support);
                }
            }
        }
        return best;
    }

    private boolean isSpeedMineReserved(class_2338 pos) {
        class_2338 breakPos = SpeedMineModule.getBreakPos();
        if (breakPos != null && pos.equals((Object)breakPos)) {
            return true;
        }
        return pos.equals((Object)SpeedMineModule.secondPos);
    }

    private boolean canOpenShulker(class_2338 pos) {
        class_2680 state = AutoRegearModule.mc.field_1687.method_8320(pos);
        if (!(state.method_26204() instanceof class_2480)) {
            return false;
        }
        return this.isShulkerOpenSpace(pos.method_10093((class_2350)state.method_11654((class_2769)class_2480.field_11496)));
    }

    private boolean isShulkerOpenSpace(class_2338 pos) {
        return AutoRegearModule.mc.field_1687.method_8320(pos).method_26220((class_1922)AutoRegearModule.mc.field_1687, pos).method_1110();
    }

    private boolean processArmorPhase(class_1733 menu) {
        for (int playerSlot = 36; playerSlot <= 39; ++playerSlot) {
            class_1792 desired = this.targetKit.get(playerSlot);
            if (desired == null || desired == class_1802.field_8162 || AutoRegearModule.mc.field_1724.method_31548().method_5438(playerSlot).method_31574(desired)) continue;
            for (int shulkerSlot = 0; shulkerSlot < 27; ++shulkerSlot) {
                if (!menu.method_7611(shulkerSlot).method_7677().method_31574(desired)) continue;
                this.windowClick(menu.field_7763, shulkerSlot, 0, class_1713.field_7794);
                return true;
            }
        }
        return false;
    }

    private boolean doReturnExtras(class_1733 menu) {
        for (int playerSlot = 0; playerSlot < 36; ++playerSlot) {
            class_1792 desired;
            class_1792 current;
            int windowSlot = this.toShulkerPlayerSlot(playerSlot);
            class_1799 stack = menu.method_7611(windowSlot).method_7677();
            if (stack.method_7960() || this.itemsMatch(current = stack.method_7909(), desired = this.targetKit.getOrDefault(playerSlot, class_1802.field_8162)) || this.isItemNeededElsewhere(menu, current, playerSlot) || this.isShulker(stack) || this.findEmptyShulkerSlot(menu) == -1) continue;
            this.windowClick(menu.field_7763, windowSlot, 0, class_1713.field_7794);
            return true;
        }
        return false;
    }

    private boolean doSortInventory(class_1733 menu) {
        for (int playerSlot = 0; playerSlot < 36; ++playerSlot) {
            int sourcePlayerSlot;
            int destination;
            class_1792 desired = this.targetKit.getOrDefault(playerSlot, class_1802.field_8162);
            if (desired == null || desired == class_1802.field_8162 || this.itemsMatch(menu.method_7611(destination = this.toShulkerPlayerSlot(playerSlot)).method_7677().method_7909(), desired) || (sourcePlayerSlot = this.findItemInMenu(menu, desired, playerSlot)) == -1) continue;
            int source = this.toShulkerPlayerSlot(sourcePlayerSlot);
            this.windowClick(menu.field_7763, destination, 0, class_1713.field_7790);
            this.windowClick(menu.field_7763, source, 0, class_1713.field_7790);
            this.windowClick(menu.field_7763, destination, 0, class_1713.field_7790);
            return true;
        }
        return false;
    }

    private boolean doTakeNeeded(class_1733 menu) {
        for (Map.Entry<Integer, class_1792> entry : this.targetKit.entrySet()) {
            int source;
            class_1792 desired;
            int playerSlot = entry.getKey();
            if (playerSlot < 0 || playerSlot >= 36 || (desired = entry.getValue()) == null || desired == class_1802.field_8162) continue;
            int inventorySlot = this.toShulkerPlayerSlot(playerSlot);
            class_1799 current = menu.method_7611(inventorySlot).method_7677();
            if (!current.method_7960()) {
                if (!this.itemsMatch(current.method_7909(), desired) || current.method_7947() >= current.method_7914()) continue;
                source = this.findStrictMatchInShulker(menu, current);
            } else {
                source = this.findBestItemInShulker(menu, desired);
            }
            if (source == -1) continue;
            this.windowClick(menu.field_7763, source, 0, class_1713.field_7790);
            this.windowClick(menu.field_7763, inventorySlot, 0, class_1713.field_7790);
            if (!menu.method_34255().method_7960()) {
                this.windowClick(menu.field_7763, source, 0, class_1713.field_7790);
            }
            return true;
        }
        return false;
    }

    private int pickShulkerFromChest(class_1707 menu) {
        int slot;
        int chestSlots = Math.min(27, menu.field_7761.size());
        if (!this.smartSearch.getValue().booleanValue()) {
            for (int slot2 = 0; slot2 < chestSlots; ++slot2) {
                if (!this.isShulker(menu.method_7611(slot2).method_7677())) continue;
                return slot2;
            }
            return -1;
        }
        List<class_1792> missing = this.getMissingItems();
        int bestSlot = -1;
        int bestScore = -1;
        for (slot = 0; slot < chestSlots; ++slot) {
            int score;
            class_1799 stack = menu.method_7611(slot).method_7677();
            if (!this.isShulker(stack) || (score = this.scoreShulker(stack, missing)) <= bestScore) continue;
            bestScore = score;
            bestSlot = slot;
        }
        if (bestSlot != -1) {
            return bestSlot;
        }
        for (slot = 0; slot < chestSlots; ++slot) {
            if (!this.isShulker(menu.method_7611(slot).method_7677())) continue;
            return slot;
        }
        return -1;
    }

    private List<class_1792> getMissingItems() {
        ArrayList<class_1792> result = new ArrayList<class_1792>();
        for (Map.Entry<Integer, class_1792> entry : this.targetKit.entrySet()) {
            boolean needs;
            int slot = entry.getKey();
            class_1792 desired = entry.getValue();
            if (slot < 0 || slot >= 40 || desired == null || desired == class_1802.field_8162) continue;
            class_1799 current = AutoRegearModule.mc.field_1724.method_31548().method_5438(slot);
            boolean bl = needs = !this.itemsMatch(current.method_7909(), desired) || current.method_7946() && current.method_7947() < current.method_7914();
            if (!needs) continue;
            boolean alreadyIncluded = false;
            for (class_1792 item : result) {
                if (!this.itemsMatch(item, desired)) continue;
                alreadyIncluded = true;
                break;
            }
            if (alreadyIncluded) continue;
            result.add(desired);
        }
        return result;
    }

    private int scoreShulker(class_1799 shulker, List<class_1792> missing) {
        int score = 0;
        block0: for (class_1799 stack : this.getShulkerContents(shulker)) {
            if (stack.method_7960()) continue;
            for (class_1792 item : missing) {
                if (!this.itemsMatch(item, stack.method_7909())) continue;
                score += this.getItemCoin(stack.method_7909());
                continue block0;
            }
        }
        return score;
    }

    private List<class_1799> getShulkerContents(class_1799 stack) {
        class_9288 contents = (class_9288)stack.method_58694(class_9334.field_49622);
        if (contents == null) {
            return List.of();
        }
        ArrayList<class_1799> result = new ArrayList<class_1799>();
        for (class_1799 content : contents.method_59714()) {
            result.add(content);
        }
        return result;
    }

    private int getItemCoin(class_1792 item) {
        if (this.isArmorItem(item)) {
            return this.armorCoin.getValue();
        }
        if (this.isWeaponItem(item)) {
            return this.weaponCoin.getValue();
        }
        return this.regearItemCoin.getValue();
    }

    private boolean isArmorItem(class_1792 item) {
        return item == class_1802.field_22027 || item == class_1802.field_22028 || item == class_1802.field_22029 || item == class_1802.field_22030 || item == class_1802.field_8805 || item == class_1802.field_8058 || item == class_1802.field_8348 || item == class_1802.field_8285 || item == class_1802.field_8833 || item == class_1802.field_8090;
    }

    private boolean isWeaponItem(class_1792 item) {
        return item == class_1802.field_22022 || item == class_1802.field_8802 || item == class_1802.field_8371 || item == class_1802.field_22024 || item == class_1802.field_8377 || item == class_1802.field_8403;
    }

    private boolean itemsMatch(class_1792 first, class_1792 second) {
        if (first == second) {
            return true;
        }
        boolean firstPiston = first == class_1802.field_8249 || first == class_1802.field_8105;
        boolean secondPiston = second == class_1802.field_8249 || second == class_1802.field_8105;
        return firstPiston && secondPiston;
    }

    private boolean isShulker(class_1799 stack) {
        class_1747 blockItem;
        class_1792 class_17922;
        return !stack.method_7960() && (class_17922 = stack.method_7909()) instanceof class_1747 && (blockItem = (class_1747)class_17922).method_7711() instanceof class_2480;
    }

    private boolean isItemNeededElsewhere(class_1733 menu, class_1792 item, int currentSlot) {
        for (Map.Entry<Integer, class_1792> entry : this.targetKit.entrySet()) {
            int targetSlot = entry.getKey();
            if (targetSlot >= 36 || targetSlot == currentSlot || !this.itemsMatch(entry.getValue(), item) || this.itemsMatch(menu.method_7611(this.toShulkerPlayerSlot(targetSlot)).method_7677().method_7909(), entry.getValue())) continue;
            return true;
        }
        return false;
    }

    private int findItemInMenu(class_1733 menu, class_1792 item, int ignoredSlot) {
        for (int slot = 0; slot < 36; ++slot) {
            class_1799 stack;
            if (slot == ignoredSlot || !this.itemsMatch((stack = menu.method_7611(this.toShulkerPlayerSlot(slot)).method_7677()).method_7909(), item) || this.itemsMatch(this.targetKit.getOrDefault(slot, class_1802.field_8162), item)) continue;
            return slot;
        }
        return -1;
    }

    private int findBestItemInShulker(class_1733 menu, class_1792 desired) {
        int best = -1;
        int count = -1;
        for (int slot = 0; slot < 27; ++slot) {
            class_1799 stack = menu.method_7611(slot).method_7677();
            if (!this.itemsMatch(stack.method_7909(), desired) || stack.method_7947() <= count) continue;
            count = stack.method_7947();
            best = slot;
        }
        return best;
    }

    private int findStrictMatchInShulker(class_1733 menu, class_1799 target) {
        for (int slot = 0; slot < 27; ++slot) {
            class_1799 stack = menu.method_7611(slot).method_7677();
            if (stack.method_7909() != target.method_7909() || !class_1799.method_31577((class_1799)stack, (class_1799)target)) continue;
            return slot;
        }
        return -1;
    }

    private int findEmptyShulkerSlot(class_1733 menu) {
        for (int slot = 0; slot < 27; ++slot) {
            if (!menu.method_7611(slot).method_7677().method_7960()) continue;
            return slot;
        }
        return -1;
    }

    private int findShulkerInInventory() {
        for (int slot = 0; slot < 36; ++slot) {
            if (!this.isShulker(AutoRegearModule.mc.field_1724.method_31548().method_5438(slot))) continue;
            return slot;
        }
        return -1;
    }

    private int findItemInInventory(class_1792 item) {
        for (int slot = 0; slot < 36; ++slot) {
            if (!AutoRegearModule.mc.field_1724.method_31548().method_5438(slot).method_31574(item)) continue;
            return slot;
        }
        return -1;
    }

    private boolean hasEmptyInventorySlot() {
        for (int slot = 0; slot < 36; ++slot) {
            if (!AutoRegearModule.mc.field_1724.method_31548().method_5438(slot).method_7960()) continue;
            return true;
        }
        return false;
    }

    private boolean isHeld(Predicate<class_1799> matcher) {
        return matcher.test(AutoRegearModule.mc.field_1724.method_31548().method_5438(AutoRegearModule.mc.field_1724.method_31548().method_67532()));
    }

    private void windowClick(int containerId, int slot, int button, class_1713 type) {
        AutoRegearModule.mc.field_1761.method_2906(containerId, slot, button, type, (class_1657)AutoRegearModule.mc.field_1724);
    }

    private void closeContainer() {
        if (AutoRegearModule.mc.field_1724 != null) {
            AutoRegearModule.mc.field_1724.method_7346();
        }
    }

    private void touchAction() {
        long now;
        this.lastActionTime = now = System.currentTimeMillis();
        this.timeoutStart = now;
    }

    private long elapsed(long timestamp) {
        return System.currentTimeMillis() - timestamp;
    }

    private int toShulkerPlayerSlot(int playerSlot) {
        return playerSlot < 9 ? 54 + playerSlot : 27 + playerSlot - 9;
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        if (this.switchMode.getValue() != SwitchMode.DEFAULT) {
            return this.switchMode.getValue().toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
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
            case AntiCheatModule.RotateMode.NONE -> RotateMode.NONE;
            case AntiCheatModule.RotateMode.SMOOTH -> RotateMode.SMOOTH;
            case AntiCheatModule.RotateMode.ONTICK -> RotateMode.ONTICK;
            case AntiCheatModule.RotateMode.C06 -> RotateMode.C06;
        };
    }

    private boolean loadKit(String name) {
        this.targetKit.clear();
        Path path = AutoRegearModule.getKitPath(name);
        if (path == null || !Files.isRegularFile(path)) return false;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                class_2960 identifier;
                class_1792 item;
                int slot;
                String[] parts = line.split(":");
                if (parts.length < 3 || (slot = Integer.parseInt(parts[0].trim())) == 40 || slot < 0 || slot > 39 || (item = class_7923.field_41178.method_10223(identifier = class_2960.method_60654((String)(parts[1].trim() + ":" + parts[2].trim()))).map(class_6880.class_6883::comp_349).orElse(class_1802.field_8162)) == class_1802.field_8162) continue;
                this.targetKit.put(slot, item);
            }
            return !this.targetKit.isEmpty();
        } catch (Exception ignored) {
            this.targetKit.clear();
            return false;
        }
    }

    private void swing(class_1268 hand) {
        if (AutoRegearModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                AutoRegearModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                AutoRegearModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (AutoRegearModule.mc.field_1724.field_3944 == null) break;
                AutoRegearModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                AutoRegearModule.mc.field_1724.method_6104(hand);
            }
        }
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

    private static enum State {
        IDLE,
        PLACING_SHULKER,
        OPENING_SHULKER,
        INSIDE_SHULKER,
        PLACING_ECHEST,
        OPENING_ECHEST,
        INSIDE_ECHEST,
        DONE;

    }

    private record PlacementTarget(class_2338 pos, class_2350 support) {
    }
}

