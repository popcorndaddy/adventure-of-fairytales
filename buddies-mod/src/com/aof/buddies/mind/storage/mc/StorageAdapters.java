package com.aof.buddies.mind.storage.mc;

import com.aof.buddies.leafy.CrateFaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The storage adapters, tried in order. Vanilla first (chests, trapped chests, barrels, shulker boxes), then our
 * Sorting Crate, then mods that expose their inventory: Sophisticated Storage (not its controller), Storage Delight
 * drawers, Farmer's Delight cabinets, and anything a pack maker adds to the block tag {@code aof_buddies:leafy_storage}.
 * Optional mods are recognised by name, so none of them is a dependency. Another adapter can be added with
 * {@link #register} without changing anything else.
 */
public final class StorageAdapters {
    private StorageAdapters() {}

    public static final TagKey<Block> STORAGE_TAG = TagKey.create(Registries.BLOCK, new ResourceLocation("aof_buddies", "leafy_storage"));
    private static final List<StorageAdapter> ADAPTERS = new ArrayList<>();

    /** An adapter whose inventory is the block entity's item-handler capability. */
    private record ByCapability(String name, Predicate<BlockEntity> test) implements StorageAdapter {
        public boolean handles(BlockEntity be) { return test.test(be); }
        public IItemHandler inventory(ServerLevel level, BlockPos p, BlockEntity be) {
            return be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
        }
    }

    private static boolean typeIs(BlockEntity be, String namespace, Predicate<String> path) {
        var key = ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(be.getType());
        return key != null && key.getNamespace().equals(namespace) && path.test(key.getPath());
    }

    static {
        // vanilla chests and trapped chests: a double chest is one container, filed under its lower half
        register(new ByCapability("vanilla chest", be -> be instanceof ChestBlockEntity));   // Forge gives the whole double chest
        register(new ByCapability("vanilla barrel", be -> be instanceof BarrelBlockEntity));
        register(new ByCapability("shulker box", be -> be instanceof ShulkerBoxBlockEntity));              // owner, 13 Dec: like chests
        register(new StorageAdapter() {
            public String name() { return "Sorting Crate"; }
            public boolean handles(BlockEntity be) { return CrateFaces.isCrate(be); }
            public IItemHandler inventory(ServerLevel level, BlockPos p, BlockEntity be) { return CrateFaces.unsure(be); }
        });
        register(new ByCapability("Sophisticated Storage", be -> typeIs(be, "sophisticatedstorage", path -> !path.contains("controller"))));
        register(new ByCapability("Storage Delight drawer", be -> typeIs(be, "storagedelight", path -> true)));
        register(new ByCapability("Farmer's Delight cabinet", be -> typeIs(be, "farmersdelight", path -> path.equals("cabinet"))));
        register(new ByCapability("tagged storage", be -> be.getBlockState().is(STORAGE_TAG)));
    }

    public static void register(StorageAdapter a) { ADAPTERS.add(a); }

    /**
     * The other half of a double chest, or null. Works for any block that joins like a chest (the vanilla chest-type
     * and facing properties): vanilla chests and trapped chests, Sophisticated Storage chests, and others built the same way.
     */
    public static BlockPos partner(BlockState st, BlockPos p) {
        if (!st.hasProperty(ChestBlock.TYPE) || !st.hasProperty(ChestBlock.FACING) || st.getValue(ChestBlock.TYPE) == ChestType.SINGLE) return null;
        return p.relative(ChestBlock.getConnectedDirection(st));
    }

    /** One position for a whole double chest (the lower of its two), so it is one container everywhere. */
    public static BlockPos canonical(BlockState st, BlockPos p) {
        BlockPos o = partner(st, p);
        return o != null && o.asLong() < p.asLong() ? o : p;
    }

    /** The adapter for this block entity, or null if no adapter understands it (then it isn't storage to us). */
    public static StorageAdapter of(BlockEntity be) {
        if (be == null) return null;
        for (StorageAdapter a : ADAPTERS) if (a.handles(be)) return a;
        return null;
    }
}
