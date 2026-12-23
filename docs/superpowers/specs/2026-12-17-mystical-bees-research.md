# Mystical Bees: outside research

> **Status (19 Dec 2026):** Reference only (research behind the 17 Dec design bible).

Compiled 2026-12-17 for the Mystical Bees redesign (Forge 1.20.1, Adventures of Fairytale). Everything here is summarised in my own words. Each source line names the page I actually read. Where I found nothing to read and am using general knowledge, the bullet says **(general knowledge, not confirmed)**. Version-specific claims that need checking in game are collected at the end.

The two design rules this research serves:
- Discovery should be more exciting than maintenance.
- Colonies should run on their own, without chores.

---

## Part 1: Bees, genetics, pollination

### 1. Productive Bees (installed; JDKDigital, Forge 1.20.1)

Sources: https://productive-bees.readthedocs.io/en/latest/ , https://gh.r-mj.com/JDKDigital/productive-bees (README mirror of github.com/JDKDigital/productive-bees) , https://allthemods.gitbook.io/guides/mods/productive-bees , https://allthemods.github.io/alltheguides/atm9/productivebees , https://modrinth.com/mod/productivebees , https://modrinth.com:2053/mod/productivebees/version/1.20.1-12.0.0 , https://modrinth.com/mod/productivebees/version/1.20.1-12.1.0

Note: the brief names LobsterJonn as the author. The Modrinth and GitHub pages I read point to the JDKDigital organisation as the source repo and name no individual creator. Who maintains it is not confirmed.

**Genes and attributes**
- Five genes per bee, plus a type gene:
  - **Productivity:** Normal to Very High.
  - **Endurance:** Weak to Strong.
  - **Temper:** Passive to Hostile.
  - **Behaviour:** Diurnal, Nocturnal or Metaturnal (always active).
  - **Weather tolerance:** None, Rain or Any.
  - The sixth "type" gene is used to make spawn eggs in the Incubator.
- **Getting genes is violent and grindy.** You squash a bee with a piston over a Bottler, then centrifuge the "squashed bee material" into gene samples. Each sample carries only about 20% purity, so you repeat this 4 to 5 times. The Gene Indexer (redstone-triggered) merges partial samples into 100% genes. A gene plus a Honey Treat, used on a bee, transfers that gene.
- **Changing behaviour and weather tolerance is a chore.** You leash a bee outdoors at night (diurnal to nocturnal to metaturnal) or in rain, keep feeding it Honey Treats because it takes damage, and wait days. The fastest route to "Any" weather tolerance is fishing for Water Bees.
- **Inheritance.** The left parent sets the floor for each gene and the right parent sets the ceiling. Guides tell players to max one "main" bee first. The ATM guide says that on 1.21+ both parents must share a gene for the child to inherit it. Whether that applies to the 1.20.1 build in the pack is not confirmed.
- **Guide writers admit Temper and Endurance barely matter** once bees are boxed in or in a simulated hive. Those two genes add bookkeeping, not choices.

**Breeding, mutation and conversion**
- Most species come from two-parent breeding recipes, viewable in JEI or the in-game book. Others come from **conversion**, where you use an item on a bee (Shulker Shell makes a Hoarder bee, TNT makes an Explosive bee). Some come only from Incubator spawn eggs or special spawns (Kamikaze bees appear when a mob hits you while you wear a Bee Nest Helmet).
- The docs don't use the word "mutation". The closest equivalents are conversion and the leash-based adaptation above.
- A Breeding upgrade gives a 5% chance per honey delivery to spawn a baby of the resident type.

**Data-driven bees (datapack and add-on support)**
- Yes: a datapack can **add, override or remove bees**. Each bee is a JSON file under the mod's `productivebees` data folder, and the file name becomes the bee id.
- **Documented fields:**
  - Colours.
  - `nestingPreference` (a block tag).
  - `flowerTag` or `flowerBlock`.
  - `createComb`.
  - `attackResponse`.
  - Renderer presets: default, crystal, translucent, thicc, small, slim, tiny.
  - `size`.
  - An `attributes` block for the five genes.
  - Forge-style `conditions`.
  - Effect flags: `teleporting`, `fireproof`, `draconic`, `redstoned`, `slimy`, `withered`, `blinding`, `munchies`.
- **Recipes are data too:** breeding (parent1, parent2, offspring), conversion, Advanced Beehive production (weighted outputs), centrifuge output, and `bee_spawning` recipes that tie nests to species and set repopulation cooldowns.
- **Behaviour is limited to fixed flags.** A datapack can't give a bee new AI. New *behaviour* (for example, a bee that seeks out a magical flower and does something new) needs Java code in our own mod. I found no documented Java API. The docs' "Genetics" page is a stub.

**Nests and spawning**
- Each nest type works only in certain places:
  - Wood nests work in any Overworld biome.
  - Snow nests need cold biomes.
  - Glowstone, Nether Brick, Quartz and Soul Sand nests work only in the Nether.
  - End Stone and Obsidian nests work only in the End.
- Stone, sand, reed and dirt nests attract specific solitary bees.
- Placed nests must be "primed" with Honey Treats, and each extra treat cuts the timer by 10%.
- Skeletal bees and ZomBees move into dark, empty hives at night. The docs recommend 6 to 8 chunkloaded hives because spawns are rare.

