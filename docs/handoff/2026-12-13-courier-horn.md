# Handoff, 13 December: Bramble's Courier Horn icon (#192)

Branch `claude/project-thread-2zwkhh` (cut from `creature-mind-integration`). Not built or seen in game yet.

## Done
- New item icon `buddies-mod/res/assets/aof_buddies/textures/item/courier_horn.png` (16x16, 17 colours), drawn by hand
  in `tools/item_art/courier_horn.py`. Rebuild it with `python3 tools/item_art/courier_horn.py --write`.
- The design: an ivory goat horn with a gold rim, a rabbit-hide band and a feather (matching the recipe: goat horn,
  rabbit hide, gold nuggets, feather), plus the two copper bells from Bramble's GeckoLib model horn, hanging from the
  rim on a gold chain.
- How the owner got there: round 1 offered a brass herald horn (like the model) and a dressed goat horn; he said
  "Neither, redraw", then "combine 2 and 3 so it looks more like 3 but has the bells of 2". Bells under the horn read as
  a bird's feet, so they hang from the rim at the left. He picked the gold chain over a leather cord.
- No model change: `models/item/courier_horn.json` stays `item/generated`.

## For Main
- Merge the branch, build Buddies, and check the icon in a slot and in hand in game.
- The old design drafts are deleted; only the approved grid is in the script.
