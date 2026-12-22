# Mystical Bees phase 3, batch 3: Moon and Rime, relationships, rare combinations, swarms (proposal, 22 Dec 2026)

> **Status:** PROPOSAL. Owner said "Start batch 3" (22 Dec). Nothing is built until each question below is answered.
> Sources: design bible `docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md` (section 4 Moon and Rime
> rows, section 6 relationships and rare combinations, section 7 coexistence, section 10 Moonpetal, section 15 swarms),
> phase 3 scope `docs/superpowers/specs/2026-12-20-mystical-bees-phase3-scope.md`, and batches 1 and 2, whose kit
> (species file, Productive Bees' model, wild nest, job goal, climate and climate blocks, Field Guide, Jade, quests,
> selftest, look-alikes) this batch reuses.

## Rules that carry over

- Owner, 22 Dec: "this mod is not only an extension for productive bees but an extension and perfect blend for
  productive bees and mystical agriculture as well as some other mods, but mostly mystical agg." Every part of this
  batch should tie Productive Bees and Mystical Agriculture together where it can.

- Productive Bees' model, renderer, movement and spawn egg design; our own colours, clearly apart from vanilla's and
  from our other bees (the Meadow Bee is lavender, the Moonsilver Bee indigo and silver); default bee sounds.
- Combs on Productive Bees' comb texture, tinted; pollen on our pollen shape; every item has a real use in other mods
  (rule 27, no dead ends); no screens (rule 26); plain wording; a rarity line per wild species in `[wild_bees]`.
- Each bee takes a fitting existing block or its new flower; Moonpetal grows wild only "high up with a glow on it"
  (owner, 20 Dec).
- Uneasy means slower (half speed), never fighting; a climate block near the hive eases climate unease to three
  quarters speed (owner, 21 Dec).
- Every item id, biome id and recipe type is checked against the pack's installed mods before building. Checked so
  far in Iron's Spells and Ars Nouveau 1.20.1 source: `irons_spellbooks:arcane_essence`, `irons_spellbooks:permafrost_shard`,
  `irons_spellbooks:holy_focus` (tag), `ars_nouveau:abjuration_essence`.

## Proposal: species, products and jobs (question 1)

| Bee | Found | Climate | Flower | Comb gives (plus honey and wax) | Our item and its uses | Job |
| --- | --- | --- | --- | --- | --- | --- |
| Moon | Nests high on mountains (above y 120), and only out at night | cold | Moonpetal, or amethyst clusters | amethyst shards 1-2, Moon Pollen (25%), Iron's Spells Arcane Essence (10%) | Moon Pollen: Ars Nouveau Abjuration Essence; Iron's Spells holy focus | At night, uneasy hives within 6 blocks stop being uneasy; amethyst buds within 4 blocks grow faster |
| Rime | A Frost Bee kept in a hive in the Twilight Forest's snowy forest or glacier, or Aquamirae's Ice Maze, may turn into one (like Thunder and Ember) | cold | Frost Bloom, or ice, packed ice or snow | blue ice 1, Frost Essence (20%), Iron's Spells Permafrost Shard (10%) | Frost Essence: Iron's Spells ice materials, the Frost set (phase 5) | Water within 6 blocks of its hive never freezes, so its flowers and crops keep their water |

The bible's own "Arcane Essence" for the Moon Bee is left out: Iron's Spells already has an item by that name, so the
Moon comb gives Iron's own Arcane Essence instead.

New flower: **Moonpetal**, wild high on mountains, opens and glows faintly at night, closes by day; within 3 blocks of
a hive it calms the hostility below.

## Proposal: relationships (bible section 6)

| Pair | Effect | Fix |
| --- | --- | --- |
| Meadow and Bloom | Crops near both become Thriving faster | (good) |
| Gale and Thunder | Thunder Bees share their storm bonus with Gale neighbours | (good) |
| Moon and any | Calms uneasy hives within 6 blocks at night | (good) |
| Echo and busy neighbours | Echo uneasy with three or more other hives within 8 blocks | fewer hives near it |
| Cinder or Ember and Frost or Rime | Both uneasy within 8 blocks | 8 blocks apart, or running water between them |
| Grave and living bees | Living bees' hives within 8 blocks uneasy | 8 blocks apart, or Moonpetal within 3 blocks |

