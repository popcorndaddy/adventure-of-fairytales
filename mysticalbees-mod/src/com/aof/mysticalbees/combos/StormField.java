package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.Pollination;
import com.aof.mysticalbees.garden.GardenData;
import com.aof.mysticalbees.garden.GardenEvents;
import com.aof.mysticalbees.species.jobs.BeeJobGoal;
import com.aof.mysticalbees.species.jobs.HiveMarks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The storm-fed field (owner, 22 Dec: "would be cool to see a little more from"): in a thunderstorm, once a minute each
 * Thriving crop within 8 blocks of a working Thunder Bee hive grows a stage, and one time in four a harmless bolt (no
 * fire, no damage) strikes one of those crops and leaves Charged Pollen beside it. Hybrid seeds turn up three times
 * as often on those crops (garden/Hybrids asks {@link #inField}).
 */
public final class StormField {
    /** Test hook for /mysticalbees selftest: when set, every pass strikes. */
    public static boolean boltForTest;

    /** Is this crop in a storm field right now? */
    public static boolean inField(ServerLevel level, BlockPos crop) {
        if (!level.isThundering()) return false;
        for (BlockPos hive : HiveMarks.thunderHives(level)) if (ComboRules.inStormField(Math.sqrt(hive.distSqr(crop)))) return true;
        return false;
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || !ComboRules.stormPass(level.isThundering(), level.getGameTime())) return;
        pass(level);
    }

    /** One storm pass: returns the crops that grew (for the self-test). */
    public static List<BlockPos> pass(ServerLevel level) {
        List<BlockPos> grew = new ArrayList<>();
        Set<BlockPos> hives = HiveMarks.thunderHives(level);
        if (hives.isEmpty()) return grew;
        long now = level.getGameTime();
        GardenData garden = GardenData.get(level);
        List<BlockPos> field = new ArrayList<>();
        garden.forEachThriving(now, (pos, plot) -> {
            for (BlockPos hive : hives) if (ComboRules.inStormField(Math.sqrt(hive.distSqr(pos)))) { field.add(pos); return; }
        });
        for (BlockPos pos : field) {
            if (!BeeJobGoal.active(level, pos)) continue;
            var state = level.getBlockState(pos);
            if (!Pollination.tendable(state)) continue;
            int[] st = Pollination.stage(state);
            if (st != null && st[0] < st[1]) {
                GardenEvents.extraStage(level, pos, state);
                grew.add(pos);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.02);
            }
        }
        if (!field.isEmpty() && (boltForTest || level.getRandom().nextInt(ComboRules.BOLT_ONE_IN) == 0)) {
            BlockPos at = field.get(level.getRandom().nextInt(field.size()));
            if (BeeJobGoal.active(level, at)) strike(level, at);
        }
        return grew;
    }

    /** A bolt that is only for show (no fire, hurts nothing), leaving Charged Pollen on the crop. */
    static void strike(ServerLevel level, BlockPos crop) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(crop.getX() + 0.5, crop.getY(), crop.getZ() + 0.5);
            bolt.setVisualOnly(true);
            bolt.getPersistentData().putBoolean(com.aof.mysticalbees.breeding.LightningMutation.SHOW_ONLY, true);
            level.addFreshEntity(bolt);
        }
        ItemEntity pollen = new ItemEntity(level, crop.getX() + 0.5, crop.getY() + 0.6, crop.getZ() + 0.5,
                new ItemStack(MysticalBees.CHARGED_POLLEN.get()));
        pollen.setDeltaMovement(0, 0.12, 0);
        level.addFreshEntity(pollen);
    }

    private StormField() {}
}
