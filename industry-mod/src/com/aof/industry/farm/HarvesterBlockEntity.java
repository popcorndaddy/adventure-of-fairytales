package com.aof.industry.farm;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

/** The Harvester: picks grown crops, any mod's, in a 9x9 area in front of it, one at a time, and replants them. */
public final class HarvesterBlockEntity extends FarmMachineBlockEntity {
    private BlockPos target;
    public HarvesterBlockEntity(BlockPos p, BlockState s) { super(Registry.HARVESTER_BE.get(), p, s, 0, 9); }
    @Override protected boolean find() {
        if (target != null && level.isLoaded(target) && Crops.grown(level, target, level.getBlockState(target))) return true;
        target = null;
        for (BlockPos p : ahead(ServerConfig.HARVESTER_AREA.get(), 1, 1)) if (level.isLoaded(p) && Crops.grown(level, p, level.getBlockState(p))) { target = p.immutable(); return true; }
        return false;
    }
    @Override protected void act() {
        level.playSound(null, target, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.7f, 0.9f);
        gather(Crops.pick((ServerLevel) level, target)); target = null;
    }
    @Override protected double seconds() { return ServerConfig.HARVESTER_SECONDS.get(); }
}
