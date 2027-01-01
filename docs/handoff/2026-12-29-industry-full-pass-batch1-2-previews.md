# Industry full pass: batch 1 and 2 previews (Duet, 29 Dec)

Branch `claude/project-thread-bdn0q8`, board row 234. Nothing in `industry-mod/` has changed: Main still holds it (rows 217
and 233). Every decision is in `docs/superpowers/specs/2026-12-29-industry-full-pass-walkthrough.md`.

- New permanent rule: the Block detail standard in `docs/art/style-guide.md` (also in CLAUDE.md's read list).
- Owner rule: when something needs adjusting, send only the corrected pieces, not the whole sheet.
- Owner rule: each batch also redraws every existing block it touches to the new standard.
- Batch 1 art APPROVED: wooden and iron shafts, Gearbox (toned-down rivets), Flywheel, Item Pipe tiers, Fluid Pipe,
  Emberforge redraw, Mechanical Press redraw. Turning machines take a shaft on the back; the Press also from the top.
- Batch 2 art APPROVED: metal blocks, raw blocks and nuggets; Cinderite ingot, raw, crushed, sifted, plate, ores on
  blackstone and basalt (v3, every face); Blazing Charge (first version: hotter Ember Charge); Sawmill; Pump.
- Preview scripts: `tools/industry_art/rework/batch1/` and `batch2/` (paths point to cloud folders; textures are made from
  vanilla 1.20.1 and our own art). Rendered with `base.ao_image` (smooth-lighting corner shadows).
- Batch 2 also: Ember Smelter redesigned as a round crucible kiln pouring into a mould, five trim tiers (v4 APPROVED, `batch2/sm3.py`); molten Steel and Runesteel from vanilla lava (`batch2/molten.py`).
- Building waits for Main to hand back `industry-mod/` (Industry 1.17.0 on `main-session/full-audit-28dec`).
- Batch 3 (30 Dec): Storage Bins v2 APPROVED (framed cabinets with drawers that slide out a little on use, upgrade
  brackets; `batch3/bins2.py`); Bin Controller v2 APPROVED (ledger desk with a backpack rack; `batch3/ctrl2.py`).
  Still to draw: the upgrade items (capacity, stack, void) and the Compacting Bin.

## 30 Dec update (Duet)
- Compacting Bin cut. An optional Compactor block (wooden screw press in the bin cabinet frame) joins the bin network,
  stores compressible items packed and always gives ingots back. Preview v1 sent, waiting on the owner.
- Sawdust: fuel, composter, Mixing Vat bone meal; 4 Sawdust = 2 Particle Board; 4 Particle Board = 1 oak plank.
- Pin Board (new decor, approved idea): wall board that joins side by side; Sticker Base (paper + slimeball, 8) + dye =
  shape sticker, + any item = picture sticker (item kept), + paper = Sticky Note (written text pops up when looked at).
  Real items can be pinned; pinned maps show the map. Preview v1 sent. Scripts: tools/industry_art/rework/batch3/pin*.py.
- Pump (approved numbers): water endless from a 2x2 pool; a lava source gives 2 buckets; lava 1 bucket every 4 s, water
  1 a second; 8-block reach; all in the config.

## 30 Dec, batch 4 (Duet): all approved, previews only
- Rune Core redrawn on the Armillary shapes (rune stone from deepslate, banded flagstones on every face, carved glyph
  panels, Core brass); rings are 32 tiles with one unbroken glowing groove (renderer draws each 16-tile ring model twice,
  the second turned 11.25 degrees). Pylons show the gem grades in their own colours (owner: the gems keep their colours).
- Heart Crystal: nine solid tapering spikes; Resonant Heart: heart-shaped piece of that crystal; the four gems share one
  cut shape at 8/10/12/14 px; Core Link: a round crystal ball, no stand (Voidstone version for every dimension); sigils.
- Rune Table, Rune Pedestals, Quarry Controller (brass rune dial), Quarry Pillar tiers by band metal.
- Sawdust item and Particle Board block drawn; 4 Particle Board now make 2 oak planks (owner).
- Scripts: tools/industry_art/rework/batch4/ (core4, ring5, gems4, gems5, rq4 and their renderers).
- Next: batch 5 (Voidstone, plan section E).

## 30 Dec, batch 5 (Duet): approved, previews only
- Voidstone ore on end stone (every face), Voidstone Shard, Void Pouch, Void-bound Ember Smelter (Press and tank trims follow
  in the art redo).
- Void Link is a small clip-on part (stepped Voidstone collar, starry lens, thin dyed pairing ring) for any block face or any
  pipe; every pipe kind must accept it (owner).
- Bins' x16 capacity upgrade is Cinderite, not Runesteel (owner), so every tier ladder ends Moonsilver, Cinderite, Voidstone.
- Scripts: tools/industry_art/rework/batch5/, bincin.py in batch3. Next: batch 6 (gear made at the anvil, plan section F).

## 30 Dec, late: batch 6 grapple parked, batch 7, pause
- Grapple Gun and Rope: v6 at 16x16 (batch6_grapple_16_v6.png) got "Needs changes", then "Just move one. Skip this ...
  We can circle back". Not approved. Redo from his reference in the art-redo batch, together with the unanswered Builder's
  Wand v3 and Tool Belt v3. Parts Pouch goes back to its first art.
- Batch 7 approved numbers (plan section G): Harvester 9x9, Tree Feller 10x10 in front about one tree every 30 s (drops
  logs, saplings, sticks, apples and some Sawdust for item pipes), Rancher 15x15 about one job every 5 s (no breeding,
  Animal Feeding Trough does that), Sprinkler 9x9 fed from a tank or a Pump; one size each, no tiers, all in the config
  with "follow Serene Seasons" on.
- Batch 7 previews v1 sent (batch7_working_world_v1.png; scripts in tools/industry_art/rework/batch7/), with the proposal
  that the Sprinkler runs on water alone (no shaft; not answered). Owner 23:44: "The only good one is the first one." The
  Harvester is approved; the other four are rejected and get redrawn from scratch after asking what he wants from each.
- The owner asked for a break at 23:43 UTC (17:43 his time). Stopped there. Next session: ask whether to go on, then get
  his look at batch 7 before batch 8 (Discovery). Keep asking between steps because of his usage limit.

## 31 Dec: batch 7 redraw, flicker check, batch 8
- Reference textures from the owner's PC (Create, Farmer's Delight, Supplementaries, Ars Nouveau, Animal Feeding
  Trough) were used for study only; they stay out of the repo. Lesson: chunky bodies with one bold working part.
