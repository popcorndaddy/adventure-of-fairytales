# Mystical Bees rework plan (27 Dec 2026)

Status: PLAN, waiting for the owner's approval. Nothing below is built yet.

This sums up every decision from the walk-through (the owner's own words are in
`2026-12-27-mystical-bees-walkthrough.md`) and splits the work into batches. Each batch ends with the checks
(`python3 tools/ci/run_checks.py`, bench tests), previews of any art or animation for the owner's approval, a board row and
a handoff to Main, who compiles and tests. Standing rules apply throughout: plain wording, recipes shaped like their item
(never the full grid unless the shape needs it), recolour vanilla or base-mod art, the animation directive, decor kept cheap.

## A. Bees and their jobs
- Every hive job follows three limits: no stacking, content bees only, working hours only.
- Wild bee jobs: Rime freezes still water to ice then packed ice; Glow stops hostile spawns within 6 blocks; Bloom plants the
  biome's own flowers (Biomes O' Plenty and Oh The Biomes We've Gone too); Grave: undead killed near its hive sometimes drop
  Soul Wax (Born in Chaos undead count); Cinder warms nearby hives for heat-loving bees and slowly cooks raw food dropped near it.
- 19 crop bee jobs (about 6 blocks round the hive): Cow, Pig, Chicken, Sheep, Rabbit, Turtle (faster growing, sooner breeding,
  more produce); Squid (fishing treasure) and Fish (faster bites), final once Tide is read; Earth (farmland stays wet and can't
  be trampled); Dirt (composters fill faster, Farmer's Delight's too); Nature (more saplings and apples, faster trees); Mystical
  Flower (other hives nearby find flowers faster); Honey (vanilla hives fill faster); Air (dropped items drift into a hopper or
  chest under its hive); Fire (mobs killed nearby drop cooked meat); Deepslate (no explosion damage to blocks nearby); Nether
  (fungi and Nether's Delight crops grow faster); Nether Quartz (amethyst buds grow faster); Spider (hostile mobs nearby get
  webbed now and then; never players or bees; webs vanish when the mob dies).
- Crop bee combs: honey, wax and a 1 in 5 chance of the crop's essence.
- The four Twilight Forest crop bees keep their jobs; more Twilight work is a separate piece after this plan.
- Thunder Bee: guards in any rain; a thunderstorm plus a lightning rod near the hive raises the Thor chance. Ember Bee: hive
  guard (hostile mobs near its hive catch fire; never players or pets); the furnace job goes. Frost Bee keeps its slow.

## B. The garden
- Bees tend every farm mod's crops out of the box. Naturalist butterflies count very slightly toward Thriving.
- Thriving keeps only its small shimmer.
- Mister becomes a fertiliser: crops still need bees; once Thriving it lasts twice as long and grows a little faster.
- Garden Post holds 3 charms, one of each kind (growth, Thriving, harvest). New charms: Season, Orchard, Reed, Shepherd's,
  Herbalist's, Rich Soil, and stronger Honeycomb Wreath and Bloom Bundle tiers.

## C. The ladder (no more "cultivars")
1. Bees and the garden give Bloom Pollen.
2. Honeybloom, the first hybrid. Its bee becomes the Nursery Bee; Nursery Wax is needed to raise every special bee after it.
3. Each set: a hybrid crop (Stormbloom, Cinderbloom, Rimebloom, Mossbloom, Duskshade) plus a set bee made in a shrine
   ritual; their essences make the ingot.
4. Crownflower, the shared top ingredient. Crownflower Essence is renamed **Crown Essence** and goes into every set ingot.
   Bloom Bees near Crownflower raise its extra-essence chance.
- Every hybrid seed is made on the Infusion Altar from its two parent seeds, Bloom Pollen and essences. Field crossing and its
  5% chance go. Essence steps: rituals Tertium, hybrid seeds Imperium, Crownflower Supremium (on the plain Infusion Altar),
  ingots Insanium.
