# Handoff: #193 quality pass, audit (Claude Duet, 13 Dec 2026)

Done: audited every texture, the Buddies GeckoLib animations, the butterfly model and both mods' text. Result and
previews in `dev/quality/audit.md`; preview scripts in `tools/quality/`. Nothing in the game was changed.

Next: the owner picks which of the nine weak spots (and the two lower-priority ones) get reworked, and whether the
Mystical Bees items wait for the planned full Bees redesign. Then redraw one batch at a time from scratch, researched
against vanilla 1.20.1 (`InventivetalentDev/minecraft-assets`, branch 1.20.1) and the pack's mods, previewed at true
size before anything is committed to the mod. Animations follow `docs/animation-directive.md` with `tools/anim/anim.py`.
Main builds and releases; Duet doesn't bump versions.
