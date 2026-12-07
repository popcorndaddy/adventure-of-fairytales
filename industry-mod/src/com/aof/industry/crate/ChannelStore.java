package com.aof.industry.crate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The shared inventories behind Moonsilver crates, one per channel: owner, dimension and the fork's two colours.
 * Kept on the overworld's saved data, so a channel's items exist once, whichever of its crates are loaded or broken.
 */
public final class ChannelStore extends SavedData {
    public static final int SIZE = CrateTier.MOONSILVER.size();

    public record Key(UUID owner, String dim, DyeColor a, DyeColor b) {
        public CompoundTag save() {
            CompoundTag t = new CompoundTag();
            if (owner != null) t.putUUID("Owner", owner);
            t.putString("Dim", dim == null ? "" : dim);
            t.putString("A", a.getName()); t.putString("B", b.getName());
            return t;
        }
        public static Key load(CompoundTag t) {
            return new Key(t.hasUUID("Owner") ? t.getUUID("Owner") : null, t.getString("Dim"),
                    DyeColor.byName(t.getString("A"), DyeColor.WHITE), DyeColor.byName(t.getString("B"), DyeColor.WHITE));
        }
        public Key in(String dimension) { return new Key(owner, dimension, a, b); }
        String id() { return owner + "|" + dim + "|" + a.getName() + "|" + b.getName(); }
    }

    private final Map<String, SimpleContainer> channels = new HashMap<>();

    public static ChannelStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ChannelStore::load, ChannelStore::new, "aof_industry_channels");
    }

    public SimpleContainer container(Key key) {
        return channels.computeIfAbsent(key.id(), k -> newContainer());
    }

    private SimpleContainer newContainer() {
        return new SimpleContainer(SIZE) { @Override public void setChanged() { super.setChanged(); ChannelStore.this.setDirty(); } };
    }

    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        channels.forEach((id, c) -> {
            if (c.isEmpty()) return;
            CompoundTag ch = new CompoundTag();
            ch.putString("Id", id);
            ListTag items = new ListTag();
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                if (s.isEmpty()) continue;
                CompoundTag it = new CompoundTag(); it.putShort("Slot", (short) i); s.save(it); items.add(it);
            }
            ch.put("Items", items);
            list.add(ch);
        });
        tag.put("Channels", list);
        return tag;
    }

    private static ChannelStore load(CompoundTag tag) {
        ChannelStore s = new ChannelStore();
        ListTag list = tag.getList("Channels", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag ch = list.getCompound(i);
            SimpleContainer c = s.newContainer();
            ListTag items = ch.getList("Items", Tag.TAG_COMPOUND);
            for (int j = 0; j < items.size(); j++) {
                CompoundTag it = items.getCompound(j);
                int slot = it.getShort("Slot");
                if (slot >= 0 && slot < SIZE) c.setItem(slot, ItemStack.of(it));
            }
            s.channels.put(ch.getString("Id"), c);
        }
        return s;
    }
}
