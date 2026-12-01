package com.fibermc.essentialcommands;


import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import static com.fibermc.essentialcommands.EssentialCommands.CONFIG;

public final class ECPerms {
    private ECPerms() {}

    //`essentialcommands.<command>.<subcommand>`
//            `essentialcommands.<command>.*`
    @SuppressWarnings({"checkstyle:constantname", "checkstyle:staticvariablename"})
    public static final class Registry {
        public static final ResourceLocation tpa = of("tpa");
        public static final ResourceLocation tpahere = of("tpahere");
        public static final ResourceLocation tpaccept = of("tpaccept");
        public static final ResourceLocation tpdeny = of("tpdeny");
        public static final ResourceLocation tptoggle = of("tptoggle");
        public static final ResourceLocation home_set = of("home.set");
        public static final ResourceLocation home_tp = of("home.tp");
        public static final ResourceLocation home_tp_others = of("home_tp_others");
        public static final ResourceLocation home_delete = of("home.delete");
        public static final ResourceLocation warp_set = of("warp.set");
        public static final ResourceLocation warp_tp = of("warp.tp");
        public static final ResourceLocation warp_delete = of("warp.delete");
        public static final ResourceLocation warp_tp_named = of("warp.tp_named");
        public static final ResourceLocation warp_tp_others = of("warp_tp_others");
        public static final ResourceLocation back = of("back");
        public static final ResourceLocation spawn_tp = of("spawn.tp");
        public static final ResourceLocation spawn_set = of("spawn.set");
        public static final ResourceLocation nickname_self = of("nickname.self");
        public static final ResourceLocation nickname_others = of("nickname.others");
        public static final ResourceLocation nickname_reveal = of("nickname.reveal");
        public static final ResourceLocation nickname_style_color = of("nickname.style.color");
        public static final ResourceLocation nickname_style_fancy = of("nickname.style.fancy");
        public static final ResourceLocation nickname_style_hover = of("nickname.style.hover");
        public static final ResourceLocation nickname_style_click = of("nickname.style.click");
        public static final ResourceLocation nickname_selector_and_ctx = of("nickname.style.selector_and_context");
        public static final ResourceLocation nickname_placeholders = of("nickname.placeholders");
        public static final ResourceLocation randomteleport = of("randomteleport");
        public static final ResourceLocation fly_self = of("fly.self");
        public static final ResourceLocation fly_others = of("fly.others");
        public static final ResourceLocation invuln_self = of("invuln.self");
        public static final ResourceLocation invuln_others = of("invuln.others");
        public static final ResourceLocation workbench = of("workbench");
        public static final ResourceLocation stonecutter = of("stonecutter");
        public static final ResourceLocation grindstone = of("grindstone");
        public static final ResourceLocation anvil = of("anvil");
        public static final ResourceLocation enderchest = of("enderchest");
        public static final ResourceLocation wastebin = of("wastebin");
        public static final ResourceLocation top = of("top");
        public static final ResourceLocation gametime = of("gametime");
        public static final ResourceLocation time_set_day = of("day");
        public static final ResourceLocation afk = of("afk");
        public static final ResourceLocation bed = of("bed");
        public static final ResourceLocation sleep = of("sleep");
        public static final ResourceLocation config_reload = of("config.reload");
        public static final ResourceLocation bypass_teleport_delay = of("bypass.teleport_delay");
        public static final ResourceLocation bypass_allow_teleport_between_dimensions = of("bypass.allow_teleport_between_dimensions");
        public static final ResourceLocation bypass_teleport_interrupt_on_damaged = of("bypass.teleport_interrupt_on_damaged");
        public static final ResourceLocation bypass_teleport_interrupt_on_move = of("bypass.teleport_interrupt_on_move");
        public static final ResourceLocation bypass_randomteleport_cooldown = of("bypass.randomteleport_cooldown");
        public static final ResourceLocation rules_reload = of("rules_reload");
        public static final ResourceLocation rules = of("rules");
        public static final ResourceLocation feed_self = of("feed.self");
        public static final ResourceLocation feed_others = of("feed.others");
        public static final ResourceLocation heal_self = of("heal.self");
        public static final ResourceLocation heal_others = of("heal.others");
        public static final ResourceLocation extinguish_self = of("extinguish.self");
        public static final ResourceLocation extinguish_others = of("extinguish.others");
        public static final ResourceLocation suicide = of("suicide");
        public static final ResourceLocation time_set_night = of("night");
        public static final ResourceLocation repair_self = of("repair.self");
        public static final ResourceLocation repair_others = of("repair.others");
        public static final ResourceLocation near_self = of("near.self");
        public static final ResourceLocation near_others = of("near.others");
        public static final ResourceLocation motd = of("motd");
        public static final ResourceLocation admin_lastpos = of("admin.lastpos");

