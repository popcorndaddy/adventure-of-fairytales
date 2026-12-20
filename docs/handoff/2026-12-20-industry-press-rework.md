# Storage and Industry, the press rework: handoff, 20 Dec 2026

Branch `main-session/industry-ch1`, board row #190 (Main, Industry chat). **Built.** Colten asked for it and approved the look
on 20 Dec ("the rest looks pretty good"), asking for a plate that looks like a plate (redrawn), the crank to keep working
(it does), and an engine that's harder to get than the Water Wheel (it needs steel and an Ember Boiler).

- **Press** (`machine/MechanicalPressBlockEntity`, `press/PressBlock`, `client/PressRenderer`): no screen, no dies, no fire, no
  shared heat. Right-click with metal, a shape plate or an upgrade; an empty hand takes parts, then metal; sneaking with an
  empty hand takes off the shape plate, then upgrades. Slots: 0 metal, 1 shape, 2 parts, 3 Speed, 4 Auto-output.
- **Recipes:** `"die"` is now `"shape"` in `aof_industry:pressing`. Crushing, Ember Charge and Emberbrass left the press. The
  crucible makes Emberbrass at 2 copper + 1 gold + 1 Ember Dust = 2.
- **Ember Engine** (`engine/`, `client/EngineRenderer`): fuel by hand, hopper or pipe; turns up to 4 machines through Drive Belts
  at `rotation.engineSpeed` (1.5, against 0.75 for crank, wheel and shaft). Burns only while a machine has work.
- **Where things hold on** (Colten, 20 Dec: the crank "needs to sit on top", the side "has nothing to grab"; "the pully should be able
  to sit on top too, the side plate thing looks wrong"): machines say which faces take a crank (`takesCrank`) and a belt
  (`takesBelt`). Press: crank on top; belt on top or on the back. Crusher: both on its sides and back. A top pulley stands 10
  pixels up: at 8, a belt down to a wheel rubs on the press.
- **Wire** (Colten, 20 Dec): the press makes bare Moonsilver Wire. A stick above and below it makes a **Moonsilver Wire Spool**,
  which the Speed and Reach Upgrades now need. Springs are still pressed from bare wire.
- **Icons redrawn as one set** (Colten: they "look awful", "the plate doesn't even match the wire spool"): wire, spool, spring and both
  shape plates, in `tools/industry_art/parts/parts.py`. This replaces his 13 Dec wish to keep the old wire and spring. Each
  shape plate's cut-out is the outline of what it makes.
- `belt/Turner` is what the wheel and the engine share.
- Art: `tools/industry_art/engine/` (`engine.py` writes the models, all four press tiers and the icons; `preview.py` draws them).

## Before release
- **Worlds from 1.4.0:** presses keep their plates and upgrades; ingots, fuel and Efficiency Upgrades in them drop out once.
  Dies disappear, because the items are gone. Tell players in the release notes.
- The Adventure Book (`tools/fairy_book.py`, `industry/press.json`) and `kubejs/server_scripts/checks/fairytale_test.js` still
  describe dies. They match the released 1.4.0, so change them with the release, not before.
- The old bench scripts `tools/bench/*_scenario.py` that use a press are out of date; the in-game tests cover that now.

## Request to Duet (#207)
The press is done here, in the crucible's brick, iron and oak family, so please leave it out of #207. The Hand Crank, Ember
Boiler and Brass Heat Pipe are still yours; the crank now sits next to a much darker press.

## Tests
In game 55 (`PressTests`, plus the older ones moved to the Crusher where they needed fuel or heat). Nobody has seen any of it on
screen in the game.

## Open
Whether the Crusher, Sifter and others lose their screens too. Main suggested: try the press in game first, and keep the Hearth
Smelter's.
