# Mystical Bees design bible (draft for review)

17 Dec 2026 · Duet Claude, for Colten's review. Live copy: https://claude.ai/artifact/Xn5mSHKxyRQJNNKfmoabNt (edit there; this file is a snapshot). Status: proposal, not approved.

## Summary

The current Mystical Bees is a good garden and gear add-on built on top of two other mods, but its 27 bees are recolours of Productive Bees and cannot become the living ecosystem the new directive asks for without our own bee system.

- **What exists today (1.3.0, in pack 1.25.0):** 27 bee species that are colour swaps of Productive Bees, the Thriving crop system, the Garden Post with charms, four hybrid flower crops for Mystical Agriculture, the Stormforged armour and weapons, a custom book with a 3D hologram, Jade and JEI support.
- **The bee mod in the pack is Productive Bees** (plus the Productive Bees Upgrades add-on). There is no mod called Progressive Bees in the pack. I read the directive’s “Progressive Bees” as Productive Bees throughout; decision 1 asks you to confirm.
- **What I propose:** keep the garden system, the book and the Stormforged look; rebuild the bees as our own species that live in simulated colonies (fast, no chores); replace the long Storm material chain with one essence per element; give every elemental set the same defence numbers and its own ability loop.
- **Nothing has been built, changed or deleted.** Everything below is a proposal until you approve it.

**How to read this:** the decisions come first, because each one changes the plan. Sections 1 to 29 follow the directive’s list. The three audits are at the end as appendices. Each major feature uses the same nine labels: what it does, why, how players find it, why it’s fun, connections, what we can reuse, how it grows, balance, and how it stays simple.

**Words used:** MA means Mystical Agriculture. PB means Productive Bees. A colony is a group of bees living in one Apiary block. Thriving is the existing crop bonus bees give.

## Decisions only you can make

Twelve choices shape everything else, and several of them change an earlier approved design. My suggestion is marked on each, but none of them is decided until you say so.

1. **Which bee mod the directive means.** The pack has Productive Bees, not Progressive Bees. I suggest reading every “Progressive Bees” line as Productive Bees.
2. **Our own bees, or Productive Bees recolours.** Today every bee is a Productive Bees data file that only changes colours; it can’t have its own model, animation, sound or behaviour. I suggest our own bee species and colony system, with Productive Bees as an optional extra (its centrifuge can still open our combs). This is the biggest change in the plan.
3. **Required mods.** The directive says Mystical Bees must work alone, but today Mystical Agriculture is required and Productive Bees is needed in practice. I suggest only GeckoLib stays required; Mystical Agriculture, Productive Bees and every other mod become optional extras. The four hybrid flower crops would then need a version that works without Mystical Agriculture.
4. **Which elemental sets.** The 13 Dec design approved Storm, Ember, Tide and Bastion. The new directive suggests Storm, Inferno, Frost, Verdant, Arcane and Void. I suggest four at launch: Storm, Ember, Frost and Verdant, with Arcane and Void considered later only if each earns a clearly different playstyle.
5. **How strong every set is.** You asked on 13 Dec for “the BEST gear in the game, but also the hardest to get, you shouldnt feel unkillable”. The new directive asks for equal defence across sets. Today’s Stormforged (44 armour, 24 toughness, Protection V and Blast Protection V built in, 60% magic resistance, +16 health) would block about 96% of most hits under vanilla’s damage rules, which is close to unkillable (Apothic Attributes changes those rules, so the exact figure needs a check in game). I suggest one shared baseline for every set, a step above the pack’s best other armour (Traveloptics, 32 armour and 16 toughness): about 36 armour, 20 toughness and 40% knockback resistance, with no built-in protection, health or magic resistance. Section 13 has the numbers.
6. **Durability.** Stormforged is unbreakable today. I suggest every elemental set stays unbreakable, so all sets match and there’s no repair chore.
7. **Breeding.** The 13 Dec design said “a bee genetics screen” was not wanted because Productive Bees has genes; research found its genes are grindy (squashing bees, low purify chances). I suggest simple habitat breeding: two compatible colonies plus the right flower or condition, a visible hint in the journal, and a guaranteed result after a few tries.
8. **What happens to the 27 current bees in existing worlds.** I suggest converting each to its closest new species where one exists and retiring the rest after one warning release, with your approval before anything is removed.
9. **Machines.** 13 Dec approved the Pollen Mister, Nectar Still and Grafting Press. I suggest starting with one machine (the Honey Press) plus the existing Garden Post, and adding a Dew Sprinkler only if testing shows watering is a chore worth removing.
10. **Bumblezone portal.** Bumblezone opens its dimension when an ender pearl hits any bee hive, modded ones included. I suggest our Apiaries do not open it, so the portal stays Bumblezone’s own wild-hive moment.
11. **Structures.** Structures are paused by your standing rule. I suggest designing the Ancient Apiary and the other discoveries now, and building them only when you lift the pause.
12. **Animation library.** Book of Dragons uses AzureLib; our Buddies mod uses GeckoLib 4.8.5. I suggest GeckoLib, so all our creatures share one pipeline, while still holding the animation to the Book of Dragons standard.

