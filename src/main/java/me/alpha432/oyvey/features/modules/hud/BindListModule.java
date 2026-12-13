/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import org.joml.Vector2f;

public final class BindListModule
extends HudModule {
    public static BindListModule INSTANCE;
    public final Setting<Color> color = this.color("Color", new Color(255, 255, 255, 255));
    public final Setting<Boolean> background = this.bool("Background", true);
    public final Setting<Integer> bgAlpha = this.num("BgAlpha", 131, 0, 255);
    public final Setting<Boolean> onlyEnabled = this.bool("OnlyEnabled", false);
    public final Setting<Boolean> blur = this.bool("Blur", true);
    public final Setting<Integer> blurRadius = this.num("BlurRadius", 1, 1, 20);
    public final Setting<Integer> blurStrength = this.num("BlurStrength", 100, 0, 100);
    public final Setting<Boolean> combat = this.bool("Combat", true);
    public final Setting<Boolean> movement = this.bool("Movement", false);
    public final Setting<Boolean> render = this.bool("Render", false);
    public final Setting<Boolean> player = this.bool("Player", true);
    public final Setting<Boolean> misc = this.bool("Misc", false);
    public final Setting<Boolean> client = this.bool("Client", false);
    private final Set<String> hiddenModules = ConcurrentHashMap.newKeySet();

    public BindListModule() {
        super("BindList", "Displays all modules assigned to a keybind.", 100.0f, 40.0f);
        this.pos.setValueNoEvent(new Vector2f(0.0f, 0.2074074f));
        this.bgAlpha.setVisibility(v -> this.background.getValue());
        this.blurRadius.setVisibility(v -> this.blur.getValue());
        this.blurStrength.setVisibility(v -> this.blur.getValue());
        INSTANCE = this;
    }

    @Override
    protected void render(Render2DEvent event) {
        int bg;
        if (BindListModule.nullCheck()) {
            return;
        }
        List<Module> boundModules = this.collectBoundModules();
        int fontH = FontRenderUtil.height();
        int rowH = fontH + 2;
        if (boundModules.isEmpty() && BindListModule.mc.field_1755 instanceof HudEditorScreen) {
            String preview = "Keybinds [Empty]";
            this.setWidth(FontRenderUtil.width(preview) + 8);
            this.setHeight(rowH + 15);
            super.render(event);
            int x = (int)this.getX();
            int y = (int)this.getY();
            event.getContext().method_25294(x, y, x + (int)this.getWidth(), y + (int)this.getHeight(), new Color(15, 15, 15, 120).getRGB());
            FontRenderUtil.draw(event.getContext(), preview, (double)(x + 4), (double)(y + 4), -1, true);
            return;
        }
        if (boundModules.isEmpty()) {
            return;
        }
        int maxNameWidth = 0;
        for (Module mod : boundModules) {
            maxNameWidth = Math.max(maxNameWidth, FontRenderUtil.width(mod.getName()));
        }
        int statusWidth = FontRenderUtil.width("[toggled]");
        int totalWidth = maxNameWidth + statusWidth + 18;
        int totalHeight = 14 + boundModules.size() * rowH + 2;
        this.setWidth(totalWidth);
        this.setHeight(totalHeight);
        super.render(event);
        int posX = (int)this.getX();
        int posY = (int)this.getY();
        int topBarColor = this.color.getValue().getRGB();
        int n = bg = this.background.getValue() != false ? new Color(15, 15, 15, this.bgAlpha.getValue()).getRGB() : 0;
        if (this.blur.getValue().booleanValue()) {
            float strength = (float)this.blurStrength.getValue().intValue() / 100.0f;
            StrinovaBlur.drawRect(event.getContext(), this.blurRadius.getValue(), posX, posY, totalWidth, totalHeight, bg, strength);
        } else if (this.background.getValue().booleanValue()) {
            event.getContext().method_25294(posX, posY, posX + totalWidth, posY + totalHeight, bg);
        }
        event.getContext().method_25294(posX, posY, posX + totalWidth, posY + 1, topBarColor);
        String title = "keybinds";
        float titleX = (float)posX + (float)(totalWidth - FontRenderUtil.width(title)) / 2.0f;
        FontRenderUtil.draw(event.getContext(), title, (double)titleX, (double)(posY + 3), -1, true);
        int curY = posY + 14;
        for (Module mod : boundModules) {
            boolean enabled = mod.isEnabled();
            String name = mod.getName();
            String status = enabled ? "\u00a7a[toggled]" : "\u00a77[idle]";
            FontRenderUtil.draw(event.getContext(), name, (double)(posX + 4), (double)(curY + 1), enabled ? -1 : -5592406, true);
            float statusX = posX + totalWidth - FontRenderUtil.width(status) - 4;
            FontRenderUtil.draw(event.getContext(), status, (double)statusX, (double)(curY + 1), -1, true);
            curY += rowH;
        }
    }

    private List<Module> collectBoundModules() {
        ArrayList<Module> list = new ArrayList<Module>();
        if (OyVey.moduleManager == null) {
            return list;
        }
        for (Module mod : OyVey.moduleManager.getModules()) {
            Bind bind;
            if (mod == this || this.hiddenModules.contains(mod.getName().toLowerCase()) || (bind = mod.getBind()) == null || bind.isEmpty() || this.onlyEnabled.getValue().booleanValue() && !mod.isEnabled() || !this.isCategoryAllowed(mod.getCategory())) continue;
            list.add(mod);
        }
        return list;
    }

    private boolean isCategoryAllowed(Module.Category cat) {
        if (cat == null) {
            return true;
        }
        return switch (cat) {
            default -> throw new MatchException(null, null);
            case Module.Category.COMBAT -> this.combat.getValue();
            case Module.Category.MOVEMENT -> this.movement.getValue();
            case Module.Category.RENDER -> this.render.getValue();
            case Module.Category.PLAYER -> this.player.getValue();
            case Module.Category.MISC -> this.misc.getValue();
            case Module.Category.CLIENT, Module.Category.HUD -> this.client.getValue();
        };
    }

    public boolean toggleHide(String moduleName) {
        String key = moduleName.toLowerCase();
        if (this.hiddenModules.contains(key)) {
            this.hiddenModules.remove(key);
            return false;
        }
        this.hiddenModules.add(key);
        return true;
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = super.toJson().getAsJsonObject();
        JsonArray array = new JsonArray();
        for (String name : this.hiddenModules) {
            array.add(name);
        }
        object.add("HiddenModules", (JsonElement)array);
        return object;
    }

    @Override
    public void fromJson(JsonElement element) {
        JsonObject object;
        super.fromJson(element);
        if (element != null && element.isJsonObject() && (object = element.getAsJsonObject()).has("HiddenModules")) {
            this.hiddenModules.clear();
            JsonArray array = object.getAsJsonArray("HiddenModules");
            for (JsonElement e : array) {
                this.hiddenModules.add(e.getAsString().toLowerCase());
            }
        }
    }
}