**Machines and upgrades** (as named in the docs)
- **Advanced Beehive:** required for resource output.
- **Expansion Box:** placeable on any side except the front since 12.0.0.
- **Centrifuge and Powered Centrifuge:** the powered one runs 3x faster on FE.
- **Bottler, Feeder Slab, Incubator ("BaBee Incubator"), Gene Indexer, honey Power Generator.**
- **Upgrades:** Productivity (+80%, stacks), Time (-20% hive time, stacks), Breeding, Comb Block, Anti-Teleport, and a Simulation upgrade. Upgrades were rewritten in the 1.21 line. The 1.20.1 set is not confirmed.
- **1.20.1-12.0.0 added "simulated hives"** (Farmer and Hoarder bees work without leaving the hive) and "item pollination" support. This is the mod's main performance lever.

**Pollination**
- Each species has a flower tag. Farmer bees harvest nearby crops and drop the produce on the ground.
- The docs don't say whether ordinary Productive Bees speed up crops the way vanilla bees do. They inherit from the vanilla bee entity, so the vanilla crop-growing code probably still runs, but this is not confirmed.

**Productive Bees Upgrades add-on**
- I couldn't find a CurseForge or Modrinth page under that name. Searches only returned Productive Bees' own files. It may not exist under that name, or the upgrades may live inside the main mod. Check the pack's mods folder.

**Performance**
- I found no Productive Bees-specific lag reports. Its general mitigations are simulated hives (bees stay virtual) and boxed setups.
- The underlying risk is the same as vanilla bees (see section 17): flying-entity pathfinding scans many blocks.

**Where players complain**
- Squashing bees for genes is repetitive and morbid.
- Gene purity at 20% means repetition for its own sake.
- Leashing bees in the rain for days is babysitting.
- JEI is effectively required just to learn recipes.

**Lessons for Mystical Bees**
- Build on Productive Bees' datapack layer for content where it fits (a new species, flower tags, nest preference), but put *behaviour* in our own Java. Its flags can't express magical behaviour.
- Don't copy squash-and-purify genetics. Let traits come from *where and how* a colony lives: which flowers, which biome, which season, which magical blocks are nearby. That turns trait gain into exploration, not a production line.
- Adopt "simulated hive" as the default way colonies work. Bees should be visible as flavour near the player, and the economy should be simulated.

### 2. Forestry bees (and Gendustry)

Sources: https://forestrydocs.readthedocs.io/en/latest/glossary/ (ForestryCE, 1.20.1 branch) , https://forum.feed-the-beast.com/goto/post?id=1580951 , https://forum.feed-the-beast.com/threads/gendustry-vs-extra-bees.47448/latest . The ftbwiki apiculture page was behind a bot check, so I didn't use it.

- **The model.** Bees are items: princess, drone and queen. Each has a diploid genome (an active and an inactive allele per chromosome) and dominant or recessive alleles. Species mutate with a percent chance under conditions such as biome or date.
  - Chromosomes include speed, lifespan, fertility, flowering, territory, effect, climate tolerance and activity (general knowledge for the full list).
  - A Forestry Community Edition exists for 1.20.1.
- **What made it beloved:**
  - Real Mendelian genetics that you can *reason* about, with Punnett squares and pure-bred lines.
  - Sudden breakthroughs after streaks of bad luck.
  - Bee "effects" that change the world.
  - Species tied to climate and biome, which pushes travel.
- **What made it a spreadsheet chore:**
  - RNG on top of long waits.
  - Repeated analyser trips.
  - Fragile automation.
  - Grinding biome-locked mutations.
  - Large alveary builds.
  - Outdated guides.
  - Some players quit packs that *require* bees to progress.
- **Gendustry's answer.** Machines (Mutatron, genetic templates, Industrial Apiary) let players *pick* mutations and stamp genomes. This removed frustration, but it turned genetics into item crafting, and the reason to look at the bees disappeared.
- Players recommend breeding in short sessions. That's a sign the core loop was too long to enjoy in one sitting.
- **Lessons:**
  - Keep the *reasoning* (readable traits that combine in predictable ways) and cut the *waiting* (no long mating cycles, no repeat analysis).
  - Never gate core pack progression behind bee breeding. Make bees a rewarding side path that feeds other systems.
  - Show traits on sight (tooltip, Jade overlay, the book) instead of needing an analyser.

### 3. Resourceful Bees, Career Bees, Complicated Bees

Sources: https://github.com/Team-Resourceful/ResourcefulBees/wiki/Create-New-Bee , https://modrinth.com/mod/resourceful-bees/changelog , https://ftb.fandom.com/wiki/Career_Bees , https://www.curseforge.com/minecraft/mc-mods/complicated-bees

- **Resourceful Bees:** a pack-maker tool where bees are JSON files with parents, biome spawn lists, mutation blocks and centrifuge outputs. Its Modrinth listing shows 1.16.5, 1.19.2 and very new versions, with **no 1.20.1 build listed**. I found no official statement about why it skipped versions.
  - Its pattern became "one bee per ore", which players experience as a reskinned ore generator with a long list of near-identical bees.