        public static final class Group {
            public static final ResourceLocation[] tpa_group = {tpa, tpahere, tpaccept, tpdeny, tptoggle};
            public static final ResourceLocation[] home_group = {home_set, home_tp, home_delete};
            public static final ResourceLocation[] warp_group = {warp_set, warp_tp, warp_delete};
            public static final ResourceLocation[] spawn_group = {spawn_tp, spawn_set};
            public static final ResourceLocation[] nickname_group = {nickname_self, nickname_others, nickname_reveal};
            public static final ResourceLocation[] fly_group = {fly_self, fly_others};
            public static final ResourceLocation[] invuln_group = {invuln_self, invuln_others};
            public static final ResourceLocation[] config_group = {config_reload};
            public static ResourceLocation[] home_limit_group;
            public static final ResourceLocation[] stateful_player_abilities = {fly_self, fly_others, invuln_self, invuln_others};
        }

        public static String[] per_warp_permissions = null;
    }

    /**
     * Registers PermissionCheckEvent handler if permissions api enabled in config.
     */
    static void init() {
        var worldDataManager = ManagerLocator.getInstance().getWorldDataManager();
        Registry.per_warp_permissions = worldDataManager.getWarpNames().toArray(String[]::new);
        worldDataManager.warpsLoadEvent.register((warps) -> {
            Registry.per_warp_permissions = warps.keySet().toArray(String[]::new);
        });
    }

    public static ResourceLocation of(String name) {
        return ResourceLocation.fromNamespaceAndPath("essentialcommands", name);
    }

    private static boolean isSuperAdmin(CommandSourceStack source) {
        return source.hasPermission(4);
    }

    public static @NotNull Predicate<CommandSourceStack> require(@NotNull ResourceLocation permission, int defaultRequireLevel) {
        return player -> check(player, permission, defaultRequireLevel);
    }

    public static @NotNull Predicate<CommandSourceStack> requireAny(@NotNull ResourceLocation[] permissions, int defaultRequireLevel) {
        return player -> checkAny(player, permissions, defaultRequireLevel);
    }

    public static boolean check(@NotNull CommandSourceStack source, @NotNull ResourceLocation permission, int defaultRequireLevel) {
        // NeoForge port: the Fabric permissions API is not available, so permission nodes always fall back
        // to vanilla op levels (same as use_permissions_api=false).
        return source.hasPermission(defaultRequireLevel);
    }

    public static boolean check(@NotNull CommandSourceStack source, @NotNull ResourceLocation permission) {
        return check(source, permission, 4);
    }

    public static boolean checkAny(@NotNull CommandSourceStack source, @NotNull ResourceLocation[] permissions, int defaultRequireLevel) {
        for (ResourceLocation permission : permissions) {
            if (check(source, permission, defaultRequireLevel)) {
                return true;
            }
        }
        return false;
    }

    private static int getNumericValue(ResourceLocation permission) {
        String permissionString = getPermissionString(permission);
        return Integer.parseInt(permissionString.substring(permissionString.lastIndexOf('.') + 1));
    }

    public static int getHighestNumericPermission(@NotNull CommandSourceStack source, @NotNull ResourceLocation[] permissionGroup) {
        // No effective numeric limits for ops.
        if (isSuperAdmin(source)) {
            return Integer.MAX_VALUE;
        }

        // If ONLY -1 is present as possibility, treat as no effective limit.
        if (permissionGroup.length == 1 && getNumericValue(permissionGroup[0]) == -1) {
            return Integer.MAX_VALUE;
        }

        // If permissions API is disabled, min int value in permission group is used for all non-op players.
        if (!CONFIG.USE_PERMISSIONS_API) {
            return Arrays.stream(permissionGroup).mapToInt(ECPerms::getNumericValue).min().getAsInt();
        }

        // If permissions api is enabled, find the highest numeric permission node that the user has & return its
        // numeric value.
        int highestValue;
        if (CONFIG.GRANT_LOWEST_NUMERIC_BY_DEFAULT) {
            // Grant min perm value in group by default, if none are set.
            highestValue = Arrays.stream(permissionGroup).mapToInt(ECPerms::getNumericValue).min().getAsInt();
        } else {
            // Set value to -1 in the case where the user has no relevant permissions set.
            highestValue = -1;
        }
        for (ResourceLocation permission : permissionGroup) {
            if (check(source, permission)) {
                highestValue = Math.max(highestValue, getNumericValue(permission));
            }
        }
        return highestValue;
    }

    public static ResourceLocation[] makeNumericPermissionGroup(ResourceLocation basePermission, Collection<Integer> numericValues) {
        ResourceLocation trueBasePermission = basePermission.getPath().endsWith(".") ? basePermission : basePermission.withSuffix(".");
        return numericValues.stream().map(el -> trueBasePermission.withSuffix(el.toString())).toArray(ResourceLocation[]::new);
    }

    public static Stream<ResourceLocation> getGrantedStatefulPlayerAbilityPermissions(ServerPlayer player) {
        var list = Arrays.stream(Registry.Group.stateful_player_abilities);
        return player.hasPermissions(2)
            ? list // TODO: this is hacky
            : list.filter(permission -> check(player.createCommandSourceStack(), permission));
    }

    private static String getPermissionString(ResourceLocation permission) {
        return permission.getNamespace() + "." + permission.getPath();
    }
}
