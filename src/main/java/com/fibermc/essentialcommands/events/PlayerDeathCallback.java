package com.fibermc.essentialcommands.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

import com.fibermc.essentialcommands.events.Event;
import com.fibermc.essentialcommands.events.EventFactory;

public interface PlayerDeathCallback {
    Event<PlayerDeathCallback> EVENT = EventFactory.createArrayBacked(PlayerDeathCallback.class,
        (listeners) -> (player, damageSource) -> {
            for (PlayerDeathCallback event : listeners) {
                event.onDeath(player, damageSource);
            }
        });

    void onDeath(ServerPlayer playerEntity, DamageSource damageSource);
}
