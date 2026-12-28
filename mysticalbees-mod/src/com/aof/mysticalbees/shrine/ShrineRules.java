package com.aof.mysticalbees.shrine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The plain rules of the bee shrine (rework batch 3; design approved 27 Dec, "Looks right"): its layout, the five
 * rituals, what each takes, their timing and the look-alike boost. No Minecraft classes, so it is tested in plain Java
 * (tools/bench/javatest/run_shrine.sh). Offsets are from the Shrine Core's lower block.
 */
public final class ShrineRules {
    private ShrineRules() {}

    /** What one part of the shrine is. */
    public enum Part { FLAGSTONE, PILLAR, BOWL, SET_BLOCK, CRYSTAL }

    /** One part at an offset (x, y, z) from the core. */
    public record Placed(int x, int y, int z, Part part) {}

    /** The four corner pillars, the four honey bowls on the sides' middles. */
    public static final int[][] CORNERS = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
    public static final int[][] SIDES = {{0, -3}, {0, 3}, {-3, 0}, {3, 0}};

    /**
     * Every block the shrine needs, core aside: a 7 by 7 floor of Shrine Flagstone under it, a two-block Shrine Pillar on
     * each corner (its lower block listed), the set's block on each pillar and a Shrine Crystal on that, and a Honey Bowl
     * on the middle of each side. The set blocks are listed so the outline can show where they go.
     */
    public static List<Placed> layout() {
        List<Placed> out = new ArrayList<>();
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) out.add(new Placed(x, -1, z, Part.FLAGSTONE));
        for (int[] c : CORNERS) {
            out.add(new Placed(c[0], 0, c[1], Part.PILLAR));
            out.add(new Placed(c[0], 2, c[1], Part.SET_BLOCK));
            out.add(new Placed(c[0], 3, c[1], Part.CRYSTAL));
        }
        for (int[] s : SIDES) out.add(new Placed(s[0], 0, s[1], Part.BOWL));
        return out;
    }

    /**
     * One ritual: the base bee it starts from, the bee it makes, and what it takes. Ids are plain strings; the set
     * block and the rune are item and block tags (data/mysticalbees/tags) so a pack can widen them.
     *
     * @param key      the set, as the shrine's crystals and circle name it
     * @param base     the bee in the cage, an entity id
     * @param result   the bee it becomes
     * @param essence  the set's hybrid essence (4 in one bowl)
     * @param colour   the set's colour (crystals, circle, beams)
     */
    public record Ritual(String key, String base, String result, String essence, int colour) {
        public String runeTag() { return "mysticalbees:shrine_runes/" + key; }
        public String blockTag() { return "mysticalbees:shrine_blocks/" + key; }
    }

    public static final List<Ritual> RITUALS = List.of(
            new Ritual("thunder", "mysticalbees:gale_bee", "mysticalbees:thunder_bee", "mysticalagriculture:stormbloom_essence", 0x9AD2FF),
            new Ritual("ember", "mysticalbees:cinder_bee", "mysticalbees:ember_bee", "mysticalagriculture:cinderbloom_essence", 0xFF7A1E),
            new Ritual("frost", "mysticalbees:rime_bee", "mysticalbees:frost_bee", "mysticalagriculture:rimebloom_essence", 0x8FE4FF),
            new Ritual("grove", "mysticalbees:bloom_bee", "mysticalbees:grove_bee", "mysticalagriculture:mossbloom_essence", 0x8FCF55),
            new Ritual("wraith", "mysticalbees:grave_bee", "mysticalbees:wraith_bee", "mysticalagriculture:duskshade_essence", 0xA77BFF),
            // rework batch 6: the seven Dragon Bees, each from a set or moon bee plus 4 of that dragon's blood, with dragon
            // bone blocks on the pillars (owner, 27 Dec: bases Ember, Frost, Thunder, Ancient, Moon, Grove, Echo, "perfect")
            dragon("fire", "ember"), dragon("ice", "frost"), dragon("lightning", "thunder"), dragon("dune", "ancient"),
            dragon("astral", "moon"), dragon("thorn", "grove"), dragon("umbral", "echo"));

    static Ritual dragon(String kind, String base) {
        return new Ritual(kind + "_dragon", "mysticalbees:" + base + "_bee", "mysticalbees:" + kind + "_dragon_bee",
                "iceandfire:" + kind + "_dragon_blood", ShrineDragon.colour(kind));
    }

    /** A Dragon ritual: its bowl takes the dragon's blood rather than a hybrid essence. */
    public static boolean isDragon(Ritual r) { return ShrineDragon.is(r.key()); }

    /** The ritual a caged bee of this kind starts, or null. */
    public static Ritual forBase(String beeId) {
        for (Ritual r : RITUALS) if (r.base().equals(beeId)) return r;
        return null;
    }

    public static Ritual byKey(String key) {
        for (Ritual r : RITUALS) if (r.key().equals(key)) return r;
        return null;
    }

    // ---------------------------------------------------------------- what goes in
    public static final int ESSENCE = 4, TERTIUM = 4, RUNES = 1, JELLY = 1, WAX = 2;
    public static final String TERTIUM_ID = "mysticalagriculture:tertium_essence";
    public static final String JELLY_TAG = "mysticalbees:royal_jelly";
    public static final String WAX_ID = "mysticalbees:nursery_wax";

    /** What one bowl holds, as the shrine sees it: which of the four ingredients it is (or none) and how many. */
    public enum Ingredient { ESSENCE, TERTIUM, RUNE, JELLY, OTHER }

    public static int needed(Ingredient i) {
        return switch (i) { case ESSENCE -> ESSENCE; case TERTIUM -> TERTIUM; case RUNE -> RUNES; case JELLY -> JELLY; default -> 0; };
    }

    /**
     * What is missing from the four bowls, in the order the Field Guide lists them, or an empty list when the ritual can
     * start: one of each ingredient, in any bowl, with enough of it. {@code bowls} maps each bowl's ingredient to its count.
     */
    public static List<Ingredient> missing(List<Map.Entry<Ingredient, Integer>> bowls) {
        List<Ingredient> out = new ArrayList<>();
        for (Ingredient want : new Ingredient[]{Ingredient.ESSENCE, Ingredient.TERTIUM, Ingredient.RUNE, Ingredient.JELLY}) {
            boolean ok = false;
            for (var b : bowls) if (b.getKey() == want && b.getValue() >= needed(want)) { ok = true; break; }
            if (!ok) out.add(want);
        }
        return out;
    }

    // ---------------------------------------------------------------- the ritual's timing (docs/animation-directive.md)
    /** About 8 seconds (owner, 27 Dec: the rituals as short set pieces, "like a movie scene for a few seconds"). */
    public static final int LENGTH = 160;
    /** The shared frame: anticipation, build-up, the ingredients stream in, the peak, then settle. */
    public static final int ANTICIPATION_END = 30, BUILD_END = 100, STREAM_END = 122, PEAK_END = 130;
    /** The tick the cage changes: the moment of the peak's climax. */
    public static final int CHANGE_AT = 124;

    /** Smoothstep ease from 0 to 1 over [a, b]: slow start, slow finish, never constant speed. */
    public static double ease(double t, double a, double b) {
        if (t <= a) return 0;
        if (t >= b) return 1;
        double u = (t - a) / (b - a);
        return u * u * (3 - 2 * u);
    }

    /**
     * How far the crystals have lifted, in blocks, at tick {@code t}: a small dip as they gather themselves
     * (anticipation), an eased rise to half a block through the build-up, a quick extra rise at the peak, then an eased
     * settle with a little overshoot back to rest.
     */
    public static double crystalLift(double t) {
        if (t <= 0 || t >= LENGTH) return 0;
        double dip = -0.06 * Math.sin(Math.PI * ease(t, 0, ANTICIPATION_END));
        double rise = 0.5 * ease(t, ANTICIPATION_END - 4, BUILD_END);
        double peak = 0.25 * ease(t, STREAM_END, PEAK_END) * (1 - ease(t, PEAK_END, PEAK_END + 6));
        double settle = 1 - ease(t, PEAK_END, LENGTH);
        double overshoot = t > PEAK_END ? -0.05 * Math.sin(Math.PI * ease(t, PEAK_END + 6, LENGTH)) : 0;
        return (dip + rise) * settle + peak + overshoot;
    }

    /** How far the crystals and circle have turned from their resting gold to the set's colour, 0 to 1: they blend over the
     *  first half second and back over the last, so the colour never snaps. */
    public static double tint(double t) {
        if (t <= 0 || t >= LENGTH) return 0;
        return ease(t, 0, 14) * (1 - ease(t, LENGTH - 14, LENGTH));
    }

    /** How bright the crystals and circle are, 0 (at rest) to 1 (the peak). */
    public static double glow(double t) {
        if (t <= 0 || t >= LENGTH) return 0;
        return Math.max(0.35 * ease(t, 0, ANTICIPATION_END) + 0.45 * ease(t, ANTICIPATION_END, BUILD_END)
                + 0.2 * ease(t, STREAM_END, PEAK_END), 0) * (1 - ease(t, PEAK_END, LENGTH));
    }

    /**
     * How far a bowl's ingredient has drifted from its bowl to the jar, 0 to 1: it lifts a little during the build-up,
     * then streams in, eased, and is gone at the peak.
     */
    public static double drift(double t) {
        if (t <= ANTICIPATION_END) return 0;
        return 0.12 * ease(t, ANTICIPATION_END, BUILD_END) + 0.88 * ease(t, BUILD_END, STREAM_END);
    }

    /** How high above its bowl the ingredient floats while drifting, in blocks: an arc that peaks partway in. */
    public static double driftHeight(double t) {
        double d = drift(t);
        return 0.35 * ease(t, ANTICIPATION_END, BUILD_END) + 1.6 * Math.sin(Math.PI * Math.min(1, d));
    }

    // ---------------------------------------------------------------- the look-alikes (owner, 27 Dec)
    /**
     * Each ritual has one way to make its look-alike four times as likely (owner, 27 Dec: "each bee would need to have a
     * way of increasing odds"), never past 1 in 25: Thor, a thunderstorm and a lightning rod beside the core; the Phoenix,
     * done in the Nether; Jack Frost, in December, and the Green Knight in spring (owner, 27 Dec: "that should be for jack
     * frost, and the grove can be in spring"); the Banshee, at night with a soul campfire or soul lantern beside the core.
     */
    public record Conditions(boolean thundering, boolean rodNear, boolean nether, boolean december, boolean spring,
                             boolean night, boolean soulFireNear) {}

    public static boolean boosted(String key, Conditions c) {
        return switch (key) {
            case "thunder" -> c.thundering() && c.rodNear();
            case "ember" -> c.nether();
            case "frost" -> c.december();
            case "grove" -> c.spring();
            case "wraith" -> c.night() && c.soulFireNear();
            default -> false;
        };
    }

    public static double lookAlikeChance(double base, boolean boosted) {
        return boosted ? Math.min(base * 4, 0.04) : base;
    }
}
