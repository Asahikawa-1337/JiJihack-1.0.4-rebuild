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
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.CommandExceptions;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.util.KeyboardUtil;

public final class KeybindArgumentType
implements ArgumentType<Bind> {
    private static final List<String> EXAMPLES = List.of("A", "RIGHT_SHIFT", "MOUSE0");

    public Bind parse(StringReader reader) throws CommandSyntaxException {
        String input = reader.readString();
        Bind bind = KeyboardUtil.getBind(input);
        if (bind == null) {
            throw CommandExceptions.invalidArgument("Invalid key name", new Object[0]).createWithContext((ImmutableStringReader)reader);
        }
        return bind;
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ArgumentSuggestions.suggest(KeyboardUtil.iterateKeys(), builder);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static KeybindArgumentType keybind() {
        return new KeybindArgumentType();
    }
}

