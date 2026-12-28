package com.aof.mysticalbees.species;

import com.aof.mysticalbees.species.jobs.JobRules.Comfort;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Which of our bees get along (bible section 6, owner's batch 3 answers, 22 Dec). No Minecraft classes, so every rule
 * is tested in plain Java (tools/bench/javatest/run_relations.sh); MysticalBee and species/HiveSurvey ask these rules.
 *
 * <ul>
 * <li>Cinder or Ember against Rime or Frost, and the Grave Bee against living bees, feud within 5 blocks (owner: "make
 *     it 5 blocks apart"). A steaming pot (a water cauldron over a lit campfire within 5 blocks of both hives) ends the
 *     hot and cold feud; a Moonpetal within 3 blocks of the living bees' hive ends the Grave feud.</li>
 * <li>An Echo Bee hive with 3 or more other hives within 8 blocks is crowded.</li>
 * <li>One problem makes a bee Uneasy (half speed); two at once Unhappy (a quarter; owner, 22 Dec). A climate block
 *     easing the climate (three quarters speed) doesn't count toward Unhappy.</li>
 * <li>A working Moon Bee hive within 6 blocks lifts a hive one step at night; a Calm Hive upgrade means always
 *     content.</li>
 * </ul>
 */
public final class Relations {
    public enum Problem { CLIMATE, HEAT_FEUD, GRAVE_FEUD, CROWDED }

    /** Feuding hives within this many blocks of each other trouble each other. */
    public static final int FEUD_RANGE = 5;
    /** A Moonpetal within this many blocks of the living bees' hive ends the Grave feud. */
    public static final int MOONPETAL_RANGE = 3;
    /** How far from both hives a steaming pot can be. */
    public static final int POT_RANGE = 5;
    /** An Echo hive is crowded with this many other hives within CROWD_RANGE blocks. */
    public static final int CROWD_COUNT = 3, CROWD_RANGE = 8;

    /** One nearby hive: what lives in it and how far it is; and whether a steaming pot sits within 5 of both. */
    /** A nearby hive: the kinds of our bees in it, how far it is, whether a steam pot sits by it, and whether it is muffled
     *  (wool or carpet against any side but its front, rework batch 3), which keeps a silent grove silent. */
    public record Neighbour(Set<String> species, double distance, boolean steamPotBetween, boolean muffled) {
        public Neighbour(Set<String> species, double distance, boolean steamPotBetween) { this(species, distance, steamPotBetween, false); }
    }

    static boolean hot(String s) { return s.equals("cinder_bee") || s.equals("ember_bee"); }
    static boolean cold(String s) { return s.equals("rime_bee") || s.equals("frost_bee"); }
    static boolean grave(String s) { return s.equals("grave_bee"); }

    /** Do bees of these two kinds (entity id paths) feud when they meet? */
    public static boolean feud(String a, String b) {
        return (hot(a) && cold(b)) || (cold(a) && hot(b)) || (grave(a) != grave(b) && (grave(a) || grave(b)));
    }

    /**
     * Every problem a bee of {@code species} has at its hive. {@code climateUneasy} is true only when it is out of its
     * climate with no climate block near the hive; {@code moonpetalNear} means a Moonpetal within 3 of its hive.
     */
    public static Set<Problem> problems(String species, boolean climateUneasy, List<Neighbour> hives, boolean moonpetalNear) {
        Set<Problem> out = EnumSet.noneOf(Problem.class);
        if (climateUneasy) out.add(Problem.CLIMATE);
        int crowd = 0;
        for (Neighbour n : hives) {
            if (n.distance() <= CROWD_RANGE) crowd++;
            if (n.distance() > FEUD_RANGE) continue;
            for (String other : n.species()) {
                if ((hot(species) && cold(other)) || (cold(species) && hot(other))) {
                    if (!n.steamPotBetween()) out.add(Problem.HEAT_FEUD);
                } else if (!grave(species) && grave(other) && !moonpetalNear) {
                    out.add(Problem.GRAVE_FEUD);   // the living bees' hive is the troubled one (bible section 6)
                }
            }
        }
        if (species.equals("echo_bee") && crowd >= CROWD_COUNT) out.add(Problem.CROWDED);
        return out;
    }

    /**
     * How the bee feels: content with no problems (eased when only a climate block is helping), uneasy with one,
     * Unhappy with two or more; then a Moon hive at night or a Moonpetal within 3 lifts it one step, and a Calm Hive upgrade makes it content.
     */
    public static Comfort comfort(Set<Problem> problems, boolean climateEased, boolean moonCalmNow, boolean moonpetalNear,
                                  boolean calmUpgrade) {
        if (calmUpgrade) return Comfort.CONTENT;
        Comfort c = problems.size() >= 2 ? Comfort.UNHAPPY : problems.size() == 1 ? Comfort.UNEASY
                : climateEased ? Comfort.EASED : Comfort.CONTENT;
        // a working Moon hive at night, or a Moonpetal within 3 of the hive (phase 4), lifts it one step; both together
        // still lift it one step
        if (!moonCalmNow && !moonpetalNear) return c;
        return switch (c) {
            case UNHAPPY -> Comfort.UNEASY;
            case UNEASY, EASED, CONTENT -> Comfort.CONTENT;
        };
    }

    // ---------------------------------------------------------------- feuding bees meeting outside
    /** Bees of feuding hives scuffle when they meet within this many blocks, at most once per this many ticks each. */
    public static final double SCUFFLE_RANGE = 3.0;
    public static final int SCUFFLE_EVERY = 1200;
    /** About one scuffle in this many ends in a sting (owner: "the occasional sting so theres actually a reason"). */
    public static final int STING_ONE_IN = 4;
    /** A sting never takes a bee below this much health (owner: "never enough to REALLY hurt or kill them"). */
    public static final float STING_FLOOR = 2.0F, STING_DAMAGE = 1.0F;

    /** The damage a sting does to a bee with this much health: at most 1, never below the floor. */
    public static float stingDamage(float health) {
        return Math.max(0F, Math.min(STING_DAMAGE, health - STING_FLOOR));
    }

    // ---------------------------------------------------------------- Unhappy for too long
    /** A bee Unhappy this long (three in-game days) leaves its hive as a swarm (owner, 22 Dec). */
    public static final long UNHAPPY_LEAVES_AFTER = 72000;

    public static boolean leavesAsSwarm(long unhappySince, long now) {
        return unhappySince >= 0 && now - unhappySince >= UNHAPPY_LEAVES_AFTER;
    }

    // ---------------------------------------------------------------- good neighbours
    /** Meadow and Bloom hives both within this many blocks of a crop make it Thrive sooner (bible section 6). */
    public static final int GOOD_RANGE = 8;

    /** A bee's visit to a crop with Meadow and Bloom hives both near counts one point more toward Thriving. */
    public static int visitPoints(int points, boolean meadowAndBloomNear) {
        return meadowAndBloomNear ? points + 1 : points;
    }
    /** A Gale hive with a Thunder hive within 8 blocks gets its storm speed in any rain, not only thunderstorms. */
    public static boolean galeStormSpeed(boolean thundering, boolean raining, boolean thunderHiveNear) {
        return thundering || (raining && thunderHiveNear);
    }

    private Relations() {}
}
