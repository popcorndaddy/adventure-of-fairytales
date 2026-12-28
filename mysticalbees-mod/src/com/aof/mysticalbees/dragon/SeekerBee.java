package com.aof.mysticalbees.dragon;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/**
 * A thrown Seeker Bee (rework batch 6): flies a short way toward a stage 5 dragon like an Eye of Ender, leaving a trail in
 * its dragon's colour, then drops back as an item or, now and then, is used up (vanilla's one in five).
 */
public class SeekerBee extends EyeOfEnder {
    public SeekerBee(EntityType<? extends SeekerBee> type, Level level) {
        super(type, level);
    }

    public SeekerBee(Level level, double x, double y, double z) {
        this(Dragon.SEEKER_BEE.get(), level);
        setPos(x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && tickCount % 2 == 0) {
            int c = SeekerBeeItem.colour(getItem());
            level().addParticle(new DustParticleOptions(new Vector3f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f), 1.0F),
                    getX(), getY() - 0.2, getZ(), 0, 0, 0);
        }
    }
}
