package com.aof.mysticalbees.ancient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/** A Field Notes page in some chests of YUNG's structures, When Dungeons Arise and Dungeons and Taverns (AncientRules). */
public class NotesLoot extends LootModifier {
    public static final Codec<NotesLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, NotesLoot::new));
    /** About one chest in seven of those mods. */
    public static final float CHANCE = 0.15F;

    public NotesLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        ResourceLocation id = ctx.getQueriedLootTableId();
        if (id != null && AncientRules.notesTable(id.getNamespace(), id.getPath()) && ctx.getRandom().nextFloat() < CHANCE)
            loot.add(new ItemStack(Ancient.NOTES.get()));
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
