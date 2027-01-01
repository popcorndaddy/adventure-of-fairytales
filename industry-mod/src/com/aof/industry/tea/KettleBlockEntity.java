package com.aof.industry.tea;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class KettleBlockEntity extends BlockEntity {
    public static final int CUPS = 4;
    public int water, brewed; public boolean sugar, milk; public final List<ItemStack> in = new ArrayList<>(); private ItemStack tea = ItemStack.EMPTY;
    public KettleBlockEntity(BlockPos p, BlockState s) { super(Registry.KETTLE_BE.get(), p, s); }
    public boolean empty() { return in.isEmpty() && !sugar && !milk && tea.isEmpty(); }
    private boolean ready() { return !tea.isEmpty(); }
    public void changed() { setChanged(); if (level != null) { boolean r = ready(); if (getBlockState().getValue(KettleBlock.READY) != r) level.setBlock(worldPosition, getBlockState().setValue(KettleBlock.READY, r), 3); else { level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock()); } } }
    /** Sugar and milk go in any time before it's ready; a plant only if it's part of a tea with what's already there. */
    public boolean accepts(ItemStack s) {
        if (water == 0 || ready()) return false; if (s.is(Items.SUGAR)) return !sugar; if (s.is(Items.MILK_BUCKET)) return !milk;
        List<ItemStack> with = new ArrayList<>(in); with.add(s); return TeaRecipe.leads(level, with);
    }
    void add(ItemStack s) { if (s.is(Items.SUGAR)) sugar = true; else if (s.is(Items.MILK_BUCKET)) milk = true; else in.add(s.copyWithCount(1)); changed(); }
    void tick() {
        if (water == 0 || ready() || in.isEmpty()) return;
        if (!KettleBlock.heated(level, worldPosition)) { if (brewed > 0) brewed--; return; }
        TeaRecipe r = TeaRecipe.find(level, in); if (r == null) return;
        setChanged(); if (++brewed < ServerConfig.KETTLE_SECONDS.get() * 20) return;
        tea = r.out().copyWithCount(1); if (sugar) tea.getOrCreateTag().putBoolean("Sugar", true); if (milk) tea.getOrCreateTag().putBoolean("Milk", true); brewed = 0; in.clear(); sugar = milk = false; changed();
        level.playSound(null, worldPosition, Registry.KETTLE_WHISTLE.get(), SoundSource.BLOCKS, .9f, 1);
    }
    ItemStack pour() { ItemStack t = tea.copy(); if (--water <= 0) { water = 0; tea = ItemStack.EMPTY; } changed(); return t; }
    void tip(Player who) { for (ItemStack s : dropped()) net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(who, s); water = brewed = 0; tea = ItemStack.EMPTY; in.clear(); sugar = milk = false; changed(); }
    /** What comes out again if it's broken or tipped out before it has brewed. */
    NonNullList<ItemStack> dropped() { NonNullList<ItemStack> l = NonNullList.create(); if (!ready()) { in.forEach(s -> { if (!s.hasCraftingRemainingItem()) l.add(s.copy()); }); if (sugar) l.add(new ItemStack(Items.SUGAR)); } return l; }
    void tell(Player who) {
        who.displayClientMessage(ready() ? KettleBlock.msg("ready", tea.getHoverName(), water) : water == 0 ? KettleBlock.msg("dry") : in.isEmpty() ? KettleBlock.msg("plant", water) : !KettleBlock.heated(level, worldPosition) ? KettleBlock.msg("cold")
                : TeaRecipe.find(level, in) == null ? KettleBlock.msg("more") : KettleBlock.msg("brewing", Math.max(1, ServerConfig.KETTLE_SECONDS.get() - brewed / 20)), true);
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t); t.putInt("Water", water); t.putInt("Brewed", brewed); t.putBoolean("Sugar", sugar); t.putBoolean("Milk", milk); if (!tea.isEmpty()) t.put("Tea", tea.save(new CompoundTag()));
        NonNullList<ItemStack> l = NonNullList.withSize(in.size(), ItemStack.EMPTY); for (int i = 0; i < in.size(); i++) l.set(i, in.get(i)); ContainerHelper.saveAllItems(t, l); t.putInt("Count", in.size());
    }
    @Override public void load(CompoundTag t) {
        super.load(t); water = t.getInt("Water"); brewed = t.getInt("Brewed"); sugar = t.getBoolean("Sugar"); milk = t.getBoolean("Milk"); tea = t.contains("Tea") ? ItemStack.of(t.getCompound("Tea")) : ItemStack.EMPTY;
        NonNullList<ItemStack> l = NonNullList.withSize(t.getInt("Count"), ItemStack.EMPTY); ContainerHelper.loadAllItems(t, l); in.clear(); in.addAll(l);
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
