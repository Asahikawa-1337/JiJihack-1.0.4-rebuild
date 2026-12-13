/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10185
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1269$class_9860
 *  net.minecraft.class_1269$class_9861
 *  net.minecraft.class_1292
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1683
 *  net.minecraft.class_1799
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_1922
 *  net.minecraft.class_2199
 *  net.minecraft.class_2237
 *  net.minecraft.class_2238
 *  net.minecraft.class_2244
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2260
 *  net.minecraft.class_2269
 *  net.minecraft.class_2304
 *  net.minecraft.class_2315
 *  net.minecraft.class_2323
 *  net.minecraft.class_2331
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2349
 *  net.minecraft.class_2350
 *  net.minecraft.class_2363
 *  net.minecraft.class_2377
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_2401
 *  net.minecraft.class_2406
 *  net.minecraft.class_2428
 *  net.minecraft.class_243
 *  net.minecraft.class_2480
 *  net.minecraft.class_2533
 *  net.minecraft.class_259
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_2851
 *  net.minecraft.class_2879
 *  net.minecraft.class_2885
 *  net.minecraft.class_3486
 *  net.minecraft.class_3708
 *  net.minecraft.class_3711
 *  net.minecraft.class_3713
 *  net.minecraft.class_3715
 *  net.minecraft.class_3717
 *  net.minecraft.class_3718
 *  net.minecraft.class_3965
 *  net.minecraft.class_4739
 *  net.minecraft.class_5321
 *  net.minecraft.class_638
 *  net.minecraft.class_7202
 *  net.minecraft.class_7714
 *  net.minecraft.class_8886
 */
package me.alpha432.oyvey.util;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.render.PlaceRenderModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.EnchantmentUtil;
import me.alpha432.oyvey.util.traits.Util;
import mixin.render.AccessorClientLevel;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1292;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1683;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_1922;
import net.minecraft.class_2199;
import net.minecraft.class_2237;
import net.minecraft.class_2238;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2260;
import net.minecraft.class_2269;
import net.minecraft.class_2304;
import net.minecraft.class_2315;
import net.minecraft.class_2323;
import net.minecraft.class_2331;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2363;
import net.minecraft.class_2377;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2401;
import net.minecraft.class_2406;
import net.minecraft.class_2428;
import net.minecraft.class_243;
import net.minecraft.class_2480;
import net.minecraft.class_2533;
import net.minecraft.class_259;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2846;
import net.minecraft.class_2851;
import net.minecraft.class_2879;
import net.minecraft.class_2885;
import net.minecraft.class_3486;
import net.minecraft.class_3708;
import net.minecraft.class_3711;
import net.minecraft.class_3713;
import net.minecraft.class_3715;
import net.minecraft.class_3717;
import net.minecraft.class_3718;
import net.minecraft.class_3965;
import net.minecraft.class_4739;
import net.minecraft.class_5321;
import net.minecraft.class_638;
import net.minecraft.class_7202;
import net.minecraft.class_7714;
import net.minecraft.class_8886;

