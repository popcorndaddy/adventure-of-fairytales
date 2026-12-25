package com.aof.industry.blueprint;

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
import java.util.Map;
import java.util.function.Supplier;

/**
 * The four Blueprints found only in chests (spec): each listed chest has a small chance (config foundChance) of holding one of
 * the Blueprints named for it, one at most. data/aof_industry/loot_modifiers/found_blueprints.json says which chests hold which.
 */
public final class FoundBlueprints extends LootModifier {
    public static final Supplier<Codec<FoundBlueprints>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i -> codecStart(i).and(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.list(ResourceLocation.CODEC)).fieldOf("tables").forGetter(m -> m.tables)).apply(i, FoundBlueprints::new)));
    private final Map<ResourceLocation, List<ResourceLocation>> tables;

    public FoundBlueprints(LootItemCondition[] conditions, Map<ResourceLocation, List<ResourceLocation>> tables) { super(conditions); this.tables = tables; }

    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        List<ResourceLocation> ids = tables.get(ctx.getQueriedLootTableId());
        if (ids == null || ids.isEmpty() || ctx.getRandom().nextDouble() >= ServerConfig.BLUEPRINT_FOUND_CHANCE.get()) return loot;
        ResourceLocation id = ids.get(ctx.getRandom().nextInt(ids.size()));
        if (ctx.getLevel().getRecipeManager().byKey(id).filter(r -> r.getType() == Registry.BLUEPRINT_TYPE.get()).isPresent()) loot.add(BlueprintItem.of(id));
        return loot;
    }
    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }
}
