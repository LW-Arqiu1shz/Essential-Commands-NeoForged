package com.fibermc.essentialcommands.events;

import net.minecraft.server.level.ServerPlayer;

import com.fibermc.essentialcommands.events.Event;
import com.fibermc.essentialcommands.events.EventFactory;

public interface PlayerLeaveCallback {
    Event<PlayerLeaveCallback> EVENT = EventFactory.createArrayBacked(PlayerLeaveCallback.class,
        (listeners) -> (player) -> {
            for (PlayerLeaveCallback event : listeners) {
                event.onPlayerLeave(player);
            }
    });

    void onPlayerLeave(ServerPlayer player);

}
