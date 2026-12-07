package com.aof.mysticalbees;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Which bee boosts which crop. A Productive Bees bee always matches the crop with the same
 * name (productivebees:iron -> mysticalagriculture:iron). Extra pairs come from datapack files
 * at data/<ns>/mysticalbees_matches/*.json: {"crop": "mysticalagriculture:x", "bees": ["ns:bee"]}.
 */
public class BeeMatches extends SimpleJsonResourceReloadListener {
    private static volatile Map<ResourceLocation, Set<String>> extra = new HashMap<>();

    public BeeMatches() { super(new Gson(), "mysticalbees_matches"); }

    public static boolean matches(String bee, ResourceLocation crop) {
        int i = bee.indexOf(':');
        if (i > 0 && bee.substring(i + 1).equals(crop.getPath())) return true;
        Set<String> s = extra.get(crop);
        return s != null && s.contains(bee);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller p) {
        Map<ResourceLocation, Set<String>> m = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> e : files.entrySet()) {
            try {
                JsonObject o = e.getValue().getAsJsonObject();
                ResourceLocation crop = new ResourceLocation(o.get("crop").getAsString());
                JsonArray bees = o.getAsJsonArray("bees");
                Set<String> set = m.computeIfAbsent(crop, k -> new HashSet<>());
                for (JsonElement b : bees) set.add(b.getAsString());
            } catch (Exception ex) {
                MysticalBees.LOG.warn("Bad bee match file {}: {}", e.getKey(), ex.toString());
            }
        }
        extra = m;
        MysticalBees.LOG.info("Loaded {} extra bee/crop matches", m.size());
    }
}
