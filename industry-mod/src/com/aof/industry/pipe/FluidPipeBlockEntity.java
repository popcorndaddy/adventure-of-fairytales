package com.aof.industry.pipe;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.List;

/** One Fluid Pipe. Nothing waits in the pipes: an Output end moves what the far tanks have room for, so nothing can be lost. */
public final class FluidPipeBlockEntity extends BlockEntity {
    private static final int EVERY = 5;
    private final SideMode[] modes = new SideMode[6];
    private int wait;
    public FluidPipeBlockEntity(BlockPos p, BlockState s) { super(Registry.FLUID_PIPE_BE.get(), p, s); java.util.Arrays.fill(modes, SideMode.IMPORT); }
    public SideMode mode(Direction d) { return modes[d.get3DDataValue()]; }
    public PipeTier tier() { return getBlockState().getBlock() instanceof FluidPipeBlock b ? b.tier : PipeTier.COPPER; }
    public void setMode(Direction d, SideMode m) {
        modes[d.get3DDataValue()] = m; setChanged();
        if (level == null) return;
        level.setBlock(worldPosition, FluidPipeBlock.connect(getBlockState(), level, worldPosition), 3);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, FluidPipeBlockEntity be) {
        if (--be.wait > 0) return;
        be.wait = EVERY; boolean moved = false, output = false;
        for (Direction d : Direction.values()) {
            if (ItemPipeBlock.link(state, d) != Link.OUTPUT) continue;
            output = true;
            IFluidHandler from = FluidPipeBlock.tank(level, pos, d);
            if (from == null) continue;
            for (int i = 0; i < from.getTanks() && i < 8; i++) {
                FluidStack in = from.getFluidInTank(i);
                if (in.isEmpty()) continue;
                FluidStack can = from.drain(new FluidStack(in, be.lot(be.tier())), FluidAction.SIMULATE);
                int n = can.isEmpty() ? 0 : be.send(can, pos.relative(d), false);
                if (n > 0) { from.drain(new FluidStack(can, n), FluidAction.EXECUTE); moved = true; break; }
            }
        }
        if (!moved) be.wait = output ? 10 : 20;
    }
    private int lot(PipeTier t) { return t.buckets() * 1000 * EVERY / 20; }

    /** Puts {@code s} into the tanks this run of pipes fills, nearest first, never back into {@code source}. Returns how much went. */
    public int send(FluidStack s, BlockPos source, boolean simulate) {
        int left = Math.min(s.getAmount(), lot(tier())), all = left;
        for (Routes.Route r : routes()) {
            if (left <= 0) break;
            BlockPos pipe = BlockPos.of(r.pipe()); Direction side = Direction.from3DDataValue(r.side());
            if (pipe.relative(side).equals(source)) continue;
            IFluidHandler to = FluidPipeBlock.tank(level, pipe, side);
            if (to == null) continue;
            left -= to.fill(new FluidStack(s, Math.min(left, lot(slowest(r)))), simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
        }
        return all - left;
    }
    private PipeTier slowest(Routes.Route r) {
        PipeTier t = tier(); BlockPos p = worldPosition;
        for (byte d : r.turns()) { if (level.getBlockState(p).getBlock() instanceof FluidPipeBlock b) t = PipeTier.slower(t, b.tier); p = p.relative(Direction.from3DDataValue(d)); }
        return t;
    }
    private List<Routes.Route> routes() {
        return Routes.find(worldPosition.asLong(), new Routes.World() {
            @Override public Link[] links(long p) {
                BlockPos b = BlockPos.of(p); if (!level.isLoaded(b)) return null;
                BlockState s = level.getBlockState(b); if (!(s.getBlock() instanceof FluidPipeBlock)) return null;
                Link[] out = new Link[6]; for (int i = 0; i < 6; i++) out[i] = s.getValue(ItemPipeBlock.SIDES[i]); return out;
            }
            @Override public long step(long p, int d) { return BlockPos.offset(p, Direction.from3DDataValue(d)); }
        }, ServerConfig.PIPE_LENGTH.get());
    }

    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); int m = 0; for (int i = 0; i < 6; i++) m |= modes[i].ordinal() << (2 * i); t.putInt("Sides", m); }
    @Override public void load(CompoundTag t) { super.load(t); int m = t.getInt("Sides"); for (int i = 0; i < 6; i++) modes[i] = SideMode.values()[Math.min(2, (m >> (2 * i)) & 3)]; }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
