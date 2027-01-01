package com.aof.industry.discovery;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;
import java.util.function.Supplier;

/** What an old artificer left behind, brushed out of the ruins listed in loot_modifiers/brushing_finds.json in place of what was there (a
 *  brushed block only ever gives one thing): mostly Gear Fragments, sometimes an Old Cylinder or a Lost Blueprint. */
public final class BrushFinds extends LootModifier {
    public static final Supplier<Codec<BrushFinds>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i -> codecStart(i).and(Codec.list(ResourceLocation.CODEC).fieldOf("tables").forGetter(m -> m.tables)).apply(i, BrushFinds::new)));
    private final List<ResourceLocation> tables;
    public BrushFinds(LootItemCondition[] c, List<ResourceLocation> tables) { super(c); this.tables = tables; }
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext c) {
        if (!tables.contains(c.getQueriedLootTableId()) || c.getRandom().nextDouble() >= ServerConfig.BRUSH_CHANCE.get()) return loot;
        double r = c.getRandom().nextDouble(); return new ObjectArrayList<>(List.of(r < .7 ? new ItemStack(Registry.GEAR_FRAGMENT.get(), 1 + c.getRandom().nextInt(3)) : new ItemStack(r < .85 ? Registry.CYLINDERS.get("cinder").get() : Registry.LOST_BLUEPRINT.get())));
    }
    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }
}
