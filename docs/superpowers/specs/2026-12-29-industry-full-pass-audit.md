# Storage and Industry: full pass, audit (29 Dec 2026)

> **Status:** PROPOSED. Audit only; nothing in the mod has changed. Findings go to the owner to talk through one stop at a
> time, like the Mystical Bees walk-through (`2026-12-27-mystical-bees-walkthrough.md`). Board row 234, Duet, branch
> `claude/project-thread-bdn0q8`.

The owner's ask (29 Dec, Tasks page): go back through Storage and Industry, fill every blank, find anything broken, weak
or missing, add a lot of decoration blocks and "useful" blocks like Mystical Bees got, make sure it plays and works the way
it should, and talk every change through together. Nothing skipped, assumed or done halfway.

Audited from `main-session/full-audit-28dec` (Main's merge of 28 Dec), which holds Industry 1.16.0 plus Main's 26 Dec list
fixes (row 217). Industry has 118 named items and blocks, 262 Java files (about 27,000 lines), 81 crafting recipes, 91
server config options and a 10-category Artificer's Journal.

## How the audit was done
- Every item and block in the lang file against every recipe, tag, loot table, quest and other mod that names it (made
  from? used in?).
- Every crafting recipe listed with its shape.
- The design history: the 8 Dec bible, the 13 Dec redesign, the 19 Dec v2, the 23 Dec walk-through, the 25 Dec and
  26 Dec test lists, to find what was approved and never built.
- World generation, compat folders, Tinkers materials, config, the journal's entries, the questbook chapters.
- A contact sheet of every item and block texture (`/tmp`, not kept).
- `tools/ci/run_checks.py`: no Industry problems (two lang warnings that are covered elsewhere).

What the audit could not do: run the game. Since 1.26.0 almost nothing in the mod is VERIFIED IN-GAME, and Main's 28 Dec
merge has not been seen in a client yet. A play-through on the owner's PC is needed at the end (ask him ahead of time).

## Findings

### A. Missing pieces any full mod has
1. **No metal blocks, nuggets or raw blocks.** There is no Block of Emberbrass, Moonsilver, Steel or Runesteel; no
   Emberbrass, Steel or Runesteel nugget; no block of Raw Emberstone or Raw Moonsilver. Only the Moonsilver nugget exists.
2. **No decoration at all.** The 8 Dec bible §4.5 lists 30 utility and decoration families (riveted plate, iron grate,
   brass catwalk and railing, steel beam, gearwork wall, copper panel, decorative brass pipe, crystal lamp, Resonance glass,
   Wisp jar, gear clock, fill gauge, tool rack, chain hoist and more). The 13 Dec and 19 Dec designs kept them ("unchanged,
   approved"), but none was ever built.
3. **No "working" pieces** (the owner's 27 Dec decor rule: fun pieces like Supplementaries' globe and faucet).
4. **Storage containers of its own:** the "Storage" half relies on vanilla chests, Sophisticated Storage and Buddies' one
   Sorting Crate. The planned crate line (iron-bound depot with search, Emberbrass crates that pick up items, Moonsilver
   linked crates) is gone. Question for the owner: does the mod need a few containers of its own?

### B. Dead ends and clashes
5. **Resonant Heart** (dropped by the Echo Bloom in rare pockets) is used by nothing.
6. **"Echo Bloom" twice:** `aof_industry:echo_bloom` (the rare crystal) and `mysticalbees:echo_bloom` (the flower) share a
   name in the same pack.
7. **Runesteel** is the magic tier's metal but upgrades nothing (machine tiers stop at Moonsilver), has no block, and is
   not a Tinkers material (planned in v2 §7, never done). Steel and Runesteel have no molten form.

### C. The pack's other mods
8. **Intertwining is one way.** Mystical Bees uses Industry in about 90 files, but no Industry recipe needs anything from
   another mod (the owner's 27 Dec rule: every mod should need some progress in others).
9. **Ore processing covers four metals only** (iron, gold, copper, Moonsilver). The pack's zinc (Create), silver (Ice
   and Fire), cobalt (Tinkers) and other ores get no crushing or sifting.
10. **The mod never leaves the Overworld.** The owner's approved 13 Dec rule ("make players explore and travel for
    certain things") is not met: every ore, pocket and find is in the Overworld. (Brimstone was cut on 20 Dec, so it
    is not the answer.)

### D. Weak or confusing play
11. **Two fuel burners with overlapping jobs:** the Ember Generator (heat through pipes) and the Ember Engine (rotation to
    touching machines). With the Hand Crank, Water Wheel, Drive Belts and Create shafts that is a lot of power to learn,
    and which machine takes which power differs per machine.
12. **"Ember Generator"** reads as tech, against the magic-not-sci-fi rule. Name to talk through.
13. **Parts Pouch** (9 stacks of parts) is thin next to Sophisticated Backpacks in the same pack.
14. **No late-game capstone.** After the Rune Core, Radiant gems and the Quarry there is nothing that ties into the
    End, a boss or another mod's late game.

### E. Polish and checks
15. **Art:** the owner's 26 Dec note ("a good portion look flat and hardly textured, some way overdone, some like crayon")
    and row 207 (press, crank, boiler, pipe) are still open. Main parked the block-art redo on 27 Dec.
16. **Recipes that fill the whole grid** (owner's recipe rule): Speed and Efficiency upgrades, the tier upgrades, Crusher,
    Ember Engine. To check one by one: some may suit the item.
17. **Quests:** 34 Industry items appear, all in chapters 1 and 2. Moonsilver tiers, Sifter, Mixing Vat, Reclaimer,
    Sorting Station, blueprints, tanks, pylons and gems, Scrying Orb, four sigils, upgrades and Spectacles have no quest.
    Quests are Main's files (request, as with Mystical Bees batch 10).
18. **Journal:** no entry for the Storage Bridge; alloys only appear inside the Alloy Crucible entry. New content needs
    entries.

## Who owns the files
Main's row 217 and row 233 hold `industry-mod/` until Main hands it back (board request, 26 Dec 19:10). This audit and
the plan that follows touch only docs. Building needs Main's hand-back first.
