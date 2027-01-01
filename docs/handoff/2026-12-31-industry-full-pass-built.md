# Storage and Industry full pass: built (31 Dec 2026, Main)

Branch `main-session/industry-rework-build`, on top of `main-session/pull-together-31dec`. Board row 237.
Industry **1.18.0**, Weather **1.1.0** (Weather Ward hook). All 12 batches of the approved plan are in.

## Evidence
- In-game test bench (server only): 198 of 198 pass, alone and with the other mods the pack ties into loaded beside it.
- `tools/ci/run_checks.py`: 0 problems. Block models: 1154 checked, no missing texture or overlapping face.
- **Not done: no run in a real client.** Screens, renderers, sounds, the Journal's look and JEI pages have only been compiled.
  The songs' loudness was measured, not listened to. Status is therefore BUILT, not VERIFIED IN-GAME.

## Batch 12
- Journal rebuilt by `tools/industry_data/fullpass/journal.py`; JEI pages by `b12_jei.py`; both fill `{names}` from the config.
- Questbook: 312 quests. Two new rows in First Days (Working the World, Gear from the Anvil) hang off the Diamond Pickaxe,
  which moved up with Enchanting and the portal to make room. Old quest keys were kept, so finished quests stay finished.
- Hidden advancements `aof_industry:quests/*` for quests any one of several items completes, and one for waking the Rune Core.
- Sawdust composts (30%), and 8 with 250 mB of water make a Bone Meal in a Mixing Vat. Sawmill has a JEI category.
- Adventure Book: Workshop page updated, Sorting Station page replaced by Bins.
- The five cut blocks stay registered only as hidden holders that turn into their ingredients in old worlds.

## Different from the design, or left out
- Paragliders' warm air over an Emberforge: that version has no tag or setting for it.
- Serene Seasons slowing water wheels: not built; the Journal doesn't claim it.
- Supplementaries' faucet with our tanks: not checked.
- Art the owner hasn't previewed: 8 extra Snow Globes, 8 extra Sky Lantern colours, 6 sticker shapes, the extra cylinders and teas,
  3 rare blueprints, Old Gearwork, the Chain Line recolour, the grapple claw. Also new: 10 songs and the workshop notes' text.

## Installed on Colten's PC (31 Dec, game closed)
28 files copied, the four jars' hashes match this branch. Saves and the replaced files are backed up in the instance's
`Claude outputs/backup-31dec-before-industry-1.18`; the old jars are in the Recycle Bin.
`Update Pack.bat` follows the released branch, so running it before this is merged would put the old version back.

## Next
Owner's in-game look. Nothing has been merged to `unpack-pack`, no pack version or zip was made.

## 1 Jan: the Rain Barrel's tap (Industry 1.18.1)
Owner: the tap was flat and should look like a true faucet that works. Redrawn (`b13_tap.py`) with a flange, valve, lever handle and
turned-down spout. An empty hand turns it; it fills a cauldron, Kettle or tank in front of it, or a block below that, and over bare
ground it runs without emptying. Config `rainBarrelTap`. Bench 199/199; not seen in a real client.
