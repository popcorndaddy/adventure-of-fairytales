package com.aof.industry.runecore;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** The gem on a pylon, the Core it serves (for the beam), and how full that Core is (owner, 25 Dec: the gem's light turns red as
 *  the Core fills; Jade shows it). The gem holds nothing itself: it adds its room to the Core's. */
public class CorePylonBlockEntity extends BlockEntity {
    private ItemStack gem = ItemStack.EMPTY;
    @Nullable private BlockPos core;
    public CorePylonBlockEntity(BlockPos p, BlockState s) { super(Registry.CORE_PYLON_BE.get(), p, s); }

    public ItemStack gem() { return gem; }
    public void setGem(ItemStack s) {
        gem = s; changed();
        if (core != null && level != null && level.getBlockEntity(core) instanceof RuneCoreBlockEntity c) c.heldChanged();   // its room changed
    }
    private float fill;
    /** How full the Core is, 0 to 1. */
    public float fill() { return fill; }
    /** The Core's fill changed; the client hears of it in steps of 5%. */
    public void setFill(float f) {
        int was = (int) (fill * 20), now = (int) (f * 20); fill = f;
        if (was != now) changed(); else setChanged();
    }
    @Nullable public BlockPos core() { return core; }
    public void setCore(@Nullable BlockPos c) { if (!java.util.Objects.equals(c, core)) { core = c; changed(); } }
    private void changed() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (!gem.isEmpty()) t.put("Gem", gem.save(new CompoundTag()));
        if (core != null) t.putLong("Core", core.asLong());
        t.putFloat("Fill", fill);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        gem = t.contains("Gem") ? ItemStack.of(t.getCompound("Gem")) : ItemStack.EMPTY;
        core = t.contains("Core") ? BlockPos.of(t.getLong("Core")) : null;
        fill = t.getFloat("Fill");
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); saveAdditional(t); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        var box = new net.minecraft.world.phys.AABB(worldPosition).inflate(3, 4, 3);
        return core == null ? box : box.minmax(new net.minecraft.world.phys.AABB(core).inflate(1, 3, 1));   // an extra pylon's beam reaches the Core
    }
}
