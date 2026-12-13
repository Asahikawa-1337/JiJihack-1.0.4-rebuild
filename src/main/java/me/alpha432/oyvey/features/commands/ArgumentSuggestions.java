/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.suggestion.Suggestions
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 */
package me.alpha432.oyvey.features.commands;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;

public final class ArgumentSuggestions {
    public static CompletableFuture<Suggestions> suggest(Stream<String> stream, SuggestionsBuilder builder) {
        return ArgumentSuggestions.suggest(stream.toList(), x -> x, builder);
    }

    public static CompletableFuture<Suggestions> suggest(Iterable<String> iterable, SuggestionsBuilder builder) {
        return ArgumentSuggestions.suggest(iterable, x -> x, builder);
    }

    public static <T> CompletableFuture<Suggestions> suggest(Iterable<T> iterable, Function<T, String> map, SuggestionsBuilder builder) {
        String target;
        String remaining = builder.getRemainingLowerCase();
        for (T t : iterable) {
            target = map.apply(t).toLowerCase(Locale.ROOT);
            if (!target.equals(remaining)) continue;
            builder.suggest(target);
            return builder.buildFuture();
        }
        for (T t : iterable) {
            target = map.apply(t).toLowerCase(Locale.ROOT);
            if (!target.contains(remaining)) continue;
            builder.suggest(target);
        }
        return builder.buildFuture();
    }
}

