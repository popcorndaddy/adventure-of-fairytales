package com.aof.mysticalbees.species.jobs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

/**
 * The Spider Bee's web (owner, 27 Dec: "the spider bee idea is cool as long as the webs dont affect the player, other
 * bees, and do not stay once the mob is dead"). It holds only hostile mobs; players, bees, pets and every other mob pass
 * through as if it were air. JobEvents places it under a hostile mob near a Spider Bee hive and takes it away when the
 * mob dies or after 5 seconds; a stray one (from before a restart) goes on its own random tick. It drops nothing.
 */
public class BeeSilkBlock extends Block {
    public BeeSilkBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).noCollission().instabreak().noLootTable()
                .noOcclusion().randomTicks().sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY));
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof Enemy && !(entity instanceof Player)) entity.makeStuckInBlock(state, new Vec3(0.25, 0.05, 0.25));
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!JobEvents.webHeld(level, pos)) level.removeBlock(pos, false);
    }
}
