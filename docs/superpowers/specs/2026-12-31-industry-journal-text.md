# Storage and Industry: Artificer's Journal text (31 Dec 2026)

> **Status:** PROPOSED to the owner (batch 12). Follows the approved outline (`2026-12-31-industry-journal-outline.md`,
> 13 tabs). This is the source text; at build time it becomes the book's entry files. Wording: plain and informational,
> like vanilla and the big mods' guide books (`docs/writing-standard.md`).
>
> How to read this file: each `###` is one entry. Its first paragraph is the spotlight page under the item, and each
> **Title.** paragraph after it is a page of its own. Every entry ends with its recipe page unless it says otherwise.
> `{name}` marks a number the page reads from the config, so the book always shows what the server is set to.
> **Hologram** marks a page with the eye button and layer stepper.

## 1. Getting Started

### Introduction
Storage and Industry adds metalworking, machines, pipes and storage, and later a branch of magic that runs them for you:
Resonance, runes and the Rune Core. Each tab covers one part of the mod, in the order you'll need it. JEI shows every
recipe, and pressing **U** on an item shows its uses.

**The path.** Start at the Artificer's Anvil and hammer your first plates. Fire machines come next, then turning machines,
then alloys and ore processing. Pipes and Bins keep everything moving and stored. Once you find Resonance underground, runes
and the Rune Core take over the sorting, storing and crafting, and the Quarry digs for you.

**Fire or turning.** Every machine runs on one of two kinds of power. Fire machines (Ember Smelter, Alloy Crucible, Mixing
Vat) need heat. Turning machines (Mechanical Press, Crusher, Sifter, Sawmill, Pump, Harvester, Tree Feller, Rancher) need
something turning them. Power always travels: through Heat Pipes, Shafts or Drive Belts.

### Artificer's Anvil
The Artificer's Anvil hammers ingots into plates. Plates go into almost every recipe in this mod.

**Hammering.** Right-click the anvil with an ingot to place it on top, then strike it with a hammer. A plate takes
{anvil_strikes} strikes. The coals in front glow now and then, and a strike while they glow counts double. Any ingot with
a plate works, including other mods' ingots. Raw Emberstone hammers into Ember Dust.

**Gear.** The anvil also makes the gear you carry: the Builder's Wand, the Grapple Gun and the Tool Belt. Put the parts on
the anvil in the shape JEI shows, then strike it. A Parts Pouch in your inventory feeds the anvil for you.

### Hammers
Hammers strike the Artificer's Anvil, the Rune Table and the Rune Core. Better hammers work faster.

**Tiers.** Artificer's Hammer: one strike every 0.4 seconds. Emberbrass Hammer: one strike every 0.25 seconds. Moonsilver
Hammer: one strike every 0.25 seconds, and each strike counts twice. Each hammer is crafted from the one before it.

### Artificer's Wrench
The Artificer's Wrench sets up machines, pipes and belts.

**Uses.** Right-click a machine face to cycle it between in and out, in only, out only and closed. Right-click a pipe end to
cycle Import, Output and Off. Right-click a Conveyor Belt to reverse it. Sneak and right-click to turn a machine, or to pick
up a pipe or belt.

### Parts Pouch
The Parts Pouch holds 9 stacks of parts: plates, gears, wire, shapes and upgrades, from any mod. Right-click to open it.
The anvil and the Assembler take parts straight from a pouch in your inventory. The Void Pouch, its upgrade, also picks up
parts you walk over.

### Builder's Wand
The Builder's Wand places a whole square of blocks at once, against the face you click.

**Use.** Right-click a block to place a square of the same block on its face. Sneak and scroll to change the size, from 3x3
up to 9x9. It takes the blocks from your inventory first, then from your Bins, then from a Rune Core in range. It never
replaces a block that's already there.

### Grapple Gun
The Grapple Gun fires a rope and pulls you to where it lands. It takes Grapple Rope from your inventory: the gun shows its
claw when it's loaded.