- **Career Bees** (RWTema, Forestry add-on, last for 1.12.2): bees themed on real jobs, each with a working function in the world. Its appeal was personality and usefulness, not genetics depth. It stopped with Forestry's 1.12 era.
- **Complicated Bees** (ACCBDD; 1.20.1, 1.20.4 and 1.21.1; MIT licence): a Forestry-style revival with diploid genetics, 40+ species, an apiary, and almost everything data-driven. There's also a "Genetic Industry" add-on for machines. It shows there's still an audience for genetics, but its own pitch is "complicated".
- **Lessons:**
  - Avoid the "one bee per resource" trap. Each species should *do* something different (a behaviour, a world effect, a relationship with a plant), not just drop a different comb.
  - Mods that relied on one host mod (Career Bees on Forestry) died with it. Keep our hard dependency list short, and make soft compat optional through `conditions`.

### 4. The Bumblezone (installed; TelepathicGrunt, Forge 1.20.1)

Sources: https://www.curseforge.com/minecraft/mc-mods/the-bumblezone-forge , https://github-wiki-see.page/m/TelepathicGrunt/Bumblezone/wiki/Blocks-and-Fluids-%F0%9F%A7%B1 , https://modrinth.com/mod/productivebees (compat note)

- **Entry and exit.** You enter by throwing an ender pearl at *any* bee nest or beehive, modded ones included. You leave by going below Y 0 or above Y 256.
  - So our custom hives can become Bumblezone portals unless we exclude them. Check whether Bumblezone has a tag for this.
- **The dimension** is a giant nest with:
  - Pollen fields, a honey-crystal canyon and a flower biome.
  - Hanging Gardens, which import flowers and leaves from other mods.
  - The Cell Maze (bee armour) and the Throne Pillar (the Bee Queen).
  - Honey Compasses that point to structures.
- **The Bee Queen** trades all the time. For limited windows she *requests* a specific item and pays 3x. That's a good "come back and check" hook that isn't a chore.
- **Wrath of the Hive versus Protection of the Hive** is a reputation system: harming bees or taking honey angers them, and feeding bees or brood earns their protection. It's configurable, and it can be turned on or off outside the dimension.
- **Honey Cocoon** is a loot-storage block in structures. It burns easily, and it can restock empty brood blocks if it holds a bee food.
- **Brood blocks** grow larvae in 4 stages and spawn bees only if fewer than 10 bees are within 50 blocks. That's a built-in population cap and a good pattern to copy.
- **Essence of the Bees** unlocks coloured Essence Blocks in Sempiternal Sanctums. Each colour runs a hard arena event (Raging, Radiance, Life, Calming, Knowing, Continuity) with an endgame reward, repeatable by config.
  - I couldn't read pages on the Cosmic Crystal or Sentry Watcher. Their details are not confirmed.
- **Bumblezone is heavily datapack-driven:**
  - Tags control which blocks or items anger bees.
  - A tag blacklists modded combs from being imported into the dimension.
  - Productive Bees' bees and combs can spawn inside it.
- **Lessons for coexisting:**
  - Bumblezone owns "the bee dimension". Mystical Bees should own "bees in the living Overworld magic ecosystem" and not build a rival bee dimension.
  - Add our flowers to Bumblezone's flower and Hanging Garden tags. Decide on purpose whether our combs appear there. Decide whether our hives act as portals.
  - Respect its anger and protection tags, so our bees don't swarm a player who has Protection of the Hive. Consider granting Bumblezone's protection for caring for our colonies.
  - Copy the "Queen requests" idea for a rotating, optional bonus. Copy brood's "spawn only if few bees nearby" cap.

### 5. Vanilla Minecraft bees

Source: https://minecraft.fandom.com/wiki/Bee (Java facts; check against 1.20.1)

- **Pollination**
  - A bee circles a flower for about 30 seconds to collect pollen.
  - While it carries pollen, each tick it has roughly a 1% chance to grow one stage of a crop it's directly above (1 to 2 blocks up), up to 10 crops per trip.
  - Affected crops: wheat, carrots, potatoes, beetroot, melon and pumpkin stems, sweet berries, cave vines and torchflowers.
  - The bee needs a valid home. Potted flowers are ignored.
- **Hives**
  - 3 bees per hive or nest. A bee stays inside at least 2 minutes (2400 ticks).
  - A pollen return adds 1 honey (1% chance of 2). Harvesting needs level 5.
  - A campfire under the hive stops bees getting angry when you harvest.
  - Bees go home at night and in rain. In the Nether and End they work nonstop.
- **Range and AI limits**
  - Bees roam about 22 blocks from their hive (reduced in 1.16), and earlier attempts to limit range failed.
  - Bees hover and can't fly downward well. They don't use doors on their own.
  - Only Java bees take water damage.
- **Anger**
  - Hitting one bee angers nearby bees. So does taking honey without smoke, or breaking a hive.
  - Bees calm down after 25 seconds without landing a hit. Each bee stings once and then dies.
- **Lessons:**
  - Vanilla pollination is random, slow and invisible: about 1% per tick, and the player rarely sees it happen. If Mystical Bees improves crops, make the effect *visible and attributable* (a particle trail, a glow on the crop, a book entry).
  - Bees can't path reliably. Don't build any mechanic that depends on a real bee physically reaching a block far away. Simulate it.

