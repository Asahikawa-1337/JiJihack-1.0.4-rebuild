/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class ChatModule
extends Module {
    public static ChatModule INSTANCE;
    public final Setting<Boolean> antiScroll = this.bool("AntiScroll", true);
    public final Setting<Boolean> timeStamps = this.bool("TimeStamps", true);
    public final Setting<Boolean> animation = this.bool("Animation", true);
    public final Setting<Boolean> prefix = this.bool("Prefix", true);
    public final Setting<PrefixMode> prefixMode = this.mode("PrefixMode", PrefixMode.GREEN);
    public final Setting<Boolean> suffix = this.bool("Suffix", false);
    public final Setting<SuffixMode> suffixMode = this.mode("SuffixMode", SuffixMode.LALAH4CK);
    public static String LALAHACK_PREFIX;
    public static String LALAHACK_SUFFIX;

    public ChatModule() {
        super("Chat", "JiJihack chat improvements", Module.Category.MISC);
        INSTANCE = this;
        this.prefixMode.setVisibility(v -> this.prefix.getValue());
        this.suffixMode.setVisibility(v -> this.suffix.getValue());
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        LALAHACK_PREFIX = this.prefix.getValue() != false ? this.prefixMode.getValue().getText() : "";
        LALAHACK_SUFFIX = this.suffix.getValue() != false ? this.suffixMode.getValue().getText() : "";
    }

    public static String getPrefix() {
        if (INSTANCE == null || !INSTANCE.isEnabled() || !ChatModule.INSTANCE.prefix.getValue().booleanValue()) {
            return "";
        }
        return ChatModule.INSTANCE.prefixMode.getValue().getText();
    }

    public static String getSuffix() {
        if (INSTANCE == null || !INSTANCE.isEnabled() || !ChatModule.INSTANCE.suffix.getValue().booleanValue()) {
            return "";
        }
        return ChatModule.INSTANCE.suffixMode.getValue().getText();
    }

    static {
        LALAHACK_PREFIX = "";
        LALAHACK_SUFFIX = SuffixMode.LALAH4CK.getText();
    }

    public static enum PrefixMode {
        RED("!"),
        GREEN(">");

        private final String text;

        private PrefixMode(String text) {
            this.text = text;
        }

        public String getText() {
            return this.text;
        }
    }

    public static enum SuffixMode {
        LALAH4CK(" \u23d0 \u029f\u1d00\u029f\u1d00\u029c4\u1d04\u1d0b"),
        LALAHACK(" \u23d0 \u029f\u1d00\u029f\u1d00\u029c\u1d00\u1d04\u1d0b"),
        OYVEY(" \u23d0 \u1d0f\u028f\u1d20\u1d07\u028f"),
        CURRENCY(" \u23d0 \u2c60a\u2c60a\u2c474\u20b5\u20ad"),
        GOTHIC(" \u23d0 \ud835\udd77\ud835\udd86\ud835\udd77\ud835\udd86\ud835\udd73\ud835\udd86\ud835\udd88\ud835\udd90"),
        CURSIVE(" \u23d0 \u2112\uab7f\u2112\uab7f\u210b\uab7f\u263e\uabb6");

        private final String text;

        private SuffixMode(String text) {
            this.text = text;
        }

        public String getText() {
            return this.text;
        }
    }
}