**Use.** Right-click to fire and pull yourself in; right-click again to let go. One Grapple Rope reaches {rope_reach}
blocks, and you wind it back in when you let go. If the line is cut, the rope stays where its end was hooked, so you can go
back for it. The Chain Line is a stronger rope made with Cinderite Chain.

**Enchanting.** The gun takes Unbreaking and Mending, plus two of its own: Reach (up to III, each level adds 8 blocks,
though the rope still sets the limit) and Swift Reel (up to II, a faster pull). The Voidstone Grapple Gun also pulls mobs and
items to you.

### Tool Belt
The Tool Belt is worn in a Curios belt slot and holds 6 items of any kind.

**Use.** Press the Tool Belt key (default **G**) to open a wheel of its 6 items. Pick one and it swaps into the hotbar slot
you're holding. Put items in by opening the belt from your inventory.

## 2. Fire

### Emberstone and Ember Dust
Emberstone Ore is found in the Overworld between Y {ember_min} and Y {ember_max}, most often around Y -16, in stone and
deepslate. It needs an iron pickaxe and drops Raw Emberstone.

**Ember Dust.** Raw Emberstone can't be smelted. Hammer it on the anvil for 1 Ember Dust, or crush it in a Crusher for 2.
Ember Dust makes Ember Charges and Emberbrass. It glows faintly, like it's still warm.

### Ember Charge and Blazing Charge
The Ember Charge is a fuel that burns 15 times longer than coal in any furnace or machine. The Blazing Charge, made with
Crushed Cinderite, is the hottest fuel of all. It burns longer still, and lets Heat Pipes reach further.

### Emberforge
The Emberforge burns any fuel and sends heat to fire machines, so they don't need fuel of their own.

**Heat.** Heat travels through Heat Pipes, up to {heat_pipe_reach} pipes away, or straight into a machine placed against it.
It heats up to {forge_machines} machines and burns only while one of them is working.

**Turning.** Put a Flywheel on its side and the Emberforge also turns machines through Shafts and Drive Belts.

### Heat Pipes
Heat Pipes carry heat from an Emberforge to fire machines. They join to each other, to the Emberforge and to any fire
machine they touch. On Cinderite fuel, the heat reaches further.

**Hologram: a first fire line.** An Emberforge, three Heat Pipes and an Ember Smelter at the far end.

### Ember Smelter
The Ember Smelter is a furnace with several lanes. Each lane smelts one item at a time, side by side with the others.

**Use.** Right-click it to open its screen: inputs along the top, outputs along the bottom, fuel on the left. Fed by an
Emberforge or a Kindling Sigil, it needs no fuel and its fuel slot is hidden. The hopper button pushes results into a
touching pipe, belt or container.

**Tiers.** Iron, Emberbrass, Moonsilver, Cinderite and Void-bound. Each tier adds lanes and speed and is crafted around the
one before it, so an early smelter is never wasted. The tooltip shows the lanes and speed of each tier.

### Alloy Crucible
The Alloy Crucible melts metals together into alloys such as Emberbrass and Steel.

**Use.** Right-click it with metals, or throw them in. It needs heat from an Emberforge. When the alloy is ready, pull the
lever (right-click) or send a redstone pulse to pour one ingot. Take the ingot once it cools. With Create, Tinkers'
Construct or Thermal installed, it also makes their alloys.

### Mixing Vat
The Mixing Vat is a cauldron that mixes, cooks, brews and dyes, at the same cost as the machine each recipe comes from. It
has no screen.

**Use.** Right-click it with ingredients or throw them in, and pour liquids in with buckets or bottles. It starts by itself
when the contents make something. An empty hand takes out finished items; a bottle, bowl or bucket takes potions, meals or
liquid.