### 6. Real bee ecology worth borrowing (lightly)

Sources: https://pubmed.ncbi.nlm.nih.gov/33598719/ (thermoregulation) , https://pmc.ncbi.nlm.nih.gov/articles/PMC11765616/ (robbing) , https://en.wikipedia.org/wiki/Swarming_(honey_bee)

- **Temperature control.** Colonies hold the brood nest at about 34 to 36 C. They heat by crowding and producing body heat, and cool by fanning and spreading water.
  - **Mechanic:** a colony has a simple comfort meter (cold, comfortable, hot) that nearby blocks nudge (water, shade, a warm stone, snow). Show it on the hive, and have it slow or boost the colony, never kill it.
- **Robbing.** In a nectar shortage, a strong colony raids a weak one nearby for stored honey. Weak, sick or leaky colonies get targeted, and beekeepers narrow the entrance to prevent it.
  - **Mechanic:** an *optional* wild event where a wild colony raids a neglected hive. It's readable (chaotic circling particles) and fixable with an "entrance reducer" block. Keep it rare and never punishing for players who build sensibly.
- **Swarming.** This is how colonies reproduce. A crowded colony splits: the old queen leaves with workers and hangs in a temporary cluster for hours to about 3 days, while 20 to 50 scouts dance for sites until enough agree. Swarms are calm because they have no brood to defend.
  - **Mechanic:** a full colony *swarms* on its own. A visible, harmless cluster appears on a nearby tree for a while, and the player can catch it into a new hive. That's free expansion as a discovery moment, not a chore.
- **Pollen types and pollinator-plant pairing.** Real pollen loads differ in colour by plant, and some plants depend on specific pollinators (general knowledge).
  - **Mechanic:** a species' honey and comb colour reflect which flowers it visited. Certain magical plants only flower or seed when a matching bee lives nearby.
- **Lesson:** turn each real behaviour into one *visible* event with one clear player response. Never turn it into hidden numbers to manage.

---

## Part 2: Plants, farming, magic

### 7. Mystical Agriculture (+ Agradditions, Adaptations) (installed)

Source: https://blakesmods.com/wiki/mysticalagriculture/guides/getting-started (the page is labelled for a newer version, so check 1.20.1 values in game)

- **Core loop.**
  - Inferium Essence (from ore and mob drops) plus Prosperity Shards feed everything.
  - Seeds are crafted from seed bases plus the resource plus tier essence. Mob seeds need Soul Jars.
  - Tiers run Inferium, Prudentium, Tertium, Imperium, Supremium, then Insanium (Agradditions), with Awakened Supremium in the late game.
  - Infusion Crystals upgrade essence between tiers.
- **Farmland matters.**
  - Each farmland tier adds +50% Inferium output.
  - Essence farmland gives a 10% extra-seed chance, plus 10% more when the farmland tier matches the seed tier.
  - Growth Accelerators and crux blocks (Agradditions) are the main helpers (general knowledge for crux).
- **Why it's successful:** clear tiers, a simple "plant, wait, harvest" loop, and great support across many mods.
- **Complaints:** it can make mining pointless, and late tiers become essence-crafting grind (general knowledge).
- **Lessons:**
  - Never multiply MA's raw output, because that would collapse its tier economy.
  - Instead, offer *sideways* value: a pollination bonus that adds a small chance of an extra **seed** or saves a growth tick, capped and visible.
  - Or make bee-only products (wax, propolis, royal jelly) be *ingredients* MA's later recipes can optionally accept, set through datapack recipes the pack controls.
  - Let MA's essence tiers flavour bee species (an "Inferium-touched" colony), rather than competing with seed crafting.

### 8. Botania

Sources: no page was read in full this session. Points are **(general knowledge, not confirmed)**.

- Flowers are the machines. *Generating* flowers turn a condition or input into mana (burning fuel, eating food, explosions). *Functional* flowers spend mana to do one clear job (grow crops, pick up items, mine).
- Mana moves as **visible bursts** between spreaders and pools, so the network explains itself as you watch it.
- Players love the Lexica Botania (an in-world book that teaches by doing), compact base-friendly flowers, and clever anti-AFK rules such as some food-eating flowers rewarding *variety*.
- Complaints: very large recipe trees late in the mod, and some flowers decay over time, which some players see as a chore.
- **Lessons:**
  - Make every magical flower have *one* job you can read at a glance, shown by a particle or animation, not a GUI.
  - Make energy or pollen flow visible between hive and flowers.
  - Reward *diversity* (many flower types) rather than *quantity*. That pushes exploration and stops one-flower spam.

### 9. Ars Nouveau (installed 4.12.x) and Iron's Spells 'n Spellbooks (installed)

Sources: https://www.minecraft-guides.com/mod/ars-nouveau/wiki/source/ , https://www.minecraft-guides.com/mod/ars-nouveau/wiki/whirlisprig/ , https://allthemods.github.io/alltheguides/atma/arsnouveau/drygmys , https://iron.wiki/schools/

