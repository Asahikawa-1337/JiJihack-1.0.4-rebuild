/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 */
package me.alpha432.oyvey.features.modules.client;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_442;

public final class AntiCrashModule
extends Module {
    private static final long RECOVERY_WINDOW_MS = 30000L;
    private static AntiCrashModule INSTANCE;
    private static long recoveryWindowStart;
    private static int recoveryCount;
    public final Setting<Boolean> logCrash = this.bool("LogCrash", true);
    public final Setting<Integer> maxRecoveries = this.num("MaxRecoveries", Integer.valueOf(3), Integer.valueOf(1), Integer.valueOf(10), 1);

    public AntiCrashModule() {
        super("AntiCrash", "Returns to the title screen after recoverable client exceptions.", Module.Category.CLIENT);
        this.enabled.setValueNoEvent(true);
        INSTANCE = this;
    }

    public static boolean recover(class_310 client, Throwable throwable) {
        int limit;
        AntiCrashModule module = INSTANCE;
        if (module != null && !((Boolean)module.enabled.getValue()).booleanValue()) {
            return false;
        }
        if (throwable instanceof VirtualMachineError || "java.lang.ThreadDeath".equals(throwable.getClass().getName())) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (now - recoveryWindowStart > 30000L) {
            recoveryWindowStart = now;
            recoveryCount = 0;
        }
        int n = limit = module == null ? 3 : module.maxRecoveries.getValue();
        if (recoveryCount >= limit) {
            return false;
        }
        ++recoveryCount;
        if (module == null || module.logCrash.getValue().booleanValue()) {
            OyVey.LOGGER.error("Recovered from a client exception; returning to the title screen (attempt {}/{})", (Object)recoveryCount, (Object)limit, (Object)throwable);
        }
        class_442 titleScreen = new class_442();
        try {
            client.method_76795((class_437)titleScreen, false);
        }
        catch (Throwable cleanupFailure) {
            try {
                client.method_1507((class_437)titleScreen);
            }
            catch (Throwable screenFailure) {
                OyVey.LOGGER.error("AntiCrash could not open the title screen", screenFailure);
                return false;
            }
        }
        return true;
    }
}

