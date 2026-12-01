package com.fibermc.essentialcommands.mixin;

import java.util.Optional;

import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import com.fibermc.essentialcommands.types.MinecraftLocation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;

/**
 * 1.21.1 backport of PrepareSpawnTaskMixin (that task only exists in newer versions):
 * on a player's first join (no saved player data), put them at the Essential Commands spawn if configured.
 */
@Mixin(PlayerList.class)
public abstract class PlayerListFirstJoinSpawnMixin {
    @SuppressWarnings({"checkstyle:MethodName"})
    @Inject(
        method = "placeNewPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;setServerLevel(Lnet/minecraft/server/level/ServerLevel;)V",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    public void onPlaceNewPlayer_firstConnect_spawnPositionOverride(
        Connection connection, ServerPlayer serverPlayerEntity, CommonListenerCookie clientData, CallbackInfo ci,
        @Local(ordinal = 0) Optional<CompoundTag> playerNbt
    ) {
        if (playerNbt.isPresent()) {
            // player data existed, definitely isn't first join
            return;
        }

        final MinecraftLocation[] location = new MinecraftLocation[1];
        PlayerDataManager.handleRespawnAtEcSpawn(null, (spawnPos) -> {
            location[0] = spawnPos;
        });

        if (location[0] == null) {
            // EC respawner doesn't want the player on EC spawn
            return;
        }

        var pos = location[0];
        ServerLevel level = serverPlayerEntity.server.getLevel(pos.dim());
        if (level == null) {
            return;
        }
        serverPlayerEntity.setServerLevel(level);
        serverPlayerEntity.moveTo(pos.pos().x, pos.pos().y, pos.pos().z, pos.headYaw(), pos.pitch());
    }
}
