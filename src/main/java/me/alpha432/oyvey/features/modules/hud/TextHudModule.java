/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import java.awt.Color;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import org.joml.Vector2f;

abstract class TextHudModule
extends HudModule {
    public final Setting<Color> color = this.color("Color", Color.WHITE);
    public final Setting<Boolean> shadow = this.bool("Shadow", true);

    protected TextHudModule(String name, String description, float defaultX, float defaultY) {
        super(name, description, 80.0f, 10.0f);
        this.pos.setValueNoEvent(new Vector2f(defaultX, defaultY));
    }

    @Override
    protected void render(Render2DEvent event) {
        super.render(event);
        String text = this.text();
        if (text == null || text.isBlank()) {
            return;
        }
        FontRenderUtil.draw(event.getContext(), text, (double)this.getX(), (double)this.getY(), this.color.getValue().getRGB(), (boolean)this.shadow.getValue());
        this.setWidth(FontRenderUtil.width(text));
        this.setHeight(FontRenderUtil.height());
    }

    protected abstract String text();
}

