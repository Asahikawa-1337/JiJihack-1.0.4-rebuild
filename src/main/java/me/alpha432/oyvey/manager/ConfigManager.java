/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParser
 *  net.fabricmc.loader.api.FabricLoader
 *  org.joml.Vector2f
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package me.alpha432.oyvey.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.EnumConverter;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.traits.Jsonable;
import net.fabricmc.loader.api.FabricLoader;
import org.joml.Vector2f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"ConfigManager");
    private static final Path OYVEY_PATH = FabricLoader.getInstance().getGameDir().resolve("lalahack");
    private static final Path CONFIGS_PATH = OYVEY_PATH.resolve("configs");
    private static final Path FRIENDS_PATH = OYVEY_PATH.resolve("friends");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final List<Jsonable> jsonables = new LinkedList<Jsonable>();

    public void addConfig(Jsonable jsonable) {
        this.jsonables.add(jsonable);
    }

    public void load() {
        this.mkdirs();
        for (Jsonable jsonable : this.jsonables) {
            try {
                Path path = OYVEY_PATH.resolve(jsonable.getFileName());
                Path parent = path.getParent();
                if (parent != null) {
                    Files.createDirectories(parent, new FileAttribute[0]);
                }
                String read = Files.readString(path);
                jsonable.fromJson(JsonParser.parseString((String)read));
            }
            catch (Throwable e) {
                LOGGER.error("Failed to load", e);
            }
        }
    }

    public void save() {
        this.mkdirs();
        for (Jsonable jsonable : this.jsonables) {
            try {
                Path path = OYVEY_PATH.resolve(jsonable.getFileName());
                Path parent = path.getParent();
                if (parent != null) {
                    Files.createDirectories(parent, new FileAttribute[0]);
                }
                JsonElement json = jsonable.toJson();
                Files.writeString(path, (CharSequence)GSON.toJson(json), new OpenOption[0]);
            }
            catch (Throwable e) {
                LOGGER.error("Failed to write to file", e);
            }
        }
    }

    public void saveModules() {
        this.mkdirs();
        if (OyVey.moduleManager == null) {
            return;
        }
        this.writeJson(OYVEY_PATH.resolve(OyVey.moduleManager.getFileName()), OyVey.moduleManager);
    }

    public boolean clearLiveConfig() {
        if (OyVey.moduleManager == null) {
            return false;
        }
        try {
            for (Module module : OyVey.moduleManager.getModules()) {
                module.disable();
                module.reset();
            }
            this.saveModules();
            return true;
        }
        catch (Throwable e) {
            LOGGER.error("Failed to clear live config", e);
            return false;
        }
    }

    public boolean saveNamed(String name) {
        Path path = ConfigManager.configPath(name);
        if (path == null || OyVey.moduleManager == null) {
            return false;
        }
        try {
            Files.createDirectories(CONFIGS_PATH, new FileAttribute[0]);
            Files.writeString(path, (CharSequence)GSON.toJson(OyVey.moduleManager.toJson()), new OpenOption[0]);
            return true;
        }
        catch (Throwable e) {
            LOGGER.error("Failed to save config {}", (Object)name, (Object)e);
            return false;
        }
    }

    public boolean loadNamed(String name) {
        Path path = ConfigManager.configPath(name);
        if (path == null || OyVey.moduleManager == null || !Files.isRegularFile(path, new LinkOption[0])) {
            return false;
        }
        try {
            OyVey.moduleManager.fromJson(JsonParser.parseString((String)Files.readString(path)));
            this.saveModules();
            return true;
        }
        catch (Throwable e) {
            LOGGER.error("Failed to load config {}", (Object)name, (Object)e);
            return false;
        }
    }

    public boolean deleteNamed(String name) {
        Path path = ConfigManager.configPath(name);
        if (path == null) {
            return false;
        }
        try {
            return Files.deleteIfExists(path);
        }
        catch (Throwable e) {
            LOGGER.error("Failed to delete config {}", (Object)name, (Object)e);
            return false;
        }
    }

    public List<String> listNamed() {
        ArrayList<String> names = new ArrayList<String>();
        try {
            if (!Files.isDirectory(CONFIGS_PATH, new LinkOption[0])) {
                return names;
            }
            try (Stream<Path> stream = Files.list(CONFIGS_PATH);){
                stream.filter(path -> Files.isRegularFile(path, new LinkOption[0]) && path.getFileName().toString().endsWith(".json")).map(path -> path.getFileName().toString().replaceFirst("\\.json$", "")).sorted(Comparator.naturalOrder()).forEach(names::add);
            }
        }
        catch (Throwable e) {
            LOGGER.error("Failed to list configs", e);
        }
        return names;
    }

    public boolean migrateLegacyFriendFile() {
        Path legacy = OYVEY_PATH.resolve("friends.json");
        Path current = FRIENDS_PATH.resolve("DefaultFriend.json");
        try {
            if (!Files.exists(legacy, new LinkOption[0])) {
                return false;
            }
            Files.createDirectories(FRIENDS_PATH, new FileAttribute[0]);
            if (!Files.exists(current, new LinkOption[0])) {
                try {
                    Files.move(legacy, current, new CopyOption[0]);
                }
                catch (Throwable moveFailure) {
                    Files.copy(legacy, current, new CopyOption[0]);
                }
            }
            Files.deleteIfExists(legacy);
            LOGGER.info("Migrated legacy friends.json to friends/DefaultFriend.json");
            return true;
        }
        catch (Throwable e) {
            LOGGER.error("Failed to migrate legacy friends.json", e);
            return false;
        }
    }

    public boolean saveDefaultFriend() {
        if (OyVey.friendManager == null) {
            return false;
        }
        Path path = FRIENDS_PATH.resolve("DefaultFriend.json");
        try {
            Files.createDirectories(FRIENDS_PATH, new FileAttribute[0]);
            Files.writeString(path, (CharSequence)GSON.toJson(OyVey.friendManager.toJson()), new OpenOption[0]);
            return true;
        }
        catch (Throwable e) {
            LOGGER.error("Failed to save DefaultFriend", e);
            return false;
        }
    }

    public boolean saveFriendNamed(String name) {
        Path path = ConfigManager.friendPath(name);
        if (path == null || OyVey.friendManager == null) {
            return false;
        }
        try {
            Files.createDirectories(FRIENDS_PATH, new FileAttribute[0]);
            Files.writeString(path, (CharSequence)GSON.toJson(OyVey.friendManager.toJson()), new OpenOption[0]);
            return true;
        }
        catch (Throwable e) {
            LOGGER.error("Failed to save friend list {}", (Object)name, (Object)e);
            return false;
        }
    }

    public boolean loadFriendNamed(String name) {
        Path path = ConfigManager.friendPath(name);
        if (path == null || OyVey.friendManager == null || !Files.isRegularFile(path, new LinkOption[0])) {
            return false;
        }
        try {
            OyVey.friendManager.fromJson(JsonParser.parseString((String)Files.readString(path)));
            this.saveDefaultFriend();
            return true;
        }
        catch (Throwable e) {
            LOGGER.error("Failed to load friend list {}", (Object)name, (Object)e);
            return false;
        }
    }

    public List<String> listFriendNamed() {
        ArrayList<String> names = new ArrayList<String>();
        try {
            if (!Files.isDirectory(FRIENDS_PATH, new LinkOption[0])) {
                return names;
            }
            try (Stream<Path> stream = Files.list(FRIENDS_PATH);){
                stream.filter(path -> Files.isRegularFile(path, new LinkOption[0]) && path.getFileName().toString().endsWith(".json")).map(path -> path.getFileName().toString().replace(".json", "")).sorted(Comparator.naturalOrder()).forEach(names::add);
            }
        }
        catch (Throwable e) {
            LOGGER.error("Failed to list friend collections", e);
        }
        return names;
    }

    private void writeJson(Path path, Jsonable jsonable) {
        try {
            Files.writeString(path, (CharSequence)GSON.toJson(jsonable.toJson()), new OpenOption[0]);
        }
        catch (Throwable e) {
            LOGGER.error("Failed to write {}", (Object)path, (Object)e);
        }
    }

    private static Path friendPath(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_-]+")) {
            return null;
        }
        return FRIENDS_PATH.resolve(name + ".json").normalize();
    }

    private static Path configPath(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_-]+")) {
            return null;
        }
        return CONFIGS_PATH.resolve(name + ".json").normalize();
    }

    private void mkdirs() {
        try {
            Files.createDirectories(CONFIGS_PATH, new FileAttribute[0]);
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to create needed directories!", e);
        }
    }

    public static void setValueFromJson(Feature feature, Setting setting, JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        switch (setting.getType()) {
            case "Boolean": {
                setting.setValue(element.getAsBoolean());
                break;
            }
            case "Double": {
                setting.setValue(element.getAsDouble());
                break;
            }
            case "Float": {
                setting.setValue(Float.valueOf(element.getAsFloat()));
                break;
            }
            case "Integer": {
                setting.setValue(element.getAsInt());
                break;
            }
            case "Long": {
                setting.setValue(element.getAsLong());
                break;
            }
            case "String": {
                setting.setValue(element.getAsString());
                break;
            }
            case "Bind": {
                setting.setValue(new Bind(element.getAsInt()));
                break;
            }
            case "Color": {
                try {
                    String colorStr = element.getAsString();
                    String[] parts = colorStr.split(",");
                    if (parts.length != 4) break;
                    int r = Integer.parseInt(parts[0]);
                    int g = Integer.parseInt(parts[1]);
                    int b = Integer.parseInt(parts[2]);
                    int a = Integer.parseInt(parts[3]);
                    setting.setValue(new Color(r, g, b, a));
                }
                catch (Exception exception) {
                    LOGGER.error("Error parsing color for: {} : {}", (Object)feature.getName(), (Object)setting.getName());
                }
                break;
            }
            case "Pos": {
                try {
                    String posStr = element.getAsString();
                    String[] parts = posStr.split(",");
                    if (parts.length != 2) break;
                    float x = Float.parseFloat(parts[0]);
                    float y = Float.parseFloat(parts[1]);
                    setting.setValue(new Vector2f(x, y));
                }
                catch (Exception exception) {
                    LOGGER.error("Error parsing position for: {} : {}", (Object)feature.getName(), (Object)setting.getName());
                }
                break;
            }
            case "Enum": {
                try {
                    Class enumClass = ((Enum)setting.getValue()).getDeclaringClass();
                    EnumConverter converter = new EnumConverter(enumClass);
                    Object value = converter.doBackward(element);
                    setting.setValue(value);
                }
                catch (Exception exception) {
                    LOGGER.error("Error parsing enum for {}.{}: {}", new Object[]{feature.getName(), setting.getName(), exception});
                }
                break;
            }
            default: {
                LOGGER.error("Unknown Setting type for: {} : {}", (Object)feature.getName(), (Object)setting.getName());
            }
        }
    }
}