Two smaller confirmations: sounds come only from CC0 libraries or our own recordings (no Sonniss packs, whose licence is unclear for mod jars), and the Grand Apiary and Crowned Essence capstone from 13 Dec is kept as an optional late goal.

## 1. Creative identity

Mystical Bees is a magical nature expansion where the player discovers living bees, flowers and places, and turns them into gardens, materials and elemental gear.

- **The promise to the player:** every biome and dimension may hide a bee or a flower you haven’t met, and each one does something you can see.
- **The pillars, in order of weight:** bees and their colonies; plants and gardens; exploration and discovery; elemental equipment; decorations; a small set of useful machines; optional links to other mods.
- **What it is not:** an ore-doubling bee farm, a genetics spreadsheet, a second Bumblezone, or a replacement for Mystical Agriculture.
- **Tone:** warm, curious and a little magical. Names are short and plain (Meadow Bee, Frost Bloom, Ember Honey), never mock-old English, as your writing standard says.

## 2. Core gameplay philosophy

The one rule is your own: discovery should be more exciting than maintenance.

- **Colonies run themselves.** Once a colony has a home, its flower and a suitable climate, it works, grows and never dies. A wrong setup only slows it down, and the reason is shown on sight.
- **Every species does something visible** in the world, not just a different comb.
- **The player learns by watching.** Hints come from the world, the journal and Jade, not from hidden numbers.
- **Few resources, each with a job.** No item exists only to craft the next item.
- **Choice over a single path.** Bees, gardens, exploration and gear can each be followed on their own, and the elemental sets can be made in any order.
- **Questbook guides, the world surprises.** Quests explain systems; rare species and combinations are left to be found.

## 3. Visual art direction

Polished Minecraft fantasy pixel art, drawn by hand with the method in `docs/art/style-guide.md`.

- **Palette by family:** each element owns a colour family (Storm violet and pale blue, Ember orange and deep red, Frost cyan and white, Verdant leaf green and gold), so a player can tell a species, flower, essence and armour set apart at a glance.
- **Shapes:** bees stay round and friendly, with a family trait in the silhouette (Storm Bees have swept wings, Frost Bees a frosted fuzz, Ember Bees glowing stripes). Flowers follow vanilla’s cross-model sizes so they sit well beside vanilla plants.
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
| Gale Bee | Windswept hills, mountain peaks | Stormbloom | Storm Pollen | Busiest in rain; out in a thunderstorm its colony works twice as fast. |
| Thunder Bee | Born when lightning strikes a Gale colony; wild in Aether storm nests | Stormbloom | Storm Essence | A content colony gives off a redstone pulse when lightning is near; feeds the Storm set. |
| Cinder Bee | Nether wastes, basalt deltas | Emberbell (new Nether flower) | Ember Pollen | Melts snow and ice around its home, so crops beside it keep growing through winter seasons. |
| Ember Bee | Bred from Cinder Bees near lava; rare in bastions | Emberbell | Ember Honey, Ember Essence | Feeds the Ember set; Ember Honey is a warming food. |
| Frost Bee | Snowy slopes, ice spikes, frozen peaks | Frost Bloom (new) | Frost Pollen | Slowly fills a cauldron beside its home with powder snow. |
| Rime Bee | A Frost colony kept in the Twilight Forest’s snowy lands, or the Aquamirae Ice Maze | Frost Bloom | Frost Essence | Feeds the Frost set; nearby water stays unfrozen for its flowers. |
| Moon Bee | Near amethyst geodes, active only at night | Moonpetal (new, opens at night) | Moon Pollen, Arcane Essence | Calms uneasy colonies near it; amethyst buds nearby grow faster. |
| Grave Bee | Soul sand valleys, dungeons and graveyards | Wither rose or soul fire | Soul Wax | Nether wart nearby grows faster. Living bees are uneasy near it unless Moonpetal grows close by. |
| Echo Bee | Deep dark, ancient cities, the Otherside (Deeper and Darker) | Echo Bloom (new, sculk) | Echo Pollen, Void Essence | Sculk sensors near its home stay quiet. Prefers few neighbours. |
| Ancient Bee | Revived from Ancient Amber found by brushing ruins | Torchflower or pitcher plant | Ancient Nectar | Very slow, but now and then brings back lost seeds (torchflower, pitcher pod). |

