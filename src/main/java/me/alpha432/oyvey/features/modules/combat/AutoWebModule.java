/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2879
 *  net.minecraft.class_3532
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.CrystalPrediction;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2879;
import net.minecraft.class_3532;

public final class AutoWebModule
extends Module {
    public static final int ROTATION_PRIORITY = 600;
    public static AutoWebModule INSTANCE;
    public static boolean force;
    public static boolean ignore;
    public final Setting<Page> page = this.mode("Page", Page.GENERAL);
    public final Setting<Long> placeDelay = this.num("PlaceDelay", Long.valueOf(50L), Long.valueOf(0L), Long.valueOf(500L), 1L);
    public final Setting<Integer> blocksPer = this.num("BlocksPer", 2, 1, 10);
    public final Setting<Integer> predictTicks = this.num("PredictTicks", 21, 0, 50);
    public final Setting<Integer> maxWebs = this.num("MaxWebs", 8, 1, 8);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(5.0), Double.valueOf(0.0), Double.valueOf(6.0), 0.1);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(6.2), Double.valueOf(0.0), Double.valueOf(8.0), 0.1);
    public final Setting<Boolean> detectMining = this.bool("DetectMining", true);
    public final Setting<Timing> timing = this.mode("Timing", Timing.PRE);
    public final Setting<Boolean> feet = this.bool("Feet", true);
    public final Setting<Boolean> feetExtend = this.bool("FeetExtend", false);
    public final Setting<Boolean> face = this.bool("Face", false);
    public final Setting<Boolean> down = this.bool("Down", false);
    public final Setting<Boolean> usingPause = this.bool("UsingPause", true);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    public final Setting<Boolean> rotate = this.bool("Rotate", false);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<Boolean> yawStep = this.bool("YawStep", false);
    public final Setting<Boolean> whenElytra = this.bool("FallFlying", true);
    public final Setting<Double> steps = this.num("Steps", Double.valueOf(0.3), Double.valueOf(0.1), Double.valueOf(1.0), 0.01);
    public final Setting<Boolean> onlyLooking = this.bool("OnlyLooking", true);
    public final Setting<Double> fov = this.num("Fov", Double.valueOf(20.0), Double.valueOf(0.0), Double.valueOf(360.0), 0.1);
    public final Setting<Integer> priority = this.num("Priority", 10, 0, 100);
    private final Timer timer = new Timer();
    private final Set<class_2338> attemptedPositions = new LinkedHashSet<class_2338>();
    private class_2338 pendingRotation;
    private boolean pendingIgnore;
    private int progress;

    public AutoWebModule() {
        super("AutoWeb", "Places cobwebs in nearby enemy positions.", Module.Category.COMBAT);
        INSTANCE = this;
        this.configureVisibility();
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == TickEvent.Pre.class || eventType == TickEvent.Post.class ? 600 : 0;
    }

    private void configureVisibility() {
        Setting[] general;
        for (Setting setting : general = new Setting[]{this.placeDelay, this.blocksPer, this.predictTicks, this.maxWebs, this.placeRange, this.targetRange, this.detectMining, this.timing, this.feet, this.feetExtend, this.face, this.down, this.usingPause, this.switchMode, this.swingMode}) {
            setting.setVisibility(value -> this.page.getValue() == Page.GENERAL);
        }
        this.rotate.setVisibility(value -> this.page.getValue() == Page.ROTATE);
        this.rotateMode.setVisibility(value -> this.page.getValue() == Page.ROTATE && this.rotate.getValue() != false);
        this.yawStep.setVisibility(value -> this.page.getValue() == Page.ROTATE && this.rotate.getValue() != false);
        this.yawStep.setParent(this.rotate);
        this.whenElytra.setVisibility(value -> this.page.getValue() == Page.ROTATE && this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.whenElytra.setParent(this.yawStep);
        this.steps.setVisibility(value -> this.page.getValue() == Page.ROTATE && this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.steps.setParent(this.yawStep);
        this.onlyLooking.setVisibility(value -> this.page.getValue() == Page.ROTATE && this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.onlyLooking.setParent(this.yawStep);
        this.fov.setVisibility(value -> this.page.getValue() == Page.ROTATE && this.rotate.getValue() != false && this.yawStep.getValue() != false && this.onlyLooking.getValue() != false);
        this.fov.setParent(this.onlyLooking);
        this.priority.setVisibility(value -> this.page.getValue() == Page.ROTATE && this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.priority.setParent(this.yawStep);
    }

    @Override
    public void onEnable() {
        force = false;
        ignore = false;
        this.attemptedPositions.clear();
        this.pendingRotation = null;
        this.pendingIgnore = false;
        this.progress = 0;
        this.timer.setMs(this.placeDelay.getValue());
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Override
    public void onDisable() {
        force = false;
        ignore = false;
        this.attemptedPositions.clear();
        this.pendingRotation = null;
        this.pendingIgnore = false;
        this.progress = 0;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    public String getDisplayInfo() {
        return this.pendingRotation == null ? null : "Working";
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (this.timing.getValue() == Timing.POST) {
            return;
        }
        this.update();
    }

    @Subscribe
    public void onPostTick(TickEvent.Post event) {
        if (this.timing.getValue() == Timing.PRE) {
            return;
        }
        this.update();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void update() {
        if (AutoWebModule.nullCheck() || AutoWebModule.mc.field_1761 == null) {
            return;
        }
        if (this.pendingRotation != null) {
            if (!this.isPendingPlacementValid(this.pendingRotation)) {
                this.pendingRotation = null;
                this.pendingIgnore = false;
                if (OyVey.rotationManager != null) {
                    OyVey.rotationManager.cancel(this);
                }
            } else {
                return;
            }
        }
        if (!force && !this.timer.passedMs(this.placeDelay.getValue())) {
            return;
        }
        if (!this.hasUsableWeb()) {
            return;
        }
        if (this.usingPause.getValue().booleanValue() && AutoWebModule.mc.field_1724.method_6115()) {
            return;
        }
        this.attemptedPositions.clear();
        this.progress = 0;
        ignore = force;
        try {
            block8: for (class_1657 player : this.enemies()) {
                PlacementAttempt attempt;
                if (this.progress >= this.blocksPer.getValue()) {
                    return;
                }
                class_238 predictedBox = this.predictBox(player);
                class_238 currentBox = player.method_5829();
                List<class_2338> feetPositions = this.collectPositions(0.0, predictedBox, currentBox);
                List<class_2338> facePositions = this.collectPositions(1.1, predictedBox, currentBox);
                int webs = this.countWebs(predictedBox, currentBox);
                if (this.feet.getValue().booleanValue()) {
                    boolean alreadyHasFeetWeb = false;
                    for (class_2338 p : feetPositions) {
                        if (!this.isWebBlock(p)) continue;
                        alreadyHasFeetWeb = true;
                        break;
                    }
                    if (!alreadyHasFeetWeb || ignore) {
                        for (class_2338 pos : feetPositions) {
                            PlacementAttempt attempt2 = this.placeWeb(pos);
                            if (attempt2 == PlacementAttempt.PENDING) {
                                return;
                            }
                            if (attempt2 != PlacementAttempt.PLACED) continue;
                            ++webs;
                            break;
                        }
                    }
                }
                if (this.down.getValue().booleanValue()) {
                    class_243 center = predictedBox.method_1005();
                    PlacementAttempt attempt3 = this.placeWeb(class_2338.method_49637((double)center.field_1352, (double)(predictedBox.field_1322 - 0.8), (double)center.field_1350));
                    if (attempt3 == PlacementAttempt.PENDING) {
                        return;
                    }
                }
                if (webs >= this.maxWebs.getValue() && !ignore) continue;
                if (this.feetExtend.getValue().booleanValue()) {
                    for (class_2338 pos : feetPositions) {
                        attempt = this.placeWeb(pos);
                        if (attempt == PlacementAttempt.PENDING) {
                            return;
                        }
                        if (attempt != PlacementAttempt.PLACED || ++webs < this.maxWebs.getValue()) continue;
                        break;
                    }
                }
                if (webs >= this.maxWebs.getValue() && !ignore || !this.face.getValue().booleanValue()) continue;
                for (class_2338 pos : facePositions) {
                    attempt = this.placeWeb(pos);
                    if (attempt == PlacementAttempt.PENDING) {
                        return;
                    }
                    if (attempt != PlacementAttempt.PLACED || ++webs < this.maxWebs.getValue()) continue;
                    continue block8;
                }
            }
        }
        finally {
            ignore = false;
        }
    }

    private PlacementAttempt placeWeb(class_2338 pos) {
        boolean allowExisting;
        if (pos == null || !this.attemptedPositions.add(pos.method_10062()) || this.progress >= this.blocksPer.getValue()) {
            return PlacementAttempt.SKIPPED;
        }
        if (this.detectMining.getValue().booleanValue() && this.isMining(pos)) {
            return PlacementAttempt.SKIPPED;
        }
        boolean bl = allowExisting = ignore && AutoWebModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10343);
        if (!this.canPlaceWeb(pos, allowExisting)) {
            return PlacementAttempt.SKIPPED;
        }
        class_2350 support = InteractionUtil.getPlaceSide(pos, this.placeRange.getValue());
        if (support == null || pos.method_10264() >= 320) {
            return PlacementAttempt.SKIPPED;
        }
        class_243 hit = InteractionUtil.getPlaceHitVec(pos, support);
        if (this.advanceYawStep(hit)) {
            return PlacementAttempt.PENDING;
        }
        RotationRequest request = this.rotationRequest();
        if (request == RotationRequest.NONE) {
            return this.placeNow(pos, support, allowExisting) ? PlacementAttempt.PLACED : PlacementAttempt.SKIPPED;
        }
        if (request == RotationRequest.C06) {
            boolean[] placed = new boolean[]{false};
            OyVey.rotationManager.rotateC06(Angles.pos(hit), this.effectivePriority(), () -> {
                placed[0] = this.placeNow(pos, support, allowExisting);
            });
            return placed[0] ? PlacementAttempt.PLACED : PlacementAttempt.SKIPPED;
        }
        this.pendingRotation = pos.method_10062();
        this.pendingIgnore = allowExisting;
        OyVey.rotationManager.sync(Angles.pos(hit), this.effectivePriority(), () -> {
            try {
                this.placeNow(pos, support, allowExisting);
            }
            finally {
                if (pos.equals((Object)this.pendingRotation)) {
                    this.pendingRotation = null;
                    this.pendingIgnore = false;
                }
            }
        }, request.toClientMode(), this, () -> this.isPendingPlacementValid(pos));
        return PlacementAttempt.PENDING;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean placeNow(class_2338 pos, class_2350 support, boolean allowExisting) {
        if (!this.isEnabled() || AutoWebModule.nullCheck() || !this.canPlaceWeb(pos, allowExisting)) {
            return false;
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (OyVey.switchManager == null) {
            return false;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(this::isCobweb, mode, this);
        if (!lease.isUsable()) {
            return false;
        }
        try {
            if (!this.isCobweb(AutoWebModule.mc.field_1724.method_6047())) {
                boolean bl = false;
                return bl;
            }
            boolean placed = InteractionUtil.placeIgnoringEntities(pos, class_1268.field_5808, false, support, allowExisting);
            if (placed) {
                this.swing(class_1268.field_5808);
                ++this.progress;
                force = false;
                this.timer.reset();
            }
            boolean bl = placed;
            return bl;
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private boolean advanceYawStep(class_243 hit) {
        if (!this.shouldYawStep() || OyVey.rotationManager == null) {
            return false;
        }
        Angles target = Angles.pos(hit);
        if (OyVey.rotationManager.inFov(target, this.fov.getValue().floatValue())) {
            return false;
        }
        float fraction = this.steps.getValue().floatValue();
        float currentYaw = OyVey.rotationManager.getServerYaw();
        float currentPitch = OyVey.rotationManager.getServerPitch();
        Angles next = new Angles(currentYaw + class_3532.method_15393((float)(target.yRot() - currentYaw)) * fraction, currentPitch + (target.xRot() - currentPitch) * fraction);
        OyVey.rotationManager.sync(next, this.effectivePriority(), () -> {}, AntiCheatModule.RotateMode.SMOOTH, this, this::isEnabled);
        return this.onlyLooking.getValue();
    }

    private boolean isPendingPlacementValid(class_2338 pos) {
        boolean valid;
        boolean bl = valid = this.isEnabled() && pos != null && pos.equals((Object)this.pendingRotation) && this.canPlaceWeb(pos, this.pendingIgnore) && InteractionUtil.getPlaceSide(pos, this.placeRange.getValue()) != null;
        if (!valid && pos != null && pos.equals((Object)this.pendingRotation)) {
            this.pendingRotation = null;
            this.pendingIgnore = false;
        }
        return valid;
    }

    private boolean canPlaceWeb(class_2338 pos, boolean allowExisting) {
        if (AutoWebModule.mc.field_1687 == null || pos == null) {
            return false;
        }
        class_2680 state = AutoWebModule.mc.field_1687.method_8320(pos);
        return state.method_45474() || allowExisting && state.method_27852(class_2246.field_10343);
    }

    private boolean hasUsableWeb() {
        if (this.isCobweb(AutoWebModule.mc.field_1724.method_6047())) {
            return true;
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (mode == AntiCheatModule.SwitchMode.NONE) {
            return false;
        }
        int limit = mode == AntiCheatModule.SwitchMode.INVENTORY ? 36 : 9;
        for (int slot = 0; slot < limit; ++slot) {
            if (!this.isCobweb(AutoWebModule.mc.field_1724.method_31548().method_5438(slot))) continue;
            return true;
        }
        return false;
    }

    private boolean isCobweb(class_1799 stack) {
        return stack != null && stack.method_31574(class_1802.field_8786);
    }

    private boolean isMining(class_2338 pos) {
        return pos.equals((Object)SpeedMineModule.getBreakPos()) || pos.equals((Object)SpeedMineModule.secondPos);
    }

    private List<class_1657> enemies() {
        if (AutoWebModule.nullCheck()) {
            return List.of();
        }
        double range = this.targetRange.getValue();
        double rangeSqr = range * range;
        ArrayList<class_1657> result = new ArrayList<class_1657>();
        for (class_1657 player : AutoWebModule.mc.field_1687.method_8390(class_1657.class, AutoWebModule.mc.field_1724.method_5829().method_1014(range), class_1297::method_5805)) {
            if (player == AutoWebModule.mc.field_1724 || !player.method_5805() || OyVey.friendManager != null && OyVey.friendManager.isFriend(player) || !(AutoWebModule.mc.field_1724.method_5858((class_1297)player) <= rangeSqr)) continue;
            result.add(player);
        }
        return result;
    }

    private class_238 predictBox(class_1657 player) {
        int ticks = this.predictTicks.getValue();
        if (ticks <= 0) {
            return player.method_5829();
        }
        return CrystalPrediction.predict((class_1937)AutoWebModule.mc.field_1687, player, ticks, new CrystalPrediction.Settings(false, 1.0, 1.0, 1.0));
    }

    private List<class_2338> collectPositions(double yOffset, class_238 ... boxes) {
        LinkedHashSet result = new LinkedHashSet();
        double eps = 0.001;
        for (class_238 box : boxes) {
            double yy = box.field_1322 + yOffset;
            if (yOffset > 0.0 && yy >= box.field_1325) continue;
            int y = class_3532.method_15357((double)(yy + 0.001));
            int minX = class_3532.method_15357((double)(box.field_1323 + 0.001));
            int maxX = class_3532.method_15357((double)(box.field_1320 - 0.001));
            int minZ = class_3532.method_15357((double)(box.field_1321 + 0.001));
            int maxZ = class_3532.method_15357((double)(box.field_1324 - 0.001));
            class_243 c = box.method_1005();
            ArrayList<class_2338> local = new ArrayList<class_2338>();
            for (int x = minX; x <= maxX; ++x) {
                for (int z = minZ; z <= maxZ; ++z) {
                    local.add(new class_2338(x, y, z));
                }
            }
            local.sort(Comparator.comparingDouble(p -> {
                double dx = (double)p.method_10263() + 0.5 - c.field_1352;
                double dz = (double)p.method_10260() + 0.5 - c.field_1350;
                return dx * dx + dz * dz;
            }));
            result.addAll(local);
        }
        return new ArrayList<class_2338>(result);
    }

    private boolean isWebBlock(class_2338 pos) {
        return AutoWebModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10343) && !this.isMining(pos);
    }

    private int countWebs(class_238 ... boxes) {
        LinkedHashSet<class_2338> checked = new LinkedHashSet<class_2338>();
        int webs = 0;
        for (double yo : new double[]{0.0, 1.1}) {
            for (class_2338 pos : this.collectPositions(yo, boxes)) {
                if (!checked.add(pos) || !this.isWebBlock(pos)) continue;
                ++webs;
            }
        }
        return webs;
    }

    private boolean shouldYawStep() {
        return this.rotate.getValue() != false && this.yawStep.getValue() != false && (this.whenElytra.getValue() != false || !AutoWebModule.mc.field_1724.method_6128());
    }

    private int effectivePriority() {
        return 600 + this.priority.getValue();
    }

    private RotationRequest rotationRequest() {
        if (!this.rotate.getValue().booleanValue() || OyVey.rotationManager == null) {
            return RotationRequest.NONE;
        }
        if (this.shouldYawStep()) {
            return RotationRequest.NONE;
        }
        return switch (this.resolveRotateMode().ordinal()) {
            default -> throw new MatchException(null, null);
            case 4 -> RotationRequest.C06;
            case 2 -> RotationRequest.SMOOTH;
            case 3 -> RotationRequest.ONTICK;
            case 0, 1 -> RotationRequest.NONE;
        };
    }

    private RotateMode resolveRotateMode() {
        RotateMode configured = this.rotateMode.getValue();
        if (configured != RotateMode.DEFAULT) {
            return configured;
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

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode configured = this.switchMode.getValue();
        if (configured != SwitchMode.DEFAULT) {
            return configured.toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    private void swing(class_1268 hand) {
        if (AutoWebModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                AutoWebModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                AutoWebModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (AutoWebModule.mc.field_1724.field_3944 == null) break;
                AutoWebModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                AutoWebModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    public static enum Page {
        GENERAL,
        ROTATE;

    }

    public static enum Timing {
        ALL,
        PRE,
        POST;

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

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;

    }

    private static enum PlacementAttempt {
        SKIPPED,
        PLACED,
        PENDING;

    }

    private static enum RotationRequest {
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        private AntiCheatModule.RotateMode toClientMode() {
            return this == SMOOTH ? AntiCheatModule.RotateMode.SMOOTH : AntiCheatModule.RotateMode.ONTICK;
        }
    }
}

