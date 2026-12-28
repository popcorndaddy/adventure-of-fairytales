# Mystical Bees design bible (draft for review)

> **Status (19 Dec 2026):** APPROVED 17 Dec (all decisions answered); replaces the 13 Dec rebuild design for everything after phase 2 of that design. Phase 2 here (the Meadow Bee) IN PROGRESS. The live copy is the Claude Doc; this file is a snapshot.

17 Dec 2026 · Duet Claude, for Colten's review. Live copy: https://claude.ai/artifact/Xn5mSHKxyRQJNNKfmoabNt (edit there; this file is a snapshot). Status: all design decisions are in (17 Dec), including the set enchantments and magic stats; built on Productive Bees. Next: read the Productive Bees jar on the owner's PC before any code.

## Summary

The current Mystical Bees is a good garden and gear add-on, but its 27 bees are plain Productive Bees recolours. This plan rebuilds them as our own species built on Productive Bees, so Mystical Bees feels like the perfect Productive Bees add-on: new bees with their own colours, effects, nests and jobs that live in Productive Bees hives and use its cages, centrifuge, breeding and genes.

- **What exists today (1.3.0, in pack 1.25.0):** 27 bee species that are colour swaps of Productive Bees, the Thriving crop system, the Garden Post with charms, four hybrid flower crops for Mystical Agriculture, the Stormforged armour and weapons, a custom book with a 3D hologram, Jade and JEI support.
- **Bee mod:** Productive Bees, with the Productive Bees Upgrades add-on. The directive’s “Progressive Bees” means Productive Bees (decision 1).
- **What this plan does:** keep the garden system, the book and the Stormforged look; rebuild the bees as our own species built on Productive Bees; replace the long Storm material chain with one essence per element; give every elemental set the same baseline stats and its own ability loop.
- **Status:** your decisions from 17 Dec are in. Nothing has been built, changed or deleted, and a few details still wait on a check in game or your approval (listed under the decisions).

**How to read this:** the decisions come first, because each one changes the plan. Sections 1 to 29 follow the directive’s list. The three audits are at the end as appendices. Each major feature uses the same nine labels: what it does, why, how players find it, why it’s fun, connections, what we can reuse, how it grows, balance, and how it stays simple.

Words used: MA means Mystical Agriculture. PB means Productive Bees. A hive means a Productive Bees hive (its Advanced Beehive and the like). A nest is a wild nest found in the world. Thriving is the existing crop bonus bees give.

## Your decisions (17 Dec)

You settled all twelve on 17 Dec, and the same day chose to build our bees on Productive Bees so Mystical Bees feels like the perfect add-on for it. The sections below now match.

1. **Bee mod:** Productive Bees. Every “Progressive Bees” in the directive means Productive Bees.
2. **Our own bees, built on Productive Bees:** our own species replace the 27 recolours. They are real Productive Bees bees made in our own code, a faithful add-on that should feel like part of Productive Bees. Every species shares one bee model in its own colours, and high-tier species also get unique visual effects (section 3).
3. **Required mods:** Productive Bees (because our bees are built on it) and GeckoLib. Mystical Agriculture and every other mod are optional extras.
4. **Sets at launch:** Storm, Ember, Frost and Verdant.
5. **Set strength:** every set has the same baseline stats with the approved enchantments built in. Each piece adds +125 maximum mana, +5% spell power for its school and +50 Ars Nouveau mana; a full set adds +25% school spell power and +15% resistance to that school (section 13).
6. **Durability:** every set is unbreakable.
7. **Breeding:** both. Productive Bees’ breeding and genes, plus our habitat rules for special crosses (section 8).
8. **The 27 current bees:** each converts to a new species where it fits the new design, and is retired only where none fits. No shortcuts because something is easier.
9. **Machines:** the Nectar Still at launch, plus the Garden Post and the optional Grand Apiary. The Grafting Press and the Honey Press are out; Productive Bees’ centrifuge opens combs (section 14). **(The Grand Apiary and Crowned Essence were cut, owner 27 Dec: "something like this feels pointless".)**
10. **Bumblezone portal:** the wild nests of our species, found in nature in any dimension, open it the same way vanilla hives do today. Blocks players build for our bees do not.
11. **Structures:** designed here first, built when you lift the pause.
12. **Animation:** GeckoLib with the full professional pipeline: planned frame by frame, checked between keys, previewed for your approval and held to the Book of Dragons standard.

**Still open:**

- **How our bees plug into Productive Bees:** I’ll read the installed Productive Bees jar on your PC before any code, to confirm our bees can have their own animated model and behaviour inside it (section 4).

Two smaller confirmations: sounds come only from CC0 libraries or our own recordings (no Sonniss packs, whose licence is unclear for mod jars), and the Grand Apiary and Crowned Essence capstone from 13 Dec is kept as an optional late goal. **(The Grand Apiary and Crowned Essence were cut, owner 27 Dec: "something like this feels pointless".)**

## 1. Creative identity

Mystical Bees is a magical nature expansion where the player discovers living bees, flowers and places, and turns them into gardens, materials and elemental gear.

- **The promise to the player:** every biome and dimension may hide a bee or a flower you haven’t met, and each one does something you can see.
- **The pillars, in order of weight:** bees and their hives; plants and gardens; exploration and discovery; elemental equipment; decorations; a small set of useful machines; optional links to other mods.
- **What it is not:** an ore-doubling bee farm, a genetics spreadsheet, a second Bumblezone, or a replacement for Mystical Agriculture.
- **Tone:** warm, curious and a little magical. Names are short and plain (Meadow Bee, Frost Bloom, Ember Honey), never mock-old English, as your writing standard says.

## 2. Core gameplay philosophy

The one rule is your own: discovery should be more exciting than maintenance.

- **Hives run themselves.** Once our bees have a Productive Bees hive, their flower and a suitable climate, they work on their own like any Productive Bees bee. A wrong setup only slows them down, and the reason is shown on sight.
- **Every species does something visible** in the world, not just a different comb.
- **The player learns by watching.** Hints come from the world, the journal and Jade, not from hidden numbers.
- **Few resources, each with a job.** No item exists only to craft the next item.
- **Choice over a single path.** Bees, gardens, exploration and gear can each be followed on their own, and the elemental sets can be made in any order.
- **Questbook guides, the world surprises.** Quests explain systems; rare species and combinations are left to be found.

## 3. Visual art direction

Polished Minecraft fantasy pixel art, drawn by hand with the method in `docs/art/style-guide.md`.

- **Palette by family:** each element owns a colour family (Storm violet and pale blue, Ember orange and deep red, Frost cyan and white, Verdant leaf green and gold), so a player can tell a species, flower, essence and armour set apart at a glance.
- **Shapes:** every species shares one round, friendly bee model and is told apart by its colours (decision 2). High-tier species add unique effects on top, such as a glowing layer, a light trail, drifting frost or sparks, or a shimmer on the wings, so a rare bee is recognisable at a glance. Flowers follow vanilla’s cross-model sizes so they sit well beside vanilla plants.
- **Edges and shading:** outlines are the darkest shade of the material, not black, per your art rule; 7 to 9 colours per sprite; no noise or soft gradients.
- **Glow and particles:** a glow means “magical and active”. Particles are capped and always tied to an event (a visit, a cross, an ability), never constant decoration.
- **Review:** every sprite is checked at real GUI scale on Minecraft gray beside vanilla and mod references, and previewed to you before it goes in the game.
- **Reuse:** the existing Stormforged textures (animated, with .mcmeta files) and the garden sprites are kept as the starting point and reviewed against this standard; the cultivar flower sprites likely need redrawing.