**Heat.** Recipes that need heat take it from the block under the vat: a lit campfire, fire, lava, magma, an Emberforge, a
Blaze Burner or a Farmer's Delight stove.

**Recipes.** Create's mixing recipes, Farmer's Delight's cooking pot recipes and every Delight add-on's, potions (a bucket of
water makes 3 bottles, and one blaze powder lasts 20 brews), and dyeing in water.

## 3. Turning

### What turning is
Turning machines need something spinning them. A Hand Crank, a Water Wheel or an Emberforge with a Flywheel makes the
turning, and Shafts, Gearboxes and Drive Belts carry it to the machines. A turning Create shaft counts too.

### Hand Crank
The Hand Crank turns a machine by hand. Place it on a machine or a shaft and hold right-click. A cranked machine runs at 75%
speed, and cranking costs a little hunger.

### Water Wheel
The Water Wheel turns machines for free. Place it on water; it floats on the surface. It turns faster in flowing water than
in still water. With Serene Seasons, it slows in winter when the water freezes.

**Hologram: a water wheel line.** A Water Wheel on a stream, a Drive Belt over a Belt Post, and a Mechanical Press.

### Shafts and the Gearbox
Shafts carry turning in a straight line, from a turning block to the machines along it. Wooden and Iron Shafts both work;
Iron Shafts can be longer. A Gearbox turns the line round a corner or splits it in several directions.

### Drive Belts and Belt Posts
A Drive Belt carries turning across a gap. Right-click a shaft, Gearbox, Flywheel or Water Wheel with it, then the machine.
Sneak and right-click to cancel.

**Length.** A belt uses one Drive Belt per block it spans, up to 5 blocks. A Belt Post holds up longer runs and splits a
belt; it holds up to 4 belts. Hit a belt to take it down and get its Drive Belts back.

### Flywheel
Placed on the side of an Emberforge, the Flywheel turns while the forge burns. Join it to your machines with Shafts or Drive
Belts. The forge keeps heating its fire machines at the same time.

### Mechanical Press
The Mechanical Press presses ingots into plates. With a shape on it, it makes gears, wire and other parts instead.

**Use.** Right-click it with metal, or throw the metal on top. An empty hand takes the finished parts. It runs only while
turned. Each tier presses more parts at once; the tooltip shows how many.

### Shapes
Place a shape on a Mechanical Press to change what it makes: the Gear Shape for gears, the Wire Shape for wire. Shapes never
wear out. Sneak and right-click the press with an empty hand to take one off. Rarer shapes, such as the Clockwork, Chain and
Lens Shapes, are only found in the old workshops and on Lost Blueprints.

## 4. Metals and Ore

### Ores
**Emberstone:** the Overworld, deep underground. **Moonsilver:** the Overworld, from Y 80 upward, in mountains and cliffs.
**Cinderite:** the Nether, in basalt deltas and blackstone. **Voidstone:** the End islands. Each needs an iron pickaxe, and
other dimension mods get bonus ore spots when they're installed.

### Crusher
The Crusher crushes raw ore into Crushed Ore, and grinds some materials into more than crafting gives. It's a turning
machine.

**Use.** Throw items in or right-click it with them. Each raw ore gives 1 Crushed Ore, with a 35% chance of a second. It
takes every mod's ores by tag. Crushed Ore smelts into an ingot, or can be sifted for nuggets first.

### Sifting Table
The Sifting Table sifts Crushed Ore by hand with a brush. Right-click it with Crushed Ore (up to 8), then brush it. Each
gives a Sifted Ore and 4 nuggets, and a small chance of a find: flint, clay, bones, gems or a pottery sherd.

### Sifter
The Sifter sifts Crushed Ore by itself, faster than brushing. Each Crushed Ore gives a Sifted Ore and 3 nuggets. It also
sifts gravel, sand and soul sand for finds. It's a turning machine.

