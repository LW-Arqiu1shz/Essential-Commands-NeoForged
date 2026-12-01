package dev.jpcode.eccore.util;

import java.util.Optional;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * 1.21.1 backport helper: newer Minecraft returns Optional from CompoundTag getters.
 * These give the same behaviour on 1.21.1 (empty when the key is missing or has the wrong type).
 */
public final class Nbt {
    private Nbt() {}

    public static Optional<String> getString(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_STRING) ? Optional.of(tag.getString(key)) : Optional.empty();
    }

    public static Optional<Double> getDouble(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getDouble(key)) : Optional.empty();
    }

    public static Optional<Float> getFloat(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getFloat(key)) : Optional.empty();
    }

    public static Optional<Integer> getInt(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getInt(key)) : Optional.empty();
    }

    public static Optional<Long> getLong(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getLong(key)) : Optional.empty();
    }

    public static Optional<Boolean> getBoolean(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? Optional.of(tag.getBoolean(key)) : Optional.empty();
    }

    public static Optional<CompoundTag> getCompound(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_COMPOUND) ? Optional.of(tag.getCompound(key)) : Optional.empty();
    }

    public static Optional<ListTag> getList(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_LIST) ? Optional.of((ListTag) tag.get(key)) : Optional.empty();
    }

    public static int getIntOr(CompoundTag tag, String key, int fallback) {
        return getInt(tag, key).orElse(fallback);
    }

    public static Optional<CompoundTag> asCompound(Tag tag) {
        return tag instanceof CompoundTag c ? Optional.of(c) : Optional.empty();
    }
}
