/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 */
package me.alpha432.oyvey.util.compat;

import java.lang.reflect.Method;
import me.alpha432.oyvey.features.modules.render.ChamsModule;
import me.alpha432.oyvey.features.modules.render.NametagsModule;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_1657;

public final class EntityCullingCompat
implements Util {
    private static final double FORCE_RANGE_SQ = 16384.0;
    private static boolean resolved;
    private static boolean unavailable;
    private static Method setTimeout;

    private EntityCullingCompat() {
    }

    public static void tick() {
        boolean nametagsOn;
        if (EntityCullingCompat.mc.field_1724 == null || EntityCullingCompat.mc.field_1687 == null) {
            return;
        }
        ChamsModule chams = ChamsModule.INSTANCE;
        NametagsModule nametags = NametagsModule.INSTANCE;
        boolean chamsOn = chams != null && chams.isEnabled();
        boolean bl = nametagsOn = nametags != null && nametags.isEnabled();
        if (!chamsOn && !nametagsOn) {
            return;
        }
        if (!resolved) {
            EntityCullingCompat.resolve();
        }
        if (unavailable) {
            return;
        }
        for (class_1297 entity : EntityCullingCompat.mc.field_1687.method_18112()) {
            boolean needed;
            if (entity == EntityCullingCompat.mc.field_1724 || EntityCullingCompat.mc.field_1724.method_5858(entity) > 16384.0) continue;
            boolean bl2 = needed = chamsOn && chams.shouldRender(entity) || nametagsOn && entity instanceof class_1657;
            if (!needed) continue;
            try {
                setTimeout.invoke((Object)entity, new Object[0]);
            }
            catch (Throwable throwable) {
                unavailable = true;
                return;
            }
        }
    }

    private static void resolve() {
        resolved = true;
        try {
            Class<?> cullable = Class.forName("dev.tr7zw.entityculling.versionless.access.Cullable");
            setTimeout = cullable.getMethod("setTimeout", new Class[0]);
        }
        catch (Throwable throwable) {
            unavailable = true;
        }
    }
}

