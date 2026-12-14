# Quality pass (#193): Buddies and Mystical Bees audit

13 Dec 2026, Claude Duet. Branch `claude/project-thread-874y6f`, cut from `creature-mind-integration` at c581472.
Nothing has been redrawn yet. This list waits for the owner to say which items get reworked.

How it was checked: every item, block and entity texture in both mods on contact sheets (8x zoom) and in vanilla
inventory slots at GUI scale 3, beside vanilla 1.20.1 references; texture sizes, colour counts and pure-black pixels
measured; every Buddies GeckoLib animation run through `tools/anim/anim.py pops` (snaps and loop seams) and the walk
cycles measured; both mods' tooltip and message text read against `docs/writing-standard.md`.

Previews: `bees_items_true_size.png`, `buddies_creatures.png`; full contact sheets `contact_*_8x.png`.
Scripts: `tools/quality/contact_sheet.py`, `tools/quality/slot_preview.py`.

## Weak spots (proposed for rework)

### Mystical Bees
1. **Stormforged gear** (helmet, chestplate, leggings, boots, sword, axe, shovel, bow + pulling frames, arrow, shield,
   worn armour layers): drawn at 32 px (armour layers 128x64) with pure-black outlines, so in a slot they look finer and
   busier than every vanilla and pack item, against the style guide (16 px, outlines in the material's darkest shade).
2. **Pollens** (bloom, sovereign, warding, charged): one cluster shape recoloured four times; bloom and sovereign are
   both gold and hard to tell apart.
3. **Resins** (royal, storm, ward): one drop shape recoloured three times.
4. **Nursery Wax, Wardweave, Stormforged Plate, the nine Platings**: flat squares with a grid or frame and no depth; the
   plate reads as a framed picture; the bow and boots plating symbols are unclear.
5. **Smaller items** (Storm Charge, Storm Core, Royal Seal, Crown Sigil, Thunder Bell): readable but plain; the Royal
   Seal is hard to read at real size.
6. **The 27 bees**: all are the plain Productive Bees bee tinted two colours from JSON; none has a look of its own.
   This overlaps the planned full Mystical Bees redesign (t1199).

### Buddies and Bosses
7. **Butterflies** (9 colours): one wing shape recoloured; "monarch" has no monarch pattern; the body is a 1x1x6 stick;
   the wings beat at one constant speed (`cos(age*1.1)`), never glide or rest. Below the animation directive.
8. **Knights and deserters** (6 skins, 2 Dec): noise-filled armour, flat faces, only the tabard colour changes.
9. **Bramble (Bunny Courier) animations** (29 Nov, before the directive): walk and run have almost no body rise and fall
   (0.3 px), and the boots flip 30-70 degrees in one tick at the end of each step (14 snaps in walk, 33 in run, 31 in
   courier sprint); the horn blow has no breath-in or follow-through. The horn item itself is #192.

### Lower priority, owner to decide
- **Gate Knight**: about 11% of his 1024 px texture is pure black, so he reads as a black shape with purple lines; dash,
  roar and kneel have position snaps that may be intended.
- **Cave Dweller**: 4096x2048 texture (about 45 MB of video memory with mipmaps) for a mob whose spawning is off.
  Shrinking it to 2048x1024 or 1024x512 saves memory with no visible change at Minecraft distances (unverified in game).

## Checked and fine
Book of Creatures icon, Tome of Rebirth, Sorting Charm, the seven class emblems, ink jar and stamp (as drawn with their
tint layers), Leafy (redone 12-13 Dec), Bramble's model, the four cultivar flowers, Cross Stake, all Mystical Bees and
Buddies text (plain and clear; nothing old-style).

## Not mine (sync board)
- Traveler's Staff, sorting crate, Leafy storage code: Main. Note for Main: the Sorting Charm tooltip still describes
  "each item goes to the chest for its kind ... Hang an item frame", which may not match the simplified storage.
- Gatekeeper (popcorndaddy's): heavy attack animations have many fast frames (gravity well, multi-arm attack); listed
  only, not to be redrawn without the owner's word.
- Mystical Bees Field Guide icon and book: the books thread (`claude/project-thread-m7p586`).
