/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_332
 *  net.minecraft.class_3417
 *  net.minecraft.class_6880
 *  org.lwjgl.glfw.GLFW
 */
package me.alpha432.oyvey.features.gui.items.buttons;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.KeyboardUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_6880;
import org.lwjgl.glfw.GLFW;

public class BindButton
extends Button {
    private final Setting<Bind> setting;
    public boolean isListening;

    public BindButton(Setting<Bind> setting) {
        super(setting.getDisplayName());
        this.setting = setting;
        this.width = 15;
    }

    @Override
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        this.offerDescription(this.setting, mouseX, mouseY);
        int color = ClickGuiModule.getInstance().color.getValue().getRGB();
        RenderUtil.rect(context, this.x, this.y, this.x + (float)this.width + 7.4f, this.y + (float)this.height - 0.5f, this.getState() ? (!this.isHovering(mouseX, mouseY) ? 0x11555555 : -2007673515) : (!this.isHovering(mouseX, mouseY) ? OyVey.colorManager.getColorWithAlpha(this.y, ClickGuiModule.getInstance().color.getValue().getAlpha()) : OyVey.colorManager.getColorWithAlpha(this.y, ClickGuiModule.getInstance().topColor.getValue().getAlpha())));
        boolean modePicker = this.isModePickerVisible(mouseX, mouseY);
        if (this.isListening) {
            this.drawString("Press a Key...", (double)(this.x + 2.3f), (double)(this.y - 1.7f - (float)OyVeyGui.getClickGui().getTextOffset()), -1);
        } else if (modePicker) {
            Module value;
            Module module;
            Feature feature = this.setting.getFeature();
            Module module2 = module = feature instanceof Module ? (value = (Module)feature) : null;
            if (module == null) {
                this.drawString(this.setting.getDisplayName(), (double)(this.x + 2.3f), (double)(this.y - 1.7f - (float)OyVeyGui.getClickGui().getTextOffset()), -1);
            } else {
                int toggleColor = module.getBindMode() == Module.BindMode.TOGGLE ? -1 : -8947849;
                int holdColor = module.getBindMode() == Module.BindMode.HOLD ? -1 : -8947849;
                this.drawString("Toggle", (double)(this.x + 2.3f), (double)(this.y - 1.7f - (float)OyVeyGui.getClickGui().getTextOffset()), toggleColor);
                this.drawString("Hold", (double)(this.x + 38.0f), (double)(this.y - 1.7f - (float)OyVeyGui.getClickGui().getTextOffset()), holdColor);
            }
        } else {
            String str = KeyboardUtil.getKeyName(this.setting.getValue());
            this.drawString(this.setting.getDisplayName() + " " + str, (double)(this.x + 2.3f), (double)(this.y - 1.7f - (float)OyVeyGui.getClickGui().getTextOffset()), this.getState() ? -1 : -5592406);
        }
    }

    @Override
    public void update() {
        this.setHidden(!this.setting.isVisible());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        Feature feature;
        if (mouseButton == 0 && !this.isListening && this.isModePickerVisible(mouseX, mouseY) && (feature = this.setting.getFeature()) instanceof Module) {
            Module module = (Module)feature;
            float split = this.x + Math.max(32.0f, (float)this.width * 0.5f);
            module.bindMode.setValue((float)mouseX < split ? Module.BindMode.TOGGLE : Module.BindMode.HOLD);
            mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (this.isListening) {
            if (mouseButton != 0 && mouseButton != 1) {
                this.setting.setValue(new Bind(-mouseButton - 2));
                this.onMouseClick();
            }
        } else if (this.isHovering(mouseX, mouseY)) {
            mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
        }
    }

    @Override
    public boolean onKeyPressed(int key) {
        if (!this.isListening) {
            return false;
        }
        Bind bind = new Bind(key);
        if (key == 261 || key == 259 || key == 256) {
            bind = new Bind(-1);
        }
        this.setting.setValue(bind);
        this.onMouseClick();
        return true;
    }

    @Override
    public void toggle() {
        this.isListening = !this.isListening;
    }

    @Override
    public boolean getState() {
        return !this.isListening;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean isModePickerVisible(int mouseX, int mouseY) {
        Feature feature = this.setting.getFeature();
        if (!(feature instanceof Module)) return false;
        Module module = (Module)feature;
        if (this.setting != module.bind) return false;
        if (!this.isHovering(mouseX, mouseY)) return false;
        if (GLFW.glfwGetKey((long)mc.method_22683().method_4490(), (int)340) == 1) return true;
        if (GLFW.glfwGetKey((long)mc.method_22683().method_4490(), (int)344) != 1) return false;
        return true;
    }
}