A Tide Bee for coasts and Aquamirae seas is a good later addition if the Tide path from 13 Dec comes back.

**The colony system (the base every species uses)**

- **What it does:** a colony lives inside one Apiary block. It holds its species, size (grows from 1 to 5 by itself), two traits and a comfort level. It fills the Apiary’s storage with combs, which hoppers, pipes or Create can pull out.
- **Why:** this is how bees work on their own without chores, and it removes nearly all bee pathfinding, which research found is the biggest cause of lag in bee mods.
- **How players find it:** a wild nest of each species sits in its biome. Using a Bee Jar on a wild nest takes a colony without destroying the nest, which slowly refills.
- **Why it’s fun:** you see 2 to 4 animated bees flying between the Apiary and its flowers and crops, and the colony grows on its own.
- **Connections:** Thriving crops, breeding, essences for gear, the journal and Jade.
- **What we can reuse:** the visit and Thriving code, the persistent data pattern, Jade lines and the hologram book.
- **How it grows:** bigger colonies give more combs; content colonies slowly improve their traits.
- **Balance:** output comes from colony size and comfort, capped per Apiary; nothing multiplies another mod’s ores.
- **How it stays simple:** comfort has three levels (Content, Uneasy, Unhappy), each shown with its reason on sight. A colony never dies; a bad setup only slows it down.

## 5. Species-specific behaviour

Each species has a few instincts: when it works (day, night, rain), what climate it likes, which flower it needs, and its one world effect from the table above.

- **Climate** uses three bands (cold, mild, hot) read from the biome, plus the season when Serene Seasons is installed. A colony outside its band is Uneasy, not dead.
- **Temper** decides what happens when a player breaks or disturbs the Apiary: gentle colonies buzz, fierce ones sting (Grave and Ember lean fierce). Ordinary work never needs the player near.
- **Two individual traits, shown on sight:** Diligence (Slow, Steady, Busy) and Temper (Gentle, Normal, Fierce). A content colony slowly improves its Diligence over time; breeding passes on the better parent’s trait. No hidden numbers.
- **Why not reuse Productive Bees’ genes:** they live on Productive Bees’ own bee entities and items, so our species can’t use them. If you choose to stay on Productive Bees (decision 2), we use its genes directly instead.

## 6. Ecological relationships

Most species are neutral to each other; a small number of pairs matter, and every pair is listed in the journal once both are discovered.

| Pair | Relationship | Effect |
| --- | --- | --- |
| Meadow and Bloom | Compatible | Crops near both reach Thriving faster. |
| Gale and Thunder | Compatible | Thunder Bees share their storm bonus with Gale neighbours. |
| Moon and any species | Compatible | Moon Bees calm uneasy colonies within 6 blocks at night. |
| Ancient and any species | Compatible | A small boost to every neighbour’s comfort. |
| Echo and busy neighbours | Mildly antagonistic | Uneasy with three or more other colonies within 8 blocks. |
| Ember or Cinder and Frost or Rime | Naturally hostile | Both uneasy within 8 blocks. |
| Grave and living species | Naturally hostile | Living colonies within 8 blocks are uneasy. |

**Rare beneficial combinations** (four at launch, each found by experiment):

- **Steam garden:** Frost and Ember colonies with running water between them stop being hostile and both give Mist Pollen, a rare pollen for the Verdant set.
- **Storm-fed field:** a Thunder colony beside Thriving crops during a thunderstorm makes those crops grow a full stage at once.
- **Moonlit graveyard:** Grave and Moon colonies together under a full moon give Ghost Comb, a rare drop for the Arcane path or decorations.
- **Silent grove:** Echo and Moon colonies alone together give extra Void Essence.

## 7. Compatibility and coexistence

Hostility is a puzzle you solve once, not a chore.

