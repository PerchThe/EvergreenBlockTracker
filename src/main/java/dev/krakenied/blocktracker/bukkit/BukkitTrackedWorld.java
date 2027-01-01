package dev.krakenied.blocktracker.bukkit;

import dev.krakenied.blocktracker.api.data.ChunkMap;
import dev.krakenied.blocktracker.api.object.AbstractTrackedWorld;
import dev.krakenied.blocktracker.api.object.TrackedChunk;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class BukkitTrackedWorld extends AbstractTrackedWorld<Chunk, Block, BlockState> {

    private final @Nullable World world;

    public BukkitTrackedWorld() {
        this(null);
    }

    public BukkitTrackedWorld(final @Nullable World world) {
        super();
        this.world = world;
    }

    @Override
    public int getBlockX(final @NotNull Block block) {
        return block.getX();
    }

    @Override
    public int getBlockY(final @NotNull Block block) {
        return block.getY();
    }

    @Override
    public int getBlockZ(final @NotNull Block block) {
        return block.getZ();
    }

    @Override
    public int getStateX(final @NotNull BlockState state) {
        return state.getX();
    }

    @Override
    public int getStateY(final @NotNull BlockState state) {
        return state.getY();
    }

    @Override
    public int getStateZ(final @NotNull BlockState state) {
        return state.getZ();
    }

    @Override
    protected @Nullable TrackedChunk getOrLoadTrackedChunk(final int chunkX, final int chunkZ) {
        TrackedChunk tracked = this.chunkMap.get(chunkX, chunkZ);
        if (tracked == null && this.world != null && this.world.isChunkLoaded(chunkX, chunkZ)) {
            final Chunk loadedChunk = this.world.getChunkAt(chunkX, chunkZ);
            this.initializeChunk(loadedChunk);
            tracked = this.chunkMap.get(chunkX, chunkZ);
        }
        return tracked;
    }

    @Override
    public void initializeChunk(final @NotNull Chunk chunk) {
        final TrackedChunk existing = this.chunkMap.get(chunk.getX(), chunk.getZ());
        if (existing != null && existing.isDirty()) {
            return;
        }
        final PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        final int[] data = pdc.get(BukkitConstants.DATA_KEY, PersistentDataType.INTEGER_ARRAY);
        this.chunkMap.put(chunk.getX(), chunk.getZ(), new TrackedChunk(data));
    }

    @Override
    public void terminateChunk(final @NotNull Chunk chunk) {
        final TrackedChunk trackedChunk = this.chunkMap.remove(chunk.getX(), chunk.getZ());
        if (trackedChunk == null || !trackedChunk.isDirty()) {
            return;
        }
        this.saveChunkData(chunk, trackedChunk);
    }

    @Override
    public void flushDirtyChunks() {
        if (this.world == null || this.chunkMap.isEmpty()) {
            return;
        }
        for (final Long2ObjectMap.Entry<TrackedChunk> entry : this.chunkMap.long2ObjectEntrySet()) {
            final TrackedChunk trackedChunk = entry.getValue();
            if (!trackedChunk.isDirty()) {
                continue;
            }
            final long key = entry.getLongKey();
            final int chunkX = ChunkMap.chunkX(key);
            final int chunkZ = ChunkMap.chunkZ(key);
            if (this.world.isChunkLoaded(chunkX, chunkZ)) {
                this.saveChunkData(this.world.getChunkAt(chunkX, chunkZ), trackedChunk);
            }
        }
    }

    private void saveChunkData(final @NotNull Chunk chunk, final @NotNull TrackedChunk trackedChunk) {
        final PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        if (trackedChunk.isEmpty()) {
            pdc.remove(BukkitConstants.DATA_KEY);
        } else {
            pdc.set(BukkitConstants.DATA_KEY, PersistentDataType.INTEGER_ARRAY, trackedChunk.toIntArray());
        }
        trackedChunk.markClean();
    }
}
