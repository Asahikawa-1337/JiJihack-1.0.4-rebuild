/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Iterables
 *  com.mojang.brigadier.ParseResults
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.context.ParsedCommandNode
 *  net.minecraft.class_2558
 *  net.minecraft.class_2558$class_10610
 *  net.minecraft.class_2561
 *  net.minecraft.class_2564
 *  net.minecraft.class_5250
 */
package me.alpha432.oyvey.features.commands.impl;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.commands.argument.CommandArgumentType;
import me.alpha432.oyvey.features.commands.argument.NumberArgumentType;
import me.alpha432.oyvey.manager.CommandManager;
import me.alpha432.oyvey.util.TextUtil;
import me.alpha432.oyvey.util.chat.ChatUtil;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2564;
import net.minecraft.class_5250;

public class HelpCommand
extends Command {
    private static final int ITEMS_PER_PAGE = 5;

    public HelpCommand() {
        super("help", "commands", "h", "cmds");
        this.setDescription("Displays all executable commands and additional information");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        ((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.then(HelpCommand.argument("page", NumberArgumentType.number(Integer.class)).executes(ctx -> this.helpCommands((CommandContext<CommandManager>)ctx, NumberArgumentType.get(Integer.class, ctx, "page"))))).then(HelpCommand.argument("command_name", CommandArgumentType.command()).executes(this::helpSpecific))).executes(ctx -> this.helpCommands((CommandContext<CommandManager>)ctx, 1));
    }

    private int helpSpecific(CommandContext<CommandManager> ctx) {
        Command command = CommandArgumentType.getCommand(ctx, "command_name");
        class_5250 text = class_2561.method_43473();
        text.method_10852((class_2561)ChatUtil.withPrefix("Usages for %s:\n", command.getName()));
        ParseResults results = ((CommandManager)ctx.getSource()).getDispatcher().parse(command.getName(), (CommandManager)ctx.getSource());
        if (results.getContext().getNodes().isEmpty()) {
            text.method_10852((class_2561)ChatUtil.withPrefix("No usages available"));
        } else {
            Map<?, String> smartUsages = ((CommandManager)ctx.getSource()).getDispatcher().getSmartUsage(((ParsedCommandNode)Iterables.getLast((Iterable)results.getContext().getNodes())).getNode(), (CommandManager)ctx.getSource());
            ArrayList<class_5250> usages = new ArrayList<class_5250>();
            for (String usage : smartUsages.values()) {
                usages.add(TextUtil.text("   {gray}.%s %s", command.getName(), usage));
            }
            text.method_10852(class_2564.method_37112(usages, (class_2561)class_2561.method_43470((String)"\n")));
        }
        ChatUtil.sendClientSideMessage((class_2561)text, MessageSignatures.GENERAL);
        return this.success();
    }

    private int helpCommands(CommandContext<CommandManager> ctx, int page) {
        int pageIndex = page;
        List<Command> commands = ((CommandManager)ctx.getSource()).getCommands().stream().filter(Command::isShown).toList();
        int pages = (int)Math.ceil((double)commands.size() / 5.0);
        if (pageIndex > pages) {
            pageIndex = 1;
        }
        List<Command> paginated = commands.subList((pageIndex - 1) * 5, Math.min(commands.size(), pageIndex * 5));
        class_5250 text = class_2561.method_43473();
        text.method_10852((class_2561)ChatUtil.withPrefix("Commands (%s): \n", commands.size()));
        for (Command command : paginated) {
            String aliases = String.join((CharSequence)", ", command.getAliases());
            String description = command.getDescription();
            text.method_10852((class_2561)ChatUtil.withPrefix("{dark_gray} %s: {reset}\n   %s\n", aliases, description));
        }
        text.method_10852(HelpCommand.buildPages(pageIndex, pages));
        ChatUtil.sendClientSideMessage((class_2561)text, MessageSignatures.GENERAL);
        return this.success();
    }

    private static class_2561 buildPages(int index, int pages) {
        boolean hasPages;
        String command = OyVey.commandManager.getCommandPrefix() + "help ";
        class_5250 text = ChatUtil.prefix();
        boolean bl = hasPages = pages > 1;
        if (hasPages && index != 1) {
            text.method_10852(HelpCommand.suggest(class_2561.method_43470((String)" <"), command + (index - 1)));
        }
        text.method_10852((class_2561)TextUtil.text(" Page %d/%d", index, pages));
        if (hasPages && index != pages) {
            text.method_10852(HelpCommand.suggest(class_2561.method_43470((String)" > "), command + (index + 1)));
        }
        return text;
    }

    private static class_2561 suggest(class_5250 component, String command) {
        return component.method_27694(s -> s.method_10958((class_2558)new class_2558.class_10610(command.formatted(new Object[0]))));
    }
}

