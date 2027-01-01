package com.aof.industry.voidlink;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.pipe.FluidPipeBlockEntity;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.PipeAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.UUID;

/**
 * One end of a pair. To what it's clipped to it looks like the block the other link is clipped to: a pipe on a link fills the far
 * chest or takes from it, and two links on two pipes join them. Set to take (right-click it), it also draws from the block it's on
 * by itself and sends that through. Both links keep their chunks loaded while both are placed (config).
 */
public final class VoidLinkBlockEntity extends BlockEntity {
    private static final int EVERY = 10, ITEMS = 64, MB = 8000;
    /** Links that lead to links that lead back: stop after a few. */
    private static final ThreadLocal<Integer> DEEP = ThreadLocal.withInitial(() -> 0);
    private UUID pair; private boolean draws;
    private LazyOptional<IItemHandler> items = LazyOptional.of(FarItems::new);
    private LazyOptional<IFluidHandler> fluids = LazyOptional.of(FarFluids::new);

    public VoidLinkBlockEntity(BlockPos p, BlockState s) { super(Registry.VOID_LINK_BE.get(), p, s); }
    public UUID pair() { return pair; }
    public boolean draws() { return draws; }
    public Direction facing() { return getBlockState().getValue(VoidLinkBlock.FACING); }
    public BlockPos host() { return VoidLinkBlock.host(worldPosition, getBlockState()); }
    private GlobalPos here() { return GlobalPos.of(level.dimension(), worldPosition); }
    private ServerLevel server() { return level instanceof ServerLevel s ? s : null; }

    void join(UUID id, DyeColor c) { if (server() == null || id == null) return; if (VoidLinks.of(server().getServer()).place(id, here(), c)) pair = id; setChanged(); ring(); both(); }
    void leave() { if (server() == null || pair == null) return; var p = VoidLinks.of(server().getServer()).get(pair); GlobalPos o = p == null ? null : p.other(here()); keep(here(), false); if (o != null) keep(o, false); VoidLinks.of(server().getServer()).remove(pair, here()); }
    boolean dye(DyeColor c) { if (pair == null || getBlockState().getValue(VoidLinkBlock.COLOUR) == c) return false; VoidLinks.of(server().getServer()).dye(pair, c); ring(); var o = other(); if (o != null) o.ring(); return true; }
    void flip() { draws = !draws; setChanged(); }
    private void ring() {
        var p = pair == null ? null : VoidLinks.of(server().getServer()).get(pair);
        if (p != null && getBlockState().getValue(VoidLinkBlock.COLOUR) != p.colour()) level.setBlock(worldPosition, getBlockState().setValue(VoidLinkBlock.COLOUR, p.colour()), 3);
    }
    /** The other link of the pair, when it's placed and its chunk is loaded. */
    public VoidLinkBlockEntity other() {
        ServerLevel s = server(); if (s == null || pair == null) return null;
        var p = VoidLinks.of(s.getServer()).get(pair); GlobalPos g = p == null ? null : p.other(here()); if (g == null) return null;
        ServerLevel far = s.getServer().getLevel(g.dimension());
        return far != null && far.isLoaded(g.pos()) && far.getBlockEntity(g.pos()) instanceof VoidLinkBlockEntity o && !o.isRemoved() ? o : null;
    }
    Component says() {
        var p = server() == null || pair == null ? null : VoidLinks.of(server().getServer()).get(pair); GlobalPos g = p == null ? null : p.other(here());
        if (g == null) return Component.translatable("message.aof_industry.void_link.alone");
        return Component.translatable(draws ? "message.aof_industry.void_link.takes" : "message.aof_industry.void_link.linked", level.getBlockState(host()).getBlock().getName(), g.pos().getX(), g.pos().getY(), g.pos().getZ());
    }

