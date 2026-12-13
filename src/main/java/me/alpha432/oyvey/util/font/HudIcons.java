/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.font;

public final class HudIcons {
    public static final String FLASH = HudIcons.of(58343);
    public static final String WHATSHOT = HudIcons.of(59406);
    public static final String FLARE = HudIcons.of(58340);
    public static final String GRAPHIC_EQ = HudIcons.of(57781);
    public static final String SPEED = HudIcons.of(59876);
    public static final String STARS = HudIcons.of(59602);
    public static final String SECURITY = HudIcons.of(58154);
    public static final String ALL_INCLUSIVE = HudIcons.of(59998);
    public static final String TUNE = HudIcons.of(58409);
    public static final String WIFI_OFF = HudIcons.of(58952);
    public static final String PERSON = HudIcons.of(59389);
    public static final String STAR = HudIcons.of(59448);
    public static final String CHECK = HudIcons.of(59500);
    public static final String CLOSE = HudIcons.of(58829);

    private HudIcons() {
    }

    private static String of(int codePoint) {
        return new String(Character.toChars(codePoint));
    }
}

