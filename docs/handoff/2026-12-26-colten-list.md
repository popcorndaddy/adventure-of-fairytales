# Colten's 26 Dec list (Main, Industry chat), board row: see SYNC-BOARD

Colten asked Main to do his whole list except "finish Mystical Bees", one by one, asking first about anything unclear.

## His answers (26 Dec, 18:50 to 19:05)
- Main takes the Industry and Mystical Bees fixes; Duet stays off those files until handed back.
- Bee set weapons: 50 to 85 base damage, not counting abilities, enchantments or other stats.
- Nightmare Stalker: the middle option (about 40 health, 5.5 damage, 3 armour, about 15% faster). Chort: about half as common.
- Resonance Cells: remove them; tanks hold Resonance (old placed Cells may vanish).
- Rift Blade: a medium-damage sword; home is a spot you bind; teammates can follow through the rift; home only (no return
  trip); no cooldown; recipe late-ish but nothing from the End or extreme bosses, "slightly harder than a waystone".
- Weather mod: Main researches and shows the pick before Colten installs it.
- Custom blueprints: up to 100 blocks each way. "Air" means the Quill can set a corner while looking at nothing; nothing gets broken.
- Adventure Book: our own screen (story, every mod's guide opening straight to its book, typed notes).
- Dragons: extra colour skins and small model extras. Art redo: previews one family at a time. Testing: batch, then ask for one in-game pass per group.

## More answers (26 Dec, 19:10 to 20:00)
- Bee weapons: Hammer 85, Scythe 72, Spear 62 (68 thrown), staffs 50.
- Scarlet Persecutor: half flying speed (0.6 to 0.3).
- Sorting Station: a backpack hangs on the glass while it empties; right-click again to take it back.
- Belts: filtered chests beside the belt first, then plain chests, split either side; single, double, barrels and modded
  chests alike; Ender Chests skipped. Resonance liquid: 1 mB = 25 Resonance, with a bucket.
- Weather: no ready mod fits (he wants it tied to Serene Seasons, light on low-end PCs, rare but "semi feared", and no way
  for a storm to crash-loop a save). So we build our own mod, **AOF Weather**, with its own config (presets, a switch
  per effect, frequency per storm). What he asked for (19:55): blizzards frosting the screen edges and cold breath; heavy
  rainstorms; very rare tornadoes; desert sandstorms with small dust devils and tumbleweeds; high winds with loose leaves
  blowing across the world; a constant gentle wind, leaves drifting with it; lanterns and banners moving with the wind.
  "This should feel like real weather but in minecraft, every single detail matters."
  - Tornadoes and dust devils throw players, mobs and loose items; they never break blocks.
  - Storm effects mild, leaning slightly toward looks over consequences, but they should matter if you aren't prepared.
  - Lanterns sway within about 24 blocks, with a config switch (off on the Low preset). Banners turn to face the wind.

## Progress
- Industry (row 217): Core screen 82%, outline 80% see-through, glows and Spectacles drawn so shaders can't break them,
  crystal fade even, streams coloured by each gem's fill and from extra pillars, backpack unload into the Core, flights
  synced so items don't stall, blueprints 100 per side with air corners and the table fixed, Dock without water,
  Resonance Cells replaced by tanks, belts split into chests, backpack hangs on the Sorting Station glass. 153 bench tests
  and 43 unit sets pass. Not yet seen in game.
- Mystical Bees 1.7.0 weapons (built, bee self-test 316 passed); mobs configured in overrides/config and kubejs/data.
- Row 209 (Buddies 1.33.0, dragon teamwork) merged in to ship with this release.
- AOF Weather 1.0.0 (`weather-mod/`, design in docs/weather/design.md): built; server side checked on a pack server with
  Serene Seasons (storms start, drift, save, fade; `/aofweather` works); maths unit-tested (run_weather.sh). The client
  side (particles, fog, frost, sounds, lanterns, banners, tumbleweed look, Xaero season line) has NOT been seen yet: it
  needs Colten's in-game pass. Season line colours: spring pink, summer green, autumn amber, winter ice blue; tropics
  wet teal, dry sand. Sounds are made from filtered noise by tools/weather_art/sounds.py.
- AOF Weather: storms fade in over 30 to 60 s and last 2 to 3 minutes (owner, 20:38).
- Rift Blade (Buddies, `rift/`): rift animation approved ("SICK and exactly what i had in mind"); icon redrawn as a
  dagger at his request, handle fixed (tools/rift_art/rift_dagger.py; motion core RiftMotion with run_rift.sh and
  tools/rift_art/preview.py). 8 damage, 1.6 speed, 1561 uses, repaired with amethyst. Recipe: eye of ender, iron
  sword, 2 amethyst shards, crying obsidian, laid out like the dagger. Server starts with it; not tried in game yet.
- Ice and Fire dragons (answers, 21:10-21:15): new skins Fire Obsidian and Sunforged gold, Ice Aurora and Glacier,
  Lightning Stormcloud, Tempest violet and Thunder gold. About 1 wild dragon in 10 has a rare skin; an egg from a
  rare-skinned parent hatches that skin half the time. Model extras on every dragon of the type: fire bigger swept-back
  horns and a glowing throat when breathing; ice crystals along the spine; lightning sparks arcing between the horns,
  crackling along the spine, glowing throat when breathing. Rift Blade galaxy look approved ("this is perfect").
- Dragon skins (row 217, Buddies `compat/iaf/`): Obsidian reworked to flowing lava weighted to the wings (21:25);
  Aurora and Glacier as slow light flowing through the body (21:30, approved 21:38: "smooth and consistent flow";
  32 frames, blended every render frame). Server checked: wild dragons get skins at about 1 in 10, matching type.
  Model extras (fire horns, throat glow, ice crystals, lightning arcs) built from `dragon_extras/*.json`; previews
  sent. 22:05: snout horns on fire and lightning dragons (like the ice dragon's), growing with age, plus a curved
  tip on every dragon type from stage 4. 22:06: the extra horns had empty undersides (they borrowed Ice and Fire's
  half-painted horn pixels); they now use solid textures painted from each colour's own horns
  (`tools/dragon_art/horns.py`, `textures/dragon/extras/horn/`), and the swept-back horns appear from stage 4, when
  the base horns are complete. Not yet seen in game: needs Colten's pass. New dragon types (21:15) wait for a design round.
- New dragon types (22:26, Colten's picks): all four of Dune, Astral, Thorn and Umbral, built on Ice and Fire's
  dragon body (same AI, riding, taming, growth), each with the full Ice and Fire set (eggs, scales and armor, blood,
  heart, dragonsteel tools and weapons, a forge multiblock, nests, a book page). Rare skins and Bramble letters were
  not picked. Technical finding: `DragonType` is a plain class and `EntityDragonBase` can be subclassed, but 33 Ice
  and Fire classes check the type, and an unknown type falls back to fire (`getIntFromType`, `getEntity`), so each
  of those places needs checking or a mixin. Plan: technical test with one dragon, concept sheets for all four,
  then build one type at a time.
  22:32-22:53: Colten approved the concepts (rare skins and Bramble letters now wanted too). Umbral and Thorn share
  the ice dragon body. Rare skins redone without lightning-like lines (`tools/dragon_art/rares.py`): Glassed,
  Mirage, Constellation, Eclipse, Bloom, Blight, Soulfire, Wraith. Speed: Constellation and Eclipse loop in about
  2 s, as previewed; the other six loop slowly, 12-16 s ("as long as these animations arent so fast").
  Model extras concepts (`tools/dragon_art/new_extras.py`, previews by `extras_preview.py`, textures painted at 4x
  their layout size): Dune neck sail and flat snout horn; Astral glowing crystal points on horns and spine; Thorn
  leaf frills and mossy curved thorns; Umbral long ragged ash-grey horns and torn wing edges. Approved 23:00.
  Forge, dragonsteel and drop concepts (`tools/dragon_art/forge_concepts.py`): Ice and Fire's own textures
  recoloured by brightness. Astral and Umbral palettes moved away from Ice and Fire's lightning (purple) and ice
  (cyan) forges so nothing can be mixed up. 23:04 (Colten: match Ice and Fire exactly, skulls one bone colour,
  no clashes): each type now follows its body's own Ice and Fire set (Dune fire, Astral lightning, Thorn and
  Umbral ice); pixels Ice and Fire shares across its three types (grips, glass, cork, steel) are kept exactly;
  skulls are bone, untouched. `tools/dragon_art/clash_check.py` compares every type's dragonsteel, bricks, core,
  blood and heart by tone (all pairs pass). Sent again for approval.
  23:10 skulls: placed skulls must match too. Ice and Fire draws a placed skull as the model's Head subtree with the
  type's skeleton texture (RenderDragonSkull), so ours add the type's head extras in the skull's own horn bone
  (`tools/dragon_art/skulls.py`); icons are Ice and Fire's skull icon with hand-placed pixels from its own palette
  (`skull_icons.py`). Fixed on the way: Astral crystals on the shortest horns floated; Dune's snout horn now
  juts forward like a spade (living dragon too). Sent for approval. 23:18: Colten didn't like the spade; Dune's nose
  horn is now a thin horn rising from the snout tip and curling back toward the eyes (dragon, skull and icon);
  23:40 its icon horn moved to the end of the face, above the mouth. Concepts approved (23:19 "YES").
  Ice and Fire's own placed skulls now show our horn extras in bone: `dragon_extras/<type>_skull.json` and
  `textures/dragon/extras/skull/` (made by `tools/dragon_art/iaf_skulls.py`), drawn by `IafSkullRenderMixin`
  (client) right after Ice and Fire draws the skull's Head. Builds and the server starts; not yet seen in game.
- Still to do from the list: dragon skins and model extras, art redo of every Industry and bee block, quests,
  welcome screen, class screen and Tome of Rebirth, Adventure Book, then release 1.30.0.

## 27 Dec 00:00-01:00: new dragon types, technical test (row 217)

- Audit of Ice and Fire's type checks: `docs/dragons/iaf-type-audit.md`. Nothing blocks a new type; eggs, forges,
  scale armour and breath effects are ours anyway; eyes (Astral/Thorn/Umbral), the Astral rider seat and dragon armour
  textures need small mixins in the full build.
- Built a bare Dune dragon in Buddies (`compat/iaf/dragon/`): `NewDragons` (type, entity, attributes), `EntityDuneDragon`
  (Ice and Fire's fire body and AI, attack logic adapted from `EntityFireDragon`, LGPL, credited), `DuneBreath` (stream
  hits and bursts: stage-scaled damage, blindness, slowness, armour wear, sand to sandstone, plants scoured, soil coarse,
  mob griefing respected, never fire), `client/NewDragonsClient` (Ice and Fire's renderer on the fire body, our
  textures), textures for the four everyday colours (`tools/dragon_art/new_types.py`), config `newDragons.breathDamage`.
  Items (scales, eggs, blood, heart, skull) are placeholders for now.
- Server test passed for: register, summon, save, death/corpse, flying on its own, attacking (a fire dragon), breath and
  burst effects on an armoured zombie and on blocks. Riding, rendering, textures, eyes and particles need Colten's game.
- Compiling against Ice and Fire needs Mojang-named copies: `tools/iaf_compile_jars.sh` (build with EXTRA_CP using them).
- TEMPORARY: `/aof_dragontest` (`DragonTestCommand`, ops only) for server tests. Remove before release.
- Test-server lessons: the pack overrides flat worlds, so y=-60 is underground; build tests on a forceloaded two-block
  platform high up; dragons sleep at night; Ice and Fire dragons leave corpses that persist in the test world.
- 27 Dec 08:43: Colten wants the new dragons labelled as Ice and Fire in Jade and JEI. The Dune dragon is now
  registered as `iceandfire:dune_dragon` (`NewDragons.NS`), names in `res/assets/iceandfire/lang/en_us.json`, plus a
  Dune Dragon Spawn Egg (`iceandfire:spawn_egg_dune_dragon`) in Ice and Fire's Items tab for testing. Server-checked.
  Legal note given to Colten: Ice and Fire is LGPL-3.0; files adapted from it stay LGPL (credited, source public).
- 27 Dec 09:31, Colten's first in-game test (main pack, test Buddies; 1.33.0 kept in `Claude outputs\buddies-backup`):
  tame and ride work. Fixed from his notes: Rift Blade and rift used the End portal/gateway shaders, which shader packs
  draw see-through or as a missing texture: now our own scrolling starfield (`rift/client/RiftSky`,
  `tools/rift_art/sky.py`), and inventory slots show the hand-drawn icon (`rift_blade_icon.json`). Dune: armour wears
  only on hits that land (netherite was shredded); Blindness replaced by our Sand-Blind effect, a sandy haze to
  `newDragons.sandBlindView` (40) blocks; corpses keep their colour (Ice and Fire's sleeping-texture rule) then become
  their body's skeleton; model extras in game (`dragon_extras/dunedragon.json`, per-colour textures from
  `tools/dragon_art/new_type_extras.py`). Bug found on the way: extras texture paths with {colour} aren't valid
  ResourceLocations, so per-colour horn extras failed to load for Ice and Fire's own dragons too; paths are now kept
  as text and resolved per colour. Riding camera: Ice and Fire already has views 0-3 (F7); mounting now starts on
  `newDragons.ridingCameraView` (3, the farthest). Thunderstrike Hammer: first-person turned to the standard tool
  angle. Damage checked: identical to Ice and Fire's fire dragon. Targeting: Ice and Fire's own goals, unchanged.

## 27 Dec, Dune dragon complete (commit efb1d7bc), installed for Colten's test as aof_buddies-1.33.0-dunetest2.jar
Built on a per-type table (`DragonKind`) so Astral, Thorn and Umbral reuse it; plan in `docs/dragons/build-plan.md`.
- Items and blocks extend Ice and Fire's own classes (scales, flesh, skull, crystal, dragonsteel tools and armour, scale
  armour, bone sword, forge bricks/core/aperture), so stats, attributes, loot scaling and breath protection are Ice and
  Fire's. Textures: `tools/dragon_art/type_items.py`; models, recipes, loot, tags: `tools/dragon_art/type_data.py`.
- Forge: mixins on Ice and Fire's forge tile, core, aperture and type numbers (ours start at 10); recipe type
  `iceandfire:dragonforge` with `"dragon_type": "dune"`; own JEI page.
- Eggs: `EntityNewDragonEgg` (subclass of Ice and Fire's egg) hatches on sand under open sky in daylight, not in rain.
- Breath damage type `iceandfire:dragon_sand`; scale/dragonsteel armour cuts it by Ice and Fire's 10/30/20/10 rule.
- Roosts: subclass of Ice and Fire's roost generator, deserts and badlands, Ice and Fire's chance and spacing.
- Rare skins Glassed and Mirage (16 frames, 14 s loop). Found and fixed: our renderer never got the glow layer, so the
  Dune nose horn and skins weren't drawn in Colten's first test.
- TESTED on the server (no player): forge makes a Dune Dragonsteel Ingot from Dune breath; Ice and Fire's fire forge
  core stays unlit after assembly exactly like ours (Ice and Fire's own behaviour); egg on sand hatched with the right
  colour, egg on stone didn't; hit egg and skull drop our items; our scale armour took the same breath damage as Ice and
  Fire's (19.52) and less than diamond (18.4); roost: coarse dirt, sandstone boulders, sand mounds, gold, chest, dragon;
  loot tables load. NOT seen in game yet: every icon, block, egg, armour and forge screen render; crystal binding,
  weapon hit effects, breeding with Dune Stew, JEI page.
- Book: `tools/fairy_book.py` gained the Dune page; only `entries/dragons/dune.json` was copied in, because the
  generator's Stormforged page is older than the hand-edited one in the repo (fix in the book rebuild).
- Still to do before release: remove `/aof_dragontest`. Next: Astral, Thorn, Umbral (body fixes for ice/lightning).
- 27 Dec 13:45, Colten's crash at startup: with Spartan Fire, Ice and Fire builds its block registry before our mod
  starts; `BlockDragonforgeBricks.name` called our type-number mixin, which loaded `DragonKind`, which loaded
  `NewDragons` mid-setup (null in `Map.of`). Fixed (`DragonKind` owns its `DragonType`, every mixin returns early for
  Ice and Fire's own types). Reproduced and fixed on the bench with Spartan Fire, Spartan Weaponry and Spartan Toolkit
  added (set `sp`); forge test passes there. Reinstalled as aof_buddies-1.33.0-dunetest2.jar (hash 3db1089b...).
  Lesson: test new Ice and Fire mixins with Ice and Fire add-ons in the bench, not Ice and Fire alone.

## 27 Dec 14:50, all four new dragon types built (commit 76e3ba25), installed as aof_buddies-1.33.0-dragontest.jar
- Astral (lightning body), Thorn and Umbral (ice body) added with the same full set as Dune, on a shared
  `EntityNewDragon` (adapted from Ice and Fire's three dragon classes) and `DragonBreath` (one per type, Ice and Fire's
  breath rules). Eyes and rider seat follow the borrowed body (`IafNewDragonEyesMixin`, `IafNewDragonRiderMixin`).
- Astral and Umbral wake at night (as Ice and Fire's lightning dragons do). Hatching: Astral under open night sky;
  Thorn on soil with leaves within 8 blocks above; Umbral in complete darkness. Roosts: Astral on peaks (half as often),
  Thorn in jungles and dark forests; Umbral in Ice and Fire-style caves underground (a third as often as one of its cave
  types). Config `newDragons.umbralSnuffsLights` (default on).
- Colten's 14:09 notes fixed: no horn (a comment had swallowed the line reading extras texture sizes, so every textured
  extra, including Ice and Fire dragons' new horns, was skipped; hatchlings at stage 1 still have no nose horn by
  design); eggs keep warming once started, through rain and night; eggs rock while warming like Ice and Fire's.
  14:36: Constellation and Eclipse loop over 8 s.
- TESTED on the server with Spartan Fire: all four summon; equal breath damage; effects (Dune slowness and Sand-Blind,
  Astral Glowing, Thorn slowness and poison, Umbral Darkness and Wither); Umbral breath put a torch out; the three new
  forges each made their ingot; eggs of all three hatch where they should and not beside; a started Dune egg kept
  counting through night and rain (200, 521, 721); roosts and caves place, wild ones named. NOT seen in game: every
  look (bodies, extras, skins, items, forge screens, eggs, skulls), weapons, crystals, breeding, JEI.
- Before release: remove `/aof_dragontest`.
- 27 Dec 15:15, Colten's 14:59 questions: Umbral dragons never break blocks while they can't see the sky (Ice and Fire's
  fly-through and stuck digging still apply outdoors). TESTED: forced digging broke 0 of 602 stone blocks in a sealed
  box, 81 dirt blocks under open sky. Umbral caves are a quarter wider per chamber with one more chamber. Poison and
  Wither (breath, weapons, flesh) are level I, short, and not topped up while active; Thorn root is slowness III.
  Held or worn lights are items, so the shadow mist never touches them (only placed blocks).

## 27 Dec 15:20-16:10, the rest of the list
His order (15:10 and 15:45): skip the block-art redo for now and do the quick items first. His notes on the rest:
- Art redo (later): machines and magic blocks; "a good portion look flat and hardly textured, some way overdone, some
  like crayon"; must match vanilla and the big mods and feel fully designed.
- Quests: rewrite the text, fix the order, add our new content, better rewards.
- Classes: screen looks, abilities feel weak, Tome of Rebirth, finish the clips.
- Welcome: a real title card and a second of intro music, grand and memorable, blending with the pack (no cinematic).
- Adventure Book: a FULL new story, beginning to end, rich history and lore, like a book series; research heavily and
  write it together with him.

Welcome card (commit d4ee5d9a, NOT installed, preview sent, awaiting approval):
- `welcome/Welcome.java` + `welcome/client/WelcomeCard.java`: `/aof_welcomecard <player>` sends a packet; the client
  draws a 7 s card (vignette, crown, "Welcome to", the pack logo cut from the twilight art, a light sweep on the
  downbeat, the gold rule opening, the subtitle, motes) and plays `aof_buddies:welcome.fanfare` relative to the
  listener (it follows the player; Sound Physics is off for it). KubeJS `global.fairytaleWelcome` now calls the
  command and keeps the in-world sparkles.
- Fanfare: `tools/sound/welcome_fanfare.py` (Fluid R3 GM samples, CC BY 3.0, credited). He asked for it quieter: peak
  now -6 dB. Old "Dawn of Adventure" sound removed (he chose the new one).
- Server check: command registered, no errors. Client drawing is untested until he sees it in game.

## 27 Dec 16:10-19:00, classes (NOT installed)
Approved with him: path ranks I-V (per path, by the path's own deeds; II second ability on sneak + Y, III stronger
signature, IV mastery, V capstone), Hunter's Mark up to 10 enemies for 30 s, Ranger draw stays 20%, Tome of Rebirth
-> Effigy of Fate (approved art), the new path screen layout (mock approved), emblems = his original shields redrawn
at 32x32 (approved after fixes), tiny shield badge font before names, Alt+V + an inventory tab to open the screen,
a slide-in rank-up tab and a badge on the inventory tab.
- Code: classes/PathRanks.java, ClassAbilities.java (all 14 abilities), ClassEffects.java (masteries),
  client/RankUi.java (Alt+V, tab, notice), client/ClassSelectScreen.java (new panel), EffigyOfFateItem.java,
  tools/class_emblems.py, tools/class_badges.py, tools/item_art/effigy_of_fate.py, tools/class_screen_mock.py.
- `/class rank <players> <1-5>` (operators). TEMPORARY `/aof_classtest` (fake player) must go before release.
- Server-tested: signatures run, Hunter's Mark marks up to 10, Shadowstep teleports, Volley arms. NOT tested: Shield
  Charge hits, Volley arrows, Earthbreaker, Mana Surge (no Iron's on the bench), masteries, the screen, tab, notice,
  badges in chat. All need his in-game check.

## 27 Dec, evening: the questbook rebuilt (Main)
- Owner: few big chapters, linear, no hard locks, at most 400 quests, no more previews. Done as four chapters (306
  quests with the three kept old chapters), written by `tools/quests/chapters/j1..j4*.py`, built into
  `overrides/config/ftbquests/quests` by `tools/quests/build_pack.sh`. The old 41 chapters and
  `tools/fairy_quests_new.py` are gone. Every item, entity and advancement id is checked against the pack's own lists.
- Not yet: Mystical Bees chapter (waits for the mod), the Fairytale Crown story chapter (waits for the new story), and
  nothing is seen in game. The eye quests follow the current boss route in `boss_route_pages_and_loot.js`; if the new
  story changes which boss carries which eye, rebuild j4.
- Not installed: goes in with everything else at the end.

## 27 Dec, night: the Adventure Book redone (Main)
- Owner: keep the book's look; group it like the questbook; remove the old story pages now; a button on entries
  that opens that mod's own guide even if the player doesn't have it; a star in place of the old crown on the item.
- `tools/fairy_book.py`: five chapters (The Pack, First Days, Into the Nether, Legends of the Deep, The End and
  Beyond), entries ordered by `ORDER`; Apollo's Notes, the Chronicle and the Map of Elderwyn removed; the five old
  Industry entries replaced by one "The Workshop" entry with the Artificer's Journal button. 123 entries, 35 guide
  buttons, `book_check2.py` clean.
- `books-lib/Guides.java` + page type `aof_guide` (button) in `BookScreen`; synced to all three mods. Kinds:
  Patchouli (ours open in our screen), Tinkers' Mantle books, Create's Ponder index, Ice and Fire's Bestiary (all
  pages), Alex's Mobs dictionary, Alex's Caves book, Book of Dragons, and our Book of Creatures (new serverbound
  request in `BookNetwork`, channel version 2). Hexerei (a block) and Tide keep a recipe page.
- Old story machinery removed: page delivery in the boss script (now `story/boss_route_and_loot.js`, eyes, Crown
  pieces and loot sharing kept), the first-night page, `kubejs:fairytale/*` advancements, the page fanfare and its
  sound, Bramble's story-letter hand-off, `fairy_lore.PAGES/CHRONICLE`, the Elderwyn map art and screen code. The
  King's Crown stays until the new story replaces it.
- Not seen in game: every guide button needs clicking once on the PC (they're reflection calls).

## 27 Dec, late: every trace of the old story removed (owner: "any remanence of the old story is gone. period.")
- Gone: the King's Crown, its four pieces and the Dragon's Heart (items, textures, worn model, powers, recipe, quest
  chapter 35, book entry, test, configs); the 20 lore books in chests; the six city journals; every written book in
  our 20 structure files (Feywood, castles, camps, Vel'Mara, the bones; lecterns now empty), and the book definitions in
  `tools/structures/*_export.py`; the old Adventure Book cover/crown art and old previews; "A torn-out page"; the old
  story line in the chapel letters; old docs wording.
- The route is now the twelve eye bosses. The Underworld Knight, Void Blossom, Wither, Harbinger and Ender Dragon are
  ordinary shared-loot bosses; the Dragon Egg for each fighter on the first dragon kill now has its own handler.
- Questbook: 300 quests (4 chapters + the two Mystical Bees chapters). Adventure Book: 121 entries.
- Left on purpose: release history in README "New in" sections; the old 1.29.0 zip and the jars in `overrides/mods`
  (replaced at release); the welcome card's gold crown picture (only a crown now; the owner may want a new emblem).
- `tools/book_art/tests`: two old failures fixed (15 passed).

## 27 Dec 22:27: everything installed for the owner's test (waits for the game to close)
- `Claude outputs\aof_install_test.ps1` (hidden waiter, log in `logs\aof_swap_done.txt`): checks hashes, sends the
  old `aof_buddies-*.jar` to the Recycle Bin, installs `aof_buddies-1.33.0-alltest.jar`, recycles the 126 files the
  branch removed since pack 1.29.0, writes the 374 new and changed override files. Industry, Mystical Bees and
  Weather jars untouched (Duet's Mystical Bees post-checks are at 8 of 10).
- Owner, 22:24: no new welcome emblem; no subtitle line; Mystical Bees comes to Main after its post-checks, then its
  quests and book. Campfire title screen (#208): use his own picture/video as the scene, put the player's model in place
  of the character, a better-looking dragon flying in the background, and the planned character animations; no
  filmed in-game scene. Waiting for him to send the picture again (not in the repo).

## 27 Dec, 22:45: Rune Core screen size, Rift Blade in the hand, rift back face

- **Rune Core screen** (owner: "should look identical and as clear as the one in AE2 and Oritech"): the screen is now drawn at
  Minecraft's own GUI scale like AE2's terminal (the same 195-pixel width), not zoomed by our own factor. Only a layout that
  doesn't fit the window is shrunk. The `coreScreenSize` client option is removed. Sized by GUI Scale and the three layouts.
- **Rift Blade held** (owner's screenshots: the held blade broken, big yellow pixel shapes on screen under his shader pack): the
  starfield face was custom geometry from an item renderer. It is now an ordinary animated texture
  (`rift_blade_galaxy.png`, 32 frames, made by `tools/rift_art/rift_dagger.py` from the rift's own sky and stars) on a normal
  `item_layers` model, full-bright, with the inventory keeping the approved flat icon (`forge:separate_transforms`).
  Removed: `RiftBladeRenderer`, the void and inner models, `rift_blade_void.png`, `galaxy_preview.py`.
- **Rift back face** was see-through: the starfield is now drawn on both faces.
- NOT TESTED IN GAME yet. The empty hand also looked black in his screenshots; check again after this build.
