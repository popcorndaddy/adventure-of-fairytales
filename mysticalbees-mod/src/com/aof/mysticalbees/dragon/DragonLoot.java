package com.aof.mysticalbees.dragon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/** A dragon's hoard chest (a cave, or the Thorn dragon's roost) sometimes holds that dragon's upgrade template. */
public class DragonLoot extends LootModifier {
    public static final Codec<DragonLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, DragonLoot::new));

    public DragonLoot(LootItemCondition[] conditions) { super(conditions); }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        ResourceLocation id = ctx.getQueriedLootTableId();
        String kind = id == null ? null : DragonRules.hoardDragon(id.getNamespace(), id.getPath());
        if (kind != null && ctx.getRandom().nextFloat() < DragonRules.TEMPLATE_CHANCE) loot.add(new ItemStack(Dragon.template(kind)));
        return loot;
    }

    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
