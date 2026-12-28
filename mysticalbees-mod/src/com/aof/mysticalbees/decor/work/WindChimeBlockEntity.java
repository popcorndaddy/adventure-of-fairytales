package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The chime's pieces swing as five pendulums of different lengths, pushed by the wind with a little noise of their
 * own so they never move together. A piece rings each time it swings out past a set angle fast enough, as a real
 * chime clinks when its tubes meet; each piece has its own note from a pentatonic scale, so any mix sounds pleasant.
 */
public class WindChimeBlockEntity extends BlockEntity {
    public static final int PIECES = 5, TAP = 1;
    /** String lengths in pixels, and each piece's note (note block pitches on a pentatonic scale). */
    public static final float[] LENGTH = {5, 7, 6, 8, 6};
    public static final float[] PITCH = {0.749f, 0.841f, 1.0f, 1.122f, 1.335f};
    public static final float RING_ANGLE = 0.15f, RING_SPEED = 0.02f;
    /** Tuned by simulation (tools/quality/rework_b7/chime_sim.py): about 5 clinks a minute on a calm day, 30 in rain, 120 in a storm. */
    public static final float PUSH = 0.013f;
    public final Motion.Pendulum[] swing = new Motion.Pendulum[PIECES];
    final int[] rang = new int[PIECES];
    public int signal;

    public WindChimeBlockEntity(BlockPos pos, BlockState s) {
        super(Work.CHIME_BE.get(), pos, s);
        // a longer string swings more slowly: pull = g / L
        for (int i = 0; i < PIECES; i++) swing[i] = new Motion.Pendulum(0.32f / LENGTH[i], 0.02f);
    }

    public static boolean outdoors(Level l, BlockPos p) { return l.canSeeSky(p); }

    void serverTick(ServerLevel level, BlockPos pos, BlockState s) {
        if ((level.getGameTime() & 15) != 0) return;
        int n = outdoors(level, pos) ? Wind.signal(Wind.strength(level.getGameTime(), level.isRaining(), level.isThundering())) : 0;
        if (n != signal) { signal = n; level.updateNeighborsAt(pos, s.getBlock()); }
    }

    /** Push each piece by the wind (outdoors) and ring the ones that swing out fast enough. Runs on the client only. */
    void clientTick(Level level, BlockPos pos) {
        double t = level.getGameTime();
        float wind = outdoors(level, pos) ? Wind.strength(t, level.isRaining(), level.isThundering()) : 0f;
        for (int i = 0; i < PIECES; i++) {
            float noise = (float) (Math.sin(t * 0.13 + i * 2.1) * 0.6 + Math.sin(t * 0.051 + i * 4.7) * 0.4);
            float force = wind * PUSH * (0.3f + noise);
            Motion.Pendulum p = swing[i];
            float before = Math.abs(p.angle);
            p.step(force, 1f);
            if (rang[i] > 0) rang[i]--;
            if (rang[i] == 0 && before < RING_ANGLE && Math.abs(p.angle) >= RING_ANGLE && Math.abs(p.speed) > RING_SPEED) {
                rang[i] = 8;
                level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, SoundEvents.NOTE_BLOCK_CHIME.value(),
                        SoundSource.BLOCKS, 0.12f + Math.min(0.2f, Math.abs(p.speed) * 2), PITCH[i], false);
            }
        }
    }

    @Override public boolean triggerEvent(int id, int arg) {
        if (id != TAP) return super.triggerEvent(id, arg);
        for (int i = 0; i < PIECES; i++) swing[i].speed += (i % 2 == 0 ? 0.09f : -0.08f) * (1 + i * 0.1f);   // a hand brushes through them
        return true;
    }
}
