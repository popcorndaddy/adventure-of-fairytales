package com.aof.mysticalbees.species.jobs;

import com.aof.mysticalbees.species.MysticalBee;
import com.aof.mysticalbees.species.SpeciesData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The bees' jobs in the world (batch 1 and 2), done near the bee's own hive while the bee is out and close to it. It holds no
 * movement or look controls, so the bee keeps flying and pollinating as Productive Bees' bees do; every few seconds
 * it does one small piece of work. Every block it reads or changes is checked as loaded first, so a job never loads a
 * chunk. What each job may change comes from JobRules.
 */
public class BeeJobGoal extends Goal {
    /** Checks between two pieces of work by one bee (plus up to half again, so bees don't work in step). Minecraft
     *  checks a goal every other tick, so this is about 8 to 12 seconds. */
    static final int INTERVAL = 80;
    /** A bee further than this from its hive does no work. */
    static final int NEAR_HIVE = 24;
    /** The Bloom Bee's chance to push a sapling one growth step when it picks one. */
    static final float SAPLING_CHANCE = 0.25F;
    /** The Glow Bee's chance to ripen the vine it picks. */
    static final float VINE_CHANCE = 0.5F;
    /** Damage from one storm guard strike (a zombie has 20 health). */
    static final float GUARD_DAMAGE = 6.0F;

    private static final TagKey<Block> SMALL_FLOWERS = TagKey.create(Registries.BLOCK, new ResourceLocation("minecraft", "small_flowers"));
    /** Last strike per hive (dimension and position), so several Thunder Bees of one hive share one cooldown. */
    private static final Map<String, Long> LAST_STRIKE = new HashMap<>();

    private final MysticalBee bee;
    private int wait;

    public BeeJobGoal(MysticalBee bee) {
        this.bee = bee;
        this.wait = INTERVAL + bee.getRandom().nextInt(INTERVAL);
    }

    @Override
    public boolean canUse() {
        if (bee.level().isClientSide || --wait > 0) return false;
        wait = INTERVAL + bee.getRandom().nextInt(INTERVAL / 2);
        if (com.aof.mysticalbees.species.EasterEggs.MAY_QUEEN.equals(bee.egg())) wait /= 2;   // the May Queen spreads flowers faster
        SpeciesData d = bee.species();
        BlockPos hive = bee.getHivePos();
        // owner, 27 Dec: jobs run only while the bees are content and out working (JobRules.works)
        return d != null && hive != null && WORKS.contains(d.job()) && active((ServerLevel) bee.level(), hive)
                && hive.closerToCenterThan(bee.position(), NEAR_HIVE) && JobRules.works(bee.comfort());
    }

    static final List<String> WORKS = List.of("spread_bloom", "ripen_vines", "powder_snow", "storm_guard",
            "melt_snow", "ember_guard", "ripen_wart", "quiet_sculk", "frost_guard", "moon_calm", "thorn_guard", "soul_guard");

