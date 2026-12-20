# Hand-off: Storage & Industry, Chapter 5 (Main, Industry chat, 20 Dec 2026)

Branch `main-session/industry-ch1`. Not released, not installed, not seen in game.

- **Crate search across touching crates: built.** With more than one Iron-bound-or-better crate touching, typing in the
  search box lists matching items from all of them (`CrateMenu.findAll/takeFound`, `CrateScreen.drawFound`, messages in the
  new `Net`). Click: a stack; right-click: half; Shift: to the inventory; with something in hand: put it in. The unsure
  rows are left out. Crates on one Moonsilver channel count once. In-game test `CrateTests`; the screen itself is unseen.
- **Alloy Crucible and steel items: look drawn, waiting for Colten's approval.** `tools/industry_art/crucible/`
  (`crucible.py` writes the models and icons, `preview.py` has the pour's beat sheet in `angle()`). The files are NOT in the
  mod's assets yet: run `crucible.py <assets>` once he approves.
- **Planned machine:** up to 3 ingredients, own fire or shared heat, `aof_industry:alloying` recipes. When the metal is ready
  you pull the lever (right-click the pot) and it pours; a redstone pulse or the Auto-output upgrade pours for you.
- **Open question for Colten:** steel from overworld things only, or with Brimstone from the Nether (the approved 13 Dec
  design, section 10, says Brimstone; the 19 Dec chapter list for Ch 5 doesn't name it).
- The Item Pipe is weathered iron (his pick); the other two materials are deleted.
