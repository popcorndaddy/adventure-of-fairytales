package com.aof.industry.bin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** One drawer of a Bin: a lot of one item. */
public final class Drawer {
    public ItemStack kind = ItemStack.EMPTY;
    public int count;
    public boolean locked;
    public boolean is(ItemStack s) { return !kind.isEmpty() && ItemStack.isSameItemSameTags(kind, s); }
    /** Open to anything: nothing in it and not kept for one item. */
    public boolean free() { return kind.isEmpty() || count <= 0 && !locked; }
    public void take(int n) { count -= n; if (count <= 0) { count = 0; if (!locked) kind = ItemStack.EMPTY; } }
    CompoundTag save() { CompoundTag t = new CompoundTag(); if (!kind.isEmpty()) { t.put("Item", kind.save(new CompoundTag())); t.putInt("Count", count); if (locked) t.putBoolean("Locked", true); } return t; }
    void load(CompoundTag t) { kind = ItemStack.of(t.getCompound("Item")); if (!kind.isEmpty()) kind.setCount(1); count = kind.isEmpty() ? 0 : t.getInt("Count"); locked = t.getBoolean("Locked"); }
}
