package com.fibermc.essentialcommands.ability;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

/** NeoForge port: replaces PlayerAbilityLib's VanillaAbilities (only the two this mod uses). */
public enum VanillaAbilities {
    ALLOW_FLYING("allow_flying") {
        @Override
        void apply(ServerPlayer player, boolean granted) {
            Abilities abilities = player.getAbilities();
            boolean mayfly = granted || player.isCreative() || player.isSpectator();
            if (abilities.mayfly != mayfly) {
                abilities.mayfly = mayfly;
                if (!mayfly) {
                    abilities.flying = false;
                }
            }
        }
    },
    INVULNERABLE("invulnerable") {
        @Override
        void apply(ServerPlayer player, boolean granted) {
            player.getAbilities().invulnerable = granted || player.isCreative() || player.isSpectator();
        }
    };

    final String key;

    VanillaAbilities(String key) {
        this.key = key;
    }

    abstract void apply(ServerPlayer player, boolean granted);

    public Tracker getTracker(ServerPlayer player) {
        return new Tracker(player, this);
    }

    public record Tracker(ServerPlayer player, VanillaAbilities ability) {
        public boolean isGrantedBy(AbilitySource source) {
            return Pal.isGrantedBy(player, ability, source);
        }

        public boolean isEnabled() {
            return Pal.isGranted(player, ability);
        }
    }
}