    void tick() {
        long t = level.getGameTime() + worldPosition.hashCode();
        if (Math.floorMod(t, 40) == 0) { ring(); both(); }
        if (draws && Math.floorMod(t, EVERY) == 0 && other() != null) draw();
    }
    /** Once both are placed each keeps its chunk loaded, even the one nobody is near (the first may be long unloaded by then). */
    private void both() {
        var p = pair == null ? null : VoidLinks.of(server().getServer()).get(pair); GlobalPos o = p == null ? null : p.other(here());
        boolean on = o != null && ServerConfig.VOID_LINK_LOADS.get();
        keep(here(), on); if (o != null) keep(o, on);
    }
    private void keep(GlobalPos g, boolean on) {
        ServerLevel l = server().getServer().getLevel(g.dimension());
        if (l != null) ForgeChunkManager.forceChunk(l, Industry.MODID, g.pos(), g.pos().getX() >> 4, g.pos().getZ() >> 4, on, true);
    }
    private void draw() {
        BlockEntity be = level.getBlockEntity(host()); if (be == null || be instanceof ItemPipeBlockEntity || be instanceof FluidPipeBlockEntity) return;
        IItemHandler from = PipeAccess.of(be, facing()); int left = ITEMS;
        if (from != null) { var to = new FarItems();
            for (int i = 0; i < from.getSlots() && left > 0; i++) {
                ItemStack can = from.extractItem(i, left, true); if (can.isEmpty()) continue;
                int n = can.getCount() - ItemHandlerHelper.insertItem(to, can, true).getCount(); if (n <= 0) continue;
                ItemStack got = from.extractItem(i, n, false), back = ItemHandlerHelper.insertItem(to, got, false); left -= got.getCount() - back.getCount();
                if (!back.isEmpty()) { back = ItemHandlerHelper.insertItem(from, back, false); if (!back.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, back); }
            }
        }
        IFluidHandler tank = be.getCapability(ForgeCapabilities.FLUID_HANDLER, facing()).orElse(null);
        if (tank != null) for (int i = 0; i < tank.getTanks(); i++) {
            FluidStack in = tank.getFluidInTank(i); if (in.isEmpty()) continue;
            FluidStack can = tank.drain(new FluidStack(in, MB), IFluidHandler.FluidAction.SIMULATE); if (can.isEmpty()) continue;
            int n = new FarFluids().fill(can, IFluidHandler.FluidAction.EXECUTE);
            if (n > 0) { tank.drain(new FluidStack(can, n), IFluidHandler.FluidAction.EXECUTE); break; }
        }
    }

