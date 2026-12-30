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
