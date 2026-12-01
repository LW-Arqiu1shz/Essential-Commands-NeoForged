package com.fibermc.essentialcommands.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

/**
 * NeoForge port: replaces PlayerAbilityLib (Fabric only).
 * Remembers which sources granted a player flight / invulnerability, stored in the player's
 * NeoForge persistent data (saved with the player). While any source remains, the ability stays on;
 * creative / spectator abilities are never taken away.
 */
public final class Pal {
    private static final String ROOT = "essential_commands:abilities";

    private Pal() {}

    public static AbilitySource getAbilitySource(String namespace, String path) {
        return new AbilitySource(namespace + ":" + path);
    }

    public static void grantAbility(ServerPlayer player, VanillaAbilities ability, AbilitySource source) {
        if (player == null) {
            return;
        }
        ListTag list = sources(player, ability, true);
        StringTag tag = StringTag.valueOf(source.id());
        if (!list.contains(tag)) {
            list.add(tag);
        }
        refresh(player, ability);
    }

    public static void revokeAbility(ServerPlayer player, VanillaAbilities ability, AbilitySource source) {
        if (player == null) {
            return;
        }
        ListTag list = sources(player, ability, false);
        boolean had = list != null && list.remove(StringTag.valueOf(source.id()));
        if (had) {
            refresh(player, ability);
        }
    }

    public static boolean isGrantedBy(ServerPlayer player, VanillaAbilities ability, AbilitySource source) {
        ListTag list = sources(player, ability, false);
        return list != null && list.contains(StringTag.valueOf(source.id()));
    }

    public static boolean isGranted(ServerPlayer player, VanillaAbilities ability) {
        ListTag list = sources(player, ability, false);
        return list != null && !list.isEmpty();
    }

    /** Re-applies recorded abilities (after login, respawn, game mode change). */
    public static void refreshAll(ServerPlayer player) {
        boolean any = false;
        for (VanillaAbilities ability : VanillaAbilities.values()) {
            if (isGranted(player, ability)) {
                ability.apply(player, true);
                any = true;
            }
        }
        if (any) {
            player.onUpdateAbilities();
        }
    }

    /** NeoForge creates a new player object on respawn; carry the records over. */
    public static void copy(ServerPlayer from, ServerPlayer to) {
        CompoundTag old = from.getPersistentData().getCompoundOrEmpty(ROOT);
        if (!old.isEmpty()) {
            to.getPersistentData().put(ROOT, old.copy());
        }
    }

    private static void refresh(ServerPlayer player, VanillaAbilities ability) {
        ability.apply(player, isGranted(player, ability));
        player.onUpdateAbilities();
    }

    private static ListTag sources(ServerPlayer player, VanillaAbilities ability, boolean create) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(ROOT)) {
            if (!create) {
                return null;
            }
            data.put(ROOT, new CompoundTag());
        }
        CompoundTag root = data.getCompoundOrEmpty(ROOT);
        if (!root.contains(ability.key)) {
            if (!create) {
                return null;
            }
            root.put(ability.key, new ListTag());
        }
        Tag tag = root.get(ability.key);
        return tag instanceof ListTag list ? list : null;
    }
}