Jade names the reason ("Uneasy: an Ember Bee hive is 6 blocks away"). The Ancient Bee's pair waits for phase 6.

## Proposal: rare combinations, second version (owner asked for more depth, 22 Dec)

Owner on the first version: "there should be a smarter and better way of obtaining this than separating your bee farm
with a water stream, the mist pollen should also be used for something more ... something that goes a little deeper";
the storm field "would be cool to see a little more from"; the moonlit graveyard is "entirely too cool to not be used
in more ways, i REALLY want a necromancy set, and this would be the perfect introduction down that path. and maybe
something with summoning spells and stuff as well for irons"; the silent grove should "tie it into other mods or
progression elsewhere like dimensions or something, these are cool features that need real value."

Checked in Iron's Spells 1.20.1: `summon_damage` attribute, Raise Dead, Summon Vex and Summon Polar Bear spells.
Mystical Agriculture item ids (Soulium Dust, Soul Jar, Growth Accelerator) still to check on the installed jar.

1. **Steam garden:** a water cauldron over a lit campfire within 5 blocks of a cold hive (Rime or Frost) and a hot hive
   (Cinder or Ember) settles their feud: both visit the steaming pot and both give Mist Pollen. Uses:
   - **Mister** (new block): load it with Mist Pollen by hand or hopper; it mists a 5 by 5 patch, and every crop in it
     stays Thriving while it has pollen. Built for Mystical Agriculture essence farms.
   - **Calm Hive upgrade** (a Productive Bees hive upgrade): a hive with it is never uneasy, from climate or a feud. The
     late-game answer to comfort.
   - The Verdant set (phase 5).
2. **Storm-fed field:** in a thunderstorm, Thriving crops near a Thunder hive grow a full stage at once, hybrid seeds
   (Honeybloom, Stormbloom, Wardlace, Crownflower) turn up three times as often, and now and then a harmless bolt (no
   fire) leaves pollen on a crop. That pollen used on a Mystical Agriculture Growth Accelerator makes it work twice as
   fast for a day. (Drawing the items showed the mod already has Charged Pollen, from Thriving Stormbloom, used on the
   Garden Post; the bolt leaves that item, which gains the Growth Accelerator use, instead of a near-copy.)
3. **Moonlit graveyard (start of the necromancy path):** Grave and Moon hives together under a full moon give Ghost
   Comb: soul sand, Mystical Agriculture's Soulium Dust and Ectoplasm. Ectoplasm:
   - poured on a Mystical Agriculture Soul Jar, adds souls to it (a little), so bees help fill mob-essence seeds;
   - a new Iron's Spells spell, **Raise Swarm** (blood school): ghostly bees that sting your enemies for a while;
   - the **Necromancy set** (phase 5, a fifth set): summon damage and blood spell power, with Ars Nouveau and Iron's
     summons lasting longer.
4. **Silent grove:** an Echo hive and a Moon hive with no other hives within 8 blocks give Hush Comb: Echo Shards and
   Hush Pollen. Hush Pollen makes a **Muffling Charm** (Curios): your steps and actions don't set off sculk sensors or
   shriekers, for ancient cities and Deeper and Darker's Otherside (a warden still notices you up close). Also Iron's
   eldritch focus.

## Swarms (bible section 15), approved deeper form

Owner asked "can i ask what the swarm is for?"; answered (a second way to get bees, brought to you, often with better
genes) with a deeper version. **Answer (22 Dec): "Keep, deeper form".**
- **Attracting:** growing a bee's flower, or the crops it tends, can draw its swarm to that spot (a Moonpetal patch a
  Moon Bee swarm, a Thriving Mystical Agriculture farm Meadow and Bloom swarms). Your garden decides which bees find you.
