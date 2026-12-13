/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1291
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1799
 *  net.minecraft.class_239
 *  net.minecraft.class_241
 *  net.minecraft.class_4048
 *  net.minecraft.class_5134
 *  net.minecraft.class_6880
 *  net.minecraft.class_746
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.handler;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.Stage;
import me.alpha432.oyvey.event.impl.entity.JumpDelayEvent;
import me.alpha432.oyvey.event.impl.entity.SlowDownEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.entity.player.UpdateWalkingPlayerEvent;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionTracker;
import me.alpha432.oyvey.features.modules.movement.NoPushModule;
import me.alpha432.oyvey.features.modules.movement.NoSlowModule;
import me.alpha432.oyvey.features.modules.movement.ScaffoldModule;
import me.alpha432.oyvey.features.modules.player.GhostHandModule;
import me.alpha432.oyvey.features.modules.player.NoEffectModule;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1291;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_4048;
import net.minecraft.class_5134;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import net.minecraft.class_9334;

public class PlayerHandler {
    public static class_239 handleGhostHandRaycast(class_746 player, class_1297 cameraEntity, float partialTick) {
        if (GhostHandModule.ignoresEntities()) {
            return cameraEntity.method_5745(player.method_55754(), partialTick, false);
        }
        return null;
    }

    public static boolean handleBlockPush() {
        return NoPushModule.isActive();
    }

    public static float handleNoSlowMultiplier(class_746 player, float original) {
        class_1799 stack;
        NoSlowModule module;
        SlowDownEvent slowdown = new SlowDownEvent(original);
        Util.EVENT_BUS.post(slowdown);
        float result = slowdown.getFactor();
        NoSlowModule noSlowModule = module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(NoSlowModule.class);
        if (module != null && module.isEnabled() && player.method_6115() && ((stack = player.method_6030()).method_57826(class_9334.field_50075) && module.food.getValue().booleanValue() || stack.method_57826(class_9334.field_55878) && module.sword.getValue().booleanValue())) {
            return 1.0f;
        }
        return result;
    }

    public static boolean handleNoSlowFlag(class_746 player, boolean original) {
        class_1799 stack;
        NoSlowModule module;
        NoSlowModule noSlowModule = module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(NoSlowModule.class);
        if (module != null && module.isEnabled() && player.method_6115() && ((stack = player.method_6030()).method_57826(class_9334.field_50075) && module.food.getValue().booleanValue() || stack.method_57826(class_9334.field_55878) && module.sword.getValue().booleanValue())) {
            return false;
        }
        return original;
    }

    public static class_241 handleNoSlowSneak(class_746 player, class_241 input) {
        NoSlowModule module;
        if (input.method_35587() <= 0.0f) {
            return input;
        }
        NoSlowModule noSlowModule = module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(NoSlowModule.class);
        if (module == null || !module.sneaksFree()) {
            return input;
        }
        if (!player.method_20303()) {
            return input;
        }
        float factor = (float)player.method_45325(class_5134.field_51584);
        if (factor <= 0.0f || factor >= 1.0f) {
            return input;
        }
        return new class_241(input.field_1343 / factor, input.field_1342 / factor);
    }

    public static void handleTickPre(class_746 player) {
        RemotePredictionTracker.tick(player);
        Util.EVENT_BUS.post(new TickEvent.Pre());
    }

    public static void handleTickPost() {
        Util.EVENT_BUS.post(new TickEvent.Post());
    }

    public static void handleSendPositionPre(class_746 player) {
        Util.EVENT_BUS.post(new UpdateWalkingPlayerEvent(Stage.PRE));
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.pushPacketRotation(player);
        }
    }

    public static void handleSendPositionPost(class_746 player) {
        Util.EVENT_BUS.post(new UpdateWalkingPlayerEvent(Stage.POST));
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.popPacketRotation(player);
        }
    }

    public static Boolean handleHasEffect(Object entity, class_6880<class_1291> effect) {
        if (!(entity instanceof class_746)) {
            return null;
        }
        if (effect.comp_349() == class_1294.field_5906.comp_349() && NoEffectModule.disablesSlowFalling()) {
            return false;
        }
        if (effect.comp_349() == class_1294.field_5902.comp_349() && NoEffectModule.disablesLevitation()) {
            return false;
        }
        if (effect.comp_349() == class_1294.field_5909.comp_349() && NoEffectModule.disablesSlowness()) {
            return false;
        }
        return null;
    }

    public static Integer handleElytraFlyNoAnimationTicks(Object entity) {
        return null;
    }

    public static class_4048 handleElytraFlyNoAnimationDimensions(Object entity) {
        return null;
    }

    public static int handleJumpDelayTick(Object entity, int currentDelay) {
        if (!(entity instanceof class_746)) {
            return currentDelay;
        }
        JumpDelayEvent event = new JumpDelayEvent(currentDelay);
        Util.EVENT_BUS.post(event);
        return event.getDelay();
    }

    public static boolean handleSyncJumpPre(Object entity) {
        if (entity instanceof class_746 && ScaffoldModule.shouldDelayTowerJump()) {
            return true;
        }
        if (entity instanceof class_746) {
            class_746 player = (class_746)entity;
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.pushMoveFixRotation(player);
            }
        }
        return false;
    }

    public static void handleSyncJumpPost(Object entity) {
        if (entity instanceof class_746) {
            class_746 player = (class_746)entity;
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.popMoveFixRotation(player);
            }
        }
    }
}

