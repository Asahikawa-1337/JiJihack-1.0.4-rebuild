/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 */
package me.alpha432.oyvey.util.music;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.util.music.NeteaseArtist;
import me.alpha432.oyvey.util.music.NeteaseSong;
import me.alpha432.oyvey.util.music.NeteaseUser;

public final class NeteaseApiClient {
    private static final Gson GSON = new Gson();
    private static final String GD_API_BASE = "https://music-api.gdstudio.xyz/api.php";
    private static final String GD_DEFAULT_SOURCE = "netease";
    private static final String GD_ATTRIBUTION = "GD\u97f3\u4e50\u53f0(music.gdstudio.xyz)";
    private static final int DJ_SHOW_LIMIT = 10;
    private static final String PC_CLIENT_COOKIE = "os=pc; appver=2.9.7; osver=Microsoft-Windows-10-Professional-build-19044-64bit; channel=netease";
    private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10L)).build();
    private volatile Map<String, String> authCookies = new ConcurrentHashMap<String, String>();
    private final Map<String, String> gdPicCache = new ConcurrentHashMap<String, String>();
    private volatile String gdSource = "netease";
    private volatile int gdBitrate = 320;
    private volatile long cachedUserId = -1L;

    public void setGdSource(String source) {
        String normalized;
        if (source == null || source.isBlank()) {
            this.gdSource = GD_DEFAULT_SOURCE;
            return;
        }
        this.gdSource = switch (normalized = source.trim().toLowerCase()) {
            case GD_DEFAULT_SOURCE, "kuwo", "joox" -> normalized;
            default -> GD_DEFAULT_SOURCE;
        };
    }

    public String getGdSource() {
        return this.gdSource;
    }

    public void setGdBitrate(int bitrate) {
        this.gdBitrate = switch (bitrate) {
            case 128, 192, 320, 740, 999 -> bitrate;
            default -> 320;
        };
    }

    public int getGdBitrate() {
        return this.gdBitrate;
    }

    public void setAuthCookies(Map<String, String> cookies) {
        ConcurrentHashMap<String, String> next = new ConcurrentHashMap<String, String>();
        if (cookies != null) {
            next.putAll(cookies);
        }
        this.authCookies = next;
        this.cachedUserId = -1L;
    }

    public void clearAuthCookies() {
        this.authCookies = new ConcurrentHashMap<String, String>();
        this.cachedUserId = -1L;
    }

    public boolean isAuthenticated() {
        return this.authCookies.containsKey("MUSIC_U") || this.authCookies.containsKey("__csrf");
    }

    private String buildCookieString() {
        if (this.authCookies.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : this.authCookies.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }

    public List<NeteaseUser> searchUsers(String keywords, int limit, int offset) throws IOException, InterruptedException {
        int off;
        int lim;
        String q = URLEncoder.encode(keywords, StandardCharsets.UTF_8);
        URI uri = URI.create("https://music.163.com/api/search/get?type=1002&s=" + q + "&limit=" + (lim = Math.max(1, Math.min(limit, 30))) + "&offset=" + (off = Math.max(0, offset)));
        HttpRequest req = this.baseRequest(uri).GET().build();
        HttpResponse<String> resp = this.http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("user search http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        JsonObject result = root == null ? null : root.getAsJsonObject("result");
        JsonArray userprofiles = result == null ? null : result.getAsJsonArray("userprofiles");
        ArrayList<NeteaseUser> out = new ArrayList<NeteaseUser>();
        if (userprofiles == null) {
            return out;
        }
        for (JsonElement el : userprofiles) {
            String signature;
            if (!el.isJsonObject()) continue;
            JsonObject u = el.getAsJsonObject();
            long userId = u.has("userId") ? u.get("userId").getAsLong() : -1L;
            String nickname = u.has("nickname") ? u.get("nickname").getAsString() : "Unknown";
            String avatarUrl = u.has("avatarUrl") ? u.get("avatarUrl").getAsString() : null;
            String string = signature = u.has("signature") ? u.get("signature").getAsString() : "";
            if (userId <= 0L) continue;
            out.add(new NeteaseUser(userId, nickname, avatarUrl, signature));
        }
        return out;
    }

    public List<NeteaseSong> getUserLikedSongs(long userId, int limit) throws IOException, InterruptedException {
        long playlistId = this.likedPlaylistId(userId);
        if (playlistId <= 0L) {
            return new ArrayList<NeteaseSong>();
        }
        return this.getPlaylistSongs(playlistId, limit);
    }

    public List<NeteaseSong> getPlaylistSongs(long playlistId, int limit) throws IOException, InterruptedException {
        List<Long> songIds = this.playlistTrackIds(playlistId, Math.min(limit, 1000));
        if (songIds.isEmpty()) {
            return new ArrayList<NeteaseSong>();
        }
        return this.getSongDetails(songIds);
    }

    private long likedPlaylistId(long userId) throws IOException, InterruptedException {
        URI uri = URI.create("https://music.163.com/api/user/playlist?uid=" + userId + "&limit=1&offset=0");
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("user playlist http " + resp.statusCode());
        }
        JsonArray playlists = NeteaseApiClient.array((JsonObject)GSON.fromJson(resp.body(), JsonObject.class), "playlist");
        if (playlists == null || playlists.isEmpty() || !playlists.get(0).isJsonObject()) {
            return -1L;
        }
        JsonObject first = playlists.get(0).getAsJsonObject();
        return first.has("id") && !first.get("id").isJsonNull() ? first.get("id").getAsLong() : -1L;
    }

    private List<Long> playlistTrackIds(long playlistId, int limit) throws IOException, InterruptedException {
        if (playlistId <= 0L) {
            return new ArrayList<Long>();
        }
        int lim = Math.max(1, Math.min(limit, 10000));
        URI uri = URI.create("https://music.163.com/api/v3/playlist/detail?id=" + playlistId + "&n=" + lim);
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("playlist detail http " + resp.statusCode());
        }
        JsonArray trackIds = NeteaseApiClient.array(NeteaseApiClient.object((JsonObject)GSON.fromJson(resp.body(), JsonObject.class), "playlist"), "trackIds");
        ArrayList<Long> out = new ArrayList<Long>();
        if (trackIds == null) {
            return out;
        }
        int count = Math.min(trackIds.size(), lim);
        for (int i = 0; i < count; ++i) {
            JsonObject track;
            if (!trackIds.get(i).isJsonObject() || !(track = trackIds.get(i).getAsJsonObject()).has("id") || track.get("id").isJsonNull()) continue;
            out.add(track.get("id").getAsLong());
        }
        return out;
    }

    public long currentUserId() throws IOException, InterruptedException {
        long cached = this.cachedUserId;
        if (cached > 0L) {
            return cached;
        }
        URI uri = URI.create("https://music.163.com/api/nuser/account/get");
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("account http " + resp.statusCode());
        }
        JsonObject profile = NeteaseApiClient.object((JsonObject)GSON.fromJson(resp.body(), JsonObject.class), "profile");
        if (profile == null || !profile.has("userId") || profile.get("userId").isJsonNull()) {
            return -1L;
        }
        this.cachedUserId = profile.get("userId").getAsLong();
        return this.cachedUserId;
    }

    public Set<Long> likedTrackIds() throws IOException, InterruptedException {
        long userId = this.currentUserId();
        if (userId <= 0L) {
            return Set.of();
        }
        URI uri = URI.create("https://music.163.com/api/song/like/get?uid=" + userId);
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("likelist http " + resp.statusCode());
        }
        JsonArray ids = NeteaseApiClient.array((JsonObject)GSON.fromJson(resp.body(), JsonObject.class), "ids");
        HashSet<Long> out = new HashSet<Long>();
        if (ids != null) {
            for (JsonElement el : ids) {
                if (el == null || el.isJsonNull()) continue;
                try {
                    out.add(el.getAsLong());
                }
                catch (Throwable throwable) {}
            }
        }
        if (out.isEmpty()) {
            out.addAll(this.playlistTrackIds(this.likedPlaylistId(userId), 10000));
        }
        return out;
    }

    public boolean setLiked(long trackId, boolean liked) {
        try {
            URI uri = URI.create("https://music.163.com/api/radio/like?alg=itembased&trackId=" + trackId + "&like=" + liked + "&time=3");
            HttpResponse<String> resp = this.http.send(this.clientRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() != 200) {
                return false;
            }
            JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
            return root != null && root.has("code") && root.get("code").getAsInt() == 200;
        }
        catch (Throwable t) {
            System.err.println("[MusicPlayer] like failed: " + t.getMessage());
            return false;
        }
    }

    public List<NeteaseSong> getSongDetails(List<Long> songIds) throws IOException, InterruptedException {
        if (songIds == null || songIds.isEmpty()) {
            return new ArrayList<NeteaseSong>();
        }
        URI detailUri = URI.create("https://music.163.com/api/song/detail?ids=" + URLEncoder.encode(NeteaseApiClient.idsParam(songIds), StandardCharsets.UTF_8));
        HttpRequest detailReq = this.baseRequest(detailUri).GET().build();
        HttpResponse<String> detailResp = this.http.send(detailReq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (detailResp.statusCode() != 200) {
            throw new IOException("song detail http " + detailResp.statusCode());
        }
        JsonObject detailRoot = (JsonObject)GSON.fromJson(detailResp.body(), JsonObject.class);
        JsonArray songs = detailRoot == null ? null : detailRoot.getAsJsonArray("songs");
        return this.parseSongs(songs);
    }

    private List<NeteaseSong> parseSongs(JsonArray songs) {
        ArrayList<NeteaseSong> out = new ArrayList<NeteaseSong>();
        if (songs == null) {
            return out;
        }
        for (JsonElement el : songs) {
            
            
            if (!el.isJsonObject()) continue;
            JsonObject s = el.getAsJsonObject();
            long id = s.has("id") ? s.get("id").getAsLong() : -1L;
            String name = s.has("name") ? s.get("name").getAsString() : "Unknown";
            long duration = -1L;
            if (s.has("duration")) {
                duration = s.get("duration").getAsLong();
            } else if (s.has("dt")) {
                duration = s.get("dt").getAsLong();
            }
            StringBuilder artists = new StringBuilder();
            JsonArray arr = s.has("artists") ? s.getAsJsonArray("artists") : (s.has("ar") ? s.getAsJsonArray("ar") : null);
            if (arr != null) {
                for (JsonElement ael : arr) {
                    String an;
                    if (!ael.isJsonObject() || (an = ael.getAsJsonObject().has("name") ? ael.getAsJsonObject().get("name").getAsString() : "").isBlank()) continue;
                    if (!artists.isEmpty()) {
                        artists.append(" / ");
                    }
                    artists.append(an);
                }
            }
            String picUrl = null;
            JsonObject alb = s.has("album") && s.get("album").isJsonObject() ? s.getAsJsonObject("album") : (s.has("al") && s.get("al").isJsonObject() ? s.getAsJsonObject("al") : null);
            if (alb != null && alb.has("picUrl") && !alb.get("picUrl").isJsonNull()) {
                picUrl = alb.get("picUrl").getAsString();
            }
            String picId = NeteaseApiClient.firstIdString(alb, "picId", "picId_str", "pic_str", "pic");
            if (id <= 0L) continue;
            out.add(new NeteaseSong(id, name, artists.toString(), picUrl, duration, GD_DEFAULT_SOURCE, picId, String.valueOf(id)));
        }
        return out;
    }

    public List<NeteaseSong> search(String keywords, int limit, int offset) throws IOException, InterruptedException {
        JsonArray songs;
        String q = URLEncoder.encode(keywords, StandardCharsets.UTF_8);
        int lim = Math.max(1, Math.min(limit, 50));
        int off = Math.max(0, offset);
        int page = Math.max(1, off / lim + 1);
        URI gdUri = URI.create("https://music-api.gdstudio.xyz/api.php?types=search&source=" + URLEncoder.encode(this.gdSource, StandardCharsets.UTF_8) + "&name=" + q + "&count=" + lim + "&pages=" + page);
        try {
            HttpResponse<String> gdResp = this.http.send(this.gdRequest(gdUri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (gdResp.statusCode() == 200) {
                List<NeteaseSong> gdSongs = this.parseGdSearch(gdResp.body());
                if (!gdSongs.isEmpty()) {
                    return gdSongs;
                }
            } else {
                System.err.println("[MusicPlayer] GD search http " + gdResp.statusCode() + ", fallback to netease api");
            }
        }
        catch (Throwable t) {
            System.err.println("[MusicPlayer] GD search failed, fallback to netease api: " + t.getMessage());
        }
        URI uri = URI.create("https://music.163.com/api/search/get?type=1&s=" + q + "&limit=" + lim + "&offset=" + off);
        HttpRequest req = this.baseRequest(uri).GET().build();
        HttpResponse<String> resp = this.http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("search http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        JsonObject result = root == null ? null : root.getAsJsonObject("result");
        JsonArray jsonArray = songs = result == null ? null : result.getAsJsonArray("songs");
        if (songs == null || songs.isEmpty()) {
            return new ArrayList<NeteaseSong>();
        }
        ArrayList<Long> songIds = new ArrayList<Long>();
        for (JsonElement el : songs) {
            JsonObject s;
            if (!el.isJsonObject() || !(s = el.getAsJsonObject()).has("id")) continue;
            songIds.add(s.get("id").getAsLong());
        }
        return this.getSongDetails(songIds);
    }

    private List<NeteaseSong> parseGdSearch(String json) {
        ArrayList<NeteaseSong> out = new ArrayList<NeteaseSong>();
        JsonArray songs = NeteaseApiClient.gdSearchArray(json);
        if (songs == null) {
            return out;
        }
        for (JsonElement el : songs) {
            String name;
            JsonObject s;
            String idRaw;
            if (!el.isJsonObject() || (idRaw = NeteaseApiClient.getString(s = el.getAsJsonObject(), "id")).isBlank()) continue;
            long id = NeteaseApiClient.parseLongSafe(idRaw);
            if (id <= 0L) {
                id = NeteaseApiClient.stableSyntheticId(NeteaseApiClient.sourceKey(NeteaseApiClient.getString(s, "source"), idRaw));
            }
            if ((name = NeteaseApiClient.getString(s, "name")).isBlank()) {
                name = "Unknown";
            }
            String artists = NeteaseApiClient.joinStringArray(s.has("artist") && s.get("artist").isJsonArray() ? s.getAsJsonArray("artist") : null);
            String source = NeteaseApiClient.getString(s, "source");
            if (source.isBlank()) {
                source = this.gdSource;
            }
            String picId = NeteaseApiClient.getString(s, "pic_id");
            String lyricId = NeteaseApiClient.getString(s, "lyric_id");
            if (lyricId.isBlank()) {
                lyricId = idRaw;
            }
            out.add(new NeteaseSong(id, idRaw, name, artists, null, 0L, source, picId, lyricId));
        }
        return out;
    }

    private static JsonArray gdSearchArray(String json) {
        JsonElement value;
        JsonElement root;
        try {
            root = JsonParser.parseString((String)json);
        }
        catch (Throwable ignored) {
            return null;
        }
        if (root == null || root.isJsonNull()) {
            return null;
        }
        if (root.isJsonArray()) {
            return root.getAsJsonArray();
        }
        if (root.isJsonObject() && (value = root.getAsJsonObject().get("value")) != null && value.isJsonArray()) {
            return value.getAsJsonArray();
        }
        return null;
    }

    public List<NeteaseArtist> searchArtists(String keywords, int limit, int offset) throws IOException, InterruptedException {
        int off;
        int lim;
        String q = URLEncoder.encode(keywords, StandardCharsets.UTF_8);
        URI uri = URI.create("https://music.163.com/api/search/get?type=100&s=" + q + "&limit=" + (lim = Math.max(1, Math.min(limit, 50))) + "&offset=" + (off = Math.max(0, offset)));
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("artist search http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        JsonObject result = root == null ? null : root.getAsJsonObject("result");
        JsonArray artists = result == null ? null : result.getAsJsonArray("artists");
        ArrayList<NeteaseArtist> out = new ArrayList<NeteaseArtist>();
        if (artists == null) {
            return out;
        }
        for (JsonElement el : artists) {
            String picUrl;
            if (!el.isJsonObject()) continue;
            JsonObject a = el.getAsJsonObject();
            long id = a.has("id") ? a.get("id").getAsLong() : -1L;
            String name = a.has("name") ? a.get("name").getAsString() : "Unknown";
            String string = picUrl = a.has("picUrl") && !a.get("picUrl").isJsonNull() ? a.get("picUrl").getAsString() : null;
            if (id <= 0L) continue;
            out.add(new NeteaseArtist(id, name, picUrl));
        }
        return out;
    }

    public List<NeteaseSong> artistTopSongs(long artistId, int limit) throws IOException, InterruptedException {
        int lim = Math.max(1, Math.min(limit, 100));
        URI uri = URI.create("https://music.163.com/api/artist/top/song?id=" + artistId + "&limit=" + lim);
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("artist songs http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        JsonArray songs = root == null ? null : root.getAsJsonArray("songs");
        return this.parseSongs(songs);
    }

    public List<NeteaseSong> dailyRecommendSongs() throws IOException, InterruptedException {
        URI uri = URI.create("https://music.163.com/api/v3/discovery/recommend/songs");
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("daily songs http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        JsonObject data = NeteaseApiClient.object(root, "data");
        return this.parseSongs(NeteaseApiClient.array(data, "dailySongs"));
    }

    public List<NeteaseSong> personalFm() throws IOException, InterruptedException {
        URI uri = URI.create("https://music.163.com/api/v1/radio/get");
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("personal fm http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        return this.parseSongs(NeteaseApiClient.array(root, "data"));
    }

    public List<NeteaseSong> djRadioPrograms(long radioId, int limit) throws IOException, InterruptedException {
        int lim = Math.max(1, Math.min(limit, 100));
        URI uri = URI.create("https://music.163.com/api/dj/program/byradio?radioId=" + radioId + "&limit=" + lim);
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("dj programs http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        JsonArray programs = NeteaseApiClient.array(root, "programs");
        JsonArray songs = new JsonArray();
        if (programs != null) {
            for (JsonElement el : programs) {
                JsonObject main;
                if (!el.isJsonObject() || (main = NeteaseApiClient.object(el.getAsJsonObject(), "mainSong")) == null) continue;
                songs.add((JsonElement)main);
            }
        }
        return this.parseSongs(songs);
    }

    public List<NeteaseSong> subscribedDjPrograms(int limit) throws IOException, InterruptedException {
        int lim = Math.max(1, Math.min(limit, 200));
        URI uri = URI.create("https://music.163.com/api/djradio/get/subed?limit=10");
        HttpResponse<String> resp = this.http.send(this.baseRequest(uri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("subscribed dj http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        JsonArray radios = NeteaseApiClient.array(root, "djRadios");
        ArrayList<NeteaseSong> out = new ArrayList<NeteaseSong>();
        if (radios == null || radios.isEmpty()) {
            return out;
        }
        int perShow = Math.max(1, (lim + radios.size() - 1) / radios.size());
        for (JsonElement el : radios) {
            JsonObject radio;
            if (out.size() >= lim) break;
            if (!el.isJsonObject() || !(radio = el.getAsJsonObject()).has("id") || radio.get("id").isJsonNull()) continue;
            out.addAll(this.djRadioPrograms(radio.get("id").getAsLong(), Math.min(perShow, lim - out.size())));
        }
        return out;
    }

    public String lyric(long songId) throws IOException, InterruptedException {
        return this.lyric(new NeteaseSong(songId, "", "", null, 0L));
    }

    public String lyric(NeteaseSong song) throws IOException, InterruptedException {
        JsonObject lrc;
        String lyricId;
        long songId = song == null ? -1L : song.id();
        String source = this.sourceOrDefault(song == null ? "" : song.source());
        String string = lyricId = song == null ? "" : song.lyricId();
        if (lyricId == null || lyricId.isBlank()) {
            String string2 = lyricId = song == null ? "" : song.rawId();
        }
        if (lyricId == null || lyricId.isBlank()) {
            lyricId = String.valueOf(songId);
        }
        try {
            URI gdUri = URI.create("https://music-api.gdstudio.xyz/api.php?types=lyric&source=" + URLEncoder.encode(source, StandardCharsets.UTF_8) + "&id=" + URLEncoder.encode(lyricId, StandardCharsets.UTF_8));
            HttpResponse<String> gdResp = this.http.send(this.gdRequest(gdUri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (gdResp.statusCode() == 200) {
                String tlyric;
                JsonObject root = (JsonObject)GSON.fromJson(gdResp.body(), JsonObject.class);
                String lyric = root == null ? "" : NeteaseApiClient.getString(root, "lyric");
                String string3 = tlyric = root == null ? "" : NeteaseApiClient.getString(root, "tlyric");
                if (!lyric.isBlank()) {
                    if (!tlyric.isBlank()) {
                        return lyric + "\n" + tlyric;
                    }
                    return lyric;
                }
            }
        }
        catch (Throwable t) {
            System.err.println("[MusicPlayer] GD lyric failed, fallback to netease api: " + t.getMessage());
        }
        URI uri = URI.create("https://music.163.com/api/song/lyric?id=" + songId + "&lv=1&kv=1&tv=-1");
        HttpRequest req = this.baseRequest(uri).GET().build();
        HttpResponse<String> resp = this.http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 200) {
            throw new IOException("lyric http " + resp.statusCode());
        }
        JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
        if (root == null) {
            return "";
        }
        JsonObject jsonObject = lrc = root.has("lrc") && root.get("lrc").isJsonObject() ? root.getAsJsonObject("lrc") : null;
        if (lrc == null || !lrc.has("lyric")) {
            return "";
        }
        return lrc.get("lyric").getAsString();
    }

    public URI streamUrl(long songId) throws IOException, InterruptedException {
        return this.streamUrl(new NeteaseSong(songId, "", "", null, 0L));
    }

    public URI streamUrl(NeteaseSong song) throws IOException, InterruptedException {
        String trackId;
        long songId = song == null ? -1L : song.id();
        String source = this.sourceOrDefault(song == null ? "" : song.source());
        String string = trackId = song == null ? "" : song.rawId();
        if (trackId == null || trackId.isBlank()) {
            trackId = String.valueOf(songId);
        }
        try {
            URI gdUri = URI.create("https://music-api.gdstudio.xyz/api.php?types=url&source=" + URLEncoder.encode(source, StandardCharsets.UTF_8) + "&id=" + URLEncoder.encode(trackId, StandardCharsets.UTF_8) + "&br=" + this.gdBitrate);
            HttpResponse<String> gdResp = this.http.send(this.gdRequest(gdUri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (gdResp.statusCode() == 200) {
                String url;
                JsonObject root = (JsonObject)GSON.fromJson(gdResp.body(), JsonObject.class);
                String string2 = url = root == null ? "" : NeteaseApiClient.getString(root, "url");
                if (!url.isBlank()) {
                    return URI.create(url);
                }
                throw new IOException("GD returned empty url (GD\u97f3\u4e50\u53f0(music.gdstudio.xyz))");
            }
        }
        catch (Throwable t) {
            System.err.println("[MusicPlayer] GD url failed, fallback to netease api: " + t.getMessage());
        }
        if (this.isAuthenticated()) {
            try {
                String body = "ids=[" + songId + "]&level=exhigh&encodeType=mp3&csrf_token=";
                String csrf = this.authCookies.getOrDefault("__csrf", "");
                body = body + csrf;
                URI uri = URI.create("https://music.163.com/api/song/enhance/player/url/v1");
                HttpRequest req = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10L)).header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36").header("Referer", "https://music.163.com/").header("Content-Type", "application/x-www-form-urlencoded").header("Cookie", this.buildCookieString()).POST(HttpRequest.BodyPublishers.ofString(body)).build();
                HttpResponse<String> resp = this.http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (resp.statusCode() == 200) {
                    String url;
                    JsonObject item;
                    JsonArray data;
                    JsonObject root = (JsonObject)GSON.fromJson(resp.body(), JsonObject.class);
                    JsonArray jsonArray = data = root == null ? null : root.getAsJsonArray("data");
                    if (data != null && !data.isEmpty() && (item = data.get(0).getAsJsonObject()).has("url") && !item.get("url").isJsonNull() && (url = item.get("url").getAsString()) != null && !url.isBlank()) {
                        return URI.create(url);
                    }
                }
            }
            catch (Throwable t) {
                System.err.println("[NeteaseApi] VIP url fetch failed, fallback: " + t.getMessage());
            }
        }
        return URI.create("https://music.163.com/song/media/outer/url?id=" + songId + ".mp3");
    }

    public String resolvePicUrl(NeteaseSong song) {
        String key;
        String cached;
        if (song == null) {
            return null;
        }
        if (song.picUrl() != null && !song.picUrl().isBlank()) {
            return song.picUrl();
        }
        String picId = song.picId();
        if (picId == null || picId.isBlank()) {
            return null;
        }
        String source = song.source();
        if (source == null || source.isBlank()) {
            source = GD_DEFAULT_SOURCE;
        }
        if ((cached = this.gdPicCache.get(key = source + ":" + picId)) != null) {
            return cached.isBlank() ? null : cached;
        }
        try {
            URI gdUri = URI.create("https://music-api.gdstudio.xyz/api.php?types=pic&source=" + URLEncoder.encode(source, StandardCharsets.UTF_8) + "&id=" + URLEncoder.encode(picId, StandardCharsets.UTF_8) + "&size=300");
            HttpResponse<String> gdResp = this.http.send(this.gdRequest(gdUri).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (gdResp.statusCode() == 200) {
                JsonObject root = (JsonObject)GSON.fromJson(gdResp.body(), JsonObject.class);
                String url = root == null ? "" : NeteaseApiClient.getString(root, "url");
                this.gdPicCache.put(key, url == null ? "" : url);
                return url == null || url.isBlank() ? null : url;
            }
        }
        catch (Throwable t) {
            System.err.println("[MusicPlayer] GD pic failed: " + t.getMessage());
        }
        this.gdPicCache.put(key, "");
        return null;
    }

    private HttpRequest.Builder baseRequest(URI uri) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15L)).header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36").header("Referer", "https://music.163.com/");
        String cookies = this.buildCookieString();
        if (!cookies.isEmpty()) {
            builder.header("Cookie", cookies);
        }
        return builder;
    }

    private HttpRequest.Builder clientRequest(URI uri) {
        String cookies = this.buildCookieString();
        return HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15L)).header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36").header("Referer", "https://music.163.com/").header("Cookie", (String)(cookies.isEmpty() ? PC_CLIENT_COOKIE : cookies + "; os=pc; appver=2.9.7; osver=Microsoft-Windows-10-Professional-build-19044-64bit; channel=netease"));
    }

    private HttpRequest.Builder gdRequest(URI uri) {
        return HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15L)).header("User-Agent", "OyVey/1.0 (GD-Music-Platform; music.gdstudio.xyz)").header("Referer", "https://music.gdstudio.org/");
    }

    private static String idsParam(List<Long> ids) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < ids.size(); ++i) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(ids.get(i));
        }
        return sb.append("]").toString();
    }

    private static JsonObject object(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || !obj.get(key).isJsonObject()) {
            return null;
        }
        return obj.getAsJsonObject(key);
    }

    private static JsonArray array(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || !obj.get(key).isJsonArray()) {
            return null;
        }
        return obj.getAsJsonArray(key);
    }

    private static String getString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return "";
        }
        try {
            return obj.get(key).getAsString();
        }
        catch (Throwable ignored) {
            return "";
        }
    }

    private static String firstIdString(JsonObject obj, String ... keys) {
        if (obj == null) {
            return "";
        }
        for (String key : keys) {
            String value;
            if (!obj.has(key) || obj.get(key).isJsonNull() || !obj.get(key).isJsonPrimitive()) continue;
            JsonPrimitive prim = obj.getAsJsonPrimitive(key);
            try {
                value = prim.isNumber() ? prim.getAsBigDecimal().toBigInteger().toString() : prim.getAsString().trim();
            }
            catch (Throwable ignored) {
                continue;
            }
            if (value.isBlank() || value.equals("0")) continue;
            return value;
        }
        return "";
    }

    private static long parseLongSafe(String raw) {
        if (raw == null || raw.isBlank()) {
            return -1L;
        }
        try {
            return Long.parseLong(raw.trim());
        }
        catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    private static String joinStringArray(JsonArray arr) {
        if (arr == null || arr.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (JsonElement el : arr) {
            String s;
            if (el == null || el.isJsonNull()) continue;
            try {
                s = el.getAsString();
            }
            catch (Throwable ignored) {
                continue;
            }
            if (s == null || s.isBlank()) continue;
            if (!sb.isEmpty()) {
                sb.append(" / ");
            }
            sb.append(s);
        }
        return sb.toString();
    }

    private String sourceOrDefault(String source) {
        if (source == null || source.isBlank()) {
            return this.gdSource == null || this.gdSource.isBlank() ? GD_DEFAULT_SOURCE : this.gdSource;
        }
        return source.trim().toLowerCase();
    }

    private static String sourceKey(String source, String id) {
        String s = source == null || source.isBlank() ? GD_DEFAULT_SOURCE : source.trim().toLowerCase();
        String i = id == null ? "" : id.trim();
        return s + ":" + i;
    }

    private static long stableSyntheticId(String key) {
        long h = 1125899906842597L;
        for (int i = 0; i < key.length(); ++i) {
            h = 31L * h + (long)key.charAt(i);
        }
        return h == Long.MIN_VALUE ? Long.MAX_VALUE : Math.abs(h);
    }
}

