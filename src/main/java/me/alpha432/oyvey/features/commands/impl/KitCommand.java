/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.class_7923
 */
package me.alpha432.oyvey.features.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.List;
import java.util.stream.Stream;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import me.alpha432.oyvey.manager.CommandManager;
import net.minecraft.class_7923;

public class KitCommand
extends Command {
    public KitCommand() {
        super(new String[]{"kit"});
        this.setDescription("Create, remove, and list AutoRegear kits");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.then(KitCommand.literal("list").executes(ctx -> this.listKits()));
        builder.then(KitCommand.literal("create").then(KitCommand.argument("name", StringArgumentType.word()).executes(ctx -> this.createKit(StringArgumentType.getString((CommandContext)ctx, (String)"name")))));
        builder.then(KitCommand.literal("add").then(KitCommand.argument("name", StringArgumentType.word()).executes(ctx -> this.createKit(StringArgumentType.getString((CommandContext)ctx, (String)"name")))));
        builder.then(KitCommand.literal("delete").then(KitCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(KitCommand.listNames(), suggestions)).executes(ctx -> this.deleteKit(StringArgumentType.getString((CommandContext)ctx, (String)"name")))));
        builder.then(KitCommand.literal("del").then(KitCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(KitCommand.listNames(), suggestions)).executes(ctx -> this.deleteKit(StringArgumentType.getString((CommandContext)ctx, (String)"name")))));
        builder.then(KitCommand.literal("remove").then(KitCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(KitCommand.listNames(), suggestions)).executes(ctx -> this.deleteKit(StringArgumentType.getString((CommandContext)ctx, (String)"name")))));
    }

    private int listKits() {
        List<String> names = KitCommand.listNames();
        return names.isEmpty() ? this.success("No kits found. Create one with {green}kit create <name>{reset}.", new Object[0]) : this.success("Saved kits: {green}%s", String.join((CharSequence)", ", names));
    }

    private int createKit(String name) {
        if (KitCommand.mc.field_1724 == null) {
            return this.fail("You must be in-game to create a kit", new Object[0]);
        }
        Path path = AutoRegearModule.getKitPath(name);
        if (path == null) {
            return this.fail("Invalid kit name", new Object[0]);
        }
        try {
            Files.createDirectories(AutoRegearModule.getKitsDirectory(), new FileAttribute[0]);
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8, new OpenOption[0]);){
                for (int slot = 0; slot < 40; ++slot) {
                    writer.write(slot + ":" + String.valueOf(class_7923.field_41178.method_10221(KitCommand.mc.field_1724.method_31548().method_5438(slot).method_7909())));
                    writer.newLine();
                }
            }
            return this.success("Kit {green}%s{reset} created", name);
        }
        catch (Exception exception) {
            return this.fail("Failed to create kit %s", name);
        }
    }

    private int deleteKit(String name) {
        Path path = AutoRegearModule.getKitPath(name);
        if (path == null) {
            return this.fail("Invalid kit name", new Object[0]);
        }
        try {
            return Files.deleteIfExists(path) ? this.success("Kit {green}%s{reset} removed", name) : this.fail("Kit %s not found", name);
        }
        catch (Exception exception) {
            return this.fail("Could not remove kit %s", name);
        }
    }

    private static List<String> listNames() {
        Path directory = AutoRegearModule.getKitsDirectory();
        if (!Files.isDirectory(directory)) return List.of();
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".kit"))
                    .map(path -> path.getFileName().toString().replaceFirst("\\.kit$", "")).sorted().toList();
        } catch (Exception exception) {
            return List.of();
        }
    }
}
