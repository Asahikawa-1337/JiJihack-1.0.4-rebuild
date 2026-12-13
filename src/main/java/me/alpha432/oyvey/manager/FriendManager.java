/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_1657
 */
package me.alpha432.oyvey.manager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.misc.FriendModule;
import me.alpha432.oyvey.util.traits.Jsonable;
import net.minecraft.class_1657;

public class FriendManager
implements Jsonable {
    private final List<String> friends = new ArrayList<String>();

    public void init() {
        OyVey.configManager.addConfig(this);
        OyVey.configManager.migrateLegacyFriendFile();
    }

    public boolean isFriend(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        return FriendModule.isFriendFeatureEnabled() && this.isManualFriend(name);
    }

    public boolean isManualFriend(String name) {
        return name != null && this.friends.stream().anyMatch(friend -> friend.equalsIgnoreCase(name));
    }

    public boolean isFriend(class_1657 player) {
        return this.isFriend(player.method_7334().name());
    }

    public boolean addFriend(String name) {
        if (name != null && !name.isBlank() && !this.isManualFriend(name)) {
            this.friends.add(name);
            this.syncDefaultFriend();
            return true;
        }
        return false;
    }

    public void removeFriend(String name) {
        if (this.friends.removeIf(s -> s.equalsIgnoreCase(name))) {
            this.syncDefaultFriend();
        }
    }

    public void clearFriends() {
        if (!this.friends.isEmpty()) {
            this.friends.clear();
            this.syncDefaultFriend();
        }
    }

    public List<String> getFriends() {
        return this.friends;
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        JsonArray array = new JsonArray();
        for (String friend : this.friends) {
            array.add(friend);
        }
        object.add("friends", (JsonElement)array);
        return object;
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonObject() && element.getAsJsonObject().has("friends")) {
            this.friends.clear();
            for (JsonElement e : element.getAsJsonObject().get("friends").getAsJsonArray()) {
                this.friends.add(e.getAsString());
            }
            this.syncDefaultFriend();
        }
    }

    private void syncDefaultFriend() {
        if (OyVey.configManager != null) {
            OyVey.configManager.saveDefaultFriend();
        }
    }

    @Override
    public String getFileName() {
        return "friends/DefaultFriend.json";
    }
}