- **Where:** hangs from a tree's leaves nearby (a block with bees buzzing round it); flies off after about ten minutes.
- **Catch:** an empty Productive Bees bee cage takes one bee; a swarm holds three.
- **Move them in:** an empty hive within 4 blocks takes in the whole swarm.
- **Worth chasing:** swarm bees often have one gene a step higher than nest bees; now and then a swarm carries a
  look-alike (Thor, the Phoenix and the rest); a Moon Bee swarm leaves Moonpetal seeds.
- **Config:** how often swarms come, in `[wild_bees]`.
- **Spawned on purpose, not constantly** (owner: "would a farm with a bunch of flowers constantly be spawning swarms?
  especially if they are in a glass cage, i want to make sure they interact with the environment properly, and are
  'spawned' on purpose"). **Answer (22 Dec): "Looks right"** to these rules:
  - at most one swarm within 64 blocks at a time, and at most one per area per in-game day or two;
  - it needs a natural tree (leaves that grew, not placed ones) with open sky above, so a glass-roofed or walled farm
    never gets one; the swarm flies in from outside and gathers on the leaves rather than appearing;
  - more flowers raise the chance only up to a small cap (about 8 of the bee's flowers), so a field of them is no
    better than a good patch;
  - only when the bee would be out: by day, not in rain (Gale in rain, Moon at night), in a biome where it can live.

## Questions for the owner (one at a time)

1. Moon and Rime: where found, products, uses and jobs in the first table.
   **Answers so far (22 Dec):** keep the Rime Bee, but swap the names: "swap the Rime bee with the frost bee, so the
   frost bee is what gives the frost set. it would make sense". So batch 1's wild snowy bee becomes the Rime Bee, and
   the bee made from it in the Twilight Forest or the Ice Maze is the Frost Bee, which gives Frost Essence. Its job:
   slowing hostile mobs near its hive ("the option for slowing hostiles is awesome i like that idea best"), in place
   of keeping water unfrozen. Asked about the Moon Bee giving rare "moonstone nuggets"; proposed Soul's Weapons
   moonstone at about 1 comb in 30 (moonsilver stays with the Moonsilver Bee). Owner: "i guess not, its a rare bee but
   we can maybe work some of that stuff out later into the whole combination of other mods and mystical agg". So no
   moonstone now; the Moon Bee's links to other mods and Mystical Agriculture are worked out later. The swap as laid out
   (Rime keeps batch 1's nest, pollen, powder snow job and look; the new Frost Bee gets deeper icy colours; Frost Bloom
   serves both; Jack Frost stays a wild bee and stays himself if he becomes a Frost Bee) had no objection.
2. Relationships and their fixes.
   **Answer (22 Dec):** "make it 5 blocks apart for options 5 and 6, and i wish they were slightly hostile to each other
   if they dont get along as well, not just work slower." So Cinder or Ember against Rime or Frost, and Grave against
   living bees, are within 5 blocks (not 8), and bees that don't get along also show it when they meet.
   Owner on how hostile: "how about both, the occasional sting so theres actually a reason to solve the issue, but its
   never enough to REALLY hurt or kill them". So when their bees meet outside they scuffle (chase, bump, angry puffs,
   buzzing) and now and then one stings the other for a little damage, never taking it below a safe floor, and the
   sting doesn't cost the bee its life as a vanilla sting does.
3. Rare combinations and their new items. First version: owner asked for more depth (see the second version above).
   **Answer (22 Dec) to the second version: "YES this is the kind of content im talking about!"**
4. Swarms. **Answer (22 Dec): "Keep, deeper form"** (above).
5. Comfort's third level, "Unhappy": the bible names it but never says what it does.
   **Answer (22 Dec): add it** (option 1): a hive with two problems at once (for example the wrong climate and a
   feuding neighbour) works at a quarter speed, and if it stays Unhappy for a long while one of its bees leaves as a
   swarm (which follows the swarm rules above and can be caught or lost).
6. Looks: bees, combs, items, the Moonpetal, the Moon Nest, swarms; previewed before anything goes in.
   **Moon Bee (22 Dec):** three looks and a mix shown (`batch3_bee_art.py`); owner: "i still think im going to stick
   with C": moonbeam body (pale silver-lilac), deep amethyst stripes, a gold crescent on its back.
   **Frost Bee (22 Dec):** vivid glacier blue body, white rime stripes, a frost crystal on its back: "Looks right".
   **Items (22 Dec, `batch3_items_art.py`):** combs, pollens, Frost Essence, Calm Hive upgrade: "the rest looks really
   good". Ectoplasm: "should have like little 'souls' flying through it every now and then" (added: two small souls
   rise through it every few seconds). Muffling Charm: the sleeping face read as a smile; of a wrapped bell and fading
   rings the owner chose "Fading rings". Effects (Moon Pollen glints, Mist Pollen steam, Hush Pollen pulse, Frost
   Essence motes, Ectoplasm souls, charm rings): "Add them".
   **Moonpetal (22 Dec, `batch3_flowers_art.py`):** first star bloom "a little long and ... kind of starfish like";
   redrawn with five short rounded petals, and a half-open stage so it opens at sunset and closes at sunrise in two
   steps (owner asked "is there a closing animation too?"): "Looks right".
   **Moon Nest (22 Dec, `batch3_nest_art.py`):** a geode made into a bee nest; "can you make it a little more purple"
   (lilac layers, more amethyst): "it looks better". Owner asked whether the made bees (Frost, Thunder, Ember) need a
   hive; they live in the player's Productive Bees hives like every bee, a nest is only where wild bees are found.
   Offered rare wild nests for Frost and Thunder: **"Keep them made only".**
   **Mister (22 Dec, `batch3_mister_art.py`):** a block-shaped first try; owner: "doesnt need to be shaped like an
   actual block, get a little creative". Redrawn as a model: honey-wood foot, metal pipe, a glass globe in a ring with
   the Mist Pollen inside (clear when dry), a cap, a nozzle and two spray arms that turn while it works (block entity
   renderer). Owner: "the design is cool, the colors and glass is an eye sore": metal made smooth and shaded, glass
   pale and soft; of copper or brass the owner chose **"Copper"**.
   **Swarm (22 Dec, `batch3_swarm_art.py`):** a flat drawn clump "look like ant nests stuck to a tree"; a clump covered
   in tiny bees was "ENTIRELY over crowded", the bees "stationary and just gliding along", and the clump "should be
   dumbed down to more basic bee hive textures". Now a plain wax comb clump hanging under the leaves with six real
   Productive Bees bee models (scale 0.3, species texture) drawn by a block entity renderer. Each crawler turns first,
   walks a short leg with an eased start and stop and a small bob, pauses, and sometimes flicks its wings; one bee
   takes off (crouch first), darts between a few points with hovers, then eases in and lands where it started. Owner:
   **"swarm looks right"**.
7. Rare look-alikes for Moon and Rime, if the owner wants more.
   **Answer (22 Dec):** of Moon Rabbit, Sleepyhead and Snow Queen: **"Sleepyhead"** (Moon Bee: a night-blue nightcap
   with a pom-pom, eyes closed, a small Zz now and then while it rests). Then: "jack frost should be for the frost bee,
   you can make the rime bee like the snow queen": Jack Frost moves to the made Frost Bee (a chance when one is made),
   and the wild Rime Bee gets the **Snow Queen** (ice crown, frost cape). Asked whether a Snow Queen becomes Jack Frost
   when made into a Frost Bee, as a Prometheus becomes the Phoenix: **"Yes, becomes Jack Frost"**. Both get the
   STRONGER bonus like the other look-alikes and their own odds line in the config; art previewed before building.
   **Art (22 Dec, `batch3_egg_art.py`, Jack Frost in `easter_egg_art.py`):** Sleepyhead and the Snow Queen "looks
   good"; Jack Frost's scarf "doesn't read as a scarf ... there is no distinction between its fold over", redrawn in
   layers (wrap with knit stripes, a knot on the right, two ends hanging apart, front lit and back in shadow, fringed):
   **"Looks right"**. All batch 3 art is approved.
