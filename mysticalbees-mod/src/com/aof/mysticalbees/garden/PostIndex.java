package com.aof.mysticalbees.garden;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Where the loaded Garden Posts are, per level and chunk, so "which charms reach this crop" never scans blocks.
 * Kept by the post's block entity: added on load and when a charm changes, removed when the block entity goes
 * (broken or its chunk unloaded). Not saved: it is rebuilt as chunks load.
 */
public final class PostIndex {
    private static final Map<ServerLevel, Map<Long, Set<BlockPos>>> POSTS = new WeakHashMap<>();

    private PostIndex() {}

    /** The level's posts by chunk (created on first use). */
    public static Map<Long, Set<BlockPos>> get(ServerLevel level) {
        return POSTS.computeIfAbsent(level, l -> new HashMap<>());
    }

    static void add(ServerLevel level, BlockPos pos) {
        get(level).computeIfAbsent(ChunkPos.asLong(pos), k -> new HashSet<>()).add(pos.immutable());
    }

    /** Drops one post from the index, as a chunk unloading does; the selftest uses it to check {@code onLoad}. */
    public static void forget(ServerLevel level, BlockPos pos) {
        remove(level, pos);
    }

    static void remove(ServerLevel level, BlockPos pos) {
        Map<Long, Set<BlockPos>> m = POSTS.get(level);
        if (m == null) return;
        long key = ChunkPos.asLong(pos);
        Set<BlockPos> s = m.get(key);
        if (s != null && s.remove(pos) && s.isEmpty()) m.remove(key);
    }

    /** Every distinct charm hanging on a post that reaches {@code crop} (the same charm on two posts counts once). */
    public static List<ItemStack> charmsReaching(ServerLevel level, BlockPos crop) {
        List<ItemStack> out = new ArrayList<>();
        Map<Long, Set<BlockPos>> m = POSTS.get(level);
        if (m == null || m.isEmpty()) return out;
        for (int cx = (crop.getX() - 3) >> 4; cx <= (crop.getX() + 3) >> 4; cx++)
            for (int cz = (crop.getZ() - 3) >> 4; cz <= (crop.getZ() + 3) >> 4; cz++) {
                Set<BlockPos> posts = m.get(ChunkPos.asLong(cx, cz));
                if (posts == null) continue;
                for (BlockPos p : List.copyOf(posts)) {   // a copy: reading a block entity can add to the index
                    if (!CrossRules.reaches(p.getX(), p.getY(), p.getZ(), crop.getX(), crop.getY(), crop.getZ())) continue;
                    if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof GardenPostBlockEntity post) || !post.hasCharm()) continue;
                    for (ItemStack c : post.charms())
                        if (out.stream().noneMatch(o -> ItemStack.isSameItem(o, c))) out.add(c);
                }
            }
        return out;
    }
}
