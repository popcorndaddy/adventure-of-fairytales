package com.aof.buddies.compat.iaf;

import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * The rare skins: which dragon type each belongs to, and how its glow moves. Textures are made by
 * tools/dragon_art/skins.py over Ice and Fire's own textures (LGPL), in assets/aof_buddies/textures/dragon/.
 * No Ice and Fire classes here, so it is safe to load without that mod.
 */
public final class DragonSkins {
    /** A skin: its id, dragon folder (firedragon, icedragon, lightningdragon, or one of ours like dunedragon), glow frames (0 = none) and ticks per frame. */
    public record Skin(String id, String folder, int frames, float ticksPerFrame) {
        public ResourceLocation body(int stage, boolean sleeping) { return tex(stage + (sleeping ? "_sleeping" : "")); }
        public ResourceLocation eyes(int stage) { return tex(stage + "_eyes"); }
        public ResourceLocation glow(int stage, int frame) { return tex(stage + "_glow_" + frame); }
        private ResourceLocation tex(String s) { return new ResourceLocation("aof_buddies", "textures/dragon/" + folder + "/" + id + "_" + s + ".png"); }
    }
    public static final List<Skin> ALL = List.of(
            new Skin("obsidian", "firedragon", 8, 10), new Skin("sunforged", "firedragon", 0, 0),        // lava: a heat wave every 4 s
            new Skin("aurora", "icedragon", 32, 7.5f), new Skin("glacier", "icedragon", 32, 7.5f),       // slow flow: a 12 s loop
            new Skin("stormcloud", "lightningdragon", 8, 6), new Skin("tempest", "lightningdragon", 8, 6), new Skin("thunder", "lightningdragon", 8, 6),
            // our types (tools/dragon_art/rares.py): slow loops of 16 frames over 14 s (owner, 26 Dec: not so fast)
            new Skin("glassed", "dunedragon", 16, 17.5f), new Skin("mirage", "dunedragon", 16, 17.5f),
            // Constellation and Eclipse loop over 8 seconds (owner, 27 Dec: the preview was faster than it looked)
            new Skin("constellation", "astraldragon", 16, 10f), new Skin("eclipse", "astraldragon", 16, 10f),
            new Skin("bloom", "thorndragon", 16, 17.5f), new Skin("blight", "thorndragon", 16, 17.5f),
            new Skin("soulfire", "umbraldragon", 16, 17.5f), new Skin("wraith", "umbraldragon", 16, 17.5f));
    private static final Map<String, Skin> BY_ID = Map.copyOf(ALL.stream().collect(java.util.stream.Collectors.toMap(Skin::id, s -> s)));
    public static Skin byId(String id) { return id == null ? null : BY_ID.get(id); }
    public static List<Skin> forFolder(String folder) { return ALL.stream().filter(s -> s.folder().equals(folder)).toList(); }
    public static final String TAG = "aof_dragon_skin", ROLLED = "aof_dragon_skin_rolled";
    private DragonSkins() {}
}
