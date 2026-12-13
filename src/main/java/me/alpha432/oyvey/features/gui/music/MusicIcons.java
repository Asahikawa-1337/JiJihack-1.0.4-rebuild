/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.gui.music;

public final class MusicIcons {
    public static final String PLAY = MusicIcons.of(57399);
    public static final String PAUSE = MusicIcons.of(57396);
    public static final String PREVIOUS = MusicIcons.of(57413);
    public static final String NEXT = MusicIcons.of(57412);
    public static final String SHUFFLE = MusicIcons.of(57411);
    public static final String REPEAT = MusicIcons.of(57408);
    public static final String REPEAT_ONE = MusicIcons.of(57409);
    public static final String VOLUME_UP = MusicIcons.of(57424);
    public static final String VOLUME_OFF = MusicIcons.of(57423);
    public static final String SEARCH = MusicIcons.of(59574);
    public static final String CLOSE = MusicIcons.of(58829);
    public static final String FAVOURITE = MusicIcons.of(59517);
    public static final String EXPLORE = MusicIcons.of(59514);
    public static final String TODAY = MusicIcons.of(59615);
    public static final String BROADCAST = MusicIcons.of(58654);
    public static final String PODCASTS = MusicIcons.of(61512);
    public static final String PERSON = MusicIcons.of(59389);
    public static final String LOGIN = MusicIcons.of(60023);
    public static final String LOGOUT = MusicIcons.of(59834);
    public static final String MUSIC_NOTE = MusicIcons.of(58373);
    public static final String LYRICS = MusicIcons.of(60427);
    public static final String REFRESH = MusicIcons.of(58837);

    private MusicIcons() {
    }

    private static String of(int codePoint) {
        return new String(Character.toChars(codePoint));
    }
}

