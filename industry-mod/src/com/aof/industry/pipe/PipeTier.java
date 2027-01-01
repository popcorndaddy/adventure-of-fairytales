package com.aof.industry.pipe;

import com.aof.industry.ServerConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** What an Item Pipe or Fluid Pipe is made of (owner, 29 Dec): items and buckets a second, and the metal that upgrades a placed one. */
public enum PipeTier {
    COPPER("forge:ingots/copper"), EMBERBRASS("forge:ingots/emberbrass"), MOONSILVER("forge:ingots/moonsilver"), CINDERITE("forge:ingots/cinderite"), VOIDSTONE("forge:gems/voidstone");
    private final TagKey<Item> metal;
    PipeTier(String tag) { metal = ItemTags.create(new ResourceLocation(tag)); }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public int items() { return ServerConfig.ITEM_PIPE_RATE.get(ordinal()).get(); }
    public int buckets() { return ServerConfig.FLUID_PIPE_RATE.get(ordinal()).get(); }
    public static PipeTier slower(PipeTier a, PipeTier b) { return a.ordinal() <= b.ordinal() ? a : b; }
    /** The tier this metal upgrades a pipe to, or null. */
    public static PipeTier of(ItemStack s) { if (!s.isEmpty()) for (PipeTier t : values()) if (s.is(t.metal)) return t; return null; }
}
