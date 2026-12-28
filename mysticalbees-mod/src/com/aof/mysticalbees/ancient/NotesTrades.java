package com.aof.mysticalbees.ancient;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.nests.NestKind;
import com.aof.mysticalbees.nests.WildNest;
import com.aof.mysticalbees.still.Foods;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * Rework batch 8 (owner, 27 Dec walkthrough): Field Notes are worth something to Productive Bees' Beekeeper villagers.
 * They take a page (and a few emeralds) for bee things: Bee Cages, Bloom Pollen, honey treats, a scroll of one of our
 * Iron's bee spells, and at master level now and then a wild bee already in its cage. The wandering trader, very rarely, sells a wild bee's spawn egg; never a dragon
 * bee's, and never a bee you can only breed.
 */
public final class NotesTrades {
    private NotesTrades() {}
    static final ResourceLocation BEEKEEPER = new ResourceLocation("productivebees", "beekeeper");
    static final ResourceLocation BEE_CAGE = new ResourceLocation("productivebees", "bee_cage");

    /** The wild bees: every species that has a nest out in the world, the dragon bees' hoards left out. */
    static List<String> wildBees() {
        return WildNest.ALL.values().stream().map(WildNest.Entry::kind)
                .filter(k -> k.placement() != NestKind.Placement.DRAGON_HOARD).map(NestKind::beePath).toList();
    }

    static Item cage() { return ForgeRegistries.ITEMS.getValue(BEE_CAGE); }

    /** A page and emeralds for something, offered a few times before the villager restocks. */
    static VillagerTrades.ItemListing forNotes(int emeralds, ItemStack result, int uses, int xp) {
        return (trader, random) -> new MerchantOffer(new ItemStack(Ancient.NOTES.get()), new ItemStack(Items.EMERALD, emeralds),
                result.copy(), uses, xp, 0.05F);
    }

    @SubscribeEvent public static void villagers(VillagerTradesEvent e) {
        if (!BEEKEEPER.equals(ForgeRegistries.VILLAGER_PROFESSIONS.getKey(e.getType()))) return;
        Item cage = cage();
        var t = e.getTrades();
        if (cage != null) t.get(2).add(forNotes(2, new ItemStack(cage, 2), 6, 10));
        t.get(2).add(forNotes(1, new ItemStack(MysticalBees.BLOOM_POLLEN.get(), 6), 8, 10));
        t.get(3).add(forNotes(2, new ItemStack(Foods.HONEY_CAKE_SLICE.get(), 4), 8, 15));
        t.get(3).add(forNotes(2, new ItemStack(Foods.HONEYCOMB_TOAST.get(), 4), 8, 15));
        // expert: a scroll of one of our bee spells, when Iron's Spells is in the pack
        if (net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")) t.get(4).add((trader, random) -> {
            ItemStack scroll = com.aof.mysticalbees.compat.irons.IronsSpells.scroll(random.nextInt(3), 1);
            return scroll.isEmpty() ? null : new MerchantOffer(new ItemStack(Ancient.NOTES.get(), 2), new ItemStack(Items.EMERALD, 8), scroll, 2, 20, 0.05F);
        });
        // master: sometimes a caged wild bee, a different one each time the villager restocks its trades
        if (cage != null) t.get(5).add((trader, random) -> {
            ItemStack caged = cagedWildBee(trader.level(), random);
            return caged.isEmpty() ? null : new MerchantOffer(new ItemStack(Ancient.NOTES.get(), 3), new ItemStack(Items.EMERALD, 12), caged, 1, 30, 0.05F);
        });
    }

    /** A Bee Cage holding a fresh wild bee of a random kind, or empty if none could be made. */
    public static ItemStack cagedWildBee(net.minecraft.world.level.Level level, RandomSource random) {
        List<String> wild = wildBees();
        if (wild.isEmpty() || level == null || level.isClientSide || cage() == null) return ItemStack.EMPTY;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(MysticalBees.MODID, wild.get(random.nextInt(wild.size()))));
        if (type == null || !(type.create(level) instanceof Bee bee)) return ItemStack.EMPTY;
        ItemStack cage = new ItemStack(cage());
        cy.jdkdigital.productivebees.common.item.BeeCage.captureEntity(bee, cage);
        bee.discard();
        return cage;
    }

    /** The wandering trader, very rarely: one wild bee's spawn egg for 24 emeralds. */
    @SubscribeEvent public static void wanderer(WandererTradesEvent e) {
        e.getRareTrades().add((trader, random) -> {
            if (random.nextInt(4) != 0) return null;   // most visits it has none
            List<String> wild = wildBees();
            if (wild.isEmpty()) return null;
            Item egg = ForgeRegistries.ITEMS.getValue(new ResourceLocation(MysticalBees.MODID, wild.get(random.nextInt(wild.size())) + "_spawn_egg"));
            return egg == null || egg == Items.AIR ? null : new MerchantOffer(new ItemStack(Items.EMERALD, 24), new ItemStack(egg), 1, 10, 0.05F);
        });
    }
}
