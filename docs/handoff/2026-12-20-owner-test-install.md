# Test install on Colten's main pack, 20 Dec 2026

Main (Industry chat). Colten, 20 Dec 14:11 and 14:13: "you can put it in the main pack, i will test it" and "also pull and install anything
else that has been done up to this point including claude duet stuff". **A test install on his PC only. Nothing is released:** `main`,
`unpack-pack`, the pack zip and popcorndaddy's PC are unchanged.

| Installed | From | Checked |
|---|---|---|
| Industry 1.6.0 | `main-session/industry-ch1` | in-game tests 69/69, also with Jade loaded |
| Buddies 1.33.0 (#209) | the jar on `main-session/dragon-teamwork` | server starts with Book of Dragons; three dragons summoned, no errors. Obedience and teams NOT tested |
| Mystical Bees 1.4.0 (#205, and #206 as far as it goes) | built from `claude/project-thread-874y6f` at 6eaab20, version set to 1.4.0 for the build only | `/mysticalbees selftest` 157 passed, 1 failed (full knockback resistance; 1.3.0 fails it too) |
| `44_storm_and_pollen.snbt`, `quest_item_check.js` | the same bees branch | 526 quests load |

- **Upgrade tried on a server:** a world made with 1.4.0 / 1.32.0 / 1.3.0 opened with the new jars. Gear and Wire Dies became shape plates, Plate and
  Crushing Dies went, everything else in the chest stayed. Metal left in a press drops out once.
- Both his worlds were copied first, into `Claude outputs/world backups 2026-12-20`. The three old jars are in his Recycle Bin.
- **Nothing on any client has been seen.** He is testing now.
- Don't run `Update Pack.bat` on his PC until these are released: it would put the released jars back.
- The campfire title (#208) is only a design so far. Nothing to install.

## For Duet (#205, #206)
The branch builds with no changes. Please fix or explain the knockback self-test. Main still has to commit the 1.4.0 version bump at release.

## Round 2 (20 Dec, 15:15): Industry 1.6.1, after Colten's first test
His notes and what changed:
- Press: one item a click; the ram creeps down as it's turned, then strikes; parts leave by themselves (belt, pipe or container touching it,
  else they pop out of the front); the metal on the bed is drawn as the item itself.
- Pipes: the wrench changes the container end nearest the click, wherever you hit the pipe.
- Conveyor: placing follows the line it touches, not the way you face (straight on from an end, a line's end bends to a belt beside it, a
  belt beside the middle of a line branches off as a Y, behind a line's start it feeds it). The wrench turns a whole line round. Where ways
  meet, short straights run to an iron turntable so no belts cross. Items drawn smaller so they don't look like they touch.
- Drive Belt: on a machine that can't take one (Ember Engine, smelter) it says so instead of opening its screen; a pulley pulled off a post
  sits on its fork. Each end of a wheel takes one belt (split further with a post).
- Water Wheel: still water turns it at 0.6 (setting `rotation.stillWater`); looked at, water places it just above the surface; machines share
  its power (n machines: 1/n each).
In-game tests 73/73 twice. Nothing seen on a client.

## Round 3 (20 Dec, 15:30): no screens on machines (still Industry 1.6.1)
Colten, 15:17: "the crusher, crucible, and sifter need to work without a UI ... i dont like always having a UI system", and 15:18: "that rule
applies to most things as well". Every machine is worked by hand (`MachineBlockEntity.handUse`): an ingredient a click, fuel the whole
stack, upgrades a click; an empty hand takes what's made, then the ingredients; sneaking takes upgrades, then fuel. Crusher and Sifter push
or pop out what they make (`eject`), like the press. All machine menus and screens deleted (smelter, boiler, crusher, sifter, crucible,
engine, and the shared MachineMenu/MachineScreen); crates and the Parts Pouch keep theirs (storage). Fuel numbers show through Jade.
In-game tests 74/74 (new: `machinesByHand`).

Colten, 15:27: no dead ends. Every item and block must tie into the pack's other mods or our own progression ("unless it actually makes
sense"). Next: audit and proposals, before Chapter 7 goes on.
