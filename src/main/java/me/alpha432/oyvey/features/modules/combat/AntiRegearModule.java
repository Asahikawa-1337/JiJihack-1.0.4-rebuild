/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1703
 *  net.minecraft.class_1713
 *  net.minecraft.class_1733
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2382
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2480
 *  net.minecraft.class_2596
 *  net.minecraft.class_2885
 *  net.minecraft.class_2960
 *  net.minecraft.class_304
 *  net.minecraft.class_3532
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_6880$class_6883
 *  net.minecraft.class_7923
 *  net.minecraft.class_9334
 *  org.lwjgl.glfw.GLFW
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.RunGameLoopEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1733;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2480;
import net.minecraft.class_2596;
import net.minecraft.class_2885;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_3532;
import net.minecraft.class_3675;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import org.lwjgl.glfw.GLFW;

public class AntiRegearModule
extends Module {
    public static AntiRegearModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.Throw);
    public final Setting<ThrowDirection> throwDir = this.mode("ThrowDir", ThrowDirection.VIEW);
    public final Setting<CalcMode> calcMode = this.mode("CalcMode", CalcMode.FRAME);
    public final Setting<Rotate> rotate = this.mode("Rotate", Rotate.SILENT);
    public final Setting<Double> range = this.num("Range", Double.valueOf(5.0), Double.valueOf(2.0), Double.valueOf(6.0), 0.1);
    public final Setting<Double> safeRange = this.num("SafeRange", Double.valueOf(1.0), Double.valueOf(0.0), Double.valueOf(6.0), 0.1);
    public final Setting<Double> enemyRange = this.num("EnemyRange", Double.valueOf(10.0), Double.valueOf(3.0), Double.valueOf(20.0), 0.5);
    public final Setting<Integer> stealThreshold = this.num("StealThreshold", Integer.valueOf(13), Integer.valueOf(0), Integer.valueOf(5000), 50);
    public final Setting<Boolean> eatPause = this.bool("EatPause", true);
    public final Setting<Double> pauseHealth = this.num("PauseHealth", Double.valueOf(-1.0), Double.valueOf(-1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Boolean> protectSelf = this.bool("ProtectSelf", true);
    public final Setting<Long> protectTime = this.num("ProtectTime", Long.valueOf(4000L), Long.valueOf(0L), Long.valueOf(15000L), 100L);
    public final Setting<Boolean> protectFriend = this.bool("ProtectFriend", true);
    private static final class_243[] FACE_SAMPLE_OFFSETS;
    private final Map<Integer, class_1792> targetKit = new HashMap<Integer, class_1792>();
    private final Set<class_2338> processedBoxes = ConcurrentHashMap.newKeySet();
    private final Set<class_2338> selfPlacedShulkers = ConcurrentHashMap.newKeySet();
    private final Timer actionTimer = new Timer();
    private final Timer openWaitTimer = new Timer();
    private class_2338 currentTarget;
    private boolean openedByModule;
    private boolean closeRequested;
    private boolean receivedItems;
    public boolean silentScreenActive;
    private long autoRegearLastActive;
    private long lastFrameTime = 0L;

    public AntiRegearModule() {
        super("AntiRegear", "Instantly destroys or loots enemy supply boxes.", Module.Category.COMBAT);
        INSTANCE = this;
        this.stealThreshold.setVisibility(v -> this.mode.getValue() == Mode.StealMine);
        this.pauseHealth.setParent(this.eatPause);
        this.pauseHealth.description("-1 pauses whenever eating; otherwise pauses while eating below this health (excluding absorption).");
    }

    public static boolean shouldSilenceContainerScreen() {
        return INSTANCE != null && INSTANCE.isEnabled() && AntiRegearModule.INSTANCE.silentScreenActive;
    }

    public static boolean shouldKeepMouseCaptured() {
        return INSTANCE != null && INSTANCE.isEnabled() && AntiRegearModule.INSTANCE.silentScreenActive;
    }

    @Override
    public void onEnable() {
        this.resetState();
        if (this.mode.getValue() == Mode.StealMine && !this.loadKit()) {
            Command.sendMessage("{red} [AntiRegear] AutoRegear Kit not found!", MessageSignatures.FAIL);
        }
    }

    @Override
    public void onDisable() {
        if (this.openedByModule) {
            this.forceCloseContainer();
        }
        this.resetState();
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        class_2885 packet;
        if (AntiRegearModule.nullCheck()) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2885 && this.isHoldingShulker((packet = (class_2885)class_25962).method_12546())) {
            class_3965 hit = packet.method_12543();
            class_2338 pos = AntiRegearModule.mc.field_1687.method_8320(hit.method_17777()).method_45474() ? hit.method_17777() : hit.method_17777().method_10093(hit.method_17780());
            this.selfPlacedShulkers.add(pos.method_10062());
        }
    }

    @Subscribe
    public void onRunGameLoop(RunGameLoopEvent.Pre event) {
        if (this.calcMode.getValue() != CalcMode.FRAME) {
            return;
        }
        if (AntiRegearModule.nullCheck() || AntiRegearModule.mc.field_1761 == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastFrameTime < 2L) {
            return;
        }
        this.lastFrameTime = now;
        this.runLogicCycle();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (this.calcMode.getValue() != CalcMode.TICK) {
            return;
        }
        if (AntiRegearModule.nullCheck() || AntiRegearModule.mc.field_1761 == null) {
            return;
        }
        this.runLogicCycle();
    }

    private void runLogicCycle() {
        if (this.closeRequested) {
            this.haltOperation();
            return;
        }
        if (this.shouldEatPause()) {
            this.haltOperation();
            return;
        }
        if (this.protectSelf.getValue().booleanValue() && this.isAutoRegearActive()) {
            this.haltOperation();
            return;
        }
        if (this.openedByModule) {
            this.silentScreenActive = true;
            if (AntiRegearModule.mc.field_1724.field_7512 instanceof class_1733) {
                this.handleInsideContainer(AntiRegearModule.mc.field_1724.field_7512);
            } else if (this.openWaitTimer.passedMs(2000L)) {
                this.resetSearch();
            }
            return;
        }
        if (AntiRegearModule.mc.field_1755 != null || AntiRegearModule.mc.field_1724.field_7512 != AntiRegearModule.mc.field_1724.field_7498) {
            return;
        }
        class_2338 box = this.findTargetBox();
        if (box == null) {
            return;
        }
        if (this.mode.getValue() == Mode.Throw && !this.hasEnemyNearby()) {
            return;
        }
        this.currentTarget = box;
        this.openBlockInstantly(box);
    }

    private void openBlockInstantly(class_2338 pos) {
        class_3965 bestHit = this.findBestInteraction(pos);
        if (bestHit == null) {
            bestHit = new class_3965(class_243.method_24953((class_2382)pos).method_1031(0.0, 0.5, 0.0), class_2350.field_11036, pos, false);
        }
        class_3965 finalHit = bestHit;
        Runnable packetAction = () -> {
            this.openedByModule = true;
            this.silentScreenActive = true;
            this.closeRequested = false;
            this.receivedItems = false;
            this.openWaitTimer.reset();
            AntiRegearModule.mc.field_1761.method_2896(AntiRegearModule.mc.field_1724, class_1268.field_5808, finalHit);
            AntiRegearModule.mc.field_1724.method_23667(class_1268.field_5808, false);
        };
        if (this.rotate.getValue() == Rotate.SILENT && OyVey.rotationManager != null) {
            OyVey.rotationManager.silent(Angles.pos(finalHit.method_17784()), packetAction);
        } else {
            packetAction.run();
        }
    }

    private void handleInsideContainer(class_1703 menu) {
        long delay;
        if (this.isContainerActuallyEmpty(menu)) {
            if (this.receivedItems || this.openWaitTimer.passedMs(1000L)) {
                this.finishBox(this.currentTarget);
            }
            return;
        }
        this.receivedItems = true;
        long l = delay = AutoRegearModule.INSTANCE != null ? AutoRegearModule.INSTANCE.regearDelay.getValue() : 50L;
        if (!this.actionTimer.passedMs(delay)) {
            return;
        }
        boolean didWork = false;
        if (this.mode.getValue() == Mode.Throw) {
            didWork = this.doThrowWork(menu);
        } else if (this.mode.getValue() == Mode.StealMine && this.calculateMissingScore() >= this.stealThreshold.getValue()) {
            didWork = this.doStealWork(menu);
        }
        this.actionTimer.reset();
        if (!didWork || this.isContainerActuallyEmpty(menu)) {
            this.finishBox(this.currentTarget);
        }
    }

    private boolean doThrowWork(class_1703 menu) {
        ArrayList<SpillCandidate> spillPlan = new ArrayList<SpillCandidate>();
        int size = Math.min(27, menu.field_7761.size());
        for (int slot = 0; slot < size; ++slot) {
            class_1799 stack = menu.method_7611(slot).method_7677();
            if (stack.method_7960()) continue;
            spillPlan.add(new SpillCandidate(slot, this.getSpillPriority(stack)));
        }
        if (spillPlan.isEmpty()) {
            return false;
        }
        spillPlan.sort(Comparator.comparingInt(c -> c.priority));
        int maxActions = AutoRegearModule.INSTANCE != null ? AutoRegearModule.INSTANCE.perAction.getValue() : 4;
        int[] actions = new int[]{0};
        Runnable throwAction = () -> {
            for (SpillCandidate candidate : spillPlan) {
                if (actions[0] >= maxActions) break;
                this.click(menu, candidate.slot, 1, class_1713.field_7795);
                actions[0] = actions[0] + 1;
            }
        };
        if (this.throwDir.getValue() == ThrowDirection.FEET && OyVey.rotationManager != null) {
            OyVey.rotationManager.silent(Angles.pos(AntiRegearModule.mc.field_1724.method_73189()), throwAction);
        } else {
            throwAction.run();
        }
        return true;
    }

    private boolean doStealWork(class_1703 menu) {
        int maxActions = AutoRegearModule.INSTANCE != null ? AutoRegearModule.INSTANCE.perAction.getValue() : 2;
        int actions = 0;
        for (int i = 0; i < maxActions && this.stealNextItem(menu); ++i) {
            ++actions;
        }
        return actions > 0;
    }

    private boolean stealNextItem(class_1703 menu) {
        for (Map.Entry<Integer, class_1792> entry : this.targetKit.entrySet()) {
            int source;
            int playerSlot;
            class_1799 current;
            int targetRawSlot = entry.getKey();
            class_1792 desired = entry.getValue();
            if (targetRawSlot < 0 || targetRawSlot >= 36 || desired == class_1802.field_8162 || AntiRegearModule.itemsMatch((current = menu.method_7611(playerSlot = AntiRegearModule.toShulkerPlayerSlot(targetRawSlot)).method_7677()).method_7909(), desired) && (!current.method_7946() || current.method_7947() >= current.method_7914()) || (source = this.findInShulker(menu, desired)) == -1) continue;
            this.click(menu, source, 0, class_1713.field_7790);
            this.click(menu, playerSlot, 0, class_1713.field_7790);
            if (!menu.method_34255().method_7960()) {
                this.click(menu, source, 0, class_1713.field_7790);
            }
            return true;
        }
        return false;
    }

    private void finishBox(class_2338 pos) {
        if (this.openedByModule) {
            this.forceCloseContainer();
        }
        if (pos != null && this.isShulker(pos)) {
            this.processedBoxes.add(pos.method_10062());
            if (SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
                SpeedMineModule.INSTANCE.mine(pos);
            } else if (AntiRegearModule.mc.field_1761 != null) {
                AntiRegearModule.mc.field_1761.method_2910(pos, class_2350.field_11036);
            }
        }
        this.resetSearch();
    }

    private class_2338 findTargetBox() {
        class_2338 origin = AntiRegearModule.mc.field_1724.method_24515();
        int r = (int)Math.ceil(this.range.getValue());
        double maxDistSq = this.range.getValue() * this.range.getValue();
        double safeDistSq = this.safeRange.getValue() * this.safeRange.getValue();
        class_2338 best = null;
        double bestDist = maxDistSq;
        for (int x = -r; x <= r; ++x) {
            for (int y = -r; y <= r; ++y) {
                for (int z = -r; z <= r; ++z) {
                    double d;
                    class_2338 pos = origin.method_10069(x, y, z);
                    if (!this.isShulker(pos) || this.processedBoxes.contains(pos) || this.selfPlacedShulkers.contains(pos) || !AntiRegearModule.mc.field_1687.method_8320(pos.method_10084()).method_45474() || AutoRegearModule.INSTANCE != null && pos.equals((Object)AutoRegearModule.INSTANCE.placePos) || this.protectFriend.getValue().booleanValue() && this.isFriendNear(pos) || (d = AntiRegearModule.mc.field_1724.method_5707(class_243.method_24953((class_2382)pos))) < safeDistSq || !(d <= bestDist)) continue;
                    bestDist = d;
                    best = pos.method_10062();
                }
            }
        }
        return best;
    }

    private class_3965 findBestInteraction(class_2338 pos) {
        class_243 eyePos = AntiRegearModule.mc.field_1724.method_33571();
        class_3965 visible = null;
        class_3965 hidden = null;
        double minVisDist = Double.MAX_VALUE;
        double minHidDist = Double.MAX_VALUE;
        for (class_2350 side : class_2350.values()) {
            class_243 faceCenter = class_243.method_24953((class_2382)pos).method_1031((double)side.method_10148() * 0.5, (double)side.method_10164() * 0.5, (double)side.method_10165() * 0.5);
            for (class_243 offset : FACE_SAMPLE_OFFSETS) {
                class_243 hitPos = this.clampToFace(faceCenter.method_1019(offset), pos, side);
                double distance = eyePos.method_1025(hitPos);
                boolean faceVisible = this.isFaceVisible(pos, side, hitPos);
                class_3965 result = new class_3965(hitPos, side, pos, false);
                if (faceVisible) {
                    if (!(distance < minVisDist)) continue;
                    minVisDist = distance;
                    visible = result;
                    continue;
                }
                if (!(distance < minHidDist)) continue;
                minHidDist = distance;
                hidden = result;
            }
        }
        return visible != null ? visible : hidden;
    }

    private class_243 clampToFace(class_243 hitPos, class_2338 pos, class_2350 side) {
        double minX = (double)pos.method_10263() + 0.08;
        double maxX = (double)pos.method_10263() + 0.92;
        double minY = (double)pos.method_10264() + 0.08;
        double maxY = (double)pos.method_10264() + 0.92;
        double minZ = (double)pos.method_10260() + 0.08;
        double maxZ = (double)pos.method_10260() + 0.92;
        double x = class_3532.method_15350((double)hitPos.field_1352, (double)minX, (double)maxX);
        double y = class_3532.method_15350((double)hitPos.field_1351, (double)minY, (double)maxY);
        double z = class_3532.method_15350((double)hitPos.field_1350, (double)minZ, (double)maxZ);
        return switch (side) {
            default -> throw new MatchException(null, null);
            case class_2350.field_11033 -> new class_243(x, (double)pos.method_10264(), z);
            case class_2350.field_11036 -> new class_243(x, (double)pos.method_10264() + 1.0, z);
            case class_2350.field_11043 -> new class_243(x, y, (double)pos.method_10260());
            case class_2350.field_11035 -> new class_243(x, y, (double)pos.method_10260() + 1.0);
            case class_2350.field_11039 -> new class_243((double)pos.method_10263(), y, z);
            case class_2350.field_11034 -> new class_243((double)pos.method_10263() + 1.0, y, z);
        };
    }

    private boolean isFaceVisible(class_2338 pos, class_2350 side, class_243 hitPos) {
        if (AntiRegearModule.mc.field_1687 == null || AntiRegearModule.mc.field_1724 == null) {
            return false;
        }
        class_3959 context = new class_3959(AntiRegearModule.mc.field_1724.method_33571(), hitPos, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)AntiRegearModule.mc.field_1724);
        class_3965 result = AntiRegearModule.mc.field_1687.method_17742(context);
        return result.method_17783() == class_239.class_240.field_1332 && result.method_17777().equals((Object)pos) && result.method_17780() == side;
    }

    private int getSpillPriority(class_1799 stack) {
        if (stack.method_7909() == class_1802.field_8288) {
            return 1;
        }
        if (stack.method_7909() == class_1802.field_8634) {
            return 2;
        }
        if (stack.method_7909() == class_1802.field_8281) {
            return 3;
        }
        if (stack.method_7909() == class_1802.field_8301) {
            return 4;
        }
        if (stack.method_7909() == class_1802.field_8463 || stack.method_7909() == class_1802.field_8367) {
            return 5;
        }
        return 10;
    }

    private void haltOperation() {
        if (this.openedByModule) {
            if (AntiRegearModule.mc.field_1724 != null && AntiRegearModule.mc.field_1724.field_7512 == AntiRegearModule.mc.field_1724.field_7498 && !this.openWaitTimer.passedMs(2000L)) {
                this.closeRequested = true;
                return;
            }
            this.forceCloseContainer();
        }
        this.resetSearch();
    }

    private void resetSearch() {
        this.currentTarget = null;
        this.openedByModule = false;
        this.silentScreenActive = false;
        this.closeRequested = false;
        this.receivedItems = false;
    }

    private void resetState() {
        this.targetKit.clear();
        this.processedBoxes.clear();
        this.selfPlacedShulkers.clear();
        this.resetSearch();
    }

    private void forceCloseContainer() {
        if (this.openedByModule && AntiRegearModule.mc.field_1724 != null && AntiRegearModule.mc.field_1724.field_7512 instanceof class_1733) {
            AntiRegearModule.mc.field_1724.method_7346();
        }
    }

    private boolean shouldEatPause() {
        if (!this.eatPause.getValue().booleanValue()) {
            return false;
        }
        double threshold = this.pauseHealth.getValue();
        if (threshold != -1.0 && (double)AntiRegearModule.mc.field_1724.method_6032() >= threshold) {
            return false;
        }
        if (AntiRegearModule.mc.field_1724.method_6115() && AntiRegearModule.mc.field_1724.method_6030().method_57826(class_9334.field_50075)) {
            return true;
        }
        if (!AntiRegearModule.mc.field_1724.method_6047().method_57826(class_9334.field_50075) && !AntiRegearModule.mc.field_1724.method_6079().method_57826(class_9334.field_50075)) {
            return false;
        }
        if (AntiRegearModule.mc.field_1690.field_1904.method_1434()) {
            return true;
        }
        class_3675.class_306 key = KeyBindingHelper.getBoundKeyOf((class_304)AntiRegearModule.mc.field_1690.field_1904);
        long window = mc.method_22683().method_4490();
        if (key.method_1442() == class_3675.class_307.field_1672) {
            return GLFW.glfwGetMouseButton((long)window, (int)key.method_1444()) == 1;
        }
        return key.method_1442() == class_3675.class_307.field_1668 && key.method_1444() != -1 && GLFW.glfwGetKey((long)window, (int)key.method_1444()) == 1;
    }

    private boolean isContainerActuallyEmpty(class_1703 menu) {
        int size = Math.min(27, menu.field_7761.size());
        for (int i = 0; i < size; ++i) {
            if (menu.method_7611(i).method_7677().method_7960()) continue;
            return false;
        }
        return true;
    }

    private boolean isShulker(class_2338 pos) {
        return pos != null && AntiRegearModule.mc.field_1687.method_8320(pos).method_26204() instanceof class_2480;
    }

    private boolean isHoldingShulker(class_1268 hand) {
        class_1747 bi;
        class_1799 stack = AntiRegearModule.mc.field_1724.method_5998(hand);
        class_1792 class_17922 = stack.method_7909();
        return class_17922 instanceof class_1747 && (bi = (class_1747)class_17922).method_7711() instanceof class_2480;
    }

    private void click(class_1703 menu, int slot, int button, class_1713 type) {
        AntiRegearModule.mc.field_1761.method_2906(menu.field_7763, slot, button, type, (class_1657)AntiRegearModule.mc.field_1724);
    }

    private boolean hasEnemyNearby() {
        for (class_1657 p : AntiRegearModule.mc.field_1687.method_18456()) {
            if (p == AntiRegearModule.mc.field_1724 || !p.method_5805() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !(AntiRegearModule.mc.field_1724.method_5858((class_1297)p) <= this.enemyRange.getValue() * this.enemyRange.getValue())) continue;
            return true;
        }
        return false;
    }

    private boolean isFriendNear(class_2338 pos) {
        if (OyVey.friendManager == null) {
            return false;
        }
        for (class_1657 p : AntiRegearModule.mc.field_1687.method_18456()) {
            if (p == AntiRegearModule.mc.field_1724 || !p.method_5805() || !OyVey.friendManager.isFriend(p) || !(p.method_5707(class_243.method_24953((class_2382)pos)) <= 16.0)) continue;
            return true;
        }
        return false;
    }

    private boolean isAutoRegearActive() {
        boolean autoRegearBusy;
        if (AutoRegearModule.INSTANCE == null) {
            return false;
        }
        boolean bl = autoRegearBusy = AutoRegearModule.INSTANCE.isEnabled() && AutoRegearModule.INSTANCE.placePos != null;
        if (autoRegearBusy) {
            this.autoRegearLastActive = System.currentTimeMillis();
            return true;
        }
        return System.currentTimeMillis() - this.autoRegearLastActive < this.protectTime.getValue();
    }

    private int findInShulker(class_1703 menu, class_1792 desired) {
        for (int slot = 0; slot < 27; ++slot) {
            if (!AntiRegearModule.itemsMatch(menu.method_7611(slot).method_7677().method_7909(), desired)) continue;
            return slot;
        }
        return -1;
    }

    private static int toShulkerPlayerSlot(int rawSlot) {
        return rawSlot < 9 ? 54 + rawSlot : 27 + rawSlot - 9;
    }

    private static boolean itemsMatch(class_1792 a, class_1792 b) {
        if (a == b) {
            return true;
        }
        return !(a != class_1802.field_8249 && a != class_1802.field_8105 || b != class_1802.field_8249 && b != class_1802.field_8105);
    }

    private boolean loadKit() {
        this.targetKit.clear();
        String name = AutoRegearModule.INSTANCE != null ? AutoRegearModule.INSTANCE.kitName.getValue() : "default";
        Path path = AutoRegearModule.getKitPath(name);
        if (path == null || !Files.isRegularFile(path)) return false;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                class_2960 id;
                class_1792 item;
                int slot;
                String[] parts = line.split(":");
                if (parts.length < 3 || (slot = Integer.parseInt(parts[0].trim())) < 0 || slot > 39 || (item = class_7923.field_41178.method_10223(id = class_2960.method_60654((String)(parts[1].trim() + ":" + parts[2].trim()))).map(class_6880.class_6883::comp_349).orElse(class_1802.field_8162)) == class_1802.field_8162) continue;
                this.targetKit.put(slot, item);
            }
            return !this.targetKit.isEmpty();
        } catch (Exception ignored) {
            return false;
        }
    }

    private int calculateMissingScore() {
        int totalMissing = 0;
        for (Map.Entry<Integer, class_1792> entry : this.targetKit.entrySet()) {
            class_1799 present;
            int slot = entry.getKey();
            class_1792 wanted = entry.getValue();
            if (slot < 0 || slot >= 36 || wanted == class_1802.field_8162 || AntiRegearModule.itemsMatch((present = AntiRegearModule.mc.field_1724.method_31548().method_5438(slot)).method_7909(), wanted)) continue;
            ++totalMissing;
        }
        return totalMissing;
    }

    static {
        FACE_SAMPLE_OFFSETS = new class_243[]{class_243.field_1353, new class_243(0.18, 0.0, 0.0), new class_243(-0.18, 0.0, 0.0), new class_243(0.0, 0.18, 0.0), new class_243(0.0, -0.18, 0.0), new class_243(0.0, 0.0, 0.18), new class_243(0.0, 0.0, -0.18)};
    }

    public static enum Mode {
        StealMine,
        Throw;

    }

    public static enum ThrowDirection {
        VIEW,
        FEET;

    }

    public static enum CalcMode {
        TICK,
        FRAME;

    }

    public static enum Rotate {
        SILENT,
        NONE;

    }

    private static class SpillCandidate {
        int slot;
        int priority;

        SpillCandidate(int slot, int priority) {
            this.slot = slot;
            this.priority = priority;
        }
    }
}

