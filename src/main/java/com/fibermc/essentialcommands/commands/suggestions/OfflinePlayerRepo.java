package com.fibermc.essentialcommands.commands.suggestions;

import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.mojang.authlib.GameProfile;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;

/** 1.21.1 backport: GameProfile instead of NameAndId, profile cache lookup, PlayerList#load. */
public class OfflinePlayerRepo {

    private final HashMap<String, GameProfile> gameProfileCache = new HashMap<>();
    private final MinecraftServer server;

    public OfflinePlayerRepo(MinecraftServer server) {
        this.server = server;
    }

    public CompletableFuture<ServerPlayer> getOfflinePlayerByNameAsync(String playerName) {
        return getGameProfile(playerName)
            .handle(((gameProfile, throwable) -> gameProfile == null ? null : gameProfile.map(this::getOfflinePlayer).orElse(null)));
    }

    public ServerPlayer getOfflinePlayer(GameProfile playerProfile) {
        var player = new ServerPlayer(
            server,
            server.overworld(),
            new GameProfile(playerProfile.getId(), playerProfile.getName()),
            ClientInformation.createDefault());

        server.getPlayerList().load(player);

        return player;
    }

    public CompletableFuture<Optional<GameProfile>> getGameProfile(String playerName) {
        var profile = gameProfileCache.get(playerName);
        if (profile != null) {
            return CompletableFuture.completedFuture(Optional.of(profile));
        }
        return requestGameProfile(playerName)
            .whenComplete((gameProfile, err) -> {
                if (gameProfile != null) {
                    gameProfile.ifPresent(p -> gameProfileCache.put(p.getName(), p));
                }
            });
    }

    private final ExecutorService gameProfileExecutor = Executors.newVirtualThreadPerTaskExecutor();

    private CompletableFuture<Optional<GameProfile>> requestGameProfile(String playerName) {
        CompletableFuture<Optional<GameProfile>> completable = new CompletableFuture<>();

        gameProfileExecutor.execute(() -> {
            try {
                var cache = server.getProfileCache();
                completable.complete(cache == null ? Optional.empty() : cache.get(playerName));
            } catch (Exception ex) {
                completable.completeExceptionally(ex);
            }
        });

        return completable;
    }
}
