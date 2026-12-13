/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.client;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class FontModule
extends Module {
    public final Setting<Mode> mode = this.mode("Mode", Mode.ONYX_LEXEND);
    public final Setting<SizePreset> sizeMode = this.mode("SizeMode", SizePreset.CUSTOM);
    public final Setting<Double> size = this.num("CustomSize", Double.valueOf(7.0), Double.valueOf(6.0), Double.valueOf(18.0), 1.0);
    public final Setting<Double> offset = this.num("Offset", Double.valueOf(0.0), Double.valueOf(-5.0), Double.valueOf(5.0), 0.5);
    public final Setting<Boolean> batchRendering = this.bool("BatchRendering", false);

    public FontModule() {
        super("Fonts", "Controls TrollHack Recode font preferences.", Module.Category.CLIENT);
        this.size.setVisibility(value -> this.sizeMode.getValue() == SizePreset.CUSTOM);
    }

    public static enum Mode {
        ONYX_JURA("jura-light.ttf"),
        ONYX_LEXEND("lexenddeca-regular.ttf"),
        MISANS("next/mi-sans-regular.ttf"),
        GOOGLE_SANS("next/google-sans-regular.ttf"),
        GOOGLE_SANS_MEDIUM("next/google-sans-medium.ttf"),
        GOOGLE_SANS_SEMI_BOLD("next/google-sans-semibold.ttf"),
        GOOGLE_SANS_BOLD("next/google-sans-bold.ttf"),
        HARMONY("next/harmony.ttf"),
        LIRA("next/lira.ttf"),
        REGULAR("next/regular.otf"),
        REGULAR_MEDIUM("next/regular_medium.otf"),
        REGULAR_SEMI("next/regular_semi.otf"),
        REGULAR_BOLD("next/regular_bold.otf"),
        MINECRAFT_REGULAR("next/minecraft-regular.ttf"),
        MINECRAFT_BOLD("next/minecraft-bold.otf"),
        MINECRAFT_ITALIC("next/minecraft-italic.otf");

        private final String path;

        private Mode(String path) {
            this.path = path;
        }

        public String path() {
            return this.path;
        }
    }

    public static enum SizePreset {
        SMALL(8.0f),
        NORMAL(9.0f),
        LARGE(11.0f),
        CUSTOM(-1.0f);

        private final float pixels;

        private SizePreset(float pixels) {
            this.pixels = pixels;
        }

        public float pixels(float custom) {
            return this == CUSTOM ? custom : this.pixels;
        }
    }
}

