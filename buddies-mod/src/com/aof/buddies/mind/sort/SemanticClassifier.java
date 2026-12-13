package com.aof.buddies.mind.sort;

import com.aof.buddies.mind.sort.ItemFacts.Kind;

import java.util.*;

/**
 * Decides what an item is, the way someone keeping a storeroom would. Order: data rules (exact id, then tag, then
 * namespace), then tags, then what kind of item it is, then whole words of its name. Every answer comes with the
 * reason it was chosen, so a wrong answer can be traced and fixed with a data rule instead of code.
 */
public final class SemanticClassifier {

    public record Result(String category, String reason, boolean confident) {}

    /** A data rule: match is "id:<item id>", "tag:<tag>", "ns:<namespace>" or "word:<word>". */
    public record Rule(String match, String category) {}

    private final Map<String, String> byId = new HashMap<>(), byTag = new LinkedHashMap<>(), byNs = new HashMap<>(), byWord = new HashMap<>();

    public SemanticClassifier(List<Rule> rules) { rules.forEach(this::add); }
    public SemanticClassifier() { this(List.of()); }

    public void add(Rule r) {
        int i = r.match().indexOf(':');
        if (i < 0 || !Categories.known(r.category())) throw new IllegalArgumentException("bad sorting rule " + r);
        String k = r.match().substring(0, i), v = r.match().substring(i + 1);
        switch (k) {
            case "id" -> byId.put(v, r.category());
            case "tag" -> byTag.put(v, r.category());
            case "ns" -> byNs.put(v, r.category());
            case "word" -> byWord.put(v, r.category());
            default -> throw new IllegalArgumentException("bad sorting rule match " + r.match());
        }
    }

    static final Set<String> BOOK = Set.of("book", "books", "tome", "codex", "manual", "journal", "lexicon", "almanac", "guide", "notebook");
    static final Set<String> SPELL = Set.of("spellbook", "grimoire", "scroll", "spell", "spells", "incantation", "rune");
    static final Set<String> SPELL_NS = Set.of("irons_spellbooks", "ars_nouveau", "ars_elemental", "hexerei", "wizards", "spellbladenext", "forbidden_arcanus", "occultism", "theurgy");
    static final Set<String> TRINKET = Set.of("ring", "amulet", "necklace", "talisman", "charm", "belt", "pendant", "bracelet", "trinket", "anklet", "brooch", "circlet", "totem");
    static final Set<String> POTION = Set.of("potion", "flask", "elixir", "tonic", "draught", "brew", "philter");
    static final Set<String> GEM = Set.of("gem", "gems", "diamond", "emerald", "sapphire", "ruby", "topaz", "opal", "peridot", "jade", "onyx", "garnet", "citrine", "tanzanite", "jasper", "moonstone", "aquamarine", "amber", "jewel");
    static final Set<String> MINERAL = Set.of("ore", "ingot", "nugget", "raw", "dust", "shard", "crystal", "coal", "quartz", "amethyst", "gunpowder", "sulfur", "saltpeter", "alloy", "scrap", "lapis", "redstone", "glowstone", "essence");
    static final Set<String> LIGHT = Set.of("torch", "lantern", "lamp", "candle", "chandelier", "sconce", "brazier", "glowlight", "lightbulb");
    static final Set<String> DECOR = Set.of("sign", "banner", "painting", "frame", "carpet", "curtain", "plush", "statue", "figurine", "vase", "wreath", "rug", "chair", "sofa", "couch", "desk", "drawer", "wardrobe", "shelf", "cabinet", "stool", "nightstand", "pot");
    static final Set<String> STATION = Set.of("table", "bench", "anvil", "furnace", "smelter", "altar", "station", "press", "mixer", "machine",
            "generator", "crusher", "grinder", "kiln", "oven", "stove", "workbench", "cauldron", "loom", "forge", "enchanter", "infuser", "pedestal", "basin", "depot", "deployer", "drill", "saw", "spout", "funnel", "chute");
    /** Plants that stand up or have a body (so they aren't "a loose plant"): still farming, not building blocks. */
    static final Set<String> PLANT = Set.of("bamboo", "cactus", "cane", "kelp", "seagrass", "vine", "vines", "lily", "mushroom", "fungus",
            "roots", "dripleaf", "azalea", "fern", "berries", "pickle", "chorus", "wart", "pumpkin", "melon");
    static final Set<String> FARM = Set.of("seed", "seeds", "sapling", "spore", "spores", "bulb", "sprout", "seedling", "cutting", "fertilizer", "compost");
    static final Set<String> BAKED = Set.of("pie", "cake", "tart", "pudding", "quiche", "loaf", "cheesecake");
    static final Set<String> DROP = Set.of("bone", "string", "feather", "leather", "hide", "pelt", "scale", "fang", "claw", "slimeball", "eye", "tooth", "horn", "membrane", "ink", "web", "venom", "gland");
    static final Set<String> GEAR_WORDS = Set.of("helmet", "chestplate", "leggings", "boots", "gauntlets", "greaves");

