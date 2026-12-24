import com.aof.mysticalbees.species.jobs.JobRules;
import com.aof.mysticalbees.species.jobs.JobRules.Band;
import com.aof.mysticalbees.species.jobs.JobRules.Cauldron;
import com.aof.mysticalbees.species.jobs.JobRules.Comfort;

/** The pure rules behind the batch 1 bees' jobs, climate comfort and Thunder Bees from lightning (no Minecraft). */
public class JobRulesTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS " + name); } else { fail++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] a) {
        // spread_bloom
        check("bloom only plants on dirt or grass with air above",
                JobRules.bloomTarget(true, false, true) && JobRules.bloomTarget(false, true, true)
                        && !JobRules.bloomTarget(true, false, false) && !JobRules.bloomTarget(false, false, true));
        check("bare dirt turns to grass first, grass grows a flower",
                JobRules.bloomResult(true) == JobRules.Bloom.GRASS && JobRules.bloomResult(false) == JobRules.Bloom.FLOWER);
        // powder_snow
        check("powder snow fills an empty cauldron to level 1", JobRules.powderSnowNext(Cauldron.EMPTY, 0) == 1);
        check("powder snow tops up a part-filled snow cauldron", JobRules.powderSnowNext(Cauldron.POWDER_SNOW, 2) == 3);
        check("powder snow skips a full or water cauldron",
                JobRules.powderSnowNext(Cauldron.POWDER_SNOW, 3) == -1 && JobRules.powderSnowNext(Cauldron.WATER, 1) == -1
                        && JobRules.powderSnowNext(Cauldron.LAVA, 3) == -1 && JobRules.powderSnowNext(Cauldron.OTHER, 0) == -1);
        // storm_hive and comfort, through time in the hive
        check("storm hive halves time in the hive only in a thunderstorm",
                JobRules.timeInHive(2400, "storm_hive", true, Comfort.CONTENT) == 1200
                        && JobRules.timeInHive(2400, "storm_hive", false, Comfort.CONTENT) == 2400
                        && JobRules.timeInHive(2400, "spread_bloom", true, Comfort.CONTENT) == 2400);
        check("an uneasy bee spends twice as long in the hive", JobRules.timeInHive(2400, "none", false, Comfort.UNEASY) == 4800);
        check("an eased bee works at three quarters speed (a third longer in the hive)",
                JobRules.timeInHive(2400, "none", false, Comfort.EASED) == 3200
                        && JobRules.timeInHive(2400, "storm_hive", true, Comfort.EASED) == 1600);
        // batch 2
        check("nether wart grows one stage at a time up to its last (3)",
                JobRules.wartNext(0) == 1 && JobRules.wartNext(2) == 3 && JobRules.wartNext(3) == -1);
        check("melt_snow clears snow layers and melts ice, leaves packed ice and snow blocks alone",
                JobRules.melt(JobRules.Frozen.SNOW_LAYER) == JobRules.Melt.CLEAR
                        && JobRules.melt(JobRules.Frozen.ICE) == JobRules.Melt.WATER
                        && JobRules.melt(JobRules.Frozen.OTHER) == JobRules.Melt.NONE);
        check("melted ice gives water, but no water in the Nether (it boils away, as vanilla's ice does)",
                JobRules.meltedIce(false) == JobRules.Melt.WATER && JobRules.meltedIce(true) == JobRules.Melt.CLEAR);
        check("an Ember hive runs a furnace one extra tick every fourth tick (about a quarter faster)",
                JobRules.HEARTH_EVERY == 4 && JobRules.hearthTick(8) && !JobRules.hearthTick(9));
        check("a Cinder Bee near lava turns about 1 time in 20, and always by its tenth trip home",
                JobRules.lavaChanges(1, 0.04) && !JobRules.lavaChanges(1, 0.06)
                        && JobRules.lavaChanges(JobRules.LAVA_SURE_AT, 0.99) && !JobRules.lavaChanges(9, 0.99));
        // storm_guard
        check("storm guard only strikes hostile mobs, only in a thunderstorm, at most once a cooldown per hive",
                JobRules.mayStrike(true, true, false, JobRules.GUARD_COOLDOWN)
                        && !JobRules.mayStrike(false, true, false, 10_000)
                        && !JobRules.mayStrike(true, false, false, 10_000)
                        && !JobRules.mayStrike(true, true, true, 10_000)
                        && !JobRules.mayStrike(true, true, false, JobRules.GUARD_COOLDOWN - 1));
        // climate
        check("snowy biomes are cold, plains mild, deserts hot",
                JobRules.band(0.0f, 70) == Band.COLD && JobRules.band(0.8f, 70) == Band.MILD && JobRules.band(2.0f, 70) == Band.HOT);
        check("high mountains count as cold whatever the biome", JobRules.band(1.0f, JobRules.MOUNTAIN_Y) == Band.COLD
                && JobRules.band(1.0f, JobRules.MOUNTAIN_Y - 1) == Band.MILD);
        // batch 3: Frost Bees made from Rime Bees, and the Frost Bee's frost guard (owner, 22 Dec)
        check("a Rime Bee in the right biome turns about 1 time in 20, and always by its tenth trip home",
                JobRules.frostChanges(1, true, false, 0.04) && !JobRules.frostChanges(1, true, false, 0.06)
                        && JobRules.frostChanges(JobRules.FROST_SURE_AT, true, false, 0.99) && !JobRules.frostChanges(9, true, false, 0.99));
        check("a Rime Bee outside the listed biomes, or in a wild nest, never turns",
                !JobRules.frostChanges(JobRules.FROST_SURE_AT, false, false, 0.0) && !JobRules.frostChanges(JobRules.FROST_SURE_AT, true, true, 0.0));
        check("frost guard slows only hostile mobs within 6 blocks of the hive, never protected ones",
                JobRules.frostGuardSlows(true, false, 6 * 6) && !JobRules.frostGuardSlows(true, false, 6 * 6 + 1)
                        && !JobRules.frostGuardSlows(false, false, 1) && !JobRules.frostGuardSlows(true, true, 1));
        check("frost guard's slow is Slowness II for 3 seconds, renewed every 2 seconds",
                JobRules.FROST_GUARD_AMPLIFIER == 1 && JobRules.FROST_GUARD_TICKS == 60 && JobRules.FROST_GUARD_EVERY == 40);
        check("an uneasy, eased or content bee's hive times still hold, and Unhappy is a quarter speed",
                JobRules.timeInHive(2400, "none", false, Comfort.UNHAPPY) == 9600);
        // batch 3: the Moon Bee and the Moonpetal (owner, 22 Dec)
        check("the Moonpetal is closed by day, half open at dusk and dawn, open at night",
                JobRules.moonpetalStage(6000) == JobRules.Bloom3.CLOSED && JobRules.moonpetalStage(12500) == JobRules.Bloom3.HALF
                        && JobRules.moonpetalStage(18000) == JobRules.Bloom3.OPEN && JobRules.moonpetalStage(23500) == JobRules.Bloom3.HALF
                        && JobRules.moonpetalStage(24000 + 18000) == JobRules.Bloom3.OPEN && JobRules.moonpetalStage(0) == JobRules.Bloom3.CLOSED);
        check("night is from 13000 to 22999 in the day's cycle", JobRules.night(13000) && JobRules.night(22999)
                && !JobRules.night(12999) && !JobRules.night(23000) && JobRules.night(24000 * 5 + 15000));
        check("a Moon Bee hive speeds a budding amethyst within 4 blocks, only at night",
                JobRules.moonAmethyst(true, 16) && !JobRules.moonAmethyst(true, 17) && !JobRules.moonAmethyst(false, 1));
        check("the Moonpetal glows faintly only when open or half open",
                JobRules.moonpetalLight(JobRules.Bloom3.OPEN) == 5 && JobRules.moonpetalLight(JobRules.Bloom3.HALF) == 2
                        && JobRules.moonpetalLight(JobRules.Bloom3.CLOSED) == 0);
        // lightning
        check("a strike with no Gale hive in 8 blocks changes nothing", !JobRules.lightningChanges(0, false, 0.0));
        check("one in four tries changes a bee", JobRules.lightningChanges(0, true, 0.24) && !JobRules.lightningChanges(0, true, 0.25));
        check("the fifth strike near the same hive always changes a bee", JobRules.lightningChanges(4, true, 0.99)
                && !JobRules.lightningChanges(3, true, 0.99));
        // phase 6: full moon, the Ancient Bee and its Moon pair
        check("a Moon hive works twice as fast on a full moon night",
                JobRules.timeInHive(2400, "moon_calm", false, Comfort.CONTENT, true, false) == 1200
                        && JobRules.timeInHive(2400, "moon_calm", false, Comfort.CONTENT, false, false) == 2400
                        && JobRules.timeInHive(2400, "spread_bloom", false, Comfort.CONTENT, true, false) == 2400);
        check("the Ancient Bee is slow, twice the stay, unless a Moon hive is near",
                JobRules.timeInHive(2400, "relics", false, Comfort.CONTENT, false, false) == 4800
                        && JobRules.timeInHive(2400, "relics", false, Comfort.CONTENT, false, true) == 2400);
        check("the old overload still matches", JobRules.timeInHive(2400, "relics", false, Comfort.CONTENT) == 4800);
        check("a full moon is moon phase 0 at night", JobRules.fullMoonNight(0, 18000) && !JobRules.fullMoonNight(4, 18000)
                && !JobRules.fullMoonNight(0, 6000));
        check("Moonpetals spread only on a full moon night, now and then",
                JobRules.moonpetalSpreads(true, 0.05) && !JobRules.moonpetalSpreads(true, 0.5) && !JobRules.moonpetalSpreads(false, 0.0));
        // Serene Seasons: winter makes everywhere one step colder, summer one step warmer, never past the ends
        check("winter is a step colder", JobRules.seasonal(JobRules.Band.MILD, -1) == JobRules.Band.COLD && JobRules.seasonal(JobRules.Band.HOT, -1) == JobRules.Band.MILD);
        check("cold stays cold in winter", JobRules.seasonal(JobRules.Band.COLD, -1) == JobRules.Band.COLD);
        check("summer is a step warmer, hot stays hot", JobRules.seasonal(JobRules.Band.COLD, 1) == JobRules.Band.MILD && JobRules.seasonal(JobRules.Band.HOT, 1) == JobRules.Band.HOT);
        check("spring and autumn change nothing", JobRules.seasonal(JobRules.Band.MILD, 0) == JobRules.Band.MILD);
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
