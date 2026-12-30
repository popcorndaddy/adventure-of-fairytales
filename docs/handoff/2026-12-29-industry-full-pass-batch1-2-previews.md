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