### Alloys
**Emberbrass:** copper, gold and Ember Dust. **Steel:** iron and a little Emberbrass. Both are made in the Alloy Crucible. **Runesteel:** Steel
and Resonance Shards at the Rune Table. Every metal has its block, nuggets and, where it has an ore, a raw block.

### Machine Tiers
The Ember Smelter, Mechanical Press and tanks come in five tiers: Iron, Emberbrass, Moonsilver, Cinderite and Void-bound.
Each tier is crafted around the one before it, so nothing you built early is thrown away.

### Tanks
Tanks hold one liquid each. Each tier holds four times as much as the one before. Fill them by bucket or pipe. A tank takes
experience orbs that land on it as Liquid Experience.

## 5. Storage and Automation

### Item Pipes
Item Pipes move items between containers and machines. Machines push what they make into any pipe, belt or container
touching them.

**Use.** Pipe ends start as Import. Set an end to Output with the wrench to pull items out of the block it faces; items go
to the nearest Import end with room.

**Tiers.** Copper, Emberbrass, Moonsilver, Cinderite and Voidstone pipes move {pipe_speeds} items a second. Right-click a
placed pipe with the next metal to upgrade it, or craft 8 pipes around 1 metal.

**A storage network.** Every container a pipe network reaches counts as one storage. The Assembler and the Bin Controller
use all of it.

### Fluid Pipes
Fluid Pipes move liquids between tanks, pumps and machines, in the same five metals as Item Pipes: {fluid_pipe_speeds}
buckets a second. They upgrade the same way.

### Conveyor Belt
The Conveyor Belt carries items, players and mobs. It needs no power.

**Placing.** Belts follow the line they're placed on. Place one higher or lower for a slope, or against the side of a belt to
split or join. Machines beside a belt take what they can use, and the end of the belt feeds the block in front of it.

### Item Filter
The Item Filter clips onto a chest, barrel or other storage, or onto an Item Pipe end, and holds up to 9 items. Right-click
it with an item to add it. One item stands for its whole kind: one iron ingot allows any ingot. Right-click with the same item
again to allow only that item. Sneak and right-click with an empty hand to take the last item out.

### Bins
A Bin stores large amounts of a few items in one block. Bins come with 1, 2 or 4 drawers: one drawer holds 32 stacks of one
item, two hold 16 stacks each, and four hold 8 stacks each. The front shows each item and how many are inside.

**Use.** Right-click with an item to put it in, and left-click to take a stack out. Bins come in oak, spruce and dark oak;
sneak and right-click with the wrench to lock a drawer to its item, even when it's empty.

### Bin Upgrades
Right-click a bin with an upgrade to fit it. Capacity Upgrades multiply what every drawer holds: Iron x2, Emberbrass x4,
Moonsilver x8, Cinderite x16 and Voidstone x32. The upgrade shows as a coloured trim on the bin. The Void Upgrade deletes
extra items once a drawer is full, so a farm never backs up.

### Compactor
The Compactor is an optional block for your bins. On the same network, it stores any item that packs into a block (ingots,
nuggets, gems) packed down, and always hands it back as ingots or items.

### Bin Controller
The Bin Controller joins every Bin and chest its pipes reach, and puts items away for you.

**Use.** Right-click it with an item, or place a backpack on its tray (it empties over time). Each item goes to a bin that
already holds it, or else a chest filtered for it. Items with no place stay inside and show as "These items don't have a
location yet". Once an item has a place, the controller remembers it for good, even when that spot is empty.

**Hologram: a bin wall.** Six Bins, a Bin Controller and an Item Pipe joining them.

### Assembler
The Assembler crafts from your storage network, including the parts the recipe needs.

**Use.** Choose a recipe with JEI's + button, set the amount with the +1, +10, +20 and -1, -10, -20 buttons or type it, and
press Start. It plans the whole job, shows what's missing, and puts the results into your storage.

