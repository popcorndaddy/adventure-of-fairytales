package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.EnumSet;

/** Rabbits keep away from Scarecrows: one that comes within 10 blocks hops off to somewhere farther away. */
public class FleeScarecrowGoal extends Goal {
    public static final double REACH = 10;
    final PathfinderMob mob;
    Vec3 to;

    FleeScarecrowGoal(PathfinderMob mob) { this.mob = mob; setFlags(EnumSet.of(Flag.MOVE)); }

    @SubscribeEvent public static void joined(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof Rabbit r) r.goalSelector.addGoal(2, new FleeScarecrowGoal(r));
    }

    @Override public boolean canUse() {
        if ((mob.tickCount + mob.getId()) % 10 != 0) return false;
        BlockPos s = ScarecrowBlockEntity.near(mob.level(), mob.position(), REACH);
        if (s == null) return false;
        to = DefaultRandomPos.getPosAway(mob, 16, 7, Vec3.atBottomCenterOf(s));
        return to != null;
    }
    @Override public void start() { mob.getNavigation().moveTo(to.x, to.y, to.z, 1.6); }
    @Override public boolean canContinueToUse() { return !mob.getNavigation().isDone(); }
}
