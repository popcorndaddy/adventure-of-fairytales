# Hand-off: Storage & Industry Chapter 1 (Main, 19 Dec 2026)

Branch: `main-session/industry-ch1`. Industry 1.5.0 is built into `overrides/mods/` on this branch only; it is
**not released** and **not tested in game**. Colten said he'll test it himself (19 Dec, "build the stuff first, ill
test it"). Design: `docs/superpowers/specs/2026-12-19-industry-chapter1-design.md` (approved).

## What's in it
- **Artificer's Anvil** and **hammers** (iron, Emberbrass, Moonsilver): `industry-mod/src/com/aof/industry/anvil/`,
  motion in `anim/AnvilWork|AnvilMotion|IngotShape`, client in `client/AnvilRenderer|MetalLook|AnvilSparkParticle`.
  Art from `tools/industry_art/ch1/anvil.py` and `icons.py`. Sounds: Minecraft's own anvil sound, referenced in
  `sounds.json` (owner: "stick to the minecraft default noise"); the beat tick is the campfire crackle.
- **Artificer's Wrench**: `wrench/` (FaceMode, Faces: pure and tested; FaceGate wraps each face's item handler;
  WrenchItem acts in `onItemUseFirst` so it beats the block's own screen). Machines and crates save `Faces` (absent =
  all Both, so old worlds are unchanged). Machines' output pushing and crate feeding respect faces. Client overlay:
  `client/WrenchOverlay` (face frames on the looked-at block, crate-to-machine feed lines within 16 blocks). A crate's
  no-side capability (Leafy's learning code, null side) stays ungated.
- **Parts Pouch**: `pouch/` (9 slots, NBT in the item, `aof_industry:parts` tag, vanilla one-row chest screen).
- **Artificer's Journal**: a Patchouli book (`patchouli:guide_book` with `aof_industry:artificers_journal`) in the
  shared book screen. books-lib now syncs a third copy into `industry-mod/src/com/aof/industry/books`. Pages from
  `tools/industry_book/journal.py` (`book_check2` 0 problems). Theme from `tools/book_style/export_assets.py`
  (brown leather, gear tab). Running that exporter re-touches the other two books' PNGs: I reverted those.

## Recipes I picked (spec gave the ingredients only)
- Parts Pouch: shapeless, 2 leather + 1 string.
- Wrench: `I I / I / N` as the spec says. Journal: book + iron nugget (Patchouli shapeless book recipe).

## For the owner to decide
- The redesign's chapter table puts the Hearth Smelter (Ch 2) before the press (Ch 3), but the recipes need the
  press first (the smelter takes an Emberbrass plate, which comes from the press). The journal follows the recipes:
  1 Anvil, 2 Press, 3 Smelter and crate. Ask Colten whether to keep that or change the smelter recipe.

## Checks
`run_checks.py` 0 problems. AnvilTest 22/0, WrenchTest 13/0, AnimTest 74/0, CrateSort 9/0, Carry 4/0.
Install on the PC needs Colten's go-ahead (game closed, keep 1.4.0 in the Recycle Bin).

## Update, 19 Dec evening: redesign v2 and the rest of Stage I
- Approved (21:37): `2026-12-19-industry-redesign-v2.md` (heat as the only power, sigils, Rune Table, Rune Core,
  revised 15 chapters), `2026-12-19-popups-design.md`, `2026-12-19-teams-design.md`.
- Built (Industry 1.6.0 on the branch):
  - Ch 2: Hearth Smelter needs iron plates only; Ember Charge crafted by hand (dust + coal = 2); new recipe type
    `aof_industry:hammering` (Raw Emberstone into 1 Ember Dust on the anvil, drawn as the item breaking down);
    `anvil/AnvilResults` picks hammering recipes before plates; JEI "Artificer's Anvil" category lists every metal's
    plate (from tags) and the hammering recipes.
  - Ch 3: Hand Crank (`crank/`, `client/HandCrankRenderer`, `anim/CrankMotion` + CrankTest 9/0). Machines gain
    `acceptsRotation()` / `turn(face, ticks)`; the press accepts it: 75% speed, no fuel, no fuel lit while turning.
    Art from `tools/industry_art/stage1/crank.py`; preview `dev/stage1/crank_turn_sheet.png`, `crank_held.gif`.
- Not done yet: the crank's look is waiting for Colten's approval; the teams change to Moonsilver channels; journal
  pages (owner: the book waits until the items are done). Nothing tested in game.

## Update, 19 Dec 22:10: crank and press redesign (owner's concept)
- The crank now turns continuously while held (owner: "one full smooth rotation"): `anim/CrankMotion.next` spins up
  over ~5 ticks to one turn a second and coasts down over ~9 ticks; client-ticked angle, interpolated per frame.
  CrankTest 10/10.
- The Mechanical Press is redesigned from Colten's rough concept (inspiration, not a copy): open four-post frame,
  brass trim, steel posts, dark iron beams with brass caps, a brown base, stepped steel bed and platen, a wooden
  hand-wheel on the screw (replaces the side gear and turns as the flywheel did), tie rods a crank sits on.
  Textures `tools/industry_art/stage1/press_art.py` (tiers recolour the trim), parts in
  `tools/industry_data/machines_models.py`. Preview `dev/stage1/press_redesign.png`, `crank_spin.gif`.
- **Careful:** `tools/industry_data/gen.py` is out of date: running it deletes the anvil, the crank and the newer
  crate files and rewrites the language file. Only the press files were written from it (filtered writer). Fix or
  retire it before using it again.
- Owner (22:06): other outdated blocks get remade later, once the mod is finished; only the press for now.

## Update, 19 Dec 22:20: press from the owner's concept render, crank on top
- Press parts rebuilt from Colten's second concept (slate base with a copper strip, grey platform, stepped bed, steel
  posts on copper feet with copper collars and dark caps, copper side beams with rivets, grey top plate, copper hub;
  a wide platen with brass bolts hung from the screw; a nut that turns while it works). Textures: press_art.py
  (press_trim/post/beam/plate/platen/base/wood); the old press_wheel and hand_crank textures are deleted.
