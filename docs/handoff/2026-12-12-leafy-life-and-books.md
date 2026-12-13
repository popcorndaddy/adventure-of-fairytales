# Handoff, 12 December (late): Leafy brought to life, books cleaned up

**Installed on the owner's PC:** Buddies 1.28.1, Mystical Bees 1.1.5 (only the guide files changed from 1.1.4).
Branch `creature-mind-integration`, not yet merged to `main` (the release branch).

## Done
- Leafy: mood faces, gaze, blinks, wince; nine expression animations; worn Sorting Charm with pendant physics
  (`LeafyTravelerRenderer.Model.charm`) and `receive_charm` animation (chime when it lands); curious only when
  investigating. Owner's rule (briefing rule 15): Leafy is a living character with feelings.
- Learning fix: `LeafyLearning.leafyMoved` subtracts his own moves during a player's visit. **The owner must run
  `/leafy forget all` once** to clear the false lessons saved before 1.28.1.
- Traveler's Staff: hand-drawn icon, 3D held model (`forge:separate_transforms`, gem lit with `forge_data`),
  all from `tools/item_art/traveler_kit.py`.
- Book of Creatures rewritten for one spread per entry; species text shortened (see AUTHORING limits in
  FieldGuideWriter's comment); `tools/creature_check.sh --pages` + `tools/creature_book/layout_check.py`.
- Mystical Bees guide names shortened (`tools/mb_book.py` now writes into the repo).

## Waiting on the owner (in game)
Pendant swing, staff position in hand, gem glow, the book pages, multiplayer. Ask before testing on his PC.

## Next
Storage and Industry (task #175), then the Adventure Book restyle (#176), Mystical Bees redesign (#177), text audit (#178).
