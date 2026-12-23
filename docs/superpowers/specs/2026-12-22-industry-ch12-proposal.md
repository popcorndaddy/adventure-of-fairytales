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

## Chapter 14: the Arcane Quarry, tanks and the Wisdom Sigil (owner approved 23 Dec; built 23 Dec, not compiled)
- **Blocks:** a Quarry Controller (a machine with a simple screen, owner: "a separate quarry controller block that has an actual UI")
  placed against one of four Quarry Pillars that stand one block outside the area's corners. Look: grey stone and dark iron machines
  from the owner's reference picture (the owner finds them "super si-fi" but fine for now; restyle later, raise it in the walkthrough).
- **Any direction:** pillars point out of what they stand on, so the Quarry digs down from a floor, into a wall, or up from a ceiling.
- **Screen:** width, length and depth with up and down arrows (sneak-click for 8), Bedrock, a pickaxe slot, four upgrade slots
  (Speed adds a pickaxe, up to 5; Efficiency takes 15% off the Resonance), Show area, Start or Stop, a status line. A Filter page:
  tick common blocks to throw away (stone, deepslate, dirt, andesite and tuff ticked by default) and nine slots for anything else.
- **Before it starts:** with Show area on, a see-through box shows through the ground down to the depth, with a cross and a light on
  the centre, size and depth labels, and an outline where each missing pillar goes.
- **Digging:** your real pickaxe floats and swings (the approved strike: wind-up, strike, recoil, recovery); stone takes 3 swings with
  diamond, deepslate 4, obsidian about 17; bedrock and blocks the pickaxe can't harvest are left. The pickaxe's enchantments count
  (Efficiency, Fortune, Silk Touch, Unbreaking); it wears and stops at 1 durability. Light runs pillar to pillar, to a point over the
  middle and down to the layer; what breaks twirls up in purple mist and floats to the Core if any pillar is in its range (only the
  pillars need to be), else into a container touching the controller or its own store (it stops when full). Resonance from Cells.
- **Tanks:** Copper (8 buckets), Emberbrass (32) and Moonsilver (128), any one liquid, keep it when broken, upgrade in the crafting grid
  keeping it. Liquid experience at 20 mB a point, tagged forge:experience (Sophisticated Backpacks' pump fills and drains it). Empty
  hand: one level at a time (hold right-click); glass bottle: a Bottle o' Enchanting; a Bottle o' Enchanting pours back in; orbs
  landing on top go in. Jade shows the liquid, amount and levels.
- **Wisdom Sigil** (the Glean sigil, renamed): binds on tanks only. The tank draws experience from our machines' work and the Quarry
  within 8 blocks, and loose orbs drift to it. Machines no longer bank experience themselves.

## Chapter 15: the finished workshop (owner picked done notes and a Core Key, 23 Dec 03:02, then asked for a magic item, not a key or a tablet; done notes look approved 03:07)
- Standing orders and the Orders tab are cut (owner, 22 Dec).
- **Scrying Orb** (owner, 23 Dec: a key, then a tablet, were wrong: "too futuristic ... MAGIC MOD ... NOT SIFI"; "once its linked, it
  should work anywhere in the world, and have a dimensional upgrade"): a crystal ball of violet glass on a brass claw stand (preview
  ch15_scrying_orb_and_notes.png). Sneak-right-click a Rune Core to link it. Right-click to look into it: the Core's Storage and Craft
  screens, anywhere in the same dimension. Attune it on the Rune Table (with ender eyes and an echo shard) and it works from every
  dimension; teal starlight shows inside. Sneak-right-click the air: everything in your main inventory (not the hotbar, armour or
  offhand) floats off to the Core. Worn in a Curios charm slot, a key press opens it. While its screen is open it keeps the Core's
  area loaded, so far-off chests answer.
- **Done notes:** the Assembler already shows one when a job finishes (Ch 7). New: the Quarry sends one to whoever started it, wherever
  they are, when it finishes ("7 x 6 dug out, 312 items") or stops (full, pickaxe needs mending, out of Resonance). Vanilla's light
  pop-up, as the Assembler's (look approved 23 Dec 03:07).
- **Built 23 Dec** (owner "Build it this way", 03:13), not compiled. Orb recipe: purple stained glass round a Resonance block over
  three emberbrass ingots. Attuning ritual: the orb on the table, two ender eyes, an echo shard and a crying obsidian on pedestals,
  12,000 Resonance. Key: Y by default ("Look into the Scrying Orb", category Storage and Industry).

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