- Batch 7 approved: Harvester v1, Tree Feller, Rancher v3, Sprinkler, Weather Ward v2 (scripts batch7/b7.py, b7b.py).
- New permanent rule: no overlapping faces. tools/art_checks/zfight.py checks a models folder (and --fix moves the later
  element's face out 0.1 px). All 155 preview models fixed. The preview scripts don't run the fix themselves, so run
  `python3 tools/art_checks/zfight.py --fix <models>` after any script and again before the build; it must say 0.
- Batch 8 approved: Clockwork, Chain and Lens Shapes (each hole cut from its item), Clockwork, Cinderite Chain, Void Lens,
  Workshop Notes, new Emberbrass and Steel Gear art, the Artificer villager, the three workshops v2 and the telescope v4
  (scripts batch8/: b8a villager, b8c items, b8d workshops, b8f telescope).
- Added to the plan for batch 9: a craftable working Telescope (constellations and shooting stars), owner's idea.
- Next: batch 9, decor and fun (plan section I). Ask between steps for the owner's usage.

## 31 Dec, later: batch 9 approved
- Music Cylinders: name approved; songs made from hand-written notes played by the FluidR3 GM sound bank (MIT) through
  FluidSynth (tools/industry_art/rework/batch9/mband.py, cog.py, starlit.py); smooth hand-offs between instruments.
  Credit FluidR3 in CREDITS-SOUNDS.md when built. Ten more songs to write with the same method, names in vanilla style.
- Kettle with 17 teas and two add-ins, Teacup from fired clay (recipe checked against the pack at build time).
- Building blocks (b9a.py, b9ar2.py) and fun pieces (b9b.py, b9d.py, b9e.py) approved; previews in
  aof-previews/industry/rework/batch9_*.png. All models passed tools/art_checks/zfight.py.
- Next: batch 10 (other mods), then 11 (art redo incl. the parked Grapple, Builder's Wand, Tool Belt), then 12.

## 31 Dec, 19:17 UTC: batch 12 paused (owner: "Pause for now, my usage resets around 6")
- Done and approved: recipes (2026-12-31-industry-recipes.md), journal outline at 13 tabs and its tab icons; journal full
  text written (2026-12-31-industry-journal-text.md, owner chose "Finish batch 12" after reading the summary).
- Written, not yet sent: JEI info pages and config (2026-12-31-industry-jei-config.md).
- Left in batch 12: quests request to Main, the list of cut blocks and files to delete (found: ember_engine,
  sorting_station, storage_bridge, wisp_lantern, pickaxe_upgrade blockstates, models, textures, loot, recipes, journal
  entries and their Java packages engine/, sorting/, runecore/WispLantern*), board row 234 and the hand-off to Main.

## 1 Jan 2027 01:10 UTC: batch 12 finished; design complete
- Owner 01:03 UTC "continue". Written: quests request to Main (2026-12-31-industry-quests-request.md, 39 quests), delete
  list (2026-12-31-industry-cleanup-list.md). JEI and config (2026-12-31-industry-jei-config.md) written before the pause.
- Board row 234 set to DESIGN COMPLETE; request to Main added (hand back industry-mod/, take the quests).
- Next session: nothing to design. The build starts when Main hands industry-mod/ back: follow the rework plan's batch
  order, use the approved scripts in tools/industry_art/rework/ for art, run zfight.py on every model, check the modded
  names on the PC, make the other ten Music Cylinder songs (tools/industry_art/rework/batch9/mband.py method), add FluidR3
  GM (Frank Wen, MIT) to CREDITS-SOUNDS.md, and the small Buddies change for the Mailbox. In-game testing needs Colten's PC.
