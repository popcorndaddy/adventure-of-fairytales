package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.resonance.ResonanceCompassItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Chapter 9 (owner approved 22 Dec): Budding Resonance grows crystals, what each crystal drops, and the compass finding a pocket. */
public final class ResonanceTests {
    private ResonanceTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static final BlockPos STONE = new BlockPos(2, 2, 2);

    @InGame(ticks = 20)
    public static void buddingResonanceGrowsSliverBloomCluster(GameTestHelper h) {
        h.setBlock(STONE, Registry.BUDDING_RESONANCE.get());
        var level = h.getLevel(); BlockPos at = h.absolutePos(STONE); BlockState stone = level.getBlockState(at);
        for (int i = 0; i < 2000; i++) stone.randomTick(level, at, level.random);   // ~400 growth steps at the default chance
        int clusters = 0;
        for (Direction d : Direction.values()) {
            BlockState s = level.getBlockState(at.relative(d));
            if (s.isAir()) continue;
            if (!s.is(Registry.RESONANCE_CLUSTER.get())) continue;
            is(s.getValue(AmethystClusterBlock.FACING) == d, "a cluster grows outward, " + d);
            clusters++;
        }
        is(clusters >= 4, "the open faces ripened to clusters: " + clusters);
        is(level.getBlockState(at).is(Registry.BUDDING_RESONANCE.get()), "it keeps growing while nothing drains it");
        h.succeed();
    }

    @InGame(ticks = 20)
    public static void whatEachCrystalDrops(GameTestHelper h) {
        var level = h.getLevel(); BlockPos at = h.absolutePos(STONE);
        ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
        is(Block.getDrops(Registry.BUDDING_RESONANCE.get().defaultBlockState(), level, at, null, null, pick).isEmpty(), "Budding Resonance drops nothing");
        is(Block.getDrops(Registry.RESONANCE_SLIVER.get().defaultBlockState(), level, at, null, null, pick).isEmpty(), "an unripe sliver drops nothing");
        for (int i = 0; i < 20; i++) {
            var drops = Block.getDrops(Registry.RESONANCE_CLUSTER.get().defaultBlockState(), level, at, null, null, pick);
            int n = drops.stream().filter(s -> s.is(Registry.RESONANCE_SHARD.get())).mapToInt(ItemStack::getCount).sum();
            is(n >= 2 && n <= 4, "a ripe cluster gives 2 to 4 shards with a pickaxe: " + n);
        }
        var hand = Block.getDrops(Registry.RESONANCE_CLUSTER.get().defaultBlockState(), level, at, null, null, ItemStack.EMPTY);
        is(hand.size() == 1 && hand.get(0).getCount() == 1, "one shard by hand: " + hand);
        var heart = Block.getDrops(Registry.ECHO_BLOOM.get().defaultBlockState(), level, at, null, null, pick);
        is(heart.size() == 1 && heart.get(0).is(Registry.RESONANT_HEART.get()), "the Echo Bloom gives a Resonant Heart: " + heart);
        h.succeed();
    }

    @InGame(ticks = 40)
    public static void compassFindsTheBuddingResonance(GameTestHelper h) {
        h.setBlock(STONE, Registry.BUDDING_RESONANCE.get());
        h.setBlock(STONE.above(), Blocks.STONE);
        h.runAfterDelay(5, () -> {
            BlockPos found = ResonanceCompassItem.find(h.getLevel(), h.absolutePos(new BlockPos(0, 2, 0)), 96);
            is(h.absolutePos(STONE).equals(found), "the compass points at the stone: " + found);
            h.succeed();
        });
    }
}
