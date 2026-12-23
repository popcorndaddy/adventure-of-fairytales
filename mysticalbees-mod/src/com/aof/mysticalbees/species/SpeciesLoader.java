package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MysticalBees;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

/** Loads data/<ns>/mb_species/*.json on every data reload. The file's name is the species id (mysticalbees:meadow_bee). */
public class SpeciesLoader extends SimpleJsonResourceReloadListener {
    private static volatile Map<String, SpeciesData> species = Map.of();

    public SpeciesLoader() { super(new Gson(), "mb_species"); }

    /** The species with this id, or null when no file defines it. */
    public static SpeciesData get(String id) { return species.get(id); }

    public static Map<String, SpeciesData> all() { return species; }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller p) {
        Map<String, SpeciesData> m = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> e : files.entrySet()) {
            String id = e.getKey().toString();
            try {
                m.put(id, SpeciesData.parse(id, e.getValue().toString()));
            } catch (IllegalArgumentException ex) {
                MysticalBees.LOG.error("Bad species file {}: {}", id, ex.getMessage());
            }
        }
        species = Map.copyOf(m);
        MysticalBees.LOG.info("Loaded {} bee species", m.size());
    }
}
