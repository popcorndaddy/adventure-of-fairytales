package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.Pollination;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Thriving crops grow faster: each time one grows a stage on its own, it has a chance to grow one more.
 * A Honeycomb Wreath (or the Greater one) on a Garden Post in range gives its own separate chance of one more stage, on
 * any tended crop. A working Mister adds a little more for Thriving crops in its patch.
 * Mystical Agriculture's crops call CropBlock.randomTick, which fires Forge's CropGrowEvent.Post, so no mixin is needed.
 */
public final class GardenEvents {
    /** Test hooks for /mysticalbees selftest: null in play. */
    public static Double chanceOverride, essenceChanceOverride, wreathChanceOverride;
    /** Set while this class changes a crop, so the stage it adds can never trigger another. */
    private static boolean applying;

    private GardenEvents() {}

    public static double essenceChance() {
        return essenceChanceOverride != null ? essenceChanceOverride : MBConfig.THRIVING_ESSENCE_CHANCE.get();
    }

    @SubscribeEvent
    public static void onCropGrown(BlockEvent.CropGrowEvent.Post e) {
        if (applying || !(e.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = e.getPos();
        BlockState state = level.getBlockState(pos);
        if (!Pollination.tendable(state)) return;
        GardenData garden = GardenData.get(level);
        long now = level.getGameTime();
        if (garden.thriving(pos, now)) {
            double chance = chanceOverride != null ? chanceOverride : MBConfig.EXTRA_GROWTH_CHANCE.get();
            if (level.getRandom().nextDouble() < chance) {
                extraStage(level, pos, state);
                state = level.getBlockState(pos);
            }
            // a working Mister: a little faster again (owner, 27 Dec)
            if (garden.misted(pos, now) && level.getRandom().nextDouble() < GardenRules.MISTER_GROWTH_CHANCE) {
                extraStage(level, pos, state);
                state = level.getBlockState(pos);
            }
        }
        var charms = PostIndex.charmsReaching(level, pos);
        boolean greater = Charms.has(charms, Charms.Kind.GREATER_WREATH);
        if (greater || Charms.has(charms, Charms.Kind.WREATH)) {
            double wreath = wreathChanceOverride != null ? wreathChanceOverride
                    : greater ? MBConfig.GREATER_WREATH_CHANCE.get() : MBConfig.WREATH_CHANCE.get();
            if (level.getRandom().nextDouble() < wreath) extraStage(level, pos, state);
        }
    }

    /** Grows the crop one stage, never past its last. */
    public static void extraStage(ServerLevel level, BlockPos pos, BlockState state) {
        int[] st = Pollination.stage(state);
        if (st == null || st[0] >= st[1]) return;
        BlockState next = null;
        if (state.getBlock() instanceof CropBlock c) next = c.getStateForAge(st[0] + 1);
        else if (state.getBlock() instanceof StemBlock) next = state.setValue(StemBlock.AGE, st[0] + 1);
        else for (Property<?> p : state.getProperties())
            if (p instanceof IntegerProperty ip && p.getName().equals("age")) next = state.setValue(ip, st[0] + 1);
        if (next == null) return;
        applying = true;
        try { level.setBlock(pos, next, 2); } finally { applying = false; }
    }
}