- **Uneasy means slower, never fighting:** an uneasy colony works at half speed and shows small angry particles; nothing dies, no bees attack each other.
- **Every hostile pair has an obvious fix:** move them 8 blocks apart, plant Moonpetal within 3 blocks, or (for Frost and Ember) put running water between them.
- **No special habitats needed:** one mixed garden can hold every species at once if the player uses those fixes.
- **The reason is always shown:** Jade and the Apiary say, for example, “Uneasy: an Ember colony is 6 blocks away”.

## 8. Breeding and genetics

Breeding is habitat-based: put two compatible colonies near each other with the right flower or condition, and a new colony arrives as a swarm.

- **What it does:** two content colonies within 4 blocks of each other, plus the required flower or condition, have a daily chance to produce a swarm of the new species. The swarm clusters on a nearby leaf block and waits there until caught with a Bee Jar; it never flies away.
- **Why:** it’s how real bees spread, it needs no extra machine, and it rewards building a varied garden.
- **How players find it:** once you’ve owned both parents, the journal shows the result as a silhouette with a one-line hint (“A Meadow colony beside Moonpetal changes under a full moon”).
- **Mutations from the world:** lightning (Gale into Thunder), place (Frost kept in the Twilight Forest becomes Rime), time (a full moon) and neighbours (Cinder near lava becomes Ember).
- **Why it’s fun:** experiments produce a visible event (a swarm) and fill a silhouette in the journal.
- **Balance and no endless RNG:** each attempt has a fair daily chance, and the fifth day is guaranteed.
- **How it stays simple:** no squashing, purifying, analysers or hidden numbers; the only traits are the two visible ones in section 5.

## 9. Mystical Agriculture integration

Bees should help Mystical Agriculture sideways (faster growth, a small bonus, new hybrid seeds), never by multiplying its essence or replacing its seeds.

- **Keep the Thriving system.** A colony’s visits make a crop Thriving for 10 minutes: a 50% chance of an extra growth stage when it grows and a 10% chance of one extra essence at harvest. Three or more kinds of crop within 4 blocks double how quickly a crop becomes Thriving. This sits alongside Mystical Agriculture’s farmland (+50% Inferium per farmland tier) and growth accelerators rather than beating them.
- **Keep hybrid crossing.** Visits between two Thriving crops sometimes leave a hybrid seed (Honeybloom, Stormbloom, Wardlace, Crownflower). These are the best example of “new ways to use existing seeds”.
- **Retire one bee per seed.** 23 of today’s 27 bees use a Mystical Agriculture crop as their flower (the other 4 use the hybrid flowers). Under this plan no species is tied to a seed; any colony tends any crop.
- **Without Mystical Agriculture:** Thriving still works on vanilla and other crops (the existing `bee_tended_crops` tag), and the four hybrid flowers still exist as flowers; only their essence crops need Mystical Agriculture.
- **The installed seed catalog:** the exact Mystical Agriculture, Agradditions and Adaptations versions and seed list can’t be read from the cloud (the jars aren’t in the repo and CurseForge lookups are blocked here). I’ll read the full list from JEI or the mods folder on your PC before any balance numbers are final.
- **Balance guard:** all bonuses are chances on growth or harvest events, capped per crop, and never stack with themselves.

## 10. Botanical catalog and progression

Plants become a second collection alongside bees: wild flowers lead to garden flowers, then to hybrids, then to rare finds.

| Plant | Where | What it does |
| --- | --- | --- |
| Vanilla and modded flowers | Everywhere | Home flower for Meadow Bees; variety counts toward Bloom Bees and Thriving. |
| Moonpetal (new) | Near amethyst geodes; also from Moon Bee swarms | Opens and glows at night; calms uneasy colonies within 3 blocks. |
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
| Beeswax | Any comb | Candles, Apiaries, Bee Jars, decorations |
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
- **Hidden link to the bees:** wearing a full set beside a colony of the same family keeps that colony Content in any climate. The journal records it once found.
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
| Proposed baseline for every elemental set | 7, 12, 10, 7 | 36 | 20 | 40% | None (enchant as you like) |

