package com.fibermc.essentialcommands.commands;

import com.fibermc.essentialcommands.playerdata.PlayerData;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import dev.jpcode.eccore.util.SimpleTagParser;

import static com.fibermc.essentialcommands.EssentialCommands.CONFIG;

public final class MotdCommand {
    private MotdCommand() {}

    public static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        exec(player);
        return 0;
    }

    public static void exec(ServerPlayer player) {
        player.createCommandSourceStack().sendSuccess(
            () -> SimpleTagParser.parse(fillPlaceholders(CONFIG.MOTD, player)),
            false
        );
    }

    /**
     * NeoForge port: Placeholder API is Fabric only, so the most common placeholders are filled in here:
     * %player:name%, %player:displayname%, %server:online%, %server:max_players%, %server:motd%,
     * %essential_commands:nickname%.
     */
    private static String fillPlaceholders(String text, ServerPlayer player) {
        if (text == null || text.indexOf('%') < 0) {
            return text == null ? "" : text;
        }
        MinecraftServer server = player.level().getServer();
        String nickname;
        try {
            var full = PlayerData.access(player).getFullNickname();
            nickname = full == null ? player.getName().getString() : full.getString();
        } catch (Exception e) {
            nickname = player.getName().getString();
        }
        return text
            .replace("%player:name%", player.getName().getString())
            .replace("%player:displayname%", player.getDisplayName().getString())
            .replace("%essential_commands:nickname%", nickname)
            .replace("%server:online%", String.valueOf(server.getPlayerCount()))
            .replace("%server:max_players%", String.valueOf(server.getMaxPlayers()))
            .replace("%server:motd%", server.getMotd());
    }
}
