package com.deng.chunkloadingblock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Server-side owner of the loader-block records and their forced chunks.
 *
 * <p>Records are persisted in {@code <world>/data/chunkloadingblock.json}.
 * Forced chunks are added/removed through vanilla {@link ServerLevel#setChunkForced},
 * which also persists them through the vanilla forced-chunk data. This keeps the
 * mod loader-independent: no mixins, no loader-specific chunk APIs.</p>
 *
 * <p>On first use after a restart the manager reads existing forced chunks:
 * chunks required by the current records are adopted as ours; chunks that are
 * forced but not required are treated as externally forced (baseline) and are
 * never released by us.</p>
 */
public final class ChunkLoaderManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("ChunkLoadingBlock");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ChunkLoaderManager instance;

    private final MinecraftServer server;
    private final Path file;
    private final Map<String, LinkedHashMap<BlockPos, Integer>> records = new LinkedHashMap<>();
    private final Map<String, LevelState> states = new HashMap<>();
    private final Map<String, Set<Long>> coveredChunks = new HashMap<>();

    private static final class LevelState {
        final Set<Long> owned = new HashSet<>();
        final Set<Long> baseline = new HashSet<>();
        boolean initialized;
    }

    private ChunkLoaderManager(MinecraftServer server) {
        this.server = server;
        this.file = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("chunkloadingblock.json");
        load();
    }

    public static synchronized ChunkLoaderManager get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        if (instance == null || instance.server != server) {
            instance = new ChunkLoaderManager(server);
        }
        return instance;
    }

    /** Adds or updates the record for one loader block and updates forced chunks. */
    public synchronized void record(ServerLevel level, BlockPos pos, int radius) {
        int clamped = ChunkLoaderRules.clampRadius(radius);
        String dimension = dimensionKey(level);
        // First reconcile the pre-existing records so chunks persisted from a
        // previous server run are adopted as ours before the desired set changes.
        reconcile(level, dimension);
        LinkedHashMap<BlockPos, Integer> dimensionRecords =
                records.computeIfAbsent(dimension, ignored -> new LinkedHashMap<>());
        dimensionRecords.put(pos.immutable(), clamped);
        save();
        reconcile(level, dimension);
    }

    /** Removes a loader block's record and releases chunks no longer required. */
    public synchronized void remove(ServerLevel level, BlockPos pos) {
        String dimension = dimensionKey(level);
        LinkedHashMap<BlockPos, Integer> dimensionRecords = records.get(dimension);
        if (dimensionRecords == null) {
            return;
        }
        // Adopt the old desired set from the persisted forced chunks before
        // removing this record; otherwise a first use after restart would
        // misclassify this block's chunks as externally forced (baseline).
        reconcile(level, dimension);
        if (dimensionRecords.remove(pos) == null) {
            return;
        }
        if (dimensionRecords.isEmpty()) {
            records.remove(dimension);
        }
        save();
        reconcile(level, dimension);
    }

    private static String dimensionKey(ServerLevel level) {
        return level.dimension().location().toString();
    }

    private void reconcile(ServerLevel level, String dimension) {
        Set<Long> desired = new HashSet<>();
        LinkedHashMap<BlockPos, Integer> dimensionRecords = records.get(dimension);
        if (dimensionRecords != null) {
            for (Map.Entry<BlockPos, Integer> entry : dimensionRecords.entrySet()) {
                desired.addAll(ChunkLoaderRules.chunksForBlock(entry.getKey(), entry.getValue()));
            }
        }
        // Read-only view used by the player-presence hooks (natural spawning).
        coveredChunks.put(dimension, desired);

        LevelState state = states.computeIfAbsent(dimension, ignored -> new LevelState());
        LongSet forced = level.getForcedChunks();
        if (!state.initialized) {
            state.owned.clear();
            state.baseline.clear();
            for (long chunk : forced) {
                if (desired.contains(chunk)) {
                    state.owned.add(chunk);
                } else {
                    state.baseline.add(chunk);
                }
            }
            state.initialized = true;
        }

        for (long chunk : desired) {
            if (state.owned.contains(chunk) || state.baseline.contains(chunk)) {
                continue;
            }
            if (forced.contains(chunk)) {
                // Forced by something else after we initialised; never release it.
                state.baseline.add(chunk);
                continue;
            }
            if (level.setChunkForced(ChunkPos.getX(chunk), ChunkPos.getZ(chunk), true)) {
                state.owned.add(chunk);
            }
        }

        Iterator<Long> iterator = state.owned.iterator();
        while (iterator.hasNext()) {
            long chunk = iterator.next();
            if (desired.contains(chunk) || state.baseline.contains(chunk)) {
                continue;
            }
            level.setChunkForced(ChunkPos.getX(chunk), ChunkPos.getZ(chunk), false);
            iterator.remove();
        }
    }

    /**
     * Whether a chunk is inside any loader block's configured radius. Used by
     * the spawning hooks to simulate a player being near the loader.
     */
    public synchronized boolean isChunkCovered(ServerLevel level, long chunkLong) {
        String dimension = dimensionKey(level);
        Set<Long> covered = coveredChunks.get(dimension);
        if (covered == null) {
            covered = new HashSet<>();
            LinkedHashMap<BlockPos, Integer> dimensionRecords = records.get(dimension);
            if (dimensionRecords != null) {
                for (Map.Entry<BlockPos, Integer> entry : dimensionRecords.entrySet()) {
                    covered.addAll(ChunkLoaderRules.chunksForBlock(entry.getKey(), entry.getValue()));
                }
            }
            coveredChunks.put(dimension, covered);
        }
        return covered.contains(chunkLong);
    }

    /**
     * Squared distance from a position to the nearest active loader block's
     * centre (block position + 0.5 on each axis), used as the virtual fake
     * player's position by the natural-spawning hooks.
     */
    public synchronized double nearestActiveBlockDistanceSquared(ServerLevel level,
                                                                 double x, double y, double z) {
        LinkedHashMap<BlockPos, Integer> dimensionRecords = records.get(dimensionKey(level));
        double best = Double.POSITIVE_INFINITY;
        if (dimensionRecords != null) {
            for (Map.Entry<BlockPos, Integer> entry : dimensionRecords.entrySet()) {
                if (entry.getValue() <= 0) {
                    continue;
                }
                BlockPos pos = entry.getKey();
                double dx = (pos.getX() + 0.5) - x;
                double dy = (pos.getY() + 0.5) - y;
                double dz = (pos.getZ() + 0.5) - z;
                double distance = dx * dx + dy * dy + dz * dz;
                if (distance < best) {
                    best = distance;
                }
            }
        }
        return best;
    }

    /** Horizontal squared distance to the nearest active loader block's centre. */
    public synchronized double nearestActiveBlockHorizontalDistanceSquared(ServerLevel level,
                                                                           double x, double z) {
        LinkedHashMap<BlockPos, Integer> dimensionRecords = records.get(dimensionKey(level));
        double best = Double.POSITIVE_INFINITY;
        if (dimensionRecords != null) {
            for (Map.Entry<BlockPos, Integer> entry : dimensionRecords.entrySet()) {
                if (entry.getValue() <= 0) {
                    continue;
                }
                BlockPos pos = entry.getKey();
                double dx = (pos.getX() + 0.5) - x;
                double dz = (pos.getZ() + 0.5) - z;
                double distance = dx * dx + dz * dz;
                if (distance < best) {
                    best = distance;
                }
            }
        }
        return best;
    }

    public synchronized boolean hasActiveBlocks(ServerLevel level) {
        LinkedHashMap<BlockPos, Integer> dimensionRecords = records.get(dimensionKey(level));
        if (dimensionRecords != null) {
            for (int radius : dimensionRecords.values()) {
                if (radius > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject dimensions = root.getAsJsonObject("dimensions");
            if (dimensions == null) {
                return;
            }
            for (Map.Entry<String, JsonElement> dimensionEntry : dimensions.entrySet()) {
                if (!dimensionEntry.getValue().isJsonArray()) {
                    continue;
                }
                LinkedHashMap<BlockPos, Integer> dimensionRecords = new LinkedHashMap<>();
                for (JsonElement element : dimensionEntry.getValue().getAsJsonArray()) {
                    if (!element.isJsonObject()) {
                        continue;
                    }
                    JsonObject object = element.getAsJsonObject();
                    int x = object.get("x").getAsInt();
                    int y = object.get("y").getAsInt();
                    int z = object.get("z").getAsInt();
                    int radius = ChunkLoaderRules.clampRadius(object.get("radius").getAsInt());
                    dimensionRecords.put(new BlockPos(x, y, z), radius);
                }
                if (!dimensionRecords.isEmpty()) {
                    records.put(dimensionEntry.getKey(), dimensionRecords);
                }
            }
        } catch (Exception e) {
            LOGGER.warn("[ChunkLoadingBlock] Could not read {}; starting with no saved loader records", file, e);
            records.clear();
        }
    }

    private void save() {
        try {
            JsonObject root = new JsonObject();
            root.addProperty("version", 1);
            JsonObject dimensions = new JsonObject();
            for (Map.Entry<String, LinkedHashMap<BlockPos, Integer>> dimensionEntry : records.entrySet()) {
                JsonArray array = new JsonArray();
                for (Map.Entry<BlockPos, Integer> record : dimensionEntry.getValue().entrySet()) {
                    JsonObject object = new JsonObject();
                    BlockPos pos = record.getKey();
                    object.addProperty("x", pos.getX());
                    object.addProperty("y", pos.getY());
                    object.addProperty("z", pos.getZ());
                    object.addProperty("radius", ChunkLoaderRules.clampRadius(record.getValue()));
                    array.add(object);
                }
                dimensions.add(dimensionEntry.getKey(), array);
            }
            root.add("dimensions", dimensions);
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.warn("[ChunkLoadingBlock] Could not save {}", file, e);
        }
    }
}
