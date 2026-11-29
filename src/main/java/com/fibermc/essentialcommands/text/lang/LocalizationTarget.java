package com.fibermc.essentialcommands.text.lang;

import org.jetbrains.annotations.Nullable;

import net.minecraft.server.level.ServerPlayer;

/** NeoForge port: replaces Server Translations API's LocalizationTarget. */
@FunctionalInterface
public interface LocalizationTarget {
    @Nullable String getLanguageCode();

    /** Follows the language the player's client reports (read each time, so changes apply at once). */
    static LocalizationTarget of(ServerPlayer player) {
        return () -> player.clientInformation().language();
    }
}
