# Handoff: Mystical Bees phase 3 batch 3, Moon, Rime and Frost, rare combinations and swarms (22 Dec 2026)

Board #211. Branch `claude/project-thread-874y6f`, from af814c2e (plan) to 9b9dacbb (review fixes). Spec with every owner
answer: `docs/superpowers/specs/2026-12-22-mystical-bees-batch3-moon-rime.md`; plan:
`docs/superpowers/plans/2026-12-22-mystical-bees-batch3-moon-rime.md`. Not compiled or run here (no Minecraft toolchain in
the cloud). Build it together with #206 and #210 from the branch head. A fresh whole-branch review (most capable model)
checked every new API against Productive Bees, Mystical Agriculture and Iron's 1.20.1 sources and found nothing that
won't compile; its gameplay findings are fixed in 9b9dacbb.

## What it adds

- **Rime and Frost (owner swapped the names):** batch 1's wild snowy bee is now the Rime Bee (`rime_*` ids). Old 1.4.0
  test worlds: `frost_nest`/`frost_pollen` remap to `rime_*` (MissingMappings) and an old wild Frost Bee becomes a Rime
  Bee on load (`species/Migration.java`, save mark `MBv3`; only bees Productive Bees saved, never a /summon tag). The
  new **Frost Bee** is made only: a Rime Bee kept in a hive in the Twilight Forest's snowy forest or glacier or
  Aquamirae's Ice Maze (biome tag `mysticalbees:makes_frost_bees`) turns, about 1 trip in 20, sure by the tenth. Job
  `frost_guard`: Slowness II on hostile mobs within 6 of its hive. Frost Comb: blue ice, Frost Essence, Iron's
  Permafrost Shard.
- **Moon Bee:** nocturnal, wild geode nest on peaks and slopes from y 120 (`moonBeeNestChunks` 6), flower Moonpetal
  (opens at dusk, closes at dawn in two steps, light 5/2/0) and amethyst clusters. Job `moon_calm`: at night calms
  hives within 6 one step and speeds budding amethyst within 4. Moon Comb: amethyst, Moon Pollen, Iron's Arcane Essence.
- **Look-alikes:** Snow Queen (Rime), Sleepyhead (Moon, Zz particle), Jack Frost moved to the Frost Bee; a Snow Queen
  made into a Frost Bee becomes Jack Frost. Odds `snowQueenOdds`, `sleepyheadOdds` (1000).
- **Neighbours:** hot and cold bees, and the Grave Bee with living bees, feud within 5 blocks; an Echo hive with 3+
  hives within 8 is crowded. One problem = uneasy (half speed), two = Unhappy (quarter speed). Feuding bees scuffle
  and sometimes sting (never below 2 health). Unhappy for 3 in-game days: the bee leaves and forms a swarm of one on a
  tree within 12 (never moving back into the hive it left). A steaming pot (water cauldron on a lit campfire) ends the
  hot/cold feud, a Moonpetal within 3 ends the Grave feud, a Moon hive calms at night, the **Calm Hive upgrade** (a PB
  upgrade item made by reflection, counted by reflection) keeps a hive content. Gale + Thunder: storm speed in any rain;
  Meadow + Bloom: +1 visit point. Jade shows the comfort and each problem.
- **Rare combinations** (`combos/`, rules in `ComboRules`, test `run_combos.sh` 10/10): a mixin on PB
  `BeeHelper.getBeeProduce` (RETURN, remap=false; `mixin/BeeProduceMixin`) adds Mist Pollen (steam garden, 1 in 5),
  Ghost Comb (Grave + Moon within 8, full-moon nights, 1 in 4) and Hush Comb (Echo + Moon alone within 8, 1 in 5).
  - **Mister** (block + BE + `MisterRenderer`, approved copper model, `batch3_mister_art.py --write`): hand or hopper
    fed (Mist Pollen only, holds 64, no screen), keeps a 5x5 (+-1 layer) Thriving, 5 minutes per pollen, arms ease up
    and wind down.
  - **Storm-fed field** (`StormField`): in thunder, Thriving crops within 8 of a working Thunder hive grow a stage each
    minute, hybrids x3 there, a show-only bolt 1 minute in 4 leaves Charged Pollen. **Charged Pollen on an MA Growth
    Accelerator** doubles it for one day (`ChargedAccelerators` SavedData; MA cooldown read by reflection, 10 s default).
  - **Ectoplasm** (Ghost Comb): right-click onto a Soul Jar that holds souls (or use with the jar in the other hand),
    +1 soul, never past the cap. Blood focus for Iron's Spells.
  - **Raise Swarm** (Iron's blood spell, `compat/irons/`, registered on `irons_spellbooks:spells` only when Iron's is
    loaded): 3 ghost bees at level 1, +1 per level (max 5), 15 s, sting = spell power (2 base), cooldown 30 s, mana 40
    +10/level. `GhostBee` extends vanilla Bee with its goals replaced; never saved; never targets friends; fades with
    its caster. Look B (owner), icon `textures/gui/spell_icons/raise_swarm.png`.
  - **Muffling Charm** (Hush Comb): Curios charm slot (by reflection) or just carried; your vibrations are cancelled
    unless a warden is within 8.