## 4. Bee species catalog

I propose 13 species at launch instead of 27, each with a home, a flower and one visible job; all names and details are proposals.

| Species | Where it’s found | Home flower | Gives | What it does in the world |
| --- | --- | --- | --- | --- |
| Meadow Bee | Plains, meadows, flower forests (common) | Any flower | Wild Honey, Wild Pollen | Tends nearby crops toward Thriving (today’s system). The starter bee. |
| Bloom Bee | Flower forests (uncommon) | Four or more kinds of flower nearby | Verdant Pollen | Spreads small flowers and grass onto bare dirt near its home; saplings nearby grow faster. |
| Glow Bee | Lush caves | Glow berries, azalea | Glow Wax | Cave vines nearby fruit faster; its wax makes magical candles and lanterns. |
| Gale Bee | Windswept hills, mountain peaks | Stormbloom | Storm Pollen | Busiest in rain; out in a thunderstorm its hive works twice as fast. |
| Thunder Bee | Born when lightning strikes near Gale Bees; wild in Aether storm nests | Stormbloom | Storm Essence | A content hive gives off a redstone pulse when lightning is near; feeds the Storm set. |
| Cinder Bee | Nether wastes, basalt deltas | Emberbell (new Nether flower) | Ember Pollen | Melts snow and ice around its home, so crops beside it keep growing through winter seasons. |
| Ember Bee | Bred from Cinder Bees near lava; rare in bastions | Emberbell | Ember Honey, Ember Essence | Feeds the Ember set; Ember Honey is a warming food. |
| Frost Bee | Snowy slopes, ice spikes, frozen peaks | Frost Bloom (new) | Frost Pollen | Slowly fills a cauldron beside its home with powder snow. |
| Rime Bee | Frost Bees kept in the Twilight Forest’s snowy lands, or the Aquamirae Ice Maze | Frost Bloom | Frost Essence | Feeds the Frost set; nearby water stays unfrozen for its flowers. |
| Moon Bee | Near amethyst geodes, active only at night | Moonpetal (new, opens at night) | Moon Pollen, Arcane Essence | Calms uneasy hives near it; amethyst buds nearby grow faster. |
| Grave Bee | Soul sand valleys, dungeons and graveyards | Wither rose or soul fire | Soul Wax | Nether wart nearby grows faster. Living bees are uneasy near it unless Moonpetal grows close by. |
| Echo Bee | Deep dark, ancient cities, the Otherside (Deeper and Darker) | Echo Bloom (new, sculk) | Echo Pollen, Void Essence | Sculk sensors near its home stay quiet. Prefers few neighbours. |
| Ancient Bee | Revived from Ancient Amber found by brushing ruins | Torchflower or pitcher plant | Ancient Nectar | Very slow, but now and then brings back lost seeds (torchflower, pitcher pod). |

A Tide Bee for coasts and Aquamirae seas is a good later addition if the Tide path from 13 Dec comes back.

**How our bees work inside Productive Bees (the base every species uses)**

- **What it does:** each species is a real Productive Bees bee made in our own code. It lives in Productive Bees hives and expansion boxes, is caught in its bee cages, makes our combs for its centrifuge, and uses its genes, breeding and hive upgrades. On top of that, each species has its own colours, its job in the world, its wild nest and, for high tiers, its own effects.
- **Why:** you asked for a faithful Productive Bees add-on. Players already know how to keep these bees, and the Productive Bees Upgrades add-on works on ours too.
- **How players find it:** each species has a wild nest in its biome or dimension (section 15). Players take bees the Productive Bees way, with a bee cage, or get them by breeding.
- **Why it’s fun:** new bees to hunt in every dimension, each doing something you can see, inside a system players already enjoy.
- **Connections:** Thriving crops, breeding, essences for gear, the journal, Jade and JEI (Productive Bees’ own JEI pages list our bees, combs and breeding).
- **What we can reuse:** Productive Bees’ hives, cages, centrifuge, genes and upgrades; our visit and Thriving code, the saved-data pattern, Jade lines and the hologram book.
- **How it grows:** Productive Bees’ genes and hive upgrades raise output; our high-tier species need harder conditions and give the elemental essences.
- **Balance:** output follows Productive Bees’ own rules and upgrades; nothing multiplies another mod’s ores.
- **How it stays simple:** no new hive, cage or processing chain. Comfort has three levels (Content, Uneasy, Unhappy), each shown with its reason on sight in Jade.
- **How it’s built (checked first on your PC):** our own bee types built on Productive Bees’ bee class, so each can have our own animated model and behaviour. If its code doesn’t allow that, the fallback is Productive Bees data bees plus our own code for effects and behaviour. I’ll read the installed Productive Bees jar before any code is written.

## 5. Species-specific behaviour

Each species has a few instincts: when it works (day, night, rain), what climate it likes, which flower it needs, and its one world effect from the table above.

- **Climate** uses three bands (cold, mild, hot) read from the biome, plus the season when Serene Seasons is installed. Bees outside their band are Uneasy, not dead.
- **Temper** decides what happens when a player breaks or disturbs the hive: gentle bees buzz, fierce ones sting (Grave and Ember lean fierce). Ordinary work never needs the player near.
- **Starting genes:** each species starts with its own values for Productive Bees’ genes (for example, Frost Bees tolerate cold weather and Ember Bees lean fierce), shown in Jade. No hidden numbers.
- **Genes:** our species use Productive Bees’ genes directly, so its gene tools work on them (section 8).

## 6. Ecological relationships

Most species are neutral to each other; a small number of pairs matter, and every pair is listed in the journal once both are discovered.

| Pair | Relationship | Effect |
| --- | --- | --- |
| Meadow and Bloom | Compatible | Crops near both reach Thriving faster. |
| Gale and Thunder | Compatible | Thunder Bees share their storm bonus with Gale neighbours. |
| Moon and any species | Compatible | Moon Bees calm uneasy hives within 6 blocks at night. |
| Ancient and any species | Compatible | A small boost to every neighbour’s comfort. |
| Echo and busy neighbours | Mildly antagonistic | Uneasy with three or more other hives within 8 blocks. |
| Ember or Cinder and Frost or Rime | Naturally hostile | Both uneasy within 8 blocks. |
| Grave and living species | Naturally hostile | Hives of living species within 8 blocks are uneasy. |

**Rare beneficial combinations** (four at launch, each found by experiment):

- **Steam garden:** Frost and Ember hives with running water between them stop being hostile and both give Mist Pollen, a rare pollen for the Verdant set.
- **Storm-fed field:** a Thunder Bee hive beside Thriving crops during a thunderstorm makes those crops grow a full stage at once.
- **Moonlit graveyard:** Grave and Moon hives together under a full moon give Ghost Comb, a rare drop for the Arcane path or decorations.
- **Silent grove:** Echo and Moon hives alone together give extra Void Essence.

