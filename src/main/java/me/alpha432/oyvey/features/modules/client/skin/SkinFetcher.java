/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.features.modules.client.skin;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.features.modules.client.skin.SkinCacheEntry;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class SkinFetcher {
    private static final String USER_AGENT = "Onyx/1.0";
    private static final Map<String, SkinCacheEntry> CACHE = new ConcurrentHashMap<String, SkinCacheEntry>();

    private SkinFetcher() {
    }

    public static SkinCacheEntry fetchSkin(String playerName) {
        String key = SkinFetcher.cacheKey(playerName);
        SkinCacheEntry cached = SkinFetcher.getCached(playerName);
        if (cached != null) {
            return cached;
        }
        try {
            String uuid = SkinFetcher.fetchUUID(playerName);
            if (uuid == null) {
                return null;
            }
            SkinInfo skinInfo = SkinFetcher.fetchSkinInfo(uuid);
            if (skinInfo == null) {
                return null;
            }
            class_1011 image = SkinFetcher.downloadSkin(skinInfo);
            if (image == null) {
                return null;
            }
            class_2960 id = class_2960.method_60655((String)"lalahack", (String)("skin/custom_" + SkinFetcher.sanitizePath(key)));
            SkinCacheEntry entry = new SkinCacheEntry(id, skinInfo.slim(), playerName, System.currentTimeMillis());
            CACHE.put(key, entry);
            class_310 minecraft = class_310.method_1551();
            minecraft.execute(() -> SkinFetcher.registerTexture(minecraft, key, entry, image));
            return entry;
        }
        catch (Exception ignored) {
            return null;
        }
    }

    public static SkinCacheEntry getCached(String playerName) {
        String key = SkinFetcher.cacheKey(playerName);
        SkinCacheEntry entry = CACHE.get(key);
        if (entry != null && !entry.isExpired()) {
            return entry;
        }
        if (entry != null) {
            CACHE.remove(key, entry);
        }
        return null;
    }

    public static void clearCache(String playerName) {
        CACHE.remove(SkinFetcher.cacheKey(playerName));
    }

    private static void registerTexture(class_310 minecraft, String key, SkinCacheEntry entry, class_1011 image) {
        class_1043 texture = null;
        try {
            texture = new class_1043(() -> entry.identifier().toString(), image);
            minecraft.method_1531().method_4616(entry.identifier(), (class_1044)texture);
            entry.markRegistered();
        }
        catch (Throwable ignored) {
            if (texture != null) {
                texture.close();
            } else {
                image.close();
            }
            CACHE.remove(key, entry);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String fetchUUID(String playerName) throws Exception {
        String encodedName = URLEncoder.encode(playerName, StandardCharsets.UTF_8).replace("+", "%20");
        URL url = URI.create("https://api.mojang.com/users/profiles/minecraft/" + encodedName).toURL();
        HttpURLConnection connection = SkinFetcher.openConnection(url, 5000);
        try {
            if (connection.getResponseCode() != 200) {
                String string = null;
                return string;
            }
            JsonObject object = SkinFetcher.readJson(connection);
            String string = object.has("id") ? object.get("id").getAsString() : null;
            return string;
        }
        finally {
            connection.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static SkinInfo fetchSkinInfo(String uuid) throws Exception {
        URL url = URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.replace("-", "")).toURL();
        HttpURLConnection connection = SkinFetcher.openConnection(url, 5000);
        try {
            JsonArray properties;
            if (connection.getResponseCode() != 200) {
                SkinInfo skinInfo = null;
                return skinInfo;
            }
            JsonObject root = SkinFetcher.readJson(connection);
            JsonArray jsonArray = properties = root.has("properties") && root.get("properties").isJsonArray() ? root.getAsJsonArray("properties") : null;
            if (properties == null) {
                SkinInfo skinInfo = null;
                return skinInfo;
            }
            String encoded = null;
            for (int index = 0; index < properties.size(); ++index) {
                JsonObject property = properties.get(index).getAsJsonObject();
                if (!"textures".equals(property.has("name") ? property.get("name").getAsString() : "")) continue;
                encoded = property.has("value") ? property.get("value").getAsString() : null;
                break;
            }
            if (encoded == null) {
                SkinInfo index = null;
                return index;
            }
            JsonObject textureJson = JsonParser.parseString((String)new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject textures = textureJson.getAsJsonObject("textures");
            if (textures == null) {
                SkinInfo skinInfo = null;
                return skinInfo;
            }
            JsonObject skin = textures.getAsJsonObject("SKIN");
            if (skin == null || !skin.has("url")) {
                SkinInfo skinInfo = null;
                return skinInfo;
            }
            JsonObject metadata = skin.getAsJsonObject("metadata");
            boolean slim = metadata != null && metadata.has("model") && "slim".equals(metadata.get("model").getAsString());
            SkinInfo skinInfo = new SkinInfo(skin.get("url").getAsString(), slim);
            return skinInfo;
        }
        finally {
            connection.disconnect();
        }
    }

    private static class_1011 downloadSkin(SkinInfo info) throws Exception {
        HttpURLConnection connection = SkinFetcher.openConnection(URI.create(info.url()).toURL(), 10000);
        try {
            class_1011 class_10112;
            block11: {
                if (connection.getResponseCode() != 200) {
                    class_1011 class_10113 = null;
                    return class_10113;
                }
                InputStream input = connection.getInputStream();
                try {
                    class_10112 = class_1011.method_4309((InputStream)input);
                    if (input == null) break block11;
                }
                catch (Throwable throwable) {
                    if (input != null) {
                        try {
                            input.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                input.close();
            }
            return class_10112;
        }
        finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection openConnection(URL url, int readTimeout) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(readTimeout);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        return connection;
    }

    private static JsonObject readJson(HttpURLConnection connection) throws Exception {
        try (InputStream input = connection.getInputStream();){
            JsonObject jsonObject = JsonParser.parseString((String)new String(input.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
            return jsonObject;
        }
    }

    private static String cacheKey(String playerName) {
        return playerName.toLowerCase(Locale.ROOT);
    }

    private static String sanitizePath(String value) {
        return value.replaceAll("[^a-z0-9/._-]", "_");
    }

    private record SkinInfo(String url, boolean slim) {
    }
}