**Machines.** It also uses machines on the network while they're idle: furnaces, our machines, and Create's press, mixer and
millstone. It loads them, fuels them and collects their results. It never uses enchanted, damaged or named items.

### Blueprints
A Blueprint holds a whole building: every block and where it goes. Write ready-made ones at the Blueprint Table, or draw
your own builds with the Blueprint Quill.

**Ready-made buildings.** Eleven can be written: the Settler's Cottage, Family House, Storage Barn, Greenhouse, Artificer's
Workshop, Watchtower, Blacksmith's Workshop, Mill House, Stone Bridge, Farm Plot and Dock. Four are only found in chests:
the Wizard's Tower, Great Hall, Castle Keep and Hilltop Chapel.

**Drawing your own.** Right-click a block with the Blueprint Quill for the first corner and another for the second, then
right-click a table holding a Blank Blueprint. The box can be up to 100 blocks on each side. It keeps building blocks and
lights, and leaves out beds, chests, machines and decorations.

## 6. Working the World

### Sawmill
The Sawmill saws a log into 6 planks and some Sawdust. It takes every mod's wood by tag. It's a turning machine.

**Sawdust.** Sawdust is fuel, compost and bone meal in a Mixing Vat. 4 Sawdust make 2 Particle Board, and 4 Particle Board
make 2 planks. Particle Board also makes the Pin Board.

### Pump
The Pump draws water, lava or any other liquid from the world into a tank or Fluid Pipe. It's a turning machine and reaches
{pump_reach} blocks.

**Sources.** Water is endless from a 2x2 pool or larger. Each lava source gives about {lava_per_source} buckets and is then
used up. It pumps water at 1 bucket a second and lava at 1 bucket every 4 seconds.

### Harvester
The Harvester picks fully grown crops in a 9x9 area in front of it and replants them. It takes any mod's crops by tag. It's a
turning machine and puts the harvest into its own slots for pipes.

### Tree Feller
The Tree Feller cuts a whole tree in a 10x10 area in front of it, about one tree every 30 seconds, and replants a sapling. It
takes any mod's trees, big ones included. Logs, saplings, sticks, apples and some Sawdust go into its slots for pipes.

### Rancher
The Rancher looks after the animals in a 15x15 area around it, one job about every 5 seconds: it shears, milks into buckets,
and picks up eggs and drops. It works with any mod's animals that do these things the vanilla way. It doesn't breed them:
the Animal Feeding Trough does that.

### Sprinkler
The Sprinkler waters a 9x9 area and makes crops grow faster. It takes water from a tank beside it or from a Pump through a
Fluid Pipe; the water spins it, so it needs no shaft. With Serene Seasons, it follows the seasons (set in the config).

**Hologram: a farm corner.** A Pump on a 2x2 pool, a Fluid Pipe to a Sprinkler, and a Harvester on a shaft from a Hand Crank.

### Reclaimer
The Reclaimer takes tools, weapons and armor apart and gives back part of what they were made from. Right-click it with an
item and the hammer taps it apart. It returns about three quarters of the materials, less the more worn the item is.
Enchantments return as experience. It needs no power.

## 7. Resonance

### Resonance Pockets
Resonance pockets are geodes deep in the Overworld, between Y -50 and Y 20, each with Budding Resonance and crystals. Deeper
pockets are larger: they're bigger in the Deep Dark and richest in the Otherside, and are found in Alex's Caves too.

**Crystals.** Crystals grow in three stages: Sliver, Bloom and Cluster. Breaking a Cluster drops Resonance Shards. Budding
Resonance never wears out. A rare Heart Crystal grows among them.

### Resonance Extractor
The Resonance Extractor draws Raw Resonance, a liquid, from crystals within 6 blocks, up to 8 at once. A drained crystal goes
dark. Crystals on Budding Resonance regrow; crystals on a plain Block of Resonance stay dark. Pipe or bucket the liquid into a
Resonance Attuner.

