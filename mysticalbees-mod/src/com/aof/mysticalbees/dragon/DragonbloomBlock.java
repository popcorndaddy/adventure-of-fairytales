package com.aof.mysticalbees.dragon;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

import java.util.function.Supplier;

/**
 * A Dragonbloom (rework batch 6, owner, 28 Dec): a crop grown on farmland from seeds made with a dragon scale, in three
 * stages like vanilla's Torchflower. Grown, it is its Dragon Bee's flower, and harvesting it gives its seeds and
 * sometimes that dragon's essence (loot table).
 */
public class DragonbloomBlock extends CropBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
    private static final VoxelShape[] SHAPES = { Block.box(5, 0, 5, 11, 6, 11), Block.box(5, 0, 5, 11, 10, 11), Block.box(5, 0, 5, 11, 12, 11) };
    private final Supplier<Item> seeds;

    public DragonbloomBlock(Properties p, Supplier<Item> seeds) {
        super(p);
        this.seeds = seeds;
    }

    @Override public IntegerProperty getAgeProperty() { return AGE; }
    @Override public int getMaxAge() { return 2; }
    @Override protected ItemLike getBaseSeedId() { return seeds.get(); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AGE); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(AGE)]; }
}