## 7. Compatibility and coexistence

Hostility is a puzzle you solve once, not a chore.

- **Uneasy means slower, never fighting:** an uneasy hive works at half speed and its bees show small angry particles; nothing dies, no bees attack each other.
- **Every hostile pair has an obvious fix:** move them 8 blocks apart, plant Moonpetal within 3 blocks, or (for Frost and Ember) put running water between them.
- **No special habitats needed:** one mixed garden can hold every species at once if the player uses those fixes.
- **The reason is always shown:** Jade says, for example, “Uneasy: an Ember Bee hive is 6 blocks away”.

## 8. Breeding and genetics

Breeding uses both habitat and genes (decision 7): Productive Bees’ own breeding and genes, with our habitat rules on top for special crosses.

- **Productive Bees breeding:** two of our bees fed their breeding flower make a young bee of the species their recipe names, exactly like other Productive Bees bees, so its breeding tools and JEI pages work too.
- **Habitat rules on top:** some crosses only work in the right place or moment: lightning (Gale into Thunder), place (Frost Bees kept in the Twilight Forest become Rime Bees), time (a full moon) and neighbours (Cinder Bees near lava become Ember Bees). These use Productive Bees’ own mutation and conversion recipes where they fit, and our code where they don’t (checked in its code first).
- **Genes:** Productive Bees’ own genes (productivity, endurance, temper, behaviour and weather tolerance) pass from parents to young as usual. We add no new genes and no new gene machines.
- **How players find it:** once you’ve owned both parents, the journal shows the result as a silhouette with a one-line hint (“Meadow Bees beside Moonpetal change under a full moon”).
- **Why it’s fun:** experiments produce a visible event and fill a silhouette in the journal, and breeding better genes gives a second goal for the species you like.
- **Balance and no endless luck:** our special crosses have a fair chance each try, and the fifth try is guaranteed.
- **How it stays simple:** players use the breeding and gene tools they already know from Productive Bees; we add hints, not machines.

## 9. Mystical Agriculture integration

Bees should help Mystical Agriculture sideways (faster growth, a small bonus, new hybrid seeds), never by multiplying its essence or replacing its seeds.

- **Keep the Thriving system.** Our bees’ visits make a crop Thriving for 10 minutes: a 50% chance of an extra growth stage when it grows and a 10% chance of one extra essence at harvest. Three or more kinds of crop within 4 blocks double how quickly a crop becomes Thriving. This sits alongside Mystical Agriculture’s farmland (+50% Inferium per farmland tier) and growth accelerators rather than beating them.
- **Keep hybrid crossing.** Visits between two Thriving crops sometimes leave a hybrid seed (Honeybloom, Stormbloom, Wardlace, Crownflower). These are the best example of “new ways to use existing seeds”.
- **Retire one bee per seed.** 23 of today’s 27 bees use a Mystical Agriculture crop as their flower (the other 4 use the hybrid flowers). Under this plan no species is tied to a seed; any of our bees tends any crop.
- **Without Mystical Agriculture:** Thriving still works on vanilla and other crops (the existing `bee_tended_crops` tag), and the four hybrid flowers still exist as flowers; only their essence crops need Mystical Agriculture.
- **The installed seed catalog:** the exact Mystical Agriculture, Agradditions and Adaptations versions and seed list can’t be read from the cloud (the jars aren’t in the repo and CurseForge lookups are blocked here). I’ll read the full list from JEI or the mods folder on your PC before any balance numbers are final.
- **Balance guard:** all bonuses are chances on growth or harvest events, capped per crop, and never stack with themselves.

## 10. Botanical catalog and progression

Plants become a second collection alongside bees: wild flowers lead to garden flowers, then to hybrids, then to rare finds.

| Plant | Where | What it does |
| --- | --- | --- |
| Vanilla and modded flowers | Everywhere | Home flower for Meadow Bees; variety counts toward Bloom Bees and Thriving. |
| Moonpetal (new) | Near amethyst geodes; also from Moon Bee swarms | Opens and glows at night; calms uneasy hives within 3 blocks. |
| Frost Bloom (new) | Ice spikes, frozen peaks | Home flower for Frost and Rime Bees; gives off a faint cold mist. |
| Emberbell (new) | Nether wastes, basalt deltas | Home flower for Cinder and Ember Bees; can be planted in the Overworld beside fire or lava. |
| Echo Bloom (new) | Deep dark, the Otherside | Home flower for Echo Bees; sways when sculk sensors fire nearby. |
| Stormbloom (exists) | Hybrid from Air and Redstone crops | Home flower for Gale and Thunder Bees; sparks in storms. |
| Honeybloom (exists) | Hybrid from Inferium and any flower crop | The first hybrid most players find; a strong flower for Meadow Bees. |
| Wardlace and Crownflower (exist) | Hybrids | Wardlace feeds the Frost or defensive recipes; Crownflower stays the top hybrid for the late capstone. Their final roles depend on decision 4. |
| Lost flowers (torchflower, pitcher plant) | From Ancient Bees | Brings back vanilla’s ancient plants without needing a sniffer. |

Every new flower gets a potted version and a tall or hanging variant only if it looks good; decorative variety is welcome, near-copies are not.

## 11. Magical resources

One pollen and one essence per element, plus a handful of shared materials, replaces today’s long Storm chain.

| Resource | Comes from | Used for |
| --- | --- | --- |
| Wild Honey | Any comb | Food, Farmer’s Delight cooking, anything that accepts honey |
| Beeswax | Any comb | Candles, the Grand Apiary, decorations | **(The Grand Apiary and Crowned Essence were cut, owner 27 Dec: "something like this feels pointless".)**
| Wild Pollen | Meadow Bees | Garden Post charms, early recipes |
| Family pollens (Verdant, Storm, Ember, Frost, Moon, Echo) | Each family’s combs | Charms, hybrid crossing, rare combinations |
| Essences (Storm, Ember, Frost, Verdant, Arcane, Void) | The rare species of each family | Elemental armour, weapons and upgrades |
| Glow Wax, Soul Wax | Glow and Grave Bees | Magical lighting and decorations |
| Ember Honey | Ember Bees | A warming food |
| Ancient Amber, Ancient Nectar | Brushing ruins; Ancient Bees | Reviving Ancient Bees; the late capstone |
| Mist Pollen, Ghost Comb | Rare combinations | Verdant and Arcane set upgrades, decorations |

**Each new resource passes the directive’s test:** it has a use, no existing item does that job, and it’s needed more than once. Items that are only used to make the next item (storm, ward and royal resin, wardweave, royal seal, crown sigil, storm core, stormforged plate, nursery wax) would be folded into essences, with old items converted, once you approve.

## 12. Elemental armour and equipment

Four independent sets at launch, each with the same defence and its own ability loop, made in any order from its own family’s essence.

