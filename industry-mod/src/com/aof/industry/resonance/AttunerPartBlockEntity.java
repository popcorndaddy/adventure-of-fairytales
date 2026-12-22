package com.aof.industry.resonance;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Only the client's motion for the Attuner's Column and Crown (nothing is saved). The rings and the crystal ease up to speed when
 * the Basin starts attuning and ease back down to a slow idle drift when it stops, so nothing starts or stops with a jerk.
 */
public class AttunerPartBlockEntity extends BlockEntity {
    public float speed, angle, prevAngle;   // degrees a tick, and the turn this tick and last
    public int age;

    public AttunerPartBlockEntity(BlockPos p, BlockState s) { super(Registry.RESONANCE_ATTUNER_PART_BE.get(), p, s); }

    public static void clientTick(Level level, BlockPos pos, BlockState s, AttunerPartBlockEntity e) {
        boolean crown = s.getBlock() instanceof AttunerPartBlock b && b.crown();
        AttunerBlockEntity basin = AttunerPartBlock.basin(level, pos, crown);
        boolean working = basin != null && basin.attuning();
        float target = working ? (crown ? 4.0f : 6.0f) : (crown ? 0.8f : 0.3f);
        e.speed += (target - e.speed) * 0.04f;   // about two seconds to come up to speed or settle
        e.prevAngle = e.angle;
        e.angle += e.speed;
        e.age++;
    }
}
