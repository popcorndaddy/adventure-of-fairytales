package com.aof.buddies.mind.sort;

import java.util.*;

/**
 * Everything the classifier needs to know about an item, with no Minecraft types in it. The game adapter fills
 * this from an ItemStack (registry id, tags, what class the item and its block are, food, damage, light).
 */
public record ItemFacts(String id, Set<String> tags, Set<Kind> kinds, boolean block, boolean fullCube, boolean collides,
                        int light, boolean edible, boolean harmfulFood, boolean damageable, boolean attacks, boolean enchanted) {

    public enum Kind {
        ENCHANTED_BOOK, BOOK, WRITTEN_BOOK, ARMOR, SHIELD, ELYTRA, HORSE_ARMOR, SWORD, RANGED, TRIDENT, ARROW, DIGGER, SHEARS,
        FISHING_ROD, FIRE_STARTER, HOE, BRUSH, SPYGLASS, COMPASS, POTION, MINECART, BOAT, SADDLE, SIGN, BANNER, HANGING, ARMOR_STAND,
        REDSTONE, WORKSTATION, TORCH, LANTERN, CANDLE, DECOR, CURIO, CAKE, MUSIC_DISC, SPAWN_EGG, BUCKET
    }

    public ItemFacts {
        tags = Set.copyOf(tags);
        kinds = kinds.isEmpty() ? EnumSet.noneOf(Kind.class) : EnumSet.copyOf(kinds);
    }

    public String namespace() { int i = id.indexOf(':'); return i < 0 ? "minecraft" : id.substring(0, i); }
    public String path() { return id.substring(id.indexOf(':') + 1); }
    public boolean vanilla() { return namespace().equals("minecraft"); }
    public boolean is(Kind k) { return kinds.contains(k); }
    public boolean tagged(String tag) { return tags.contains(tag); }
    /** Whole words of the path, split on _ and /. */
    public Set<String> words() { return new HashSet<>(Arrays.asList(path().split("[_/]"))); }

    /** A small builder so tests and the adapter read clearly. */
    public static Builder of(String id) { return new Builder(id); }

    public static final class Builder {
        private final String id;
        private final Set<String> tags = new HashSet<>();
        private final Set<Kind> kinds = EnumSet.noneOf(Kind.class);
        private boolean block, fullCube, collides, edible, harmful, damageable, attacks, enchanted;
        private int light;
        Builder(String id) { this.id = id.contains(":") ? id : "minecraft:" + id; }
        public Builder tag(String... t) { tags.addAll(List.of(t)); return this; }
        public Builder kind(Kind... k) { kinds.addAll(List.of(k)); return this; }
        public Builder block(boolean fullCube) { block = true; this.fullCube = fullCube; collides = true; return this; }
        public Builder loose() { block = true; fullCube = false; collides = false; return this; }
        public Builder light(int l) { light = l; return this; }
        public Builder food() { edible = true; return this; }
        public Builder badFood() { edible = true; harmful = true; return this; }
        public Builder damageable(boolean attacks) { damageable = true; this.attacks = attacks; return this; }
        public Builder enchanted() { enchanted = true; return this; }
        public ItemFacts build() { return new ItemFacts(id, tags, kinds, block, fullCube, collides, light, edible, harmful, damageable, attacks, enchanted); }
    }
}
