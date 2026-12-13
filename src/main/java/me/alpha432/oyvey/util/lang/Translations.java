/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParser
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.util.lang;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class Translations {
    private static final Map<Language, Map<String, String>> TABLES = new HashMap<Language, Map<String, String>>();
    private static volatile boolean loaded;

    private Translations() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        Map<Language, Map<String, String>> map = TABLES;
        synchronized (map) {
            if (loaded) {
                return;
            }
            class_310 minecraft = class_310.method_1551();
            if (minecraft == null || minecraft.method_1478() == null) {
                return;
            }
            TABLES.put(Language.CHINESE, Translations.load("zh_cn"));
            TABLES.put(Language.ENGLISH, Translations.load("en_us"));
            loaded = true;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void reload() {
        Map<Language, Map<String, String>> map = TABLES;
        synchronized (map) {
            TABLES.clear();
            loaded = false;
        }
        Translations.ensureLoaded();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static Map<String, String> load(String code) {
        boolean encrypted;
        HashMap<String, String> table = new HashMap<String, String>();
        class_310 minecraft = class_310.method_1551();
        if (minecraft == null) return table;
        if (minecraft.method_1478() == null) {
            return table;
        }
        byte[] bytes = Translations.readResource(minecraft, "lang/" + code + ".dat");
        boolean bl = encrypted = bytes != null;
        if (!encrypted) {
            bytes = Translations.readResource(minecraft, "lang/" + code + ".json");
        }
        if (bytes == null) {
            return table;
        }
        byte[] plaintext = encrypted ? Translations.decryptLang(bytes) : bytes;
        try (InputStreamReader reader = new InputStreamReader((InputStream)new ByteArrayInputStream(plaintext), StandardCharsets.UTF_8);){
            JsonElement root = JsonParser.parseReader((Reader)reader);
            if (!root.isJsonObject()) {
                HashMap<String, String> hashMap = table;
                return hashMap;
            }
            Iterator iterator = root.getAsJsonObject().entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry entry = (Map.Entry)iterator.next();
                JsonElement value = (JsonElement)entry.getValue();
                if (!value.isJsonPrimitive()) continue;
                table.put((String)entry.getKey(), value.getAsString());
            }
            return table;
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return table;
    }

    private static byte[] readResource(class_310 minecraft, String path) {
        class_2960 id = class_2960.method_60655("lalahack", path);
        try (InputStream stream = minecraft.method_1478().open(id)) {
            return stream.readAllBytes();
        } catch (Throwable ignored) {
            return null;
        }
    }
    private static byte[] decryptLang(byte[] data) {
        long k0 = -1985678460233510884L;
        long k1 = -462824951903407251L;
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; ++i) {
            long state = k0 ^ (long)i * -7046029254386353131L;
            state ^= state >>> 33;
            state *= -49064778989728563L;
            state ^= state >>> 33;
            out[i] = (byte)((long)data[i] ^ state >>> 56 ^ k1 >>> (i & 7) * 8);
            if ((i & 3) != 3) continue;
            k0 ^= k1;
            k1 = Long.rotateLeft(k1, 13) ^ 0x2545F4914F6CDD1DL;
        }
        int n = out.length - 1;
        for (int i = 0; i < (n + 1) / 2; ++i) {
            byte t = out[i];
            out[i] = out[n - i];
            out[n - i] = t;
        }
        return out;
    }

    private static String lookup(Language language, String key) {
        Translations.ensureLoaded();
        Map<String, String> table = TABLES.getOrDefault((Object)language, Collections.emptyMap());
        String value = (String)table.get(key);
        if (value == null && language == Language.CHINESE && key.startsWith("setting.") && key.endsWith(".name")) {
            String suffix = key.substring("setting.".length());
            int moduleEnd = suffix.indexOf(46);
            int nameEnd = suffix.lastIndexOf(".name");
            if (moduleEnd >= 0 && nameEnd > moduleEnd) {
                String settingName = suffix.substring(moduleEnd + 1, nameEnd);
                String marker = "." + settingName + ".name";
                for (Map.Entry entry : table.entrySet()) {
                    if (!((String)entry.getKey()).startsWith("setting.") || !((String)entry.getKey()).endsWith(marker)) continue;
                    value = (String)entry.getValue();
                    break;
                }
                if (value == null) {
                    value = Translations.settingNameFromWords(table, settingName);
                }
            }
        }
        return value == null || value.isEmpty() ? null : value;
    }

    private static String settingNameFromWords(Map<String, String> table, String settingName) {
        String spaced = settingName.replaceAll("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", " ");
        String[] words = spaced.replace('-', ' ').split("[^A-Za-z0-9]+");
        StringBuilder translated = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            String part = table.get("setting._words." + word + ".name");
            if (part == null) {
                return null;
            }
            translated.append(part);
        }
        return translated.isEmpty() ? null : translated.toString();
    }

    public static String resolve(Language language, String key, String fallback) {
        if (language == null || language == Language.ENGLISH) {
            String english = Translations.lookup(Language.ENGLISH, key);
            return english == null ? fallback : english;
        }
        String translated = Translations.lookup(language, key);
        return translated == null ? fallback : translated;
    }

    public static String moduleNameKey(String module) {
        return "module." + module + ".name";
    }

    public static String moduleDescKey(String module) {
        return "module." + module + ".desc";
    }

    public static String settingNameKey(String module, String setting) {
        return "setting." + module + "." + setting + ".name";
    }

    public static String settingDescKey(String module, String setting) {
        return "setting." + module + "." + setting + ".desc";
    }

    public static enum Language {
        ENGLISH,
        CHINESE;

    }
}

