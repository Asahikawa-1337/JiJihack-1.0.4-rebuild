/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_124
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.ClientEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.modules.client.ClientSetting;
import me.alpha432.oyvey.features.modules.client.DescModule;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.ConfigManager;
import me.alpha432.oyvey.util.lang.Translations;
import me.alpha432.oyvey.util.traits.Jsonable;
import me.alpha432.oyvey.util.traits.Toggleable;
import net.minecraft.class_124;
import org.joml.Vector2f;

public class Module
extends Feature
implements Jsonable,
Toggleable {
    private final String description;
    private final Category category;
    public final Setting<Boolean> enabled = this.bool("Enabled", false);
    public final Setting<Boolean> drawn = this.bool("Drawn", true);
    public final Setting<Bind> bind = this.key("Keybind", new Bind(-1));
    public final Setting<BindMode> bindMode = this.mode("BindMode", BindMode.TOGGLE);
    public final Setting<String> displayName;
    public boolean hidden;

    public Module(String name, String description, Category category) {
        super(name);
        this.displayName = this.str("DisplayName", name);
        this.description = description;
        this.category = category;
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onToggle() {
    }

    public void onLoad() {
    }

    public void onTick() {
    }

    public void onRender2D(Render2DEvent event) {
    }

    public void onRender3D(Render3DEvent event) {
    }

    public void onUnload() {
    }

    public int getEventPriority(Class<?> eventType) {
        return 0;
    }

    public String getDisplayInfo() {
        return null;
    }

    @Override
    public void enable() {
        if (this.isRawEnabled()) {
            return;
        }
        this.enabled.setValue(true);
        EVENT_BUS.register(this);
        EVENT_BUS.post(new ClientEvent(ClientEvent.Type.TOGGLE_MODULE, this));
        this.onToggle();
        this.onEnable();
    }

    @Override
    public void disable() {
        if (!this.isRawEnabled()) {
            return;
        }
        this.enabled.setValue(false);
        EVENT_BUS.unregister(this);
        EVENT_BUS.post(new ClientEvent(ClientEvent.Type.TOGGLE_MODULE, this));
        this.onToggle();
        this.onDisable();
    }

    public String getDisplayName() {
        String renamed = this.displayName.getValue();
        if (renamed != null && !renamed.isEmpty() && !renamed.equals(this.getName())) {
            return renamed;
        }
        return Translations.resolve(ClientSetting.nameLanguage(), Translations.moduleNameKey(this.getName()), this.getName());
    }

    public String rawDisplayName() {
        return this.displayName.getValue();
    }

    public void setDisplayName(String name) {
        Module module = OyVey.moduleManager.getModuleByDisplayName(name);
        Module originalModule = OyVey.moduleManager.getModuleByName(name);
        if (module == null && originalModule == null) {
            Command.sendMessage("%, name: %s, has been renamed to: %s", MessageSignatures.GENERAL, this.getDisplayName(), this.getName(), name);
            this.displayName.setValue(name);
            return;
        }
        Command.sendMessage("{red} A module of this name already exists.", MessageSignatures.GENERAL);
    }

    @Override
    public boolean isEnabled() {
        return this.isRawEnabled();
    }

    private boolean isRawEnabled() {
        return this.enabled.getValue();
    }

    @Override
    public boolean isToggled() {
        return this.isEnabled();
    }

    public String rawDescription() {
        return this.description;
    }

    public String getDescription() {
        return Translations.resolve(DescModule.descLanguage(), Translations.moduleDescKey(this.getName()), this.description);
    }

    public boolean isDrawn() {
        return this.drawn.getValue();
    }

    public void setDrawn(boolean drawn) {
        this.drawn.setValue(drawn);
    }

    public Category getCategory() {
        return this.category;
    }

    public String getInfo() {
        return null;
    }

    public Bind getBind() {
        return this.bind.getValue();
    }

    public BindMode getBindMode() {
        return this.bindMode.getValue();
    }

    public void setBind(int key) {
        this.bind.setValue(new Bind(key));
    }

    public String getFullArrayString() {
        return this.getDisplayName() + String.valueOf(class_124.field_1080) + (String)(this.getDisplayInfo() != null ? " [" + String.valueOf(class_124.field_1068) + this.getDisplayInfo() + String.valueOf(class_124.field_1080) + "]" : "");
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        for (Setting<?> setting : this.getSettings()) {
            try {
                Object obj = setting.getValue();
                if (obj instanceof Bind) {
                    Bind keyBind = (Bind)obj;
                    object.addProperty(setting.getName(), (Number)keyBind.getKey());
                    continue;
                }
                obj = setting.getValue();
                if (obj instanceof Color) {
                    Color color = (Color)obj;
                    object.addProperty(setting.getName(), color.getRed() + "," + color.getGreen() + "," + color.getBlue() + "," + color.getAlpha());
                    continue;
                }
                obj = setting.getValue();
                if (obj instanceof Vector2f) {
                    Vector2f pos = (Vector2f)obj;
                    object.addProperty(setting.getName(), pos.x() + "," + pos.y());
                    continue;
                }
                object.addProperty(setting.getName(), setting.getValueAsString());
            }
            catch (Throwable e) {
                OyVey.LOGGER.error("Failed to create JSON field", e);
            }
        }
        return object;
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        if (object.has("Enabled")) {
            String enabled = object.get("Enabled").getAsString();
            boolean requested = Boolean.parseBoolean(enabled);
            if (requested && !this.isEnabled()) {
                this.enable();
            } else if (!requested && this.isEnabled()) {
                this.disable();
            }
        }
        for (Setting<?> setting : this.getSettings()) {
            try {
                JsonElement settingElement = object.get(setting.getName());
                if (settingElement == null || settingElement.isJsonNull()) continue;
                ConfigManager.setValueFromJson(this, setting, settingElement);
            }
            catch (Throwable throwable) {
                OyVey.LOGGER.error("Failed to load from JSON", throwable);
            }
        }
    }

    public static enum BindMode {
        TOGGLE,
        HOLD;

    }

    public static enum Category {
        COMBAT("Combat"),
        MISC("Misc"),
        RENDER("Render"),
        MOVEMENT("Movement"),
        PLAYER("Player"),
        CLIENT("Client"),
        HUD("Hud");

        private final String name;

        private Category(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }
    }
}