- Cut: Storm Bee, Ward Bee, Wardlace, Storm Resin, Ward Resin, Crown Bee, Royal Resin, Royal Seal, Crown Sigil. Shield cores
  (Wardweave) become Nursery Wax plus the set's own material.
- Open: the owner approved crossing other farm mods' crops "if done right" and more hybrids that lead into other mods (each
  with its own Mystical Agriculture plant). The list is still to be proposed.

## D. The shrine and rituals
- One shrine multiblock (core plus four pillars), built from Ancient Wax and stone bricks. Holding the core shows the outline.
- Ritual: caged base bee in the core, the set's hybrid essence, Tertium essence, an Iron's Spells rune, Royal Jelly from the
  Bumblezone, and the set's pillar tops. About 5 seconds, each with its own animation (Pastel-like, under the directive):
  - Thunder: Gale base, lightning rune, Aether blue aerclouds; storm cloud, arcing sparks, bolt.
  - Ember: Cinder base, fire rune, Ice and Fire dragonforge fire bricks; spiralling embers, flame column.
  - Frost: Rime base, ice rune, Twilight aurora blocks; spreading frost, ice on pillars, snow vortex.
  - Grove (new Verdant set bee): Bloom base, nature rune, Twilight root blocks; earthy: rumble, roots, moss.
  - Wraith (new Soul set bee): Grave base, blood rune, a Deeper and Darker block; haunted: lanterns gutter, ghosts, shriek.
- Rare wild homes: Thunder (Aether clouds), Ember (basalt deltas), Frost (Twilight glacier, Ice Maze), Grove (lush caves),
  Wraith (soul sand valleys).
- Easter eggs added: Green Knight (Grove), Banshee (Wraith), Elder Wyrm (each Dragon Bee). Field Notes hint at all of them.

## E. Ancient Bee and Field Notes
- Ancient Amber is an extra find when brushing (never a replacement) and also turns up in Alex's Caves' Primordial Caves.
- The Ancient Bee makes Ancient Wax (shrine, Luck tonic). Cut: Heirloom Seeds, Ancient Nectar, its trim templates and Sniffer Egg.
- Field Notes rewritten as current hints. Traded to Beekeeper villagers for bee items; the wandering trader very rarely sells a
  wild bee's spawn egg. Notes, caged rare bees, Ancient Amber and Waxworms show up in dungeon loot across the pack.

## F. Rare pairings
- Storm field: drop the hybrid bonus (growth and Charged Pollen stay). Ghost Comb any night, more on full moons. Silent grove
  allows other hives within 8 if muffled with wool or carpet on any side but the front. Steam garden unchanged.

## G. Nectar Still, tonics, food, decor
- Tonics also brew in Storage and Industry's Mixing Vat at the Still's cost and yield. Hive tonic 6 minutes, no stacking.
- Every tonic is a potion with an extra: Storm (Speed II, slower Paragliders stamina drain), Ember (Fire Resistance, hits set
  mobs alight), Frost (Resistance, Frost Ward), Mossbloom (Regeneration II for you and nearby allies and pets), Echo (Night
  Vision and a ping that outlines nearby caves through walls), Luck (Luck II, better Tide and Aquaculture catches; Ancient
  Wax), Arcane (mana), Grove (Haste, no knockback), Wraith (longer Iron's summons, nearby mobs glow), each Dragon type (immune
  to that breath for 1 minute). Muffling Charm keeps the silence.
- Ten Farmer's Delight dishes: Honeycomb Toast (cutting board), Bloom Pollen Salad, Frost Pollen Pudding, Ember Honey Chili,
  Storm Glazed Wings, Glow Honey Cake (placed cake), Moon Pollen Tea, Echo Pollen Porridge (pot with a bowl; stops Darkness),
  Ancient Honey Bread (Nourishment), Dragon Honey Glazed Roast (Ice and Fire Delight). Mead counts as a Farmer's Delight drink.