- The Hand Crank sits on top of the press (owner): same block, restyled in the press's textures (copper arm, steel
  hub, wooden handle). Any face still works for other machines later.
- New preview renderer `tools/industry_art/zview/zview.py`: reads the real model JSON, depth per pixel, Minecraft's
  face shading. The old box-sorting previews drew posts over beams wrongly; use zview for model previews from now on.

## Update, 19 Dec 22:40: owner rejected the boiler, pipe and press art as flat; rework in progress
- Owner (22:20): the boiler, pipes and press textures are "beyond basic": no depth, texture or colour; the crate is
  the standard. Owner (22:22): maximum-quality art and design is a requirement (skill update proposed to him).
- Done so far (WIP, not for review): `tools/industry_art/kit/` paints each face at its exact size into one sheet per
  model (`kit.py`), and `models.py` rebuilds the press (all tiers), platen, nut, crank, boiler and pipe with real depth
  (brick fire-box, octagon drum with hoops, flanges, valve, gauge, recessed door). z-fighting fixed (no overlapping
  coplanar faces). zview's sampling fixed.
- Still wrong: the faces are painted by code rules, which the style guide forbids. Next: hand-draw every face of
  about 4 px and larger as pixel grids (about 25 per model; thin strips can stay simple), compare beside the crate and
  Create at close range and at play distance, critique, then show the owner. The old flat textures (press_*.png,
  boiler_*.png, heat_pipe*.png) and scripts (stage1/press_art.py, stage1/crank.py, stage2/heat_art.py) are to be
  deleted once the kit's models are approved. The Ember Boiler and Heat Pipe code works and is tested (HeatTest
  10/10); only the art is pending. Water Wheel and Create support are still to do.