| Set | Playstyle | Its loop | Full-set ability | Signature weapon |
| --- | --- | --- | --- | --- |
| Storm (Stormforged) | Mobility and chain damage | Sprinting and hitting build Charge; a full charge makes the next hit chain lightning to up to 4 hostile mobs | Storm Dash: a short lightning dash with a cooldown | Stormforged Sword and Longbow (exist) |
| Ember | Aggression | Hitting burning enemies builds Heat; full Heat releases a fire burst around you | Fire and lava immunity for a few seconds after a burst | Ember Axe: a sweeping fire cleave |
| Frost | Control and defence | Hits stack Chill; three stacks freeze a mob for 1.5 seconds (bosses are only slowed) | Frost Shell: a big hit is partly absorbed, with a cooldown | Frost Glaive: long reach, applies Chill |
| Verdant | Support and sustain | Fighting outdoors or near flowers builds Bloom | A regeneration aura for you and nearby allies; crops near you grow | Verdant Sickle: harvests 3x3 crops, its hits briefly root enemies in vines |

- **Each piece alone** gives a small effect in its family’s style (for example, Storm boots add a little speed, Frost boots let you walk on powder snow).
- **Weapons work without the set.** Wearing the full set only strengthens their effect.
- **Hidden link to the bees:** wearing a full set beside a hive of the same family keeps those bees Content in any climate. The journal records it once found.
- **Arcane and Void, if added later:** Arcane would boost spell power for Iron’s Spells and mana for Ars Nouveau with a chance to refund a spell’s cost; Void would trade lower maximum health for healing on kills and a short blink. Each is only worth adding if it plays clearly differently from the four above.
- **What we can reuse:** the Stormforged textures, the lightning effects (bolt visuals, glow layer, sounds), the rule that abilities only hit hostile mobs (never players, pets, villagers or golems), and the Bulwark shield.
- **How players find each set:** the recipe appears in the journal once the player has that family’s essence. No set requires another set first.
- **How it stays simple:** one loop per set, shown by a small glow on the armour, not a new bar on the screen.

## 13. Elemental ability and stat balance specifications

Every elemental set gets the same defence numbers; only abilities differ.

| Armour | Armour points (head, chest, legs, feet) | Total armour | Total toughness | Knockback resistance | Other built-in |
| --- | --- | --- | --- | --- | --- |
| Netherite (vanilla) | 3, 8, 6, 3 | 20 | 12 | 40% | None |
| Traveloptics, the pack’s best other set (from the 13 Dec design) | 6, 11, 9, 6 | 32 | 16 | Not recorded | Not recorded |
| Stormforged today | 8, 15, 12, 9 | 44 | 24 | 100% | Protection V, Blast Protection V, +16 health, 60% magic resistance |
| Proposed baseline for every elemental set | 7, 12, 10, 7 | 36 | 20 | 40% | Enchantments and magic (lists below) |

**Built-in enchantments (approved 17 Dec, the same on every set):**

- **Every piece:** Protection V.
- **Helmet:** Respiration III and Aqua Affinity.
- **Leggings:** Swift Sneak III.
- **Boots:** Feather Falling IV and Depth Strider III.
- **Not needed:** Unbreaking and Mending, since every set is unbreakable. Players can still add other enchantments that don’t clash.
- **What this means:** Protection V on all four pieces with 36 armour blocks about 96% of most hits under vanilla’s damage rules, the same as Stormforged today. Apothic Attributes changes those rules, so the real figure is measured in game. Stormforged’s extra health, magic resistance and Blast Protection V are not part of the shared baseline unless you want them on every set.

**Magic (approved 17 Dec), for Iron’s Spells ’n Spellbooks:**

- **Every piece:** +125 maximum mana, so a full set gives +500.
- **Full set:** +25% spell power for the set’s own school. Storm: lightning, Ember: fire, Frost: ice, Verdant: nature.
- **How it compares:** Iron’s own school robes give +125 mana, +5% spell power and +10% school spell power per piece, so a full robe set gives +500 mana and +40% school spell power, with only 20 armour. With the extras below, a full set of ours gives the same mana and +45% school spell power, with 36 armour.

**Extras to fit the pack’s magic mods (all three approved 17 Dec):**

1. **School power per piece too:** +5% school spell power on each piece, so a partial set still helps and a full set reaches +45%, just above Iron’s robes, as late gear should.
2. **School resistance:** the full set also gives +15% resistance to its own school’s spells, so Storm shrugs off lightning and Ember shrugs off fire.
3. **Ars Nouveau mana:** +50 Ars Nouveau maximum mana per piece as well, since the pack runs both magic mods and Ars players would otherwise get nothing from the sets.

- **How strong:** every set moves to one shared baseline, still above anything else in the pack, and each piece keeps Protection V built in (decision 5). Under vanilla’s damage rules that blocks about 96% of most hits, the same as Stormforged today.
- **Durability:** unbreakable for every set (decision 6).
- **Weapons:** every elemental weapon shares one damage tier. Today’s Stormforged Sword deals 34 damage, which I expect is far above the pack’s other late weapons; the shared number will be set after comparing it with the pack’s best weapons (Cataclysm, Ice and Fire dragonsteel, Mystical Agriculture’s Awakened Supremium) in game.
- **Ability budget:** each full-set ability is tuned so that, across a fixed set of test fights, every set wins the fight that suits it and none is best everywhere. The test fights: a crowd of normal mobs, a single strong mob, two of the pack’s bosses, and a two-player fight.
- **Mystical Agriculture augment slots:** today’s armour has 3 augment slots because it is built on Mystical Agriculture’s armour. If Mystical Agriculture becomes optional (decision 3), augment slots appear only when it’s installed.
- **Still to check in game:** Apothic Attributes changes vanilla’s armour formula, so the numbers above must be confirmed by real damage tests before they are final.

## 14. Machines and automation

Productive Bees already has the hives, cages and centrifuge, so we add only what it lacks: one new machine, the existing Garden Post and one optional late build; no power system.

| Block | Status | What it does | Why it belongs here |
| --- | --- | --- | --- |
| Nectar Still | New (from 13 Dec, kept 17 Dec) | Brews honey and an essence into tonics. Crop tonics splash onto crops and make them Thriving at once; player tonics give a short buff in the essence’s style (for example, Frost: fire resistance, Verdant: regeneration). Hoppers and pipes can feed and empty it. | Gives honey and essence a use beyond crafting, and it bubbles and glows in the tonic’s colour while it works. |
| Garden Post | Exists, keep | Holds one charm and applies it to crops in a 7x7 area; charms never wear out. | Already the “area effect” tool for gardens, which is what the 13 Dec Pollen Mister was meant to do. |
| Grand Apiary | Optional late build | A multiblock hive that holds more bees than a Productive Bees hive and takes its hive upgrades, shown with the book’s 3D hologram, giving Crowned Essence for the capstone recipes. | Gives late players a building goal; uses the hologram you liked. | **(The Grand Apiary and Crowned Essence were cut, owner 27 Dec: "something like this feels pointless".)**
| Honey Press | Dropped (17 Dec) | Was planned to open combs into honey, wax and pollen by hand or with Create. | Productive Bees’ centrifuge already opens combs, so players use the machine they know. |

- **Removed:** the Grafting Press (your choice, 17 Dec). Hybrids already come from cross-pollination and Productive Bees breeding. A Dew Sprinkler only makes sense if testing shows watering is a real chore; in vanilla, one water block keeps a 9x9 farm wet, so I’d hold it back.
- **Basic bee keeping never needs a new machine.** Combs can be used in recipes as they are, or opened in Productive Bees’ centrifuge when the player wants the parts.
- **Feedback:** the Nectar Still bubbles and glows in its tonic’s colour while working, makes a soft simmering sound, and goes still and dark when idle, following the animation directive.
- **Multiplayer:** the server decides progress; clients only animate from the synced state.