- **Agronomic Sourcelink.** Natural crop growth within 15 blocks pays 20 Source per stage, and a sapling becoming a tree pays 50. Magical plants pay more (45 per stage, 100 for Archwood). Bone meal on crops doesn't count, but bone meal on saplings does.
  - **This matters directly:** any bee pollination that advances a crop by simulated "natural" growth may or may not pay Source, depending on how we trigger it. That's a strong cross-mod synergy if it works. Test in game.
- **Whirlisprig** (nature spirit).
  - It occasionally bone-meals nearby plants and produces item batches from them.
  - It draws 250 Source per batch from a jar within 5 blocks.
  - Its mood rises with plant *diversity* within 10 blocks: each block type counts up to 50 times, and some plants are liked more. At "extremely happy" it works about 4x faster than "content".
  - The best template for "colonies run themselves, and get better the more varied and beautiful your garden is".
- **Drygmy.** It produces mob drops without killing anything, with bonuses for *unique* entity types nearby. Another "variety beats quantity" design.
- **Starbuncles** move items between containers (general knowledge). They're the pack's existing answer to "no chores" logistics.
- **Iron's Spells schools:**
  - Fire, Ice, Lightning, Holy, Ender, Blood, Evocation, Nature (debuffs and poison) and Eldritch (learned from found fragments).
  - Each school has a focus item.
  - School-specific gear boosts that school. Exact attribute names weren't on the page I read, but Iron's uses per-school spell power and resist attributes (general knowledge).
- **Lessons:**
  - Score a colony's surroundings the Whirlisprig way: plant diversity and beauty raise its mood and output. It rewards decorating, not upkeep.
  - Plug into Ars on purpose: trigger growth that Agronomic Sourcelinks count, and offer a Starbuncle-friendly output container on the hive.
  - Gear for bee-keepers can carry Iron's **Nature** (and maybe Holy) school power. Map elemental bee species to Iron's schools so sets have a real reason to exist in a spellcasting build.

### 10. Hexerei (installed)

Source: https://craftdownunder.co/guides/mods/hexerei

- A witchcraft mod by JoeFoxe:
  - Grown herbs (belladonna, mandrake, mugwort, sage) dried on a drying rack.
  - A mixing cauldron for multi-step brews where order matters.
  - Custom dipped candles, tameable crows, a modular broom.
  - Taught by a Book of Shadows.
- Nothing about bees or pollination was mentioned.
- **Lessons:**
  - Hexerei herbs are natural "flowers" for witchy bee species. Add them to our flower tags.
  - Honey, wax and propolis can be optional Mixing Cauldron and candle ingredients. Wax for candle-dipping is an obvious, cozy fit.
  - Hexerei's "physical process you watch" style (dipping, drying) is closer to our goal than GUI machines.

### 11. Serene Seasons (installed)

Sources: https://www.minecraft-guides.com/mod/serene-seasons/ , https://git.lyte.dev/lytedev/jland-packwiz-pack/src/branch/master/config/sereneseasons/fertility.toml (an example config)

- Each season has 3 sub-seasons of 8 days by default, so a 96-day year. Sleeping moves the calendar forward.
- **Crops have fertile seasons, set by tags.** Out of season they grow at about 1/6 speed by default.
  - The `out_of_season_crop_behavior` config: 0 = slow, 1 = stop, 2 = break.
  - Crops below Y 48 ignore seasons by default (`underground_fertility_level`).
  - A full glass block within 16 blocks above a crop makes it fertile all year.
- A Season Sensor gives a redstone signal during a chosen season. Winter brings snow and ice in cooler biomes, and tropical biomes use a wet and dry cycle instead.
- **Reading the season from code:** Serene Seasons has a public API package that is widely used (`SeasonHelper.getSeasonState(level)` then `getSeason()` or `getSubSeason()`). I couldn't confirm the exact 1.20.1 signatures from a page, so check the jar.
- **Lessons:**
  - Seasons are a free source of *discovery rhythm*: some flowers bloom and some bee species appear only in certain seasons.
  - Never let winter starve or kill colonies, because that's a chore by another name. Make winter a "rest and preserve" season with a small, visible slowdown, and maybe a winter-only species.
  - Respect greenhouses: if a crop is fertile under glass, our pollination should work there too.

### 12. Farmer's Delight, Pam's HarvestCraft, Agricraft

Sources: https://moddex.gg/mod/farmers-delight/reviews/3251 , https://forum.feed-the-beast.com/threads/agricraft-for-mc-1-16-for-newbies-a-reference-for-the-rest-of-us.304977/latest

- **Farmer's Delight** is praised for feeling like vanilla, for introducing content in a clear order, and for a small set of tools (knife, cutting board, cooking pot, rich soil) that make many recipes. It has broad compat and many add-ons.
- **Pam's HarvestCraft** is criticised as an "infodump": hundreds of items at once, inventory clutter, and recipe overload.
- **Agricraft:**
  - Crop sticks with cross-crops. Stats per seed: Growth, Gain, Strength, Resistance, Mutativity, with dominant and recessive alleles. Soil conditions matter, and weeds can appear.
  - Liked: real cross-breeding that rewards planning.
  - Disliked: reaching 10-10 stats is a "substantial" grind, the 1.16 rewrite confused players, the journal didn't record seeds for some players, and weeds are a chore (so they're configurable).
