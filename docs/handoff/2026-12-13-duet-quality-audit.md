# Handoff: #193 quality pass, audit (Claude Duet, 13 Dec 2026)

Done: audited every texture, the Buddies GeckoLib animations, the butterfly model and both mods' text. Result and
previews in `dev/quality/audit.md`; preview scripts in `tools/quality/`. Nothing in the game was changed.

Next: the owner picks which of the nine weak spots (and the two lower-priority ones) get reworked, and whether the
Mystical Bees items wait for the planned full Bees redesign. Then redraw one batch at a time from scratch, researched
against vanilla 1.20.1 (`InventivetalentDev/minecraft-assets`, branch 1.20.1) and the pack's mods, previewed at true
size before anything is committed to the mod. Animations follow `docs/animation-directive.md` with `tools/anim/anim.py`.
Main builds and releases; Duet doesn't bump versions.

## Update 13 Dec 17:00 (Chicago)

Owner decisions so far:
- Stormforged platings: keep the originals, no change.
- Stormforged Plate: the framed version (same frame as the platings, zigzag bolt that flashes). Installed.
- Storm Charge, Storm Core, Royal Seal, Thunder Bell: approved as drawn. Installed.
- Crown Sigil: a rune circle with a three-point crown in the middle (the first center mark read as a cactus). Installed, now a 2-frame glow.
- New `.mcmeta` files written for the animated ones (frame counts changed). Not tested in game.
- Sources: `tools/quality/bees_plate.py`, `bees_small_items.py`, `bees_crown_sigil.py`; previews in `dev/quality/bees_materials/`.

Still waiting on the owner: pollens, resins, nursery wax and wardweave (preview v1); whether the Stormforged sword, axe, shovel, arrow and shield get a light touch or a full redraw; whether Bramble's model horn should match the new horn icon.