    @Override
    public void start() {
        ServerLevel level = (ServerLevel) bee.level();
        SpeciesData d = bee.species();
        BlockPos hive = bee.getHivePos();
        int reach = Math.max(1, d.tendRadius());
        // the hive-wide parts (marks) every time; the block work only on the hive's turn (HiveMarks.claim: no stacking)
        switch (d.job()) {
            case "spread_bloom" -> HiveMarks.mark(level, hive, "bloom");         // Crownflower near it gives more Crown Essence (batch 2)
            case "ripen_vines" -> HiveMarks.mark(level, hive, "glow", HiveMarks.GUARD_LASTS);   // no hostile spawns near (JobEvents)
            case "ripen_wart" -> HiveMarks.mark(level, hive, "grave_wax");      // undead killed near drop Soul Wax
            case "melt_snow" -> HiveMarks.mark(level, hive, "cinder_warm");     // warms hives near it, cooks dropped food
            default -> { }
        }
        boolean turn = HiveMarks.claim(level, hive, d.job());
        switch (d.job()) {
            case "spread_bloom" -> { if (turn) spreadBloom(level, hive, reach); }
            case "ripen_vines" -> { if (turn) ripenVines(level, hive, reach); }
            case "powder_snow" -> { if (turn) { powderSnow(level, hive); rimeFreeze(level, hive, reach); } }
            case "storm_guard" -> stormGuard(level, hive, reach);
            case "melt_snow" -> { if (turn) meltSnow(level, hive, reach); }
            case "ember_guard" -> HiveMarks.markEmber(level, hive);
            case "ripen_wart" -> { if (turn) ripenWart(level, hive, reach); }
            case "quiet_sculk" -> HiveMarks.markQuiet(level, hive);
            case "frost_guard" -> HiveMarks.markFrost(level, hive);
            case "thorn_guard" -> HiveMarks.markGuard(level, hive, HiveMarks.THORN);
            case "soul_guard" -> HiveMarks.markGuard(level, hive, HiveMarks.SOUL);
            case "moon_calm" -> moonCalm(level, hive);
            default -> { }
        }
    }

    @Override
    public boolean canContinueToUse() {
        return false;   // one piece of work, then back to waiting
    }

    /** The chance each budding amethyst near a Moon hive gets an extra growth try when a Moon Bee works there. */
    static final float AMETHYST_CHANCE = 0.125F;

    /**
     * moon_calm (Moon Bee; owner, 22 Dec): marks the hive so it calms uneasy hives near it at night (species/Relations),
     * and at night gives each budding amethyst within 4 blocks of it a chance at an extra growth try, so amethyst buds
     * grow faster near Moon Bees.
     */
    private void moonCalm(ServerLevel level, BlockPos hive) {
        HiveMarks.markMoon(level, hive);
        boolean night = JobRules.night(level.getDayTime());
        if (!night) return;
        if (JobRules.moonpetalSpreads(JobRules.fullMoonNight(level.getMoonPhase(), level.getDayTime()), bee.getRandom().nextDouble()))
            spreadMoonpetal(level, hive);
        int r = JobRules.MOON_AMETHYST_RANGE;
        for (BlockPos p : BlockPos.betweenClosed(hive.offset(-r, -r, -r), hive.offset(r, r, r))) {
            if (!JobRules.moonAmethyst(night, p.distSqr(hive)) || !active(level, p)) continue;
            BlockState st = level.getBlockState(p);
            if (st.is(Blocks.BUDDING_AMETHYST) && bee.getRandom().nextFloat() < AMETHYST_CHANCE)
                st.randomTick(level, p.immutable(), bee.getRandom());
        }
    }

    /** Full moon (phase 6): one new Moonpetal on a grass block beside a Moonpetal within 4 blocks of the hive. */
    private void spreadMoonpetal(ServerLevel level, BlockPos hive) {
        BlockState petal = com.aof.mysticalbees.species.SpeciesItems.MOONPETAL.get().defaultBlockState();
        for (int tries = 0; tries < 16; tries++) {
            BlockPos p = hive.offset(bee.getRandom().nextInt(9) - 4, bee.getRandom().nextInt(5) - 2, bee.getRandom().nextInt(9) - 4);
            if (!active(level, p) || !level.getBlockState(p).is(petal.getBlock())) continue;
            BlockPos q = p.offset(bee.getRandom().nextInt(3) - 1, 0, bee.getRandom().nextInt(3) - 1);
            for (int dy = 1; dy >= -1; dy--) {
                BlockPos at = q.above(dy);
                if (level.isEmptyBlock(at) && level.getBlockState(at.below()).is(Blocks.GRASS_BLOCK) && petal.canSurvive(level, at)) {
                    level.setBlock(at, petal, 3);
                    level.levelEvent(2005, at, 0);   // the bone meal sparkle
                    return;
                }
            }
        }
    }