- **Why lower than today:** today’s set stacks maximum armour and maximum Protection, so almost nothing hurts. The proposed baseline is still clearly above anything else in the pack, which keeps your “best gear, hardest to get” goal without the unkillable part.
- **Durability:** unbreakable for every set, if you agree (decision 6).
- **Weapons:** every elemental weapon shares one damage tier. Today’s Stormforged Sword deals 34 damage, which I expect is far above the pack’s other late weapons; the shared number will be set after comparing it with the pack’s best weapons (Cataclysm, Ice and Fire dragonsteel, Mystical Agriculture’s Awakened Supremium) in game.
- **Ability budget:** each full-set ability is tuned so that, across a fixed set of test fights, every set wins the fight that suits it and none is best everywhere. The test fights: a crowd of normal mobs, a single strong mob, two of the pack’s bosses, and a two-player fight.
- **Mystical Agriculture augment slots:** today’s armour has 3 augment slots because it is built on Mystical Agriculture’s armour. If Mystical Agriculture becomes optional (decision 3), augment slots appear only when it’s installed.
- **Still to check in game:** Apothic Attributes changes vanilla’s armour formula, so the numbers above must be confirmed by real damage tests before they are final.

## 14. Machines and automation

One new machine at launch, plus the existing Garden Post and one optional late build; no power system.

| Block | Status | What it does | Why it belongs here |
| --- | --- | --- | --- |
| Honey Press | New | Opens combs into honey, wax and pollen. Works by hand (right-click to turn the screw), faster with a redstone signal, fastest with Create rotation. Hoppers and pipes can feed and empty it. | Combs need opening somewhere, and a small animated press is more satisfying than a crafting recipe. Create’s Mechanical Press and Productive Bees’ centrifuge also accept our combs when installed, so it never blocks anyone. |
| Garden Post | Exists, keep | Holds one charm and applies it to crops in a 7x7 area; charms never wear out. | Already the “area effect” tool for gardens, which is what the 13 Dec Pollen Mister was meant to do. |
| Grand Apiary | Optional late build | A multiblock home for four colonies at once, shown with the book’s 3D hologram, giving Crowned Essence for the capstone recipes. | Gives late players a building goal; uses the hologram you liked. |

- **Not recommended:** a Nectar Still and a Grafting Press (approved 13 Dec). Hybrids already come naturally from cross-pollination, so a press for them would add a crafting step without new play. A Dew Sprinkler only makes sense if testing shows watering is a real chore; in vanilla, one water block keeps a 9x9 farm wet, so I’d hold it back.
- **Basic bee keeping never needs a machine.** Combs can be used in recipes as they are, or pressed when the player wants the parts.
- **Feedback:** the Honey Press turns and drips while working, makes a soft creak and squelch, and goes still and quiet when idle, following the animation directive.
- **Multiplayer:** the server decides progress; clients only animate from the synced state.

## 15. Exploration and discoveries

The journal works like Outer Wilds’ ship log: species and plants you’ve only heard about show as silhouettes with a clue, and fill in when you find them.

- **Wild nests:** every common species has a nest in its biome; taking a colony with a Bee Jar leaves the nest to refill.
- **Wild swarms:** now and then a swarm of a nearby species hangs from a tree; catching it is a free colony and a small surprise on a walk.
- **Clues in the world:** murals in ruins, journal pages in chests and wandering traders’ rumours add silhouettes to the journal (“A bee that hums only at night, near purple crystal”).
- **Ancient Amber:** found by brushing suspicious sand and gravel (vanilla trail ruins and desert temples, plus Better Archeology’s sites). It revives the Ancient Bee.
- **Weather and time events:** lightning, full moons and seasons trigger mutations and blooms the player can watch happen.
- **What the quests show:** the first nest, the first colony, the Honey Press and the journal. Rare species and combinations are left to be found.

## 16. Dimensional integration

Only dimensions that suit bees or plants get content; the End and The Hollow get none at launch.

| Dimension (installed) | Proposed content |
| --- | --- |
| Overworld (vanilla plus Biomes O’ Plenty, Oh The Biomes We’ve Gone, Alex’s Caves, Aquamirae) | Most common species and flowers; Moon Bees near geodes; Rime Bees in the Aquamirae Ice Maze |
| The Nether | Cinder and Ember Bees, Grave Bees in soul sand valleys, Emberbell |
| Twilight Forest | Frost colonies kept in its snowy lands become Rime Bees; Ancient Amber in its ruins |
| The Aether (plus Deep Aether and Aether Redux) | Wild Thunder Bee nests in storm clouds, as approved on 13 Dec |
| The Otherside (Deeper and Darker) | Echo Bees and Echo Bloom |
| The Bumblezone | No rival bees. Our flowers join its flower tags so its bees like them, and its honey counts as honey for our recipes. |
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
- **Apiary looks:** the Apiary takes the colour of its colony’s family, instead of a separate block per wood type.

Each set is drawn as one family so it reads as a whole, and nothing is added only to raise the block count.

## 19. Creature and machine animations

