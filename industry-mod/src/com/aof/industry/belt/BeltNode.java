package com.aof.industry.belt;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * Something Drive Belts are tied to: a Water Wheel or a Belt Post. A belt to a machine is kept here only. A belt between two
 * of these is kept by both ends, and {@code mine} says which end draws it and gives the belts back.
 */
public abstract class BeltNode extends BlockEntity {
    /** @param face the machine's face, or null when the other end is a wheel or post; @param cost belts used */
    public record Link(BlockPos pos, Direction face, int cost, boolean mine) {}
    protected final List<Link> links = new ArrayList<>();

    protected BeltNode(BlockEntityType<?> t, BlockPos p, BlockState s) { super(t, p, s); }

    public List<Link> links() { return links; }
    public int indexOf(BlockPos other) { for (int i = 0; i < links.size(); i++) if (links.get(i).pos.equals(other)) return i; return -1; }
    protected void linksChanged() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }

    public void tie(Link l) { links.add(l); linksChanged(); }
    /** Take one belt off, at both ends. Returns the belts it was made of. */
    public int untie(Link l) {
        if (!links.remove(l)) return 0;
        linksChanged();
        if (l.face == null && level != null && level.isLoaded(l.pos) && level.getBlockEntity(l.pos) instanceof BeltNode n && n.links.removeIf(o -> o.pos.equals(worldPosition))) n.linksChanged();
        return l.cost;
    }
    /** This end is gone: every belt falls here. */
    public void untieAll() {
        if (level == null || level.isClientSide) return;
        int n = 0;
        for (Link l : List.copyOf(links)) n += untie(l);
        if (n > 0) drop(worldPosition, n);
    }
    protected void drop(BlockPos p, int n) {
        Containers.dropItemStack(level, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, new ItemStack(Registry.DRIVE_BELT.get(), n));
    }
    /** Belts whose other end has gone (a broken machine, or a wheel or post lost while this one wasn't loaded) fall there. */
    protected void checkEnds() {
        for (Link l : List.copyOf(links)) {
            if (!level.isLoaded(l.pos)) continue;
            boolean there = l.face != null ? Belts.machine(level, l.pos) : level.getBlockEntity(l.pos) instanceof BeltNode n && n.indexOf(worldPosition) >= 0;
            if (!there) { int n = untie(l); if (n > 0) drop(l.pos, n); }
        }
    }

    private void write(CompoundTag tag) {
        ListTag out = new ListTag();
        for (Link l : links) {
            CompoundTag c = new CompoundTag();
            c.putLong("Pos", l.pos.asLong()); c.putByte("Face", (byte) (l.face == null ? -1 : l.face.get3DDataValue())); c.putInt("Cost", l.cost); c.putBoolean("Mine", l.mine);
            out.add(c);
        }
        tag.put("Belts", out);
    }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); write(tag); }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        links.clear();
        for (Tag x : tag.getList("Belts", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; int f = c.getByte("Face");
            links.add(new Link(BlockPos.of(c.getLong("Pos")), f < 0 ? null : Direction.from3DDataValue(f), c.getInt("Cost"), c.getBoolean("Mine")));
        }
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); saveAdditional(t); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    /** Belts reach a few blocks past this one. */
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(links.isEmpty() ? 1 : 33); }
}