    /** Pets and anything a player owns (Iron's Spells and Ars Nouveau summons are hostile-type mobs) are never targeted. */
    public static boolean protectedMob(Mob m) {
        return (m instanceof TamableAnimal t && t.isTame())
                || (m instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null);
    }

    /** Loaded and ticking: chunks at the edge of what is loaded don't tick, and a job never works there. */
    public static boolean active(ServerLevel level, BlockPos p) {
        return level.isLoaded(p) && level.shouldTickBlocksAt(p);
    }

    /** Every chunk a tree grown from this sapling could reach is loaded and ticking, so growing it loads nothing. */
    static boolean roomForTree(ServerLevel level, BlockPos p) {
        int r = 7;
        return active(level, p.offset(-r, 0, -r)) && active(level, p.offset(r, 0, -r))
                && active(level, p.offset(-r, 0, r)) && active(level, p.offset(r, 0, r));
    }

    // ---------------------------------------------------------------- jobs
    private BlockPos around(BlockPos hive, int reach, int up, int down) {
        RandomSource r = bee.getRandom();
        return hive.offset(r.nextInt(reach * 2 + 1) - reach, r.nextInt(up + down + 1) - down, r.nextInt(reach * 2 + 1) - reach);
    }

    /** Bare dirt near the hive turns to grass, grass grows a small flower, saplings grow a step now and then. */
    private void spreadBloom(ServerLevel level, BlockPos hive, int reach) {
        BlockPos p = around(hive, reach, 2, 3);
        if (!active(level, p) || !active(level, p.above())) return;
        BlockState s = level.getBlockState(p);
        if (s.getBlock() instanceof SaplingBlock sapling) {
            if (bee.getRandom().nextFloat() < SAPLING_CHANCE && roomForTree(level, p)) {
                sapling.advanceTree(level, p, s, bee.getRandom());
                level.levelEvent(1505, p, 0);   // the bone meal sparkle
            }
            return;
        }
        boolean dirt = s.is(Blocks.DIRT), grass = s.is(Blocks.GRASS_BLOCK);
        if (!JobRules.bloomTarget(dirt, grass, level.getBlockState(p.above()).isAir())) return;
        if (JobRules.bloomResult(dirt) == JobRules.Bloom.GRASS) {
            level.setBlockAndUpdate(p, Blocks.GRASS_BLOCK.defaultBlockState());
        } else {
            // the biome's own flowers, other mods' included (owner, 27 Dec); vanilla's small flowers where it has none
            if (!plantBiomeFlower(level, p.above())) {
                BlockState flower = randomFlower(level);
                if (flower == null || !flower.canSurvive(level, p.above())) return;
                level.setBlockAndUpdate(p.above(), flower);
            }
        }
        level.levelEvent(1505, p, 0);
    }

    /**
     * Plants one of the biome's own flowers at {@code at}, the way bone meal on grass picks them (the biome's flower
     * features), so a Biomes O' Plenty or Oh The Biomes We've Gone biome gets its own flowers. False when it has none.
     */
    private boolean plantBiomeFlower(ServerLevel level, BlockPos at) {
        var flowers = level.getBiome(at).value().getGenerationSettings().getFlowerFeatures();
        if (flowers.isEmpty() || !level.isEmptyBlock(at)) return false;
        var cf = flowers.get(bee.getRandom().nextInt(flowers.size()));
        if (!(cf.config() instanceof net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration rp)) return false;
        var placed = rp.feature().value();
        if (placed.feature().value().config() instanceof net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration sb) {
            BlockState flower = sb.toPlace().getState(bee.getRandom(), at);
            if (!flower.canSurvive(level, at)) return false;
            level.setBlockAndUpdate(at, flower);
            return true;
        }
        return placed.place(level, level.getChunkSource().getGenerator(), bee.getRandom(), at);
    }