- Waxworms (found processing combs) are bait for Tide and Aquaculture.
- Decor (cheap, mostly vanilla, shaped recipes): Beeswax Bricks; coloured wax (Soul, Glow, Ancient, Frost) smooth, bricks,
  tiles; hive stone (stone, deepslate, blackstone); comb panels (oak, spruce, dark oak); honey and hex glass and panes; wax
  lantern, soul wax lantern, hanging hive lamp; Chipped variants. Working pieces: Honey Tap, Bee Smoker, Observation Hive,
  Honey Pot, Candle Rack, Mead Keg, Hand Honey Spinner, Comb Wind Chime, Bee Weathervane, Scarecrow. Cut: Pressed Flower
  Frame, Straw Skep.

## H. Hive Altar
- Core: Nether Star with Crown Essence in a plus shape (corners empty). Placed in a finished Infusion Altar with 4 Imperium,
  2 Ancient Wax and 2 honeycomb blocks on the pedestals; an animated infusion turns it into the Hive Altar (pollen streams,
  the Core rises as bees gather, hex lines etch outward reshaping each pedestal, one pulse). Circling bees are for looks.
- Hive Altar: up to 8 at once. Awakened Hive Altar: up to 16 at once in half the time; costs about what Mystical
  Agriculture's Awakening Altar costs plus our items and a Sempiternal Sanctum Essence. Using the Core on an Awakening Altar
  makes the Awakened Hive Altar directly; both routes cost the same.
- Look: wood and stone with small wax touches, shaped after Pastel's altars; preview first.

## I. The five sets
- Best armour in the pack (compare every armour in the pack first). Never breaks. No built-in enchantments, base stats
  unchanged, enchantability 20, enchanting optional. Each set leans its own way with even totals.
- Each piece: its dragonscale piece in the centre ringed by 8 ingots (32 a set). Storm lightning, Ember fire, Frost ice,
  Verdant Thorn, Soul Umbral (the owner's new dragons, in progress).
- Dragon bone handles on the Thunderstrike Hammer, Tempest Spear, Ember Greataxe, Soul Scythe and the five staffs.
- Dragon upgrade template: found in a stage 5 dragon's hoard (one per type), copied with 7 diamonds, the template and one
  scale; with that type's dragonsteel at a smithing table it adds breath immunity and a small ability boost. One per piece.
- Gauges: 10 kills fill a bar, never drain, stay on death; small bonus in rain (Storm), the Nether (Ember), snow (Frost),
  daylight outdoors (Verdant), night (Soul). The bar becomes 3 px wide (from 4).
- Built (27 Dec): each piece with its own dragon's upgrade fills the gauge 15% faster (owner: "make it 15% faster").
  Dune and Astral (owner, "Give them more", then "Both"): wild templates for any set, 25% less of their breath a piece,
  and a desert (Dune) or the night (Astral) counts as the set's own place instead of the 15% bonus.

## J. Ice and Fire
- Seven Dragon Bees (Fire, Ice, Lightning, Dune, Astral, Thorn, Umbral) on the Productive Bees model with small horns. Owner, 27 Dec
  ("Both"): the Dune Dragon Bee comes from the Ancient Bee and its comb makes Ancient Amber; the Astral Dragon Bee comes
  from the Moon Bee and its comb makes Moonsilver. Main's dragons (`main-session/colten-list-26dec`) are now in. Wild only
  where stage 5 dragons live, or made by ritual (dragon blood, dragon bone blocks on the pillars). Bases: Ember, Frost, Thunder,
  Ancient, Moon, Grove, Echo.
- Dragon plants for each type (seeds need a dragon scale). Dragon essence makes dragonforge bricks cheaper (a couple of real
  scales still needed), dragon meal and the Dragon tonics. No forge fuelling.
- Seeker Bee per type: thrown like an Eye of Ender toward the nearest stage 5 dragon of that type; sometimes breaks.

## K. Other mods
- Iron's Spells: Honey Trap, Pollen Burst, Stinger Volley. Ars Nouveau: Summon Swarm glyph; Thriving crops count double for
  its crop source block; Source Bee in archwood forests unless Productive Bees or Mystical Agriculture already covers Source.
- Hexerei: our waxes in its candles. Forbidden and Arcanus: Ectoplasm and Soul Wax feed the Hephaestus Forge's souls; Golden
  Orchids are a Moon Bee flower.
- Create: Ember Honey briefly superheats a Blaze Burner; the Still takes Create honey. Storage and Industry: combs press in its
  Press; bee materials in a few of its recipes where they make sense.
- Supplementaries containers show our bees and honeys; Pufferfish's Skills farming XP for beekeeping; Artifacts Beekeeper's
  Veil (loot, charm slot); Born in Chaos raises the Headless Horseman chance near its pumpkin mobs.

## L. Worlds
- Bumblezone: brood blocks sometimes hatch our and Productive Bees' wild bees (about 1 in 20 common, 1 in 200 rare, 1 in 2,000
  super-rare; never bred bees); our and Productive Bees' comb blocks appear in its walls; the Bee Queen takes our combs and
  sometimes offers Ancient Amber, Field Notes or a caged rare bee. (The pack's Bumblezone config has no Productive Bees hook,
  so this is our code.)