### Resonance Attuner
The Resonance Attuner turns Raw Resonance into Resonance, the energy used by runes, the Rune Core and the Quarry. It needs no
fuel. The crystal on top sends the Resonance to the nearest tank within 12 blocks.

### Storing Resonance
Resonance is a liquid. Keep it in any tank, carry it in a bucket, or pipe it like water. Each mB holds 25 Resonance, so a
bucket holds 25,000. Rituals, sigils, the Quarry and the Rune Core draw it from tanks nearby.

### Resonance Compass
The Resonance Compass points to the nearest Budding Resonance within 6 chunks, and hums faster as you get closer.

### Inspector's Spectacles
Worn on the head, Inspector's Spectacles show Resonance crystals through stone within 16 blocks, with how much each holds.

### Heart Crystal and the Resonant Heart
A Heart Crystal is a rare crystal found in Resonance pockets. Set in Resonance Shards, it makes a Resonant Heart. Every
Rune Core ritual needs one.

## 8. Runes

### Rune Table
The Rune Table performs rituals. It combines the item on it with the items on up to four Rune Pedestals, using Resonance from
tanks within 6 blocks.

**Rituals.** Place the pedestals on the diagonals, two blocks out from the table; the table shows where they go until all
four stand. Right-click the table and the pedestals with the ingredients, then strike the table with a hammer or give it a
redstone pulse. JEI shows every ritual with its Resonance cost.

**Hologram: the ritual.** The Rune Table with four Rune Pedestals on its diagonals.

### Blank Sigil
Every sigil starts as a Blank Sigil. Sigils are bound to a face of a block: sneak and right-click the face with the sigil to
bind it, and sneak and right-click with an empty hand to take it back. Tiered machines hold one sigil per tier; other machines
hold two.

### Sigils
**Kindling Sigil:** on an Emberforge or Ember Smelter, burns Resonance instead of fuel, for machines outside a Rune Core's
range. **Gathering Sigil:** on a chest or Bin, pulls in dropped items within 8 blocks. **Mending Sigil:** on a Reclaimer,
takes damaged gear apart as if it were new; on a Quarry Controller, repairs its pickaxes. **Plenty Sigil:** on a Crusher,
Sifter, Mixing Vat or Quarry Controller, a 10% chance of one extra result. **Wisdom Sigil:** on a tank, draws in experience as
Liquid Experience.

### Runesteel
Runesteel Ingots are made at the Rune Table from Steel Ingots and Resonance Shards. Runesteel is also a Tinkers' Construct
material and a focus for Iron's Spells.

### Weather Ward
The Weather Ward keeps rain, storms and seasonal snow out of the chunk it stands in (3x3 and 5x5 chunks at higher tiers). It
runs on Resonance and has an on and off switch. It never keeps chunks loaded.

## 9. The Rune Core

### Building the Rune Core
The Rune Core joins every chest, Bin and storage block in its range into one inventory, and items float to and from it by
themselves.

**Hologram: the Rune Core.** A 5 by 5 floor of Core Flagstone, the Core in the middle, and a Core Pylon on each corner.
Holding the Core shows the outline in the world until every block is placed.

**Waking.** The Core is made by a ritual that needs a Resonant Heart. When the structure is complete, strike the Core with a
hammer to wake it.

### Gems and Reach
Each gem set in a Core Pylon adds room to the Core's storage, and the Core's best gem sets its reach: Rough Gem 16 blocks, Cut
Gem 24, Polished Gem 32, Radiant Gem 48. Each grade is made by a ritual from the one before. Taking a gem out never loses
items.

### All Your Storage in One Place
Right-click the awake Core to see everything it can reach, searchable. Joined chests slowly empty into the Core, and items go
back to the places your Bin Controller remembers. A chest marked with the wrench is hidden from the Core. With Ender Storage,
the Core reads public colour codes for everyone and a locked code only for its owner.

