import com.aof.buddies.mind.*;
import com.aof.buddies.mind.sort.*;
import com.aof.buddies.mind.sort.ItemFacts.Kind;

import java.nio.file.*;
import java.util.*;

/** Tests for the creature mind (no Minecraft needed). Prints PASS/FAIL per check; exits 1 on any failure. */
public class MindTest {
    static int pass, fail;
    static void check(String name, boolean ok, Object... detail) {
        if (ok) { pass++; System.out.println("PASS " + name); }
        else { fail++; System.out.println("FAIL " + name + (detail.length > 0 ? "  " + Arrays.toString(detail) : "")); }
    }

    static SpeciesRegistry reg = new SpeciesRegistry();
    static SpeciesProfile leafy, dweller;
    static final UUID OWNER = new UUID(1, 1), STRANGER = new UUID(2, 2), ZOMBIE = new UUID(3, 3), KIN = new UUID(4, 4);

    public static void main(String[] a) throws Exception {
        Path dir = Paths.get(a.length > 0 ? a[0] : "buddies-mod/res/data/aof_buddies/aof_species");
        Map<String, String> src = new LinkedHashMap<>();
        try (var s = Files.list(dir)) {
            for (Path p : s.sorted().toList()) if (p.toString().endsWith(".json"))
                src.put("aof_buddies:" + p.getFileName().toString().replace(".json", ""), Files.readString(p));
        }
        int good = reg.load(src);
        reg.lastLog().forEach(l -> System.out.println("  species log: " + l));
        check("species files load cleanly", good == src.size() && reg.lastLog().stream().noneMatch(l -> l.startsWith("ERROR")), good, src.size());
        leafy = reg.get("aof_buddies:leafy_traveler").orElseThrow();
        dweller = reg.get("aof_buddies:cave_dweller").orElseThrow();
        check("lookup by entity", reg.forEntity("aof_buddies:cave_dweller").isPresent());

        species(); personality(); emotionsAndNeeds(); memory(); provenance(); persistence();
        scenarios(); arbiter(); social(); guide(); classifier(); resolver(); learning(); bonds(); worldAndHabitat(); bossesAndKnights(); growthAndArchetypes();

        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }

    // ------------------------------------------------------------------ species
    static void species() {
        // a broken species is refused and the old one kept
        var r = new SpeciesRegistry();
        r.load(Map.of("t:x", "{ \"traits\": {\"aggression\":[0.2,0.4]}, \"emotions\":[\"fear\"], \"modules\":[\"prey\"], \"guide\": {\"description\":\"A test.\", \"danger\":\"low\"} }"));
        check("minimal species loads", r.get("t:x").isPresent(), r.lastLog());
        r.load(Map.of("t:x", "{ \"traits\": {\"aggresion\":[0.2,0.4]}, \"emotions\":[\"fear\"], \"guide\": {\"description\":\"A test.\"} }"));
        check("typo in a trait is an error", r.lastLog().stream().anyMatch(l -> l.contains("unknown trait \"aggresion\"")), r.lastLog());
        check("previous version kept after a bad reload", r.get("t:x").isPresent() && r.get("t:x").get().has(Instinct.PREY) == false && r.get("t:x").get().traits.containsKey(Trait.AGGRESSION));
        r.load(Map.of("t:y", "{ \"emotions\":[\"curiosity\"], \"modules\":[\"prey\", \"flying\"], \"guide\": {\"description\":\"x\"} }"));
        check("prey without fear and unknown module are errors", r.get("t:y").isEmpty()
                && r.lastLog().stream().anyMatch(l -> l.contains("prey module needs the fear emotion"))
                && r.lastLog().stream().anyMatch(l -> l.contains("unknown module \"flying\"")), r.lastLog());
        r.load(Map.of("t:z", "{ \"emotions\":[\"fear\"], \"guide\": {\"description\":\"x\"}, }"));
        check("JSON syntax error reported with a line", r.lastLog().stream().anyMatch(l -> l.contains("t:z") && l.toLowerCase().contains("line")), r.lastLog());
    }

