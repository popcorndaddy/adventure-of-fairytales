package com.aof.mysticalbees.still;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/** Hives splashed with a Hive or Calm tonic, until when, per dimension. Saved so a tonic outlasts a reload. */
public class TonicMarks extends SavedData {
    public enum Kind { HIVE, CALM }
    /** Every this many ticks, bees in a Hive-tonic hive get the same time again. */
    static final int STEP = 20;
    private final Map<Long, long[]> marks = new HashMap<>();   // pos -> {hive until, calm until}

    public static TonicMarks get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TonicMarks::load, TonicMarks::new, "mysticalbees_tonics");
    }

    public void mark(BlockPos pos, Kind k, long until) {
        long[] m = marks.computeIfAbsent(pos.asLong(), p -> new long[2]);
        m[k.ordinal()] = Math.max(m[k.ordinal()], until);
        setDirty();
    }

    public boolean has(BlockPos pos, Kind k, long now) {
        long[] m = marks.get(pos.asLong());
        return m != null && m[k.ordinal()] > now;
    }

    /** Is this hive calmed by a Calm tonic? (read by HiveSurvey beside the Calm Hive upgrade) */
    public static boolean calm(ServerLevel level, BlockPos hive) { return get(level).has(hive, Kind.CALM, level.getGameTime()); }

    /** A Productive Bees hive (anything holding bees as Productive Bees does) at or right around where a tonic broke. */
    public static BlockPos hiveNear(ServerLevel level, BlockPos at) {
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
            BlockEntity be = level.getBlockEntity(p);
            if (be != null && holdsBees(be)) return p.immutable();
        }
        return null;
    }

    static boolean holdsBees(BlockEntity be) {
        var cap = cy.jdkdigital.productivebees.handler.bee.CapabilityBee.BEE;
        return cap != null && be.getCapability(cap).isPresent();
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel sl) || sl.getGameTime() % STEP != 0) return;
        TonicMarks data = get(sl);
        if (data.marks.isEmpty()) return;
        long now = sl.getGameTime();
        var it = data.marks.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            long[] m = en.getValue();
            if (m[0] <= now && m[1] <= now) { it.remove(); data.setDirty(); continue; }
            if (m[0] <= now) continue;
            BlockPos pos = BlockPos.of(en.getKey());
            if (!sl.isLoaded(pos)) continue;
            BlockEntity be = sl.getBlockEntity(pos);
            if (be == null || !holdsBees(be)) { it.remove(); data.setDirty(); continue; }   // the hive is gone
            be.getCapability(cy.jdkdigital.productivebees.handler.bee.CapabilityBee.BEE).ifPresent(h -> {
                for (var bee : h.getInhabitants()) bee.ticksInHive += TonicRules.hiveExtraTicks(STEP);
            });
            if (sl.random.nextInt(4) == 0)
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 1, 0.3, 0.05, 0.3, 0.0);
        }
    }

    public static TonicMarks load(CompoundTag tag) {
        TonicMarks d = new TonicMarks();
        for (Tag t : tag.getList("Marks", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            d.marks.put(c.getLong("Pos"), new long[]{c.getLong("Hive"), c.getLong("Calm")});
        }
        return d;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        marks.forEach((pos, m) -> {
            CompoundTag c = new CompoundTag();
            c.putLong("Pos", pos); c.putLong("Hive", m[0]); c.putLong("Calm", m[1]);
            l.add(c);
        });
        tag.put("Marks", l);
        return tag;
    }
}
