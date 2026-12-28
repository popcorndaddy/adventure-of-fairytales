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

/**
 * A Field Notes page in some chests of YUNG's structures, When Dungeons Arise and Dungeons and Taverns (AncientRules),
 * and from batch 8 a beekeeper's other leftovers in those chests and in vanilla's dungeons and mineshafts: a Bee Cage
 * with a wild bee in it, Ancient Amber, Waxworms, the Beekeeper's Veil, and with Iron's Spells a scroll of a bee spell.
 * Each rolls on its own, so most chests get none of them.
 */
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
        if (id == null) return loot;
        var r = ctx.getRandom();
        boolean notes = AncientRules.notesTable(id.getNamespace(), id.getPath());
        if (notes && r.nextFloat() < CHANCE) loot.add(new ItemStack(Ancient.NOTES.get()));
        if (!notes && !AncientRules.beeLootTable(id.getNamespace(), id.getPath())) return loot;
        if (r.nextFloat() < AncientRules.CAGED_BEE) {
            ItemStack caged = NotesTrades.cagedWildBee(ctx.getLevel(), r);
            if (!caged.isEmpty()) loot.add(caged);
        }
        if (r.nextFloat() < AncientRules.AMBER) loot.add(new ItemStack(Ancient.AMBER.get()));
        if (r.nextFloat() < AncientRules.WAXWORMS) loot.add(new ItemStack(com.aof.mysticalbees.still.Foods.WAXWORM.get(), 1 + r.nextInt(3)));
        if (r.nextFloat() < AncientRules.VEIL) loot.add(new ItemStack(com.aof.mysticalbees.decor.work.Work.BEEKEEPERS_VEIL.get()));
        if (r.nextFloat() < AncientRules.SCROLL && net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")) {
            ItemStack scroll = com.aof.mysticalbees.compat.irons.IronsSpells.scroll(r.nextInt(3), 1);
            if (!scroll.isEmpty()) loot.add(scroll);
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
