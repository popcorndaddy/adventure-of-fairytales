package com.aof.mysticalbees.species.jobs;

import com.aof.mysticalbees.Pollination;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A crop bee's job near its hive (owner, 27 Dec; CropJobs). Productive Bees' bees of our crop types get this goal when
 * they join the world (ForgeEvents). While a bee is out near its hive and not angry, it marks the hive for its job, so
 * the world-wide parts (animals, drops, explosions, dropped items, webs) run from JobEvents; on the hive's turn
 * (HiveMarks.claim, so two hives or many bees never stack) it also does the block work below. It holds no movement or
 * look controls, so the bee keeps flying and pollinating as usual. Every block it reads is checked as loaded first.
 */
public class CropBeeJobGoal extends Goal {
    static final int INTERVAL = 80;
    private final Bee bee;
    private final String job;
    private int wait;

    public CropBeeJobGoal(Bee bee, String job) {
        this.bee = bee;
        this.job = job;
        this.wait = INTERVAL + bee.getRandom().nextInt(INTERVAL);
    }

    /** The job for a bee that should have this goal, or null (only our Productive Bees crop bees). */
    public static String jobFor(Bee bee) {
        return CropJobs.jobOf(Pollination.species(bee));
    }

    @Override
    public boolean canUse() {
        if (bee.level().isClientSide || --wait > 0) return false;
        wait = INTERVAL + bee.getRandom().nextInt(INTERVAL / 2);
        BlockPos hive = bee.getHivePos();
        // working hours only (the bee is out), content only (not angry), near its own hive
        return hive != null && !bee.isAngry() && BeeJobGoal.active((ServerLevel) bee.level(), hive)
                && hive.closerToCenterThan(bee.position(), BeeJobGoal.NEAR_HIVE);
    }

    @Override
    public void start() {
        ServerLevel level = (ServerLevel) bee.level();
        BlockPos hive = bee.getHivePos();
        HiveMarks.mark(level, hive, job, "deepslate".equals(job) ? HiveMarks.GUARD_LASTS : HiveMarks.LASTS);
        if (!HiveMarks.claim(level, hive, "crop_" + job)) return;
        switch (job) {
            case "earth", "dirt", "nature", "honey", "nether", "nether_quartz", "turtle" -> blocks(level, hive);
            default -> { }   // the rest work from the mark (JobEvents)
        }
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    /** One pass over the blocks within range of the hive for this job. */
    private void blocks(ServerLevel level, BlockPos hive) {
        int r = CropJobs.RANGE;
        BlockPos from = hive.offset(-r, -3, -r), to = hive.offset(r, 3, r);
        if (!level.hasChunksAt(from, to)) return;
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            if (!BeeJobGoal.active(level, p)) continue;
            BlockState s = level.getBlockState(p);
            if (s.isAir()) continue;
            switch (job) {
                case "earth" -> earth(level, p, s);
                case "dirt" -> dirt(level, p, s);
                case "nature" -> nature(level, p, s);
                case "honey" -> honey(level, p, s);
                case "nether" -> nether(level, p, s);
                case "nether_quartz" -> { if (s.is(Blocks.BUDDING_AMETHYST) && roll(CropJobs.QUARTZ_GROW)) s.randomTick(level, p.immutable(), bee.getRandom()); }
                case "turtle" -> { if (s.is(Blocks.TURTLE_EGG) && roll(CropJobs.TURTLE_EGG)) s.randomTick(level, p.immutable(), bee.getRandom()); }
                default -> { }
            }
        }
    }

    private boolean roll(double chance) {
        return bee.getRandom().nextDouble() < chance;
    }

    /** Earth: farmland stays wet (trampling is stopped in JobEvents). */
    private void earth(ServerLevel level, BlockPos p, BlockState s) {
        if (s.getBlock() instanceof FarmBlock && s.getValue(FarmBlock.MOISTURE) < CropJobs.WET)
            level.setBlock(p, s.setValue(FarmBlock.MOISTURE, CropJobs.WET), 2);
    }