    // ------------------------------------------------------------------ personality
    static void personality() {
        boolean inside = true; Set<Long> distinct = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            Personality p = Personality.generate(leafy, i);
            for (var e : leafy.traits.entrySet()) {
                double v = p.get(e.getKey());
                if (v < e.getValue()[0] - 1e-9 || v > e.getValue()[1] + 1e-9) inside = false;
            }
            distinct.add(Math.round(p.get(Trait.FEARFULNESS) * 1000));
        }
        check("personalities stay inside the species ranges", inside);
        check("personalities differ between individuals", distinct.size() > 50, distinct.size());
        check("same seed, same personality", Personality.generate(leafy, 42).get(Trait.CURIOSITY) == Personality.generate(leafy, 42).get(Trait.CURIOSITY));
        Personality p = Personality.generate(leafy, 7);
        double birth = p.birth(Trait.FEARFULNESS);
        for (int i = 0; i < 1000; i++) p.drift(Trait.FEARFULNESS, 0.01);
        check("drift is bounded", p.get(Trait.FEARFULNESS) <= Math.min(1, birth + Personality.MAX_DRIFT) + 1e-9, birth, p.get(Trait.FEARFULNESS));
    }

    // ------------------------------------------------------------------ feelings
    static void emotionsAndNeeds() {
        Mind m = Mind.create(leafy, new UUID(9, 9));
        m.tick(0);
        m.event(Event.of(Event.Kind.STARTLED, null), 0);
        double f0 = m.feel(Emotion.FEAR);
        for (long t = 10; t <= 1200; t += 10) m.tick(t);
        check("fear rises when startled and settles back", f0 > 0.2 && m.feel(Emotion.FEAR) < f0 * 0.3, f0, m.feel(Emotion.FEAR));
        Mind d = Mind.create(dweller, new UUID(9, 10));
        d.emotions.add(Emotion.LONELINESS, 0.9);
        check("a species ignores feelings it doesn't have", d.feel(Emotion.LONELINESS) == 0);
        double h0 = m.need(Need.HUNGER);
        for (long t = 1210; t <= 1210 + 12000; t += 10) m.tick(t);
        check("needs grow over time", m.need(Need.HUNGER) > h0 + 0.1, h0, m.need(Need.HUNGER));
        m.event(Event.of(Event.Kind.FED, OWNER, "minecraft:glow_berries"), 13300);
        check("eating satisfies hunger", m.need(Need.HUNGER) < 0.15, m.need(Need.HUNGER));
    }

    // ------------------------------------------------------------------ memory
    static void memory() {
        Memory mem = new Memory();
        for (int i = 0; i < 200; i++) mem.episodes.record("thing" + i, new UUID(0, i), i, 0.1 + (i % 10) / 20.0, 0, i * 10L);
        check("episodes are bounded", mem.episodes.size() <= Memory.Episodes.CAPACITY, mem.episodes.size());
        mem.episodes.record("hurt", ZOMBIE, 5, 0.7, -0.8, 100000);
        mem.episodes.record("hurt", ZOMBIE, 5, 0.7, -0.8, 100100);
        long hurts = mem.episodes.all().stream().filter(e -> e.kind.equals("hurt")).count();
        check("repeated episodes merge", hurts == 1 && mem.episodes.all().stream().anyMatch(e -> e.kind.equals("hurt") && e.count == 2));
        mem.relationships.keep(OWNER);
        mem.relationships.adjust(OWNER, "player", 0, 0.5, 0.5, 0, 0);
        for (int i = 0; i < 100; i++) mem.relationships.meet(new UUID(7, i), "creature", 1000 + i);
        check("relationships are bounded and never forget the owner", mem.relationships.size() <= Memory.Relationships.CAPACITY && mem.relationships.get(OWNER) != null);
        for (int i = 0; i < 40; i++) mem.places.note(i, "spot", 0.1, i);
        mem.places.note(999, "home", 1, 50);
        for (int i = 0; i < 40; i++) mem.places.note(100 + i, "spot", 0.1, 60 + i);
        check("places are bounded and home is kept", mem.places.all().size() <= Memory.Places.CAPACITY && mem.places.find("home") != null);
    }

    static void provenance() {
        Memory mem = new Memory();
        mem.preferences.set("food", "berries", Provenance.PLAYER_RULE, 1, 0);
        boolean replaced = mem.preferences.set("food", "apples", Provenance.OBSERVED, 1, 10);
        check("an observation can't override the player's rule", !replaced && "berries".equals(mem.preferences.value("food")));
        check("the player's correction overrides an observation", mem.preferences.set("spot", "a", Provenance.OBSERVED, 0.5, 0)
                && mem.preferences.set("spot", "b", Provenance.PLAYER_CORRECTION, 0.5, 1) && "b".equals(mem.preferences.value("spot")));
        check("player rule beats correction beats training", Provenance.PLAYER_RULE.mayReplace(Provenance.PLAYER_CORRECTION)
                && !Provenance.PLAYER_TRAINING.mayReplace(Provenance.PLAYER_CORRECTION));
    }

    static void persistence() {
        Mind m = Mind.create(leafy, new UUID(5, 5));
        m.tick(0);
        m.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        m.event(Event.of(Event.Kind.FED, OWNER, "minecraft:glow_berries"), 10);
        m.memory.preferences.set("x", "y", Provenance.PLAYER_RULE, 1, 20);
        m.memory.preferences.set("tmp", "z", Provenance.TEMPORARY, 1, 20);
        m.assign("organize");
        Tree t = m.save();
        Mind back = Mind.load(leafy, new UUID(5, 5), t);
        check("save/load keeps personality", back.trait(Trait.CURIOSITY) == m.trait(Trait.CURIOSITY));
        check("save/load keeps owner, job and bond", OWNER.equals(back.owner()) && "organize".equals(back.assignment()) && back.regard(OWNER) > 0.3, back.regard(OWNER));
        check("save/load keeps player rules, drops temporary", "y".equals(back.memory.preferences.value("x")) && back.memory.preferences.value("tmp") == null);
        check("saving twice gives the same data", back.save().equals(t) || back.save().toString().equals(t.toString()));
    }

    // ------------------------------------------------------------------ experience, habits, hierarchy, archetypes
    static SpeciesProfile variant(String id, String modules, boolean hierarchy) throws Exception {
        String src = Files.readString(Paths.get("buddies-mod/res/data/aof_buddies/aof_species/leafy_traveler.json"))
                .replace("\"aof_buddies:leafy_traveler\"", "\"" + id + "\"")
                .replaceFirst("\"modules\":\\s*\\[[^\\]]*\\]", "\"modules\": [" + modules + "]")
                .replace("\"hierarchy\": false", "\"hierarchy\": " + hierarchy);
        var r = new SpeciesRegistry();
        r.load(Map.of(id, src));
        return r.forEntity(id).orElseThrow(() -> new IllegalStateException(id + ": " + r.lastLog()));
    }

    static void growthAndArchetypes() throws Exception {
        // experience: a Leafy who has done a job many times is better at it
        Mind novice = Mind.create(leafy, new UUID(60, 1)), veteran = Mind.create(leafy, new UUID(60, 1));
        novice.tick(0); veteran.tick(0);
        for (int i = 0; i < 60; i++) veteran.event(Event.of(Event.Kind.TASK_DONE, null, "sort"), 10 + i);
        check("experience: skill grows with practice", novice.skill("sort") == 0 && veteran.skill("sort") > 0.8 && veteran.skill("sort") <= 1,
                novice.skill("sort"), veteran.skill("sort"));

        // habits: what it keeps enjoying becomes its favourite, and pulls a little harder next time
        Mind player = Mind.create(leafy, new UUID(61, 1));
        player.tick(0);
        for (int i = 0; i < 10; i++) player.enjoyed("play", 100 + i);
        check("habit: a favourite activity forms", "play".equals(player.favouriteActivity()), player.favouriteActivity());
        check("habit: the favourite gets a pull the others don't", player.habitBonus("play") > 0.05 && player.habitBonus("wander") == 0
                && Mind.create(leafy, new UUID(61, 2)).habitBonus("play") == 0, player.habitBonus("play"));

        // hierarchy: a follower goes to its leader; a species without a hierarchy doesn't
        SpeciesProfile ranked = variant("test:ranked", "\"social\"", true), flat = variant("test:flat", "\"social\"", false);
        UUID LEAD = new UUID(70, 70);
        Perception withLeader = world(Percept.of(Percept.Kind.KIN, LEAD, "test", 14).ranked(0.95, "wander"));
        Mind follower = withTrait(ranked, 71, Trait.CONFIDENCE, 0.1, Trait.FEARFULNESS, 0.8);
        Intent fi = run(follower, withLeader, 0, 400);
        check("hierarchy: a low-ranked one follows its leader", "follow_leader".equals(fi.behaviour()) && LEAD.equals(fi.target()), fi, follower.debugLine());
        Mind loner = withTrait(flat, 71, Trait.CONFIDENCE, 0.1, Trait.FEARFULNESS, 0.8);
        Intent li = run(loner, withLeader, 0, 400);
        check("hierarchy: none without a hierarchy", !"follow_leader".equals(li.behaviour()), li);

        // pack: joins a packmate already hunting
        SpeciesProfile wolfish = variant("test:pack", "\"pack\", \"social\"", true);
        UUID DEER = new UUID(72, 1), MATE = new UUID(72, 2);
        Mind wolf = Mind.create(wolfish, new UUID(72, 3));
        Intent hunt = run(wolf, world(Percept.of(Percept.Kind.PREY, DEER, "deer", 9), Percept.of(Percept.Kind.KIN, MATE, "test", 4).ranked(0.5, "attack")), 0, 300);
        check("pack: joins a packmate's hunt", "hunt_with_pack".equals(hunt.behaviour()) && DEER.equals(hunt.target()), hunt, wolf.debugLine());
        Mind alone = Mind.create(wolfish, new UUID(72, 4));
        Intent quiet = run(alone, world(Percept.of(Percept.Kind.PREY, DEER, "deer", 9)), 0, 300);
        check("pack: a lone member with a full belly leaves it be", !"hunt_with_pack".equals(quiet.behaviour()), quiet);

        // scavenger: shadows a hunter for the leftovers
        SpeciesProfile crow = variant("test:scav", "\"scavenger\"", false);
        Mind sc = Mind.create(crow, new UUID(73, 1));
        sc.needs.set(Need.HUNGER, 0.7);
        Intent sh = run(sc, world(Percept.of(Percept.Kind.CREATURE, MATE, "wolf", 14).ranked(0, "attack")), 0, 200);
        check("scavenger: shadows a hunter when hungry", "shadow_hunter".equals(sh.behaviour()), sh, sc.debugLine());

        // mount: carries a trusted rider, bucks a stranger
        SpeciesProfile horse = variant("test:mount", "\"mount\"", false);
        Mind steed = Mind.create(horse, new UUID(74, 1));
        Intent carry = run(steed, Perception.builder().at(1).fact("health", 1).flag("ridden").flag("rider_trusted").build(), 0, 100);
        check("mount: carries a trusted rider", "carry".equals(carry.behaviour()), carry);
        Mind wild = Mind.create(horse, new UUID(74, 2));
        Intent buck = run(wild, Perception.builder().at(1).fact("health", 1).flag("ridden").build(), 0, 100);
        check("mount: bucks off a stranger", "buck".equals(buck.behaviour()), buck);

        // magical: casts at a threat, recharges at a source of magic
        SpeciesProfile wisp = variant("test:magic", "\"magical\"", false);
        Mind mage = withTrait(wisp, 75, Trait.CONFIDENCE, 0.9, Trait.FEARFULNESS, 0.1);
        Intent cast = run(mage, world(Percept.of(Percept.Kind.HOSTILE, ZOMBIE, "minecraft:zombie", 7).withThreat(0.6)), 0, 200);
        check("magical: a bold one casts at a threat", "cast".equals(cast.behaviour()) && ZOMBIE.equals(cast.target()), cast, mage.debugLine());
        Mind tired = Mind.create(wisp, new UUID(75, 2));
        tired.needs.set(Need.ENERGY, 0.8);
        Intent rc = run(tired, world(Percept.at(Percept.Kind.INTERESTING, "magic", 6, 4242L)), 0, 300);
        check("magical: recharges at a source of magic", "recharge".equals(rc.behaviour()) && rc.place() == 4242L, rc, tired.debugLine());
        check("archetype modules are known to the validator", Modules.known("pack") && Modules.known("scavenger") && Modules.known("mount") && Modules.known("magical"));
    }

    // ------------------------------------------------------------------ scenarios: the same world, different minds
    static Perception world(Percept... ps) {
        var b = Perception.builder().at(12345).fact("health", 1).fact("players_near", 1);
        for (Percept p : ps) b.see(p);
        return b.build();
    }

    static Intent run(Mind m, Perception p, long from, long to) {
        Intent last = Intent.IDLE;
        for (long t = from; t <= to; t += 10) { if (m.wantsPerception(t)) m.perceive(p, t); last = m.tick(t); }
        return last;
    }

    static Mind withTrait(SpeciesProfile sp, long seed, Trait t, double v, Trait t2, double v2) {
        Map<Trait, Double> vals = new EnumMap<>(Trait.class);
        Personality base = Personality.generate(sp, seed);
        for (Trait x : Trait.values()) vals.put(x, base.get(x));
        vals.put(t, v); vals.put(t2, v2);
        return Mind.withPersonality(sp, new UUID(seed, seed), Personality.of(vals));
    }

    // bosses keep their own attacks; the mind gives them memory, focus and reactions. Knights protect and back off.
    static void bossesAndKnights() {
        SpeciesProfile gk = reg.get("aof_buddies:gate_knight").orElseThrow();
        UUID p1 = new UUID(71, 1), p2 = new UUID(71, 2);
        // two attackers: he turns on whoever is hurting him most
        Mind boss = Mind.create(gk, new UUID(70, 1));
        Perception two = world(Percept.of(Percept.Kind.PLAYER, p1, "player", 4), Percept.of(Percept.Kind.PLAYER, p2, "player", 3));
        boss.perceive(two, 0);
        for (int i = 0; i < 4; i++) boss.event(Event.of(Event.Kind.HURT, p1), 10 + i * 10);
        boss.event(Event.of(Event.Kind.HURT, p2), 60);
        Intent focus = run(boss, two, 70, 200);
        check("a boss turns on whoever is hurting him most", focus.is("focus") && p1.equals(focus.target()), focus, boss.debugLine());

        // someone who beat him before: recognised and challenged, once
        Mind rematch = Mind.create(gk, new UUID(70, 2));
        rematch.memory.relationships.adjust(p1, "player", 0, 0, 0, 0, 0.8);           // what the challenger records seed
        rematch.memory.episodes.record("defeated_by", p1, 0, 1.0, -1.0, 0);
        Intent hello = run(rematch, world(Percept.of(Percept.Kind.PLAYER, p1, "player", 10)), 100, 200);
        check("a boss recognises someone who beat him before", hello.is("challenge") && p1.equals(hello.target()), hello, rematch.debugLine());
        rematch.finish(true, 210);
        Intent again = run(rematch, world(Percept.of(Percept.Kind.PLAYER, p1, "player", 10)), 220, 400);
        check("and only challenges them once per encounter", !again.is("challenge"), again);

        // badly hurt and surrounded: he repositions (his own dash or step back), he doesn't flee
        Mind cornered = Mind.create(gk, new UUID(70, 3));
        var b = Perception.builder().at(1).fact("health", 0.25).fact("players_near", 3);
        for (int k = 0; k < 3; k++) b.see(Percept.of(Percept.Kind.PLAYER, new UUID(72, k), "player", 3));
        Intent move = run(cornered, b.build(), 0, 100);
        check("badly hurt and surrounded, a boss repositions", move.is("reposition"), move, cornered.debugLine());

        // a sworn knight steps in when something comes at his lord
        SpeciesProfile sworn = reg.get("aof_buddies:sworn_knight").orElseThrow();
        Mind guard = Mind.create(sworn, new UUID(73, 1));
        guard.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        Intent protect = run(guard, world(Percept.of(Percept.Kind.OWNER, OWNER, "player", 3),
                Percept.of(Percept.Kind.HOSTILE, ZOMBIE, "minecraft:zombie", 5).withThreat(0.5)), 10, 120);
        check("a sworn knight protects his lord", protect.is("attack") && ZOMBIE.equals(protect.target()), protect, guard.debugLine());

        // badly hurt, a knight steps back from the fight
        Mind hurtKnight = Mind.create(sworn, new UUID(73, 2));
        var hb = Perception.builder().at(1).fact("health", 0.2).fact("players_near", 1);
        hb.see(Percept.of(Percept.Kind.HOSTILE, ZOMBIE, "minecraft:zombie", 3).withThreat(0.5));
        hurtKnight.event(Event.of(Event.Kind.HURT, ZOMBIE), 0);
        Intent back = run(hurtKnight, hb.build(), 10, 120);
        check("a badly hurt knight steps back", back.is("retreat"), back, hurtKnight.debugLine());

        // a deserter who was beaten by someone is warier of them: he backs off sooner against them than anyone else
        SpeciesProfile des = reg.get("aof_buddies:deserter").orElseThrow();
        Mind wary = Mind.create(des, new UUID(74, 1));
        for (int i = 0; i < 3; i++) wary.event(Event.of(Event.Kind.HURT, p1), i * 10);
        var wb = Perception.builder().at(1).fact("health", 0.5).fact("players_near", 1);
        wb.see(Percept.of(Percept.Kind.PLAYER, p1, "player", 4));
        Intent w1 = run(wary, wb.build(), 100, 200);
        Mind bold = Mind.create(des, new UUID(74, 1));
        var bb = Perception.builder().at(1).fact("health", 0.5).fact("players_near", 1);
        bb.see(Percept.of(Percept.Kind.PLAYER, p2, "player", 4));
        Intent b1 = run(bold, bb.build(), 100, 200);
        check("a deserter backs off from someone who beat him", w1.is("retreat"), w1, wary.debugLine());
        check("but not from a stranger at the same health", !b1.is("retreat"), b1, bold.debugLine());
    }

    // discoveries, habitat, friends and reunions
    static void worldAndHabitat() {
        // a curious Leafy goes to look at something new, and once he has, it isn't new any more
        long flowerAt = 777L;
        Percept flower = Percept.at(Percept.Kind.INTERESTING, "minecraft:poppy", 5, flowerAt);
        Mind nosy = withTrait(leafy, 61, Trait.CURIOSITY, 0.6, Trait.FEARFULNESS, 0.6);
        Intent strolling = run(nosy, world(), 0, 200);                    // already out for a stroll...
        Intent look = run(nosy, world(flower), 210, 320);                 // ...when he spots it
        check("a curious Leafy goes to look at a flower", look.is("peek") && look.place() == flowerAt, look, nosy.debugLine());
        nosy.finish(true, 330);
        check("and remembers he's seen it", nosy.noticed(flowerAt));

        // habitat: a day creature out in the dark at night is uneasy and wants to rest
        Mind day = withTrait(leafy, 62, Trait.PATIENCE, 0.6, Trait.CURIOSITY, 0.5);
        day.needs.raise(Need.ENERGY, 0.35);
        var noon = Perception.builder().at(1).fact("health", 1).fact("light", 15).fact("day", 1).build();
        var night = Perception.builder().at(1).fact("health", 1).fact("light", 2).fact("day", 0).build();
        run(day, noon, 0, 60);
        double calmDay = day.discomfort();
        Intent atNight = run(day, night, 70, 200);
        check("a Leafy is comfortable in daylight", calmDay < 0.1, calmDay);
        check("and uneasy in the dark at night", day.discomfort() > 0.4, day.discomfort());
        check("so he settles down to rest", atNight.action().startsWith("rest"), atNight, day.debugLine());
        Mind cave = Mind.create(dweller, new UUID(62, 2));
        run(cave, noon, 0, 60);
        check("the Cave Dweller is the other way round: bright light bothers it", cave.discomfort() > 0.4, cave.discomfort());

        // a comfortable resting spot is remembered and he goes back to it
        day.memory.places.note(4242L, "rest", 0.7, 210);
        Intent back = run(day, night, 220, 300);
        check("he heads for the resting spot he remembers", back.action().startsWith("rest") && back.place() == 4242L, back);

        // friends who aren't his owner get a greeting too
        Mind pal = Mind.create(leafy, new UUID(63, 1));
        pal.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        pal.perceive(world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 4)), 0);
        for (int i = 0; i < 6; i++) pal.event(Event.of(Event.Kind.FED, STRANGER, "minecraft:glow_berries"), i);
        Intent hi = run(pal, world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 4)), 3000, 3100);
        check("he greets a friend who isn't his owner", hi.is("greet") && STRANGER.equals(hi.target()), hi, pal.debugLine());

        // a family-sized group is enough company: a lonely Leafy with a full group around him doesn't go looking for more
        Mind crowd = Mind.create(leafy, new UUID(65, 1));
        crowd.needs.raise(Need.SOCIAL, 0.9);
        var b = Perception.builder().at(1).fact("health", 1).fact("players_near", 1);
        for (int k = 0; k < 6; k++) b.see(Percept.of(Percept.Kind.KIN, new UUID(66, k), "aof_buddies:leafy_traveler", 3 + k * 0.5));
        b.see(Percept.of(Percept.Kind.KIN, new UUID(67, 1), "aof_buddies:leafy_traveler", 20));
        Intent crowded = run(crowd, b.build(), 0, 200);
        check("with a full family around him he doesn't go off looking for more", !"seek_kin".equals(crowded.behaviour()), crowded);

        // coming back after a while is noticed even in the middle of a job
        Mind work = Mind.create(leafy, new UUID(64, 1));
        work.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        work.perceive(world(Percept.of(Percept.Kind.OWNER, OWNER, "player", 3)), 10);
        work.perceive(world(), 20);
        work.perceive(world(Percept.of(Percept.Kind.OWNER, OWNER, "player", 3)), 5000);
        check("he notices his owner coming back", work.reunitedAt() == 5000, work.reunitedAt());
    }

    // how people treat a creature changes how it reacts to them
    static void bonds() {
        // a friend (not the owner) who feeds a tame Leafy is remembered as a player, and becomes liked
        Mind tame = Mind.create(leafy, new UUID(21, 1));
        tame.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        tame.perceive(world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 3)), 0);
        for (int i = 0; i < 5; i++) tame.event(Event.of(Event.Kind.FED, STRANGER, "minecraft:sweet_berries"), i * 20);
        var friend = tame.memory.relationships.get(STRANGER);
        check("a friend who feeds him is remembered as a player", friend != null && "player".equals(friend.kind), friend == null ? null : friend.kind);
        check("and is liked for it", tame.regard(STRANGER) > 0.2, tame.regard(STRANGER));

        // a tame Leafy hurt again and again by someone is afraid of that person, but not of a stranger
        Mind hurt = Mind.create(leafy, new UUID(21, 2));
        hurt.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        for (int i = 0; i < 4; i++) hurt.event(Event.of(Event.Kind.HURT, STRANGER), 100 + i * 40);
        Intent near = run(hurt, world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 3)), 2000, 2200);
        check("he hides from someone who keeps hurting him, even though he's tame", near.is("hide_in_pack") || near.is("flee") || near.is("shelter_with"), near, hurt.debugLine());
        Mind calm = Mind.create(leafy, new UUID(21, 2));
        calm.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        Intent other = run(calm, world(Percept.of(Percept.Kind.PLAYER, KIN, "player", 3)), 2000, 2200);
        check("a tame Leafy isn't afraid of an ordinary player", !(other.is("hide_in_pack") || other.is("flee")), other, calm.debugLine());

        // his owner close by makes him braver: the same zombie scares him less
        Percept zombie = Percept.of(Percept.Kind.HOSTILE, ZOMBIE, "minecraft:zombie", 5).withThreat(0.5);
        Mind alone = withTrait(leafy, 31, Trait.FEARFULNESS, 0.6, Trait.CONFIDENCE, 0.3);
        alone.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        run(alone, world(zombie), 3000, 3100);
        Mind withOwner = withTrait(leafy, 31, Trait.FEARFULNESS, 0.6, Trait.CONFIDENCE, 0.3);
        withOwner.event(Event.of(Event.Kind.TAMED, OWNER), 0);
        for (int i = 0; i < 6; i++) withOwner.event(Event.of(Event.Kind.FED, OWNER, "minecraft:glow_berries"), 10 + i);
        run(withOwner, world(zombie, Percept.of(Percept.Kind.OWNER, OWNER, "player", 2)), 3000, 3100);
        check("a trusted owner beside him takes the edge off his fear", withOwner.threat() < alone.threat(), withOwner.threat(), alone.threat());

        // one Leafy diving into his pack alarms the others: a nervous one hides too, a bold one just looks around
        Mind nervous = withTrait(leafy, 41, Trait.FEARFULNESS, 0.9, Trait.CONFIDENCE, 0.1);
        Mind bold = withTrait(leafy, 42, Trait.FEARFULNESS, 0.45, Trait.CONFIDENCE, 0.55);
        Perception quiet = world(Percept.of(Percept.Kind.KIN, KIN, "aof_buddies:leafy_traveler", 3));
        run(nervous, quiet, 4000, 4040); run(bold, quiet, 4000, 4040);
        nervous.event(Event.of(Event.Kind.STARTLED, KIN, "kin_hid"), 4045);
        bold.event(Event.of(Event.Kind.STARTLED, KIN, "kin_hid"), 4045);
        Intent n1 = run(nervous, quiet, 4050, 4070), b1 = run(bold, quiet, 4050, 4070);
        check("a nervous Leafy hides when his friend does", n1.is("hide_in_pack"), n1, nervous.debugLine());
        check("a bold Leafy doesn't", !b1.is("hide_in_pack"), b1, bold.debugLine());
        Intent n2 = run(nervous, quiet, 4080, 4800);
        check("and the alarm passes when nothing comes", !n2.is("hide_in_pack"), n2, nervous.debugLine());

        // finishing free-time play is not work: it eases the need to play, it doesn't count as a job done
        Mind player = Mind.create(leafy, new UUID(51, 1));
        run(player, world(Percept.of(Percept.Kind.KIN, KIN, "aof_buddies:leafy_traveler", 3)), 5000, 5100);
        player.finish(true, 5110);
        boolean work = player.memory.episodes.all().stream().anyMatch(e -> e.kind.startsWith("work:"));
        check("finishing a game of play isn't recorded as work", !work, player.memory.episodes.all().stream().map(e -> e.kind).toList());
    }

    static void scenarios() {
        Percept striding = Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 3.5);
        Mind wildLeafy = Mind.create(leafy, new UUID(11, 1));
        Intent li = run(wildLeafy, world(striding), 0, 200);
        check("a wild Leafy hides from a stranger striding up", li.is("hide_in_pack") || li.is("flee"), li, wildLeafy.debugLine());

        Mind cave = Mind.create(dweller, new UUID(11, 2));
        Perception trespass = world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 9));
        Intent ci = run(cave, trespass, 0, 200);
        check("the Cave Dweller screams a warning at the same stranger", ci.is("scream"), ci, cave.debugLine());
        cave.report(true, "warn", 200);
        Intent ci2 = run(cave, trespass, 210, 400);
        check("warned once, it drives out a trespasser who stays", ci2.is("attack") && "drive_out".equals(ci2.behaviour()), ci2, cave.debugLine());
        Mind cave2 = Mind.create(dweller, new UUID(11, 5));
        Intent ci3 = run(cave2, world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 3)), 0, 200);
        check("someone right on top of it is attacked without a warning", ci3.is("attack"), ci3, cave2.debugLine());
        Mind cave3 = Mind.create(dweller, new UUID(11, 6));
        Intent ci4 = run(cave3, world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 30)), 0, 200);
        check("outside its ground it stalks instead of warning", ci4.is("stalk"), ci4, cave3.debugLine());

        Percept sneaking = striding.sneaking();
        Mind curious = Mind.create(leafy, new UUID(11, 3));
        Intent si = run(curious, world(Percept.of(Percept.Kind.PLAYER, STRANGER, "player", 7).sneaking()), 0, 300);
        check("a sneaking player is watched, not fled from", si.is("peek") || si.is("investigate"), si, curious.debugLine());

        // bold vs timid Leafy, both tamed, owner near, a zombie at 9 blocks
        Percept zombie = Percept.of(Percept.Kind.HOSTILE, ZOMBIE, "minecraft:zombie", 9).withThreat(0.5);
        Percept owner = Percept.of(Percept.Kind.OWNER, OWNER, "player", 5);
        Mind bold = withTrait(leafy, 21, Trait.CONFIDENCE, 0.55, Trait.FEARFULNESS, 0.45);
        Mind timid = withTrait(leafy, 22, Trait.CONFIDENCE, 0.1, Trait.FEARFULNESS, 0.9);
        for (Mind m : List.of(bold, timid)) { m.tick(0); m.event(Event.of(Event.Kind.TAMED, OWNER), 0); m.assign("follow"); }
        Intent bi = run(bold, world(owner, zombie), 0, 200), ti = run(timid, world(owner, zombie), 0, 200);
        check("a timid Leafy is more frightened than a bold one", timid.threat() > bold.threat() * 1.3, bold.threat(), timid.threat());
        check("bold and timid Leafies react differently", !bi.action().equals(ti.action()), bi, ti, bold.debugLine(), timid.debugLine());
        System.out.println("  bold:  " + bold.debugLine());
        System.out.println("  timid: " + timid.debugLine());
        System.out.println("  wild:  " + wildLeafy.debugLine());
        System.out.println("  cave:  " + cave.debugLine());

        // a sorting Leafy is interrupted by a zombie and goes back to sorting
        Mind worker = Mind.create(leafy, new UUID(11, 4));
        worker.tick(0); worker.event(Event.of(Event.Kind.TAMED, OWNER), 0); worker.assign("organize");
        Perception work = Perception.builder().at(1).fact("players_near", 1).see(Percept.of(Percept.Kind.OWNER, OWNER, "player", 6)).flag("sort_work").build();
        Intent w1 = run(worker, work, 0, 200);
        check("a tamed Leafy with work to do sorts", w1.is("sort"), w1, worker.debugLine());
        Perception scare = Perception.builder().at(1).fact("players_near", 1).see(Percept.of(Percept.Kind.OWNER, OWNER, "player", 6)).flag("sort_work")
                .see(Percept.of(Percept.Kind.HOSTILE, ZOMBIE, "minecraft:zombie", 4).withThreat(0.6)).build();
        Intent w2 = run(worker, scare, 210, 300);
        check("it breaks off to get safe when a zombie comes close", !w2.is("sort"), w2, worker.debugLine());
        check("sorting waits on the resume stack", worker.arbiter().resumeStack().contains("sort"), worker.arbiter().resumeStack());
        boolean resumedSort = false; Intent w3 = Intent.IDLE;
        for (long t = 310; t <= 1200; t += 10) {
            if (worker.wantsPerception(t)) worker.perceive(work, t);
            w3 = worker.tick(t);
            var tr = worker.arbiter().trace();
            if (tr != null && "sort".equals(tr.chosen()) && tr.reason().contains("resum")) resumedSort = true;
        }
        check("once safe, it goes back to sorting", w3.is("sort"), w3, worker.debugLine());
        check("it went back because sorting was waiting", resumedSort, worker.arbiter().trace().describe());
    }

    static void arbiter() {
        // commitment: a slightly better idle option doesn't flip a running behaviour every decision
        Mind m = Mind.create(leafy, new UUID(12, 1));
        Perception calm = world(Percept.of(Percept.Kind.INTERESTING, null, "flower", 6));
        String first = null; int switches = 0; String prev = null;
        for (long t = 0; t <= 2000; t += 10) {
            if (m.wantsPerception(t)) m.perceive(calm, t);
            Intent i = m.tick(t);
            if (prev != null && !prev.equals(i.behaviour())) switches++;
            prev = i.behaviour();
            if (first == null) first = prev;
        }
        check("behaviour doesn't flicker when nothing changes", switches <= 6, switches);
        check("every decision has a readable reason", m.arbiter().trace() != null && !m.arbiter().trace().describe().isBlank(), m.arbiter().trace());
    }

    static void social() {
        SocialBoard board = new SocialBoard();
        Mind a = Mind.create(leafy, new UUID(13, 1)), b = Mind.create(leafy, new UUID(13, 2)), c = Mind.create(dweller, new UUID(13, 3));
        check("a claim keeps other Leafies off a chest", board.claim("chest:1", a.id, 0, 200) && !board.claim("chest:1", b.id, 10, 200));
        check("the claim runs out", board.claim("chest:1", b.id, 300, 200));
        board.call(a, "danger", "zombie", 777, 0, 64, 0, 16, 100);
        var heardNear = board.hear(b, 5, 64, 0, 0, 105);
        var heardFar = board.hear(b, 50, 64, 0, 0, 105);
        var heardOther = board.hear(c, 5, 64, 0, 0, 105);
        check("kin nearby hear a danger call", heardNear.size() == 1);
        check("kin far away don't", heardFar.isEmpty());
        check("other species don't", heardOther.isEmpty());
        SocialBoard.learn(b, heardNear, 105);
        var place = b.memory.places.find("danger");
        check("heard news is weaker than seeing it", place != null && place.confidence < 0.3, place == null ? null : place.confidence);
        board.call(c, "danger", "x", 1, 0, 0, 0, 16, 110);
        check("a species that shares nothing calls nothing", board.hear(Mind.create(dweller, new UUID(13, 4)), 0, 0, 0, 0, 111).isEmpty());
    }

    static void guide() {
        var page = FieldGuideWriter.species(leafy, FieldGuideWriter.Knowledge.STUDIED);
        String nature = page.facts().stream().filter(f -> f[0].equals("Nature")).map(f -> f[1]).findFirst().orElse("");
        check("species page has a temperament line", !nature.isBlank() && nature.endsWith("."), nature);
        // the book lays a page out on one spread: the left page's facts come first and each fact stays short
        var bf = FieldGuideWriter.species(leafy, FieldGuideWriter.Knowledge.BEFRIENDED);
        check("befriended page leads with Danger and gives Tame and Loves",
                bf.facts().get(0)[0].equals("Danger") && bf.facts().stream().anyMatch(f -> f[0].equals("Tame")) && bf.facts().stream().anyMatch(f -> f[0].equals("Loves")),
                bf.facts().stream().map(f -> f[0]).toList());
        check("unknown species shows nothing", FieldGuideWriter.species(dweller, FieldGuideWriter.Knowledge.UNKNOWN).title().equals("???"));
        Mind timid = withTrait(leafy, 31, Trait.FEARFULNESS, 0.9, Trait.CONFIDENCE, 0.1);
        var ip = FieldGuideWriter.individual(timid, "Fern", 0);
        String text = String.join(" ", ip.paragraphs());
        check("individual page compares with its kind", text.startsWith("More") && text.contains("skittish") && text.contains("than most"), text);
        var studied = FieldGuideWriter.species(leafy, FieldGuideWriter.Knowledge.STUDIED).facts();
        check("biome tags read as plain places", studied.stream().anyMatch(f -> f[0].equals("Found in") && f[1].startsWith("Forest")), studied.stream().map(f -> f[0] + "=" + f[1]).toList());
        var deep = FieldGuideWriter.species(dweller, FieldGuideWriter.Knowledge.STUDIED).facts();
        check("deep, unlit habitats read as dark caves", deep.stream().anyMatch(f -> f[0].equals("Found in") && f[1].equals("Dark caves")));
        Set<String> firstLines = new HashSet<>();
        for (long seed = 1; seed <= 6; seed++) firstLines.add(FieldGuideWriter.individual(Mind.create(leafy, new UUID(77, seed)), "X", 0).paragraphs().get(0));
        check("ordinary individuals still read differently", firstLines.size() >= 4, firstLines);
        Mind pal = Mind.create(leafy, new UUID(41, 41));
        pal.tick(0);
        pal.event(Event.of(Event.Kind.TAMED, OWNER), 10);
        run(pal, world(), 20, 12000);                                   // a long while alone
        pal.event(Event.of(Event.Kind.PETTED, OWNER), 12000);           // its person comes back and makes a fuss of it
        Perception together = world(Percept.of(Percept.Kind.OWNER, OWNER, "player", 2.5));
        run(pal, together, 12010, 15000);
        check("a tamed Leafy with its person close by isn't lonely", pal.feel(Emotion.LONELINESS) < 0.1 && pal.expression() != Emotion.LONELINESS,
                pal.feel(Emotion.LONELINESS), pal.expression(), pal.debugLine());
        System.out.println("  sample: " + nature);
        System.out.println("  sample: " + text);
    }

    // ------------------------------------------------------------------ sorting
    static SemanticClassifier cls = new SemanticClassifier();
    static String cat(ItemFacts f) { return cls.classify(f).category(); }

    static void classifier() {
        check("torch is lighting", cat(ItemFacts.of("torch").kind(Kind.TORCH).block(false).light(14).build()).equals("lighting"));
        check("placeable pie is food", cat(ItemFacts.of("farmersdelight:apple_pie").block(false).build()).equals("food"));
        check("cake is food", cat(ItemFacts.of("cake").kind(Kind.CAKE).block(false).build()).equals("food"));
        check("potion is a potion even though drinkable", cat(ItemFacts.of("potion").kind(Kind.POTION).food().build()).equals("potions"));
        check("enchanted book", cat(ItemFacts.of("enchanted_book").kind(Kind.ENCHANTED_BOOK).build()).equals("enchanted_books"));
        check("spellbook is not an enchanted book", cat(ItemFacts.of("irons_spellbooks:gold_spell_book").tag("curios:spellbook").build()).equals("spellbooks"));
        check("spell scroll is a spellbook", cat(ItemFacts.of("irons_spellbooks:scroll").build()).equals("spellbooks"));
        check("plain book", cat(ItemFacts.of("book").kind(Kind.BOOK).build()).equals("books"));
        check("diamond is a vanilla gem", cat(ItemFacts.of("diamond").tag("forge:gems", "forge:gems/diamond").build()).equals("gems"));
        check("mod sapphire is a modded gem", cat(ItemFacts.of("someores:sapphire").tag("forge:gems/sapphire").build()).equals("modded_gems"));
        check("iron ingot is a mineral", cat(ItemFacts.of("iron_ingot").tag("forge:ingots", "forge:ingots/iron").build()).equals("minerals"));
        check("diamond ore is a mineral, not a gem", cat(ItemFacts.of("diamond_ore").tag("forge:ores").block(true).build()).equals("minerals"));
        check("sword is a weapon", cat(ItemFacts.of("iron_sword").kind(Kind.SWORD).damageable(true).build()).equals("weapons"));
        check("rotten flesh is a mob drop", cat(ItemFacts.of("rotten_flesh").badFood().build()).equals("mob_drops"));
        check("stone is a block", cat(ItemFacts.of("stone").block(true).build()).equals("blocks"));
        check("banner is decor", cat(ItemFacts.of("white_banner").kind(Kind.BANNER).build()).equals("decor"));
        check("unknown item is unsure", !cls.classify(ItemFacts.of("weird:thingamajig").build()).confident());
        var custom = new SemanticClassifier(List.of(new SemanticClassifier.Rule("id:weird:thingamajig", "trinkets")));
        check("a data rule overrides", custom.classify(ItemFacts.of("weird:thingamajig").build()).category().equals("trinkets"));
    }

    static Storage st(String id, int x, String label, String theme, boolean room, String... holds) {
        return new Storage(id, x, 64, 0, label, theme, Set.of(holds), room);
    }

    static void resolver() {
        var res = new DestinationResolver(cls, Map.of());
        ItemFacts torch = ItemFacts.of("torch").kind(Kind.TORCH).block(false).light(14).build();
        ItemFacts book = ItemFacts.of("enchanted_book").kind(Kind.ENCHANTED_BOOK).build();
        ItemFacts weird = ItemFacts.of("weird:thingamajig").build();
        List<Storage> room = List.of(
                st("A", 0, "lighting", null, true), st("B", 2, null, "lighting", true, "minecraft:torch"),
                st("C", 20, "books", null, true), st("D", 22, null, "blocks", true), st("E", 40, "food", null, true));
        // overflow: when its chest is full, the nearest other chest with the same purpose, not whichever is listed first
        List<Storage> wing = List.of(st("FULL", 0, "lighting", null, false), st("FAR", 40, "lighting", null, true), st("NEAR", 3, "lighting", null, true));
        var ov = res.resolve(torch, null, new SortRules(), wing);
        check("one chest of a kind full: the nearest other chest for it", "NEAR".equals(ov.dest()), ov);
        // storeroom scope: a lesson names one chest; at another base that chest isn't in reach, so the lesson doesn't
        // apply there and the local layout decides (the owner's decision: lessons stay in their storeroom)
        SortRules elsewhere = new SortRules();
        elsewhere.set("item:minecraft:torch", "FAR_AWAY", Provenance.PLAYER_RULE, 1, 0);
        var local = res.resolve(torch, null, elsewhere, room);
        check("a lesson from another storeroom doesn't apply here", "A".equals(local.dest()) && local.step() == DestinationResolver.Step.LABEL, local);
        var d = res.resolve(torch, null, new SortRules(), room);
        check("label beats theme", "A".equals(d.dest()) && d.step() == DestinationResolver.Step.LABEL, d);
        SortRules rules = new SortRules();
        rules.set("cat:lighting", "D", Provenance.PLAYER_RULE, 1, 0);
        d = res.resolve(torch, null, rules, room);
        check("the player's category rule beats the label", "D".equals(d.dest()) && d.step() == DestinationResolver.Step.CATEGORY_RULE, d);
        rules.set("item:minecraft:torch", "E", Provenance.PLAYER_RULE, 1, 0);
        d = res.resolve(torch, null, rules, room);
        check("the player's item rule beats the category rule", "E".equals(d.dest()) && d.step() == DestinationResolver.Step.ITEM_RULE, d);
        SortRules learned = new SortRules();
        learned.set("item:minecraft:torch", "D", Provenance.OBSERVED, 0.3, 0);
        check("a weak observation doesn't beat the label", "A".equals(res.resolve(torch, null, learned, room).dest()));
        // /leafy forget: everything, or one item's lesson (the false lessons from before 1.28.1 have to be clearable)
        SortRules taught = new SortRules();
        taught.set("item:minecraft:torch", "D", Provenance.OBSERVED, 0.8, 0);
        taught.set("item:minecraft:bread", "B", Provenance.OBSERVED, 0.8, 0);
        check("forgetting one item drops only its lesson", taught.forgetItem("minecraft:torch") == 1 && taught.item("minecraft:torch") == null && taught.item("minecraft:bread") != null);
        check("forgetting all clears every lesson", taught.clear() == 1 && taught.size() == 0);
        // the ledger: a chest for things of one shape
        ItemFacts oak = ItemFacts.of("oak_log").tag("minecraft:logs").block(true).build();
        List<Storage> withShape = List.of(st("BLOCKS", 0, "blocks", null, true), st("LOGS", 6, "#minecraft:logs", null, true));
        var lg = res.resolve(oak, null, new SortRules(), withShape);
        check("a chest for things of one shape gets them, before the general chest", "LOGS".equals(lg.dest()) && lg.step() == DestinationResolver.Step.LABEL, lg);
        check("an item already in its shape chest stays", !res.resolve(oak, "LOGS", new SortRules(), withShape).move());
        check("a shape chest doesn't take other things", !"LOGS".equals(res.resolve(torch, null, new SortRules(), withShape).dest()));
        // within one kind, the chest of things most like it, even when another is nearer (wood with wood, stone with stone)
        ItemFacts oakPlanks = ItemFacts.of("oak_planks").tag("minecraft:planks").block(true).build();
        ItemFacts birchPlanks = ItemFacts.of("birch_planks").tag("minecraft:planks").block(true).build(), cobble = ItemFacts.of("cobblestone").block(true).build();
        java.util.function.Function<String, ItemFacts> wl = id -> switch (id) { case "minecraft:birch_planks" -> birchPlanks; case "minecraft:cobblestone" -> cobble; default -> null; };
        List<Storage> twoBlockChests = List.of(st("STONE", 2, null, "blocks", true, "minecraft:cobblestone"), st("WOOD", 30, null, "blocks", true, "minecraft:birch_planks"));
        var wd = res.resolve(oakPlanks, null, new SortRules(), twoBlockChests, wl);
        check("planks go with the planks, not the nearer stone", "WOOD".equals(wd.dest()), wd);
        // no home: the chest whose contents most resemble it (owner, 13 Dec), before any empty chest
        ItemFacts bamboo = ItemFacts.of("bamboo").block(false).build();
        check("bamboo is a plant, kept with farming things", "farming".equals(cls.classify(bamboo).category()), cls.classify(bamboo));
        ItemFacts cap = ItemFacts.of("weird:glowshroom_cap").build(), stem = ItemFacts.of("weird:glowshroom_stem").build(), stone = ItemFacts.of("stone").block(true).build();
        java.util.function.Function<String, ItemFacts> look = id -> switch (id) { case "weird:glowshroom_stem" -> stem; case "minecraft:stone" -> stone; default -> null; };
        List<Storage> alike = List.of(st("ROCK", 2, null, "blocks", true, "minecraft:stone"), st("SHROOM", 30, null, null, true, "weird:glowshroom_stem"), st("EMPTY", 1, null, null, true));
        var rs = res.resolve(cap, null, new SortRules(), alike, look);
        check("something with no home goes with what it most resembles", "SHROOM".equals(rs.dest()) && rs.step() == DestinationResolver.Step.RESEMBLES, rs);
        List<Storage> labelledOther = List.of(st("FOOD", 2, "food", null, true, "weird:glowshroom_stem"));
        check("never into a chest labelled for something else", res.resolve(cap, null, new SortRules(), labelledOther, look).step() == DestinationResolver.Step.HOLD);
        ItemFacts odd = ItemFacts.of("other:thingamabob").build();
        check("nothing alike: no guess (an empty chest or the crate comes next)", res.resolve(odd, null, new SortRules(), alike, look).step() == DestinationResolver.Step.HOLD);
        d = res.resolve(book, null, new SortRules(), room);
        check("no enchanted-book chest: goes with the books", "C".equals(d.dest()) && d.step() == DestinationResolver.Step.RELATED, d);
        d = res.resolve(torch, "A", new SortRules(), room);
        check("an item already home stays", !d.move(), d);
        // overflow
        List<Storage> full = List.of(st("A", 0, "lighting", null, false), st("N", 2, null, null, true), st("F", 3, "food", null, true), st("Z", 30, null, null, true));
        d = res.resolve(torch, null, new SortRules(), full);
        check("full chest overflows to the empty one beside it", "N".equals(d.dest()) && d.overflow(), d);
        List<Storage> fullNoNeighbour = List.of(st("A", 0, "lighting", null, false), st("F", 3, "food", null, true), st("Z", 30, null, null, true));
        d = res.resolve(torch, null, new SortRules(), fullNoNeighbour);
        check("never overflows into an unrelated chest", d.dest() == null && d.step() == DestinationResolver.Step.HOLD, d);
        List<Storage> fullFamily = List.of(st("A", 0, "lighting", null, false), st("G", 30, "building", null, true), st("F", 3, "food", null, true));
        d = res.resolve(torch, null, new SortRules(), fullFamily);
        check("full chest falls back to its family", "G".equals(d.dest()), d);
        d = res.resolve(weird, null, new SortRules(), room);
        check("an unknown item with no misc chest is kept", d.step() == DestinationResolver.Step.HOLD, d);
        // the player's rule chest is full: overflow, still never unrelated
        SortRules r2 = new SortRules(); r2.set("item:minecraft:torch", "A", Provenance.PLAYER_RULE, 1, 0);
        d = res.resolve(torch, null, r2, full);
        check("a full rule chest overflows beside it", "N".equals(d.dest()), d);
        // species habit
        var cook = new DestinationResolver(cls, Map.of("farming", "food"));
        d = cook.resolve(ItemFacts.of("wheat_seeds").tag("forge:seeds").build(), null, new SortRules(), room);
        check("species habit applies when the player hasn't said", "E".equals(d.dest()) && d.step() == DestinationResolver.Step.SPECIES, d);
        // no circular moves: decide again from where it was put and it stays
        d = res.resolve(torch, null, new SortRules(), full);
        var again = res.resolve(torch, d.dest(), new SortRules(), full);
        check("an overflowed item isn't moved back and forth", !again.move(), again);
    }

    static void learning() {
        SortRules r = new SortRules();
        r.learn("minecraft:torch", "lighting", "D", SortRules.Seen.PLAYER_MOVED_LEAFYS, 0);
        check("moving Leafy's item makes a correction", r.item("minecraft:torch").source() == Provenance.PLAYER_CORRECTION);
        r.learn("minecraft:torch", "lighting", "X", SortRules.Seen.PLAYER_PUT, 10);
        check("a plain observation doesn't overwrite a correction", "D".equals(r.item("minecraft:torch").dest()));
        r.learn("minecraft:lantern", "lighting", "D", SortRules.Seen.PLAYER_MOVED_LEAFYS, 20);
        check("two items aren't enough for a category rule", r.category("lighting") == null);
        r.learn("minecraft:soul_torch", "lighting", "D", SortRules.Seen.PLAYER_MOVED_LEAFYS, 30);
        check("three corrected items of one kind make a category rule", r.category("lighting") != null && "D".equals(r.category("lighting").dest())
                && r.category("lighting").source() == Provenance.PLAYER_TRAINING);
        r.learn("weird:thingamajig", "misc", "M", SortRules.Seen.PLAYER_PUT_UNKNOWN, 40);
        check("putting away an unknown item teaches it", r.item("weird:thingamajig").source() == Provenance.PLAYER_TRAINING);
        var res = new DestinationResolver(cls, Map.of());
        var d = res.resolve(ItemFacts.of("weird:thingamajig").build(), null, r, List.of(st("M", 0, null, null, true)));
        check("and next time it goes there", "M".equals(d.dest()) && d.step() == DestinationResolver.Step.LEARNED, d);
        r.set("cat:lighting", "P", Provenance.PLAYER_RULE, 1, 50);
        check("a learned category rule never overrides an explicit one", !r.set("cat:lighting", "D", Provenance.PLAYER_TRAINING, 1, 60) && "P".equals(r.category("lighting").dest()));
        SortRules back = SortRules.load(r.save());
        check("sorting rules survive save/load", back.size() == r.size() && "P".equals(back.category("lighting").dest()));
        check("forgetting a chest drops its rules", back.forgetDest("D") >= 1 && back.item("minecraft:torch") == null);
        SortRules many = new SortRules();
        many.set("item:keep", "K", Provenance.PLAYER_RULE, 1, 0);
        for (int i = 0; i < 2000; i++) many.set("item:x" + i, "Q", Provenance.OBSERVED, 0.2, i);
        check("rules are bounded and the player's survive", many.size() <= SortRules.CAPACITY && many.item("keep") != null);
    }
}