- **Lessons:**
  - Introduce few items, each with many uses (the Farmer's Delight model). Avoid a HarvestCraft-style flood of near-duplicate combs and honeys.
  - If we have traits, cap them low (3 to 5 levels, not 10) and make improvement come from places and conditions, not from re-breeding the same pair 30 times.
  - Avoid weed-style negative maintenance entirely.

---

## Part 3: Equipment, exploration, presentation

### 13. Elemental and themed armour sets with equal base defence

Sources: https://terraria.wiki.gg/wiki/Set_Bonus , https://hollowknight.wiki/w/Charm_Synergies?oldid=129444 , https://www.minecraft-guides.com/mod/the-twilight-forest/ . The Ice and Fire pages I tried didn't load the gear details.

- **Terraria shows equal defence can still feel different:**
  - Cobalt and Palladium have identical defence totals. Cobalt saves resources and speeds attacks, while Palladium heals you after you hit.
  - The two Spectre helmets split one set into a healer (lower damage, heals allies) and a damage dealer (homing orbs).
  - Beetle armour stacks defence while you avoid hits, or damage while you keep hitting.
  - Shroomite rewards standing still.
  - The lesson: a set bonus should change *how you move and decide*, not add a number.
- **Hollow Knight charms.** Two items combine into a new behaviour (for example, a cloud of spores becomes a damaging cloud when paired with another charm). Hidden synergies are a discovery reward in themselves.
- **Twilight Forest.** Each armour comes from a boss and has a signature trait: Naga scales, Knightmetal, Fiery (from Hydra and Ur-Ghast drops), Yeti fur, Phantom armour. Gear *is* the record of your progress.
- **Ice and Fire dragonsteel.** Fire, ice and lightning dragonsteel sets share stats, and their weapons add an elemental hit (burn, freeze or slow, lightning strike) **(general knowledge, not confirmed for the installed version; check in game)**.
- **Diablo and Path of Exile** build set identity around one loop: a resource you build up and spend, or an on-kill or on-hit trigger **(general knowledge)**.
- **Lessons:**
  - If Mystical Bees has elemental keeper sets (for example, sun, frost, storm, bloom), give them **equal defence** and one *loop* each.
  - Example loops: a frost set that slows bees' attackers and preserves honey, or a bloom set where standing among flowers builds a regeneration aura.
  - Add one hidden two-set or set-plus-bee synergy per set to discover.
  - Tie sets to Iron's school attributes for spellcasters.

### 14. Exploration and discovery design

Sources: https://rigdern.github.io/a/learning-about-learning/learning-design-insights-from-outer-wilds/ , https://www.minecraft-guides.com/mod/the-twilight-forest/ , plus Bumblezone sources above. The Stardew wiki failed to load, so Stardew points are general knowledge.

- **Outer Wilds.**
  - The log shows *known* places in colour and *rumoured* ones as question marks.
  - Clues point to curiosities, and every piece of text carries something you can use.
  - Progress is knowledge, not items.
  - Informational places look interesting and empty places look plain.
- **Twilight Forest.**
  - Locked areas apply an escalating, readable penalty (darkness, hunger, fire, cold, acid rain) that lifts when the right boss falls.
  - The Magic Map and trophies tell you what's next.
  - Boss branches can be done in any order.
- **Stardew** bundles group items by season and place, so completing them pulls you through every season and biome. The rewards unlock new areas **(general knowledge)**.
- **YUNG's structures and When Dungeons Arise** are loved because they replace vanilla structures with places that read as *lived-in*: ruined rooms, signs of who was there, loot that fits the story **(general knowledge)**.
- **Bumblezone** uses Honey Compasses that point to structures, plus the Queen's rotating requests.
- **Lessons:**
  - Make the bee book an **Outer Wilds-style journal**: species you've only *heard of* (a clue from a wild hive, a structure mural, a villager) show as silhouettes with a hint. Discovered ones fill in with art and facts.
  - Put rare species and flowers in **specific places**: biomes, seasons, structures, near Ars or Botania features. Their clues should live in the world (abandoned apiaries, overgrown shrines), not only in JEI.
  - Offer "bundle" style collection goals in the book (one species per season) that reward new hive types or areas.

### 15. Creature animation (small flying creatures)

Sources: https://www.curseforge.com/minecraft/mc-mods/book-of-dragons , https://www.curseforge.com/minecraft/mc-mods/mowzies-mobs , https://moddedmc.wiki/de/project/azurelib/latest/docs/misc/animating/procedural_animation , https://github.com/bernie-g/geckolib/wiki/Geckolib-4-Changes , https://www.curseforge.com/minecraft/mc-mods/geckolib-animation-optimizer

- **Book of Dragons** (MrMagister; Forge 1.20.1, about v1.31) **uses AzureLib, not GeckoLib.**
  - Each dragon has a temperament: dragons are impatient, and you tame them by approaching slowly without armour or weapons.
  - Flight has takeoff, airbrakes, boosts and a barrel roll.
  - I found no write-up of its animation technique. The owner's benchmark should be studied in game.
- **Mowzie's Mobs** (GeckoLib; 1.8.2 for 1.20.1):
  - Each boss is built around one *hook*, and each attack is telegraphed.
  - Small creatures have personality (Grottols flee into minecarts, burrow away, and have a sad death).
  - Mowzie's is known for mixing keyframes with procedural chain motion **(general knowledge)**.
- **GeckoLib 4:**
  - `AnimatableInstanceCache`.
  - Controllers registered through a `ControllerRegistrar`.
  - Triggerable server-side animations (for one-shots).
  - Data tickets to sync state.
  - Catmull-Rom and smooth easing, plus custom easing.
  - Cache `RawAnimation` objects in static fields, not per frame.
- **AzureLib procedural layer.** Its current docs describe "pose modifiers" that add procedural offsets on top of keyframes each frame, with built-ins such as head-look, sway, spring and followRotation, and fade weights.
  - It warns: no allocations or world searches in modifiers, and use frame-time-independent smoothing.
  - These docs are for the latest AzureLib. The 1.20.1 version's API is not confirmed.
- **Cost.** The GeckoLib Animation Optimizer mod exists because animated entities cost FPS. It throttles animation for distant entities and skips ones off-screen or hidden behind blocks.
- **Making small flyers convincing** (general animation practice, consistent with the owner's directive):
  - A wing *blur* (a fast flap cycle or a translucent blurred wing plane) instead of readable individual flaps.
  - A body bob slightly out of phase with the wings.
  - Banking into turns, driven procedurally from yaw change.
  - Small per-bee noise offsets so a group never moves in sync.
  - Anticipation before take-off and a settle on landing.
  - A distinct idle per species (a fussy groomer, a lazy drifter).
- **Lessons:**
  - Keyframe the *character* beats (take-off, landing, pollinating, greeting, alarm). Layer *procedural* bank, bob and noise on top, so dozens of bees never look cloned.
  - Budget for crowds: low animation rate and no procedural layer at distance, and culling. Pick one library (GeckoLib or AzureLib) to match the rest of our mods. Check which one the pack's other custom mods use.

### 16. Sound design

Sources: https://docs.neoforged.net/docs/1.20.6/resources/client/sounds (closest available docs; 1.20.1 Forge is very similar) , https://kenney.nl/support , https://licenseorg.com/guide/music-audio/sonniss , https://freesound.org/forum/legal-help-and-attribution-questions/42190

- **`sounds.json`:**
  - An event lists several sound variants, each with `weight`, `pitch` (0 to 2), `volume` (0 to 1), `stream`, `attenuation_distance` (default 16) and `preload`. A variant can point to another event.
  - The event can carry a `subtitle` key. **Always add subtitles.**
- **Attenuation** only works on mono files. Stereo plays at the listener, so use stereo only for ambience or music. Variable-range events fade with distance. Fixed-range events cap at 16 blocks.
- **Server versus client.** Server-side `playSound` with a null player sends the sound to everyone nearby. `playLocalSound` is client-only. For a continuous buzz tied to an entity, a client "tickable sound instance" whose volume and pitch follow the entity is the usual approach **(general knowledge; not covered by the page)**.
- **Licences:**
  - **Kenney:** CC0, no attribution needed, commercial use fine.
  - **Freesound:** licence varies per sound (filter to CC0).
  - **Sonniss GDC bundles:** royalty-free, no attribution, but *not public domain*. Sounds may only be shared embedded in a product, never on their own.
  - A mod jar contains the raw `.ogg` files anyone can extract, so whether that counts as "embedded" is a real question. **Avoid Sonniss in a public mod unless the licence text confirms it's fine.** Prefer CC0 or our own recordings.
- **Avoiding repetitive buzzing:**
  - 4 to 8 variants per event.
  - Small random pitch (about ±8%) and volume spread.
  - Short attenuation for individual bees.
  - **Cap concurrent bee loops** (for example, the nearest 3 to 4 bees get a loop, and the rest are silent or folded into one "colony hum" emitter on the hive).
  - Fade loops in and out.
  - Duck the hum when the player is inside a menu.
- **Lesson:** one soft, varied hive hum plus occasional character sounds (a happy chirp on pollen return, a rising alarm buzz) beats dozens of overlapping looped buzzes, which players find irritating.

### 17. Performance

Sources: https://github.com/CaffeineMC/lithium-fabric/issues/136 , https://bitbucket.org/binnie567/extra-trees/issues/63/bees-flowers-and-tps , https://modrinth.com/plugin/entityculling , https://www.curseforge.com/minecraft/mc-mods/geckolib-animation-optimizer , https://modrinth.com:2053/mod/productivebees/version/1.20.1-12.0.0

- **Bee pathfinding is the known killer.**
  - In one report, 181 natural bees took a server from 30 TPS to 2 in rough terrain. Killing the bees fixed it.
  - The profiler showed path code re-scanning nearby blocks for danger, which was about 90% of block reads.
  - Lithium's fix (Fabric) cached "this chunk has no danger" and sped up block reads, cutting tick time by about 25% plus about 25% more.
  - Bumblezone-style terrain (vertical, chaotic) is worst-case.
- **Flower searching is the second killer.** Forestry apiaries scanning for flowers caused server-wide TPS drops, and admins asked for smaller search ranges.
- **Entity Culling** skips rendering of hidden entities and block entities using spare CPU threads, and can optionally skip client ticks for them. It doesn't change server cost.
- **Mitigations in the bee mods:**
  - Productive Bees: simulated hives, so worker bees don't leave.
  - Bumblezone: brood that spawns only when fewer than 10 bees are within 50 blocks.
  - Vanilla: 3 bees per hive, a ~22-block roam.
- **Good patterns for us:**
  1. **Virtual bees.** A colony is data inside the hive block entity. Only a few cosmetic bees ever spawn, and only when a player is near.
  2. **Event-driven flower index.** Track flowers per chunk through block place and break events (plus a slow, staggered rescan), instead of each hive scanning a cube every few ticks.
  3. **Staggered ticking.** Each hive updates every N seconds with a random offset, and catches up with elapsed game time when its chunk reloads (so unloaded colonies "ran on their own").
  4. **Hard caps.** Cosmetic bees per hive and per chunk are capped. Spawning pauses when many entities are nearby.
  5. **Client-side cost.** Cull, throttle distant animation, and cap sound loops (see sections 15 and 16).
- **Lesson:** "colonies run on their own" and "good performance" point the same way. Simulate the economy and spawn bees only as visible flavour.

---

## Top 15 lessons for Mystical Bees

Ranked by how much each would improve the player experience.

1. Simulate colonies inside the hive and catch up on elapsed time. Spawn only a few cosmetic bees near players, so colonies run on their own and don't lag.
2. Make discovery the progression: a journal that shows rumoured species as silhouettes with clues, filled in when found (Outer Wilds model).
3. Put rare species and flowers in specific places, seasons and structures, with clues in the world, not only in JEI.
4. Score each colony's surroundings by plant *diversity* and beauty (Whirlisprig model), so decorating improves output instead of chores.
5. Give every species a distinct behaviour or world effect, never "same bee, different comb" (avoid the Resourceful Bees ore-bee trap).
6. No squash, purify or babysit genetics. Traits change from where and how a colony lives, and stay few and low-capped.
7. Show traits on sight (tooltip, Jade, book) with no analyser trips. Players should be able to reason about outcomes before acting.
8. Turn real bee behaviour into visible, harmless events with one clear response: swarms to catch, a comfort meter, optional rare robbing.
9. Make pollination visible and attributable (particles, a crop glow, a book note), and keep its bonus capped so it complements Mystical Agriculture instead of inflating it.
10. Hook into installed mods on purpose: Agronomic Sourcelink growth, Starbuncle-friendly outputs, Hexerei wax and herbs, Serene Seasons blooms, Iron's Nature school gear.
11. Coexist with Bumblezone: respect its anger and protection tags, add our flowers to its tags, decide whether our hives are portals, and don't build a rival bee dimension.
12. Seasons add rhythm, never starvation. Winter is a gentle slowdown plus winter-only discoveries, and greenhouses work.
13. Elemental keeper sets have equal defence and one distinct loop each, plus a hidden synergy to discover (Terraria and Hollow Knight).
14. Animate bees with keyframed character beats plus procedural bank, bob and noise, and throttle at distance so groups never look cloned or cost FPS.
15. Sound: one varied colony hum per hive, capped nearby loops, pitch and volume variety, subtitles on everything, and CC0 or our own audio only.

---

## Facts to double-check in game

- Who maintains Productive Bees (the brief says LobsterJonn; the pages point only to JDKDigital) and the exact 1.20.1 version in the pack.
- Productive Bees 1.20.1: whether ordinary species still grow crops the vanilla way, and what "item pollination" (added in 12.0.0) does.
- Productive Bees 1.20.1: the exact upgrade list, whether a Simulation upgrade exists in this version, and how simulated hives behave when unloaded.
- Productive Bees 1.20.1: whether gene inheritance requires both parents to share genes (stated for 1.21+ only).
- Whether a "Productive Bees Upgrades" add-on is in the pack. I couldn't find it online.
- Whether Productive Bees has a Java API or events usable by an add-on (none documented). Inspect the jar for an `api` package.
- Bumblezone: whether ender pearls at *our* custom hive blocks open the dimension, and which tag excludes them. Also the Cosmic Crystal, Sentry Watcher and Bee Queen trade-table formats (not read).
- Vanilla 1.20.1 bee values (1% per tick crop growth, 10 crops per trip, 22-block roam, 2400-tick hive stay). These came from a general wiki, not a version-pinned page.
- Ars Nouveau 4.12.x: whether growth triggered by our code counts for the Agronomic Sourcelink (it ignores crop bone meal), and the Whirlisprig's exact Source use in this version.
- Iron's Spells: exact school attribute ids (for example, nature spell power) in the installed version.
- Serene Seasons: the exact API class and method names in the installed jar, crop tag names, and current config values in the pack.
- Mystical Agriculture: the 1.20.1 farmland bonus numbers and growth accelerator behaviour (the guide I read is for a newer version).
- Ice and Fire: dragonsteel set stats and on-hit elemental effects in the installed version.
- Book of Dragons: confirm it uses AzureLib in the pack's version, and which animation library our other custom mods use.
- AzureLib pose-modifier API: available in the 1.20.1 AzureLib version, or only in newer ones.
- Sonniss licence: whether shipping raw `.ogg` files inside a public mod jar is allowed. Read the actual licence, or avoid it.