    /**
     * Rime Bee (owner, 27 Dec): still water near the hive freezes to ice, and ice to packed ice, a spot a turn. Only
     * open water (nothing on top) and never water beside farmland, so a farm's water is left alone.
     */
    private void rimeFreeze(ServerLevel level, BlockPos hive, int reach) {
        BlockPos p = around(hive, reach, 2, 3);
        if (!active(level, p) || !active(level, p.above())) return;
        BlockState s = level.getBlockState(p);
        JobRules.Still kind = s.is(Blocks.WATER) && s.getFluidState().isSource() ? JobRules.Still.WATER_SOURCE
                : s.is(Blocks.ICE) ? JobRules.Still.ICE : JobRules.Still.OTHER;
        if (kind == JobRules.Still.OTHER) return;
        boolean farm = false;
        for (Direction dir : Direction.Plane.HORIZONTAL)
            for (int dy = -1; dy <= 1 && !farm; dy++) {
                BlockPos q = p.relative(dir).above(dy);
                farm = active(level, q) && level.getBlockState(q).is(Blocks.FARMLAND);
            }
        switch (JobRules.freeze(kind, level.getBlockState(p.above()).isAir(), farm)) {
            case ICE -> level.setBlockAndUpdate(p, Blocks.ICE.defaultBlockState());
            case PACKED_ICE -> level.setBlockAndUpdate(p, Blocks.PACKED_ICE.defaultBlockState());
            case NONE -> { return; }
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.01);
    }

    private BlockState randomFlower(ServerLevel level) {
        var tag = level.registryAccess().registryOrThrow(Registries.BLOCK).getTag(SMALL_FLOWERS);
        if (tag.isEmpty()) return null;
        // vanilla's own small flowers only: other mods' flowers (our Frost Bloom included) keep to their own places
        var list = tag.get().stream().filter(h -> !h.value().equals(Blocks.WITHER_ROSE)
                && h.unwrapKey().map(k -> k.location().getNamespace().equals("minecraft")).orElse(false)).toList();
        if (list.isEmpty()) return null;
        return list.get(bee.getRandom().nextInt(list.size())).value().defaultBlockState();
    }

    /** A cave vine near the hive with no berries grows them. */
    private void ripenVines(ServerLevel level, BlockPos hive, int reach) {
        BlockPos p = around(hive, reach, 3, 6);
        if (!active(level, p)) return;
        BlockState s = level.getBlockState(p);
        if (s.getBlock() instanceof CaveVines && s.hasProperty(CaveVines.BERRIES) && !s.getValue(CaveVines.BERRIES)
                && bee.getRandom().nextFloat() < VINE_CHANCE) {
            level.setBlockAndUpdate(p, s.setValue(CaveVines.BERRIES, true));
            level.levelEvent(1505, p, 0);
        }
    }

    /** The Cinder Bee's chance to push a crop one stage when it is cold enough to snow there. */
    static final float WINTER_CROP_CHANCE = 0.25F;

    /**
     * Snow layers near the hive go and plain ice melts (owner, 22 Dec). Where it is cold enough to snow (a cold biome,
     * or winter with Serene Seasons), a crop it picks now and then grows a stage, so a garden by its hive keeps going.
     */
    private void meltSnow(ServerLevel level, BlockPos hive, int reach) {
        for (int i = 0; i < 3; i++) {   // a few spots a visit: melting is quick work
            BlockPos p = around(hive, reach, 2, 3);
            if (!active(level, p)) continue;
            BlockState s = level.getBlockState(p);
            JobRules.Frozen f = s.is(Blocks.SNOW) ? JobRules.Frozen.SNOW_LAYER : s.is(Blocks.ICE) ? JobRules.Frozen.ICE : JobRules.Frozen.OTHER;
            JobRules.Melt m = JobRules.melt(f);
            if (m == JobRules.Melt.WATER) m = JobRules.meltedIce(level.dimensionType().ultraWarm());
            if (m == JobRules.Melt.CLEAR) level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
            else if (m == JobRules.Melt.WATER) level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
            else if (s.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop && !crop.isMaxAge(s)
                    && level.getBiome(p).value().coldEnoughToSnow(p) && bee.getRandom().nextFloat() < WINTER_CROP_CHANCE) {
                level.setBlockAndUpdate(p, crop.getStateForAge(Math.min(crop.getMaxAge(), crop.getAge(s) + 1)));
                level.levelEvent(1505, p, 0);
                continue;
            }
            if (m != JobRules.Melt.NONE) level.levelEvent(2001, p, net.minecraft.world.level.block.Block.getId(s));   // the breaking puff
        }
    }

