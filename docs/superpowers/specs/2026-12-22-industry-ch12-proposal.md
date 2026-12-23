# Chapters 12 to 15 rebuilt around the Rune Core: proposal (Duet, 22 Dec 2026)

> **Status:** Chapter 12 IMPLEMENTED 23 Dec (not compiled; Duet, `claude/project-thread-wiqmxr`). DIRECTION APPROVED 22 Dec (owner: "the core becomes the hub for your stuff, it is ALL your inventory in one single
> location ... just like AE2 except without storage drives ... that should be the thing that makes everything float around and work
> magically on its own"). Previews of the Rune Core and Wisp Lantern next; nothing built. Replaces the first Ch 12 proposal
> (Arcane Anchors, Runesteel Wrench linking, Flow sigil), which the owner turned down: "we already have so many things that go on
> chests ... This magic stuff needs to basically become automatic."

## The owner's vision, in his words
"When you get to the magic side of this modpack it will automatically gather what you need from whoever and put it where it belongs
or into the assembler all for you, you just need to go into the assembler and select a recipe you want and the rest works on its own,
no additional crazy ass setup, and all your inventory will self organize and self sort and everything."

## The rule for everything from here on
Nothing on the magic side needs placing on containers, linking, binding or configuring to work. You build the Core; everything in its
range joins it. Settings exist only to opt something out.

## Cuts (owner's OK, 22 Dec)
- **Flow sigil, Arcane Anchor, Runesteel Wrench linking:** manual setup, the opposite of the vision.
- **Binding sigil (was Ch 13):** storage joins the Core by itself.
- Kept: **Kindling, Reach, Glean** (Ch 11; they work before you have a Core, and Kindling machines in the Core's range draw from it).

## Chapter 12: the Rune Core wakes
- **The multiblock** (v2 spec §5's look, unchanged): a 5x5 engraved base of Runesteel-banded stone, four brass pylons at the corners
  each holding a floating crystal, and in the centre the Core crystal floating above three nested rings of glyphs turning at different
  speeds and angles. Built by hand, then awakened with a hammer strike: the rings unfold from the floor, the crystals rise, a pulse runs
  out across the base, then the slow idle turn.
- **It is your whole inventory:** every chest, barrel, crate, shulker box, our machines' results and other mods' storage
  (Sophisticated Storage, Create vaults and so on) within range shows up in the Core's one screen, like AE2 but with no drives.
  Search, take, put away. Opened at the Core, or anywhere in range with a Core Key.
- **It sorts itself:** whatever lands in a joined container drifts, as a floating item, to where that kind of item is already kept
  (the container holding the most of it; a crate or chest with an Item Filter claims its kinds first). New kinds go to the emptiest
  container. Items you put away through the Core go straight to the right place. You watch your base tidy itself.
- **Wisp Lanterns** stretch its range: each lantern placed anywhere inside the range pushes the range out around itself, and lights
  the area (level 15). The wisp inside flares as items float past. No linking: place them where your base is.
- **Range:** 24 blocks from the Core, +8 for each pylon crystal you upgrade, and +12 around each Wisp Lantern (settings).
- **Opting out** (the only setting a player ever touches): the Artificer's Wrench, used on a container, marks it "keep to itself" so
  the Core never takes from it or sorts into it (a chest of keepsakes, a farm's own output chest).

## Chapter 13: the Assembler asks the Core
> IMPLEMENTED 23 Dec (not compiled). Owner, 23 Dec: the Craft tab uses an Assembler in range ("Assembler does it").
- Pick a recipe in the Assembler (or the Core's screen) and the Core gathers the ingredients from anywhere in range; they float to the
  Assembler.
- **Missing parts get made:** if a recipe needs plates, gears, wire or ingots you don't have, the Core sends the raw material to the
  machine that makes it (press, smelter, crucible, vat), waits, and brings the result on. Machines in range are used automatically.
- The Core's screen gets the Assembler's crafting tab, so you can order from it directly.
- Kindling machines in range run on the Core's Resonance (the Core draws from Cells in range).

## Chapter 14: the Arcane Quarry
- As in the v2 spec: mine a region you choose; floating pickaxes fly out, strike and bring the ore home. Home is the Core: the ore
  floats in and sorts itself (or waits in the Quarry when there's no Core).

## Chapter 15: the finished workshop
- Standing orders and the Orders tab are cut (owner, 22 Dec). What's left for Ch 15 is to be planned with the owner.
- **Done notes:** a small pop-up slides in when a craft finishes.

## Decisions since (owner, 22 Dec)
- **Look:** the Armillary (three rings round a great crystal, pylon beams, shards circling); when you come close the rings swing round
  to face you like an eye and the crystal points at you. Awakening clip approved for planning (about 6 seconds, beat by beat).
- **The Core becomes your storage:** "anything you craft in the assembler through that screen goes directly into your inventory system
  where it belongs, honestly the core itself should eventually or just naturally BECOME your storage, so all things flow to and from
  it, eventually eliminating all chests from around everything."
- **Screen:** two tabs, Storage and Craft. Storage looks like AE2's terminal in three sizes (small; medium with a 3x3 crafting grid;
  tall, where things the Core can make show "Craft"), sort, direction and view buttons down the left. Craft is the Assembler's own
  screen (saved recipes, recipe grid, plan of have / make / missing), with a 1 to 100 amount on up and down arrows. No Orders tab, no
  container count, no hint lines.

## Previews next
1. The Rune Core multiblock, asleep and awake, beside a Rune Table and a Create item vault for scale.
2. The Wisp Lantern hanging and standing, in daylight and at night.
3. A strip of frames of the awakening.
Then the floating sorting motion and the Core's screen, once the look is approved.
