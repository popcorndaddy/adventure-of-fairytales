import com.aof.mysticalbees.shrine.ShrineRules;
import com.aof.mysticalbees.shrine.ShrineRules.Conditions;
import com.aof.mysticalbees.shrine.ShrineRules.Ingredient;
import com.aof.mysticalbees.shrine.ShrineRules.Part;

import java.util.List;
import java.util.Map;

/** The bee shrine's rules (rework batch 3), in plain Java. */
public class ShrineRulesTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS " + name); } else { fail++; System.out.println("FAIL " + name); }
    }

    static Map.Entry<Ingredient, Integer> b(Ingredient i, int n) { return Map.entry(i, n); }

    static Conditions none() { return new Conditions(false, false, false, false, false, false, false); }

    public static void main(String[] a) {
        var layout = ShrineRules.layout();
        check("the shrine is 49 flagstones, 4 pillars, 4 set blocks, 4 crystals and 4 bowls",
                layout.size() == 65 && layout.stream().filter(p -> p.part() == Part.FLAGSTONE).count() == 49
                        && layout.stream().filter(p -> p.part() == Part.BOWL).count() == 4
                        && layout.stream().filter(p -> p.part() == Part.CRYSTAL).count() == 4);
        check("the crystals sit on the set blocks, which sit on the two-block pillars",
                layout.stream().filter(p -> p.part() == Part.CRYSTAL).allMatch(p -> p.y() == 3 && Math.abs(p.x()) == 3 && Math.abs(p.z()) == 3)
                        && layout.stream().filter(p -> p.part() == Part.SET_BLOCK).allMatch(p -> p.y() == 2));
        check("no two parts share a spot", layout.stream().map(p -> p.x() + "," + p.y() + "," + p.z()).distinct().count() == layout.size());
        check("each base bee starts its own ritual", ShrineRules.forBase("mysticalbees:gale_bee").key().equals("thunder")
                && ShrineRules.forBase("mysticalbees:bloom_bee").result().equals("mysticalbees:grove_bee")
                && ShrineRules.forBase("mysticalbees:grave_bee").result().equals("mysticalbees:wraith_bee")
                && ShrineRules.forBase("mysticalbees:meadow_bee") == null);
        check("twelve rituals: one per set and one per Dragon Bee", ShrineRules.RITUALS.size() == 12
                && ShrineRules.RITUALS.stream().map(ShrineRules.Ritual::key).distinct().count() == 12
                && ShrineRules.RITUALS.stream().map(ShrineRules.Ritual::base).distinct().count() == 12);
        check("the Dragon Bees come from their set or moon bees with that dragon's blood",
                ShrineRules.forBase("mysticalbees:ember_bee").result().equals("mysticalbees:fire_dragon_bee")
                && ShrineRules.forBase("mysticalbees:echo_bee").essence().equals("iceandfire:umbral_dragon_blood")
                && ShrineRules.forBase("mysticalbees:moon_bee").key().equals("astral_dragon") && ShrineRules.isDragon(ShrineRules.byKey("dune_dragon")));
        // ingredients
        var full = List.of(b(Ingredient.RUNE, 1), b(Ingredient.ESSENCE, 4), b(Ingredient.JELLY, 1), b(Ingredient.TERTIUM, 6));
        check("any bowl can hold any ingredient", ShrineRules.missing(full).isEmpty());
        check("too few essence counts as missing", ShrineRules.missing(List.of(b(Ingredient.RUNE, 1), b(Ingredient.ESSENCE, 3),
                b(Ingredient.JELLY, 1), b(Ingredient.TERTIUM, 4))).equals(List.of(Ingredient.ESSENCE)));
        check("an empty shrine lists all four, in order", ShrineRules.missing(List.of()).equals(
                List.of(Ingredient.ESSENCE, Ingredient.TERTIUM, Ingredient.RUNE, Ingredient.JELLY)));
        check("a wrong item in a bowl doesn't count", ShrineRules.missing(List.of(b(Ingredient.OTHER, 64), b(Ingredient.ESSENCE, 4),
                b(Ingredient.JELLY, 1), b(Ingredient.TERTIUM, 4))).equals(List.of(Ingredient.RUNE)));
        // timing and motion
        check("about eight seconds, and the cage changes at the peak", ShrineRules.LENGTH == 160
                && ShrineRules.CHANGE_AT > ShrineRules.STREAM_END && ShrineRules.CHANGE_AT <= ShrineRules.PEAK_END);
        check("the crystals rest before and after", ShrineRules.crystalLift(0) == 0 && ShrineRules.crystalLift(ShrineRules.LENGTH) == 0);
        check("they dip first (anticipation), then rise", ShrineRules.crystalLift(10) < 0 && ShrineRules.crystalLift(ShrineRules.BUILD_END - 5) > 0.4);
        check("they are highest at the peak", ShrineRules.crystalLift(ShrineRules.PEAK_END) > ShrineRules.crystalLift(ShrineRules.BUILD_END)
                && ShrineRules.crystalLift(ShrineRules.PEAK_END) > ShrineRules.crystalLift(ShrineRules.PEAK_END + 10));
        double worst = 0;   // no pops: sampled every half tick, no step bigger than a twentieth of a block
        for (double t = 0; t < ShrineRules.LENGTH; t += 0.5) worst = Math.max(worst, Math.abs(ShrineRules.crystalLift(t + 0.5) - ShrineRules.crystalLift(t)));
        check("the lift never jumps (largest half-tick step " + String.format("%.3f", worst) + ")", worst < 0.05);
        double gworst = 0;
        for (double t = 0; t < ShrineRules.LENGTH; t += 0.5) gworst = Math.max(gworst, Math.abs(ShrineRules.glow(t + 0.5) - ShrineRules.glow(t)));
        check("the glow builds and fades smoothly", gworst < 0.08 && ShrineRules.glow(ShrineRules.CHANGE_AT) > ShrineRules.glow(60) && ShrineRules.glow(ShrineRules.LENGTH - 1) < 0.05);
        check("the ingredients drift in and are gone by the peak", ShrineRules.drift(ShrineRules.ANTICIPATION_END) == 0 && ShrineRules.drift(60) < 0.15
                && ShrineRules.drift(ShrineRules.STREAM_END) == 1 && ShrineRules.drift(112) > 0.3);
        // look-alikes
        check("each ritual has its own boost", ShrineRules.boosted("thunder", new Conditions(true, true, false, false, false, false, false))
                && !ShrineRules.boosted("thunder", new Conditions(true, false, false, false, false, false, false))
                && ShrineRules.boosted("ember", new Conditions(false, false, true, false, false, false, false))
                && ShrineRules.boosted("frost", new Conditions(false, false, false, true, false, false, false))
                && ShrineRules.boosted("grove", new Conditions(false, false, false, false, true, false, false))
                && ShrineRules.boosted("wraith", new Conditions(false, false, false, false, false, true, true))
                && !ShrineRules.boosted("wraith", new Conditions(false, false, false, false, false, true, false))
                && !ShrineRules.boosted("ember", none()));
        check("a boost makes a look-alike four times as likely, never past 1 in 25",
                Math.abs(ShrineRules.lookAlikeChance(0.002, true) - 0.008) < 1e-12 && ShrineRules.lookAlikeChance(0.002, false) == 0.002
                        && ShrineRules.lookAlikeChance(0.04, true) == 0.04);
        // the set pieces (ShrineScenes): nothing before or after, everything cleared by the end, the screen calm at both ends
        for (var r : ShrineRules.RITUALS) {
            String k = r.key();
            check(k + ": no set piece before it starts or after it ends", com.aof.mysticalbees.shrine.ShrineScenes.scene(k, -1).isEmpty()
                    && com.aof.mysticalbees.shrine.ShrineScenes.scene(k, ShrineRules.LENGTH + 1).isEmpty());
            boolean clear = true;
            for (var p : com.aof.mysticalbees.shrine.ShrineScenes.scene(k, ShrineRules.LENGTH))
                clear &= p instanceof com.aof.mysticalbees.shrine.ShrineScenes.Cube c ? c.alpha() < 0.01 || c.sy() < 0.01
                        : p instanceof com.aof.mysticalbees.shrine.ShrineScenes.Plane q ? q.alpha() < 0.01 || q.h() < 0.02
                        : p instanceof com.aof.mysticalbees.shrine.ShrineScenes.Shape sh ? sh.alpha() < 0.01
                        : p instanceof com.aof.mysticalbees.shrine.ShrineScenes.Quad qd ? qd.alpha() < 0.01 : false;
            check(k + ": everything it raised is gone by the end", clear);
            double calm = 0;
            for (double t : new double[]{0, ShrineRules.LENGTH})
                calm += com.aof.mysticalbees.shrine.ShrineScenes.shake(k, t) + com.aof.mysticalbees.shrine.ShrineScenes.flash(k, t) + com.aof.mysticalbees.shrine.ShrineScenes.dark(k, t);
            check(k + ": no shake, flash or darkness at the start or the end", calm < 1e-6);
            double peak = 0;
            for (double t = ShrineRules.CHANGE_AT; t < ShrineRules.CHANGE_AT + 3; t += 0.5) peak = Math.max(peak, com.aof.mysticalbees.shrine.ShrineScenes.shake(k, t));
            check(k + ": the screen shakes hardest at the change", peak > 0.5);
        }
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
