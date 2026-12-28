import com.aof.mysticalbees.still.TonicRules;
import com.aof.mysticalbees.still.TonicRules.Tonic;

public class TonicRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(Tonic.values().length == 19, "nineteen tonics: the ten, Grove, Wraith and one per dragon");
        check(TonicRules.byEssence("mysticalbees:verdant_essence") == Tonic.GROVE && TonicRules.byEssence("mysticalbees:soul_essence") == Tonic.WRAITH
                && TonicRules.byEssence("mysticalbees:umbral_dragon_essence") == Tonic.UMBRAL_DRAGON, "Grove, Wraith and Dragon tonics from their essences");
        check("fire".equals(Tonic.FIRE_DRAGON.dragon()) && Tonic.STORM.dragon() == null && Tonic.ASTRAL_DRAGON.seconds == 60, "a Dragon tonic names its dragon and lasts a minute");
        check(TonicRules.HIVE_TICKS == 6 * 60 * 20, "the Hive tonic lasts 6 minutes");
        check(TonicRules.galeRefund(10) == 5 && TonicRules.galeRefund(0) == 0 && TonicRules.galeRefund(-4) == 0, "Gale gives back half the stamina spent, never more");
        check(TonicRules.hauntedSummon(1200) == 1800, "Haunting keeps Iron's summons half as long again");
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (Tonic t : Tonic.values()) ids.add(t.essence);
        check(ids.size() == Tonic.values().length, "no two tonics share an essence");
        check(TonicRules.byEssence("mysticalagriculture:inferium_essence") == Tonic.GROWTH, "Inferium Essence brews Growth");
        check(TonicRules.byEssence("mysticalagriculture:honeybloom_essence") == Tonic.HIVE, "Honeybloom Essence brews Hive");
        check(TonicRules.byEssence("mysticalbees:moon_pollen") == Tonic.CALM, "Moon Pollen brews Calm");
        check(TonicRules.byEssence("mysticalbees:storm_essence") == Tonic.STORM && TonicRules.byEssence("mysticalbees:ember_essence") == Tonic.EMBER
                && TonicRules.byEssence("mysticalbees:frost_essence") == Tonic.FROST && TonicRules.byEssence("mysticalagriculture:mossbloom_essence") == Tonic.VERDANT
                && TonicRules.byEssence("mysticalbees:echo_pollen") == Tonic.ECHO && TonicRules.byEssence("mysticalbees:ancient_wax") == Tonic.ANCIENT
                && TonicRules.byEssence("irons_spellbooks:arcane_essence") == Tonic.MANA, "every essence maps to its tonic");
        check(TonicRules.byEssence("minecraft:dirt") == null, "anything else brews nothing");
        // brewing: a honey bottle and an essence make three tonics in about 20 seconds
        check(TonicRules.HONEY_PER_BREW == 250 && TonicRules.HONEY_BOTTLE == 250 && TonicRules.TONICS_PER_BREW == 3 && TonicRules.BREW_TICKS == 400, "brew amounts");
        check(TonicRules.canBrew(250, 1, 0), "honey and an essence with an empty still brews");
        check(!TonicRules.canBrew(249, 1, 0), "not enough honey");
        check(!TonicRules.canBrew(250, 0, 0), "no essence");
        check(!TonicRules.canBrew(1000, 4, 2), "waits until the last batch is bottled");
        check(TonicRules.canTakeHoney(750) && !TonicRules.canTakeHoney(751), "holds up to four honey bottles' worth");
        // splash: gunpowder makes a splash tonic; the three for hives and crops only work thrown, so they always splash
        check(!TonicRules.splash(Tonic.STORM, false) && TonicRules.splash(Tonic.STORM, true), "gunpowder makes a player tonic splash");
        check(TonicRules.splash(Tonic.GROWTH, false) && TonicRules.splash(Tonic.HIVE, false) && TonicRules.splash(Tonic.CALM, false), "world tonics always splash");
        check(!TonicRules.usesGunpowder(Tonic.GROWTH) && TonicRules.usesGunpowder(Tonic.EMBER), "world tonics never use up gunpowder");
        // effects
        check(TonicRules.HIVE_TICKS == 7200 && TonicRules.CALM_TICKS == 12000, "hive lasts 6 minutes and calm 10");
        check(TonicRules.GROWTH_RADIUS == 2 && TonicRules.SPLASH_RADIUS == 4, "radii");
        check(TonicRules.seconds(Tonic.STORM) == 180 && TonicRules.seconds(Tonic.VERDANT) == 60 && TonicRules.seconds(Tonic.ANCIENT) == 300, "drink durations");
        check(TonicRules.MANA == 200, "mana restored");
        check(TonicRules.hiveExtraTicks(97) == 97, "a hive tonic doubles time in the hive: as many extra ticks as passed");
        // splash on a player: full time up close, less further out, like a vanilla splash potion
        check(TonicRules.splashTicks(3600, 0) == 3600 && TonicRules.splashTicks(3600, 4) == 0 && TonicRules.splashTicks(3600, 2) < 3600, "splash falls off with distance");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
