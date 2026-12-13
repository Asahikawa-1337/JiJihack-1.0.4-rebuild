/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.render;

import java.awt.Color;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public final class NametagsModule
extends Module {
    public static NametagsModule INSTANCE;
    public final Setting<Boolean> other = this.bool("Other", true);
    public final Setting<Boolean> health = this.bool("Health", true);
    public final Setting<Boolean> latency = this.bool("Latency", true);
    public final Setting<Boolean> gamemode = this.bool("Gamemode", true);
    public final Setting<Boolean> items = this.bool("Items", true);
    public final Setting<Boolean> hands = this.bool("Hands", true);
    public final Setting<Boolean> durability = this.bool("Durability", true);
    public final Setting<Boolean> bar = this.bool("Bar", false);
    public final Setting<Boolean> enchants = this.bool("Enchants", false);
    public final Setting<Boolean> name = this.bool("Name", false);
    public final Setting<Boolean> vertical = this.bool("Vertical", true);
    public final Setting<Color> background = this.color("Background", 0, 0, 0, 50);
    public final Setting<Color> outline = this.color("Outline", 255, 255, 255, 0);
    public final Setting<Float> outlineWidth = this.num("Width", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(2.0f), Float.valueOf(0.1f));
    public final Setting<Boolean> shadow = this.bool("Shadow", false);
    public final Setting<Float> scale = this.num("Scale", Float.valueOf(1.0f), Float.valueOf(0.5f), Float.valueOf(2.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> totems = this.bool("Totems", true);
    public final Setting<Boolean> dead = this.bool("Dead", true);
    public final Setting<Boolean> self = this.bool("Self", true);
    public final Setting<Color> playerColor = this.color("PlayerColor", Color.WHITE);
    public final Setting<Color> friendColor = this.color("FriendColor", 85, 255, 85, 255);

    public NametagsModule() {
        super("Nametags", "Displays EarthHack-style player information and equipment.", Module.Category.RENDER);
        INSTANCE = this;
        this.health.setParent(this.other);
        this.latency.setParent(this.other);
        this.gamemode.setParent(this.other);
        this.hands.setParent(this.items);
        this.durability.setParent(this.items);
        this.bar.setParent(this.durability);
        this.enchants.setParent(this.items);
        this.name.setParent(this.items);
        this.outlineWidth.setParent(this.outline);
        this.health.setVisibility(value -> this.other.getValue() != false && this.other.isExpanded());
        this.latency.setVisibility(value -> this.other.getValue() != false && this.other.isExpanded());
        this.gamemode.setVisibility(value -> this.other.getValue() != false && this.other.isExpanded());
        this.hands.setVisibility(value -> this.items.getValue() != false && this.items.isExpanded());
        this.durability.setVisibility(value -> this.items.getValue() != false && this.items.isExpanded());
        this.bar.setVisibility(value -> this.items.getValue() != false && this.items.isExpanded() && this.durability.getValue() != false && this.durability.isExpanded());
        this.enchants.setVisibility(value -> this.items.getValue() != false && this.items.isExpanded());
        this.name.setVisibility(value -> this.items.getValue() != false && this.items.isExpanded());
        this.outlineWidth.setVisibility(value -> this.outline.getValue().getAlpha() > 0 && this.outline.isExpanded());
        this.other.description("Shows health, latency and gamemode information.");
        this.health.description("Displays health and absorption.");
        this.latency.description("Displays the server latency in milliseconds.");
        this.gamemode.description("Displays the target's gamemode prefix.");
        this.items.description("Displays armor and optionally held items above the label.");
        this.hands.description("Includes the main-hand and off-hand items.");
        this.durability.description("Displays each equipped item's remaining durability.");
        this.bar.description("Displays a compact durability bar below each item.");
        this.enchants.description("Displays compact enchantment names for equipped items.");
        this.name.description("Displays the main-hand item name.");
        this.vertical.description("Rotates the label vertically with the camera.");
        this.background.description("Background behind the text.");
        this.outline.description("Text outline color.");
        this.outlineWidth.description("Outline width for compatible render paths.");
        this.shadow.description("Renders a text shadow.");
        this.scale.description("Scales the label after EarthHack's distance scaling.");
        this.totems.description("Displays tracked totem pops.");
        this.dead.description("Renders labels for dead players.");
        this.self.description("Renders the local player's label in third person.");
        this.playerColor.description("Name color for non-friends.");
        this.friendColor.description("Name color for friends.");
    }
}

