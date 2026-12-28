package com.aof.mysticalbees.nests;

import cy.jdkdigital.productivebees.ProductiveBeesConfig;
import cy.jdkdigital.productivebees.common.block.entity.SolitaryNestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Productive Bees' nest storage sized to the nest kind, refilling slowly once every bee has been taken. */
public class WildNestBlockEntity extends SolitaryNestBlockEntity {
    /** How often an empty nest checks whether it may start refilling. */
    static final int REFILL_CHECK = 200;

    public WildNestBlockEntity(BlockPos pos, BlockState state) {
        super(WildNest.BLOCK_ENTITY.get(), pos, state);
        MAX_BEES = state.getBlock() instanceof WildNestBlock b ? b.kind.capacity() : 3;
    }

    /** Bees still to hatch: a Dragon Bee Nest dropped by a slain stage 5 dragon carries them (dragon/DragonNests) and
     *  lets them out into itself the first time it ticks after it is placed. */
    public static final String BROOD = "mysticalbees_brood";
    private int brood;

    public void setBrood(int n) { brood = n; setChanged(); }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        brood = tag.getInt(BROOD);
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        if (brood > 0) tag.putInt(BROOD, brood);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, WildNestBlockEntity nest) {
        if (nest.brood > 0 && !level.isClientSide && state.getBlock() instanceof WildNestBlock b) {
            for (int i = 0; i < nest.brood; i++) {
                net.minecraft.nbt.CompoundTag bee = new net.minecraft.nbt.CompoundTag();
                bee.putString("id", com.aof.mysticalbees.MysticalBees.MODID + ":" + b.kind.beePath());
                nest.addBee(bee, level.random.nextInt(599), 600, null, b.kind.beeName());
            }
            nest.setBrood(0);
        }
        // An empty nest in its biome starts Productive Bees' own repopulation timer (the one a Honey Treat starts or
        // shortens), but only when none of its bees is out flying: bees out gathering leave the nest empty too.
        if (level.getGameTime() % REFILL_CHECK == 0 && nest.getOccupantCount() == 0 && nest.getNestTickCooldown() <= 0
                && nest.canRepopulate() && !hasBeesOut(level, pos)) {
            nest.setNestCooldown(ProductiveBeesConfig.GENERAL.nestSpawnCooldown.get());
        }
        SolitaryNestBlockEntity.tick(level, pos, state, nest);
    }

    /** Species a nest also takes in: a Gale Bee turned into a Thunder Bee by lightning keeps its home. */
    static final java.util.Map<String, String> ALSO = java.util.Map.of("gale_bee", "thunder_bee");

    /** Only the nest's own species moves in (and the one in ALSO). */
    @Override
    public boolean acceptsBee(Bee bee) {
        if (!(getBlockState().getBlock() instanceof WildNestBlock b)) return false;
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(bee.getType()).getPath();
        return (path.equals(b.kind.beePath()) || path.equals(ALSO.get(b.kind.beePath()))) && super.acceptsBee(bee);
    }

    /** Whether a bee that calls this nest home is flying within 48 blocks of it. */
    static boolean hasBeesOut(Level level, BlockPos pos) {
        return !level.getEntitiesOfClass(Bee.class, new AABB(pos).inflate(48), b -> pos.equals(b.getHivePos())).isEmpty();
    }
}