    /** Runs {@code f} on what the far link is clipped to, or gives {@code none}. */
    private <T> T far(T none, java.util.function.BiFunction<VoidLinkBlockEntity, BlockEntity, T> f) {
        var o = other(); if (o == null || DEEP.get() > 3 || !o.level.isLoaded(o.host())) return none;
        BlockEntity be = o.level.getBlockEntity(o.host()); if (be == null) return none;
        DEEP.set(DEEP.get() + 1);
        try { return f.apply(o, be); } finally { DEEP.set(DEEP.get() - 1); }
    }
    private final class FarItems implements IItemHandler {
        private <T> T on(T none, java.util.function.Function<IItemHandler, T> chest, java.util.function.BiFunction<ItemPipeBlockEntity, Direction, T> pipe) {
            return far(none, (o, be) -> { if (be instanceof ItemPipeBlockEntity p) return pipe.apply(p, o.facing()); IItemHandler h = PipeAccess.of(be, o.facing()); return h == null ? none : chest.apply(h); });
        }
        @Override public int getSlots() { return on(1, IItemHandler::getSlots, (p, d) -> 1); }
        @Override public ItemStack getStackInSlot(int i) { return on(ItemStack.EMPTY, h -> i < h.getSlots() ? h.getStackInSlot(i) : ItemStack.EMPTY, (p, d) -> ItemStack.EMPTY); }
        @Override public ItemStack insertItem(int i, ItemStack s, boolean sim) {
            return on(s, h -> i < h.getSlots() ? h.insertItem(i, s, sim) : s, (p, d) -> sim ? s.copyWithCount(s.getCount() - p.takes(s, d)) : p.accept(s, d, true));
        }
        @Override public ItemStack extractItem(int i, int n, boolean sim) { return on(ItemStack.EMPTY, h -> i < h.getSlots() ? h.extractItem(i, n, sim) : ItemStack.EMPTY, (p, d) -> ItemStack.EMPTY); }
        @Override public int getSlotLimit(int i) { return on(64, h -> i < h.getSlots() ? h.getSlotLimit(i) : 64, (p, d) -> 64); }
        @Override public boolean isItemValid(int i, ItemStack s) { return on(false, h -> i < h.getSlots() && h.isItemValid(i, s), (p, d) -> true); }
    }
    private final class FarFluids implements IFluidHandler {
        private <T> T on(T none, java.util.function.Function<IFluidHandler, T> tank, java.util.function.BiFunction<FluidPipeBlockEntity, BlockPos, T> pipe) {
            return far(none, (o, be) -> { if (be instanceof FluidPipeBlockEntity p) return pipe.apply(p, o.worldPosition); IFluidHandler h = be.getCapability(ForgeCapabilities.FLUID_HANDLER, o.facing()).orElse(null); return h == null ? none : tank.apply(h); });
        }
        @Override public int getTanks() { return on(1, IFluidHandler::getTanks, (p, b) -> 1); }
        @Override public FluidStack getFluidInTank(int i) { return on(FluidStack.EMPTY, h -> i < h.getTanks() ? h.getFluidInTank(i) : FluidStack.EMPTY, (p, b) -> FluidStack.EMPTY); }
        @Override public int getTankCapacity(int i) { return on(1000, h -> i < h.getTanks() ? h.getTankCapacity(i) : 0, (p, b) -> 1000); }
        @Override public boolean isFluidValid(int i, FluidStack s) { return on(false, h -> i < h.getTanks() && h.isFluidValid(i, s), (p, b) -> true); }
        @Override public int fill(FluidStack s, FluidAction a) { return s.isEmpty() ? 0 : on(0, h -> h.fill(s, a), (p, b) -> p.send(s, b, a.simulate())); }
        @Override public FluidStack drain(FluidStack s, FluidAction a) { return on(FluidStack.EMPTY, h -> h.drain(s, a), (p, b) -> FluidStack.EMPTY); }
        @Override public FluidStack drain(int n, FluidAction a) { return on(FluidStack.EMPTY, h -> h.drain(n, a), (p, b) -> FluidStack.EMPTY); }
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) {
        if (side == null || side == facing().getOpposite()) { if (c == ForgeCapabilities.ITEM_HANDLER) return items.cast(); if (c == ForgeCapabilities.FLUID_HANDLER) return fluids.cast(); }
        return super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); items.invalidate(); fluids.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); items = LazyOptional.of(FarItems::new); fluids = LazyOptional.of(FarFluids::new); }

    /** The links clipped to this block, whatever it is. */
    public static java.util.List<VoidLinkBlockEntity> on(net.minecraft.world.level.Level l, BlockPos host) {
        java.util.List<VoidLinkBlockEntity> out = new java.util.ArrayList<>(0);
        for (Direction d : Direction.values()) { BlockPos p = host.relative(d); if (l.isLoaded(p) && l.getBlockState(p).getBlock() instanceof VoidLinkBlock && l.getBlockEntity(p) instanceof VoidLinkBlockEntity e && e.host().equals(host)) out.add(e); }
        return out;
    }

    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (pair != null) t.putUUID("Pair", pair); t.putBoolean("Draws", draws); }
    @Override public void load(CompoundTag t) { super.load(t); pair = t.hasUUID("Pair") ? t.getUUID("Pair") : null; draws = t.getBoolean("Draws"); }
}