- Productive Bees' nests also spawn in matching Biomes O' Plenty, Oh The Biomes We've Gone, End Remastered and Nether-mod biomes.
- Filler bees (produce only, no hive effects): Skyroot (Aether, Ambrosium shards), Candy (Alex's Caves Candy Cavity, sugar and
  candy), Radon (Toxic Caves, sulfur), Galena (Magnetic Caves, galena and magnet pieces), Gloom (the Otherside, soul dust and
  sculk), Chorus (End, chorus fruit for Ender's Delight).

## M. To check before building
Iron's Spells rune ids (ice, blood); the five pillar-top block ids; Ice and Fire's dragonforge brick and dragon meal recipes,
scale, blood, bone and dragonsteel ids, hoard loot tables; the Awakening Altar's recipe; Tide 2's fishing hooks; whether Alex's
Mobs crows eat crops; what Supplementaries jars can hold; Productive Bees and Mystical Agriculture for an existing Source bee
or crop; every armour in the pack for the stat comparison; each filler bee's items in its mod; Ars Nouveau's crop source block;
Hexerei's candle recipe; Forbidden and Arcanus's soul input.

## N. Build order (each batch: checks, previews, board row, handoff to Main)
1. Bee jobs and limits, crop combs, Air Bee, Thunder and Ember changes, garden (Mister, Garden Post, charms, Thriving look).
2. The ladder: renames, Nursery Bee, cuts, hybrid seeds on the altar, essence steps, Crown Essence, new ingot recipes.
3. Ancient Wax and the shrine, five set rituals with animations, Grove and Wraith Bees, rare homes, rare-pairing changes.
4. Hive Altar upgrade animation and the Awakened Hive Altar.
5. The five sets: stats, bare and enchantable, dragonscale recipes, bone handles, dragon template, gauges, thinner bar.
6. Ice and Fire: Fire, Ice and Lightning Dragon Bees first, dragon plants, essence uses, Seeker Bees. Dune, Astral, Thorn and
   Umbral wait for the owner's dragons.
7. Tonics, Mixing Vat brewing, dishes, mead, Waxworms, decor blocks and the ten working pieces.
8. Other mods (section K), Field Notes trades, wandering trader, dungeon loot, new easter eggs.
9. Worlds: Bumblezone, Productive Bees nest moves, the six filler bees, Ancient Amber changes.
10. Field Guide, JEI and quest rewrite; delete every cut file; final checks and handoff.

## Separate pieces of work
- Pack-wide intertwined recipes across all mods (owner: "ALL mods should have intertwined recipes"): for the main chat.
- The Twilight Forest: bees (Wayfinder Bee, native area bees, trophies, fireflies were proposed) and wider content, after this.
- The owner's four new dragons (Dune, Astral, Thorn, Umbral) must exist before their Dragon Bees and the Verdant and Soul recipes.
