package com.aof.industry.music;

import com.aof.industry.ServerConfig;
import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

/** Music Cylinders in chests: the chests listed in loot_modifiers/music_cylinders.json each have a small chance (config) of one from the tag. */
public final class ChestFinds extends LootModifier {
    public static final Supplier<Codec<ChestFinds>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i -> codecStart(i).and(i.group(
            Codec.list(ResourceLocation.CODEC).fieldOf("tables").forGetter(m -> m.tables), TagKey.codec(net.minecraft.core.registries.Registries.ITEM).fieldOf("items").forGetter(m -> m.items))).apply(i, ChestFinds::new)));
    private final List<ResourceLocation> tables; private final TagKey<Item> items;
    public ChestFinds(LootItemCondition[] c, List<ResourceLocation> tables, TagKey<Item> items) { super(c); this.tables = tables; this.items = items; }
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext c) {
        if (!tables.contains(c.getQueriedLootTableId()) || c.getRandom().nextDouble() >= ServerConfig.CYLINDER_CHANCE.get()) return loot;
        var all = ForgeRegistries.ITEMS.tags().getTag(items); if (!all.isEmpty()) loot.add(new ItemStack(all.stream().skip(c.getRandom().nextInt(all.size())).findFirst().get()));
        return loot;
    }
    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }
}
