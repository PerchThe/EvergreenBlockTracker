package dev.krakenied.blocktracker.api.data;

import dev.krakenied.blocktracker.api.object.TrackedChunk;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("UnusedReturnValue")
public final class ChunkMap extends Long2ObjectOpenHashMap<TrackedChunk> {

    public ChunkMap() {
        super();
    }

    public @Nullable TrackedChunk get(final int x, final int z) {
        return this.get(ChunkMap.chunkKey(x, z));
    }

    public @Nullable TrackedChunk getByBlock(final int x, final int z) {
        return this.get(ChunkMap.chunkKeyByBlock(x, z));
    }

    public @Nullable TrackedChunk put(final int x, final int z, final @Nullable TrackedChunk trackedChunk) {
        return this.put(ChunkMap.chunkKey(x, z), trackedChunk);
    }

    public @Nullable TrackedChunk remove(final int x, final int z) {
        final TrackedChunk removed = this.remove(ChunkMap.chunkKey(x, z));
        if (removed != null && this.n > 1024 && this.size < this.maxFill / 4) {
            this.trim(Math.max(512, this.size * 2));
        }
        return removed;
    }

    public static long chunkKey(final int x, final int z) {
        return ((long) x & 0xFFFFFFFFL) | (((long) z & 0xFFFFFFFFL) << 32);
    }

    public static long chunkKeyByBlock(final int x, final int z) {
        return ChunkMap.chunkKey(x >> 4, z >> 4);
    }

    public static int chunkX(final long key) {
        return (int) key;
    }

    public static int chunkZ(final long key) {
        return (int) (key >>> 32);
    }
}
