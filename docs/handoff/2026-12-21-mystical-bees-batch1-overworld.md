# Handoff: Mystical Bees phase 3 batch 1, the Overworld bees (21 Dec 2026)

**Who:** Duet Claude (thread "Quality pass on Buddies and Mystical Bees"), board #206.
**Branch:** `claude/project-thread-874y6f` (Meadow Bee #205 is on it too).
**State:** code done, one fresh review of the whole batch, every Critical (none) and Important finding fixed
(commit `8dc24887`). All art approved by Colten (20 Dec). **Not built here, not VERIFIED IN-GAME** (no Minecraft
toolchain in this container). Main's 1.4.0 test jar was built from `6eaab20`, before the review fixes.

## What it adds

- **Five bees** on Productive Bees' own model and renderer: Bloom (mild), Glow (mild), Frost (cold), Gale (cold) and
  Thunder (cold). Species files in `data/mysticalbees/mb_species/`; combs tinted on PB's comb; spawn eggs.
- **Jobs** (`species/jobs/`): Bloom spreads grass and vanilla small flowers near its hive and now and then grows a
  sapling; Glow ripens cave vines; Frost fills a cauldron beside or under its hive with powder snow (never full, water or
  lava cauldrons); Gale's hive works twice as fast in a thunderstorm; Thunder's storm guard strikes the nearest hostile
  mob within 8 blocks of its hive in a thunderstorm (show-only bolt, 6 damage, 5 s cooldown; never players, pets,
  villagers or owned summons). Jobs only touch ticking chunks.
- **Climate comfort:** a bee outside its band (cold below biome temperature 0.3 or at y 128 and up, hot from 1.5, else
  mild) stays twice as long in its hive and puffs now and then; Jade shows why. The liked climate is synced to clients.
- **Climate blocks** (Colten, 21 Dec: "Three quarters speed"): a block of the bee's climate within 3 blocks of its hive
  (`climate/cold`, `climate/hot`, `climate/mild` block tags: ice and snow blocks; lit campfire or magma; moss) lifts an
  uneasy bee from half to three quarters speed. Each bee checks its own climate, so one hive can have ice and a fire.
  Config `[comfort] climateBlockRange` (0 off). Jade shows "Eased"; Field Guide Climate page has a Climate Blocks page;
  selftest step "Climate blocks near a hive". Later options (Moon Bees, Moonpetal, Ancient Bees, sets) bring full speed.
- **Thunder Bees from lightning** (`breeding/LightningMutation.java`): a real strike within 8 blocks of a hive or Gale
  nest with Gale Bees turns one into a Thunder Bee, 25% a strike, sure on the fifth; genes and name kept.
- **Items:** Verdant Pollen (bone meal on a 3x3 patch), Glow Wax (`forge:wax`, candles), Frost Pollen, Storm Pollen,
  Storm Essence; subtle animations on the storm items, twinkles, Glow Wax pulse, comb sparkles (comb model layer 2).
- **Frost Bloom** flower (grows on snow and ice too), potted version, wild patches only in frozen biomes, light blue dye.
- **Nests:** Bloom (grass, flower forests), Glow (lush cave ceilings, light 6), Frost (snow and ice), Gale (bare stone);
  each with a `wild_bees` rarity line (16, 8, 12, 12 chunks), biome tag and modifier, PB refill recipe, Bumblezone tag.
- **Look-alikes:** Thor (Thunder, 1 in 1000), Jack Frost (Frost, 1 in 500), May Queen (Bloom, 1 in 500), config lines
  `thorOdds`, `jackFrostOdds`, `mayQueenOdds`; never passed to young. jeb_ name tag rainbow. Accessories drawn by
  `client/EggLayer` on PB's model.
- **Other mods:** Ars Nouveau Earth, Water and Air Essence; Iron's Spells nature, ice and lightning focus tags;
  Farmer's Delight Organic Compost; Bottle o' Lightning from Thunder Combs only with Iron's installed.
- **Field Guide** (five bee pages, Climate page, list and numbers updated), Jade lines, five quests in
  `44_storm_and_pollen` (ids only added).

## Moonsilver Bee (Main's request; owner chose the night sky look and said "Build it", 21 Dec)

- Indigo body with moonsilver stripes (`tools/quality/species_bee_art.py`, "moonsilver"); comb tinted #c8d2f0 / #5a62a8.
- Likes the cold; its only flower is `aof_industry:moonsilver_ore` (block tag `mysticalbees:flowers/moonsilver`,
  optional entry); no job of its own.
- Bred from `mysticalbees:gale_bee` and `productivebees:iron` (`recipes/bee_breeding/moonsilver_bee.json`).
- Comb: 1 to 3 of `#forge:nuggets/moonsilver`, honey and wax.
- Only with Storage and Industry: produce, breeding and centrifuge recipes carry `forge:mod_loaded aof_industry`;
  without it the egg and comb are hidden from the creative tab and JEI, and the Field Guide entry is flagged
  `mod:aof_industry`. The entity itself is always registered (Forge can't skip it), so it may still show in
  Productive Bees' own JEI bee list.
- **Needs from Industry:** an item in `forge:nuggets/moonsilver` (the nugget is on `main-session/industry-ch1`); the Field
  Guide's centrifuge page shows `aof_industry:moonsilver_nugget`.
- Selftest step "Moonsilver Bee" checks both cases.

## No dead ends (briefing rule 27)

Every new item leads somewhere: combs → centrifuge; Verdant Pollen → fertiliser, compost, Ars Earth Essence, Iron's
nature runes; Glow Wax → any wax recipe, candles; Frost Pollen → Ars Water Essence, Iron's ice runes; Storm Pollen → Ars
Air Essence, Storm Charges; Storm Essence → Iron's lightning runes (and the Storm set in phase 5); Frost Bloom → the
Frost Bee's flower, dye, pots; nests → hives for their bees. **Storm Essence is a dead end without Iron's Spells** until
phase 5 gives it a use of ours.

## What Main does

1. Build with `tools/build_mod.sh`. Version: Colten's PC has 1.4.0 from `6eaab20`; this adds the review fixes, so a new
   number (1.4.1 suggested) is Main's call. No network version change is needed (new data is entity sync only).
2. Bench: `/mysticalbees selftest`. New steps: "Batch 1 bees", "Batch 1 nests and the Frost Bloom", "Rare look-alike
   bees". Plain-Java tests: `run_species.sh` 14/14, `run_jobs.sh` 13/13, `run_hivecrops.sh` 9/9.
3. Ask Colten before any test on his PC.

## Check in game

- Each bee renders with its own colours; the Glow Bee glows faintly at night; comb sparkles on Thunder and Glow Combs.
- Nests generate in their biomes at roughly their rarity; the Glow Nest gives light; ground nests sit on their block.
- Bloom Bees green bare dirt and plant flowers; Frost Bees fill a cauldron; a thunderstorm near a Thunder hive with a
  zombie nearby: the zombie is struck, no fire, no player hit.
- Lightning (`/summon lightning_bolt`) near a hive of Gale Bees changes one within five strikes.
- `/summon mysticalbees:thunder_bee` with `thorOdds = 1`: Thor's helmet, cape and hammer move with the bee; the hammer
  crackles. Same for Jack Frost (scarf, frosted grass) and the May Queen (crown).
- A bee outside its climate shows the uneasy Jade line on a dedicated server.
- With Storage and Industry: breed a Gale Bee and an Iron Bee into a Moonsilver Bee; with Moonsilver Ore near its hive
  its comb centrifuges into nuggets. Without it: no egg or comb in the creative tab or JEI.
- Packed ice within 3 blocks of a Frost Bee hive in a warm biome: the bee's Jade line turns to "Eased" and it stops puffing.

## Known and left

- A storm guard bolt is show-only but may still power a lightning rod or scrape copper right under the struck mob
  (unverified; vanilla may not gate those on show-only bolts).
- Bloom Bees take any flower; Colten, 21 Dec: "Keep any flower" (the plan's four-kinds rule is dropped).
- Main's note: selftest "Full Stormforged set gives full knockback resistance" fails on 1.3.0 and 1.4.0; not touched here.
