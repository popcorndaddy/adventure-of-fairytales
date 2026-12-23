package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

import java.util.Map;

/**
 * Batch 3 renamed batch 1's wild snowy bee from the Frost Bee to the Rime Bee and gave the name to a new, made bee (owner,
 * 22 Dec: "swap the Rime bee with the frost bee"). Test worlds from 1.4.0 have the old names, so this moves them over
 * once: the nest and pollen by their ids, and the old wild bees (saved before batch 3, so without SAVED_V3) into Rime
 * Bees. A 1.4.0 Frost Comb or spawn egg turns into the new Frost Bee's, which keeps the same id.
 */
public final class Migration {
    /** Old id path -> new id path, for every registry that had them. */
    static final Map<String, String> RENAMED = Map.of("frost_nest", "rime_nest", "frost_pollen", "rime_pollen");

    /** Written into every one of our bees' saves from batch 3 on; a frost_bee save without it is an old wild bee. */
    public static final String SAVED_V3 = "MBv3";

    @SubscribeEvent
    public static void missing(MissingMappingsEvent event) {
        remap(event, ForgeRegistries.Keys.BLOCKS);
        remap(event, ForgeRegistries.Keys.ITEMS);
        remap(event, ForgeRegistries.Keys.FEATURES);
        remap(event, ForgeRegistries.Keys.POI_TYPES);
    }

    private static <T> void remap(MissingMappingsEvent event, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> key) {
        var registry = net.minecraftforge.registries.RegistryManager.ACTIVE.getRegistry(key);
        for (var m : event.getMappings(key, MysticalBees.MODID)) {
            String to = RENAMED.get(m.getKey().getPath());
            if (to == null || registry == null) continue;
            T value = registry.getValue(new ResourceLocation(MysticalBees.MODID, to));
            if (value != null) m.remap(value);
        }
    }

    /** True when a frost_bee save comes from before batch 3: then it is an old wild bee, now a Rime Bee. */
    public static boolean oldWildFrost(String typePath, boolean savedSinceV3) {
        return "frost_bee".equals(typePath) && !savedSinceV3;
    }

    /** Swaps an old wild frost_bee for a Rime Bee with the same genes, name and home; Jack Frost becomes the Snow Queen. */
    public static void migrate(MysticalBee old) {
        if (!(old.level() instanceof net.minecraft.server.level.ServerLevel level) || old.isRemoved()) return;
        MysticalBee rime = SpeciesItems.RIME_BEE.get().create(level);
        if (rime == null) return;
        net.minecraft.nbt.CompoundTag t = old.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        t.remove("UUID");
        rime.load(t);
        rime.setEgg(EggRules.oldWildFrost(old.egg()));
        level.addFreshEntity(rime);
        old.discard();
    }

    private Migration() {}
}
