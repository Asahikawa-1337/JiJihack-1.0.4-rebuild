/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package me.alpha432.oyvey.features.gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.DescriptionOverlay;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.gui.items.buttons.ModuleButton;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.util.traits.Jsonable;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class OyVeyGui
extends class_437
implements Jsonable {
    private static OyVeyGui INSTANCE;
    private static Color colorClipboard;
    private static final Module.Category[] DEFAULT_ORDER;
    private static final int[] DEFAULT_X;
    private static final int DEFAULT_Y = 14;
    private final ArrayList<Widget> widgets = new ArrayList();
    private String searchText = "";
    private boolean searchFocused;

    public OyVeyGui() {
        super((class_2561)class_2561.method_43470((String)"OyVey"));
        this.setInstance();
        this.load();
    }

    public static OyVeyGui getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new OyVeyGui();
        }
        return INSTANCE;
    }

    public static OyVeyGui getClickGui() {
        return OyVeyGui.getInstance();
    }

    private void setInstance() {
        INSTANCE = this;
    }

    private void load() {
        for (int index = 0; index < DEFAULT_ORDER.length; ++index) {
            Module.Category category = DEFAULT_ORDER[index];
            Widget panel = new Widget(category.getName(), DEFAULT_X[index], 14, true);
            for (Module module : OyVey.moduleManager.getModules()) {
                if (module.getCategory() != category || module.hidden) continue;
                panel.addButton(new ModuleButton(module));
            }
            this.widgets.add(panel);
        }
        this.widgets.forEach(components -> components.getItems().sort(Comparator.comparing(Feature::getName)));
    }

    public void resetToDefaults() {
        for (int index = 0; index < this.widgets.size() && index < DEFAULT_X.length; ++index) {
            Widget widget = this.widgets.get(index);
            widget.setX(DEFAULT_X[index]);
            widget.setY(14);
        }
        this.saveLayout();
    }

    @Override
    public String getFileName() {
        return "clickgui.json";
    }

    @Override
    public JsonElement toJson() {
        JsonObject root = new JsonObject();
        for (Widget widget : this.widgets) {
            JsonObject panel = new JsonObject();
            panel.addProperty("X", (Number)widget.getX());
            panel.addProperty("Y", (Number)widget.getY());
            panel.addProperty("Open", Boolean.valueOf(widget.isOpen()));
            root.add(widget.getName(), (JsonElement)panel);
        }
        return root;
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            return;
        }
        JsonObject root = element.getAsJsonObject();
        for (Widget widget : this.widgets) {
            JsonElement value = root.get(widget.getName());
            if (value == null || !value.isJsonObject()) continue;
            JsonObject panel = value.getAsJsonObject();
            if (panel.has("X")) {
                widget.setX(panel.get("X").getAsInt());
            }
            if (panel.has("Y")) {
                widget.setY(panel.get("Y").getAsInt());
            }
            if (!panel.has("Open")) continue;
            widget.setOpen(panel.get("Open").getAsBoolean());
        }
    }

    private void saveLayout() {
        if (OyVey.configManager != null) {
            OyVey.configManager.save();
        }
    }

    public String getSearchText() {
        return this.searchText;
    }

    public boolean isSearchFocused() {
        return this.searchFocused;
    }

    public int getModuleSearchAlpha(Module module) {
        String query = this.searchText.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return 255;
        }
        String haystack = (module.getName() + " " + module.getDisplayName() + " " + module.getDescription()).toLowerCase(Locale.ROOT);
        return haystack.contains(query) ? 255 : 76;
    }

    private boolean handleSearchClick(int mouseX, int mouseY, int mouseButton) {
        for (Widget widget : this.widgets) {
            if (!widget.isSearchPanel() || !widget.isSearchBoxHovered(mouseX, mouseY)) continue;
            if (mouseButton == 0) {
                this.searchFocused = true;
                return true;
            }
            if (mouseButton != 1) continue;
            this.searchText = "";
            this.searchFocused = true;
            return true;
        }
        this.searchFocused = false;
        return false;
    }

    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        Item.context = context;
        ClickGuiModule clickGui = ClickGuiModule.getInstance();
        if (clickGui != null && clickGui.background.getValue().booleanValue()) {
            context.method_25294(0, 0, context.method_51421(), context.method_51443(), new Color(0, 0, 0, 120).hashCode());
        }
        DescriptionOverlay.beginFrame();
        this.widgets.forEach(components -> components.drawScreen(context, mouseX, mouseY, delta));
        DescriptionOverlay.render(context, mouseX, mouseY);
    }

    public boolean method_25402(class_11909 click, boolean doubled) {
        if (this.handleSearchClick((int)click.comp_4798(), (int)click.comp_4799(), click.method_74245())) {
            return true;
        }
        this.widgets.forEach(components -> components.mouseClicked((int)click.comp_4798(), (int)click.comp_4799(), click.method_74245()));
        return super.method_25402(click, doubled);
    }

    public boolean method_25406(class_11909 click) {
        this.widgets.forEach(components -> components.mouseReleased((int)click.comp_4798(), (int)click.comp_4799(), click.method_74245()));
        this.saveLayout();
        return super.method_25406(click);
    }

    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0.0) {
            this.widgets.forEach(component -> component.setY(component.getY() - 10));
        } else if (verticalAmount > 0.0) {
            this.widgets.forEach(component -> component.setY(component.getY() + 10));
        }
        this.saveLayout();
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean method_25404(class_11908 input) {
        if (this.searchFocused) {
            int key = input.method_74228();
            if (key == 256 || key == 257) {
                this.searchFocused = false;
                return true;
            }
            if (key == 259 || key == 261) {
                if (!this.searchText.isEmpty()) {
                    int end = this.searchText.offsetByCodePoints(this.searchText.length(), -1);
                    this.searchText = this.searchText.substring(0, end);
                }
                return true;
            }
            return true;
        }
        for (Widget widget : this.widgets) {
            if (!widget.onKeyPressed(input.method_74228())) continue;
            return true;
        }
        return super.method_25404(input);
    }

    public boolean method_25400(class_11905 input) {
        if (this.searchFocused && input.method_74227()) {
            if (this.searchText.codePointCount(0, this.searchText.length()) < 32) {
                this.searchText = this.searchText + input.method_74226();
            }
            return true;
        }
        this.widgets.forEach(component -> component.onKeyTyped(input.method_74226(), input.comp_4794()));
        return super.method_25400(input);
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
    }

    public final ArrayList<Widget> getComponents() {
        return this.widgets;
    }

    public int getTextOffset() {
        ClickGuiModule settings = ClickGuiModule.getInstance();
        return settings == null ? -6 : settings.fontOffset.getValue();
    }

    public static Color getColorClipboard() {
        return colorClipboard;
    }

    public static void setColorClipboard(Color color) {
        colorClipboard = color;
    }

    static {
        colorClipboard = null;
        DEFAULT_ORDER = new Module.Category[]{Module.Category.COMBAT, Module.Category.MISC, Module.Category.RENDER, Module.Category.MOVEMENT, Module.Category.CLIENT, Module.Category.PLAYER};
        DEFAULT_X = new int[]{6, 95, 184, 273, 362, 451};
        INSTANCE = new OyVeyGui();
    }
}

