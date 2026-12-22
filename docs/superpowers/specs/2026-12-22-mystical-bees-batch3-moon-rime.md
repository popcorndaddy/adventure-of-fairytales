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

## Proposal: rare combinations (bible section 6)

- **Steam garden:** Frost and Ember hives with running water between them stop being hostile and both give Mist Pollen.
- **Storm-fed field:** a Thunder hive beside Thriving crops in a thunderstorm makes them grow a full stage at once.
- **Moonlit graveyard:** Grave and Moon hives together under a full moon give Ghost Comb.
- **Silent grove:** Echo and Moon hives alone together give extra Echo Shards (the bible's Void Essence was never made
  in batch 2; the Echo Bee gives Echo Shards).

## Proposal: swarms (bible section 15)

Now and then, near a player, a swarm of a species whose nest is in that biome hangs from a tree's leaves. An empty
Productive Bees bee cage used on it takes one bee; it holds three, then flies off. It leaves on its own after a few
minutes if left alone.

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
3. Rare combinations and their two new items (Mist Pollen, Ghost Comb).
4. Swarms.
5. Comfort's third level, "Unhappy": the bible names it but never says what it does. Leave it out (Content, Eased,
   Uneasy only)?
6. Looks: bees, combs, items, the Moonpetal, the Moon Nest, swarms; previewed before anything goes in.
7. Rare look-alikes for Moon and Rime, if the owner wants more.
