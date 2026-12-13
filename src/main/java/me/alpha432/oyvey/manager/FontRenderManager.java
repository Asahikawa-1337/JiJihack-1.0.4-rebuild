/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package me.alpha432.oyvey.manager;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.client.FontModule;
import me.alpha432.oyvey.util.render.LuminRenderSystem;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import me.alpha432.oyvey.util.render.batch.BatchRenderer;
import net.minecraft.class_332;

public final class FontRenderManager {
    private final BatchRenderer batch = new BatchRenderer();

    public void beginFrame() {
        LuminRenderSystem.beginRenderFrame();
        StrinovaBlur.beginFrame();
    }

    public BatchRenderer batch() {
        return this.batch;
    }

    public void beginHudBatch(class_332 graphics) {
        FontModule module;
        FontModule fontModule = module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(FontModule.class);
        if (module != null && module.isEnabled() && module.batchRendering.getValue().booleanValue()) {
            this.batch.open(graphics);
        }
    }

    public void flushHudBatch() {
        if (this.batch.isActive()) {
            this.batch.flush();
        }
    }
}

