# Handoff: Mystical Bees rework, batch 6 (Ice and Fire: the Dragon Bees)

Branch `claude/project-thread-2p92gc`, board row #228. Plan: `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md`
section J. Written by Duet, 28 Dec 2026. The owner approved every preview (Dragon Bees, nests, essences, Dragonblooms,
Seeker Bees, the ritual; 27 Dec: "They look right", then the reshaped dragon with the neck gap fixed: "once this is fixed
you can move on").

## What was built
**The seven Dragon Bees** (fire, ice, lightning, dune, astral, thorn, umbral), on Productive Bees' bee with joined bone
horns (`client/EggParts.DRAGON`, `EggModel.DRAGON`, drawn by `EggLayer` for any bee whose name ends in `_dragon`).
`species/SpeciesItems.java` (entities, combs, essences, spawn eggs; the Fire Dragon Bee is fire-proof). Data from
`tools/quality/rework_b6/dragon_bees_data.py`: species, produce, centrifuge (essence 60%; Dune adds Ancient Amber 8%; Astral
adds Moonsilver nuggets when Storage and Industry is loaded), flower tags, lang. Art: `rework_b6/dragon_bee_art.py`.

**Dragon Bee Nests** (`dragon/DragonNests.java`, `nests/WildNest.java`, placement `DRAGON_HOARD`): a sleeping wild stage 5
dragon gets one nest 3 to 7 blocks away, once; a player within 6 blocks wakes it (hurt for 1 and targeted). A wild stage 5
dragon slain by a player drops its nest with 1 to 2 bees. Blast resistance 3,600,000 so dragons can't break them.
Stage from `getDragonStage()` by reflection, else the `AgeTicks` NBT (`DragonRules.stageFromAgeTicks`, a stage every 25
days). Art: `rework_b6/dragon_nest_art.py`.

**Dragonblooms** (`dragon/DragonbloomBlock.java`, `dragon/Dragonblooms.java`): each Dragon Bee's flower, vanilla's
Torchflower recoloured (`rework_b6/dragon_plant_art.py`; the Fire one darker red with a yellow tip, owner 28 Dec). Seeds:
4 wheat seeds and a dragon scale make 4. A grown one drops more seeds and, half the time, its essence.

**Dragon essence uses**: dragonforge bricks with 2 scales and 4 essence instead of 5 scale blocks
(`recipes/sets/dragon/dragonforge_<k>_brick.json`), Dragon Meal (any dragon essence, 2 bone meal and a bone), and the
Seeker Bees.

**Seeker Bees** (`dragon/SeekerBee*.java`, `dragon/DragonSightings.java`): essence, honeycomb and an ender pearl. Thrown,
it flies like an Eye of Ender (lost one time in five) toward the nearest wild stage 5 dragon of its kind that has been
seen (sightings are saved per world when such a dragon loads, forgotten when it dies), or else the nearest biome in
`mysticalbees:dragon_homes/<k>`, within 2000 blocks. If neither, it isn't used up and says so.

**The Dragon rituals** (`shrine/ShrineRules.java`, `shrine/ShrineDragon.java`): seven new rituals on the shrine. Base bee
(Ember, Frost, Thunder, Ancient, Moon, Grove, Echo), 4 of that dragon's blood (`iceandfire:<k>_dragon_blood`), 4 Tertium,
a rune, Royal Jelly, and Ice and Fire's dragon bone block on the pillars. One shared set piece, recoloured per dragon and
planned beat by beat (the class comment has the beat sheet): a fly-over with its shadow on the floor, a banked return,
a hover with wing beats, the rear, the breath (fire, frost, lightning, sand, starfire, thorns, shadow) at tick 124, the
caged bee's spirit growing bone horns and diving into the jar, and the dragon climbing away into motes. The dragon is
built on a skeleton from two new scene shapes, `ShrineScenes.Shape` (a turned box) and `Quad` (wing skin), drawn by
`client/ShrineSceneRenderer` and the previews. Sounds in `ShrineCoreBlockEntity.dragonBeats`. Art (crystals, circles,
scales, wing skin, starfire, shadow fire, the spirit): `rework_b6/dragon_ritual_art.py`.

## Checks run
- `run_checks.py`: 0 problems. `run_shrine.sh` 67/67 (twelve rituals, every set piece clear at the end, calm at both
  ends, shaking hardest at the change). `run_dragon.sh` 19/19. Java parse check of the whole mod: clean.
- Previews from the game's own scene code (`tools/quality/rework_b3/ritual_preview.py <tex> <out> fire_dragon`), reviewed
  at intermediate ticks, the head and spirit in close-ups (neck joined at every pose after the fix).
- New SelfTest step "Batch 6" checks every bee, nest, Dragonbloom, Seeker Bee, recipe, home tag, blood item and the scene.
- **Not compiled against the jars and not tested in game.** No Forge toolchain in the cloud.

## For Main to confirm against the jars
- Ice and Fire: `getDragonStage()`, `isSleeping()`, `isModelDead()`, `isTame()` on the dragon entity, and `AgeTicks`.
- That dragons don't break blocks with blast resistance 1200 or more (the nests rely on it).
- Ids: `iceandfire:<k>_dragon_blood` for all seven, `iceandfire:dragon_bone_block`, `iceandfire:dragonforge_<k>_brick`,
  `iceandfire:dragon_meal`, the hoard chest loot tables, and `irons_spellbooks:protection_rune` / `evocation_rune`.
- `EyeOfEnder` subclassing (`SeekerBee`) and `findClosestBiome3d` on 1.20.1.

## Open
- Rune picks for the rituals, put to the owner and not yet answered: Fire, Ice and Lightning their own runes, Astral the
  Ender rune, Thorn the Nature rune, **Dune the Protection rune and Umbral the Evocation rune** (Iron's has no sand or
  shadow rune). Tags `mysticalbees:shrine_runes/<k>_dragon`, easy to change.
- Duet's request to Main (board, 27 Dec 15:15): caves for the Dune, Astral and Thorn dragons, so their stage 5 dragons sleep in a den
  with a nest beside them like Umbral's.
- Batches 7 to 10 of the rework plan are next.
