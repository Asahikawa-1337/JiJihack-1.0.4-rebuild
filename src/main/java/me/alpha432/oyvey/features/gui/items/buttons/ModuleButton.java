/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_332
 *  net.minecraft.class_3417
 *  net.minecraft.class_6880
 */
package me.alpha432.oyvey.features.gui.items.buttons;
import java.awt.Color;

import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.features.gui.DescriptionOverlay;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.gui.items.buttons.BindButton;
import me.alpha432.oyvey.features.gui.items.buttons.BooleanButton;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.gui.items.buttons.ColorButton;
import me.alpha432.oyvey.features.gui.items.buttons.EnumButton;
import me.alpha432.oyvey.features.gui.items.buttons.Slider;
import me.alpha432.oyvey.features.gui.items.buttons.StringButton;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.animation.AnimationFlag;
import me.alpha432.oyvey.util.animation.Easing;
import me.alpha432.oyvey.util.render.ScissorUtil;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_6880;

public class ModuleButton
extends Button {
    private static final int CONTENT_TOP = 13;
    private static final int CLOSED_HEIGHT = 12;
    private final Module module;
    private List<Item> items = new ArrayList<Item>();
    private final AnimationFlag expandProgress = new AnimationFlag(Easing.OUT_CUBIC, 180.0f);
    private boolean subOpen;

    public ModuleButton(Module module) {
        super(module.getName());
        this.module = module;
        this.initSettings();
    }

    public void initSettings() {
        ArrayList<Item> newItems = new ArrayList<Item>();
        if (!this.module.getSettings().isEmpty()) {
            for (Setting<?> setting : this.orderedSettings()) {
                if (setting.getValue() instanceof Boolean && !setting.getName().equals("Enabled")) {
                    newItems.add(new BooleanButton((Setting<Boolean>)(Setting<?>)setting));
                }
                if (setting.getValue() instanceof Bind && !setting.getName().equalsIgnoreCase("Keybind") && !this.module.getName().equalsIgnoreCase("Hud")) {
                    newItems.add(new BindButton((Setting<Bind>)(Setting<?>)setting));
                }
                if (setting == this.module.bindMode) continue;
                if ((setting.getValue() instanceof String || setting.getValue() instanceof Character) && !setting.getName().equalsIgnoreCase("displayName")) {
                    newItems.add(new StringButton((Setting<String>)(Setting<?>)setting));
                }
                if (setting.isColorSetting()) {
                    newItems.add(new ColorButton((Setting<Color>)(Setting<?>)setting));
                    continue;
                }
                if (setting.isNumberSetting() && setting.hasRestriction()) {
                    newItems.add(new Slider((Setting<Number>)(Setting<?>)setting));
                    continue;
                }
                if (!setting.isEnumSetting()) continue;
                newItems.add(new EnumButton((Setting<Enum<?>>)(Setting<?>)setting));
            }
        }
        newItems.add(new BindButton((Setting<Bind>)(Setting<?>)this.module.getSettingByName("Keybind")));
        this.items = newItems;
    }

    private List<Setting<?>> orderedSettings() {
        ArrayList result = new ArrayList();
        List<Setting<?>> all = this.module.getSettings();
        for (Setting<?> setting : all) {
            if (setting.getParent() != null) continue;
            this.appendTree(result, setting, all);
        }
        for (Setting<?> setting : all) {
            if (result.contains(setting)) continue;
            this.appendTree(result, setting, all);
        }
        return result;
    }

    private void appendTree(List<Setting<?>> result, Setting<?> parent, List<Setting<?>> all) {
        if (result.contains(parent)) {
            return;
        }
        result.add(parent);
        for (Setting<?> setting : all) {
            if (setting.getParent() != parent) continue;
            this.appendTree(result, setting, all);
        }
    }

    @Override
    public String getName() {
        return this.module.getDisplayName();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        float fullContentHeight;
        float visibleContentHeight;
        ClickGuiModule settings;
        super.drawScreen(context, mouseX, mouseY, partialTicks);
        if (this.isHovering(mouseX, mouseY)) {
            DescriptionOverlay.offer(this.module.getDescription());
        }
        if ((settings = ClickGuiModule.getInstance()) != null && settings.subArrow.getValue().booleanValue() && !this.items.isEmpty()) {
            int indicatorColor = settings.subIndicatorColor.getValue().getRGB();
            this.drawString(this.subOpen ? "-" : "+", (double)(this.x + (float)this.width - 6.5f), (double)(this.y + 2.0f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), this.withSearchTextAlpha(indicatorColor));
        }
        if ((visibleContentHeight = (fullContentHeight = this.layoutItems()) * this.expandProgress()) <= 0.01f) {
            return;
        }
        int clipTop = Math.round(this.y + 13.0f);
        int clipBottom = clipTop + Math.max(1, Math.round(visibleContentHeight));
        ScissorUtil.enable(context, Math.round(this.x), clipTop, Math.round(this.x + (float)this.width), clipBottom);
        try {
            for (Item item : this.items) {
                if (item.isHidden()) continue;
                item.drawScreen(context, mouseX, mouseY, partialTicks);
            }
        }
        finally {
            ScissorUtil.disable(context);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 1 && this.isHovering(mouseX, mouseY) && !this.items.isEmpty()) {
            this.subOpen = !this.subOpen;
            mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (!this.subOpen || !this.isContentHovered(mouseX, mouseY)) {
            return;
        }
        this.layoutItems();
        for (Item item : this.items) {
            if (item.isHidden() || !ModuleButton.isItemClickAreaHovered(item, mouseX, mouseY)) continue;
            item.mouseClicked(mouseX, mouseY, mouseButton);
            return;
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        super.mouseReleased(mouseX, mouseY, releaseButton);
        if (!this.subOpen && this.expandProgress() <= 0.01f) {
            return;
        }
        for (Item item : this.items) {
            if (item.isHidden()) continue;
            item.mouseReleased(mouseX, mouseY, releaseButton);
        }
    }

    @Override
    public void onKeyTyped(String typedChar, int keyCode) {
        super.onKeyTyped(typedChar, keyCode);
        if (!this.subOpen) {
            return;
        }
        for (Item item : this.items) {
            if (item.isHidden()) continue;
            item.onKeyTyped(typedChar, keyCode);
        }
    }

    @Override
    public boolean onKeyPressed(int key) {
        if (super.onKeyPressed(key)) {
            return true;
        }
        if (!this.subOpen) {
            return false;
        }
        for (Item item : this.items) {
            if (item.isHidden() || !item.onKeyPressed(key)) continue;
            return true;
        }
        return false;
    }

    @Override
    public int getHeight() {
        float contentHeight = this.layoutItems();
        return 12 + Math.round((1.0f + contentHeight) * this.expandProgress());
    }

    public Module getModule() {
        return this.module;
    }

    @Override
    protected int getSearchAlpha() {
        return OyVeyGui.getClickGui().getModuleSearchAlpha(this.module);
    }

    @Override
    protected int withSearchTextAlpha(int color) {
        if (!OyVeyGui.getClickGui().getSearchText().trim().isEmpty() && this.getSearchAlpha() == 255) {
            return -1;
        }
        return super.withSearchTextAlpha(color);
    }

    @Override
    public void toggle() {
        this.module.toggle();
    }

    @Override
    public boolean getState() {
        return this.module.isEnabled();
    }

    private float layoutItems() {
        float itemY = this.y + 13.0f;
        for (Item item : this.items) {
            item.update();
            if (item.isHidden()) continue;
            item.setLocation(this.x + 2.0f, itemY);
            item.setWidth(this.width - 4);
            itemY += (float)item.getHeight() + 0.5f;
        }
        return Math.max(0.0f, itemY - (this.y + 13.0f));
    }

    private boolean isContentHovered(int mouseX, int mouseY) {
        float visibleContentHeight = this.layoutItems() * this.expandProgress();
        return (float)mouseX >= this.x && (float)mouseX <= this.x + (float)this.width && (float)mouseY >= this.y + 13.0f && (float)mouseY < this.y + 13.0f + visibleContentHeight;
    }

    private static boolean isItemClickAreaHovered(Item item, int mouseX, int mouseY) {
        return (float)mouseX >= item.getX() && (float)mouseX <= item.getX() + (float)item.getWidth() && (float)mouseY >= item.getY() && (float)mouseY < item.getY() + (float)item.getHeight();
    }

    private float expandProgress() {
        float target = this.subOpen ? 1.0f : 0.0f;
        ClickGuiModule settings = ClickGuiModule.getInstance();
        if (settings == null || settings.animation.getValue() == ClickGuiModule.AnimationMode.NONE) {
            this.expandProgress.force(target);
            return target;
        }
        this.expandProgress.setEasing(settings.animation.getValue() == ClickGuiModule.AnimationMode.EXPO ? Easing.OUT_EXPO : Easing.OUT_CUBIC);
        return this.expandProgress.getAndUpdate(target);
    }
}

