package com.aof.industry.blueprint;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/** The Blueprint Table's one slot: a Blank Blueprint to write on, or a Blueprint to read, copy or name. */
public class BlueprintTableBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStackHandler slot = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int i, ItemStack s) { return s.is(Registry.BLANK_BLUEPRINT.get()) || s.is(Registry.BLUEPRINT.get()); }
        @Override public int getSlotLimit(int i) { return 1; }
        @Override protected void onContentsChanged(int i) { setChanged(); sync(); }
    };

    public BlueprintTableBlockEntity(BlockPos p, BlockState s) { super(Registry.BLUEPRINT_TABLE_BE.get(), p, s); }

    public ItemStack held() { return slot.getStackInSlot(0); }
    public void put(ItemStack s) { slot.setStackInSlot(0, s); }
    public ItemStack take() { ItemStack s = held().copy(); slot.setStackInSlot(0, ItemStack.EMPTY); return s; }

    private void sync() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.put("Slot", slot.serializeNBT()); }
    @Override public void load(CompoundTag t) { super.load(t); if (t.contains("Slot")) slot.deserializeNBT(t.getCompound("Slot")); }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); saveAdditional(t); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) { if (pkt.getTag() != null) load(pkt.getTag()); }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(1, 2, 1); }

    @Override public Component getDisplayName() { return Component.translatable("block.aof_industry.blueprint_table"); }
    @Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new BlueprintTableMenu(id, inv, this); }
}
