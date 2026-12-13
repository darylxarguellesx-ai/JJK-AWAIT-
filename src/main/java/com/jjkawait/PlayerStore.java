package com.jjkawait;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Saves each player's path, level, xp and energy to jjkawait_players.json inside the world folder. */
public final class PlayerStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, PlayerData> DATA = new HashMap<>();
    private static Path file;

    private PlayerStore() {
    }

    public static void load(MinecraftServer server) {
        DATA.clear();
        file = server.getSavePath(WorldSavePath.ROOT).resolve("jjkawait_players.json");
        if (!Files.exists(file)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Map<String, PlayerData> loaded = GSON.fromJson(reader, new TypeToken<Map<String, PlayerData>>() { }.getType());
            if (loaded != null) {
                for (Map.Entry<String, PlayerData> e : loaded.entrySet()) {
                    try {
                        DATA.put(UUID.fromString(e.getKey()), e.getValue());
                    } catch (IllegalArgumentException ignored) {
                        // skip a bad key
                    }
                }
            }
        } catch (Exception e) {
            JjkAwait.LOGGER.error("Could not read player data", e);
        }
    }

    public static void save() {
        if (file == null) {
            return;
        }
        try {
            Map<String, PlayerData> out = new HashMap<>();
            for (Map.Entry<UUID, PlayerData> e : DATA.entrySet()) {
                out.put(e.getKey().toString(), e.getValue());
            }
            Files.writeString(file, GSON.toJson(out), StandardCharsets.UTF_8);
        } catch (Exception e) {
            JjkAwait.LOGGER.error("Could not save player data", e);
        }
    }

    public static PlayerData get(UUID id) {
        return DATA.computeIfAbsent(id, k -> new PlayerData());
    }

    public static PlayerData get(ServerPlayerEntity player) {
        return get(player.getUuid());
    }
}
