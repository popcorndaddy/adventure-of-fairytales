package com.aof.mysticalbees.breeding;

import com.aof.mysticalbees.nests.WildNest;
import com.aof.mysticalbees.species.SpeciesItems;
import com.aof.mysticalbees.species.jobs.JobRules;
import cy.jdkdigital.productivebees.common.block.entity.AdvancedBeehiveBlockEntityAbstract;
import cy.jdkdigital.productivebees.common.block.entity.AdvancedBeehiveBlockEntityAbstract.Inhabitant;
import cy.jdkdigital.productivebees.handler.bee.CapabilityBee;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Thunder Bees come from lightning: a real strike (not one only for show, like the Thunder Bee's own storm guard)
 * within 8 blocks of a hive or nest with Gale Bees inside has a one in four chance to turn one of them into a Thunder
 * Bee, and the fifth strike near the same hive always does. The changed bee keeps its genes and its name. Only hives
 * in range are looked at, through the point-of-interest map, so a strike costs no wider search.
 */
public class LightningMutation {
    static final String GALE = "mysticalbees:gale_bee";
    static final String THUNDER = "mysticalbees:thunder_bee";
    /** Marks a bolt that is only for show (the storm guard's), which changes no bees. */
    public static final String SHOW_ONLY = "mysticalbees_show_only";
    /** Strikes that changed nothing, per hive (dimension and position); cleared when the hive changes a bee. */
    private static final Map<String, Integer> MISSES = new HashMap<>();

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getEntity() instanceof LightningBolt bolt)
                || bolt.getPersistentData().getBoolean(SHOW_ONLY)) return;
        strike(level, bolt.blockPosition());
    }

    /** A lightning rod on top of the hive or right beside it (owner, 27 Dec: "next to it or ontop"). */
    static boolean rodNear(ServerLevel level, BlockPos hive) {
        for (BlockPos p : BlockPos.betweenClosed(hive.offset(-1, 0, -1), hive.offset(1, 1, 1)))
            if (level.isLoaded(p) && level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD)) return true;
        return false;
    }

    static void strike(ServerLevel level, BlockPos at) {
        List<BlockPos> hives = level.getPoiManager()
                .findAll(h -> h.is(PoiTypeTags.BEE_HOME) || WildNest.isWildNest(h), p -> true, at, JobRules.LIGHTNING_RANGE,
                        PoiManager.Occupancy.ANY)
                .sorted(Comparator.comparingDouble(p -> p.distSqr(at))).toList();
        boolean changed = false;
        for (BlockPos hive : hives) {
            if (!level.isLoaded(hive) || !(level.getBlockEntity(hive) instanceof AdvancedBeehiveBlockEntityAbstract be)) continue;
            List<Inhabitant> bees = new ArrayList<>(be.getBeeList());
            List<Integer> gale = new ArrayList<>();
            for (int i = 0; i < bees.size(); i++) if (GALE.equals(bees.get(i).nbt.getString("id"))) gale.add(i);
            if (gale.isEmpty()) continue;
            String key = level.dimension().location() + "@" + hive.asLong();
            int misses = MISSES.getOrDefault(key, 0);
            if (!changed && JobRules.lightningChanges(misses, true, level.getRandom().nextDouble())) {
                int i = gale.get(level.getRandom().nextInt(gale.size()));
                Inhabitant old = bees.get(i);
                old.nbt.putString("id", THUNDER);   // genes, name and everything else stay as they were
                String egg = com.aof.mysticalbees.species.EasterEggs.roll("thunder_bee", level.getRandom(),
                        level.isThundering(), rodNear(level, hive));
                if (egg.isEmpty()) old.nbt.remove("MBEgg"); else old.nbt.putString("MBEgg", egg);
                if (!egg.isEmpty()) {   // Thor is slightly stronger, as when he appears any other way
                    old.nbt.putInt("bee_productivity", Math.min(3, old.nbt.getInt("bee_productivity") + 1));
                    old.nbt.putInt("bee_endurance", Math.min(3, old.nbt.getInt("bee_endurance") + 1));
                }
                String name = old.nbt.contains("CustomName") ? old.localizedName : egg.isEmpty()
                        ? SpeciesItems.THUNDER_BEE.get().getDescription().getString()
                        : net.minecraft.network.chat.Component.translatable("entity.mysticalbees.egg." + egg).getString();
                Inhabitant now = new Inhabitant(old.nbt, old.ticksInHive, old.minOccupationTicks, old.flowerPos, name);
                bees.set(i, now);
                be.getCapability(CapabilityBee.BEE).ifPresent(h -> h.setInhabitants(bees));
                be.setChanged();
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hive.getX() + 0.5, hive.getY() + 0.7, hive.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.05);
                MISSES.remove(key);
                changed = true;   // one bee per strike
            } else if (!changed) {   // a hive only counts a miss when it had its own chance this strike
                if (MISSES.size() > 4096) MISSES.clear();
                MISSES.put(key, misses + 1);
            }
        }
    }
}
