# Hand-off: Storage & Industry, Chapter 5 (Main, Industry chat, 20 Dec 2026)

Branch `main-session/industry-ch1`. Not released, not installed, not seen in game.

- **Crate search across touching crates: built.** With more than one Iron-bound-or-better crate touching, typing in the
  search box lists matching items from all of them (`CrateMenu.findAll/takeFound`, `CrateScreen.drawFound`, messages in the
  new `Net`). Click: a stack; right-click: half; Shift: to the inventory; with something in hand: put it in. The unsure
  rows are left out. Crates on one Moonsilver channel count once. In-game test `CrateTests`; the screen itself is unseen.
- **Alloy Crucible: built** (`crucible/`, `anim/CrucibleMotion`, `client/CrucibleRenderer`). Colten, 20 Dec: "the design is
  incredible", with one correction: the metal must come out of the spout. Fixed: the rim has a gap there, the metal runs
  along the spout and falls off its front edge, and its surface stays level while the pot tips. Up to 3 ingredients
  (`aof_industry:alloying`, same shape as pressing without a die), own fire or shared heat. Ready metal waits in the
  pot. **The mould holds one ingot** (Colten, 20 Dec: "just one at a time, when it cools and you right click it to pop out
  you can pour another one in"): right-click pours one, it cools, right-click pops it out, and so on until the pot is
  empty. One pour takes 90 ticks. A redstone pulse pours one; the Auto-output upgrade keeps pouring; pipes and hoppers can
  empty the mould. The pot's level drops with each ingot.
- **Steel** = 3 iron + 1 Emberbrass, makes 4 (400 ticks). Colten, 20 Dec: Overworld, but "coal in the recipe makes no sense,
  maybe combining two metals". The second metal is Main's pick. No Brimstone in steel. The crucible also makes Emberbrass
  (a double batch at the press's ratio). Plate and gear come from the press.
- Crucible recipe (Main's pick): 2 iron plates, 4 brick blocks, a cauldron, a furnace.
- Art: `tools/industry_art/crucible/` (`crucible.py` writes it, `preview.py` draws the pour from the same numbers).
- Steel has no use yet beyond its plate and gear: Ch 6's Crusher and Sifter should ask for them.
- Tests 20 Dec: in game 38/38 (`CrucibleTests`, `CrateTests`), `run_crucible.sh` 11/0. Unseen: every screen and animation in
  game, and JEI.
- The Item Pipe is weathered iron (his pick); the other two materials are deleted.

## The test world (20 Dec)
Minecraft's test launcher ignores `level-type` and builds a normal world with a random seed, so gravel, cave water and
animals got into scenes: water wheel tests failed about one run in four with nothing wrong in the mod. `run.sh` now swaps in
a bare stone floor, and the water tests have passed every run since. One other test, `breakingAPipeDropsWhatItCarried`,
still fails now and then ("found 0"). Tick-by-tick traces of passing runs show the pipe dropping all 4 every time; being
looked into (suspect: the chunk's items aren't loaded yet when the test counts them).