## 15. Exploration and discoveries

The journal works like Outer Wilds’ ship log: species and plants you’ve only heard about show as silhouettes with a clue, and fill in when you find them.

- **Wild nests:** every species that isn’t only bred has a wild nest in its biome or dimension, placed at random in the world; taking bees with a Productive Bees bee cage leaves the nest to refill. Our wild nests count as bee hives for the Bumblezone, so an ender pearl thrown at one opens its portal in any dimension (decision 10).
- **Wild swarms:** now and then a swarm of a nearby species hangs from a tree; catching it with a bee cage gives a few free bees and a small surprise on a walk.
- **Clues in the world:** murals in ruins, journal pages in chests and wandering traders’ rumours add silhouettes to the journal (“A bee that hums only at night, near purple crystal”).
- **Ancient Amber:** found by brushing suspicious sand and gravel (vanilla trail ruins and desert temples, plus Better Archeology’s sites). It revives the Ancient Bee.
- **Weather and time events:** lightning, full moons and seasons trigger mutations and blooms the player can watch happen.
- **What the quests show:** the first nest, the first hive of our bees, the Nectar Still and the journal. Rare species and combinations are left to be found.

## 16. Dimensional integration

Only dimensions that suit bees or plants get content; the End and The Hollow get none at launch.

| Dimension (installed) | Proposed content |
| --- | --- |
| Overworld (vanilla plus Biomes O’ Plenty, Oh The Biomes We’ve Gone, Alex’s Caves, Aquamirae) | Most common species and flowers; Moon Bees near geodes; Rime Bees in the Aquamirae Ice Maze |
| The Nether | Cinder and Ember Bees, Grave Bees in soul sand valleys, Emberbell |
| Twilight Forest | Frost Bees kept in its snowy lands become Rime Bees; Ancient Amber in its ruins |
| The Aether (plus Deep Aether and Aether Redux) | Wild Thunder Bee nests in storm clouds, as approved on 13 Dec |
| The Otherside (Deeper and Darker) | Echo Bees and Echo Bloom |
| The Bumblezone | No rival bees. Our flowers join its flower tags so its bees like them, and its honey counts as honey for our recipes. Our wild nests open its portal like the hives that open it today (decision 10). |
| The End | Nothing at launch; a possible home for Void content later |
| The Hollow | Nothing (on hold by your rule) |

Alex’s Caves biomes and Ice and Fire dragon roosts are worth a look later, but I found no species idea there that clearly belongs.

## 17. Structures and world generation

Structures are paused by your standing rule, so these are designs to build later, not now.

- **Ancient Apiary:** a small ruin half-buried in a meadow, with brushable amber, empty hive niches and a mural that hints at one mutation.
- **Overgrown Greenhouse:** a collapsed botanical experiment with rare seeds and a gardener’s notes.
- **Frozen Hive:** a small ice cave with Frost Bloom and a Frost Bee nest.
- **Cinder Hive:** a basalt hollow in the Nether with Emberbell.
- **Loot in existing structures:** journal pages and Ancient Amber added to the loot of YUNG’s, When Dungeons Arise and Dungeons and Taverns chests, so players find hints in places they already explore.
- **World generation now (no structures needed):** wild nests and new flowers placed with Forge biome modifiers, each with a rarity setting in the config.

## 18. Decorative content

About 20 decorative blocks that only this mod can offer, since the pack already has Chipped, Macaw’s, Supplementaries and Fantasy Furniture.

- **Beeswax blocks:** smooth wax, carved wax and honeycomb-pattern tiles.
- **Magical lighting:** Glow Wax candles (light without fire), Moonpetal lanterns, Soul Wax candles.
- **Garden pieces:** trellis with climbing flowers, a garden arch, raised planters, greenhouse panels with wooden frames.
- **Bee jars:** a jar holding a small animated bee of any species you’ve found, as a trophy and a record of your collection.
- **Nest looks:** each species’ wild nest has its own look in its family’s colours, so a player can tell what lives inside from a distance.

Each set is drawn as one family so it reads as a whole, and nothing is added only to raise the block count.

## 19. Creature and machine animations

Every species uses one shared bee model in its own colours, as you asked, with hand-planned animations under your animation directive; high-tier species add their own effects on top. Today’s bees have no animations of their own.

- **Shared bee beats:** idle hover, flight, take-off and landing, pollinating (dip into the flower, shake off pollen), returning home, alarm, sting, content idle, uneasy idle, and death (spiral down and settle). Each is planned beat by beat with anticipation, action, follow-through and recovery, sampled between keys, previewed and approved.
- **A personality per species:** Meadow Bees are busy and fussy groomers, Gale Bees dart, Frost Bees drift slowly, Ember Bees jitter with heat, Moon Bees glide gracefully, Grave Bees stutter, Echo Bees hang still then glide silently, Ancient Bees are heavy and slow.
- **Keyframes plus light procedural motion:** keyframes carry the character beats; banking into turns, a body bob out of step with the wings, and small per-bee offsets are layered on top so a group never moves in sync.
- **Library:** GeckoLib 4.8.5, the same as our Buddies creatures (decision 12), with the full pipeline: each animation planned frame by frame, checked between keys, rendered as previews for your approval, and held to the Book of Dragons standard. Using our own animated model inside Productive Bees is checked in its code first (section 4).
- **Cost control:** half-rate animation and no procedural layer beyond 24 blocks, and culling when hidden.
- **Machines:** the Nectar Still’s liquid swirls and bubbles in its tonic’s colour, and the lid lifts with a puff of steam when a tonic is done.
- **Plants:** Moonpetal opens at dusk and closes at dawn, Echo Bloom sways when sculk fires nearby, Stormbloom sparks in storms.
- **Equipment:** each set’s ability has its own look: Storm keeps the existing lightning bolts and glow, Ember a flame burst, Frost forming ice crystals, Verdant drifting petals and leaves.

## 20. Sound design

The current mod ships no sound files of its own, so every sound here is new.

- **Sounds:** our bees use Productive Bees’ normal bee sounds as a base, so they fit in, with species voices on top. Only the nearest few bees get their own wing sound.
- **Species voices:** 2 to 4 short variants each (a Meadow chirp, a Gale whoosh, a Frost chime, an Ember crackle, a soft Moon hum, a Grave rattle).
- **Events:** a gentle chime for a new journal entry, a swarm buzz, an uneasy angry buzz, the Nectar Still bubbling, set abilities (thunder crack, fire roar, ice crack, rustling leaves).
- **Rules:** CC0 libraries (Kenney, CC0-filtered Freesound) or our own recordings only; every sound has a subtitle; positional sounds are mono; each plays with about 8% pitch and volume variation; loops fade in and out.

## 21. Storytelling and lore

A light story told by places and short notes: long ago, keepers grew magical gardens and bred elemental bees, and their gardens are now ruins waiting to be found.

- **Where it lives:** murals in ruins, short journal pages (two or three plain sentences each) and the names of places.
- **What it does for play:** every page carries a useful clue (a mutation hint, a flower’s location), so reading is rewarded but never required.
- **Writing:** plain, clear English as your writing standard says, even though the setting is old.

