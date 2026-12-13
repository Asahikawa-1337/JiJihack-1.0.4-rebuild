/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.ImmutableStringReader
 *  com.mojang.brigadier.StringReader
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandExceptionType
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.brigadier.suggestion.Suggestions
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 */
package me.alpha432.oyvey.features.commands.argument;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.CommandExceptions;

public final class CommandArgumentType
implements ArgumentType<Command>,
CommandExceptionType {
    public Command parse(StringReader reader) throws CommandSyntaxException {
        String value = reader.readString().toLowerCase();
        for (String alias : OyVey.commandManager.getCommandAliases()) {
            if (!value.equalsIgnoreCase(alias)) continue;
            return OyVey.commandManager.getCommand(alias);
        }
        throw CommandExceptions.invalidArgument("Invalid command", new Object[0]).createWithContext((ImmutableStringReader)reader);
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ArgumentSuggestions.suggest(OyVey.commandManager.getCommandAliases(), builder);
    }

    public static Command getCommand(CommandContext<?> ctx, String name) {
        return (Command)ctx.getArgument(name, Command.class);
    }

    public static CommandArgumentType command() {
        return new CommandArgumentType();
    }
}

