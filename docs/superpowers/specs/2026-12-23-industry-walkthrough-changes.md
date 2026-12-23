# Storage and Industry: changes from the owner's walkthrough (23 Dec 2026)

> **Status:** AGREED with the owner chapter by chapter, 23 Dec 03:25 to 15:13 UTC (Duet thread, branch `claude/project-thread-wiqmxr`).
> BUILT 23 Dec 17:30 (commits 3ab7df3 to c05c5ac), not compiled; with Main for the compile, tests and install. Later additions, also
> built: the Rune Core shows its build outline while held and on missing parts after placing (never places blocks); the Quarry
> Controller is placed first and its area starts up to 10 blocks from it; the guide book, tooltips and JEI pages follow vanilla and
> big-mod wording and layout.
> These replace anything in the v2 spec or the Ch 12 proposal that disagrees.

## Chapter 1
- No changes. The anvil keeps vanilla's cost (vanilla recipe plus 2 gold nuggets, so it doesn't clash). Pouch and wrench stay.

## Chapter 2
- Ember Charge stays at 15x coal ("meant to be strong": the only better fuel before Kindling).
- Hearth Smelter lanes 2 / 3 / 5 / 7 by tier; base speed 1.1 / 1.2 / 1.3 / 1.4 x a furnace; Speed upgrades on top.

## Chapter 3
- Upgrades get cheaper parts: Upgrade Frame from iron and copper (no Moonsilver); Efficiency uses Ember Dust instead of blaze powder.
- Output upgrade cut: machines push into a touching pipe or container by default; the screens (below) get an on/off switch.
- Screens only on the Hearth Smelter and the Ember Generator, each with an upgrade tab that opens and closes from a small icon.
  The Quarry Controller's upgrade slots fold away the same way.
- Crusher, Sifter and Mixing Vat take thrown items (item entities); the Alloy Crucible takes them by click or throw. Thrown items are
  ingredients only; fuel goes in by right-click.
- Mechanical Press recipe: a piston over the Artificer's Anvil, on smooth stone, with iron plates (one piston, no crafting table).
- Hand Crank always runs a machine at 75%; Speed upgrades do nothing while cranked. Hunger stays as it is (mild).

## Chapter 4
- Ember Boiler renamed Ember Generator. Recipe: iron, copper and Ember Dust (no Emberbrass, which needs the crucible first).
  Burns any fuel; sharing costs 10% less fuel than the machines would burn alone.
- Crusher, Sifter and Alloy Crucible lose their own fire: they run on the Ember Generator's heat or on rotation. The Hearth Smelter
  keeps its fuel slot until a generator or rotation powers it; then the slot hides from its screen until that power stops.
- Water Wheel: turns any machine that needs power (not only rotation machines), up to 4 machines each at full rotation speed (no
  sharing); 75% in running water, 60% in still water.

## Chapter 5
- Alloy Crucible: poured by hand with the lever (or a redstone pulse); no automatic pour.
- Alloys: add small Tinkers-style alloys, each only when the pack has those metals' tags: brass (Create, copper + zinc), bronze
  (copper + tin), electrum (gold + silver), rose gold (copper + gold), invar (iron + nickel), constantan (copper + nickel).

## Chapter 6
- Crusher: 1 raw ore gives 1 Crushed Ore plus a 35% chance of a second.
- Sifting Table (by hand): 4 nuggets per crushed ore; the ore still smelts into its ingot (about 1.95 ingots per raw ore with crushing).
- Sifter (automatic): faster than brushing (about 0.4 s an ore), 3 nuggets (about 1.8 per raw ore). Built from a Sifting Table.
- No furnaces in the Crusher's or Sifter's recipes (iron block instead).
- Finds: 3% per ore by hand, half that in the Sifter. Very rare, hand only: Overworld armour trim templates (never the netherite
  upgrade). Rare: diamond, emerald, pottery sherds, Better Archeology shards. Uncommon: lapis, redstone, amethyst shards. Common: flint,
  clay, bone, an extra nugget.

## Chapter 7
- Transfer Arm cut entirely (code, art, recipe, lang, tests, guide): "futuristic, threw off the vibes"; pipes do the job.
- Item Filters go only on chests and other storage (and pipe ends), never on belts.
- A belt passing a labelled chest forks a short visible branch into it and drops in every item the label names; if that chest is full
  the item rides on to the next chest labelled for it; never into a chest labelled for something else; unlabelled side chests are
  ignored; what nothing took goes into the block at the belt's end (an unlabelled chest there is the overflow). At a fork, an item takes
  the branch with a chest labelled for it. Branches look right on double chests and work with Sophisticated Storage (and its upgrades).

## Chapter 8
- The Assembler uses any machine it can work with (ours and other mods') within 24 blocks in every direction, automatically, and only
  while that machine is idle. No wrench linking. No range extender (the Core takes over later).

## Chapter 9
- Inspector's Spectacles: show Resonance crystals glowing through stone within 16 blocks (config) and how much charge each holds; keep
  the Assembler's reach outline; drop the machine readouts (Jade does that).

## Chapter 10
- Geodes: 10 to 30 crystals; only 1 to 4 Budding Resonance per geode. Budding Resonance never dies and slowly regrows its crystals;
  crystals on plain Resonance blocks go dark for good when drained. No home-grown geodes.
- The Attuner is one block (no basin, column and crown stack).

## Chapter 11
- Reach Sigil cut (the Core does its job one chapter later).
- New sigils: Gathering (on a chest or barrel: pulls loose items within 8 blocks into it), Plenty (on a Crusher, Sifter or Mixing Vat: a
  small chance of an extra output, paid in Resonance each time), Mending (on the Reclaimer: worn gear comes apart as if new, gems keep
  their rarity; its ritual costs an enchanted book with Mending and rare parts). Kindling goes on the Ember Generator or Hearth Smelter.

## Chapter 12
- The wrench sneak-mark stays: the Core can't see that chest at all.
- The Core sorts matching items into labelled chests and never takes the items a label names; from a labelled chest it only takes
  what the label doesn't name. Everything in labelled chests shows in the Core's screen. No waking note.
- Once awake, the Core keeps the chunks across its range loaded (config limit for servers).

## Chapter 13
- No changes.

## Chapter 14
- Quarry: place the controller first, set size and depth; the outline shows the four corners and pillars only go there. Outline on/off
  in the controller. Width, length and depth can be typed as well as set with arrows.
- Filter page like Mekanism's Digital Miner: a scrolling ignore list; add an entry by typing a tag, dragging an item into an empty box,
  or naming a mod (study the Digital Miner first).
- Pickaxe wear: 1 durability per 6 blocks, Unbreaking stretches it; the option to turn wear off is removed. A Mending pickaxe is
  repaired from the Quarry's experience first; the rest goes to a Wisdom tank or orbs.
- 2 Resonance per block.
- Redraw the controller and pillars fresh in a magic style (not sci-fi), previews first.

## Chapter 15
- Scrying Orb: sneak-right-click the air no longer sends the inventory (removed). The orb no longer loads chunks (the Core does).
- The Rune Table refuses to attune an orb that's already attuned (nothing is used up).

## Previews to draw before building
Quarry controller and pillars (fresh, magic), the one-block Attuner, the Hearth Smelter and Ember Generator screens with the fold-out
upgrade tab, the Quarry's filter page and typed number boxes, the belt branch into a chest (single and double), and the Gathering,
Plenty and Mending sigil icons.
