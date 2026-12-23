package com.aof.mysticalbees.species;

import com.aof.mysticalbees.CropVisitGoal;
import com.aof.mysticalbees.Pollination;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Crop tending for our own species: the same flight, hover and visit as today's bees (CropVisitGoal), but the next
 * crop comes from the hive's list (HiveCrops) instead of a search around the bee. A bee with no hive tends nothing.
 */
public class HiveTendGoal extends CropVisitGoal {
    /** At most this many list entries are checked per search, so a long list never costs much in one tick. */
    static final int CHECKS = 4;
    private final MysticalBee bee;
    private int turn;

    public HiveTendGoal(MysticalBee bee) {
        super(bee);
        this.bee = bee;
    }

    @Override
    protected BlockPos pickCrop(ServerLevel level, String species) {
        SpeciesData d = bee.species();
        BlockPos hive = bee.getHivePos();
        if (d == null || !d.tendsCrops() || hive == null) return null;
        HiveCropList list = HiveCrops.forHive(level, hive, d.tendRadius());
        for (int i = 0; i < Math.min(list.size(), CHECKS); i++) {
            long p = list.next(turn++);
            if (p == HiveCropList.NONE) return null;
            BlockPos pos = BlockPos.of(p);
            if (!level.isLoaded(pos)) continue;
            if (!Pollination.tendable(level.getBlockState(pos))) { list.remove(pos.getX(), pos.getY(), pos.getZ()); continue; }
            if (Pollination.visitable(level, pos, species)) return pos;
        }
        return null;
    }
}