Every bee gets its own model and hand-planned animations under your animation directive; today’s bees have none of their own.

- **Shared bee beats:** idle hover, flight, take-off and landing, pollinating (dip into the flower, shake off pollen), returning home, alarm, sting, content idle, uneasy idle, and death (spiral down and settle). Each is planned beat by beat with anticipation, action, follow-through and recovery, sampled between keys, previewed and approved.
- **A personality per species:** Meadow Bees are busy and fussy groomers, Gale Bees dart, Frost Bees drift slowly, Ember Bees jitter with heat, Moon Bees glide gracefully, Grave Bees stutter, Echo Bees hang still then glide silently, Ancient Bees are heavy and slow.
- **Keyframes plus light procedural motion:** keyframes carry the character beats; banking into turns, a body bob out of step with the wings, and small per-bee offsets are layered on top so a group never moves in sync.
- **Library:** GeckoLib 4.8.5, the same as our Buddies creatures (decision 12).
- **Cost control:** at most 4 visible bees per colony, half-rate animation and no procedural layer beyond 24 blocks, and culling when hidden.
- **Machines:** the Honey Press screw eases into each turn, the plate settles with a small bounce, and honey drips while it works.
- **Plants:** Moonpetal opens at dusk and closes at dawn, Echo Bloom sways when sculk fires nearby, Stormbloom sparks in storms.
- **Equipment:** each set’s ability has its own look: Storm keeps the existing lightning bolts and glow, Ember a flame burst, Frost forming ice crystals, Verdant drifting petals and leaves.

## 20. Sound design

The current mod ships no sound files of its own, so every sound here is new.

- **One colony hum per Apiary,** louder as the colony grows, instead of a loop per bee. Only the nearest few bees get their own wing sound.
- **Species voices:** 2 to 4 short variants each (a Meadow chirp, a Gale whoosh, a Frost chime, an Ember crackle, a soft Moon hum, a Grave rattle).
- **Events:** a gentle chime for a new journal entry, a swarm buzz, an uneasy angry buzz, the Honey Press creak and squelch, set abilities (thunder crack, fire roar, ice crack, rustling leaves).
- **Rules:** CC0 libraries (Kenney, CC0-filtered Freesound) or our own recordings only; every sound has a subtitle; positional sounds are mono; each plays with about 8% pitch and volume variation; loops fade in and out.

## 21. Storytelling and lore

A light story told by places and short notes: long ago, keepers grew magical gardens and bred elemental bees, and their gardens are now ruins waiting to be found.

- **Where it lives:** murals in ruins, short journal pages (two or three plain sentences each) and the names of places.
- **What it does for play:** every page carries a useful clue (a mutation hint, a flower’s location), so reading is rewarded but never required.
- **Writing:** plain, clear English as your writing standard says, even though the setting is old.

## 22. Optional mod integrations

Every link below is optional and switches off cleanly when the other mod is missing; all of these mods are confirmed in the pack’s mod list.

| Mod | Proposed link | Without it |
| --- | --- | --- |
| Mystical Agriculture, Agradditions, Adaptations | Thriving on essence crops, the four hybrid crops, essence charms, armour augment slots | Thriving works on other crops; hybrids exist as flowers |
| Productive Bees and its Upgrades add-on | Its centrifuge opens our combs; its bees can still visit crops | Nothing missing |
| The Bumblezone | Our flowers join its flower tags; its honey counts as honey; our Apiaries don’t open its portal | Nothing missing |
| Create | Mechanical Press and Mixer process combs; Create harvesters work on Thriving crops; Apiaries are hopper and funnel friendly | Honey Press does it all |
| Ars Nouveau | Our flowers count toward Whirlisprig variety; Arcane Essence used in Arcane recipes alongside Source | Arcane recipes use Moon Pollen |
| Iron’s Spells ‘n Spellbooks | Each set adds its matching school’s spell power (Storm: lightning, Ember: fire, Frost: ice, Verdant: nature) | Sets keep their own abilities |
| Tinkers’ Construct | Essences as tool modifiers (for example, Storm Essence adds a chance of chain lightning) | Not used |
| Serene Seasons | Seasons feed the climate check; winter slows colonies but never stops them; seasonal blooms | Climate from the biome only |
| Farmer’s Delight | Honey dishes, Ember Honey foods | Plain honey foods |
| Hexerei | Our waxes and flowers in its candles and herb jars | Not used |
| Twilight Forest, Aether, Deeper and Darker, Aquamirae | Dimensional species and finds (section 16) | Those species come from breeding instead |
| Jade, JEI, Patchouli, FTB Quests | Comfort and reasons on sight; every recipe in JEI; the journal; a guide chapter | The journal still works |

