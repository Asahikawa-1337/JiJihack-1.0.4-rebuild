/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.client;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.lang.Translations;

public final class DescModule
extends Module {
    private static DescModule INSTANCE;
    public final Setting<Translations.Language> language = this.mode("Language", Translations.Language.ENGLISH);

    public DescModule() {
        super("Desc", "Shows descriptions for hovered ClickGui modules and settings.", Module.Category.CLIENT);
        INSTANCE = this;
    }

    public static Translations.Language descLanguage() {
        return INSTANCE == null ? Translations.Language.ENGLISH : DescModule.INSTANCE.language.getValue();
    }
}

