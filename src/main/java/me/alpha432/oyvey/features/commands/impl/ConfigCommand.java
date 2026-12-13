/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.fabricmc.loader.api.FabricLoader
 */
package me.alpha432.oyvey.features.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Path;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.manager.CommandManager;
import net.fabricmc.loader.api.FabricLoader;

public class ConfigCommand
extends Command {
    public ConfigCommand() {
        super("config", "cfg");
        this.setDescription("Save, load, clear, delete, and list module configurations");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.then(ConfigCommand.literal("save").then(ConfigCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(OyVey.configManager.listNamed(), suggestions)).executes(ctx -> OyVey.configManager.saveNamed(StringArgumentType.getString((CommandContext)ctx, (String)"name")) ? this.success("Saved config {green}%s", StringArgumentType.getString((CommandContext)ctx, (String)"name")) : this.fail("Invalid or unavailable config name", new Object[0]))));
        builder.then(ConfigCommand.literal("load").then(ConfigCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(OyVey.configManager.listNamed(), suggestions)).executes(ctx -> OyVey.configManager.loadNamed(StringArgumentType.getString((CommandContext)ctx, (String)"name")) ? this.success("Loaded config {green}%s", StringArgumentType.getString((CommandContext)ctx, (String)"name")) : this.fail("Config not found or invalid", new Object[0]))));
        builder.then(ConfigCommand.literal("del").then(ConfigCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(OyVey.configManager.listNamed(), suggestions)).executes(ctx -> OyVey.configManager.deleteNamed(StringArgumentType.getString((CommandContext)ctx, (String)"name")) ? this.success("Deleted config {green}%s", StringArgumentType.getString((CommandContext)ctx, (String)"name")) : this.fail("Config not found or could not be deleted", new Object[0]))));
        builder.then(ConfigCommand.literal("delete").then(ConfigCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(OyVey.configManager.listNamed(), suggestions)).executes(ctx -> OyVey.configManager.deleteNamed(StringArgumentType.getString((CommandContext)ctx, (String)"name")) ? this.success("Deleted config {green}%s", StringArgumentType.getString((CommandContext)ctx, (String)"name")) : this.fail("Config not found or could not be deleted", new Object[0]))));
        builder.then(ConfigCommand.literal("list").executes(ctx -> {
            List<String> names = OyVey.configManager.listNamed();
            if (names.isEmpty()) {
                return this.success("No saved configs", new Object[0]);
            }
            return this.success("Configs: {green}%s", String.join((CharSequence)", ", names));
        }));
        builder.then(ConfigCommand.literal("clear").executes(ctx -> OyVey.configManager.clearLiveConfig() ? this.success("Cleared current config: all modules disabled and reset to defaults. Saved configs are untouched", new Object[0]) : this.fail("Failed to clear config", new Object[0])));
        builder.then(ConfigCommand.literal("folder").executes(ctx -> {
            Path path = FabricLoader.getInstance().getGameDir().resolve("lalahack");
            try {
                Runtime.getRuntime().exec(new String[]{"explorer", path.toAbsolutePath().toString()});
            }
            catch (Exception e) {
                return this.fail("\u65e0\u6cd5\u6253\u5f00\u914d\u7f6e\u6587\u4ef6\u5939", new Object[0]);
            }
            return this.success("\u5df2\u6253\u5f00\u914d\u7f6e\u6587\u4ef6\u5939", new Object[0]);
        }));
    }
}

