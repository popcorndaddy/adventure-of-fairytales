package com.aof.buddies.mind.storage;

/**
 * A storage container's stable identity: its dimension, canonical position (a double chest uses one half, chosen by the
 * adapter), block type and a generation. A different block at the same spot, or one broken and replaced, gets a new
 * generation, so nothing learned about the old container ever attaches to the new one.
 */
public record StorageId(String dimension, long pos, String block, long generation) {
    public String key() { return dimension + "|" + pos + "|" + generation; }
}