**How it’s built:** recipes and world generation use `mod_loaded` conditions, and each integration’s code lives in its own package that only loads when that mod is present, the same pattern today’s `compat` package already uses. Apotheosis affixes on our gear and exact Iron’s school attribute names still need checking in the installed versions.

## 23. Player progression

Four paths (bees, gardens, exploration, gear) that share materials but don’t lock each other.

| Stage | What the player does | What opens up |
| --- | --- | --- |
| First steps | Finds a wild nest, makes a Bee Jar and an Apiary, opens the journal | Meadow colony, Wild Honey, Beeswax |
| Gardener | Plants a varied garden, sees Thriving, places a Garden Post | Charms, the first hybrid seed, Bloom Bees |
| Explorer | Travels to cold, hot and dark places; sees a first mutation | Frost, Cinder, Gale, Moon and Echo species; the Honey Press |
| Specialist | Breeds or finds a family’s rare species | That family’s essence and its elemental set, in any order |
| Master (optional) | Revives the Ancient Bee, builds the Grand Apiary, collects every species | Crowned Essence capstone, trophies, rare combinations |

- **Player choice:** a builder can stop at gardens and decorations; a fighter can head for one set early by travelling to that family’s home; nobody needs every set.
- **Questbook role:** quests mark the first step of each stage and explain the systems; they never list hidden species or combinations.

## 24. Technical architecture

Target: Minecraft 1.20.1 on Forge 47.4.28 (the version in the pack’s manifest), built with the repo’s own build script, with species defined as data so the pack can tune them without code.

- **Modules:** `core` (registry, config), `colony` (Apiary block entity, colony data and simulation), `species` (loads each species from a JSON file: climate, flower, products, traits, relationships, look), `ecology` (comfort and relationship rules), `garden` (today’s Thriving, crossing and Garden Post code), `worldgen` (biome modifiers and features), `equipment` (one package per set), `client` (models, animation, sound, particles), `compat` (one package per optional mod), `books` (today’s book and hologram).
- **Species as data:** adding or tuning a species means editing one JSON file plus its art; the Java code reads it.
- **Entities:** wild bees near nests are real entities (few, catchable). Colony bees are drawn only on the client from synced colony state, so they cost the server nothing.
- **Saved data:** colony state lives in the Apiary’s block entity, so it loads and unloads with its chunk; garden data keeps today’s pruned per-level store.
- **Old worlds:** today’s missing-item remapping (already used for the Thunder Bell and Cross Stake) converts retired items and bees, so nothing silently vanishes.
- **Build and checks:** `tools/build_mod.sh` builds without Gradle, and the automatic checks drafted on the shared-setup branch run before anything is shared. The build tools live on your PC and the bench, not in this cloud container.

## 25. Multiplayer requirements

The server decides everything; clients only show it.

- Colony progress, breeding rolls, comfort and machine progress are calculated on the server; clients receive a small summary when a player is near or opens the Apiary.
- Abilities only hit hostile mobs (today’s rule), so sets can’t hurt teammates; Verdant’s aura heals every nearby player.
- The journal is per player: each player discovers species for themselves, while colonies are shared world objects anyone can tend.
- To test: two players at one Apiary, a server restart mid-breeding, a chunk unloaded and reloaded, and a player joining after a mutation happened.

## 26. Performance strategy

The new design is lighter than today’s because colonies replace roaming bees.

- **Today’s main risks (from the audit):** every bee in the world (vanilla, Productive Bees and Bumblezone bees too) gets our crop-visit goal added through reflection when it spawns; each attempt scans about 1,000 blocks around the bee (a 6-block radius); a separate cube scan counts crop variety on each visit; and the shimmer particles always pick the same \~660 plots on huge farms.
- **The fix in the new design:** the Apiary does the work. It keeps a list of crops in its radius, updated when blocks are placed or broken plus a slow staggered recheck, and tends a few of them on a timer with a random offset so Apiaries don’t all tick together.
- **Catch-up instead of ticking:** when a chunk loads, a colony adds up to one in-game day of missed work at once, so unloaded colonies “ran on their own” without costing anything while unloaded.
- **Hard caps:** at most 4 visible bees per Apiary and a cap per chunk; particles capped per player; one hum sound per Apiary.
- **Low-end PCs:** animation drops to half rate and loses its procedural layer beyond 24 blocks; the pack’s existing Entity Culling and ModernFix still apply.
- **Measure, don’t guess:** a test world with 50 Apiaries and 2,000 crops, profiled with spark (already in the pack), before and after.

