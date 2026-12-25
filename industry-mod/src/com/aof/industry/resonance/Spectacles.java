package com.aof.industry.resonance;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.assembler.AssemblerBlockEntity;
import com.aof.industry.assembler.StorageNet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The server's half of the Inspector's Spectacles (walkthrough, 23 Dec): it tells the wearer where the Resonance crystals around them
 * are, through stone, and how much each still holds; and what nearby Assemblers reach. Machine readouts are left to Jade.
 */
public final class Spectacles {
    private Spectacles() {}

    /** Every 2 seconds, for each player wearing the spectacles. */
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 40 != 0 || !SpectaclesItem.worn(p)) return;
        ServerLevel level = p.serverLevel();
        int range = ServerConfig.SPECTACLES_RANGE.get();
        Set<BlockPos> storage = new LinkedHashSet<>(), machines = new LinkedHashSet<>();
        int cx = p.blockPosition().getX() >> 4, cz = p.blockPosition().getZ() >> 4, cr = (range >> 4) + 2;
        for (int x = cx - cr; x <= cx + cr; x++) for (int z = cz - cr; z <= cz + cr; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
            if (chunk == null) continue;
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                if (!(be instanceof AssemblerBlockEntity a) || !be.getBlockPos().closerThan(p.blockPosition(), range + 16)) continue;
                StorageNet net = a.reach();
                for (BlockPos b : net.blocks()) if (b.closerThan(p.blockPosition(), range)) storage.add(b);
                for (var m : net.machines()) if (m.pos().closerThan(p.blockPosition(), range)) machines.add(m.pos());
                machines.add(be.getBlockPos());
            }
        }
        Net.to(p, new Net.SpectaclesView(new ArrayList<>(storage), new ArrayList<>(machines), crystals(level, p.blockPosition(), ServerConfig.SPECTACLES_CRYSTALS.get())));
    }

    /** One crystal the wearer can see: where, how much Raw Resonance it holds (mB), and whether it's a Budding Resonance. */
    public record Crystal(BlockPos pos, long holds, boolean budding) {}

    /** Every Resonance crystal and Budding Resonance within {@code r} blocks, nearest first, at most 96. Sections with no
     *  Resonance in them are skipped whole. */
    static List<Crystal> crystals(ServerLevel level, BlockPos at, int r) {
        List<Crystal> out = new ArrayList<>();
        int minS = level.getSectionIndex(Math.max(level.getMinBuildHeight(), at.getY() - r)), maxS = level.getSectionIndex(Math.min(level.getMaxBuildHeight() - 1, at.getY() + r));
        for (int cx = (at.getX() - r) >> 4; cx <= (at.getX() + r) >> 4; cx++) for (int cz = (at.getZ() - r) >> 4; cz <= (at.getZ() + r) >> 4; cz++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) continue;
            for (int si = minS; si <= maxS; si++) {
                LevelChunkSection sec = chunk.getSection(si);
                if (sec.hasOnlyAir() || !sec.getStates().maybeHas(Spectacles::resonance)) continue;
                int y0 = level.getSectionYFromSectionIndex(si) << 4;
                for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                    BlockState s = sec.getBlockState(x, y, z);
                    if (!resonance(s)) continue;
                    BlockPos p = new BlockPos((cx << 4) + x, y0 + y, (cz << 4) + z);
                    if (!p.closerThan(at, r)) continue;
                    if (s.is(Registry.BUDDING_RESONANCE.get())) { out.add(new Crystal(p, 0, true)); continue; }
                    var d = (ResonanceCrystalBlock.Drainable) s.getBlock(); int step = s.getValue(ResonanceCrystalBlock.Drainable.DRAIN);
                    out.add(new Crystal(p, step == ResonanceCrystalBlock.Drainable.EMPTY ? 0 : (long) (d.holds() - ResonanceFlow.startingDrawn(step, d.holds())), false));
                }
            }
        }
        out.sort(java.util.Comparator.comparingDouble(c -> c.pos().distSqr(at)));
        return out.size() > 96 ? new ArrayList<>(out.subList(0, 96)) : out;
    }
    private static boolean resonance(BlockState s) { return s.is(Registry.BUDDING_RESONANCE.get()) || s.getBlock() instanceof ResonanceCrystalBlock.Drainable; }
}
