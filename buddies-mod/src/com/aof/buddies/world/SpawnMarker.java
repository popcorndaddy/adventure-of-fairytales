package com.aof.buddies.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;

/** Stands in for a mob inside a structure template. Mobs placed straight from a template are set up while the world is
 *  still generating, which crashes on large structures; this marker waits for the chunk to be live, then spawns the real mob. */
public class SpawnMarker extends Entity {
    private CompoundTag spawn = new CompoundTag();

    public SpawnMarker(EntityType<?> type, Level level) { super(type, level); noPhysics = true; setInvisible(true); setNoGravity(true); }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag t) { spawn = t.getCompound("Spawn"); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.put("Spawn", spawn); }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }

    @Override
    public void tick() {
        if (!(level() instanceof ServerLevel sl)) return;
        CompoundTag tag = spawn.copy(); tag.remove("UUID");
        Entity e = EntityType.loadEntityRecursive(tag, sl, x -> { x.moveTo(getX(), getY(), getZ(), getYRot(), x.getXRot()); return x; });
        if (e != null) {
            if (e instanceof Mob m) m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(blockPosition()), MobSpawnType.STRUCTURE, null, tag);
            sl.addFreshEntityWithPassengers(e);
        }
        discard();
    }
}