## 27. Testing and quality assurance

Nothing is called done because it compiles; every phase ends with real in-game tests on your PC or the bench server, and I’ll ask before any test that needs your PC.

- **Automated:** the existing `/mysticalbees selftest` command grows with each system (recipes load, species data valid, comfort rules, breeding odds), and the repo’s automatic checks run before sharing.
- **Scenarios:** colony persistence across restarts and chunk reloads; breeding and the guaranteed fifth day; hostility and calming; Thriving output against plain Mystical Agriculture farmland; set damage tests (section 13) against bosses, crowds and in two-player; standalone tests with only Forge, GeckoLib and Mystical Bees installed.
- **Visual review:** every texture, model and animation is previewed to you before it goes in the game, following the art and animation directives.
- **Known issues to carry forward:** today’s phases 1 and 2 shipped untested in game; the garden growth scenario was never run; the `/mysticalbees tend` operator command is still included; and Thriving essence may roll twice on Inferium crops.

## 28. Development phases

Eight phases, each built, tested in game and shown to you before the next one starts; phase 2 is a single species done completely, to prove the quality bar.

1. **Approve this bible.** You answer the decisions and mark anything to change. Nothing is built before this.
2. **Vertical slice:** the species data format, the Apiary and colony simulation, the Bee Jar, the journal, and the Meadow Bee complete with model, animations, sounds and Thriving through the Apiary. Tested on your PC.
3. **Ecosystem:** the remaining common species, comfort and relationships, swarms and breeding, mutations from the world.
4. **Botany:** new flowers, wild nests in world generation, the hybrid crops updated, decorations started.
5. **Equipment:** the shared baseline numbers, Stormforged moved onto it with its loop, then a second set; damage tests against the pack’s bosses.
6. **Exploration and dimensions:** rare species, Ancient Amber, dimensional content, and the structures once you lift the pause.
7. **The rest:** the remaining sets, the Honey Press, the Grand Apiary, integrations, the questbook chapter.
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
| Jade and JEI plugins | Keep | Extended to colonies and species |
| Self-test command | Keep | Grows into the regression test |
| Missing-item remapping | Keep | Needed for every retirement |
| Mystical Agriculture crop plugin and crop mixins | Improve | Kept inside an optional compat package |
| 27 Productive Bees recolour bees and their 108 data files | Retire | Can’t have models, behaviour or sound; most are one bee per seed |
| 14 “matches” files linking crops to Productive Bees bees | Retire | Only serve the one-bee-per-seed design |
| Crop-visit goal added to every bee in the world | Rebuild | Costly and touches other mods’ bees; the Apiary does this instead |
| Stormforged look, lightning effects and Bulwark shield | Improve | Loved and well made; abilities become a loop |
| Stormforged numbers (44 armour, built-in Protection V, 34 sword damage) | Rebuild | Too strong and unequal to other sets |
| Storm material chain (three resins, wardweave, royal seal, crown sigil, storm core, plate, nursery wax) | Retire | Single-use steps; folded into essences |
| Bloom, Charged, Warding and Sovereign Pollen | Improve | Become the family pollens |
| Nine Stormforged plating templates | Investigate | Built on Mystical Agriculture’s Awakened Supremium; depends on decision 3 |
| Stormcharged Arrow and Storm Charge | Investigate | May fold into the Storm loop |
| Thrive glint particle | Improve | Fix the same-plots shimmer on big farms |
| Quest chapter 44, Storm and Pollen | Rebuild | Rewritten for the new systems |
| `/mysticalbees tend` operator command | Retire | A developer tool that shouldn’t ship |
| Mystical Agriculture as a required mod | Investigate | Decision 3 |
| Bumblezone portal opening from our hives | Investigate | Decision 10; needs the right tag checked |
| A Java API in Productive Bees | Investigate | None documented; check the installed jar on your PC |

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

**Facts still to check in game:** Productive Bees’ exact version and whether it has a Java API; whether our Apiaries would open the Bumblezone portal; vanilla 1.20.1 bee values; whether growth triggered by our code pays Ars Source; Iron’s school attribute names; Serene Seasons’ API names; Mystical Agriculture’s 1.20.1 farmland numbers; Ice and Fire dragonsteel stats; Book of Dragons’ library in the pack’s version.
