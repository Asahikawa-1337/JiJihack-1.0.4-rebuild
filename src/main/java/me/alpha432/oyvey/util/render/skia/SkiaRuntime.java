/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.github.humbleui.skija.ColorAlphaType
 *  io.github.humbleui.skija.ColorType
 *  io.github.humbleui.skija.ImageInfo
 *  io.github.humbleui.skija.Surface
 */
package me.alpha432.oyvey.util.render.skia;

import io.github.humbleui.skija.ColorAlphaType;
import io.github.humbleui.skija.ColorType;
import io.github.humbleui.skija.ImageInfo;
import io.github.humbleui.skija.Surface;
import me.alpha432.oyvey.OyVey;

public final class SkiaRuntime {
    private static boolean probed;
    private static boolean available;

    private SkiaRuntime() {
    }

    public static boolean isAvailable() {
        block3: {
            if (!probed) {
                probed = true;
                try {
                    Surface probe = Surface.makeRaster((ImageInfo)new ImageInfo(1, 1, ColorType.RGBA_8888, ColorAlphaType.PREMUL, null));
                    probe.close();
                    available = true;
                }
                catch (Throwable t) {
                    available = false;
                    if (OyVey.LOGGER == null) break block3;
                    OyVey.LOGGER.warn("Skia backend unavailable, Skia HUD features fall back to legacy rendering", t);
                }
            }
        }
        return available;
    }
}

