package com.aof.industry.blueprint;

import com.aof.industry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** The Builder's Stake's Blueprint, where the building sits ({@code corner}, its low corner) and how it's turned. */
public class BuildersStakeBlockEntity extends BlockEntity {
    /** Every loaded Stake, so the Rune Core and the outline can find them without searching chunks. */
    private static final Set<BuildersStakeBlockEntity> LOADED = Collections.newSetFromMap(new WeakHashMap<>());
    public static List<BuildersStakeBlockEntity> loaded(Level level) {
        synchronized (LOADED) { List<BuildersStakeBlockEntity> out = new ArrayList<>(); for (var e : LOADED) if (!e.isRemoved() && e.level == level) out.add(e); return out; }
    }

    private ItemStack blueprint = ItemStack.EMPTY;
    private BlockPos corner = BlockPos.ZERO;
    private int turn;
    private List<Blueprint.Placed> placed;
    /** Everything before this place in {@link #placed()} was built when last looked at. */
    public int firstMissing;
    private boolean done;

    public BuildersStakeBlockEntity(BlockPos p, BlockState s) { super(Registry.BUILDERS_STAKE_BE.get(), p, s); }

    public ItemStack blueprint() { return blueprint; }
    public BlockPos corner() { return corner; }
    public int turn() { return turn; }
    public void set(ItemStack bp, BlockPos corner, int turn) { blueprint = bp; this.corner = corner.immutable(); this.turn = turn & 3; placed = null; firstMissing = 0; setChanged(); sync(); }
    @Nullable public Blueprint plan() { return BlueprintItem.plan(blueprint, level); }
    /** The building's blocks in the world, in building order (empty when the Blueprint's data is gone). */
    public List<Blueprint.Placed> placed() {
        if (placed == null) { Blueprint b = plan(); if (b == null) return List.of(); placed = b.placed(corner, turn); }
        return placed;
    }
    public boolean done() { return done; }

    @Override public void onLoad() { super.onLoad(); synchronized (LOADED) { LOADED.add(this); } }
    @Override public void setRemoved() { super.setRemoved(); synchronized (LOADED) { LOADED.remove(this); } }

    /** Moves {@link #firstMissing} past what's been built, a few hundred blocks a second. */
    public static void serverTick(Level level, BlockPos pos, BlockState s, BuildersStakeBlockEntity e) {
        if (level.getGameTime() % 10 != Math.floorMod(pos.asLong(), 10)) return;
        List<Blueprint.Placed> all = e.placed(); int i = Math.min(e.firstMissing, all.size()), end = Math.min(all.size(), i + 256);
        while (i < end && Blueprint.built(level, all.get(i).pos(), all.get(i).state())) i++;
        if (i == all.size() && e.firstMissing < all.size()) i = e.lookBack(level, all);
        e.firstMissing = i;
        boolean now = i >= all.size() && !all.isEmpty() && e.missingBoats().isEmpty();
        if (now != e.done) { e.done = now; e.setChanged(); e.sync(); }
    }
    /** Once the end is reached, the first block still missing anywhere (a block broken lower down after it was passed). */
    private int lookBack(Level level, List<Blueprint.Placed> all) {
        for (int j = 0; j < all.size(); j++) if (!Blueprint.built(level, all.get(j).pos(), all.get(j).state())) return j;
        return all.size();
    }
    /** The blocks still missing, in building order. */
    public List<Blueprint.Placed> missing() {
        List<Blueprint.Placed> out = new ArrayList<>(); if (level == null) return out;
        for (var p : placed()) if (!Blueprint.built(level, p.pos(), p.state())) out.add(p);
        return out;
    }
    public record BoatSpot(BlockPos pos, Item item, float yaw) {}
    /** The Dock's boats not yet at their spots. */
    public List<BoatSpot> missingBoats() {
        Blueprint b = plan(); List<BoatSpot> out = new ArrayList<>(); if (b == null || level == null) return out;
        for (var boat : b.boats) {
            BlockPos at = b.boatAt(boat, corner, turn);
            if (level.getEntitiesOfClass(Boat.class, new AABB(at).inflate(1.0, 0.5, 1.0)).isEmpty()) out.add(new BoatSpot(at, boat.item(), Blueprint.boatYaw(boat, turn)));
        }
        return out;
    }

    /** Right-click: what's still missing, most first. */
    public void tell(Player p) {
        Blueprint b = plan();
        if (b == null) { p.displayClientMessage(Component.translatable("item.aof_industry.blueprint.missing").withStyle(ChatFormatting.RED), false); return; }
        List<Blueprint.Placed> left = missing(); List<BoatSpot> boats = missingBoats();
        if (left.isEmpty() && boats.isEmpty()) { p.displayClientMessage(Component.translatable("block.aof_industry.builders_stake.done", blueprint.getHoverName()), false); return; }
        Map<Item, Integer> need = Blueprint.count(left.stream().map(Blueprint.Placed::state).toList(), List.of());
        for (BoatSpot s : boats) need.merge(s.item(), 1, Integer::sum);
        p.displayClientMessage(Component.translatable("block.aof_industry.builders_stake.left", blueprint.getHoverName(), left.size() + boats.size()), false);
        int shown = 0;
        for (var e : need.entrySet()) {
            if (shown++ == 8) { p.displayClientMessage(Component.translatable("block.aof_industry.builders_stake.more", need.size() - 8).withStyle(ChatFormatting.GRAY), false); break; }
            p.displayClientMessage(Component.literal(" " + e.getValue() + " x ").append(new ItemStack(e.getKey()).getHoverName()).withStyle(ChatFormatting.GRAY), false);
        }
    }

    private void sync() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (!blueprint.isEmpty()) t.put("Blueprint", blueprint.save(new CompoundTag()));
        t.putLong("Corner", corner.asLong()); t.putInt("Turn", turn); t.putBoolean("Done", done);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        blueprint = t.contains("Blueprint") ? ItemStack.of(t.getCompound("Blueprint")) : ItemStack.EMPTY;
        corner = BlockPos.of(t.getLong("Corner")); turn = t.getInt("Turn") & 3; done = t.getBoolean("Done"); placed = null;
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); saveAdditional(t); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) { if (pkt.getTag() != null) load(pkt.getTag()); }
    @Override public AABB getRenderBoundingBox() { return INFINITE_EXTENT_AABB; }
}
