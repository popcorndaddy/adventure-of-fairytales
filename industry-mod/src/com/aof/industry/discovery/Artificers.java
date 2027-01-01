package com.aof.industry.discovery;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import com.aof.industry.blueprint.BlueprintItem;
import com.aof.industry.blueprint.BlueprintRecipe;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.function.Supplier;

/** The Artificer: a villager who works at the Artificer's Anvil and trades parts. Never sells the workshops' shapes or blueprints. */
public final class Artificers {
    private Artificers() {}
    private static final DeferredRegister<VillagerProfession> JOBS = DeferredRegister.create(ForgeRegistries.VILLAGER_PROFESSIONS, Industry.MODID);
    private static final ResourceKey<PoiType> ANVIL = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, new ResourceLocation(Industry.MODID, "artificer"));
    static { Registry.POI_TYPES.register("artificer", () -> new PoiType(ImmutableSet.copyOf(Registry.ARTIFICERS_ANVIL.get().getStateDefinition().getPossibleStates()), 1, 1)); }
    public static final RegistryObject<VillagerProfession> ARTIFICER = JOBS.register("artificer", () -> new VillagerProfession("artificer", h -> h.is(ANVIL), h -> h.is(ANVIL), ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_TOOLSMITH));
    public static void register(IEventBus bus) { JOBS.register(bus); }

    private static VillagerTrades.ItemListing buys(ItemLike what, int n, int uses, int xp) { return (v, r) -> new MerchantOffer(new ItemStack(what, n), new ItemStack(Items.EMERALD), uses, xp, 0.05f); }
    private static VillagerTrades.ItemListing sells(Supplier<? extends ItemLike> what, int n, int emeralds, int uses, int xp) { return (v, r) -> new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(what.get(), n), uses, xp, 0.05f); }

    public static void trades(VillagerTradesEvent e) {
        if (e.getType() != ARTIFICER.get()) return;
        var t = e.getTrades();
        t.get(1).addAll(List.of(buys(Items.COAL, 15, 16, 2), buys(Items.COPPER_INGOT, 12, 16, 2), sells(Registry.EMBER_CHARGE, 4, 1, 16, 1)));
        t.get(2).addAll(List.of(buys(Items.IRON_INGOT, 4, 12, 10), sells(Registry.IRON_PLATE, 4, 1, 12, 5), sells(Registry.EMBERBRASS_PLATE, 2, 2, 12, 5)));
        t.get(3).addAll(List.of(sells(Registry.EMBERBRASS_GEAR, 2, 3, 12, 10), sells(Registry.STEEL_PLATE, 2, 3, 12, 10)));
        t.get(4).addAll(List.of(sells(Registry.GEAR_SHAPE, 1, 12, 3, 15), sells(Registry.WIRE_SHAPE, 1, 12, 3, 15), sells(Registry.STEEL_GEAR, 2, 5, 12, 15)));
        t.get(5).add((v, r) -> {
            if (!(v.level() instanceof net.minecraft.server.level.ServerLevel l)) return null;
            List<BlueprintRecipe> known = l.getRecipeManager().getAllRecipesFor(Registry.BLUEPRINT_TYPE.get()).stream().filter(b -> !b.found()).sorted(java.util.Comparator.comparing(b -> b.getId().toString())).toList();
            return known.isEmpty() ? null : new MerchantOffer(new ItemStack(Items.EMERALD, 24), new ItemStack(Registry.BLANK_BLUEPRINT.get()), BlueprintItem.of(known.get(r.nextInt(known.size())).getId()), 3, 30, 0.05f);
        });
    }
}