- **Swarms** (`swarm/`, rules and motion tested in `run_swarm.sh` 16/16; `SwarmMotion` is an exact port of the approved
  preview, checked frame by frame): once a minute per player, chance `swarmChance` 0.05 in `[wild_bees]`, a swarm of
  3 hangs 16-48 blocks away under natural leaves with open sky, in a biome where its nests grow, when its bees would be
  out; never within 64 of another, each 64x64 area at most every 1-2 days. Species weighted by its flowers (and
  Thriving crops for Meadow/Bloom) within 8, up to 8. Swarm bees: one gene a step up; 1 swarm in 20 has a look-alike; a
  Moon swarm leaves 1-2 Moonpetals. Empty PB bee cage takes one; an empty hive within 4 takes what it will store;
  breaking it lets the bees out angry; flies off after 10 minutes. `SwarmRenderer` draws six vanilla-shaped bee models
  (PB's default shape) crawling and one flying.
- **Recipes (owner set them, 22 Dec):** Mister (copper x3 / glass, Mist Pollen, glass / slab), Muffling Charm (string /
  Hush Pollen, echo shard, Hush Pollen / Hush Pollen), Calm Hive upgrade (PB layout: honeycomb blocks in the corners,
  four Mist Pollen round an Upgrade Base). Hush Pollen joins the eldritch focus tag, Ectoplasm the blood focus tag,
  Moon Pollen holy focus and Abjuration Essence. Muffling Charm in `curios:charm`.
- **Field Guide:** 39 bees, Rime/Frost/Moon pages, Neighbours, Swarms, new category Rare Combinations with recipe
  pages (Raise Swarm page only with Iron's). **Jade:** Mister pollen and time left, swarm species, bees and time left.
  **Quests** (earlier ids unchanged): Find a Moon Nest, Something Colder, A Steam Garden, Under a Full Moon, The
  Silent Grove. **Selftest:** Rime and Frost, Moon Bee and Moonpetal, Neighbours, Rare combinations, Wild swarms.

## What Main does

Build from the branch head with #206 and #210 (the mixin config now lists `BeeProduceMixin`), run the selftest, and
check in game when Colten agrees. Compile risks to watch, since the jars on your classpath may be newer than our
references: Iron's `AbstractSpell` API (checked against 1.20.1-legacy 3.4), Jade 11 `IServerDataProvider`, PB
`BeeHelper.getBeeProduce` signature. Curios and ProductiveLib are reached only by reflection.

## Check in game

- Rime and Frost looks; a Rime hive in the Twilight snowy forest turns a bee into a Frost Bee; mobs slow near it.
- Moon Nests on peaks; Moonpetals open at dusk; Moon Bees only out at night; Sleepyhead's Zz.
- Ember and Rime hives 4 apart puff and scuffle; a steaming pot between them stops it and brings Mist Pollen.
- The Mister: arms spin up smoothly, mist drifts, crops in the 5x5 shimmer Thriving; a hopper feeds it.
- A thunderstorm over a Thunder hive farm: crops grow a stage a minute, a harmless bolt leaves Charged Pollen.
- Charged Pollen on a Growth Accelerator: sparks, the crop above grows about twice as fast.
- Ghost Comb under a full moon; Ectoplasm on a Soul Jar adds a soul; Raise Swarm summons see-through glowing bees that
  sting enemies and fade after 15 s.
- Muffling Charm: walking past a sculk sensor in an ancient city doesn't trigger it.
- Swarms: set `swarmChance` to 1 near oak trees; the clump hangs, bees crawl and one flies; a cage takes one; an
  empty beehive below takes the rest.

## Known and left

- The Mister's arm angle advances per render call, so under shader shadow passes it may spin a bit faster (cosmetic).
- The Mister doesn't sync its count to clients: right-clicking a full Mister with pollen still swings the arm.
- The Verdant and Necromancy sets, and more spells (owner: "there should be more spells eventually"), are phase 5.
