# Adventures of Fairytale

A Forge 1.20.1 adventure modpack (Forge 47.4.28, 338 CurseForge mods, 12 GB RAM recommended) with its own bosses:
**The Ancient Gatekeeper** (guards the End portal), **The Gate Knight**, and **The Withered Sentinel** (guards newly lit Nether portals), plus three mods of our own: **Mystical Bees**, **AOF: Buddies and Bosses** and **AOF: Storage and Industry**.

## Play it
- **New install:** download the newest pack from **[Releases → Pack: main](https://github.com/popcorndaddy/adventure-of-fairytales/releases/tag/pack-main)** (it's rebuilt automatically every time `main` changes), or grab `Adventures-of-Fairytale-1.25.0.zip` from the file list above. Then in the CurseForge app use **Minecraft > Create Custom Profile > Import** and pick the zip (don't unzip it). Give it 10-12 GB of RAM.
- **Keep an existing install up to date:** run **Update Pack.bat** in the instance folder, then restart Minecraft. It copies everything in `overrides/` (scripts, configs, and our own mod jars in `overrides/mods/`) and replaces older versions of our mods.

To play together, use World Host (included) or a LAN world.

> The zip is meant to be imported. It can't be published publicly on CurseForge as-is, because CurseForge only allows mods hosted on CurseForge inside public packs.

## New in 1.29.0
**Storage & Industry 1.16.0: Blueprints and the second test list.**
- **Blueprints:** a Blueprint Table, a Blueprint Quill and a Builder's Stake. A Rune Core builds a blueprinted building block by block from its own storage, and 15 ready-made buildings can be found or made, from a Settler's Cottage to a Castle Keep.
- **Rune Core:** the Core holds the items itself and its gems only add room. A broken Core keeps everything in its item, and gems redden as it fills. Up to 8 extra Core Pylons anywhere in range join it. The screen is drawn larger, and the build outline is more see-through and places where it shows.
- **Arcane Quarry:** no more skipped blocks (a stop goes back to the first unfinished block, and it waits for unloaded chunks). A thin white outline, Show Area while it runs, start and stop sounds, idle pickaxes spread over the pillars, and a new Pickaxe Upgrade. Plenty and Mending Sigils bind to the Quarry Controller.
- **Resonance:** the Attuner's glass tub shows its Raw Resonance filling, the Attuner sends a stream of light to its Cell, and crystals fade in six steps as they're drawn. The Spectacles show through any block.
- **Assembler:** ingredients float in from the Core or chests before each part. Type the amount (1 to 100). The recipe grid only shows the recipe. Its animation no longer resets.
- Also: every block breaks into proper material particles, pop-ups in a dark achievement style, one chute in the middle of a double chest, Jade shows a Drive Belt you look at, and upgrade icons sit centred on their badges.

## New in 1.28.0
**Storage & Industry 1.15.0: fixes from the first play test.**
- Sorting by kind now takes everything of a kind: all wooden blocks and sticks, all stone blocks, and a new farm group for seeds and crops.
- Pipes no longer get stuck behind an item with nowhere to go, and a double chest works as one chest from either half.
- Items thrown onto a Conveyor Belt ride it, and hitting a Drive Belt takes it down. A chest's Item Filter is one plate under the latch.
- The Water Wheel goes on the water's surface. The Extractor shows a violet thread to each crystal. The Quarry starts with 3 pickaxes and gets 2 more per Speed Upgrade.
- The Mixing Vat works out the brewing order from everything thrown in, and a pot hung on chains stays hung over a campfire.
- Brighter magic glows, beams and item trails. The Rune Core's outline sits on the ground and is easier to build through, and the Rune Table shows where its pedestals go.
- The journal has icons on all 10 tabs, and each sigil has its own entry.

**Mystical Bees 1.6.0: the Nectar Still.**
- The Nectar Still turns honey and essence into 10 tonics, which you can make splash with gunpowder. It works with hoppers and piped honey.
- New Frost Ward and Hush effects.
- Optional extras with other mods: Create pressing for our combs, Serene Seasons shifting the bees' climate, Farmer's Delight foods (Ember-Glazed Ham, Honey Cake Slice), Hexerei herbs and wax, and Tinkers' Stormcharged and Soul Siphon traits.
- Fixes from the play test: Charge and Souls show as a bar in the set weapon's hotbar slot, better first-person sizes for the Tempest Spear and Soul Scythe, a quieter Raise Swarm, and ghost bees that always find a target.

## New in 1.27.0
**Storage & Industry 1.14.0: the walkthrough changes.**
- Machines push finished items into a touching pipe or container by themselves (a hopper button on the screens turns this off), so the Output upgrade is gone. Only the Hearth Smelter and the Ember Generator (the old Ember Boiler) have screens now.
- The Crusher, Sifter and Crucible take items you throw on top and no longer burn fuel: they run on a generator's heat or on rotation. The Hand Crank turns at 75% speed, and the Water Wheel powers any machine.
- The Crusher has a 35% chance of a second crushed ore. Sifting gives more nuggets plus finds, and there are alloys for Create, Tinkers and Thermal metals when those mods are installed.
- The Transfer Arm is gone. Belts drop items into labelled chests beside them and pick forks by label, and Assemblers find idle machines within 24 blocks by themselves.
- The Spectacles show Resonance crystals through stone. Geodes are bigger, and budding Resonance never dies. The Attuner is one block. New Gathering, Plenty and Mending sigils replace the Reach Sigil.
- The Rune Core sorts into labelled and filtered chests, leaves wrench-kept chests alone, keeps its area loaded while awake (up to 25 chunks), and shows a see-through build outline while you hold it.
- The Arcane Quarry is placed controller-first, with typed sizes, a Down/Up/Ahead dig setting, an ignore list, and gentler pickaxe wear (1 durability per 6 blocks; Mending pickaxes mend from its experience).
- The guide book is rewritten into 10 topic tabs, and JEI has pages for the magic chapters.

## New in 1.26.0
**Storage & Industry 1.13.0: the magic side.** A Mixing Vat (a witch's cauldron that brews like a brewing stand and dyes in bulk, sitting on a campfire or hanging from chains), the Reclaimer (an anvil whose floating hammer takes worn gear apart), the Sorting Station, broad Item Filters and chest filters, and a smoother Assembler, Transfer Arm (now carries 16) and conveyor. Then the Resonance chapters: Resonance pockets underground, the Singing Stone, a Resonance Compass and the Inspector's Spectacles (a Curios slot if Curios is installed), the Extractor, Attuner and Resonance Cells. The Rune Table makes Runesteel and sigils (Kindling, Reach, Glean, Wisdom). The Rune Core is a built multiblock with pylon gems, Wisp Lanterns and Storage and Craft tabs; Assemblers in its range use its storage. The Arcane Quarry has a controller block with a simple screen and four pillars. Tanks hold any liquid, including liquid experience. The Scrying Orb links to a Core and opens it from anywhere.

**Mystical Bees 1.5.0: a full bee family.** Thirteen species on Productive Bees' own model: the Meadow Bee; Bloom, Glow, Frost, Gale and Thunder Bees in the Overworld; Cinder, Ember, Grave and Echo Bees in the Nether and dark places; Rime and Moon Bees, with full-moon Moon hives; and the Ancient Bee, revived from Ancient Amber you brush out of suspicious blocks. Wild nests, climate comfort, rare combinations and look-alikes. Botany adds four hybrid crops with their own pollen and beeswax building blocks. Equipment adds the Stormforged and Soulforged sets with Charge and Souls, made at the Hive Altar. Heirloom Seeds (from Ancient Nectar) plant Thriving for twice as long and come back when the crop is broken. Field Notes lore pages turn up in structure chests. Mystical Bees 1.5.0 can't join a server running an older version.

## New in 1.25.0
**Mystical Bees 1.3.0: the living garden.** Bees now tend your crops. Two bee visits (or one from the crop's own bee) make a Mystical Agriculture crop Thriving for 10 minutes, twice as long with three or more kinds of crop nearby. Thriving crops can grow an extra stage and sometimes drop an extra essence, and a purple shimmer shows which ones are Thriving. Wheat, carrots, potatoes, beetroot, melons and pumpkins grow faster after bee visits too. Jade shows each crop's state.

**The Garden Post replaces the Cross Stake.** It's a 3-block-tall post that holds one charm, and the charm works on crops in a 7x7 area around it. The Honeycomb Wreath gives extra growth, the Bloom Bundle makes Thriving last longer, the essence charms add essence at harvest, and hybrid pollen makes its own cross more likely. Hybrid flowers now come from crossing: a bee that visits two different Thriving crops side by side can leave a hybrid seed between them. Old Cross Stakes turn into Garden Posts, and the Thunder Bell is gone (old ones turn into bells). Mystical Bees 1.3.0 can't join a server running an older version.

**New crate screen.** Storage & Industry 1.4.0. The crate screen grows to fit the crate instead of scrolling. It has a search box (type @ and a mod name to search by mod), a Sort button with four modes (Name, Mod, Count, Tags), and Take out and Put in buttons (hold Shift to move everything). The upgrade slots sit in an Upgrades tab on the left, on the machines too. The crate lid now opens while you have the crate open, like a chest, and its top is no longer dark under a light.

**Adventure Book:** a Map of Elderwyn page that fills in as story bosses fall.

## New in 1.24.1
**The Hearth Smelter has a real furnace mouth.** Storage & Industry 1.3.5. The front of every smelter now has an arched firebox with a grate, and a fire flickers behind the grate while it works. The rest of the machine looks the same as before. Run Update Pack.bat to get it.

## New in 1.24.0
**A new look for the Adventure Book.** Buddies & Bosses 1.32.0. The Adventure Book and the Mystical Bees Field Guide now open in our own book screen, with side tabs and a clearer reading font. The Adventure Book has 13 chapters, a page for every story boss in route order (where to find it, how the fight starts and what it drops toward the Crown), pages for our own mobs and bosses, and a Book of Dragons section with a page for each tamable dragon. To get the old Patchouli book back, set `classicBook=true` in `config/aof_books.properties`.

**Redesigns.** The Traveler's Staff has a new recipe: leaves, an emerald, two gold nuggets and two sticks. Bramble's Courier Horn has a new icon: a goat horn with his two copper bells on a gold chain. Mystical Bees 1.1.6 has new textures for the Stormforged Plate, Storm Charge, Storm Core, Royal Seal, Crown Sigil and Thunder Bell.

**Storage & Industry 1.3.4.** Sorting Crates have a new design built around their lid: it pops open with a click when items arrive, and its latch flips. With something on top, like a backpack, the lid only rattles, so nothing clips through. Crates touching a machine now feed it ingredients and fuel and collect what it makes (1, 2, 4 or 6 machines by crate tier). Machines wear in: after 500, 5,000 and 25,000 items made they work 5% faster each time, and they keep that when broken and placed again. New sounds for the press, the crate lid and the Tuning Fork, and new item and ore textures.

## New in 1.23.1
**The Cave Dweller, cleaned up.** Buddies & Bosses 1.31.2. He's rebuilt as a proper Blockbench model: whole-pixel blocks on the Minecraft grid, no tilted pieces, 852 clean blocks instead of thousands of little chunks, and a sharp pixel-art texture in his own colours. His mouth, teeth, claws and back spikes are all still there, and his eyes still glow. Same size, same animations, same fight. His GeckoLib Blockbench project is `dev/cave_dweller/cave_dweller_geckolib.bbmodel`.

## New in 1.23.0
**Leafy has a mind of his own.** Buddies & Bosses 1.31.1. Leafy now has moods, and his face and body show them: he can be happy, sad, nervous, curious or sleepy. He remembers who has been kind to him, learns what he likes, and grows braver around friends. He hides when he's truly scared, not at every noise. The Cave Dweller now warns you before it drives you out, and the Gate Knight remembers who has challenged it. The new Book of Creatures describes every creature, with search and filters.

**Simple storage with Leafy.** Sneak and use the Traveler's Staff on a chest to mark it for Leafy; marked chests show a thin white outline while you hold the staff. Everyone on the server shares the same marks. Sneak and use the staff in the air to open the Storage Ledger: your chests and what each is for on the left, and what Leafy has learned on the right, with buttons to rename, unmark, set what a chest is for, or make him forget something. Leafy sorts like a player would: things go with their own kind, then with whatever they're most like (bamboo goes with the plants), and an empty chest is his last resort. Anything he can't place waits in the Sorting Crate, he tells nearby players, and the crate's last gauge lamp breathes amber until it's sorted. He also leans into chests properly when he works.

**Storage & Industry 1.2.0.** The Mechanical Press now stamps with weight: the head drops, lands with a shudder and lifts again, and its gear spins up and coasts down. The Hearth Smelter's gear turns while it works, and crate lids pop open when something is delivered. Hold a Tuning Fork to see every Moonsilver crate nearby, and lines linking the crates that share a channel. JEI has new information pages: where to find Emberstone and Moonsilver ore, what each press die makes, how to make Ember Charge, and what each upgrade does. A new settings file, `config/aof_industry-client.toml`, can turn down the extra machine motion on slower computers.

## New in 1.22.7
**Fixed: "Connection Lost … because "player" is null" when joining a world.** Buddies & Bosses 1.27.5. Two helper libraries other mods use to send data (Resourceful Lib and Platform) could pass that data on a split second before your player existed, which crashed the connection. Bigger worlds lost that race more often. Buddies now holds any such data until your player exists, then passes it on, so joining no longer fails.

## New in 1.22.6
**The Cave Dweller is switched off for now.** Buddies & Bosses 1.27.4. It no longer spawns on its own anywhere (not naturally, not in new chunks, not from spawners or structures) until its model and textures are reworked. Nothing of it was removed: it, its spawn egg and `/summon` still work for testing.

## New in 1.22.5
**Bosses take your knights seriously, and Leafy knows a boss when he sees one.** Buddies & Bosses 1.27.3.
- Bosses now treat hired knights the way they treat players. Twice a second a boss weighs everyone fighting it, players and hired knights alike, by how much damage they've done to it lately and how close they are, and goes after the biggest threat. It won't flip back and forth: the one it's already fighting gets an edge, and it changes targets at most every 3 seconds.
- Hired knights now attack bosses too (before, they only went for ordinary monsters).
- Leafy hides from bosses. Many bosses aren't "monsters" as far as the game is concerned, so he didn't notice them; now he watches for them from further off, since they're big.

## New in 1.22.4
**Screen fixes.** Storage and Industry 1.1.3. The bigger Hearth Smelters' screens no longer overlap: the down arrows stop short of the output slots, the seven columns have room between them, and the lane count moved to the Inventory line. The Sorting Crate screen no longer shows a stray strip of slot edges above the green row.

## New in 1.22.3
**JEI and the Adventure Book now cover Storage and Industry.** Storage and Industry 1.1.2, Buddies & Bosses 1.27.2.
- **JEI:** the Mechanical Press has its own recipe tab (inputs, die, result and time), and every press and smelter tier shows up as a place to make its recipes. Each ink colour is its own item, the ink, glow ink and stamp-inking recipes appear as examples, and so does dyeing the Tuning Fork. Crates, the fork, Reach and Speed, the smelters, the presses, the Stamp and ink all have info pages (press U on them).
- **Adventure Book:** a new chapter, Storage and Industry: the new metals, the Mechanical Press and its dies, the Hearth Smelter, bigger machines (tiers), upgrades, Sorting Crates, crate channels, and keeping Leafy out with the Stamp, with the crafting recipes on the pages.

## New in 1.22.2
**The Cave Dweller, rebuilt.** Buddies & Bosses 1.27.1. He's rebuilt from scratch to match his Meshy model: the mouth is open all the way down his throat again, his fingers, claws and teeth are their real thickness instead of fat lumps, the holes are gone and his texture is twice as sharp. His eyes now glow white inside their purple rims. Same size, same animations, same fight.

## New in 1.22.1
**Rivets on every machine.** Storage and Industry 1.1.1. The Hearth Smelter and Mechanical Press, in all four tiers, now have round-headed rivets on their trim in their own metal (brass, iron, emberbrass, moonsilver), so the whole family matches the crates.

## New in 1.22.0
**Tiers for the Sorting Crate, the Hearth Smelter and the Mechanical Press, plus the Stamp.** Storage and Industry 1.1.0, Buddies & Bosses 1.27.0.
- **Four crate tiers: Wooden, Iron-bound, Emberbrass, Moonsilver.** Each holds more (54, 81, 108, 135 slots) and has more room for upgrades (1 to 4). Craft the next tier with the old crate in the middle; it keeps its upgrades, but empty it first, because its items drop when you break it.
- **Each tier does something new.** Iron-bound crates that touch become one depot: when one fills up, the rest goes into the next. Emberbrass crates pick up dropped items within 4 blocks. Moonsilver crates share their inventory with every Moonsilver crate on the same channel, wherever it is in that dimension.
- **Channels come from the Moonsilver Tuning Fork.** Dye each prong in a crafting grid (water washes it off), then right-click a crate with it. Red/blue and blue/red are different channels; the two colours show as gems on the crate's lid. Sneak-right-click takes a crate off its channel.
- **Crate upgrades:** the machines' **Speed** upgrade works in crates too, and the new **Reach** upgrade widens an Emberbrass crate's pickup by 4 blocks each.
- **Smelter and press tiers, Mekanism-style.** The Hearth Smelter goes from 1 lane to 3, 5 and 7; the press presses 1, 3, 5 or 7 items per stroke (each item still wears the die and burns its own fuel). The Parallel upgrade is gone: tiers do that job now.
- **Leafy reaches further and remembers your crate.** He now looks 32 blocks around and 10 up or down. Right-click a crate with his staff and he'll fetch from it wherever it is, as long as it's loaded.
- **The Stamp keeps Leafy out of a chest.** Make ink from an ink sac, a dye and a glass bottle (add a glow ink sac for ink that glows), ink a stamp in a crafting grid, then right-click any chest, barrel or modded container. A small mark appears exactly where you clicked, and Leafy won't touch that container. One inking lasts 64 stamps; sneak-right-click wipes a mark off.

## New in 1.21.0
**AOF: Storage and Industry 1.0.0, our own tech mod: fire-powered machines, two new ores and upgrades.** Buddies & Bosses 1.26.0.
- **Emberstone** glows deep underground, mostly in deepslate, about as rare as gold. Crush it in the Mechanical Press into ember dust, then press the dust with coal into **Ember Charges**, a fuel that burns fifteen times longer than coal.
- **Moonsilver** shows up only high in the mountains. Smelt it into ingots for springs, wire and plates.
- **The Mechanical Press** crushes, stamps and alloys. Put a die in (crushing, plate, gear or wire) or leave it empty to alloy: copper, gold and ember dust make **Emberbrass**. It never doubles ores.
- **The Hearth Smelter** starts out as a plain furnace. Open the upgrade tab on its side and add **Speed** (faster, hungrier), **Parallel** (up to five lanes at once), **Efficiency** (fuel lasts longer) and **Auto-output** (pushes results into a chest next to it). The press takes Speed, Efficiency and Auto-output too.
- Both machines burn any furnace fuel and work with hoppers like a furnace: inputs on top, fuel on the sides, results underneath.
- **The Sorting Crate moved into Storage and Industry.** Crates already in your world switch over by themselves with everything still inside, and Leafy works with them exactly as before.

## New in 1.20.0
**Leafy Travelers become proper quartermasters.** Buddies & Bosses 1.25.0.
- **New: the Sorting Crate.** Dump a trip's haul into it (by hand, by right-clicking it with your backpack, or by setting your backpack on top) and a Leafy in Organize mode puts everything away. Craft it from a chest, four planks and four leaves.
- **He sorts by real categories:** blocks, workstations, lighting and decoration, redstone and transport, ores and minerals, gems, books and spells, weapons, armor, tools, trinkets, food, farming, potions and misc. If a category has no chest, the item goes to the closest sensible one (gems with minerals, torches with blocks...), and never into a random chest.
- **When he isn't sure, he asks.** Anything he can't place waits in the crate's green bottom row. Put it in the right chest yourself and he'll remember for good. Move something he put away and he'll learn that too. Nothing already in your chests counts as a lesson, so your existing mess won't confuse him. `/leafy forget <item>` or `/leafy forget all` clears what he's learned.
- **About three times faster** on messy storage, without speeding up his animations: he fills his pack before delivering, plans his route, and no longer gets stuck in front of chests.

## New in 1.19.4
- **Leafy Travelers keep organizing when you're away.** He used to sit down and stop whenever his owner logged off or went to another dimension. Now he only sits when told to Stay.
- **Better sorting.** String, fish and Create parts no longer end up in the trinkets chest, and sticks stay with your other materials.
- **Item frames label chests.** Hang one on a chest to say what it's for; a following Leafy will also unpack into chests labelled this way, including ones placed before he started keeping track.
- The Sorting Charm and Traveler's Staff tooltips now describe what he really does. Buddies & Bosses 1.24.4.

## New in 1.19.3
- **The Cave Dweller now uses popcorndaddy's v2 Meshy model.** It has a brighter, cleaner texture with bolder red flesh, clearer bone spikes and a sharper eye band, converted the same smooth way. Same pose, so all his animations, his 70 health and his rare cave-only spawning are unchanged. Buddies & Bosses 1.24.3.

## New in 1.19.2
- **The Cave Dweller is smoother and cleaner.** His shape is smoothed, so there are no more jagged stair-steps or stray lumps on his limbs, spikes and back. His texture is anti-aliased: each pixel blends several samples of the Meshy model's colour instead of one, so it's far less noisy. He's also lighter to draw: about 3,900 blocks instead of 5,000. Buddies & Bosses 1.24.2.

## New in 1.19.1
- **The Cave Dweller now looks like his Meshy model.** Every block takes its colour straight from the model's own texture, as seen from that side, so the dark grey limbs, bone-white spikes, red flesh, the purple eye band and the rows of teeth are where they are on the original. The blocks are also finer (half a pixel), so claws, spikes and teeth stay thin. Buddies & Bosses 1.24.1.

## New in 1.19.0
- **A new monster: the Cave Dweller.** A skinless, many-eyed crawler with a huge maw full of teeth and glowing purple eyes, built from popcorndaddy's own Meshy model. It has 70 health and hits hard (9 damage) with a two-claw slam.
- **It only lives in caves, and it's very rare.** It spawns only underground in the Overworld: below y 40, out of sight of the sky, in the dark. Only a small share of spawn attempts even try, only 1 in 4 of those succeed, and never within 64 blocks of another Cave Dweller.
- **It's meant to scare you.** It twitches and gapes while idle and crawls on all fours. When it first spots you it rears up and screams, and everyone within 20 blocks is plunged into Darkness. Then it runs you down. When it dies it thrashes and collapses.
- A spawn egg is in the AOF: Buddies and Bosses creative tab. The Blockbench model is `dev/cave_dweller/cave_dweller.bbmodel`. Buddies & Bosses 1.24.0.

## New in 1.18.2
- **The Ancient Gatekeeper is down to 300 health** (was 1200), so the fight is shorter. He still enrages at half health.
- **His gravity well now drags you in even while you sprint away.** The pull is about 3 to 4 times stronger at the edge of its 16-block range and stronger still near him. Jumping, ender pearls or a heavy hit that staggers him are the ways out. Buddies & Bosses 1.23.3.
- A Gatekeeper that already appeared in a world before this update keeps his old health; one from a spawn egg or the End portal room gets the new 300.

## New in 1.18.1
- **/locate no longer freezes the game,** and all AOF structures can be found again. The new spacing check in 1.18.0 was so strict that almost every spot was turned down, and each spot it checked cost seconds of terrain sampling on the main thread. Spots are now checked cheapest-first (biome, then room around them, then a quick 25-point look at the slope), the full survey is capped at about 500 samples, and turned-down spots are remembered.
- Structures still keep clear of each other, dragon roosts and dens, villages, outposts, mansions and monuments, just without blocking everything else.
- Structure templates use about a fifth of the memory they did once loaded (roughly 120 MB less on a long session), which helps 6–8 GB setups.

## New in 1.18.0
A full pass over every structure after a walk-through:
- **Much rarer.** Castles are now thousands of blocks apart, the butterfly goddess is a once-in-a-long-while find, and sea ruins, the Feywood, remains and camps are all spaced far wider. None of them spawn on top of or right beside each other, or beside dragon roosts, villages, outposts or other mods' big structures.
- **Camps sit flat and whole.** Tents, pens and fires share one ground level, so nothing splits across terraces or sinks into a hill, and camps only pick fairly flat ground. The lantern post is gone from the middle of the tents. The stream camp's stream now rises from a mossy spring and runs into a reed pond instead of stopping dead at the edges.
- **Water behaves like water.** Water in a structure flows properly, and where a build cuts into a hillside next to a river or pond, a bank is left to hold the water instead of a hanging wall of it.
- **Castle wall-walks** have a full parapet on the outside and a rail on the inside. Tower windows are glazed instead of open holes, and arrow slits have iron bars.
- **Every room is lived in.** Empty floors, tower rooms and attics get storerooms, studies and workrooms, with barrels, bookshelves, hay, cobwebs and lumber in the attics and rubble and webs in the ruins. Flooded halls in the sea ruins get pots, pickles and coral. A path is always left clear, and some barrels hold a little everyday loot.
- **Doorways and walks are clear.** Lanterns and lamp posts no longer stand in doorways, on wall-walks or in narrow passages.
- **Far less gold and quartz.** Most gold, quartz and amethyst in the builds is swapped for look-alikes (honeycomb, white concrete, calcite, bone blocks), with a few accents left, so stripping a structure for its blocks isn't worth it. The goddess keeps her white stone.
- **Fences, walls and panes** connect to each other properly.
- **Leafy Travelers** turn up alone or in pairs, and never more than two near each other.

## New in 1.17.4
- Sea ruins now need deep enough water. Vel'Mara, the Drowned Cathedral and Pearlhollow could land on a shallow shelf, which left the Drowned King's throne hall high and dry above the waves. They now only generate where the sea covers them. Vel'Mara is a little more common to make up for it.

## New in 1.17.3
- Camps (knight, abandoned and deserter) now only spawn on fairly flat ground, so no more camps stepped down a steep hillside. Knight and abandoned camps no longer spawn in meadows.
- Book of Dragons: wild dragons spawn half as often, with fewer around at once (from 1.17.2).

## New in 1.17.1

- **Book of Dragons** (with its library, FAUNA Engine): the dragons of *How to Train Your Dragon* - Night Fury, Nadder, Gronckle, Monstrous Nightmare, Hideous Zippleback, Whispering Death, Skrill, Terrible Terrors and Speed Stingers - roam the wilds and hold territories. Tame them slowly (no armour, no weapon, the right food), fly them, and buy the Book of Dragons from the Hooligan trader who turns up once you first smelt iron. They live alongside Ice and Fire's dragons: Ice and Fire's are the monsters, these are the ones you can befriend. Update Pack.bat downloads both mods if your instance doesn't have them.
- Book of Dragons' dragons don't burn or break blocks (the mod's own default, kept), and there are about half as many about at once as the mod's default, appearing half as often, so they share the wilds with Ice and Fire's dragons instead of crowding them.

## New in 1.17.0

- **The Gatekeeper moved into Buddies and Bosses.** *AOF: The Gatekeeper* is no longer a separate mod: popcorndaddy's Ancient Gatekeeper (model, animations, textures, sounds, loot, the End portal seal) now lives in **AOF: Buddies and Bosses 1.22.0**, unchanged. Worlds where he already appeared keep him: his old ids are carried over to the new ones. Update Pack.bat moves the old `aof_gatekeeper` jar aside (into mods-replaced).

## New in 1.16.3

- **Your teammates show up again, through walls and at any distance.** The little head you used to see over a far-away friend came from FTB Chunks, which only draws it while its own minimap is on; FTB switches that minimap off by itself whenever another map mod is installed, so it stopped when JourneyMap came in. Xaero's Minimap now does the job: other players' heads are drawn in the world (through blocks, any distance) and on the minimap and world map. It's switched on by the host's pack settings (`everyone_tracks_everyone`), so whoever hosts the world needs this update.

## New in 1.16.2

- **Maps are back to Xaero's.** JourneyMap is gone; Xaero's Minimap, Xaero's World Map and the Waystones add-on (activated waystones appear as waypoints) are back, with the pack's old round-minimap settings. The world map opens with **M**.
- **FTB's map can't get in the way any more.** It was bound to M as well, which is why pressing M could open the FTB map instead. Its key is unbound, its minimap is off, its map button is gone from the FTB sidebar, and in your worlds its map and minimap are switched off entirely. Chunk claiming still works from the sidebar.
- **Updating an existing install:** run Update Pack.bat with Minecraft closed. It moves the JourneyMap jar aside (into mods-replaced), downloads Xaero's three mods from CurseForge, sets the new map keys and turns FTB's map off in your existing worlds. If the download is blocked, it says so: then add *Xaero's Minimap*, *Xaero's World Map* and *Xaero's Minimap & World Map - Waystones Compatibility* in the CurseForge app (or re-import the pack zip).

## New in 1.16.1

A full pass over every structure so they work the way they look (Buddies & Bosses 1.21.1):

- **Every bed is a proper bed.** Head and foot in line, the head against the wall, room to get in. The camps had beds lying sideways or cut in half; those are fixed everywhere, castles included.
- **Ladders, doors and chests behave.** Every ladder has something to cling to, every door has both halves and opens onto open floor (two doors in Feywood that opened into solid wood now have a passage behind them), every chest can be opened.
- **Nobody spawns inside a block.** Shopkeepers in the castles were standing in their own smokers and work tables; knights were inside walls. They now stand beside them.
- **Every sea ruin and camp has its own loot**, one table per kind of room (36 tables in all): divers' gear and charts to Vel'Mara in Pearlhollow, a hoard hidden inside the whale's skull, vestments and relics in the cathedral, the Drowned King's own hoard in the glass crown, armouries, cookhouses, a lord's box at the tourney, soldiers' boxes left on the siege graves, stolen goods in the deserters' stash.
- **People with work to do.** Pearlhollow's villagers each have their trade's work block at home, beds, and children about. The camps have cooks, fletchers, armourers, a fisherman at the jetty and a leatherworker by the drying racks. The deserters keep a cartographer in their cage.
- **The drowned have names now.** Father Aldous still keeps his altar in the cathedral. Guards with tridents hold the King's Bridge and the palace stair in Vel'Mara, and the Drowned King himself is waiting on his throne. He is much tougher than an ordinary drowned.
- **Fuller rooms.** Furnished floors in every Vel'Mara house, bedrooms and work rooms in the reef houses, tables, stools, rugs and armour stands in the pavilions, bunks in the fort's barracks, an armoury lean-to, a cook's stall at the tourney.
- In flooded ruins, fences, lanterns, ladders and coral are properly underwater (waterlogged) instead of sitting in little dry pockets.

## New in 1.16.0

The sea ruins and the camps are rebuilt from scratch, each with its own look (Buddies & Bosses 1.21.0):

- **Pearlhollow (the Tide Village)** is now a reef town on a coral shelf. Spiral conch-shell towers striped pink and white, scallop houses with ribbed roofs, a pearl market under striped canopies, kelp terraces down the slope, a whale-bone gate, and a conduit spire with a full 42-block frame, so you can breathe across the whole town. Every house keeps its own air behind its door.
- **The Drowned Cathedral** is now pale stone and green copper, and broken: the crossing has fallen in, the nave has slid nose-down into a crack in the seabed and leans to one side, the choir tips the other way, and sand has drifted in through the west door.
- **Vel'Mara (the Great City)** now sits on the lip of a glowing trench. About 85 tall prismarine houses with dark, gold and copper domes (many broken), the King's Bridge between four statues of the Drowned King, a bridge broken in the middle, an aqueduct across everything, and the palace on its terraces with the glass crown on its roof. The crown still holds air, and the gold throne.
- **Knight camps** come in three kinds: a tourney field (the lists, a stand for the watchers, a row of heraldic pavilions), a road fort (palisade, gate tower, watchtower with a brazier, archery range), and a camp either side of a stream.
- **The abandoned camp** is an old siege camp gone to meadow: a wrecked trebuchet, fallen pavilions, the trench, rows of graves.
- **The deserters' camp** is a hideout in a horseshoe of rock: platforms and ladders, a rope bridge across the mouth, a lookout nest, a stolen wagon, and someone locked in a cage.
- New and rewritten journals for these places.

## New in 1.15.2

- **Knights use their shields properly.** They raise the shield just after each swing and lower it to strike again, walk in behind it toward archers, throw it up when an arrow or fireball is flying at them, and cover against a creeper about to blow. A blocked hit is stopped from the front exactly like a player's block (shield sound and knockback included), blocking wears the shield down, and an axe knocks it aside for five seconds. The shield arm is posed raised while blocking. They never block while drawing a bow or eating.
- Buddies & Bosses 1.20.1.

## New in 1.15.1

- **Sworn knights fight and travel more like players.** They walk and jog after you instead of standing still and teleporting (they only catch up by teleport if you're more than 32 blocks ahead, or they can't find a path). Hand them a bow or crossbow and they keep their distance, draw, wind and loose arrows, with the right arm poses. Hand or throw them food and they pack it away (up to 64), then put their shield away and eat when they're badly hurt, healing by how filling the food is. Guards walk back to their posts properly too.
- Lore books are rarer again: about one chest in twenty-five. Each castle city keeps its journals in two houses.
- Buddies & Bosses 1.20.0.

## New in 1.15.0

- **Twenty-two new journals to find.** Ten join the lore books in chests all over the world: Elena Ashby's kitchen book, Wren's drawing book, the river-quarter healer's daybook, a vault guard's statement from Midwinter night, a soldier's letters from the Greywatch pass, the card tied to Bramble's satchel, the oath-roll of the knight who became the Underworld Knight, Ottoline Brask's notes after Midwinter, a letter said to be Maren's own, and a caravan master's warning about the worm.
- **Every castle city has two journals of its own**, hidden in two of its houses: the Kingsreach bell-ringer and baker, the Highspire astronomer and the boy who cut the summit stair, Ironhold's commander and a young recruit, Grimfang's ferryman and its last lord's confession, a Hollowmere fisherwife and skald, and Thornwatch's last captain and a child's note left in a wall.
- Verse in the books keeps its line breaks.
- The existing books and Apollo's pages were checked against each other; names, ages and dates all agree.
- Buddies & Bosses 1.19.1.

## New in 1.14.0

The six castle cities are rebuilt from scratch, each with its own shape, landscape and character:
- **Kingsreach**, the royal capital: a broad terraced hill crowned by a wall that follows the hill's own outline, round towers with corbelled tops and slate cones, grey rock outcrops at its foot, a winding road up to the gatehouse, about 90 houses and shops, a market square, and on the hilltop knoll a cathedral with its bell tower and the keep. Wheat and flower fields all round.
- **Highspire**: a mountain castle. A gothic palace with a crown of copper needle spires on the summit cliff, a walled town of about 50 houses on the ledge below, switchback stairs.
- **Ironhold**: a long, flat fortress town behind square towers and a water moat, a bridge to the gate, a massive square keep with corner turrets and a great hall at its heart, nearly 100 houses.
- **Grimfang**: a black crag rising out of a lake, reached by a stone causeway; red spires on the summit, a town on the ledge.
- **Hollowmere**: a nordic town on a lakeshore with docks and fishermen, a mead hall and watchtowers on its hilltop.
- **Thornwatch**: a fallen hill town, its walls and houses broken off, overgrown with moss and cobwebs, haunted by deserters.
- Every city has walkable walls with doors into the towers, shops with their villagers, homes, lanterns and life. Not yet tested in-game. Buddies & Bosses 1.19.0.

## New in 1.13.2

- **Leafy sorts like a person now.** He works out what each chest is for (an item frame on it, or what most of it holds) and groups things into categories: weapons, armor, tools, enchanted books, gems, metals, potions, food, farming, mob drops, wood, stone and more. Loose gear and books go to the chest that holds their kind, never back where he found them; a chest that's already sorted is left alone. With the sorting charm he starts a new chest for a category that has none, using an empty chest nearby.
- Shaders are on by default again, using Complementary Reimagined at medium settings; the Medium profile keeps them on.
- Buddies & Bosses 1.18.1.

## New in 1.13.1

- **Runs better on weaker PCs out of the box:** shaders stay on, now Complementary Reimagined at medium settings instead of the much heavier Unbound; default render distance is 12 instead of 32, and the recommended memory is 8 GB instead of 12.
- **`Performance Profile.bat`** in the instance folder: pick Potato, Low, Medium or High and it sets render distance, graphics, particles, clouds, mipmaps, leaves, weather and shaders for you, backing up your old settings first (choose R to restore them).
- *Update Pack* no longer turns your shaders back on.
- See `PERFORMANCE.md` for the full audit, the Distant Horizons / SeedGen / Vulkan findings and memory advice.

## New in 1.13.0

- **The six castles are now whole walled cities** (Kingsreach, Highspire, Ironhold, Grimfang, Hollowmere, Thornwatch). Each has a raised citadel behind a towered curtain wall, reached by a monumental lantern-lit stair and a giant arched gate, with the palace hall, a soaring stacked donjon and a palace garden inside.
- Around it: a tree-lined promenade, broad avenues to four gatehouses, a ring road and lanes; open squares for the market (tiered fountain, coloured stalls), the cathedral, the inn and stable, and the drill yard (barracks, smithy, training ground).
- Dozens of two- and three-storey townhouses along the streets with gardens between them: shops below (bakery, butcher, smith, tailor, apothecary, scribe, grocer, florist, jeweler and more, each with its villager), homes above.
- Walkable town walls with stairs beside every gate and doorways into the towers; fields, farmhouses, windmills and pastures outside.
- Each city has its own stone, roofs, colours and furniture; Thornwatch is an overgrown fallen city. They are much rarer now and only appear in flat, open biomes.
- Not yet tested in-game. Buddies & Bosses 1.18.0.

## New in 1.12.0

- **Each castle has its own buildings and furniture style** (Fantasy's Furniture sets): Hollowmere is a nordic manor with a cottage, a lean-to forge and a market stall; Highspire is a royal seat with a fountain and stalls; Ironhold is a dunmer garrison with a stable (horses, hay, troughs), a barracks (bunks, chests, a fletcher), a forge and a training yard; Grimfang is a venthyr fortress with a chapel (pews, altar, lectern, chandeliers), a barracks and a smithy.
- **Kingsreach town rebuilt:** about two dozen hand-laid buildings, each door turned to the nearest road with a path to it: cottages that each house a trade (farmer, shepherd, fletcher, librarian, cartographer, mason, butcher, toolsmith, leatherworker), a smithy, a stable, a barracks, a two-storey tavern (bar, stools, tables, hearth, notice board, guest rooms upstairs) and a stone chapel.
- **Castle rooms use real furniture:** chairs, drawers, wardrobes, dressers, cushions, rugs, paintings, wall lights and chandeliers; the great hall table is set with food and drink and has a Farmer's Delight kitchen (stove, cooking pot, cutting board, cabinets, crates, hanging herbs); the library has reading tables with books and floating tomes; the armory has item shelves and lockboxes.
- Paved ways are three blocks wide, leaving room for the yard buildings. Chandeliers now hang from the ceiling instead of being skipped.
- Buddies & Bosses 1.17.0.

## New in 1.11.0

- **Castle interiors rebuilt by hand-laid plan:** the great hall has a long table with chairs and an aisle from the door, the lord's seat at the head, a kitchen corner and chandeliers; upper floors are a library (shelves along both walls, reading tables, lectern), bedrooms (beds with nightstands and lamps, chests, a runner) and an armory/barracks (blast furnace, grindstone, smithing table, anvil, fletching table, bunks, practice targets). Villagers find their job blocks.
- **Real staircases** join the floors, with a rail round each stairwell, instead of corner ladders.
- **Working courtyards:** paved ways from the gates to the doors, a well, market stalls, a training yard with dummies and targets, a cart, hay and stores, flower beds, benches and lamp posts.
- **Fixes:** flags sit on top of their poles; spire cores no longer poke into rooms; house roofs have no gap along the ridge; portcullis bars join up; ladders run through to the floor above; the random decoration pass is gone. Roads and courtyard paving are kept, whole towns are levelled to their ground, and grass left floating on cut-away hills is cleared.
- Buddies & Bosses 1.16.0.

## New in 1.10.1

- Fixes a crash when a camp or other structure generated (Buddies & Bosses 1.15.1). If a structure ever fails to generate now, it's skipped and logged instead of crashing the game.

## New in 1.10.0

- **Structures follow the land.** Every custom structure is now placed by our own code instead of as one rigid block: each building, tree or skeleton stands at the real ground height under it, the land is built up or cut down in a gentle slope around it using the local ground (red sand and terracotta in badlands, grass in meadows, snow in the north), and flowers and paths lie on the natural ground. No more floating slabs, cliffs or pits.
- **Kingsreach crash fixed for good:** structure mobs are placed by the same code, so they can't land in a chunk that isn't loaded yet.
- Buddies & Bosses 1.15.0.

## New in 1.9.4

- **Working castle gates:** every castle gate has a real portcullis on a Create rope pulley. Climb the ladder inside the gatehouse to the roof and turn the hand crank beside the pulley to lower the gate; sneak and turn it to raise it again.
- **Furnished interiors:** rooms in the castles, Feywood and the camps now get rugs, chandeliers or wall lanterns where they're dark, and furniture along the walls by room type (libraries with bookshelves, lounges with chairs and side tables with candles or flowers, studies with desks, storerooms with barrels, drawers and pots), plus potted plants in corners. Doorways, ladders, stairs and beds are kept clear.
- **Details fixed, not removed:** loose lanterns now hang on chains from the nearest ceiling or stand on posts, dangling chains reach up to their ceiling, vines cling to the wall beside them, and flowers settle onto the ground.
- Buddies & Bosses 1.14.4.

## New in 1.9.3

- **Crash fix:** generating Kingsreach (and any structure with villagers or guards in it) could crash the game. Structure mobs now appear a moment after the chunk loads instead of during world generation.
- **Structures blend into the land:** every land structure (castles, Feywood, camps, dragon and titan remains, the Butterfly Goddess) now sits at ground level. The land slopes up to meet it instead of being cut into cliffs and flat slabs, and the ground sheet's edges taper into the surrounding terrain.
- **Tidy details:** vines, chains, lanterns and glow lichen that weren't attached to anything were removed or reattached.
- **Castle gates:** the broken-looking portcullis and its Create gears are now a raised iron portcullis over an open archway.
- The castle keep's loot chest works again (it referenced an Epic Knights item that doesn't exist).
- Buddies & Bosses 1.14.3.

## New in 1.9.2

- **Wild butterflies:** butterflies now spawn in the daytime over grass and flowers in flowery biomes. They're most common in flower forests, meadows, sunflower plains and cherry groves, plus the Biomes O' Plenty and Oh The Biomes We've Gone equivalents. They're less common in plains, forests and jungles.
- **Nine colours:** purple, blue, monarch orange, yellow, pink, red, emerald, cyan and white. Each wild or egg-spawned butterfly rolls a random colour, and its shimmer trail matches. There's still a single spawn egg.
- Wild butterflies despawn like bats when you leave. The Butterfly Goddess garden's butterflies stay purple and never despawn.
- Buddies & Bosses 1.14.2.

## New in 1.9.1

- **Knight names:** every knight now gets a name built from a title, one of 72 first names and sometimes a house or an epithet, such as "Captain Leofric of Ravenmoor" or "Sir Gawain the Steadfast". That's tens of thousands of combinations.
- **Guard names:** guards get their own titles, such as "Sentry Corwin" or "Watch-Captain Hugh of Ironvale".
- **Deserter names:** deserters get outlaw names, such as "Bran the Oathbreaker".
- Buddies & Bosses 1.14.1.

## New in 1.9.0

A pass over every structure:
- **Bodies:** every corpse is now a Realm RPG skeleton, chosen to fit the place: slain and pierced knights at the abandoned camp, mossy and vine-tangled in Thornwatch, dragon-burnt at the dragon, frozen in the snow, swimmers under the sea.
- **Lighting:** dark interiors are lit everywhere so mobs stop spawning inside. Underwater ones get sea lanterns set into the floor, including over a hundred across the Great City.
- **Terrain:** land structures now clear and fill the ground around themselves, so hills and trees stop cutting through them. Loose floating blocks are removed.
- **Castles:**
  - Every tower has a doorway, every wall has ladders up to the wall-walk, and house doors have a clear step outside.
  - Keeps have real rooms: a dining hall with long tables and chairs, a library with bookshelves, a globe and an hourglass, bedrooms with drawers, and storerooms. All of it uses Macaw's furniture and Supplementaries.
  - Flags now attach to the spire tips.
- **Butterfly Goddess:** a new carved face, and she now stands on her pedestal.
- **Dragon remains:** the skull is scaled down and the arms, legs and claws are thicker, so it's in proportion.
- **Feywood Village:** the rope bridges are continuous, walkable decks that reach both landings.
- **Knight camps:** a proper covered wagon with spoked wheels, canvas hoops and a load.
- Buddies & Bosses 1.14.0.

## New in 1.8.1

- Fixed a crash when creating a world: the castles' structure reach was over Minecraft's limit.
- Buddies & Bosses 1.13.1.

## New in 1.8.0

- **Six castles**, each on its own rocky hill:
  - **Hollowmere:** a hilltop keep with orange spires.
  - **Thornwatch:** an overgrown ruin, haunted by skeletons and deserters.
  - **Highspire:** a white fairytale castle with blue spires.
  - **Ironhold:** a green-roofed royal castle with stables, a smithy and a training yard.
  - **Grimfang:** a dark fortress under siege, with the deserters' camp below.
  - **Kingsreach:** a walled castle-town of about 35 houses climbing to a castle on the hill, with a market, a church, a tavern, a river dock, farms and a windmill with Create sails.
- **Every castle except the ruin is lived in:**
  - Villagers work at their trades.
  - Guards hold the walls and gates, and errant knights hand out bounties.
  - Sworn swords can be hired.
  - Kingsreach also has children, cats and iron golems.
- **The gatehouses:** iron portcullises raised by Create gear mechanisms, with grand stairways up the hill.
- **Finding them:** `/locate structure #aof_buddies:castles`, or a single castle such as `aof_buddies:kingsreach`.
- Buddies & Bosses 1.13.0.

## New in 1.7.1

- **The Butterfly Goddess.** A rare garden in cherry groves, flower forests and meadows:
  - **The statue:** a sculpted marble goddess with butterfly wings and a staff topped with a glowing amethyst butterfly.
  - **The pedestal:** a butterfly mosaic and a dedication plaque.
  - **The garden:** a reflecting pool, purple flowers, cherry trees, and paths that glow at night.
  - **Finding it:** `/locate structure aof_buddies:butterfly_goddess`
- **Butterflies.** A new ambient creature: purple butterflies that flutter, glow softly at night and leave a faint shimmer. There's a spawn egg in the creative tab.
- Buddies & Bosses 1.12.0.

## New in 1.7.0

- **Vel'Mara: the Great City.** The drowned capital, the rarest structure in the pack, about 150 blocks across in deep oceans:
  - **The Palace Dome:** breathable inside, with the throne hall, the royal treasury and fountain gardens.
  - **The city:** marble avenues to four great gates watched by trident-bearing guardian statues, a canal ring with bridges, obelisks, an amphitheater, a step pyramid, an aqueduct, temples, the Great Library and packed ancient districts.
  - **Dangers:** towers held by the drowned.
  - **Breathing:** a conduit obelisk at the palace gate.
  - **Finding it:** `/locate structure aof_buddies:great_city`
- Buddies & Bosses 1.11.0.

## New in 1.6.1

- **Vel'Mara: the Drowned Cathedral.** A gothic cathedral that sank with the capital, rare in deep oceans:
  - **Outside:** bell towers, flying buttresses, rose windows and a fallen spire. The tallest spire may break the surface as a landmark.
  - **The nave:** flooded, with a fallen-in roof and kelp rising through the breaks.
  - **Treasure:** an altar hoard in the apse, and a crypt beneath guarded by the drowned.
  - **Finding it:** `/locate structure aof_buddies:drowned_cathedral`, or `#aof_buddies:velmara` for the nearest Vel'Mara structure of any kind.
- Fixed: the dragon remains and fallen titans would have dug pits into the ground around their edges.
- Buddies & Bosses 1.10.1.

## New in 1.6.0

- **Vel'Mara: the Tide Villages.** Glass-domed villages on the deep-ocean floor:
  - **Getting in:** swim to the door in the glass. Water can't follow you through it, so you step into dry air.
  - **The main dome:** a coral-coloured town of round houses, villagers, garden channels, sea lanterns and a lighthouse tower with the Tide Charter.
  - **More domes:** glass tunnels lead to a garden dome and a market dome.
  - **Outside:** a working conduit shrine lets you breathe in the water around the village, among coral reefs and kelp forests.
  - **Finding one:** `/locate structure aof_buddies:tide_village`
- Fixed: grass in every structure was placed as only the bottom half of tall grass. It's now short grass.
- Buddies & Bosses 1.10.0.

## New in 1.5.4

- **Fallen titans.** Rare remains of a giant that died on its back long ago, in forests, taiga and plains, with desert and snowbound versions:
  - a huge skull rolled upright, with a den inside guarded by skeletons (in through the gap in its teeth)
  - a ribcage arching up like a cathedral
  - one hand still reaching for the sky
  - its bronze sword, gone green, driven into the earth, with a pilgrim's shrine at its foot
- Fixed: the Feywood Village cellar spawner no longer leaves a stray cave spider stuck inside it.
- **Finding structures.** Every structure can be found with `/locate structure`:

  | Structure | Command |
  |---|---|
  | Feywood Village | `/locate structure aof_buddies:feywood_village` |
  | Knight camp | `/locate structure aof_buddies:knight_camp` |
  | Abandoned camp | `/locate structure aof_buddies:abandoned_camp` |
  | Deserter camp | `/locate structure aof_buddies:deserter_camp` |
  | Dragon remains (any version) | `/locate structure #aof_buddies:dragon_remains` |
  | Fallen titan (any version) | `/locate structure #aof_buddies:fallen_titan` |
  | Any camp | `/locate structure #aof_buddies:knight_camps` |
  | Tide Village | `/locate structure aof_buddies:tide_village` |
  | Drowned Cathedral | `/locate structure aof_buddies:drowned_cathedral` |
  | Great City of Vel'Mara | `/locate structure aof_buddies:great_city` |
  | Any castle | `/locate structure #aof_buddies:castles` |
  | Kingsreach (castle-town) | `/locate structure aof_buddies:kingsreach` |
  | Butterfly Goddess | `/locate structure aof_buddies:butterfly_goddess` |
  | Any Vel'Mara structure | `/locate structure #aof_buddies:velmara` |
  | Any of them | `/locate structure #aof_buddies:all` |

  The individual versions also work, such as `aof_buddies:dragon_desert` or `aof_buddies:titan_snowy`.
- Buddies & Bosses 1.9.2.

## New in 1.5.3

- **Dragon remains.** A rare ruin found in plains, meadows and savannas, with sun-bleached versions in deserts and badlands and snowbound versions in snowy plains and taiga. A slain dragon lies half-sunk in a hollow:
  - one wing still raised to the sky, with torn leather between the finger bones
  - a horned skull with its jaw open and the remains of its hoard inside
  - a ribcage you can walk through, with the heart chamber in the earth beneath it
  - the dragonslayer's remains, and his cold camp with a journal
- Buddies & Bosses 1.9.0.

## New in 1.5.2

- **Knights.** Knight camps now have people in them, all wearing Epic Knights armour:
  - **Errant knights** give out bounties: slay a number of a mob, or bring them supplies. Any errant knight pays out in emeralds and XP, with a chance of knightly gear. Type `/aofknight bounty` to check your progress.
  - **Sworn swords** can be hired for 16 emeralds. They follow you, defend you, and teleport to catch up.
    - Sneak and right-click one to make it hold a guard post. It returns to the post after fights and won't chase more than 16 blocks from it.
    - Hand it armour, a weapon or a shield, or throw the item at its feet, and it equips it. Death is permanent, and only the gear you gave it drops, never its own kit.
    - Talk to it and click **[Dismiss]** to release it. It gives back your gear and can be hired again.
  - **Deserters** hold the deserter camps and attack on sight.
- Buddies & Bosses 1.8.1.

## New in 1.5.1
- **Knight camps** in plains, meadows, forests, taiga and savanna: striped tents round a campfire, a captain's tent with a map table and orders on the lectern, a supply cart, training dummies, a smithing corner, a wheat plot and a horse pen (sometimes with horses, a cow or sheep).
- **Abandoned camps:** the same camp years on, rotted tents, cold fire, warriors' remains and the last journal entry.
- **Deserters' camps** in darker forests: black and red tents behind a log palisade, a cage, a saddled stolen warhorse and a stash of stolen goods.

## New in 1.5.0
- **Feywood Village**, a new rare structure in plains, meadows, flower forests and cherry groves: a giant tree ringed by three smaller ones, nine tree houses in five designs joined by rope bridges, a study hidden inside the great trunk, a root cellar below it and a lookout in the crown. Fourteen chests across four loot tiers, lore books on the lecterns, Leafy Travelers living on the decks.

## New in 1.4.6
- Xaero's Minimap ships with the pack's layout (a round minimap). Update Pack.bat puts it in place once; after that your own map settings are never overwritten.

## New in 1.4.5
- Combat ability cooldowns shortened again: Hunter's Mark 1 min, Frost Nova 75 s, Vanish 90 s, Second Wind and Rally 2 min. Bountiful Growth (10 min) and Prospector's Sense (5 min) stay long.

## New in 1.4.4
- Ability strength back to the original numbers (the long cooldowns stay): Second Wind 3 hearts + 5 s Regeneration; Rally 10 blocks, Resistance and 4 absorption hearts for 10 s; Hunter's Mark 48 blocks, +25% for 15 s; Bountiful Growth two stages within 7 blocks and grows up young animals; Prospector's Sense 11 blocks for 8 s; Vanish 6 s with Speed II.
- Recorded clips for Miner, Rogue and a new Ranger take.

## New in 1.4.3
- Frost Nova freezes enemies solid in a block of ice for 2 s (no moving or attacking), then slows them 2 s; frost rings, ice shards and a shatter when it breaks.
- Recorded in-game ability clips now play in the class screen preview (Human, Ranger and Farmer so far).

## New in 1.4.2
- Vanish now really hides you: nothing can target you for 4 s (attacking ends it early). Prospector's Sense reaches 11 blocks and Bountiful Growth 7; mined ores lose their glow at once.

## New in 1.4.1
- Ability balance: every ability is a little weaker and cooldowns run 3 to 10 minutes. The Mage's Blink is replaced by **Frost Nova**.

## New in 1.4.0
- **Signature abilities**, one per path, on the Path Ability key (Y by default, rebind under Controls > AOF: Buddies and Bosses):
  Human *Second Wind* (heal 2 hearts + Regeneration 4 s, 5 min), Knight *Rally* (Resistance and 2 absorption hearts for you and allies within 8 blocks for 8 s, 6 min),
  Ranger *Hunter's Mark* (target glows and takes 15% more damage for 10 s, up to 32 blocks, 3 min), Mage *Frost Nova* (hostiles within 5 blocks take 2 hearts, are frozen in ice 2 s and slowed 2 s, 4 min),
  Farmer *Bountiful Growth* (crops within 7 blocks grow one stage, 10 min), Miner *Prospector's Sense* (ores within 11 blocks glow through stone for 6 s, 5 min),
  Rogue *Vanish* (invisible and a little faster for 4 s, hunters lose you, 4 min).
- The class screen shows each ability with a looping in-game preview; the player only turns when dragged; the emblem stands still behind them.

## New in 1.3.3
- New pixel-art class emblems: a gold-rimmed shield in each path's colour (diamond, sword, arrow, star, wheat sheaf, pickaxe, moon).
- Your name above your head, in chat and in the player list now takes your path's colour.

## New in 1.3.2
- Class screen reworked: the player stands upright in their own skin (no armour or weapons, since every path starts empty-handed) with the path's emblem turning behind them. The stat bars are gone; each path now lists what it's best for, its strengths and its weaknesses.
- Xaero's World Map opens with M (J is the Realm RPG quest book). Minimap settings: ' (apostrophe); world map settings: ; (semicolon); new waypoint: . (period); waypoint list: , (comma). FTB Chunks' own map and minimap are switched off; its chunk claiming still works from the FTB sidebar.

## New in 1.3.1
- Fixed: the four Mystical Bees crops (Honeybloom, Stormbloom, Wardlace, Crownflower) had no models; a lore-book command failed to register.

## New in 1.3.0
- **Choose Your Path:** pick a class (Knight, Ranger, Mage, Farmer, Miner, Rogue or Human) on first join from a custom 3D selection screen. Your class badge shows next to your name. Change it later with a Tome of Rebirth.
- **Rewritten story:** new courier letters, the Chronicle of Elderwyn in the Adventure Book, and ten lore books hidden in structure chests.
- **Bramble's errands:** craft a Courier's Horn to call him. He turns in finished Realm RPG quests for you, and villages you protect from dragons and great beasts send thank-you letters with maps to nearby structures.
- **Named dragons:** wild Ice and Fire dragons get names and titles, like "Kharzul the Stormcrusher".
- **Stormforged gear:** reworked armor, bow and bell, plus new storm axe, shovel and shield, all with vanilla-style icons and effects.
- **The Gate Knight v3:** new model, shield blocks, dash and a stronger shove.
- **Map:** Xaero's Minimap and World Map (JourneyMap was dropped in 1.16.2). Plus Dynamic FPS, Canary, Noisiumed and spark for performance.
- **Cleanup:** leftover configs from removed mods are gone.

## The Ancient Gatekeeper
- Made by popcorndaddy. Part of **AOF: Buddies and Bosses** since 1.17.0 (he used to be his own mod, *AOF: The Gatekeeper*).
- **Where:** the first time you come near an End portal (vanilla stronghold frames or End Remastered's ancient portal frames), he appears dormant in front of it.
- **The seal:** while he lives, no eye can be placed in that portal's frames ("The Gatekeeper's seal holds").
- **The awakening:** come within 20 blocks (or strike him). His extra arms unfold, his head turns, his blade scrapes the stone throwing sparks, his eyes ignite, and he steps forward and roars. The boss bar appears.
- **The fight:** 1200 HP, heavy armor, about 6 blocks tall. He uses an overhead smash (ground shockwave), a 230° horizontal sweep, and a four-arm combo (right claw, left claw, rune fist, sword finisher). He blocks some projectiles, staggers on big hits, and enrages at half health (roar and knockback ring, then faster and stronger, dragging his sword).
- **Gravity well:** when you keep out of his sword reach (7-14 blocks away) he drives his blade into the floor and opens a swirling purple well. For 3 seconds everything within 16 blocks is dragged toward him in a spiral, with crushing damage near the core. Then it bursts, flinging everyone near him outward for heavy damage. Run, or stagger him with a big hit to break it. Cooldown about 19 s (13 s when enraged).
- **Reward:** netherite, diamonds, echo shards, a Totem of Undying and 400 XP. The portal's seal breaks for good. The pack's boss scripts share boss loot with everyone who fought.
- **Testing:** creative mode has an *Ancient Gatekeeper Spawn Egg*.

## The Gate Knight
- Part of **AOF: Buddies and Bosses**. An ancient dark knight, about 5.5 blocks tall, 600 HP, a little faster than a walking player.
- **Attacks:** a low sweep (~5 blocks), a stomp that heaves the ground up around him (~6 damage within 6 blocks), a two-handed dash (~10 blocks), a palm shockwave that throws you 5-6 blocks back, and a raised-sword guard that stops arrows from the front.
- **At half health** he kneels, invincible, while 9 wither skeletons rise around him. When every one is dead he stands, roars and burns brighter (faster, harder hitting).
- Magic does 15% damage; harmful potion effects don't take hold. He dies kneeling on his sword and crumbles to dust.
- **Spawn:** *Gate Knight Spawn Egg* (AOF: Buddies and Bosses tab) or `/summon aof_buddies:gate_knight`. Gate Knights in worlds made with the old `aof_gateknight` mod carry over.

## AOF: Buddies and Bosses
The pack's own characters and bosses in one mod (`aof_buddies`).
- **Bunny Courier:** a small companion (about 1.5 blocks tall with his ears). Tame him with carrots; right-click to make him sit or follow. *Bunny Courier Spawn Egg* in the mod's creative tab.
  - He's also Apollo's courier: when you earn a lost page, one runs in from a few blocks away, blows his horn, hands it over (that's when it returns to the Adventure Book) and runs off. Kill him and he drops a rabbit's foot, and another courier brings the page later.
- **Leafy Traveler:** a shy wanderer with a big pack, found in forests, taiga, plains, meadows and cherry groves. Sneak up to him and feed him sweet or glow berries to tame him (walk up normally and he hides in his pack).
  - Sneak + right-click with any Sophisticated Backpack to give it to him (empty hand takes it back); right-click to open it. His buckle and stitching change colour with the backpack's tier.
  - When a hostile mob gets within 3 blocks he crawls into his pack and can't be hurt until it's gone.
  - **Traveler's Staff** (two sticks, leaves, sweet berries): right-click him to switch between **Follow**, **Stay** and **Organize**. Organizing, he works the chests within 16 blocks of where you set him, moving every backpack item into the chest that already holds it. Vanilla chests, barrels and Sophisticated Storage all work, and several travelers can share one storage room.
  - **Sorting Charm** (gold nuggets, leaves, a comparator): give it to him and, while organizing, he tidies every chest in his area: each item gets a home (the chest that holds most of it) and he carries strays there.
  - Following you, he only unpacks into chests and barrels a player has placed (from this update on), never into loot chests out in the world. Unlooted structure chests and Lootr chests are always left alone.
  - His backpack's upgrades (jukebox, tanks, magnet, smelting and the rest) keep running while he carries it.
- **The Gate Knight** (above).

## Mystical Bees
A Mystical Agriculture + Productive Bees add-on (`mysticalbees`). Search "mystical bees" in JEI to see everything.
- **New bees** come only from breeding, each with its own spawn egg.
- **Cultivars:** Honeybloom, Stormbloom, Wardlace and Crownflower seeds. Bees that work Mystical Agriculture crops make pollens, and a **Cross Stake** (3 blocks tall) between two crops lets bees cross them.
- **Stormforged gear** is the end of the line and the strongest set in the pack: armor, sword, bow and Stormcharged Arrows. Hits chain small bolts of lightning between nearby enemies.
- Jade shows crop and cross progress.
- The **Mystical Bees Field Guide** (book + honeycomb) explains everything step by step, with every recipe; the Adventure Book has the short version.
- Quest chapter **Storm and Pollen** (Magic and Mystery) walks through it all.
- Operators can run `/mysticalbees selftest` in a creative world: it builds a test rig in the air, checks every item, recipe, bee, cross and Stormforged ability, prints PASS/WARN/FAIL for each, and cleans up.
- The Field Guide's page art is a recolour of Patchouli's book texture (Patchouli by Vazkii, CC BY-NC-SA 3.0).

## The Withered Sentinel
A KubeJS boss (`overrides/kubejs/*/bosses/`) who comes out of newly lit Nether portals. Development renders are in `dev/sentinel_knight/`.

## Repo layout
| Path | What's inside |
|---|---|
| `manifest.json`, `modlist.html` | the CurseForge mod list (project + file IDs) and the readable list |
| `overrides/` | everything copied on top of the mods: `config/`, `kubejs/` (story, boss route, the Withered Sentinel), `mods/` (our own mod jars), `patchouli_books/`, resource and shader packs |
| `Adventures-of-Fairytale-1.11.0.zip` | the importable pack. |
| `buddies-mod/gatekeeper-art/` | the Gatekeeper's Blender model, rig, animations, videos, Unity export and pipeline (his code is in `buddies-mod/src/com/aof/buddies/gatekeeper`) |
| `buddies-mod/` | AOF: Buddies and Bosses source and assets (Forge + GeckoLib): the Bunny Courier, the Leafy Traveler, the Gate Knight and the Ancient Gatekeeper. `bb2geo.py` converts Blockbench models to GeckoLib. |
| `mysticalbees-mod/` | Mystical Bees source and assets (Forge; Mystical Agriculture, Productive Bees, Jade, Iron's Spellbooks) |
| `dev/` | work files that aren't part of the pack |
| `tools/export-pack.ps1` | re-exports the CurseForge instance as a pack zip |

## Building an importable zip
Zip `manifest.json`, `modlist.html` and `overrides/` together at the top level of the zip with forward-slash paths (or run `tools/export-pack.ps1`). `dev/` and `README.md` stay out of the zip.