    /** Nether wart near the hive grows a stage now and then (the Grave Bee). */
    private void ripenWart(ServerLevel level, BlockPos hive, int reach) {
        BlockPos p = around(hive, reach, 2, 3);
        if (!active(level, p)) return;
        BlockState s = level.getBlockState(p);
        if (!s.is(Blocks.NETHER_WART) || bee.getRandom().nextFloat() >= VINE_CHANCE) return;
        int next = JobRules.wartNext(s.getValue(net.minecraft.world.level.block.NetherWartBlock.AGE));
        if (next < 0) return;
        level.setBlockAndUpdate(p, s.setValue(net.minecraft.world.level.block.NetherWartBlock.AGE, next));
        level.levelEvent(1505, p, 0);
    }

    /** A cauldron right beside or under the hive fills with powder snow, one level at a time. */
    private void powderSnow(ServerLevel level, BlockPos hive) {
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN}) {
            BlockPos p = hive.relative(dir);
            if (!active(level, p)) continue;
            BlockState s = level.getBlockState(p);
            JobRules.Cauldron kind = s.is(Blocks.CAULDRON) ? JobRules.Cauldron.EMPTY
                    : s.is(Blocks.POWDER_SNOW_CAULDRON) ? JobRules.Cauldron.POWDER_SNOW
                    : s.is(Blocks.WATER_CAULDRON) ? JobRules.Cauldron.WATER
                    : s.is(Blocks.LAVA_CAULDRON) ? JobRules.Cauldron.LAVA : JobRules.Cauldron.OTHER;
            if (kind == JobRules.Cauldron.OTHER) continue;
            int lvl = kind == JobRules.Cauldron.POWDER_SNOW ? s.getValue(LayeredCauldronBlock.LEVEL) : 0;
            int next = JobRules.powderSnowNext(kind, lvl);
            if (next < 0) continue;
            level.setBlockAndUpdate(p, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, next));
            return;
        }
    }

    /**
     * In rain or a thunderstorm (owner, 27 Dec: "make it just rain as well"), the nearest hostile mob within reach of the hive is struck: a bolt that is only for show
     * (it starts no fire and hurts nothing) plus set damage to that one mob. Players, pets and villagers are never
     * targets; hostile mobs only. Owner, 20 Dec: chosen over a lightning rod so nothing catches fire.
     */
    private void stormGuard(ServerLevel level, BlockPos hive, int reach) {
        HiveMarks.markThunder(level, hive);   // the storm-fed field (combos/StormField) works from marked hives
        String key = level.dimension().location() + "@" + hive.asLong();
        long now = level.getGameTime();
        long since = now - LAST_STRIKE.getOrDefault(key, Long.MIN_VALUE / 2);
        if (!level.isRaining() || since < JobRules.GUARD_COOLDOWN) return;   // a thunderstorm counts as rain
        Mob target = null;
        double best = Double.MAX_VALUE;
        for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(hive).inflate(reach))) {
            if (!JobRules.mayStrike(true, m instanceof Enemy, protectedMob(m), since) || !m.isAlive()) continue;
            double dist = m.distanceToSqr(hive.getX() + 0.5, hive.getY() + 0.5, hive.getZ() + 0.5);
            if (dist < best) { best = dist; target = m; }
        }
        if (target == null) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(target.position());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        target.hurt(level.damageSources().lightningBolt(), GUARD_DAMAGE);
        if (LAST_STRIKE.size() > 4096) LAST_STRIKE.clear();   // only recent strikes matter
        LAST_STRIKE.put(key, now);
    }
}
