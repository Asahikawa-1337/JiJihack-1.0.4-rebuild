/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5529
 *  net.minecraft.class_638
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.world;

import me.alpha432.oyvey.event.impl.entity.EntitySpawnEvent;
import me.alpha432.oyvey.event.impl.entity.EntitySpawnedEvent;
import me.alpha432.oyvey.event.impl.entity.RemoveEntityEvent;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_638.class})
public class MixinClientLevel {
    @Inject(method={"method_53875"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$onAddEntity(class_1297 entity, CallbackInfo ci) {
        if (Util.EVENT_BUS.post(new EntitySpawnEvent(entity))) {
            ci.cancel();
        }
    }

    @Inject(method={"method_53875"}, at={@At(value="TAIL")})
    private void lalahack$onEntityAdded(class_1297 entity, CallbackInfo ci) {
        Util.EVENT_BUS.post(new EntitySpawnedEvent(entity));
    }

    @Inject(method={"method_2945"}, at={@At(value="HEAD")})
    private void lalahack$onRemoveEntity(int entityId, class_1297.class_5529 reason, CallbackInfo ci) {
        class_1297 entity = ((class_638)(Object)this).method_8469(entityId);
        if (entity != null) {
            Util.EVENT_BUS.post(new RemoveEntityEvent(entity, reason));
        }
    }
}