## 22. Optional mod integrations

Productive Bees and GeckoLib are required. Every other link below is optional and switches off cleanly when that mod is missing; all of these mods are confirmed in the pack’s mod list.

| Mod | Link | Without it |
| --- | --- | --- |
| Productive Bees and its Upgrades add-on | Our bees are built on it and use its hives, cages, centrifuge, genes and breeding; the Upgrades add-on works on our bees | Required |
| GeckoLib | Bee, machine and effect models and animations | Required |
| Mystical Agriculture, Agradditions, Adaptations | Thriving on essence crops, the four hybrid crops, essence charms, armour augment slots | Thriving works on other crops; hybrids exist as flowers |
| The Bumblezone | Our flowers join its flower tags; its honey counts as honey; our wild nests open its portal like vanilla hives | Nothing missing |
| Create | Mechanical Press and Mixer process combs; Create harvesters work on Thriving crops | Productive Bees’ centrifuge does it all |
| Ars Nouveau | Our flowers count toward Whirlisprig variety; Arcane Essence used in Arcane recipes alongside Source; +50 Ars Nouveau mana per armour piece (section 13) | Arcane recipes use Moon Pollen |
| Iron’s Spells ’n Spellbooks | Each piece adds +125 maximum mana and +5% school spell power; a full set adds +25% school spell power and +15% resistance to that school (Storm: lightning, Ember: fire, Frost: ice, Verdant: nature) | Sets keep their own abilities |
| Tinkers’ Construct | Essences as tool modifiers (for example, Storm Essence adds a chance of chain lightning) | Not used |
| Serene Seasons | Seasons feed the climate check; winter slows our bees but never stops them; seasonal blooms | Climate from the biome only |
| Farmer’s Delight | Honey dishes, Ember Honey foods | Plain honey foods |
| Hexerei | Our waxes and flowers in its candles and herb jars | Not used |
| Twilight Forest, Aether, Deeper and Darker, Aquamirae | Dimensional species, nests and finds (section 16) | Those species come from breeding instead |
| Jade, JEI, Patchouli, FTB Quests | Comfort and reasons on sight; every recipe in JEI, beside Productive Bees’ own bee pages; the journal; a guide chapter | The journal still works |

**How it’s built:** recipes and world generation use `mod_loaded` conditions, and each integration’s code lives in its own package that only loads when that mod is present, the same pattern today’s `compat` package already uses. Apotheosis affixes on our gear and exact Iron’s school attribute names still need checking in the installed versions.

## 23. Player progression

Four paths (bees, gardens, exploration, gear) that share materials but don’t lock each other.

| Stage | What the player does | What opens up |
| --- | --- | --- |
| First steps | Finds a wild nest of our bees, catches some in a Productive Bees bee cage, houses them in a hive, opens the journal | Meadow Bees, Wild Honey, Beeswax |
| Gardener | Plants a varied garden, sees Thriving, places a Garden Post | Charms, the first hybrid seed, Bloom Bees |
| Explorer | Travels to cold, hot and dark places; sees a first mutation | Frost, Cinder, Gale, Moon and Echo species; the Nectar Still |
| Specialist | Breeds or finds a family’s rare species | That family’s essence and its elemental set, in any order |
| Master (optional) | Revives the Ancient Bee, builds the Grand Apiary, collects every species | Crowned Essence capstone, trophies, rare combinations | **(The Grand Apiary and Crowned Essence were cut, owner 27 Dec: "something like this feels pointless".)**

- **Player choice:** a builder can stop at gardens and decorations; a fighter can head for one set early by travelling to that family’s home; nobody needs every set.
- **Questbook role:** quests mark the first step of each stage and explain the systems; they never list hidden species or combinations.

## 24. Technical architecture

Target: Minecraft 1.20.1 on Forge 47.4.28 (the version in the pack’s manifest), built with the repo’s own build script, with species defined as data so the pack can tune them without code.

- **Modules:** `core` (registry, config), `species` (our bee types on Productive Bees’ bee class, each loaded from a JSON file: climate, flower, products, starting genes, relationships, look), `ecology` (comfort and relationship rules), `breeding` (our habitat rules on top of Productive Bees’ breeding), `nests` (wild nests and their Bumblezone hive tag), `garden` (today’s Thriving, crossing and Garden Post code), `worldgen` (biome modifiers and features), `equipment` (one package per set), `machines` (Nectar Still, Grand Apiary), `client` (models, animation, sound, particles), `compat` (one package per optional mod), `books` (today’s book and hologram).
- **Built on Productive Bees:** we compile against the installed Productive Bees jar and use its hives, cages, centrifuge, genes and breeding as they are. Its exact version and code are read on your PC first.
- **Species as data:** adding or tuning a species means editing one JSON file plus its art; the Java code reads it.
- **Saved data:** our bees save inside Productive Bees hives like its own bees; garden data keeps today’s pruned per-level store.
- **Old worlds:** today’s missing-item remapping converts each current bee to its new species where one fits and retires the rest, so nothing silently vanishes.
- **Build and checks:** `tools/build_mod.sh` builds without Gradle, and the automatic checks drafted on the shared-setup branch run before anything is shared. The build tools live on your PC and the bench, not in this cloud container.

## 25. Multiplayer requirements

The server decides everything; clients only show it.

- Bee work, breeding rolls, comfort and machine progress are calculated on the server; clients only animate from the synced state.
- Abilities only hit hostile mobs (today’s rule), so sets can’t hurt teammates; Verdant’s aura heals every nearby player.
- The journal is per player: each player discovers species for themselves, while hives are shared world objects anyone can tend.
- To test: two players at one hive, a server restart mid-breeding, a chunk unloaded and reloaded, and a player joining after a mutation happened.

## 26. Performance strategy

Our bees fly in the world like other Productive Bees bees, so the plan keeps the extra work we add small, and measures it.

- **Today’s main risks (from the audit):** every bee in the world (vanilla, Productive Bees and Bumblezone bees too) gets our crop-visit goal added through reflection when it spawns; each attempt scans about 1,000 blocks around the bee (a 6-block radius); a separate cube scan counts crop variety on each visit; and the shimmer particles always pick the same \~660 plots on huge farms.
- **The fix:** only our own bees get our crop-visit work; vanilla, Productive Bees and Bumblezone bees are left alone. Each hive keeps a list of crops in its range, updated when blocks are placed or broken plus a slow staggered recheck, so a visit never scans 1,000 blocks.
- **Productive Bees’ own tools:** its hive upgrades that keep bees inside the hive let big farms run with fewer bees in the air. Which ones the installed version has is checked on your PC.
- **Effects:** high-tier effects and particles are capped per player and switch off beyond 24 blocks.
- **Low-end PCs:** animation drops to half rate and loses its procedural layer beyond 24 blocks; the pack’s Entity Culling and ModernFix still apply.
- **Measure, don’t guess:** a test world with 50 hives of our bees and 2,000 crops, profiled with spark (already in the pack), before and after.

## 27. Testing and quality assurance

Nothing is called done because it compiles; every phase ends with real in-game tests on your PC or the bench server, and I’ll ask before any test that needs your PC.