public class InteractionUtil
implements Util {
    private static final double HELPER_PLACE_REACH = 6.0;

    public static boolean canBreak(class_2338 blockPos, class_2680 state) {
        if (!InteractionUtil.mc.field_1724.method_68878() && state.method_26214((class_1922)InteractionUtil.mc.field_1687, blockPos) < 0.0f) {
            return false;
        }
        return state.method_26218((class_1922)InteractionUtil.mc.field_1687, blockPos) != class_259.method_1073();
    }

    public static boolean isPlaceable(class_2338 pos, boolean entityCheck) {
        if (!InteractionUtil.mc.field_1687.method_8320(pos).method_45474()) {
            return false;
        }
        Iterator iterator = InteractionUtil.mc.field_1687.method_8390(class_1297.class, new class_238(pos), e -> !(e instanceof class_1683) && !(e instanceof class_1542) && !(e instanceof class_1303)).iterator();
        if (iterator.hasNext()) {
            class_1297 e2 = (class_1297)iterator.next();
            if (e2 instanceof class_1657) {
                return false;
            }
            return !entityCheck;
        }
        return true;
    }

    public static boolean breakBlock(class_2338 pos) {
        if (!InteractionUtil.canBreak(pos, InteractionUtil.mc.field_1687.method_8320(pos))) {
            return false;
        }
        class_2338 bp = pos instanceof class_2338.class_2339 ? new class_2338((class_2382)pos) : pos;
        mc.method_1562().method_52787((class_2596)new class_2846(class_2846.class_2847.field_12968, bp, class_2350.field_11036));
        mc.method_1562().method_52787((class_2596)new class_2846(class_2846.class_2847.field_12973, bp, class_2350.field_11036));
        InteractionUtil.swing(class_1268.field_5808);
        return true;
    }

    public static void useItem(class_2338 pos) {
        InteractionUtil.useItem(pos, class_1268.field_5808);
    }

    public static void useItem(class_2338 pos, class_1268 hand) {
        class_1269.class_9860 success;
        if (InteractionUtil.mc.field_1687 == null || InteractionUtil.mc.field_1724 == null || InteractionUtil.mc.field_1761 == null) {
            return;
        }
        class_2350 direction = InteractionUtil.mc.field_1765 != null ? ((class_3965)InteractionUtil.mc.field_1765).method_17780() : class_2350.field_11033;
        class_1269 result = InteractionUtil.mc.field_1761.method_2896(InteractionUtil.mc.field_1724, hand, new class_3965(class_243.method_24953((class_2382)pos), direction, pos, false));
        if (result instanceof class_1269.class_9860 && (success = (class_1269.class_9860)result).comp_2909() != class_1269.class_9861.field_52426) {
            InteractionUtil.swing(hand);
        }
    }

    public static boolean place(class_2338 pos, boolean airPlace) {
        return InteractionUtil.place(pos, airPlace, class_1268.field_5808);
    }

    public static boolean place(class_2338 pos, boolean airPlace, class_1268 hand) {
        return InteractionUtil.place(pos, airPlace, hand, false);
    }

    public static boolean place(class_2338 pos, boolean airPlace, class_1268 hand, boolean packet) {
        return InteractionUtil.place(pos, airPlace, hand, packet, null);
    }

    public static boolean place(class_2338 pos, boolean airPlace, class_1268 hand, boolean packet, class_2350 forcedSide) {
        if (InteractionUtil.mc.field_1687 == null || InteractionUtil.mc.field_1724 == null || InteractionUtil.mc.field_1761 == null) {
            return false;
        }
        if (!InteractionUtil.isPlaceable(pos, false)) {
            return false;
        }
        return InteractionUtil.placeSingle(pos, airPlace, hand, packet, forcedSide, false, false);
    }

    public static boolean placeInSelf(class_2338 pos, class_1268 hand, boolean packet, class_2350 forcedSide) {
        if (InteractionUtil.mc.field_1687 == null || InteractionUtil.mc.field_1724 == null || InteractionUtil.mc.field_1761 == null) {
            return false;
        }
        if (!InteractionUtil.isPlaceableInSelf(pos)) {
            return false;
        }
        return InteractionUtil.placeSingle(pos, false, hand, packet, forcedSide, true, false);
    }

    public static boolean placeIgnoringEntities(class_2338 pos, class_1268 hand, boolean packet, class_2350 forcedSide) {
        return InteractionUtil.placeIgnoringEntities(pos, hand, packet, forcedSide, false);
    }

    public static boolean placeIgnoringEntities(class_2338 pos, class_1268 hand, boolean packet, class_2350 forcedSide, boolean allowOccupiedTarget) {
        if (InteractionUtil.mc.field_1687 == null || InteractionUtil.mc.field_1724 == null || InteractionUtil.mc.field_1761 == null) {
            return false;
        }
        class_2680 targetState = InteractionUtil.mc.field_1687.method_8320(pos);
        if (!(targetState.method_45474() || allowOccupiedTarget && targetState.method_27852(class_2246.field_10343))) {
            return false;
        }
        return InteractionUtil.placeSingle(pos, false, hand, packet, forcedSide, false, true, allowOccupiedTarget);
    }

    private static boolean placeSingle(class_2338 pos, boolean airPlace, class_1268 hand, boolean packet, class_2350 forcedSide, boolean allowLocalPlayer, boolean ignoreEntities) {
        return InteractionUtil.placeSingle(pos, airPlace, hand, packet, forcedSide, allowLocalPlayer, ignoreEntities, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean placeSingle(class_2338 pos, boolean airPlace, class_1268 hand, boolean packet, class_2350 forcedSide, boolean allowLocalPlayer, boolean ignoreEntities, boolean allowOccupiedTarget) {
        class_10185 originalInput;
        class_2350 direction;
        if (InteractionUtil.mc.field_1687 == null || InteractionUtil.mc.field_1724 == null || InteractionUtil.mc.field_1761 == null) {
            return false;
        }
        if (!allowOccupiedTarget) {
            
            boolean placeable = ignoreEntities ? InteractionUtil.mc.field_1687.method_8320(pos).method_45474() : (allowLocalPlayer ? InteractionUtil.isPlaceableInSelf(pos) : InteractionUtil.isPlaceable(pos, false));
            if (!placeable) {
                return false;
            }
        }
        class_2350 class_23502 = direction = forcedSide == null ? InteractionUtil.calcSide(pos) : InteractionUtil.getPlaceSide(pos, forcedSide, 6.0);
        if (forcedSide != null && direction == null) {
            return false;
        }
        if (direction == null) {
            if (airPlace) {
                direction = InteractionUtil.mc.field_1765 != null ? ((class_3965)InteractionUtil.mc.field_1765).method_17780() : class_2350.field_11033;
            } else {
                return false;
            }
        }
        class_2338 bp = airPlace ? pos : pos.method_10093(direction);
        class_3965 hitResult = new class_3965(airPlace ? class_243.method_24953((class_2382)pos) : class_243.method_24953((class_2382)bp).method_43206(direction.method_10153(), 0.5), airPlace ? direction : direction.method_10153(), bp, false);
        boolean spoofSneak = !airPlace && InteractionUtil.isInteractive(InteractionUtil.mc.field_1687.method_8320(bp)) && !InteractionUtil.mc.field_1724.method_5715();
        class_10185 class_101852 = originalInput = spoofSneak ? InteractionUtil.mc.field_1724.field_3913.field_54155 : null;
        if (spoofSneak) {
            InteractionUtil.setSpoofedSneak(originalInput);
        }
        try {
            class_1269.class_9860 success;
            class_638 class_6382;
            if (packet && (class_6382 = InteractionUtil.mc.field_1687) instanceof class_638) {
                class_638 clientLevel = class_6382;
                class_7202 prediction = ((AccessorClientLevel)clientLevel).lalahack$getBlockStatePredictionHandler();
                try (class_7202 ignored = prediction.method_41937();){
                    InteractionUtil.mc.field_1724.field_3944.method_52787((class_2596)new class_2885(hand, hitResult, prediction.method_41942()));
                }
                InteractionUtil.swing(hand);
                PlaceRenderModule.notifyPlaced(pos);
                boolean bl = true;
                return bl;
            }
            class_1269 result = InteractionUtil.mc.field_1761.method_2896(InteractionUtil.mc.field_1724, hand, hitResult);
            if (result instanceof class_1269.class_9860 && (success = (class_1269.class_9860)result).comp_2909() != class_1269.class_9861.field_52426) {
                InteractionUtil.swing(hand);
            }
            PlaceRenderModule.notifyPlaced(pos);
            boolean bl = true;
            return bl;
        }
        finally {
            if (spoofSneak) {
                InteractionUtil.restoreInput(originalInput);
            }
        }
    }

    private static boolean isPlaceableInSelf(class_2338 pos) {
        if (!InteractionUtil.mc.field_1687.method_8320(pos).method_45474()) {
            return false;
        }
        for (class_1297 entity2 : InteractionUtil.mc.field_1687.method_8390(class_1297.class, new class_238(pos), entity -> !(entity instanceof class_1683) && !(entity instanceof class_1542) && !(entity instanceof class_1303))) {
            if (!(entity2 instanceof class_1657) || entity2 == InteractionUtil.mc.field_1724) continue;
            return false;
        }
        return true;
    }

    public static class_2338 findHelperPosition(class_2338 target) {
        List<class_2338> path = InteractionUtil.findHelperPath(target);
        return path.size() < 2 ? null : path.get(0);
    }

    public static List<class_2338> findHelperPath(class_2338 target) {
        if (target == null) {
            return List.of();
        }
        int limit = 4;
        ArrayList<PlacementStep> steps = new ArrayList<PlacementStep>();
        if (!InteractionUtil.findHelperChain(target.method_10062(), limit, new HashSet<class_2338>(), steps) || steps.isEmpty()) {
            return List.of();
        }
        return steps.stream().map(PlacementStep::pos).toList();
    }

    private static boolean findHelperChain(class_2338 pos, int remaining, Set<class_2338> visited, List<PlacementStep> result) {
        class_2350[] order;
        if (!InteractionUtil.isPlaceable(pos, true) || !visited.add(pos)) {
            return false;
        }
        class_2350 direct = InteractionUtil.getPlaceSide(pos, 6.0);
        if (direct != null) {
            result.add(new PlacementStep(pos, direct));
            return true;
        }
        if (remaining <= 0) {
            visited.remove(pos);
            return false;
        }
        for (class_2350 direction : order = new class_2350[]{class_2350.field_11033, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11036}) {
            ArrayList<PlacementStep> helperPath;
            class_2338 helper = pos.method_10093(direction);
            if (!InteractionUtil.isPlaceable(helper, true) || visited.contains(helper) || !InteractionUtil.findHelperChain(helper, remaining - 1, new HashSet<class_2338>(visited), helperPath = new ArrayList<PlacementStep>())) continue;
            result.addAll(helperPath);
            result.add(new PlacementStep(pos, direction));
            return true;
        }
        visited.remove(pos);
        return false;
    }

    private static boolean isSolidSupport(class_2338 pos) {
        class_2680 state = InteractionUtil.mc.field_1687.method_8320(pos);
        return !state.method_26215() && !state.method_45474() && state.method_26227().method_15769() && !state.method_26220((class_1922)InteractionUtil.mc.field_1687, pos).method_1110();
    }

    public static class_2350 getPlaceSide(class_2338 pos, double reach) {
        if (InteractionUtil.mc.field_1687 == null || InteractionUtil.mc.field_1724 == null) {
            return null;
        }
        class_2350 normal = InteractionUtil.findClosestPlaceSide(pos, reach, false);
        return normal != null ? normal : InteractionUtil.findClosestPlaceSide(pos, reach, true);
    }

    public static class_2350 getPlaceSide(class_2338 pos, class_2350 preferredSide, double reach) {
        if (preferredSide == null) {
            return InteractionUtil.getPlaceSide(pos, reach);
        }
        if (!InteractionUtil.isValidPlaceSide(pos, preferredSide, reach)) {
            return null;
        }
        if (!InteractionUtil.isInteractive(InteractionUtil.mc.field_1687.method_8320(pos.method_10093(preferredSide)))) {
            return preferredSide;
        }
        class_2350 alternative = InteractionUtil.findClosestPlaceSide(pos, reach, false);
        return alternative != null ? alternative : preferredSide;
    }

    private static class_2350 findClosestPlaceSide(class_2338 pos, double reach, boolean interactive) {
        class_2350 best = null;
        double bestDistance = Double.MAX_VALUE;
        for (class_2350 side : class_2350.values()) {
            if (!InteractionUtil.isValidPlaceSide(pos, side, reach) || InteractionUtil.isInteractive(InteractionUtil.mc.field_1687.method_8320(pos.method_10093(side))) != interactive) continue;
            class_243 face = InteractionUtil.getPlaceHitVec(pos, side);
            double distance = InteractionUtil.mc.field_1724.method_33571().method_1025(face);
            if (!(distance < bestDistance)) continue;
            bestDistance = distance;
            best = side;
        }
        return best;
    }

    private static boolean isValidPlaceSide(class_2338 pos, class_2350 side, double reach) {
        if (InteractionUtil.mc.field_1687 == null || InteractionUtil.mc.field_1724 == null || !InteractionUtil.isSolidSupport(pos.method_10093(side))) {
            return false;
        }
        class_243 face = InteractionUtil.getPlaceHitVec(pos, side);
        return InteractionUtil.mc.field_1724.method_33571().method_1025(face) <= reach * reach;
    }

    public static class_2350 calcSide(class_2338 pos) {
        return InteractionUtil.getPlaceSide(pos, 6.0);
    }

    public static class_243 getPlaceHitVec(class_2338 pos, class_2350 side) {
        return class_243.method_24953((class_2382)pos.method_10093(side)).method_1031((double)(-side.method_10148()) * 0.5, (double)(-side.method_10164()) * 0.5, (double)(-side.method_10165()) * 0.5);
    }

    public static boolean isInteractive(class_2680 state) {
        class_2248 block = state.method_26204();
        return block instanceof class_4739 || block instanceof class_2480 || block instanceof class_3708 || block instanceof class_2304 || block instanceof class_2363 || block instanceof class_2199 || block instanceof class_2331 || block instanceof class_2260 || block instanceof class_2238 || block instanceof class_2377 || block instanceof class_2315 || block instanceof class_8886 || block instanceof class_3713 || block instanceof class_3711 || block instanceof class_2406 || block instanceof class_3717 || block instanceof class_3718 || block instanceof class_3715 || block instanceof class_2428 || block instanceof class_2244 || block instanceof class_2269 || block instanceof class_2401 || block instanceof class_2323 || block instanceof class_2533 || block instanceof class_2349 || block instanceof class_7714 || block instanceof class_2237;
    }

    private static void setSpoofedSneak(class_10185 original) {
        class_10185 spoofed = new class_10185(original.comp_3159(), original.comp_3160(), original.comp_3161(), original.comp_3162(), original.comp_3163(), true, original.comp_3165());
        InteractionUtil.mc.field_1724.field_3944.method_52787((class_2596)new class_2851(spoofed));
        InteractionUtil.mc.field_1724.field_3913.field_54155 = spoofed;
    }

    private static void restoreInput(class_10185 original) {
        InteractionUtil.mc.field_1724.field_3944.method_52787((class_2596)new class_2851(original));
        InteractionUtil.mc.field_1724.field_3913.field_54155 = original;
    }

    public static double getBlockBreakingSpeed(int slot, class_2338 pos) {
        return InteractionUtil.getBlockBreakingSpeed(slot, InteractionUtil.mc.field_1687.method_8320(pos));
    }

    public static double getBlockBreakingSpeed(int slot, class_2680 block) {
        float hardness;
        class_1799 tool;
        int efficiency;
        double speed = ((class_1799)InteractionUtil.mc.field_1724.method_31548().method_67533().get(slot)).method_7924(block);
        if (speed > 1.0 && (efficiency = EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9131, tool = InteractionUtil.mc.field_1724.method_31548().method_5438(slot))) > 0 && !tool.method_7960()) {
            speed += (double)(efficiency * efficiency + 1);
        }
        if (class_1292.method_5576((class_1309)InteractionUtil.mc.field_1724)) {
            speed *= (double)(1.0f + (float)(class_1292.method_5575((class_1309)InteractionUtil.mc.field_1724) + 1) * 0.2f);
        }
        if (InteractionUtil.mc.field_1724.method_6059(class_1294.field_5901)) {
            float k = switch (InteractionUtil.mc.field_1724.method_6112(class_1294.field_5901).method_5578()) {
                case 0 -> 0.3f;
                case 1 -> 0.09f;
                case 2 -> 0.0027f;
                default -> 8.1E-4f;
            };
            speed *= (double)k;
        }
        if (InteractionUtil.mc.field_1724.method_5777(class_3486.field_15517) && EnchantmentUtil.has((class_5321<class_1887>)class_1893.field_9105, class_1304.field_6169)) {
            speed /= 5.0;
        }
        if (!InteractionUtil.mc.field_1724.method_24828()) {
            speed /= 5.0;
        }
        if ((hardness = block.method_26214(null, null)) == -1.0f) {
            return 0.0;
        }
        float ticks = (float)(Math.floor(1.0 / (speed /= (double)(hardness / (float)(!block.method_29291() || ((class_1799)InteractionUtil.mc.field_1724.method_31548().method_67533().get(slot)).method_7951(block) ? 30 : 100)))) + 1.0);
        return (long)(ticks / 20.0f * 1000.0f);
    }

    public static class_2350 right(class_2350 direction) {
        return switch (direction) {
            case class_2350.field_11034 -> class_2350.field_11035;
            case class_2350.field_11035 -> class_2350.field_11039;
            case class_2350.field_11039 -> class_2350.field_11043;
            case class_2350.field_11043 -> class_2350.field_11034;
            default -> throw new IllegalStateException("Unexpected value: " + String.valueOf(direction));
        };
    }

    public static class_2350 left(class_2350 direction) {
        return switch (direction) {
            case class_2350.field_11034 -> class_2350.field_11043;
            case class_2350.field_11043 -> class_2350.field_11039;
            case class_2350.field_11039 -> class_2350.field_11035;
            case class_2350.field_11035 -> class_2350.field_11034;
            default -> throw new IllegalStateException("Unexpected value: " + String.valueOf(direction));
        };
    }

    private static void swing(class_1268 hand) {
        if (InteractionUtil.mc.field_1724 == null) {
            return;
        }
        AntiCheatModule.SwingMode mode = InteractionUtil.getActiveSwingMode();
        switch (mode) {
            case NONE: {
                break;
            }
            case MAIN: {
                InteractionUtil.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case OFF: {
                InteractionUtil.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case PACKET: {
                if (InteractionUtil.mc.field_1724.field_3944 == null) break;
                InteractionUtil.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case AUTO: {
                InteractionUtil.mc.field_1724.method_6104(hand);
            }
        }
    }

    private static AntiCheatModule.SwingMode getActiveSwingMode() {
        if (InteractionUtil.mc.field_1724 == null) {
            return AntiCheatModule.SwingMode.AUTO;
        }
        try {
            StackTraceElement[] stackTrace;
            for (StackTraceElement element : stackTrace = Thread.currentThread().getStackTrace()) {
                Object module;
                Class<?> clazz;
                String className = element.getClassName();
                if (className.indexOf(46) < 0) continue;
                try {
                    clazz = Class.forName(className, false, InteractionUtil.class.getClassLoader());
                }
                catch (Throwable ignored) {
                    continue;
                }
                if (!Module.class.isAssignableFrom(clazz) || (module = OyVey.moduleManager.getModuleByClass(clazz.asSubclass(Module.class))) == null || !((Module)module).isEnabled()) continue;
                for (Field field : clazz.getDeclaredFields()) {
                    Setting setting;
                    field.setAccessible(true);
                    Object obj = field.get(module);
                    if (!(obj instanceof Setting) || !((setting = (Setting)obj).getValue() instanceof Enum)) continue;
                    String enumName = ((Enum)setting.getValue()).name();
                    for (AntiCheatModule.SwingMode sm : AntiCheatModule.SwingMode.values()) {
                        if (!sm.name().equalsIgnoreCase(enumName)) continue;
                        return sm;
                    }
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return AntiCheatModule.globalSwingMode();
    }

    private record PlacementStep(class_2338 pos, class_2350 supportSide) {
    }
}

