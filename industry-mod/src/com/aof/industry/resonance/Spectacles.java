package com.aof.industry.resonance;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.assembler.AssemblerBlockEntity;
import com.aof.industry.assembler.StorageNet;
import com.aof.industry.power.PowerReading;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The server's half of the Inspector's Spectacles: it tells the wearer what nearby Assemblers reach, and answers readouts. */
public final class Spectacles {
    private Spectacles() {}

    /** Every 2 seconds, for each player wearing the spectacles: the storage and machines joined to Assemblers in range. */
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
        Net.to(p, new Net.SpectaclesView(new ArrayList<>(storage), new ArrayList<>(machines)));
    }

    /** The wearer looks at a block: send back its readout, if it has one. */
    public static void ask(ServerPlayer p, BlockPos pos) {
        if (!SpectaclesItem.worn(p) || !pos.closerToCenterThan(p.getEyePosition(), 8) || !p.level().isLoaded(pos)) return;
        Net.to(p, new Net.SpectaclesSay(pos, readout(p.serverLevel(), pos)));
    }

    /** A few plain lines on what a block is doing. Empty when there's nothing to say. */
    static List<Component> readout(ServerLevel level, BlockPos pos) {
        List<Component> out = new ArrayList<>();
        var state = level.getBlockState(pos);
        if (state.is(Registry.BUDDING_RESONANCE.get())) {
            int ripe = 0, growing = 0, empty = 0;
            for (ResonanceRules.Stage s : BuddingResonanceBlock.faces(level, pos))
                switch (s) { case CLUSTER -> ripe++; case SLIVER, BLOOM -> growing++; default -> empty++; }
            out.add(Component.translatable("spectacles.aof_industry.stone.ripe", ripe));
            out.add(Component.translatable("spectacles.aof_industry.stone.growing", growing));
            double secs = ResonanceRules.secondsPerStep(ServerConfig.RESONANCE_GROWTH.get(), level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING));
            out.add(Double.isInfinite(secs) ? Component.translatable("spectacles.aof_industry.stone.stopped")
                    : Component.translatable("spectacles.aof_industry.stone.pace", ResonanceRules.roughly(secs)));
            return out;
        }
        if (state.getBlock() instanceof ResonanceCrystalBlock.Drainable d) {
            int step = state.getValue(ResonanceCrystalBlock.Drainable.DRAIN);
            out.add(step == 2 ? Component.translatable("spectacles.aof_industry.crystal.drained")
                    : Component.translatable("spectacles.aof_industry.crystal.holds", PowerReading.number((long) (d.holds() - ResonanceFlow.startingDrawn(step, d.holds())))));
            return out;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof AttunerPartBlockEntity) {
            AttunerBlockEntity a = AttunerPartBlock.basin(level, pos, state.getBlock() instanceof AttunerPartBlock b && b.crown());
            out.add(a != null ? a.status() : Component.translatable("block.aof_industry.resonance_attuner.no_basin"));
            return out;
        }
        if (be instanceof CellBlockEntity c) {
            long[] t = c.stackTotals();
            out.add(Component.translatable("block.aof_industry.resonance_cell.holds", PowerReading.number(t[0]), PowerReading.number(t[1])));
            return out;
        }
        if (be instanceof AttunerBlockEntity a) { out.add(a.status()); return out; }
        if (be instanceof ExtractorBlockEntity x) { out.add(x.status()); return out; }
        if (be instanceof AssemblerBlockEntity a) {
            StorageNet net = a.reach();
            out.add(Component.translatable("spectacles.aof_industry.assembler", net.size(), net.machines().size()));
        }
        if (be instanceof PowerReading.Source src) {
            PowerReading r = src.power();
            out.add(Component.translatable(r.state().key()));
            if (r.left() > 0) out.add(Component.translatable("spectacles.aof_industry.fuel", PowerReading.number(r.left() / 20)));
            if (r.makes() >= 0) out.add(Component.translatable("spectacles.aof_industry.makes", r.makes()));
        }
        return out;
    }
}
