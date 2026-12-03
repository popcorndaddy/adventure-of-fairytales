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
        if ("aof_buddies:gate_rig".equals(spawn.getString("id"))) { glueGate(sl); discard(); return; }
        CompoundTag tag = spawn.copy(); tag.remove("UUID");
        Entity e = EntityType.loadEntityRecursive(tag, sl, x -> { x.moveTo(getX(), getY(), getZ(), getYRot(), x.getXRot()); return x; });
        if (e != null) {
            if (e instanceof Mob m) m.finalizeSpawn(sl, sl.getCurrentDifficultyAt(blockPosition()), MobSpawnType.STRUCTURE, null, tag);
            sl.addFreshEntityWithPassengers(e);
        }
        discard();
    }

    /** Glue the castle portcullis (the iron bars connected to this spot) into one piece so Create's rope pulley lifts it whole. */
    private void glueGate(ServerLevel sl) {
        net.minecraft.core.BlockPos start = blockPosition();
        java.util.ArrayDeque<net.minecraft.core.BlockPos> q = new java.util.ArrayDeque<>(); java.util.Set<net.minecraft.core.BlockPos> seen = new java.util.HashSet<>();
        for (net.minecraft.core.BlockPos p : new net.minecraft.core.BlockPos[]{start, start.below(), start.above()})
            if (sl.getBlockState(p).is(net.minecraft.world.level.block.Blocks.IRON_BARS)) { q.add(p); seen.add(p); break; }
        int x0 = Integer.MAX_VALUE, y0 = x0, z0 = x0, x1 = Integer.MIN_VALUE, y1 = x1, z1 = x1;
        while (!q.isEmpty() && seen.size() < 4000) {
            net.minecraft.core.BlockPos p = q.poll();
            x0 = Math.min(x0, p.getX()); y0 = Math.min(y0, p.getY()); z0 = Math.min(z0, p.getZ());
            x1 = Math.max(x1, p.getX()); y1 = Math.max(y1, p.getY()); z1 = Math.max(z1, p.getZ());
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
                net.minecraft.core.BlockPos n = p.relative(d);
                if (seen.add(n) && sl.getBlockState(n).is(net.minecraft.world.level.block.Blocks.IRON_BARS)) q.add(n); 
            }
        }
        if (x0 == Integer.MAX_VALUE) return;
        try {
            Class<?> c = Class.forName("com.simibubi.create.content.contraptions.glue.SuperGlueEntity");
            Object glue = c.getConstructor(Level.class, net.minecraft.world.phys.AABB.class)
                    .newInstance(sl, new net.minecraft.world.phys.AABB(x0, y0, z0, x1 + 1, y1 + 1, z1 + 1));
            sl.addFreshEntity((Entity) glue);
        } catch (Throwable t) { org.slf4j.LoggerFactory.getLogger("aof_buddies").warn("Couldn't glue castle gate at {}: {}", start, t.toString()); }
    }
}
