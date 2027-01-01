package dev.krakenied.blocktracker.api.object;

import dev.krakenied.blocktracker.api.data.ChunkMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractTrackedWorld<C, B, S> {

    protected final ChunkMap chunkMap;

    public AbstractTrackedWorld() {
        this.chunkMap = new ChunkMap();
    }

    public abstract int getBlockX(final @NotNull B block);

    public abstract int getBlockY(final @NotNull B block);

    public abstract int getBlockZ(final @NotNull B block);

    public abstract int getStateX(final @NotNull S state);

    public abstract int getStateY(final @NotNull S state);

    public abstract int getStateZ(final @NotNull S state);

    public abstract void initializeChunk(final @NotNull C chunk);

    public abstract void terminateChunk(final @NotNull C chunk);

    public void flushDirtyChunks() {
    }

    public boolean isTrackedByBlock(final @NotNull B block) {
        final TrackedChunk trackedChunk = this.getTrackedChunkByBlock(block);
        return trackedChunk != null && trackedChunk.isTracked(
                this.getBlockX(block),
                this.getBlockY(block),
                this.getBlockZ(block)
        );
    }

    public boolean trackByBlock(final @NotNull B block) {
        final TrackedChunk trackedChunk = this.getTrackedChunkByBlock(block);
        return trackedChunk != null && trackedChunk.track(
                this.getBlockX(block),
                this.getBlockY(block),
                this.getBlockZ(block)
        );
    }

    public boolean trackByState(final @NotNull S state) {
        final TrackedChunk trackedChunk = this.getTrackedChunkByState(state);
        return trackedChunk != null && trackedChunk.track(
                this.getStateX(state),
                this.getStateY(state),
                this.getStateZ(state)
        );
    }

    public boolean untrackByBlock(final @NotNull B block) {
        final TrackedChunk trackedChunk = this.getTrackedChunkByBlock(block);
        return trackedChunk != null && trackedChunk.untrack(
                this.getBlockX(block),
                this.getBlockY(block),
                this.getBlockZ(block)
        );
    }

    public boolean untrackByState(final @NotNull S state) {
        final TrackedChunk trackedChunk = this.getTrackedChunkByState(state);
        return trackedChunk != null && trackedChunk.untrack(
                this.getStateX(state),
                this.getStateY(state),
                this.getStateZ(state)
        );
    }

    protected @Nullable TrackedChunk getOrLoadTrackedChunk(final int chunkX, final int chunkZ) {
        return this.chunkMap.get(chunkX, chunkZ);
    }

    protected @Nullable TrackedChunk getTrackedChunkByBlock(final @NotNull B block) {
        return this.getOrLoadTrackedChunk(this.getBlockX(block) >> 4, this.getBlockZ(block) >> 4);
    }

    protected @Nullable TrackedChunk getTrackedChunkByState(final @NotNull S state) {
        return this.getOrLoadTrackedChunk(this.getStateX(state) >> 4, this.getStateZ(state) >> 4);
    }

    public int getCachedChunkCount() {
        return this.chunkMap.size();
    }

    public int getNonEmptyChunkCount() {
        int count = 0;
        for (final TrackedChunk chunk : this.chunkMap.values()) {
            if (!chunk.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public long getTrackedBlockCount() {
        long total = 0L;
        for (final TrackedChunk chunk : this.chunkMap.values()) {
            total += chunk.size();
        }
        return total;
    }
}
