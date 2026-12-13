/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.suggestion.Suggestions
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 *  net.minecraft.class_1297
 */
package me.alpha432.oyvey.features.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.modules.hud.TextRadarHudModule;
import me.alpha432.oyvey.features.modules.misc.FriendModule;
import me.alpha432.oyvey.manager.CommandManager;
import net.minecraft.class_1297;

public class FriendCommand
extends Command {
    public FriendCommand() {
        super("friend", "friends", "f");
        this.setDescription("Manages your friends list");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.then(FriendCommand.literal("list").executes(ctx -> {
            List<String> friends = OyVey.friendManager.getFriends();
            if (friends.isEmpty()) {
                return this.success("You have no friends :(", new Object[0]);
            }
            StringJoiner joiner = new StringJoiner(",");
            friends.forEach(joiner::add);
            return this.success("Friends (%s): %s", friends.size(), joiner);
        }))).then(FriendCommand.literal("clear").executes(ctx -> {
            OyVey.friendManager.clearFriends();
            return this.success("Cleared friends list", new Object[0]);
        }))).then(FriendCommand.literal("save").then(FriendCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(OyVey.configManager.listFriendNamed(), suggestions)).executes(ctx -> {
            String name = StringArgumentType.getString((CommandContext)ctx, (String)"name");
            return OyVey.configManager.saveFriendNamed(name) ? this.success("Saved friend list as {green}%s{reset}", name) : this.fail("Invalid or unavailable friend list name", new Object[0]);
        })))).then(FriendCommand.literal("load").then(FriendCommand.argument("name", StringArgumentType.word()).suggests((ctx, suggestions) -> ArgumentSuggestions.suggest(OyVey.configManager.listFriendNamed(), suggestions)).executes(ctx -> {
            String name = StringArgumentType.getString((CommandContext)ctx, (String)"name");
            return OyVey.configManager.loadFriendNamed(name) ? this.success("Loaded friend list {green}%s{reset} into DefaultFriend", name) : this.fail("Friend list not found or invalid", new Object[0]);
        })))).then(FriendCommand.literal("add").then(FriendCommand.argument("username", StringArgumentType.greedyString()).suggests((ctx, suggestions) -> this.suggestNearbyPlayers(suggestions)).executes(ctx -> {
            String username = StringArgumentType.getString((CommandContext)ctx, (String)"username");
            if (OyVey.friendManager.isFriend(username)) {
                return this.success("{green} %s {reset} is already on your friends list.", username);
            }
            if (OyVey.friendManager.addFriend(username)) {
                FriendModule.sendAddedFriendMessage(username);
            }
            return this.success("Added {green} %s {reset} to your friends list", username);
        })))).then(FriendCommand.literal("remove").then(FriendCommand.argument("username", StringArgumentType.greedyString()).suggests((ctx, suggestions) -> this.suggestNearbyPlayers(suggestions)).executes(ctx -> {
            String username = StringArgumentType.getString((CommandContext)ctx, (String)"username");
            if (!OyVey.friendManager.isFriend(username)) {
                return this.success("{green} %s {reset} is not on your friends list.", username);
            }
            OyVey.friendManager.removeFriend(username);
            return this.success("Removed {green} %s {reset} from your friends list", username);
        })));
    }

    private CompletableFuture<Suggestions> suggestNearbyPlayers(SuggestionsBuilder suggestions) {
        if (FriendCommand.mc.field_1724 == null || FriendCommand.mc.field_1687 == null) {
            return suggestions.buildFuture();
        }
        String remaining = suggestions.getRemainingLowerCase();
        TextRadarHudModule radar = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(TextRadarHudModule.class);
        double range = radar == null ? 64.0 : radar.range.getValue();
        double rangeSqr = range * range;
        FriendCommand.mc.field_1687.method_18456().stream().filter(player -> player != FriendCommand.mc.field_1724).filter(player -> FriendCommand.mc.field_1724.method_5858((class_1297)player) <= rangeSqr).map(player -> player.method_7334().name()).filter(name -> name.toLowerCase(Locale.ROOT).contains(remaining)).sorted(String.CASE_INSENSITIVE_ORDER).forEach(arg_0 -> ((SuggestionsBuilder)suggestions).suggest(arg_0));
        return suggestions.buildFuture();
    }
}