### Crafting from the Core
The Craft tab crafts through an Assembler in range, with the same +1, +10, +20 buttons. The Core gathers every ingredient
from storage and machines, and the results float back where they belong.

### Machines in Range
Machines in the Core's range run on its Resonance when they have no fuel, heat or turning of their own. Free power, such as a
Water Wheel or an Emberforge, is always used first.

### Building with the Core
An awake Rune Core builds every Builder's Stake in its range from the blocks in its storage, bottom layer first. It never
breaks anything in the way and never makes a block from nothing.

### Core Link
The Core Link opens a Rune Core's screen from anywhere in the same dimension. Sneak and right-click a Core to link it, then
right-click to look into it. With its Voidstone upgrade, it works from every dimension.

## 10. The Quarry

### Quarry Controller
The Quarry mines an area with your own pickaxes. It's a Quarry Controller and four Quarry Pillars.

**Setting up.** Place the controller first. Right-click it to set the width, length, depth and offset, and whether it digs
down, up or ahead. Show Area outlines the area and the four spots where the pillars go.

**Running.** Put pickaxes in the controller and press Start. Their enchantments apply. Each block costs Resonance from tanks
within 8 blocks. Mined items go to a Rune Core in range, or into a container touching the controller.

### Quarry Pillars
The pillars set the Quarry's size, number of pickaxes, cost and speed. The weakest pillar sets the tier.

**Tiers.** Steel: 16x16, 3 pickaxes, 2 Resonance a block. Moonsilver: 32x32, 6 pickaxes, 1.5 a block, 25% faster.
Cinderite: 48x48, 9 pickaxes, 1 a block, 50% faster. Voidstone: 96x96, 12 pickaxes, 0.5 a block, twice as fast.

**Hologram: a Steel Quarry.** The controller and four Steel Pillars at the corners of a 16x16 area.

### Liquids
The Quarry seals liquids as it digs. Each water or lava source inside the area becomes cobblestone from its own mined stone,
and it walls off its border wherever liquid touches it.

### Ignore List
The Ignore List throws away items you don't want: type an item ID, a #tag or an @mod, or drop an item in its box. It starts
with stone and cobblestone.

## 11. The Void

### Voidstone
Voidstone is found on the End islands. It drops Voidstone Shards, the material for the Void-bound tier, Voidstone pipes and
the Voidstone Quarry Pillar.

### Void Link
Void Links are made as a linked pair. Whatever goes into one comes out of the other: items, liquids, heat and turning, even
across dimensions.

**Use.** A Void Link clips onto any block face, or onto an Item Pipe, Fluid Pipe, Heat Pipe or Drive Belt. A dyed ring round
its lens shows which pair it belongs to. Each Link keeps its own chunk loaded (can be turned off in the config).

**Hologram: a linked pair.** Two Void Links with matching rings, one on a chest and one on a pipe across a gap.

### Void Pouch
The Void Pouch is the Parts Pouch's upgrade, made at the Rune Table. It holds the same parts and picks up parts you walk
over.

## 12. Decor

### Metal Cutter
The Metal Cutter is a stonecutter for metal. Put in a metal block and pick a pattern: plating, riveted, cut, checker plate,
tiles or pillar. It works for vanilla's iron, copper and gold, our metals, and other mods' metals by tag.

**Hologram: the Metal Cutter.** The two-block bench, placed like a bed.

**More from it.** Grates (walkable and see-through), catwalks, railings and catwalk stairs that line up with each other.
Gear Fragments found by brushing turn into old gear decor here.

### Resonant Slate
Resonant Slate is deepslate with Resonance in it, and the building stone of the magic side. Cut it on a stonecutter into
bricks, tiles, pillars, stairs, slabs and walls.

### Framed Glass and Lamps
Framed Glass comes in each metal and joins into one pane across neighbouring blocks. Metal Lamps light up with a redstone
signal.

