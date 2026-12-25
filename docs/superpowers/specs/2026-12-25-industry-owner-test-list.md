# Storage & Industry: owner's test list (25 Dec 2026)

> **Status:** DONE, merged into `main` 25 Dec 05:40 (Duet, `claude/project-thread-wiqmxr`); not compiled, Main compiles and installs. From Colten's phone note "Modpack stuff", 24 Dec 21:49 his time:
> "Go through this list and fix this one thing at a time. DO NOT touch the ones with a yellow check next to it, only the
> unchecked ones." Checked items are left alone. Each line gets DONE (commit) when fixed.

DONE: 1 (1990b951), 2 (aba9b346), 3 (6fd308a5), 4 (the cursor ran ahead of the pickaxes at work, so a stop dropped their blocks; it now goes back to the earliest unfinished one, and waits for an unloaded chunk instead of passing its blocks). 7 (particles.py: every block model breaks into a whole material texture). 8 (in part: the Core holds the items, gems add room, light reddens, Jade, broken Core keeps them in its item; more room after four Radiant gems asked). 9 (outline alpha 0.18 and faces between outline blocks left out, so it no longer stacks up). 10 (the Core is placed where its held outline shows it). 11 (thin white outline only). 12 (outline toggle works while running). 13 (own start and stop sounds, from the beacon). 14 (idle pickaxes shared among the standing pillars, none where one was broken). 15 (Speed, new Pickaxe Upgrade, Efficiency; four of each at most; icon preview sent). 16 (in part: sigil marks faced into the block and read mirrored; now they face out the right way round, and the Rune Table glyph too. Which sigils go on the Quarry: to ask). 17 (Spectacles drawn last, after the weather, so Fabulous graphics or shaders no longer hide them behind blocks; needs an in-game check). 8 finished: up to 8 extra Core Pylons anywhere in range join the Core (owner chose "More pylons"). 6 (the Core screen is drawn larger, as large as fits up to 1.75x in whole pixels; tooltips stay normal size). 16 finished: Plenty and Mending Sigils go on the Quarry Controller (Plenty: chance of an extra drop; Mending: the experience it mines repairs the pickaxe, owner 25 Dec). 18 (updates sent while you watched went through load(), which reset the animation to idle; now they reach readSync. The ingredients also float in from the Core or chests before each new part is crafted). 5 (our pop-ups now use the dark achievement look, a little bigger (1.15x) and lower). Also from the screenshots: one chute in the middle of a double chest; Jade shows a Drive Belt when you look at it.

Storage and Industry, unchecked, in the note's order:
1. Resonance Attuner: a visible glass container that shows it can and should be filled with Raw Resonance, filling up as it does.
2. Resonance going into Cells should flow like the other streams (crystals to the Extractor).
3. Crystals should fade slowly as their Resonance runs down (now on or off).
4. The Quarry doesn't mine perfectly: it skips blocks in rows and keeps moving forward.
5. The pop-out tabs (when something finishes) sit too high on the screen.
6. The Core's screen is too small and hard to read; make it bigger.
7. Blocks show a horrible texture when broken; they need their own breaking particles like every other block.
8. The gems shouldn't hold the items, the Core does: gems add to the storage; their light turns red as it fills; a way to add more
   once all 4 big gems are full; Jade shows how full they are on the pillars.
9. The Core's outline must be 75% or more see-through ("I worded this wrong, it's my fault").
10. The Core outline shows the structure above ground, but once placed it sinks one block: the ghost blocks should count as the
    whole structure, so even when the Core is placed (floating a block up) the ghosts are where they need to be.
11. The Quarry's outline: just a thin white line round its dimensions, no colours or numbers ("too busy").
12. The outline can be toggled whether the Quarry is running or not.
13. The Start button sounds like a piston; it needs its own sound.
14. The pickaxes float where a pillar was even after it's broken; spread them among all pillars, not one.
15. Upgrades: speed, more pickaxes, fuel use; up to 4 each, and no more once there are 4.
16. The sigils are backwards and can't be added to the Quarry as they should.
17. The Spectacles don't work through stone; they should work through any block.
18. The Assembler's animation doesn't show when crafting from the Core or the Assembler screen (or it's very fast for simple blocks).

Outside this mod (after the list):
- A "Rift Blade" that opens a rift portal you walk into to go straight home (an idea; design first).
- (The books note is checked: left alone, owner 25 Dec.)
