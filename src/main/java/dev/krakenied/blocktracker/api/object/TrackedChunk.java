package dev.krakenied.blocktracker.api.object;

import dev.krakenied.blocktracker.api.data.PositionSet;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackedChunk {

    private static final int[] EMPTY_ARRAY = new int[0];

    private @Nullable PositionSet positionSet;
    private boolean dirty;

    public TrackedChunk(final int @Nullable [] data) {
        this.positionSet = (data != null && data.length > 0) ? new PositionSet(data) : null;
        this.dirty = false;
    }

    public boolean isTracked(final int x, final int y, final int z) {
        return this.positionSet != null && this.positionSet.contains(x, y, z);
    }

    public boolean track(final int x, final int y, final int z) {
        if (this.positionSet == null) {
            this.positionSet = new PositionSet();
        }
        final boolean added = this.positionSet.add(x, y, z);
        if (added) {
            this.dirty = true;
        }
        return added;
    }

    public boolean untrack(final int x, final int y, final int z) {
        if (this.positionSet == null) {
            return false;
        }
        final boolean removed = this.positionSet.remove(x, y, z);
        if (removed) {
            this.dirty = true;
            if (this.positionSet.isEmpty()) {
                this.positionSet = null;
            }
        }
        return removed;
    }

    public boolean isEmpty() {
        return this.positionSet == null || this.positionSet.isEmpty();
    }

    public int size() {
        return this.positionSet == null ? 0 : this.positionSet.size();
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void markClean() {
        this.dirty = false;
    }

    public int @NotNull [] toIntArray() {
        return this.positionSet == null ? EMPTY_ARRAY : this.positionSet.toIntArray();
    }
}