### Telescope
The Telescope stands on its tripod. At night, look through it to see the constellations and shooting stars.

### Wall Clock
The Wall Clock hangs on a wall and shows the time. Right-click it to switch between real time and game time.

### Tool Rack
The Tool Rack is two blocks wide and holds your tools on the wall: a sword by its crossguard, and a pickaxe, axe and shovel
by their heads. Right-click with a tool to hang it, and with an empty hand to take it back.

### Rain Barrel
The Rain Barrel fills with rain while it's open to the sky. Fill buckets and bottles from its copper tap.

### Music Box and Music Cylinders
The Music Box plays while it's in your hand or hotbar. Hold a Music Cylinder over it in your inventory and right-click to put
it in; sneak and right-click to take it out. The box opens when it's empty.

**Music Cylinders.** Music Cylinders are found, like music discs: in the old workshops, in loot, from traders, and by
brushing ruins.

### Sky Lanterns
Sky Lanterns come in three sizes and any dye colour. Dye one in a crafting grid to change its colour.

### Snow Globes
Snow Globes are a set to collect, one for each place in the world: snowy fields, deserts, the Nether, the End, and other
mods' worlds when they're installed. Each is made with an item from its place.

### Kettle and Teas
The Kettle makes teas. Fill it with a water bucket (4 cups) and heat it on a campfire, a Farmer's Delight stove or a Heat
Pipe. Add a plant; the Kettle whistles when the tea is ready. Pour it into a Teacup, and you get the cup back after drinking.

**Teas.** There are 17 teas, made from plants by tag, each with a gentle effect, weaker than a potion. Sugar makes the effect
last longer, and milk also clears bad effects. Every tea counts as its own food for Spice of Life.

### Mailbox and Letters
Write a Letter and put it in a Mailbox. Bramble carries the post to the player it's addressed to, and the Mailbox raises its
flag when post arrives.

### Pin Board
The Pin Board hangs on a wall like a painting, and boards side by side join into one. Pin any item where you click, up to 16
a block: a pinned map shows the map, and pinned clocks and compasses work.

**Stickers.** A Sticker Base with a dye makes a shape sticker (sneak and use in the air to pick the shape). With any item
or block, it makes a picture sticker of it, and the item stays in the grid. With paper, it makes a Sticky Note you can write
on; look at it on the board to read it.

## 13. Discoveries

### Abandoned Workshops
Three old workshops stand in the world: one in the Overworld, one in the Nether and one in the End. Each holds loot, rare
blueprints and the notes their artificers left behind. Their suspicious sand and gravel can be brushed.

### Rare Shapes and Lost Blueprints
The Clockwork, Chain and Lens Shapes are only found in the workshops. Lost Blueprints, found by brushing ruins, hold rare
press shapes too. The main machines never need them.

### The Artificer
The Artificer is a villager who works at the Artificer's Anvil. Artificers trade parts and shapes.

### Brushing Finds
Brushing ruins with Better Archeology can turn up Gear Fragments (old gear decor in the Metal Cutter), Lost Blueprints and
Old Cylinders (Music Cylinders found only this way).

### The Old Artificers' Notes
*Story pages.* Each note found in a workshop is added here as a page in the artificer's own words. Text in the workshop notes
document; a page stays blank until you find its note.

## Details filled in for this text (to confirm)
These weren't settled in the walk-through; the text uses the simplest choice, and the owner can change any of them.
- Builder's Wand: sneak and scroll to change the size.
- Tool Belt: worn in the Curios belt slot; its wheel opens with **G** (rebindable).
- Grapple Gun: right-click again to let go.
- Bins: oak, spruce and dark oak fronts; the wrench locks a drawer to its item.
- Wall Clock: right-click to switch real time and game time. Tool Rack: right-click to hang and take tools.
- Rain Barrel: fills while open to the sky. Mailbox: raises its flag when post arrives.
- The Artificer villager trades parts and shapes.
