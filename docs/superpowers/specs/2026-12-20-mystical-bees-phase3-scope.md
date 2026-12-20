# Mystical Bees phase 3: the ecosystem (scope draft, 20 Dec 2026)

> **Status (20 Dec 2026):** APPROVED 20 Dec (owner answered every question below). Batch 1 plan: `docs/superpowers/plans/2026-12-20-mystical-bees-batch1-overworld.md`.
> Source: `docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md` (live Doc
> https://claude.ai/artifact/Xn5mSHKxyRQJNNKfmoabNt wins where they differ), sections 4 to 8, 15 and 28.

Owner, 20 Dec: "did you finish the mystical bees entirely? if not. we finish this mod fully first". Phase 2 (the
Meadow Bee) is done and with Main to build. This file scopes phase 3 so it can be planned.

## What the bible puts in phase 3

"The remaining common species, comfort and relationships, swarms and breeding, mutations from the world."

- **Wild species (8):** Bloom, Glow, Gale, Cinder, Frost, Moon, Grave, Echo.
- **Species made by a world event (3):** Thunder (lightning near Gale Bees), Ember (Cinder Bees near lava), Rime (Frost
  Bees kept in the Twilight Forest or the Aquamirae Ice Maze).
- **Comfort:** Content, Uneasy (half speed, angry particles), Unhappy; the reason shown in Jade.
- **Relationships:** the seven pairs in section 6 and the four rare combinations.
- **Swarms:** now and then a swarm of a nearby species hangs from a tree; a bee cage takes a few bees.
- **Breeding:** Productive Bees' breeding recipes, plus our habitat rules (lightning, place, time, neighbours), with the
  fifth try guaranteed.

The Ancient Bee (Ancient Amber) is phase 6.

## What carries over from phase 2 (already built)

Our bee type on `ProductiveBee`, one JSON file per species, Productive Bees' own model and movement with our texture,
a wild nest on Productive Bees' nest system, tending from a per-hive crop list, the `wild_bees` rarity config,
Field Guide entries, Jade lines, selftest steps.

## Owner rules that shape it

- Our bees match Productive Bees' bees; only colours and, for very high tiers, effects differ. Default bee sounds
  except very high tiers.
- Bees clearly distinct in colour from vanilla's. Combs on Productive Bees' comb textures, pollen on our pollen shape,
  only colours or effects differ.
- Every wild species has its own rarity line in the config; the config is a "true mod" config, not overcomplicated.
- New bees go in the Field Guide; the journal waits ("we will circle back to this").
- Previews and questions before anything goes in; plain wording.

## Questions for Colten (one at a time)

1. **Size:** eleven species is a lot for one phase. Split phase 3 into three batches, each built, tested and shown
   before the next? Proposed: (a) Overworld: Bloom, Glow, Frost, Gale and Thunder; (b) Nether and dark: Cinder, Ember,
   Grave, Echo; (c) Moon and Rime, comfort's rare combinations and swarms.
   **Answer (20 Dec): "Three batches".**
2. **Flowers:** Frost Bloom, Emberbell, Moonpetal and Echo Bloom are phase 4 in the bible, but their bees need them.
   Bring each flower in with its bee?
   **Answer (20 Dec):** "what if we did a combination of both? it could use either or, and so could their bees. and the
   flowers could be found respectively, like the frostbloom in frozen areas only and the ember bell in the nether only
   and the moonpetal high up with a glow on it". So each of these bees (and the bee it changes into) accepts either a
   fitting existing block, as Productive Bees' bees do (ice and snow; magma, fire and nether wart; sculk; amethyst), or
   its new flower. Each flower comes in the batch of its bee and grows wild only in its place: Frost Bloom in frozen
   biomes, Emberbell in the Nether, Moonpetal high up and glowing, Echo Bloom in the deep dark (bible section 10).
3. **Hints for special crosses:** the bible shows them as journal silhouettes. With the journal on hold, put the hint
   lines in the Field Guide instead?
   **Answer (20 Dec): "Field Guide".** One plain hint line per special cross.
4. **Mystical Agriculture:** decision 3 makes it optional, but crop tending still uses its crop class. Make it optional
   in phase 3 (tending works on vanilla and other mods' crops without it)?
   **Answer (20 Dec): "Keep it required".** Mystical Agriculture stays a required mod (this changes bible decision 3).
5. **Products:** each species' comb and pollen follow the Meadow Bee's pattern; the essences in the table feed the sets
   in phase 5. Confirm the product list per species before art starts.

## Products and uses, batch (a) (proposal, 20 Dec)

Owner, 20 Dec: "do they not really have any uses? ... they need one like any other productive bees item would. make
it mix well with other mods and things that feel useful. this is a PROPER add on, it needs to be connected in a
genuinely smooth way and feel playable."

Pattern taken from Productive Bees' own combs (its Frosty comb gives snowballs and ice, Magmatic magma cream, Ender
ender pearls, Arcane Ars Nouveau source gems): each comb gives useful vanilla or pack items straight from the
centrifuge, plus our own pollen or essence at a chance, and that item has recipes in other mods of the pack. Every item
id and recipe type is checked against the installed mods before building.

| Bee | Comb gives (with honey and wax) | Our item and its uses | World job (bible) |
| --- | --- | --- | --- |
| Bloom | bone meal, small flowers | Verdant Pollen: a strong fertiliser used like bone meal; Farmer's Delight Organic Compost; Ars Nouveau Earth Essence at the Imbuement Chamber | spreads flowers and grass, saplings grow faster |
| Glow | glowstone dust, glow berries, glow ink sac | Glow Wax: counts as wax for Productive Bees' recipes; glowing candles and lanterns | cave vines fruit faster |
| Frost | snowballs, packed ice | Frost Pollen: Iron's Spells ice materials; Ars Nouveau Water Essence; frost foods from the Delight mods | fills a cauldron with powder snow |
| Gale | feathers, phantom membrane (rare) | Storm Pollen: Ars Nouveau Air Essence; arrows and Paraglider-friendly items | works twice as fast in thunderstorms |
| Thunder | redstone, Iron's Spells Bottle o' Lightning (`irons_spellbooks:lightning_bottle`, now and then) | Storm Essence: Iron's Spells lightning materials; the Storm set in phase 5 | redstone pulse when lightning is near |

**Answer (20 Dec):** "everything else seems useful though"; raw copper was out ("feels so strange and out of place"),
replaced by Iron's Spells' Bottle o' Lightning ("Lightning in a Bottle"). Id checked in Iron's Spells' 1.20.1 source
(branch 1.20.1-legacy, lang key `item.irons_spellbooks.lightning_bottle`); the pack's installed version is checked
again before building.
