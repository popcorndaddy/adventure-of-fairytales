package com.aof.mysticalbees.nests;

import cy.jdkdigital.productivebees.ProductiveBeesConfig;
import cy.jdkdigital.productivebees.common.block.entity.SolitaryNestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Productive Bees' nest storage, sized for three bees, with a slow refill once every bee has been taken. */
public class MeadowNestBlockEntity extends SolitaryNestBlockEntity {
    public static final int MAX = 3;
    /** How often an empty nest checks whether it may start refilling. */
    static final int REFILL_CHECK = 200;

    public MeadowNestBlockEntity(BlockPos pos, BlockState state) {
        super(MeadowNest.BLOCK_ENTITY.get(), pos, state);
        MAX_BEES = MAX;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MeadowNestBlockEntity nest) {
        // An empty nest in a meadow biome starts Productive Bees' own repopulation timer (the same one a Honey Treat
        // starts or shortens), so taking its bees with a cage leaves it to refill.
        // Only when none of its bees is alive nearby: bees out gathering leave the nest empty too.
        if (level.getGameTime() % REFILL_CHECK == 0 && nest.getOccupantCount() == 0 && nest.getNestTickCooldown() <= 0
                && nest.canRepopulate() && !hasBeesOut(level, pos)) {
            nest.setNestCooldown(ProductiveBeesConfig.GENERAL.nestSpawnCooldown.get());
        }
        SolitaryNestBlockEntity.tick(level, pos, state, nest);
    }

    /** Whether a bee that calls this nest home is flying within 48 blocks of it. */
    static boolean hasBeesOut(Level level, BlockPos pos) {
        return !level.getEntitiesOfClass(Bee.class, new AABB(pos).inflate(48), b -> pos.equals(b.getHivePos())).isEmpty();
    }
}
