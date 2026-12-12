package com.aof.buddies.mind.sort;

import java.util.*;

/**
 * One container as Leafy sees it. {@code label} is what the player marked it as (a sign or item frame naming a
 * category); {@code theme} is what most of its contents are. {@code room} says whether this item would fit.
 */
public record Storage(String id, int x, int y, int z, String label, String theme, Set<String> holds, boolean room) {
    public Storage {
        holds = Set.copyOf(holds);
        if (label != null) label = Categories.OLD_NAMES.getOrDefault(label, label);
    }
    public boolean labelled() { return label != null; }
    public double dist2(Storage o) { double dx = x - o.x, dy = y - o.y, dz = z - o.z; return dx * dx + dy * dy + dz * dz; }
    public Storage full() { return new Storage(id, x, y, z, label, theme, holds, false); }
}
