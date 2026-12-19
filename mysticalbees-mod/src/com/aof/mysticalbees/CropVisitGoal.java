package com.aof.mysticalbees;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Sends a bee to hover over a nearby crop it can tend (see Pollination.tendable) and pollinate it. */
public class CropVisitGoal extends Goal {
    static final String COOLDOWN = "mysticalbees_cd";
    private final Bee bee;
    private BlockPos target;
    private String species;
    private int ticks, hover;

    public CropVisitGoal(Bee bee) {
        this.bee = bee;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private ServerLevel level() { return (ServerLevel) bee.level(); }

    @Override
    public boolean canUse() {
        if (!(bee.level() instanceof ServerLevel level)) return false;
        if (bee.isAngry() || level.isRaining() || bee.isLeashed()) return false;
        if (level.getGameTime() < bee.getPersistentData().getLong(COOLDOWN)) return false;
        if (bee.getRandom().nextInt(20) != 0) return false;
        species = Pollination.species(bee);
        target = pickCrop(level, species);
        if (target == null) cooldown(100);
        return target != null;
    }

    /** Where to go next; today's bees search around themselves, our own species read their hive's list. */
    protected BlockPos pickCrop(ServerLevel level, String species) {
        return Pollination.findCrop(level, bee, species);
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && ticks < 400 && !bee.isAngry() && Pollination.visitable(level(), target, species);
    }

    @Override
    public void start() {
        ticks = 0;
        hover = 0;
        Vec3 c = spot();
        bee.getNavigation().moveTo(c.x, c.y, c.z, 1.0);
    }

    @Override
    public void stop() {
        if (target != null) cooldown(100);
        target = null;
        bee.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    private Vec3 spot() { return Vec3.atCenterOf(target).add(0, 0.7, 0); }

    private void cooldown(int t) {
        bee.getPersistentData().putLong(COOLDOWN, bee.level().getGameTime() + t);
    }

    @Override
    public void tick() {
        if (target == null) return;
        ticks++;
        Vec3 c = spot();
        if (bee.position().distanceToSqr(c) < 1.5) {
            hover++;
            bee.getNavigation().stop();
            double wob = Math.sin(hover * 0.3) * 0.15;
            bee.getMoveControl().setWantedPosition(c.x + wob, c.y, c.z - wob, 0.4);
            bee.getLookControl().setLookAt(target.getX() + 0.5, target.getY(), target.getZ() + 0.5);
            if (hover >= MBConfig.HOVER_TICKS.get()) {
                Pollination.visit(level(), target, species, bee);
                target = null;
                cooldown(MBConfig.VISIT_COOLDOWN.get());
            }
        } else if (ticks % 20 == 0 || bee.getNavigation().isDone()) {
            bee.getNavigation().moveTo(c.x, c.y, c.z, 1.0);
        }
    }
}