    public Result classify(ItemFacts f) {
        // 1. data rules
        String r = byId.get(f.id());
        if (r != null) return new Result(r, "data rule for " + f.id(), true);
        for (var e : byTag.entrySet()) if (f.tagged(e.getKey())) return new Result(e.getValue(), "data rule for tag " + e.getKey(), true);
        Set<String> w = f.words();
        r = byNs.get(f.namespace());
        if (r != null) return new Result(r, "data rule for " + f.namespace(), true);
        for (String x : w) { r = byWord.get(x); if (r != null) return new Result(r, "data rule for the word " + x, true); }
        return builtIn(f, w);
    }

    private Result builtIn(ItemFacts f, Set<String> w) {
        boolean blk = f.block();
        // books: enchanted books are not spellbooks, and a written book is not either
        if (f.is(Kind.ENCHANTED_BOOK)) return res("enchanted_books", "an enchanted book");
        if (!blk && (f.tagged("curios:spellbook") || f.tagged("irons_spellbooks:spellbooks")
                || (any(w, SPELL) && (SPELL_NS.contains(f.namespace()) || w.contains("spellbook") || w.contains("grimoire")))
                || (any(w, BOOK) && SPELL_NS.contains(f.namespace())))) return res("spellbooks", "a spellbook or spell scroll");
        if (f.is(Kind.BOOK) || f.is(Kind.WRITTEN_BOOK) || (!blk && any(w, BOOK))) return res("books", "a book");
        // gear
        if (f.is(Kind.ARMOR) || f.is(Kind.SHIELD) || f.is(Kind.ELYTRA) || f.is(Kind.HORSE_ARMOR) || (!blk && any(w, GEAR_WORDS))) return res("armor", "armour");
        if (f.is(Kind.SWORD) || f.is(Kind.RANGED) || f.is(Kind.TRIDENT) || f.is(Kind.ARROW)) return res("weapons", "a weapon");
        if (f.is(Kind.DIGGER) || f.is(Kind.SHEARS) || f.is(Kind.FISHING_ROD) || f.is(Kind.FIRE_STARTER) || f.is(Kind.HOE) || f.is(Kind.BRUSH)
                || f.is(Kind.SPYGLASS) || f.is(Kind.COMPASS) || f.is(Kind.BUCKET)) return res("tools", "a tool");
        if (!blk && (f.is(Kind.CURIO) || any(w, TRINKET) || f.namespace().equals("curios") || hasTagNs(f, "curios"))) return res("trinkets", "something worn as a trinket");
        if (f.damageable() && !blk) return res(f.attacks() ? "weapons" : "tools", f.attacks() ? "deals damage" : "wears out with use");
        // potions stay potions even though you can drink them
        if (f.is(Kind.POTION) || (!blk && any(w, POTION))) return res("potions", "a potion");
        // a pie or cake you can place is still food
        if (f.is(Kind.CAKE) || (blk && any(w, BAKED) && !w.contains("crust") && !w.contains("tin"))) return res("food", "food you can set down");
        // gems before minerals: vanilla gems and modded gems keep apart, so a diamond chest isn't filled with mod gems
        boolean gemTag = f.tagged("forge:gems") || hasTagPrefix(f, "forge:gems/");
        if ((gemTag || any(w, GEM)) && !w.contains("dust") && !w.contains("ore") && !w.contains("block") && !blk
                && !w.contains("amethyst") && !w.contains("lapis") && !w.contains("quartz"))
            return f.vanilla() ? res("gems", "a gem") : res("modded_gems", "a gem from " + f.namespace());
        if (f.tagged("forge:ingots") || f.tagged("forge:nuggets") || f.tagged("forge:raw_materials") || f.tagged("forge:ores")
                || f.tagged("forge:storage_blocks") || f.tagged("forge:dusts") || gemTag || f.tagged("minecraft:coals") || f.tagged("forge:gunpowder")
                || hasTagPrefix(f, "forge:ingots/") || hasTagPrefix(f, "forge:ores/") || hasTagPrefix(f, "forge:raw_materials/")
                || (blk && (w.contains("ore") || w.contains("cluster") || (w.contains("bud") && w.contains("amethyst")))))
            return res("minerals", "an ore, ingot or mineral");
        if (f.edible()) return f.harmfulFood() ? res("mob_drops", "edible, but nobody keeps it with the food") : res("food", "food");
        if (!blk && any(w, MINERAL)) return res("minerals", "named like a mineral");
        if (f.tagged("forge:seeds") || f.tagged("forge:crops") || f.tagged("minecraft:saplings") || f.tagged("minecraft:flowers") || any(w, FARM))
            return res("farming", "seeds, saplings or crops");
        if (!blk) {
            if (f.is(Kind.MINECART) || f.is(Kind.BOAT) || f.is(Kind.SADDLE)) return res("redstone", "transport");
            if (f.is(Kind.SIGN) || f.is(Kind.BANNER) || f.is(Kind.HANGING) || f.is(Kind.ARMOR_STAND)) return res("decor", "decoration");
            if (f.tagged("forge:bones") || f.tagged("forge:string") || f.tagged("forge:feathers") || f.tagged("forge:leather") || f.tagged("forge:slimeballs") || any(w, DROP))
                return res("mob_drops", "dropped by creatures");
            if (f.is(Kind.MUSIC_DISC) || f.is(Kind.SPAWN_EGG)) return new Result("misc", "a curiosity", true);
            return new Result("misc", "nothing about it says where it goes", false);
        }
        // placeable things
        if (f.tagged("minecraft:rails") || f.is(Kind.REDSTONE) || w.contains("redstone") || w.contains("rail")) return res("redstone", "redstone");
        if (f.is(Kind.TORCH) || f.is(Kind.LANTERN) || f.is(Kind.CANDLE) || any(w, LIGHT) || (!f.fullCube() && f.light() > 0)) return res("lighting", "gives light");
        if (f.is(Kind.WORKSTATION)) return res("workstations", "a workstation");
        if (f.is(Kind.DECOR) || f.is(Kind.SIGN) || f.is(Kind.BANNER) || any(w, DECOR)) return res("decor", "decoration");
        if (any(w, STATION) && !w.contains("chiseled")) return res("workstations", "named like a workstation");
        if (!f.fullCube() && !f.collides()) return res("farming", "a loose plant");
        if (!f.fullCube() && any(w, PLANT)) return res("farming", "a plant");
        return res("blocks", "a building block");
    }

    private static Result res(String c, String why) { return new Result(c, why, true); }
    private static boolean any(Set<String> words, Set<String> set) { for (String x : words) if (set.contains(x)) return true; return false; }
    private static boolean hasTagPrefix(ItemFacts f, String p) { for (String t : f.tags()) if (t.startsWith(p)) return true; return false; }
    private static boolean hasTagNs(ItemFacts f, String ns) { for (String t : f.tags()) if (t.startsWith(ns + ":")) return true; return false; }
}
