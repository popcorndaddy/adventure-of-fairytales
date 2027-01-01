"""Batch 12: JEI's information pages, worded as approved in 2026-12-31-industry-jei-config.md. {names} are filled from the config."""
from lib import *
I='jei.aof_industry.info.'
T={
# changed
'boiler':'Burns any fuel and heats up to {forge_machines} fire machines, through Heat Pipes or by touching them. Burns only while a machine is working. Put a Flywheel on its side and it also turns machines through Shafts and Drive Belts.',
'smelter':'A furnace with several lanes that smelt side by side. Heated by an Emberforge or a Kindling Sigil, it needs no fuel. Each tier adds lanes or speed, and is crafted around the one before.',
'press':'A turning machine. Presses ingots into plates. With a Gear Shape or Wire Shape on it, makes gears or wire. Each tier presses more at once.\n\nTurn it with a Hand Crank, a Water Wheel, an Emberforge with a Flywheel or a Create shaft.',
'crucible':'Melts metals into alloys. Right-click with metals or throw them in. Pull the lever or send a redstone pulse to pour an ingot.\n\nHeated by an Emberforge, it needs no fuel.',
'crusher':"A turning machine. Crushes any mod's raw ore into Crushed Ore: 1 each, with a 35% chance of a second. Also grinds some materials (see its recipes).\n\nThrow items in, right-click with them, or feed it with pipes and conveyors.",
'sifter':"A turning machine. Sifts Crushed Ore: a Sifted Ore and 3 nuggets each. Finds turn up half as often as by hand. Also sifts gravel, sand and soul sand.",
'heat_pipe':'Carries heat from an Emberforge to machines up to {heat_pipe_reach} pipes away, or further on Blazing Charges.',
'item_pipe':"Moves items, and machines push what they make into it. Five tiers, {pipe_speeds} items a second. Right-click a placed pipe with the next metal to upgrade it.\n\nSet an end to Output with the Artificer's Wrench to pull items out of a container. Every container a pipe network reaches counts as one storage.",
'assembler':"Crafts from your storage network, parts included, and uses idle machines on it for the steps they do. Set the amount with +1, +10, +20 and -1, -10, -20, or type it. Choose a recipe with JEI's + button.\n\nNever uses enchanted, damaged or named items.",
'hand_crank':"Hold right-click to turn the machine or Shaft it's on, at 75% speed. Costs a little hunger.",
'water_wheel':'Turns machines through a Shaft or Drive Belts: 75% of full speed in flowing water, 60% in still water. Place it on water.',
'drive_belt':'Carries turning across a gap. Right-click a Water Wheel, Flywheel, Gearbox or Shaft, then the machine. Uses one belt per block, up to 5 blocks.',
'quarry_controller':'Sets up and runs a Quarry. Place it first: the area lies out from its back, with a Quarry Pillar on each corner. Runs on pickaxes and Resonance. Mined items go to a Rune Core covering a pillar, or to a chest touching the controller.',
'resonance_bucket':'Resonance as a liquid: 25 Resonance in each mB, so a bucket holds 25,000. Keep it in any tank; runes, sigils, the Quarry and the Rune Core draw it from tanks nearby.',
# new
'shaft':'Carries turning in a straight line from a turning block to the machines along it. An Iron Shaft line reaches further than a wooden one.',
'gearbox':'Turns a Shaft line round a corner or splits it.',
'flywheel':'On the side of an Emberforge, it turns while the forge burns.',
'fluid_pipe':"Moves liquids. Five tiers, {fluid_pipe_speeds} buckets a second. Right-click a placed pipe with the next metal to upgrade it.",
'blazing_charge':'The hottest fuel. Heat Pipes reach further on it.',
'cinderite':"Found in the Nether's basalt deltas and blackstone. Needs an iron pickaxe.",
'voidstone':'Found on the End islands. The material of the Void-bound tier.',
'bin':'Stores large amounts of a few items: 1 drawer of 32 stacks, 2 of 16 or 4 of 8. Right-click to put in, left-click to take out.',
'capacity_upgrade':'On a Bin, multiplies what every drawer holds: Iron x2, Emberbrass x4, Moonsilver x8, Cinderite x16, Voidstone x32.',
'void_upgrade':'On a Bin, deletes extra items once a drawer is full.',
'compactor':'Optional. Stores packable items on the Bin network packed down, and hands them back as ingots.',
'bin_controller':"Puts items away into the Bins and chests its pipes reach, and remembers each item's place for good.",
'sawmill':"A turning machine. A log gives 6 planks and some Sawdust. Any mod's wood.",
'sawdust':'Fuel, compost, and bone meal in a Mixing Vat. 4 make 2 Particle Board.',
'particle_board':'4 make 2 planks. Makes the Pin Board.',
'pump':'A turning machine. Draws liquid from the world: endless water from a 2x2 pool, about {lava_per_source} buckets per lava source. Reaches {pump_reach} blocks.'}
L=load(A/'lang/en_us.json')
for k,v in T.items(): L[I+k]=v
for k in list(L):
    if k.startswith(I): L[k]=L[k].replace('an Arcane Quarry','a Quarry').replace('the Arcane Quarry','the Quarry')
L['gui.aof_industry.power.heated']='Heated by an Emberforge'; L['block.aof_industry.rune_table.already_attuned']='This Core Link already has its Voidstone upgrade'
L['message.aof_industry.vat.needs_heat']='This needs heat: set the vat on a lit campfire, fire, lava, magma or a lit Emberforge'
L['screen.aof_industry.machine.powered']='Powered by an Emberforge or rotation'; L['jei.aof_industry.sawing']='Sawing'
dump(A/'lang/en_us.json',L)
# Sawdust in a Mixing Vat: 8 for a bone meal, as 8 composted things roughly make one
dump(D/'recipes/vat/bone_meal_from_sawdust.json',{'type':ID+'vat_mixing','inputs':[{'ingredient':{'item':ID+'sawdust'},'count':8}],'fluid':{'fluid':'minecraft:water','amount':250},'result':{'item':'minecraft:bone_meal'},'time':100,'colour':'#D8CDB0'})
