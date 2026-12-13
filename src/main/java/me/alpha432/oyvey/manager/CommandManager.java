/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package me.alpha432.oyvey.manager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.commands.impl.BindCommand;
import me.alpha432.oyvey.features.commands.impl.BindListCommand;
import me.alpha432.oyvey.features.commands.impl.ConfigCommand;
import me.alpha432.oyvey.features.commands.impl.DrawnCommand;
import me.alpha432.oyvey.features.commands.impl.FakePlayerCommand;
import me.alpha432.oyvey.features.commands.impl.FriendCommand;
import me.alpha432.oyvey.features.commands.impl.HelpCommand;
import me.alpha432.oyvey.features.commands.impl.HoprcCommand;
import me.alpha432.oyvey.features.commands.impl.KitCommand;
import me.alpha432.oyvey.features.commands.impl.MapBuildCommand;
import me.alpha432.oyvey.features.commands.impl.PrefixCommand;
import me.alpha432.oyvey.features.commands.impl.ResetGuiCommand;
import me.alpha432.oyvey.features.commands.impl.ToggleCommand;
import me.alpha432.oyvey.util.traits.Jsonable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandManager
extends Feature
implements Jsonable {
    private static final Logger LOGGER = LogManager.getLogger((String)"Commands");
    private final CommandDispatcher<CommandManager> dispatcher = new CommandDispatcher();
    private final Map<String, Command> commandAliasMap = new LinkedHashMap<String, Command>();
    private final List<Command> commandList = new LinkedList<Command>();
    private String commandPrefix = ".";

    public CommandManager() {
        super("Commands");
    }

    public void init() {
        this.register(new BindCommand());
        this.register(new ConfigCommand());
        this.register(new DrawnCommand());
        this.register(new FakePlayerCommand());
        this.register(new FriendCommand());
        this.register(new HelpCommand());
        this.register(new BindListCommand());
        this.register(new HoprcCommand());
        this.register(new KitCommand());
        this.register(new PrefixCommand());
        this.register(new ResetGuiCommand());
        this.register(new ToggleCommand());
        this.register(new MapBuildCommand());
        LOGGER.info("Registered {} commands", (Object)this.commandList.size());
        OyVey.configManager.addConfig(this);
    }

    public void onChatSent(String message) {
        try {
            int result = this.dispatcher.execute(message.substring(this.commandPrefix.length()).trim(), this);
            if (result == 0) {
                Command.sendMessage("{red} Failed to execute command", MessageSignatures.SUCCESS);
            }
        }
        catch (CommandSyntaxException e) {
            LOGGER.error("Failed to execute command", (Throwable)e);
            Command.sendMessage("{red} %s", MessageSignatures.GENERAL, e.getMessage());
        }
    }

    public void register(Command command) {
        this.commandList.add(command);
        for (String alias : command.getAliases()) {
            this.commandAliasMap.put(alias, command);
            LiteralArgumentBuilder<CommandManager> builder = Command.literal(alias);
            command.createArgumentBuilder(builder);
            this.dispatcher.register(builder);
        }
    }

    public void setCommandPrefix(String commandPrefix) {
        this.commandPrefix = commandPrefix;
    }

    public String getCommandPrefix() {
        return this.commandPrefix;
    }

    public Command getCommand(String alias) {
        return this.commandAliasMap.get(alias);
    }

    public Set<String> getCommandAliases() {
        return this.commandAliasMap.keySet();
    }

    public List<Command> getCommands() {
        return this.commandList;
    }

    public CommandDispatcher<CommandManager> getDispatcher() {
        return this.dispatcher;
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("prefix", this.commandPrefix);
        Command command = this.getCommand("hoprc");
        if (command instanceof HoprcCommand) {
            HoprcCommand hoprc = (HoprcCommand)command;
            JsonObject hoprcObject = new JsonObject();
            hoprcObject.addProperty("enabled", Boolean.valueOf(hoprc.isEnabledState()));
            hoprcObject.addProperty("check", Boolean.valueOf(hoprc.isCheckEnabled()));
            object.add("hoprc", (JsonElement)hoprcObject);
        }
        return object;
    }

    @Override
    public void fromJson(JsonElement element) {
        Command command;
        if (element == null || !element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        if (object.has("prefix")) {
            this.setCommandPrefix(object.get("prefix").getAsString());
        }
        if (object.has("hoprc") && object.get("hoprc").isJsonObject() && (command = this.getCommand("hoprc")) instanceof HoprcCommand) {
            HoprcCommand hoprc = (HoprcCommand)command;
            JsonObject hoprcObject = object.getAsJsonObject("hoprc");
            boolean enabled = hoprcObject.has("enabled") && hoprcObject.get("enabled").getAsBoolean();
            boolean check = !hoprcObject.has("check") || hoprcObject.get("check").getAsBoolean();
            hoprc.restoreState(enabled, check);
        }
    }

    @Override
    public String getFileName() {
        return "commands.json";
    }
}

