package com.fibermc.essentialcommands.text.lang;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge port: replaces Server Translations API (Fabric only).
 * Loads this mod's own language files from the jar ({@code data/essential_commands/lang/<code>.json})
 * so the server can write messages in each player's language, even for players without the mod.
 */
public final class Localization {
    private static final String PATH = "/data/essential_commands/lang/%s.json";
    private static final String FALLBACK = "en_us";
    private static final Map<String, Map<String, String>> CACHE = new ConcurrentHashMap<>();

    private Localization() {}

    /** Raw template for a key in the target's language, falling back to English; null if unknown. */
    public static @Nullable String raw(String key, LocalizationTarget target) {
        String code = target == null ? null : target.getLanguageCode();
        if (code != null) {
            String value = lang(code.toLowerCase(Locale.ROOT)).get(key);
            if (value != null) {
                return value;
            }
        }
        return lang(FALLBACK).get(key);
    }

    private static Map<String, String> lang(String code) {
        return CACHE.computeIfAbsent(code, Localization::load);
    }

    private static Map<String, String> load(String code) {
        Map<String, String> out = new HashMap<>();
        try (InputStream in = Localization.class.getResourceAsStream(PATH.formatted(code))) {
            if (in == null) {
                return out;
            }
            JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : json.entrySet()) {
                if (e.getValue().isJsonPrimitive()) {
                    out.put(e.getKey(), e.getValue().getAsString());
                }
            }
        } catch (Exception ignored) {
            // A broken language file just falls back to English.
        }
        return out;
    }
}