    /** Dirt: composters fill a little faster; Farmer's Delight's organic compost turns to rich soil sooner. */
    private void dirt(ServerLevel level, BlockPos p, BlockState s) {
        if (s.is(Blocks.COMPOSTER)) {
            int lvl = s.getValue(ComposterBlock.LEVEL), next = CropJobs.compostNext(lvl);
            if (next != lvl && roll(CropJobs.COMPOST)) {
                level.setBlock(p, s.setValue(ComposterBlock.LEVEL, next), 3);
                level.levelEvent(1500, p, 1);   // the composter's fill sound and particles
                if (next == 7) level.scheduleTick(p.immutable(), s.getBlock(), 20);   // ready, as vanilla does
            }
            return;
        }
        var id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
        if ("farmersdelight".equals(id.getNamespace()) && "organic_compost".equals(id.getPath()) && roll(CropJobs.COMPOST))
            s.randomTick(level, p.immutable(), bee.getRandom());
    }

    /** Nature: saplings grow faster; natural leaves now and then drop one of their saplings or an apple. */
    private void nature(ServerLevel level, BlockPos p, BlockState s) {
        if (s.getBlock() instanceof SaplingBlock sapling) {
            if (roll(CropJobs.NATURE_SAPLING) && BeeJobGoal.roomForTree(level, p)) {
                sapling.advanceTree(level, p.immutable(), s, bee.getRandom());
                level.levelEvent(1505, p, 0);
            }
            return;
        }
        if (s.getBlock() instanceof LeavesBlock && !s.getValue(LeavesBlock.PERSISTENT) && roll(CropJobs.NATURE_LEAF_DROP)
                && level.isEmptyBlock(p.below())) {
            for (ItemStack drop : Block.getDrops(s, level, p, null)) {
                boolean useful = drop.is(Items.APPLE) || drop.is(net.minecraft.tags.ItemTags.SAPLINGS);
                if (!useful) continue;
                ItemEntity item = new ItemEntity(level, p.getX() + 0.5, p.getY() - 0.3, p.getZ() + 0.5, drop.copyWithCount(1));
                item.setDefaultPickUpDelay();
                level.addFreshEntity(item);
                return;
            }
        }
    }

    /** Honey: vanilla beehives and bee nests fill with honey faster. */
    private void honey(ServerLevel level, BlockPos p, BlockState s) {
        if ((s.is(Blocks.BEEHIVE) || s.is(Blocks.BEE_NEST)) && s.hasProperty(BeehiveBlock.HONEY_LEVEL)) {
            int lvl = s.getValue(BeehiveBlock.HONEY_LEVEL);
            if (lvl < 5 && roll(CropJobs.HONEY)) level.setBlock(p, s.setValue(BeehiveBlock.HONEY_LEVEL, CropJobs.honeyNext(lvl)), 3);
        }
    }

    /** Nether: nether wart and Nether's Delight crops grow faster, and fungi on nylium sometimes grow into huge fungi. */
    private void nether(ServerLevel level, BlockPos p, BlockState s) {
        if (s.getBlock() instanceof FungusBlock fungus) {
            if (roll(CropJobs.NETHER_GROW / 5) && fungus.isValidBonemealTarget(level, p, s, false))
                ((BonemealableBlock) fungus).performBonemeal(level, bee.getRandom(), p.immutable(), s);
            return;
        }
        var id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
        boolean netherCrop = s.is(Blocks.NETHER_WART) || ("nethersdelight".equals(id.getNamespace()) && s.is(net.minecraft.tags.BlockTags.CROPS));
        if (netherCrop && s.isRandomlyTicking() && roll(CropJobs.NETHER_GROW)) s.randomTick(level, p.immutable(), bee.getRandom());
    }
}