- **Automated:** the existing `/mysticalbees selftest` command grows with each system (recipes load, species data valid, comfort rules, breeding odds), and the repo’s automatic checks run before sharing.
- **Scenarios:** our bees in Productive Bees hives across restarts and chunk reloads; breeding, mutations and the guaranteed fifth try; hostility and calming; Thriving output against plain Mystical Agriculture farmland; set damage tests (section 13) against bosses, crowds and in two-player; minimum tests with only Forge, Productive Bees, GeckoLib and Mystical Bees installed.
- **Visual review:** every texture, model and animation is previewed to you before it goes in the game, following the art and animation directives.
- **Known issues to carry forward:** today’s phases 1 and 2 shipped untested in game; the garden growth scenario was never run; the `/mysticalbees tend` operator command is still included; and Thriving essence may roll twice on Inferium crops.

## 28. Development phases

Eight phases, each built, tested in game and shown to you before the next one starts; phase 2 is a single species done completely, to prove the quality bar.

1. **Approve this bible.** You answer the decisions and mark anything to change. Nothing is built before this.
2. **Vertical slice:** reading Productive Bees’ code on your PC, then the species data format, the journal and the Meadow Bee complete as a Productive Bees bee with model, animations, sounds, wild nest and Thriving. Tested on your PC.
3. **Ecosystem:** the remaining common species, comfort and relationships, swarms and breeding, mutations from the world.
4. **Botany:** new flowers, wild nests in world generation, the hybrid crops updated, decorations started.
5. **Equipment:** the shared baseline numbers, Stormforged moved onto it with its loop, then a second set; damage tests against the pack’s bosses.
6. **Exploration and dimensions:** rare species, Ancient Amber, dimensional content, and the structures once you lift the pause.
7. **The rest:** the remaining sets, the Nectar Still, the Grand Apiary, integrations, the questbook chapter. **(The Grand Apiary and Crowned Essence were cut, owner 27 Dec: "something like this feels pointless".)**
8. **Migration and release preparation:** old content converted and retired with your approval, final tests, a handoff to the main Claude to prepare the release.

## 29. Keep, improve, rebuild, retire, investigate

These are recommendations only; nothing is deleted or changed until you approve the plan, and retired items get a remap so old worlds don’t lose them.

| Existing content | Call | Why |
| --- | --- | --- |
| Thriving crops and its Jade lines | Improve | The best part of the mod; it moves to Apiary-driven visits for speed |
| Hybrid crossing and the four hybrid crops | Keep | A real reason to plant varied gardens; roles reviewed after decision 4 |
| Garden Post and its charms | Keep | Already the area tool the design needs |
| Six Mystical Agriculture essence charms | Improve | Keep, but only when Mystical Agriculture is installed |
| Book screen, 3D hologram, font | Keep | Polished and liked; the journal is built on it |
| Field Guide content | Rebuild | Becomes the discovery journal with silhouettes and clues |
| Jade and JEI plugins | Keep | Extended to our species and hives |
| Self-test command | Keep | Grows into the regression test |
| Missing-item remapping | Keep | Needed for every retirement |
| Mystical Agriculture crop plugin and crop mixins | Improve | Kept inside an optional compat package |
| 27 Productive Bees recolour bees and their 108 data files | Retire | Each converts to the closest new species where it fits (decision 8); the rest retire |
| 14 “matches” files linking crops to Productive Bees bees | Retire | Only serve the one-bee-per-seed design |
| Crop-visit goal added to every bee in the world | Rebuild | Costly and touches other mods’ bees; only our own bees get it, using a crop list kept per hive |
| Stormforged look, lightning effects and Bulwark shield | Improve | Loved and well made; abilities become a loop |
| Stormforged numbers (44 armour, built-in Protection V, 34 sword damage) | Rebuild | Moves to the shared baseline with built-in enchantments (decision 5) |
| Storm material chain (three resins, wardweave, royal seal, crown sigil, storm core, plate, nursery wax) | Retire | Single-use steps; folded into essences |
| Bloom, Charged, Warding and Sovereign Pollen | Improve | Become the family pollens |
| Nine Stormforged plating templates | Investigate | Built on Mystical Agriculture’s Awakened Supremium; depends on decision 3 |
| Stormcharged Arrow and Storm Charge | Investigate | May fold into the Storm loop |
| Thrive glint particle | Improve | Fix the same-plots shimmer on big farms |
| Quest chapter 44, Storm and Pollen | Rebuild | Rewritten for the new systems |
| `/mysticalbees tend` operator command | Retire | A developer tool that shouldn’t ship |
| Mystical Agriculture as a required mod | Investigate | Decision 3 |
| Bumblezone portal opening from our hives | Investigate | Decision 10: our wild nests open it; check the tag in game |
| A Java API in Productive Bees | Investigate | Now the first step, since our bees are built on it; read the installed jar on your PC |

## Appendix A: audit of the current mod

Mystical Bees 1.3.0 as released in pack 1.25.0, read from `mysticalbees-mod/` on the repo’s current branch; nothing was changed.

| Area | What’s there |
| --- | --- |
| Dependencies | Forge 47 or newer, Minecraft 1.20.1, Mystical Agriculture required, Productive Bees listed as optional but needed for all bee content, GeckoLib not used yet. Licence: All Rights Reserved. |
| Code | 57 Java files, 6,506 lines. Largest: the book screen (1,092 lines) and the self-test command (865). Packages: registry and config, `garden`, `storm`, `client`, `compat` (JEI, Jade, Mystical Agriculture plugin), `books`, `net`. Two mixins on Mystical Agriculture crop blocks. |
| Blocks | Garden Post (with block entity and renderer); four hybrid flowers; four hybrid crops registered as Mystical Agriculture crops (tiers 2, 4, 4 and 5). |
| Items | Honeycomb Wreath, Bloom Bundle, six essence charms, four pollens, nursery wax, three resins, Stormforged plate, wardweave, royal seal, crown sigil, storm core, nine plating templates, nine Stormforged pieces (helmet, chestplate, leggings, boots, sword, longbow, axe, shovel, Bulwark shield), Storm Charge, Stormcharged Arrow, the Field Guide. |
| Entities and bees | No entities of its own. 27 bees defined as Productive Bees data (colours, flower, size); 23 use a Mystical Agriculture crop as their flower. |
| Recipes and data | 29 crafting, 9 smithing, 3 Mystical Agriculture infusion, 27 each of bee breeding, bee produce and centrifuge, 14 crop-to-bee “matches”, 5 loot tables, tags. |
| Machines | None; the Garden Post is the only functional block. |
| Textures | 5 block, about 55 item (Stormforged pieces animated), armour layers, book GUI, a hand-drawn font sheet, one particle. No bee textures of its own. |
| Models and animation | JSON block and item models only. No creature models or animations. Animated effects: Stormforged glow layer, lightning bolts, charm sway on the Garden Post. |
| Sounds | No sound files; uses vanilla sounds. |
| Systems worth reusing | Thriving and crossing, Garden Post and charms, book screen and hologram, Jade and JEI plugins, self-test, missing-item remapping, Stormforged effects. |
| Problems found | Crop-visit goal added to every bee in the world by reflection; per-attempt block scans; shimmer always on the same \~660 plots on big farms; `/mysticalbees tend` ships; Thriving essence may roll twice on Inferium; phases 1 and 2 never tested in game; Mystical Agriculture hard-required. |

