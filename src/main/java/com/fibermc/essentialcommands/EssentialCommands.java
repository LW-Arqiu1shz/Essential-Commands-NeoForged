package com.fibermc.essentialcommands;

import java.io.IOException;
import java.nio.file.Path;

import com.fibermc.essentialcommands.ability.Pal;
import com.fibermc.essentialcommands.commands.RulesCommand;
import com.fibermc.essentialcommands.config.EssentialCommandsConfig;
import com.fibermc.essentialcommands.config.EssentialCommandsConfigSnapshot;
import com.fibermc.essentialcommands.playerdata.PlayerDataManager;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import dev.jpcode.eccore.util.TimeUtil;

/** NeoForge port of Essential Commands (originally a Fabric mod by John Paul R.). */
@Mod(EssentialCommands.MOD_ID)
public final class EssentialCommands {
    public static final String MOD_ID = "essential_commands";
    @SuppressWarnings("checkstyle:StaticVariableName")
    public static String MOD_NAME = "Essential Commands NeoForged";
    @SuppressWarnings("checkstyle:StaticVariableName")
    public static String MOD_VERSION = "unknown";
    public static final Logger LOGGER = LogManager.getLogger("EssentialCommands");
    public static final EssentialCommandsConfig BACKING_CONFIG = new EssentialCommandsConfig(
        FMLPaths.CONFIGDIR.get().resolve("EssentialCommands.properties"),
        "Essential Commands Config",
        "https://github.com/John-Paul-R/Essential-Commands/wiki/Config-Documentation"
    );
    @SuppressWarnings("checkstyle:StaticVariableName")
    public static EssentialCommandsConfigSnapshot CONFIG = EssentialCommandsConfigSnapshot.create(BACKING_CONFIG);
    /** Melius Vanish is Fabric only; always false on NeoForge. */
    public static final boolean VANISH_PRESENT = false;

    public static void log(Level level, String message, Object... args) {
        final String logPrefix = "[EssentialCommands]: ";
        LOGGER.log(level, logPrefix.concat(message), args);
    }

    public static void refreshConfigSnapshot() {
        CONFIG = EssentialCommandsConfigSnapshot.create(BACKING_CONFIG);
    }

    public EssentialCommands(IEventBus modBus, ModContainer container) {
        MOD_NAME = container.getModInfo().getDisplayName();
        MOD_VERSION = container.getModInfo().getVersion().toString();

        log(Level.INFO, "Mod Load Initiated.");

        BACKING_CONFIG.registerLoadHandler((backingConfig) -> CONFIG = EssentialCommandsConfigSnapshot.create(backingConfig));
        BACKING_CONFIG.loadOrCreateProperties();

        ECAbilitySources.init();

        ManagerLocator managers = ManagerLocator.getInstance();
        managers.init();

        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener((ServerStartingEvent event) -> {
            var server = event.getServer();
            TimeUtil.init(server);
            managers.onServerStart(server);
            ECPerms.init(); // ECPerms must start after WorldDataManager at present (for warps).

            if (CONFIG.ENABLE_RULES) {
                try {
                    RulesCommand.reload(server);
                } catch (IOException e) {
                    LOGGER.error("An error occurred while loading EssentialCommands rules file.");
                    e.printStackTrace();
                }
            }
        });
        bus.addListener((ServerStartedEvent event) -> managers.onServerStarted(event.getServer()));
        bus.addListener((RegisterCommandsEvent event) ->
            EssentialCommandRegistry.register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection()));
        bus.addListener((ServerTickEvent.Post event) -> PlayerDataManager.getInstance().tick(event.getServer()));

        bus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Pal.refreshAll(player);
                PlayerDataManager.handleSendMotdForGameJoin(player);
            }
        });
        // Flight / invulnerability from /fly, /invuln, AFK and /sleep survive respawn and game mode changes.
        bus.addListener((PlayerEvent.Clone event) -> {
            if (event.getOriginal() instanceof ServerPlayer from && event.getEntity() instanceof ServerPlayer to) {
                Pal.copy(from, to);
            }
        });
        // 1.21.1 backport: respawn at the EC spawn (newer versions do this with a PlayerList mixin).
        bus.addListener((PlayerRespawnPositionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer oldPlayer) {
                PlayerDataManager.handleRespawnAtEcSpawn(oldPlayer, (spawnLoc) -> {
                    var targetWorld = oldPlayer.server.getLevel(spawnLoc.dim());
                    if (targetWorld != null) {
                        event.setDimensionTransition(new DimensionTransition(
                            targetWorld, spawnLoc.pos(), Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
                    }
                });
            }
        });
        bus.addListener((PlayerEvent.PlayerRespawnEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Pal.refreshAll(player);
            }
        });
        bus.addListener((PlayerEvent.PlayerChangeGameModeEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                player.level().getServer().execute(() -> Pal.refreshAll(player));
            }
        });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Pal.refreshAll(player);
            }
        });

        log(Level.INFO, "Mod Load Complete.");
    }
}
