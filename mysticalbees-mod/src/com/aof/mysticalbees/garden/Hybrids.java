package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MysticalBees;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The hybrid crops' pollens. Every hybrid seed is made on the Infusion Altar from its two parents' seeds (rework batch 2,
 * owner 27 Dec: field crossing and its chance are gone); a Thriving hybrid harvest can drop its pollen, which goes into
 * that hybrid's next step (Bloom Pollen into hybrid seeds, each set pollen into its set's ingot).
 */
public final class Hybrids {
    /** Each hybrid crop and the pollen a Thriving harvest of it can drop, in the order JEI and the Field Guide show them. */
    public static final Map<String, RegistryObject<Item>> POLLENS = pollens();

    private static Map<String, RegistryObject<Item>> pollens() {
        Map<String, RegistryObject<Item>> m = new LinkedHashMap<>();
        m.put("mysticalbees:honeybloom", MysticalBees.BLOOM_POLLEN);
        m.put("mysticalbees:stormbloom", MysticalBees.CHARGED_POLLEN);
        m.put("mysticalbees:cinderbloom", MysticalBees.SMOULDER_POLLEN);
        m.put("mysticalbees:rimebloom", MysticalBees.HOARFROST_POLLEN);
        m.put("mysticalbees:mossbloom", MysticalBees.MOSS_POLLEN);
        m.put("mysticalbees:duskshade", MysticalBees.DUSK_POLLEN);
        return Collections.unmodifiableMap(m);
    }

    private Hybrids() {}

    /** The pollen a Thriving hybrid crop can drop at harvest, or empty for other crops. */
    public static ItemStack pollenFor(Crop crop) {
        RegistryObject<Item> p = POLLENS.get(crop.getId().toString());
        return p == null ? ItemStack.EMPTY : new ItemStack(p.get());
    }
}