## Appendix B: audit of the pack

Adventures of Fairytale 1.25.0 runs Minecraft 1.20.1 on Forge 47.4.28 with 342 mods, read from the repo’s manifest, mod list and config overrides.

- **Exact versions:** the manifest stores CurseForge file numbers, not version names, and CurseForge lookups are blocked from this cloud container. Confirmed from jar names in the repo: Create 6.0.8, Tinkers’ Construct 3.12.1.231, Farmer’s Delight 1.3.4, Hexerei 0.4.2.3, Ecologics 2.2.7, Alex’s Caves 2.0.2, Better Archeology 1.2.1, Ars Nouveau 4.12.7, Book of Dragons 1.4.2, GeckoLib 4.8.5. Not yet confirmed: Productive Bees, Mystical Agriculture and its add-ons, Bumblezone, Iron’s Spells, Serene Seasons, Apothic Attributes. A file listing of your mods folder would settle these in one step.
- **Bee and farming mods installed:** Productive Bees, Productive Bees Upgrades, Bee Fix, The Bumblezone, Mystical Agriculture, Mystical Agradditions, Mystical Adaptations, Serene Seasons, Farmer’s Delight and many Delight add-ons, Hexerei, Ars Nouveau. No mod called Progressive Bees; the closest name is Majrusz’s Progressive Difficulty, which is unrelated.
- **Dimensions installed:** Overworld, Nether, End, Twilight Forest, The Aether (with Deep Aether and Aether Redux), The Bumblezone, the Otherside (Deeper and Darker), and The Hollow (ours, on hold). Overworld biome mods: Biomes O’ Plenty, Oh The Biomes We’ve Gone, Alex’s Caves, Aquamirae, Ice and Fire.
- **Structures installed:** YUNG’s series, When Dungeons Arise, Dungeons and Taverns, Structory, Towns and Towers, Moog’s structures, Integrated Dungeons, Cataclysm and Twilight Forest structures.
- **Equipment and combat:** Apotheosis with Apothic Attributes, AttributeFix, Relics, Artifacts, Epic Knights, Spartan Weaponry, Immersive Armors, Traveloptics, Ice and Fire, Cataclysm, Iron’s Spells with its add-ons, Ars Nouveau.
- **Settings that matter:** Bumblezone lets any hive open its portal (`onlyOverworldHivesTeleports = false`, entrance teleport on). The pack ships configs for Productive Bees, Productive Bees Upgrades, Mystical Agriculture and add-ons, Serene Seasons, Ars Nouveau and Iron’s Spells.
- **Conflicts to watch:** today’s crop-visit goal also changes Bumblezone and Productive Bees bees; Bee Fix already changes vanilla bee behaviour; Bumblezone’s portal would treat our Apiaries as hives unless excluded.
- **Performance limits:** the pack’s own performance audit (`PERFORMANCE.md`) targets low-end PCs with Embeddium, ModernFix, Entity Culling, FerriteCore and others, and lists spark for profiling. Large entity counts are the main risk a bee mod adds.

## Appendix C: outside research

Seventeen references were studied for what to borrow and what to avoid; the full write-up is saved in the repo beside this bible.

| Reference | Lesson for Mystical Bees |
| --- | --- |
| [Productive Bees](https://productive-bees.readthedocs.io/en/latest/) | Bees as data are easy to add but can’t have their own behaviour; its genes are grindy (squashing, low purify chances); it added simulated hives to cut lag. |
| [Forestry and Gendustry](https://forestrydocs.readthedocs.io/en/latest/glossary/) | Deep genetics delight a few players and lose most; climate and flower needs are the parts worth keeping. |
| [Resourceful Bees](https://github.com/Team-Resourceful/ResourcefulBees/wiki/Create-New-Bee) and similar | “One bee per ore” turns bees into identical item printers. |
| [The Bumblezone](https://www.curseforge.com/minecraft/mc-mods/the-bumblezone-forge) | Respect its portal and tags; don’t build a rival bee dimension. |
| [Vanilla bees](https://minecraft.fandom.com/wiki/Bee) | Small colonies, short roaming, crop growth on return: simple rules players already know. |
| [Real bee ecology](<https://en.wikipedia.org/wiki/Swarming_(honey_bee)>) | Swarming and comfort make good visible, harmless events. |
| [Mystical Agriculture](https://blakesmods.com/wiki/mysticalagriculture/guides/getting-started) | Never multiply its essence; add sideways value. |
| [Ars Nouveau](https://www.minecraft-guides.com/mod/ars-nouveau/wiki/whirlisprig/) | The Whirlisprig rewards plant variety, the model for colonies that run themselves; its Sourcelink pays for natural crop growth. |
| [Iron’s Spells](https://iron.wiki/schools/) | School spell power is the natural link for elemental sets. |
| [Hexerei](https://craftdownunder.co/guides/mods/hexerei) | Wax and herbs already have a home in its candles and jars. |
| [Serene Seasons](https://www.minecraft-guides.com/mod/serene-seasons/) | Seasons should add rhythm, never starvation. |
| Farmer’s Delight, Pam’s, Agricraft | Food uses for honey; Agricraft shows how stat breeding turns into a chore. |
| [Terraria set bonuses](https://terraria.wiki.gg/wiki/Set_Bonus) and [Hollow Knight charms](https://hollowknight.wiki/w/Charm_Synergies?oldid=129444) | Equal defence can still feel very different; hidden synergies are rewards. |
| [Outer Wilds](https://rigdern.github.io/a/learning-about-learning/learning-design-insights-from-outer-wilds/) and [Twilight Forest](https://www.minecraft-guides.com/mod/the-twilight-forest/) | Progress as knowledge: a journal of rumours and clues; readable, boss-led progression. |
| [Book of Dragons](https://www.curseforge.com/minecraft/mc-mods/book-of-dragons), [Mowzie’s Mobs](https://www.curseforge.com/minecraft/mc-mods/mowzies-mobs), [GeckoLib 4](https://github.com/bernie-g/geckolib/wiki/Geckolib-4-Changes) | Keyframed character beats with procedural motion on top; throttle animation at distance. Book of Dragons uses AzureLib. |
| [Sound docs](https://docs.neoforged.net/docs/1.20.6/resources/client/sounds), [Kenney](https://kenney.nl/support), [Sonniss licence notes](https://licenseorg.com/guide/music-audio/sonniss) | Subtitles, mono for positional sound, capped loops; CC0 is safe, Sonniss is unclear for mod jars. |
| [Lithium bee lag report](https://github.com/CaffeineMC/lithium-fabric/issues/136) | 181 bees took one server from 30 to 2 ticks per second through pathfinding; simulate colonies instead. |

**Facts still to check in game:** Productive Bees’ exact version and whether it has a Java API; whether our wild nests open the Bumblezone portal once tagged; vanilla 1.20.1 bee values; whether growth triggered by our code pays Ars Source; Iron’s school attribute names; Serene Seasons’ API names; Mystical Agriculture’s 1.20.1 farmland numbers; Ice and Fire dragonsteel stats; Book of Dragons’ library in the pack’s version.
