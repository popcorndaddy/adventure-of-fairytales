# Handoff: Mystical Bees rework, batch 7 (tonics, food and decor)

Branch `claude/project-thread-2p92gc`, board row #229. Plan: `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md`
section G. Written by Duet, 28 Dec 2026. The owner approved the preview page of everything below (28 Dec: "Looks right"),
including the six choices it listed (Rime Pollen Pudding name, Wraith tonic with Haunting only, Hush removed, the Honey
Tap not angering bees, the cheaper Candle Rack, Chipped waiting on Main).

## What was built
**Tonics** (`still/TonicRules`, `Still`, `TonicEffects`, new `TonicExtras`, `compat/Paragliders`, `client/EchoSense`):
every tonic is a potion effect plus its own extra. Storm: Speed II and Gale (Paragliders stamina refunded by half, by
reflection). Ember: Fire Resistance and Kindling (hits set mobs alight). Frost: Resistance and Frost Ward. Verdant:
Regeneration II and Shared Bloom (heals nearby players and tamed pets). Echo: Night Vision and Echo Sense (every 10 s
a client ping outlines cave faces within 16 through walls). Ancient: Luck II (25% second catch when fishing). Grove: Haste
and Steadfast (no knockback). Wraith: Haunting (Iron's summon timers last 1.5x, nearby enemies glow). Seven Dragon tonics:
that breath can't hurt you for 60 s. Hive tonic 6 minutes, no stacking. Hush removed. Effect icons recoloured from
vanilla's (`tools/quality/rework_b7/effect_icons.py`).
**Mixing Vat**: 35 `aof_industry:vat_mixing` recipes in `recipes/vat/`, the Still's cost and yield (honey bottle, 2 glass
bottles, essence, gunpowder for splash; 3 tonics, NBT `Tonic`), conditioned on `aof_industry` and the essence's mod.
**Food** (`still/Foods`, new `DrinkItem`, `FoodItem`, `GlowHoneyCakeBlock`): ten Farmer's Delight dishes, Mead (Comfort 4
minutes and Regeneration 10 s), the placeable Glow Honey Cake (light 10, Night Vision per bite, a knife cuts Honey Cake
Slices). Waxworm bait for Aquaculture (BaitItem by reflection) and Tide (`data/tide/bait/waxworm.json`), 4% from Meadow and
Bloom Combs. Art `rework_b7/dish_art.py`, data `dish_data.py`.
**62 building blocks** (`decor/DecorBlocks`): Beeswax Bricks; Soul, Glow (light 9), Ancient and Frost Wax smooth, bricks
and tiles; Hive Stone, Deepslate and Blackstone; three Comb Panels; Honey and Hex Glass and panes; Wax and Soul Wax
Lanterns. Stairs, slabs, brick walls, stonecutter variants. Art `decor_art.py`, data `decor_data.py`.
**Working decor** (`decor/work/`, renderers `client/WorkRenderers`, models `work_models.py`, art `work_art.py`, data
`work_data.py`):
- Honey Tap: on a hive, nest or honey block; a glass bottle draws a full hive's honey (no anger); left open it fills a Honey
  Pot under the spout each time the hive fills; a honey block gives 4 bottles, then is used up. Reads any `honey_level`.
- Honey Pot: 2000 mb, bottles in and out, a spoonful (2 hunger, cures poison), Forge fluid handler for `forge:honey`
  (reports `productivebees:honey`, else `create:honey`), comparator.
- Bee Smoker (item, 128 uses, leather repair): calms bees in the smoke and smokes hives for 60 s; bees released near a
  smoked hive stay calm (`Calm`, persistent-data tag).
- Observation Hive: bees crawl on the comb (day busy, night clustered); beside a hive it shows that hive's occupant count
  (up to 6), comparator reads it.
- Candle Rack: strings as wicks, two dips in wax (one wax dips every wick), 30 s to set; plain candles (dyeable), Glow or
  Soul Wax Candles.
- Mead Keg: up to 4 honey and as much water, 5 minutes, that many Mead; crouch-use shows status; comparator.
- Hand Honey Spinner: one comb, 48 quarter turns; outputs come from every `productivebees:centrifuge` recipe json, read
  by its own reload listener (`SpinnerRecipes`, honours `conditions`); honey into a Honey Pot below or in front, else bottles.
- Comb Wind Chime: pendulums pushed by `Wind` (a pure function of game time, shared with the vane and scarecrow), tuned by
  `chime_sim.py`; redstone signal = wind strength outdoors.
- Bee Weathervane: chases the wind on a spring, spins in thunder; weathers like copper (wax/axe); comparator 15 in a storm.
- Scarecrow: two blocks; in `alexsmobs:crow_fears` (Alex's Mobs' crows already flee that tag, `crowsStealCrops` is on in
  the pack); rabbits get a flee goal within 10 blocks; body leans and rustles, head watches crows and rabbits.
- Hanging Hive Lamp: a lantern (light 14), hanging or standing.
Motion: `anim_check.py` runs the renderers' maths at 60 fps (no pops; tap 12% overshoot, vane 20%), frame strips from the
real models in `work_preview.py --frames`.

## Checks run
- `run_checks.py`: 0 problems. `run_tonic.sh` 27/27. Java parse check of the whole mod: clean.
- New SelfTest step "Batch 7" (tonic count, vat and FD recipes, decor count and recipes, the spinner's Meadow Comb recipe,
  a tap draining a beehive into a pot, a honey block used up after 4, the Scarecrow in `crow_fears`, wind range).
- **Not compiled against the jars and not tested in game.** No Forge toolchain in the cloud.

## For Main to confirm against the jars
- Paragliders' stamina API (reflection in `compat/Paragliders`), Iron's summon timer effects (ids containing "timer"),
  Aquaculture's 1.20.1 `BaitItem` constructor, Tide's bait datapack (1.3.2+).
- Farmer's Delight tags: `forge:salad_ingredients`, `forge:vegetables/tomato`, `forge:raw_chicken`, `forge:raw_beef`,
  `forge:milk`. That `itemStackFromJson` keeps the vat results' NBT.
- That Productive Bees' hives are `BeehiveBlockEntity` underneath (Observation Hive count, Smoker) and use `honey_level`.
- `CraftingHelper.processConditions` and `AddReloadListenerEvent.getConditionContext` in the spinner's reload listener.
- **Chipped**: request on the board. Its 1.20.1 data format couldn't be read from the cloud, so no Chipped groups exist yet.

## Open
- Chipped variant groups, once the format is known.
- Rune picks from batch 6 (Dune Protection, Umbral Evocation) are still unanswered.
- Batch 10's Field Guide must cover the new tonics, dishes, decor and working pieces. Batches 8 to 10 are next.
