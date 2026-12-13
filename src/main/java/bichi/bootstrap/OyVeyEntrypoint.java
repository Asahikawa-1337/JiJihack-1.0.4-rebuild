/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.api.ModInitializer
 */
package bichi.bootstrap;

import java.util.concurrent.atomic.AtomicBoolean;
import me.alpha432.oyvey.OyVey;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

public final class OyVeyEntrypoint
implements ModInitializer,
ClientModInitializer {
    private static final OyVey DELEGATE = new OyVey();
    private static final AtomicBoolean COMMON_INITIALIZED = new AtomicBoolean();
    private static final AtomicBoolean CLIENT_INITIALIZED = new AtomicBoolean();

    public void onInitialize() {
        OyVeyEntrypoint.initializeCommon();
    }

    public void onInitializeClient() {
        OyVeyEntrypoint.initializeCommon();
        if (CLIENT_INITIALIZED.compareAndSet(false, true)) {
            DELEGATE.onInitializeClient();
        }
    }

    private static void initializeCommon() {
        if (COMMON_INITIALIZED.compareAndSet(false, true)) {
            DELEGATE.onInitialize();
        }
    }
}

