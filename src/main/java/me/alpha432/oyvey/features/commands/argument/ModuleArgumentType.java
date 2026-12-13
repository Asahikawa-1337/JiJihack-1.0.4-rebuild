/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.ImmutableStringReader
 *  com.mojang.brigadier.StringReader
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.brigadier.suggestion.Suggestions
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 */
package me.alpha432.oyvey.features.commands.argument;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.CommandExceptions;
import me.alpha432.oyvey.features.modules.Module;

public record ModuleArgumentType(boolean fullName) implements ArgumentType<Module>
{
    public Module parse(StringReader reader) throws CommandSyntaxException {
        String value = reader.readString().toLowerCase();
        for (Module module : OyVey.moduleManager.getModules()) {
            if (!value.equalsIgnoreCase(module.getName()) && !module.getName().startsWith(value)) continue;
            return module;
        }
        throw CommandExceptions.invalidArgument("Invalid module", new Object[0]).createWithContext((ImmutableStringReader)reader);
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ArgumentSuggestions.suggest(OyVey.moduleManager.getModules(), Feature::getName, builder);
    }

    public static ModuleArgumentType module() {
        return ModuleArgumentType.module(false);
    }

    public static ModuleArgumentType module(boolean fullName) {
        return new ModuleArgumentType(fullName);
    }

    public static Module getModule(CommandContext<?> ctx, String name) {
        return (Module)ctx.getArgument(name, Module.class);
    }
}

