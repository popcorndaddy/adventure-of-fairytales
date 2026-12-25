package com.aof.industry.blueprint;

import com.aof.industry.runecore.CoreFlight;
import com.aof.industry.runecore.CoreStore;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Chapter 13: an awake Rune Core builds the Builder's Stakes in its range from its own storage (spec, piece 6). Each turn
 * (coreBuildsPerSecond) it takes the next missing block it has, bottom layer first, and floats it out to its place along the
 * Flights trail; it lands as the block. It never breaks anything in the way, skips what it doesn't have and goes on when it comes
 * in, and nothing is ever made from nothing. The Dock's boats go out last, from boat items.
 */
public final class BlueprintBuilder {
    private BlueprintBuilder() {}
    /** The most blocks looked at for one Stake in one turn, so a big building costs little. */
    private static final int LOOK = 512;

    public static void tick(RuneCoreBlockEntity core) {
        Level level = core.getLevel(); if (level == null) return;
        List<BuildersStakeBlockEntity> stakes = BuildersStakeBlockEntity.loaded(level).stream()
                .filter(s -> !s.done() && core.inRange(s.getBlockPos())).sorted(java.util.Comparator.comparingLong(s -> s.getBlockPos().asLong())).toList();
        if (stakes.isEmpty()) return;
        Set<BlockPos> flying = new HashSet<>();
        for (CoreFlight f : core.flights()) if (f.build() != null && f.into() != null) flying.add(f.into());
        CoreStore store = core.store();
        int first = (int) (level.getGameTime() % stakes.size());
        for (int n = 0; n < stakes.size(); n++) if (one(core, level, stakes.get((first + n) % stakes.size()), store, flying)) return;
    }

    private static boolean one(RuneCoreBlockEntity core, Level level, BuildersStakeBlockEntity stake, CoreStore store, Set<BlockPos> flying) {
        List<Blueprint.Placed> all = stake.placed();
        int end = Math.min(all.size(), stake.firstMissing + LOOK);
        for (int i = stake.firstMissing; i < end; i++) {
            Blueprint.Placed p = all.get(i); BlockState want = p.state();
            if (Blueprint.follows(want) || flying.contains(p.pos()) || Blueprint.built(level, p.pos(), want)) continue;
            if (!level.isLoaded(p.pos()) || !level.getBlockState(p.pos()).canBeReplaced() || !want.canSurvive(level, p.pos())) continue;
            ItemStack cost = Blueprint.cost(want);
            if (cost.isEmpty() || cost.is(Items.AIR)) continue;
            ItemStack got = take(store, cost);
            if (got != null) { core.sendOut(got, p.pos(), new CoreFlight.Build(want, 0)); return true; }
        }
        if (stake.firstMissing < all.size()) return false;
        for (var boat : stake.missingBoats()) {
            if (flying.contains(boat.pos())) continue;
            ItemStack got = take(store, new ItemStack(boat.item()));
            if (got != null) { core.sendOut(got, boat.pos(), new CoreFlight.Build(null, boat.yaw())); return true; }
        }
        return false;
    }
    /** The whole cost out of storage, or null (and nothing taken) when it doesn't hold that many. */
    private static ItemStack take(CoreStore store, ItemStack cost) {
        ItemStack key = new ItemStack(cost.getItem());
        if (store.extract(key, cost.getCount(), true).getCount() < cost.getCount()) return null;
        return store.extract(key, cost.getCount(), false);
    }

    /** A building flight has landed: it becomes its block (or boat). Returns what goes back to storage: the item when its place is
     *  taken by now, an empty bucket after water or lava, nothing otherwise. */
    public static ItemStack land(Level level, CoreFlight f) {
        BlockPos at = f.into(); CoreFlight.Build b = f.build();
        if (b.state() == null) { boat(level, at, f.stack(), b.yaw()); return ItemStack.EMPTY; }
        BlockState want = b.state();
        if (Blueprint.built(level, at, want) || !level.getBlockState(at).canBeReplaced() || !want.canSurvive(level, at)) return f.stack();
        if (want.hasProperty(BlockStateProperties.WATERLOGGED) && level.getFluidState(at).isSourceOfType(Fluids.WATER))
            want = want.setValue(BlockStateProperties.WATERLOGGED, true);                     // as it would be placed by hand
        level.setBlock(at, want, 3);
        if (want.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && want.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER
                && level.getBlockState(at.above()).canBeReplaced())
            level.setBlock(at.above(), want.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 3);
        var sound = want.getSoundType(level, at, null);
        level.playSound(null, at, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1f) / 2f, sound.getPitch() * 0.8f);
        return f.stack().is(Items.WATER_BUCKET) || f.stack().is(Items.LAVA_BUCKET) ? new ItemStack(Items.BUCKET) : ItemStack.EMPTY;
    }
    private static void boat(Level level, BlockPos at, ItemStack item, float yaw) {
        String name = BuiltInRegistries.ITEM.getKey(item.getItem()).getPath();
        boolean chest = name.endsWith("_chest_boat") || name.endsWith("_chest_raft");
        String wood = name.replace("_chest_boat", "").replace("_chest_raft", "").replace("_boat", "").replace("_raft", "");
        Boat boat = chest ? new ChestBoat(level, at.getX() + .5, at.getY() + .2, at.getZ() + .5) : new Boat(level, at.getX() + .5, at.getY() + .2, at.getZ() + .5);
        boat.setVariant(Boat.Type.byName(wood));
        boat.setYRot(yaw);
        level.addFreshEntity(boat);
        level.playSound(null, at, net.minecraft.sounds.SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1f, 1f);
    }
}
