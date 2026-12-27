package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.species.HiveSurvey;
import com.aof.mysticalbees.species.MysticalBee;
import com.aof.mysticalbees.species.SpeciesItems;
import com.aof.mysticalbees.species.jobs.JobRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * What a bee brings home from a rare combination (ComboRules), added to its normal produce as Productive Bees hands
 * it to the hive (mixin/BeeProduceMixin): Mist Pollen from a steam garden, Ghost Comb from a moonlit graveyard and
 * Hush Comb from a silent grove.
 */
public final class Combos {
    /** Test hook for /mysticalbees selftest: when set, every combination that applies gives its item. */
    public static boolean alwaysForTest;

    public static List<ItemStack> extras(Level lvl, Bee bee) {
        List<ItemStack> out = new ArrayList<>();
        if (!(lvl instanceof ServerLevel level) || !(bee instanceof MysticalBee mb)) return out;
        BlockPos hive = home(level, bee);
        if (hive == null) return out;
        String species = mb.speciesId().substring(mb.speciesId().indexOf(':') + 1);
        var hives = HiveSurvey.around(level, hive).neighbours();
        var rand = level.getRandom();
        if (ComboRules.steamGarden(species, hives) && (alwaysForTest || rand.nextDouble() < ComboRules.MIST_CHANCE))
            out.add(new ItemStack(SpeciesItems.MIST_POLLEN.get()));
        if (ComboRules.ghostComb(species, hives, level.getMoonPhase(), JobRules.night(level.getDayTime()))
                && (alwaysForTest || rand.nextDouble() < ComboRules.ghostChance(level.getMoonPhase())))
            out.add(new ItemStack(SpeciesItems.GHOST_COMB.get()));
        if (ComboRules.hushComb(species, hives) && (alwaysForTest || rand.nextDouble() < ComboRules.HUSH_CHANCE))
            out.add(new ItemStack(SpeciesItems.HUSH_COMB.get()));
        return out;
    }

    /** The bee's hive: the one it calls home, or, for a bee just let out with none saved, the hive it came out of. */
    static BlockPos home(ServerLevel level, Bee bee) {
        BlockPos hive = bee.getHivePos();
        if (hive != null) return hive;
        if (!bee.isAddedToWorld()) return null;   // Productive Bees' filter upgrade asks about a bee that is in no world
        BlockPos at = bee.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1)))
            if (level.getBlockEntity(p) instanceof BeehiveBlockEntity) return p.immutable();
        return null;
    }

    private Combos() {}
}
