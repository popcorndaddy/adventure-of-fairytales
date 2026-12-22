package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * A Resonance Cell: a jar that holds Resonance (50,000 by default). Cells stacked on top of each other act as one store, filling
 * from the bottom and emptying from the top, so a stack's light rises and falls like one tall jar.
 */
public class CellBlockEntity extends BlockEntity {
    private long stored;

    public CellBlockEntity(BlockPos p, BlockState s) { super(Registry.RESONANCE_CELL_BE.get(), p, s); }

    public static long capacity() { return ServerConfig.CELL_CAPACITY.get(); }
    public long stored() { return stored; }

    /** The stack this Cell belongs to, bottom first. */
    public List<CellBlockEntity> stack() {
        List<CellBlockEntity> out = new ArrayList<>();
        if (level == null) return out;
        BlockPos p = worldPosition;
        while (level.getBlockEntity(p.below()) instanceof CellBlockEntity) p = p.below();
        while (level.getBlockEntity(p) instanceof CellBlockEntity c) { out.add(c); p = p.above(); }
        return out;
    }

    /** Puts Resonance into the stack (bottom first); returns how much went in. */
    public long insert(long amount, boolean simulate) { return move(amount, simulate, true); }
    /** Takes Resonance from the stack (top first); returns how much came out. */
    public long extract(long amount, boolean simulate) { return move(amount, simulate, false); }

    private long move(long amount, boolean simulate, boolean in) {
        List<CellBlockEntity> st = stack();
        long[] v = new long[st.size()];
        for (int i = 0; i < v.length; i++) v[i] = st.get(i).stored;
        long done = in ? ResonanceFlow.fill(v, capacity(), amount) : ResonanceFlow.drain(v, amount);
        if (!simulate && done > 0) for (int i = 0; i < v.length; i++) st.get(i).set(v[i]);
        return done;
    }
    /** What the whole stack holds and can hold. */
    public long[] stackTotals() {
        long have = 0, cap = 0;
        for (CellBlockEntity c : stack()) { have += c.stored; cap += capacity(); }
        return new long[]{have, cap};
    }

    void set(long v) {
        if (v == stored) return;
        stored = v; setChanged(); refresh();
    }
    /** Brings the jar's light in line with its charge (also after it's placed with charge kept from breaking). */
    void refresh() {
        int lvl = ResonanceFlow.cellLevel(stored, capacity());
        if (level != null && !level.isClientSide && getBlockState().getValue(CellBlock.LEVEL) != lvl)
            level.setBlock(worldPosition, getBlockState().setValue(CellBlock.LEVEL, lvl), 3);
    }

    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.putLong("Resonance", stored); }
    @Override public void load(CompoundTag t) { super.load(t); stored = t.getLong("Resonance"); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    /** The nearest Cell stack with room within reach blocks of pos, by the stack's bottom Cell; null if none. */
    public static CellBlockEntity nearestWithRoom(Level level, BlockPos pos, int reach) {
        CellBlockEntity best = null; double bestD = Double.MAX_VALUE;
        int cr = (reach >> 4) + 1;
        for (int cx = (pos.getX() >> 4) - cr; cx <= (pos.getX() >> 4) + cr; cx++)
            for (int cz = (pos.getZ() >> 4) - cr; cz <= (pos.getZ() >> 4) + cr; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (!(be instanceof CellBlockEntity c) || level.getBlockEntity(c.worldPosition.below()) instanceof CellBlockEntity) continue;
                    double d = c.worldPosition.distSqr(pos);
                    if (d > (double) reach * reach || d >= bestD || c.insert(1, true) <= 0) continue;
                    best = c; bestD = d;
                }
            }
        return best;
    }

    /** Takes up to amount Resonance from the Cell stacks within reach blocks of pos, nearest first (all or nothing when
     *  whole is true); returns how much came out. Used by the Rune Table and the Kindling sigil (Ch 11). */
    public static long draw(Level level, BlockPos pos, int reach, long amount, boolean whole) {
        List<CellBlockEntity> stacks = new ArrayList<>();
        int cr = (reach >> 4) + 1;
        for (int cx = (pos.getX() >> 4) - cr; cx <= (pos.getX() >> 4) + cr; cx++)
            for (int cz = (pos.getZ() >> 4) - cr; cz <= (pos.getZ() >> 4) + cr; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (be instanceof CellBlockEntity c && !(level.getBlockEntity(c.worldPosition.below()) instanceof CellBlockEntity)
                            && c.worldPosition.distSqr(pos) <= (double) reach * reach) stacks.add(c);
            }
        stacks.sort(java.util.Comparator.comparingDouble(c -> c.worldPosition.distSqr(pos)));
        if (whole) {
            long have = 0;
            for (CellBlockEntity c : stacks) have += c.extract(amount - have, true);
            if (have < amount) return 0;
        }
        long got = 0;
        for (CellBlockEntity c : stacks) { if (got >= amount) break; got += c.extract(amount - got, false); }
        return got;
    }
}
