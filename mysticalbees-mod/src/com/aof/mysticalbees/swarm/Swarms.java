package com.aof.mysticalbees.swarm;

import com.aof.mysticalbees.species.MysticalBee;
import net.minecraft.server.level.ServerLevel;

/**
 * Wild swarms (bible section 15; owner, 22 Dec: "Keep, deeper form"). This part: a bee Unhappy for three in-game days
 * leaves its hive for good (owner, 22 Dec), a bit of smoke and an angry buzz as it goes.
 */
public final class Swarms {
    public static void leaveUnhappy(ServerLevel level, MysticalBee bee) {
        forgetHome(bee);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, bee.getX(), bee.getY() + 0.6, bee.getZ(), 3, 0.3, 0.2, 0.3, 0);
        level.playSound(null, bee.blockPosition(), net.minecraft.sounds.SoundEvents.BEE_LOOP_AGGRESSIVE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.6F, 1.0F);
    }

    /** Vanilla keeps a bee's home in a field only its own save code sets, so the home is dropped through a save. */
    static void forgetHome(MysticalBee bee) {
        net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
        bee.addAdditionalSaveData(t);
        t.remove("HivePos");
        bee.readAdditionalSaveData(t);
    }

    private Swarms() {}
}
