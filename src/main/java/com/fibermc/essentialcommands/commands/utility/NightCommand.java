package com.fibermc.essentialcommands.commands.utility;

import com.fibermc.essentialcommands.playerdata.PlayerData;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;

public class NightCommand implements Command<CommandSourceStack> {
    /** Time of day this command moves to (same value as vanilla `/time set night`). */
    private static final long TARGET_TIME_OF_DAY = 13000L;

    @Override
    public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        PlayerData playerData = PlayerData.accessFromContextOrThrow(context);
        ServerLevel level = source.getPlayerOrException().serverLevel();

        if (level.dimensionType().hasFixedTime()) {
            playerData.sendCommandError("generic.level.no_clock");
            return -2;
        }

        if (level.isNight()) {
            playerData.sendCommandFeedback("cmd.night.error.already_nighttime");
            return -1;
        }

        // 1.21.1 backport: move forward to the next night (like sleeping), applied to every level like /time set.
        long time = level.getDayTime();
        long target = time - Math.floorMod(time, 24000L) + TARGET_TIME_OF_DAY;
        if (target <= time) {
            target += 24000L;
        }
        for (ServerLevel serverLevel : level.getServer().getAllLevels()) {
            serverLevel.setDayTime(target);
        }
        playerData.sendCommandFeedback("cmd.night.feedback");
        return 1;
    }
}
