package com.aof.mysticalbees.nests;

import net.minecraft.world.level.block.state.BlockState;

import java.util.function.IntSupplier;
import java.util.function.Predicate;

/**
 * One kind of wild nest: which bee lives in it, where it is placed, how many bees it starts with and holds, and the
 * config line that sets how rare it is (owner, 20 Dec: every wild bee has its own rarity line).
 *
 * @param path      block, item and feature id path, for example "meadow_nest"
 * @param beePath   the bee's entity id path, for example "meadow_bee"
 * @param beeName   the name Productive Bees shows for the bees inside
 * @param placement how the world-generation feature places it
 * @param host      the blocks it hangs from, sits on or clings under
 * @param minBees   fewest bees a new nest holds
 * @param maxBees   most bees a new nest holds
 * @param capacity  most bees the nest can hold
 * @param chunks    one try in about this many chunks
 * @param light     light the nest gives off, 0 to 15
 */
public record NestKind(String path, String beePath, String beeName, Placement placement, Predicate<BlockState> host,
                       int minBees, int maxBees, int capacity, IntSupplier chunks, int light) {

    public enum Placement {
        /** Under a tree canopy: walks down through the host blocks from the top and hangs at the first air below. */
        HANG_UNDER,
        /** On the ground: sits on top of a host block at the surface, with air above. */
        ON_GROUND,
        /** On a cave ceiling: from a point underground, looks up for a host ceiling with air below it. */
        CAVE_CEILING,
        /** On a Nether floor: from a point between y 32 and 112, looks down for a host floor with air above it. */
        NETHER_FLOOR,
        /** On a deep dark floor: from a point between y -56 and 0, looks down for a host floor with air above it. */
        DEEP_FLOOR,
        /** On the ground like ON_GROUND, but only high up (y 120 and above): the Moon Bee's mountain tops. */
        HIGH_GROUND,
        /** Never placed by world generation: a stage 5 dragon guards it in its cave, or drops it when slain (dragon/DragonNests). */
        DRAGON_HOARD
    }
}
