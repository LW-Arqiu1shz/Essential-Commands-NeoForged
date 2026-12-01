package com.fibermc.essentialcommands.events;

import net.minecraft.server.level.ServerPlayer;

import com.fibermc.essentialcommands.events.Event;
import com.fibermc.essentialcommands.events.EventFactory;

public interface PlayerRespawnCallback {
    Event<PlayerRespawnCallback> EVENT = EventFactory.createArrayBacked(PlayerRespawnCallback.class,
        (listeners) -> (oldPlayer, newPlayer) -> {
            for (PlayerRespawnCallback event : listeners) {
                event.onPlayerRespawn(oldPlayer, newPlayer);
            }
        });

    void onPlayerRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer);
}
