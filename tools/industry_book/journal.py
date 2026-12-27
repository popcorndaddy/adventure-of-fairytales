"""Writes the Artificer's Journal (Storage & Industry's book) into the mod, as a Patchouli book that the shared AOF book screen reads,
and writes the mod's JEI information pages from the same facts so the two never disagree.

Owner, 23 Dec: the guide book, item descriptions and JEI information "need to match EXACTLY how vanilla Minecraft and ALL big mods
word and describe theirs ... And the layout should be extremely similar to all of their mod guide books as well." So the journal is
laid out like the big mods' manuals (Botania's Lexica Botania, Immersive Engineering's Engineer's Manual, Ars Nouveau's Worn
Notebook): one tab per topic in the order you reach them, each entry opening with the block or item in a spotlight and a plain
description of what it is and does, then how to use it, then its recipe, with a 3D preview for multiblocks. Wording follows those
manuals and vanilla: short descriptive sentences in the present tense, the thing's name in accent ink, no story or chatter.
The Book of Creatures look stays (cover, tabs, font switch).

    python3 tools/industry_book/journal.py
"""
import json
import shutil
from collections import OrderedDict
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
NS = "aof_industry"
DATA = REPO / "industry-mod/res/data/aof_industry/patchouli_books/artificers_journal"
BOOK = REPO / "industry-mod/res/assets/aof_industry/patchouli_books/artificers_journal/en_us"
LANG = REPO / "industry-mod/res/assets/aof_industry/lang/en_us.json"

I = lambda t: "$(item)" + t + "$()"            # a block or item name, in the accent ink
K = lambda t: "$(thing)" + t + "$()"           # a key idea
L = lambda entry, t: f"$(l:{NS}:{entry})" + t + "$(/l)"
ANVIL, HAMMER, WRENCH, SPECS = I("Artificer's Anvil"), I("Artificer's Hammer"), I("Artificer's Wrench"), I("Inspector's Spectacles")


def text(t, title=None):
    p = {"type": "patchouli:text", "text": t}
    if title: p["title"] = title
    return p


def spot(item, t, title=None):
    p = {"type": "patchouli:spotlight", "item": item if ":" in item else f"{NS}:{item}", "text": t, "link_recipe": True}
    if title: p["title"] = title
    return p


def craft(r, r2=None, t=None, title=None):
    p = {"type": "patchouli:crafting", "recipe": f"{NS}:{r}"}
    if r2: p["recipe2"] = f"{NS}:{r2}"
    if t: p["text"] = t
    if title: p["title"] = title
    return p


RITUALS = REPO / "industry-mod/res/data/aof_industry/recipes/rune_ritual"


def ritual(name, t=None, title=None):
    """A ritual as the Rune Table lays it out: the centre item on the table, the four pedestals on the diagonals and the
    result, read from the ritual recipe; the cost goes under it."""
    r = json.loads((RITUALS / f"{name}.json").read_text())
    ped = [x["item"] + x.get("nbt", "") for x in r["pedestals"]] + ["minecraft:air"] * (4 - len(r["pedestals"]))
    p = {"type": f"{NS}:ritual", "centre": r["centre"]["item"], "p1": ped[0], "p2": ped[1], "p3": ped[2], "p4": ped[3],
         "result": r["result"]["item"], "title": title or "Ritual",
         "text": (t + "$(br2)" if t else "") + f"Costs {r['resonance']:,} Resonance."}
    return p


# The ritual page: the four pedestals on the diagonals round the table's item, the result framed to its right (Patchouli
# template syntax, so Patchouli and our own book screen both draw it).
RITUAL_TEMPLATE = {"components": [
    {"type": "patchouli:header", "text": "#title", "x": -1, "y": -1},
    {"type": "patchouli:item", "item": "#p1", "x": 12, "y": 16},
    {"type": "patchouli:item", "item": "#p2", "x": 52, "y": 16},
    {"type": "patchouli:item", "item": "#p3", "x": 12, "y": 56},
    {"type": "patchouli:item", "item": "#p4", "x": 52, "y": 56},
    {"type": "patchouli:item", "item": "#centre", "x": 32, "y": 36, "framed": True},
    {"type": "patchouli:item", "item": "#result", "x": 88, "y": 36, "framed": True},
    {"type": "patchouli:text", "text": "#text", "x": 0, "y": 80},
]}


def multiblock(name, pattern, mapping, t):
    return {"type": "patchouli:multiblock", "name": name, "multiblock": {"pattern": pattern, "mapping": mapping}, "text": t}


# ---------------------------------------------------------------------------------------------------------------------------------
# The categories, in the order you reach them. Each entry: (id, name, icon, pages).
# ---------------------------------------------------------------------------------------------------------------------------------
CATEGORIES = OrderedDict()

CATEGORIES["basics"] = ("Getting Started", "Tools, metals and fuel: the first things you make.", "artificers_anvil", [
    ("introduction", "Introduction", "artificers_journal", [
        text(f"{I('Storage & Industry')} adds metalworking, machines and logistics, and later a branch of magic that automates "
             f"them: Resonance, runes and the {I('Rune Core')}.$(br2)Each tab of this journal covers one part of the mod, in the "
             f"order you'll need it. JEI shows every recipe.", "Storage & Industry"),
        text(f"A rough order to follow:$(li){L('basics/anvil', 'Plates')} on the Artificer's Anvil"
             f"$(li){L('machines/hearth_smelter', 'The Hearth Smelter')} and {L('machines/mechanical_press', 'Mechanical Press')}"
             f"$(li){L('power/ember_generator', 'Power')} and {L('machines/alloy_crucible', 'alloys')}"
             f"$(li){L('ores/crusher', 'Ore processing')}$(li){L('logistics/conveyor', 'Belts')}, "
             f"{L('logistics/item_pipe', 'pipes')} and the {L('automation/assembler', 'Assembler')}"
             f"$(li){L('resonance/pockets', 'Resonance')}, {L('runes/rune_table', 'runes')} and the "
             f"{L('core/rune_core', 'Rune Core')}", "Progression"),
    ]),
    ("anvil", "Artificer's Anvil", "artificers_anvil", [
        spot("artificers_anvil", f"The {ANVIL} hammers ingots into plates. Plates are "
                                 f"used in almost every recipe in this mod."),
        text(f"Right-click the anvil with an ingot to place it on top, then strike it with a hammer. A plate takes "
             f"{K('6 strikes')}.$(br2)The coals in front glow every 0.8 seconds. A strike while they glow counts double.$(br2)"
             f"Any ingot that has a plate works, including ingots from other mods. Raw Emberstone hammers into "
             f"{I('Ember Dust')}.", "Hammering"),
        craft("artificers_anvil"),
    ]),
    ("hammers", "Hammers", "artificers_hammer", [
        spot("artificers_hammer", f"Hammers strike the {ANVIL}, the Rune Table and the "
                                  f"Rune Core. Better hammers work the anvil faster."),
        text(f"$(li){HAMMER}: one strike every 0.4 seconds."
             f"$(li){I('Emberbrass Hammer')}: one strike every 0.25 seconds.$(li){I('Moonsilver Hammer')}: one strike every "
             f"0.25 seconds, and each strike counts twice.$(br2)Each hammer is crafted from the one before it.", "Tiers"),
        craft("artificers_hammer"),
        craft("emberbrass_hammer", "moonsilver_hammer"),
    ]),
    ("wrench", "Artificer's Wrench", "artificers_wrench", [
        spot("artificers_wrench", f"The {WRENCH} configures machines, pipes and belts."),
        text(f"$(li){K('Machine face')}: right-click to cycle in and out, in only, out only, and closed. Hoppers, pipes and "
             f"other mods follow these settings.$(li){K('Item Pipe end')}: right-click to cycle Import, Output and Off."
             f"$(li){K('Conveyor Belt')}: right-click to reverse the line.$(li){K('Sneak-right-click')}: rotate a machine, or "
             f"pick up a pipe or belt.$(li){K('Rune Core storage')}: sneak-right-click a chest to hide it from the Core.", "Uses"),
        craft("artificers_wrench"),
    ]),
    ("parts_pouch", "Parts Pouch", "parts_pouch", [
        spot("parts_pouch", f"The {I('Parts Pouch')} holds 9 stacks of parts: plates, gears, wire, springs, shapes and upgrades, "
                            f"from any mod. Right-click to open it."),
        craft("parts_pouch"),
    ]),
    ("ores", "Emberstone and Moonsilver", "raw_emberstone", [
        spot("emberstone_ore", f"{I('Emberstone Ore')} generates in the Overworld between Y -48 and Y 16, most often around "
                               f"Y -16, in stone and deepslate. It requires an iron pickaxe and drops Raw Emberstone."),
        text(f"Raw Emberstone cannot be smelted. Hammer it on the anvil for 1 {I('Ember Dust')}, or crush it in a Crusher for "
             f"2.$(br2)Ember Dust makes {I('Ember Charge')} and {I('Emberbrass')}.", "Ember Dust"),
        spot("moonsilver_ore", f"{I('Moonsilver Ore')} generates in the Overworld from Y 80 upward, in mountains and cliffs. It "
                               f"requires an iron pickaxe. Raw Moonsilver smelts into a Moonsilver Ingot."),
    ]),
    ("ember_charge", "Ember Charge", "ember_charge", [
        spot("ember_charge", f"{I('Ember Charge')} is a fuel. It burns 15 times longer than coal in any furnace or machine."),
        craft("ember_charge"),
    ]),
])

CATEGORIES["machines"] = ("Machines", "Smelting, pressing, alloying and the upgrades that speed them up.", "hearth_smelter", [
    ("hearth_smelter", "Hearth Smelter", "hearth_smelter", [
        spot("hearth_smelter", f"The {I('Hearth Smelter')} is a furnace with several lanes. Each lane smelts one item at a time, "
                               f"side by side with the others."),
        text(f"Right-click it to open its screen: inputs along the top, outputs along the bottom, fuel on the left."
             f"$(br2){K('Tiers')}: 2, 3, 5 and 7 lanes, at 1.1, 1.2, 1.3 and 1.4 times furnace speed. Each tier is crafted "
             f"around the one before it.$(br2)The hopper button pushes results into a touching pipe or container. The tab on "
             f"the right holds upgrades.", "Use"),
        text(f"While an {L('power/ember_generator', 'Ember Generator')}, a Water Wheel or a shaft powers it, the smelter needs no "
             f"fuel and its fuel slot is hidden.", "Power"),
        craft("hearth_smelter"),
        craft("iron_hearth_smelter", "emberbrass_hearth_smelter"),
        craft("moonsilver_hearth_smelter"),
    ]),
    ("mechanical_press", "Mechanical Press", "mechanical_press", [
        spot("mechanical_press", f"The {I('Mechanical Press')} presses ingots into plates. With a shape on it, it makes gears or "
                                 f"wire instead."),
        text(f"Right-click it with metal, or throw the metal on top. An empty hand takes the finished parts.$(br2)The press "
             f"only runs when turned: a {L('power/hand_crank', 'Hand Crank')}, a {L('power/water_wheel', 'Water Wheel')}, an "
             f"{L('power/ember_engine', 'Ember Engine')} or a Create shaft.$(br2){K('Tiers')}: 1, 3, 5 and 7 parts per press.",
             "Use"),
        craft("mechanical_press"),
        craft("iron_mechanical_press", "emberbrass_mechanical_press"),
        craft("moonsilver_mechanical_press"),
    ]),
    ("shapes", "Shapes", "gear_shape", [
        spot("gear_shape", f"Place a shape on a Mechanical Press to change what it makes: the {I('Gear Shape')} for gears, the "
                           f"{I('Wire Shape')} for wire. Shapes never wear out. Sneak-right-click the press with an empty hand "
                           f"to take one off."),
        craft("gear_shape", "wire_shape"),
        craft("moonsilver_spool", t="Wire wound onto two sticks."),
    ]),
    ("upgrades", "Upgrades", "speed_upgrade", [
        spot("speed_upgrade", f"Upgrades go in a machine's upgrade tab, or are right-clicked onto machines without a screen. All "
                              f"upgrades are made from an {I('Upgrade Frame')}."),
        text(f"$(li){I('Speed Upgrade')}: the machine works 1.5 times as fast per upgrade, using more fuel. Up to 4."
             f"$(li){I('Efficiency Upgrade')}: fuel lasts 25% longer per upgrade. Up to 4.$(br2)Speed Upgrades do nothing "
             f"while a Hand Crank turns the machine.", "Types"),
        craft("upgrade_frame"),
        craft("speed_upgrade", "efficiency_upgrade"),
    ]),
    ("alloy_crucible", "Alloy Crucible", "alloy_crucible", [
        spot("alloy_crucible", f"The {I('Alloy Crucible')} melts metals together into alloys such as Emberbrass and Steel."),
        text(f"Right-click it with metals, or throw them in. The crucible is heated by an "
             f"{L('power/ember_generator', 'Ember Generator')} or turned by rotation power.$(br2)When the alloy is ready, pull "
             f"the lever (right-click) or send a redstone pulse to pour one ingot. Take the ingot once it cools.$(br2)With "
             f"Create, Tinkers' Construct or Thermal Series installed, it also makes their alloys.", "Use"),
        craft("alloy_crucible"),
    ]),
    ("mixing_vat", "Mixing Vat", "mixing_vat", [
        spot("mixing_vat", f"The {I('Mixing Vat')} is a cauldron that mixes, cooks, brews and dyes, at the same cost as the "
                           f"machine each recipe comes from. It has no screen."),
        text(f"Right-click it with ingredients or throw them in, and pour liquids in with buckets or bottles. It starts by "
             f"itself when the contents make something. An empty hand takes out finished items; a bottle, bowl or bucket takes "
             f"potions, meals or liquid.$(br2)Recipes that need heat need a heat source under it, such as a lit campfire.",
             "Use"),
        text(f"$(li)Create's mixing recipes$(li)Farmer's Delight's cooking pot recipes$(li)Potions: a bucket of water makes 3 "
             f"bottles; one blaze powder lasts 20 brews. Put in every ingredient at once and the vat brews them in the right "
             f"order.$(li)Dyeing, in water", "Recipes"),
        craft("mixing_vat"),
    ]),
    ("reclaimer", "Reclaimer", "reclaimer", [
        spot("reclaimer", f"The {I('Reclaimer')} takes tools, weapons and armor apart and gives back part of what they were made "
                          f"from."),
        text(f"Right-click it with an item to place it on the anvil; the hammer taps it apart and the parts drop in front.$(br2)It "
             f"returns about three quarters of the materials, less the more worn the item is. Enchantments return as "
             f"experience. Netherite gear returns its netherite ingot and the diamond gear beneath.$(br2)With Apotheosis, socketed "
             f"gems return too; below a quarter durability they come back one rarity lower.", "Use"),
        craft("reclaimer"),
    ]),
])

CATEGORIES["power"] = ("Power", "Heat and rotation: running machines without feeding each one.", "ember_boiler", [
    ("ember_generator", "Ember Generator", "ember_boiler", [
        spot("ember_boiler", f"The {I('Ember Generator')} burns any furnace fuel and heats the machines around it, so they need "
                             f"no fuel of their own."),
        text(f"It heats up to 6 machines: touching ones, and ones joined to it by {I('Brass Heat Pipes')} up to 16 pipes away. "
             f"It burns only while a heated machine is working, and uses 10% less fuel than the machines would alone.$(br2)The "
             f"Crusher, Sifter and Alloy Crucible have no fuel slot: they run on a generator's heat or on rotation.", "Use"),
        craft("ember_boiler"),
        craft("brass_heat_pipe"),
    ]),
    ("hand_crank", "Hand Crank", "hand_crank", [
        spot("hand_crank", f"The {I('Hand Crank')} turns a machine by hand. Place it on a machine and hold right-click."),
        text("A cranked machine runs at 75% speed. Cranking costs a little hunger, and Speed Upgrades have no effect."),
        craft("hand_crank"),
    ]),
    ("water_wheel", "Water Wheel", "water_wheel", [
        spot("water_wheel", f"The {I('Water Wheel')} turns machines for free. Place it on water; it floats on the surface."),
        text(f"Connect machines to it with {L('power/drive_belt', 'Drive Belts')}. One wheel turns up to 4 machines, each at "
             f"full speed: 75% of fuel speed in flowing water, 60% in still water.", "Use"),
        craft("water_wheel"),
    ]),
    ("drive_belt", "Drive Belts", "drive_belt", [
        spot("drive_belt", f"A {I('Drive Belt')} carries rotation from a Water Wheel to a machine. Right-click the wheel, then the "
                           f"machine. Sneak-right-click to cancel."),
        text(f"A belt uses one Drive Belt per block it spans, up to 5 blocks. A {I('Belt Post')} supports longer runs and splits "
             f"a belt; it holds up to 4 belts.$(br2)Hit a belt to take it down and get its Drive Belts back.", "Length"),
        craft("drive_belt", "belt_post"),
        text(f"With Create installed, a turning shaft or cog can power our machines directly. Each machine puts 4 stress units "
             f"per RPM on the network and needs at least 4 RPM.", "With Create"),
    ]),
    ("ember_engine", "Ember Engine", "ember_engine", [
        spot("ember_engine", f"The {I('Ember Engine')} burns fuel to turn every machine it touches at 1.5 times fuel speed. It "
                             f"burns only while a machine is working."),
        craft("ember_engine"),
    ]),
])

CATEGORIES["ores"] = ("Ore Processing", "Crushing and sifting raw ore for more metal.", "crusher", [
    ("crusher", "Crusher", "crusher", [
        spot("crusher", f"The {I('Crusher')} crushes raw ore into Crushed Ore, and grinds some materials into more than crafting "
                        f"gives."),
        text(f"Throw items in or right-click it with them. Each raw ore gives 1 Crushed Ore, with a 35% chance of a second. "
             f"Crushed Ore smelts into an ingot, or can be sifted for nuggets first.$(br2)The Crusher runs on heat from an Ember "
             f"Generator or on rotation.", "Use"),
        craft("crusher"),
    ]),
    ("sifting_table", "Sifting Table", "sifting_table", [
        spot("sifting_table", f"The {I('Sifting Table')} sifts Crushed Ore by hand with a brush."),
        text(f"Right-click it with Crushed Ore (up to 8), then brush it. Each Crushed Ore gives a Sifted Ore, which smelts into an "
             f"ingot, and {K('4 nuggets')}. Better brushes work faster.$(br2)Each ore has a 3% chance to turn up a find: flint, "
             f"clay or bones; lapis, redstone or amethyst; diamonds, emeralds or pottery sherds; and, rarely, an armor trim "
             f"template.", "Use"),
        craft("sifting_table"),
    ]),
    ("sifter", "Sifter", "sifter", [
        spot("sifter", f"The {I('Sifter')} sifts Crushed Ore automatically, faster than brushing."),
        text(f"Each Crushed Ore gives a Sifted Ore and {K('3 nuggets')}. Finds turn up half as often as by hand, and never armor "
             f"trim templates. It also sifts gravel, sand and soul sand for finds.$(br2)It runs on heat from an Ember Generator "
             f"or on rotation.", "Use"),
        craft("sifter"),
    ]),
])

CATEGORIES["logistics"] = ("Logistics", "Moving items between machines and storage.", "conveyor", [
    ("item_pipe", "Item Pipe", "item_pipe", [
        spot("item_pipe", f"The {I('Item Pipe')} moves items between containers."),
        text(f"Pipe ends start as Import (blue). Set an end to Output (orange) with the wrench to pull items out of the block it "
             f"faces; items go to the nearest Import end with room. Machines push their results into touching pipes.", "Use"),
        craft("item_pipe"),
    ]),
    ("conveyor", "Conveyor Belt", "conveyor", [
        spot("conveyor", f"The {I('Conveyor Belt')} carries items, players and mobs. It needs no power."),
        text(f"Belts follow the line they're placed on. Place one higher or lower for a slope, on top of a belt to go up, or "
             f"against the side of a belt to split or join.$(br2)Machines beside a belt take what they can use. The end of the "
             f"belt feeds the block in front of it.", "Placing"),
        text(f"When a belt passes a chest with an {L('logistics/item_filter', 'Item Filter')}, a short branch drops every item "
             f"the filter names into it. Items never go into a chest filtered for other things. At a split, items take the way "
             f"that leads to a chest filtered for them.", "Filtered Chests"),
        craft("conveyor"),
    ]),
    ("item_filter", "Item Filter", "item_filter", [
        spot("item_filter", f"The {I('Item Filter')} clips onto a chest, barrel or other storage, or onto an Item Pipe end. It "
                            f"holds up to 9 items."),
        text(f"Right-click the filter with an item to add it. An item stands for its whole kind: one iron ingot allows any ingot. "
             f"Right-click with the same item again to allow only that item.$(br2)On a chest, it decides what belts, pipes, the "
             f"Sorting Station and the Rune Core put into it. On a pipe end, it limits what passes.$(br2)Sneak-right-click with "
             f"an empty hand to remove the last item, or the filter when it's empty.", "Use"),
        craft("item_filter"),
    ]),
    ("sorting_station", "Sorting Station", "sorting_station", [
        spot("sorting_station", f"The {I('Sorting Station')} sorts what you bring home into your chests, through the belts and "
                                f"pipes touching its pillars."),
        text(f"Fill it by hanging a backpack on its glass (right-click with the backpack; right-click the glass to take it back), by placing a backpack against its glass, or through its screen.$(br2)Each item goes to a "
             f"chest whose filter takes it; else the chest holding the most of it; else the chest it was last kept in; else the "
             f"chest holding most of its kind. Items with nowhere to go wait inside.", "Use"),
        craft("sorting_station"),
    ]),
])

CATEGORIES["automation"] = ("Automation", "Crafting from your storage.", "assembler", [
    ("assembler", "Assembler", "assembler", [
        spot("assembler", f"The {I('Assembler')} crafts from the storage around it, including the parts the recipe needs."),
        text(f"It uses any storage touching it, and storage touching that storage, up to 16 blocks away. A {I('Storage Bridge')} "
             f"carries the connection across a gap.$(br2)Choose a recipe with JEI's + button, set an amount and press Start. It "
             f"plans the whole job, shows what's missing, and puts the results into your storage.", "Use"),
        text(f"It also uses machines within 24 blocks while they're idle: furnaces, our machines, and Create's press, mixer and "
             f"millstone. It loads them, fuels them from storage and collects their results.$(br2)It never uses enchanted, "
             f"damaged or named items.", "Machines"),
        craft("assembler"),
        craft("storage_bridge"),
    ]),
])

CATEGORIES["resonance"] = ("Resonance", "The magic energy found in underground pockets, and how to collect it.", "resonance_cluster", [
    ("pockets", "Resonance Pockets", "budding_resonance", [
        spot("budding_resonance", f"{I('Resonance pockets')} are geodes that generate in the Overworld between Y -50 and Y 20. "
                                  f"Each holds 1 to 4 {I('Budding Resonance')} blocks and 10 to 30 crystals."),
        text(f"Crystals grow through three stages: Sliver, Bloom and Cluster. Breaking a Cluster drops {I('Resonance Shards')}. "
             f"Budding Resonance never wears out; it slowly regrows its crystals.$(br2)A rare {I('Echo Bloom')} drops a "
             f"{I('Resonant Heart')}.", "Crystals"),
    ]),
    ("compass", "Resonance Compass", "resonance_compass", [
        spot("resonance_compass", f"The {I('Resonance Compass')} points to the nearest Budding Resonance within 6 chunks, and "
                                  f"hums faster as you get closer."),
        craft("resonance_compass"),
    ]),
    ("spectacles", "Inspector's Spectacles", "inspectors_spectacles", [
        spot("inspectors_spectacles", f"Worn on the head, {SPECS} show Resonance crystals through stone within 16 blocks, "
                                      f"with how much each holds. They also show what an Assembler reaches."),
        craft("inspectors_spectacles"),
    ]),
    ("extractor", "Resonance Extractor", "resonance_extractor", [
        spot("resonance_extractor", f"The {I('Resonance Extractor')} draws {I('Raw Resonance')}, a liquid, from crystals within "
                                    f"6 blocks, up to 8 at once."),
        text(f"A drained crystal goes dark. Crystals on Budding Resonance break away and regrow; crystals on a plain Block of "
             f"Resonance stay dark for good.$(br2)The Extractor holds 8 buckets and keeps them when broken. Pipe or bucket the "
             f"liquid into a Resonance Attuner.", "Use"),
        craft("resonance_extractor"),
    ]),
    ("attuner", "Resonance Attuner", "resonance_attuner", [
        spot("resonance_attuner", f"The {I('Resonance Attuner')} turns Raw Resonance into Resonance, the energy used by runes, "
                                  f"the Rune Core and the Arcane Quarry."),
        text(f"Pour Raw Resonance in by bucket or pipe. Each mB of Raw Resonance makes 1 mB of Resonance (25 Resonance), at 1,000 Resonance a second, with no fuel. The crystal "
             f"on top sends it to the nearest tank within 12 blocks that holds Resonance or nothing.", "Use"),
        craft("resonance_attuner"),
    ]),
    ("storing_resonance", "Storing Resonance", "resonance_bucket", [      # owner, 26 Dec: Resonance is a liquid in tanks, not Cells
        spot("resonance_bucket", f"{I('Resonance')} is a liquid. Keep it in any tank, carry it in a bucket, or pipe it like water. Each "
                                 f"mB holds 25 Resonance, so a bucket holds 25,000 and a Copper Tank 200,000."),
        text("Rituals, sigils, the Arcane Quarry and the Rune Core draw Resonance from tanks nearby. Look at a tank with Jade to see "
             "how much Resonance it holds."),
    ]),
])

CATEGORIES["runes"] = ("Runes", "Rituals at the Rune Table, and the sigils that change how machines work.", "rune_table", [
    ("rune_table", "Rune Table", "rune_table", [
        spot("rune_table", f"The {I('Rune Table')} performs rituals: it combines the item on it with the items on up to four "
                           f"{I('Rune Pedestals')}, using Resonance from tanks within 6 blocks."),
        text(f"Place the pedestals on the diagonals, two blocks out from the table; the table shows where they go until all four "
             f"stand. Right-click the table and the pedestals with "
             f"the ingredients, then strike the table with a hammer or give it a redstone pulse.$(br2)JEI shows every ritual with "
             f"its Resonance cost.", "Rituals"),
        craft("rune_table", "rune_pedestal"),
    ]),
    ("runesteel", "Runesteel", "runesteel_ingot", [
        spot("runesteel_ingot", f"{I('Runesteel Ingots')} are made at the Rune Table, from Steel Ingots and Resonance Shards."),
        ritual("runesteel_ingot"),
    ]),
    ("blank_sigil", "Blank Sigil", "blank_sigil", [
        spot("blank_sigil", f"Every sigil starts as a {I('Blank Sigil')}. Sigils are bound to a face of a block: sneak-right-click "
                            f"the face with the sigil to bind it, and sneak-right-click with an empty hand to take it back.$(br2)"
                            f"Tiered machines hold one sigil per tier; other machines hold two."),
        ritual("blank_sigil"),
    ]),
    ("kindling_sigil", "Kindling Sigil", "kindling_sigil", [
        spot("kindling_sigil", f"On an Ember Generator or Hearth Smelter, the {I('Kindling Sigil')} burns Resonance from tanks "
                               f"within 8 blocks instead of fuel."),
        ritual("kindling_sigil"),
    ]),
    ("wisdom_sigil", "Wisdom Sigil", "wisdom_sigil", [
        spot("wisdom_sigil", f"On a tank, the {I('Wisdom Sigil')} draws in experience as Liquid Experience: from machines' work, "
                             f"the Arcane Quarry and orbs within 8 blocks."),
        ritual("wisdom_sigil"),
    ]),
    ("gathering_sigil", "Gathering Sigil", "gathering_sigil", [
        spot("gathering_sigil", f"On a chest or other storage, the {I('Gathering Sigil')} pulls dropped items within 8 blocks into "
                                f"it. A filtered chest only pulls what its filter takes."),
        ritual("gathering_sigil"),
    ]),
    ("plenty_sigil", "Plenty Sigil", "plenty_sigil", [
        spot("plenty_sigil", f"On a Crusher, Sifter or Mixing Vat, the {I('Plenty Sigil')} gives a 10% chance of one extra "
                             f"result, for 250 Resonance each time."),
        ritual("plenty_sigil"),
    ]),
    ("mending_sigil", "Mending Sigil", "mending_sigil", [
        spot("mending_sigil", f"On a Reclaimer, the {I('Mending Sigil')} takes damaged gear apart as if it were new, and gems "
                              f"keep their rarity."),
        ritual("mending_sigil"),
    ]),
])

CORE_PATTERN = [["P   P", "     ", "  0  ", "     ", "P   P"], ["FFFFF", "FFFFF", "FFFFF", "FFFFF", "FFFFF"]]
CATEGORIES["core"] = ("The Rune Core", "All your storage in one place, and the tools that reach it.", "rune_core", [
    ("rune_core", "Rune Core", "rune_core", [
        spot("rune_core", f"The {I('Rune Core')} joins every chest and storage block within 24 blocks into one inventory. Items "
                          f"float to and from it on their own."),
        multiblock("Rune Core", CORE_PATTERN, {"P": f"{NS}:core_pylon", "F": f"{NS}:core_flagstone", "0": f"{NS}:rune_core"},
                   "A 5 by 5 floor of Core Flagstone, the Core in the middle, and a Core Pylon on each corner. Holding the Core "
                   "shows the outline in the world."),
        text(f"The Core is made by a ritual: a Block of Resonance on the table with two Runesteel Ingots and two Eyes of Ender, "
             f"for 10,000 Resonance.$(br2)When the structure is complete, strike the Core with a hammer to wake it.", "Waking"),
        text(f"Right-click the awake Core to open its screen: everything it can reach, searchable. The Craft tab crafts through "
             f"an Assembler in range.$(br2)Joined chests slowly empty into the pylon gems. A chest with an Item Filter keeps what "
             f"its filter names, and the Core sorts those items into it. A chest marked with the wrench (sneak-right-click) is "
             f"hidden from the Core.$(br2)While awake, the Core keeps its area loaded.", "Storage"),
        craft("core_flagstone", "core_pylon"),
    ]),
    ("gems", "Pylon Gems", "rough_gem", [
        spot("rough_gem", f"Gems set in the Core Pylons store items, up to 63 kinds each. Right-click a pylon with a gem to set it; "
                          f"sneak-right-click with an empty hand to take it out with its contents."),
        text(f"$(li){I('Rough Gem')}: 8,000 items$(li){I('Cut Gem')}: 32,000$(li){I('Polished Gem')}: 128,000"
             f"$(li){I('Radiant Gem')}: 512,000$(br2)Each grade is made by a ritual from the one before. Upgrading a gem keeps "
             f"its contents.", "Grades"),
    ]),
    ("wisp_lantern", "Wisp Lantern", "wisp_lantern", [
        spot("wisp_lantern", f"A {I('Wisp Lantern')} placed within the Core's range extends that range around itself. Lanterns "
                             f"chain from one to the next."),
        craft("wisp_lantern"),
    ]),
    ("scrying_orb", "Scrying Orb", "scrying_orb", [
        spot("scrying_orb", f"The {I('Scrying Orb')} opens a Rune Core's screen from anywhere in the same dimension. "
                            f"Sneak-right-click a Core to link it, then right-click to look into it."),
        text(f"Attuned at the Rune Table with two Eyes of Ender, an Echo Shard and Crying Obsidian, it works from every dimension. "
             f"In a Curios charm slot, a key opens it.", "Attuning"),
        craft("scrying_orb"),
    ]),
])

CATEGORIES["quarry"] = ("Arcane Quarry", "Mining an area automatically, and storing experience.", "quarry_controller", [
    ("quarry", "Arcane Quarry", "quarry_controller", [
        spot("quarry_controller", f"The {I('Arcane Quarry')} mines an area with your own pickaxe. It is a Quarry Controller and four "
                                  f"Quarry Pillars."),
        text(f"Place the controller first. The area lies out from its back, centered on it. Right-click it to set the width, "
             f"length, depth and offset, and whether it digs down, up or ahead into a wall. Show Area outlines the area and the "
             f"four spots where the {I('Quarry Pillars')} go. Pillars only count on those spots.", "Setting Up"),
        text(f"Put a pickaxe in the controller and press Start. The pickaxe's enchantments apply. It loses 1 durability every 6 "
             f"blocks and stops at 1 durability; a Mending pickaxe repairs itself from the experience the Quarry collects."
             f"$(br2)Each block costs 2 Resonance from tanks within 8 blocks. It starts with 3 pickaxes, and each Speed Upgrade adds 2; Efficiency Upgrades "
             f"lower the cost.", "Running"),
        text(f"Mined items go to a Rune Core whose range covers a pillar, or else into a container touching the controller. With "
             f"neither, the Quarry won't start.$(br2)"
             f"The Ignore List throws items away: type an item ID, a #tag or an @mod, or drop an item in its box. It starts with "
             f"stone, cobblestone, dirt and tuff.", "Items"),
        craft("quarry_controller", "quarry_pillar"),
    ]),
    ("tanks", "Tanks", "copper_tank", [
        spot("copper_tank", f"Tanks hold one liquid: the {I('Copper Tank')} 8 buckets, the {I('Emberbrass Tank')} 32 and the "
                            f"{I('Moonsilver Tank')} 128. A tank takes experience orbs that land on it as Liquid Experience."),
        text(f"With a {L('runes/wisdom_sigil', 'Wisdom Sigil')}, a tank draws in experience from nearby machines, the Quarry and loose "
             f"orbs. Liquid Experience is 20 mB per point, as in Mekanism and EnderIO.", "Experience"),
        craft("copper_tank"),
        craft("emberbrass_tank", "moonsilver_tank"),
    ]),
])


# ---------------------------------------------------------------------------------------------------------------------------------
# JEI information pages: one short description per item, in JEI's own plain style.
# ---------------------------------------------------------------------------------------------------------------------------------
JEI = {
    "anvil": "Hammers ingots into plates. Right-click with an ingot to place it, then strike it with a hammer. A plate takes 6 strikes; a strike while the coals glow counts double.\n\nWorks with any ingot that has a plate, from any mod. Also hammers Raw Emberstone into Ember Dust.",
    "hammer": "Strikes the Artificer's Anvil. The Emberbrass Hammer strikes faster; the Moonsilver Hammer's strikes count double.",
    "wrench": "Configures machines, pipes and belts.\n- Machine face: cycle in and out, in only, out only, closed.\n- Pipe end: cycle Import, Output, Off.\n- Conveyor Belt: reverse the line.\n- Sneak-right-click: rotate a machine, or pick up a pipe or belt.\n- Sneak-right-click a chest: hide it from the Rune Core.",
    "pouch": "Holds 9 stacks of parts: plates, gears, wire, springs, shapes and upgrades, from any mod.",
    "emberstone_ore": "Generates in the Overworld between Y -48 and Y 16, most often around Y -16, in stone and deepslate.\n\nRequires an iron pickaxe. Drops Raw Emberstone.",
    "moonsilver_ore": "Generates in the Overworld from Y 80 upward, in mountains and cliffs.\n\nRequires an iron pickaxe. Drops Raw Moonsilver.",
    "raw_emberstone": "Cannot be smelted. Hammer it on the Artificer's Anvil for 1 Ember Dust, or crush it in a Crusher for 2.",
    "raw_moonsilver": "Smelts into a Moonsilver Ingot. Crush and sift it first for extra nuggets.",
    "ember_dust": "Used to make Emberbrass and Ember Charge.",
    "ember_charge": "Fuel. Burns 15 times longer than coal in any furnace or machine.",
    "smelter": "A furnace with several lanes, each smelting one item. Tiers have 2, 3, 5 and 7 lanes, at 1.1 to 1.4 times furnace speed. Craft each tier from the one before.\n\nNeeds no fuel while an Ember Generator, Water Wheel or shaft powers it.",
    "press": "Presses ingots into plates. With a Gear Shape or Wire Shape on it, makes gears or wire. Tiers make 1, 3, 5 or 7 parts per press.\n\nMust be turned: Hand Crank, Water Wheel, Ember Engine or Create shaft.",
    "shapes": "Place on a Mechanical Press to change what it makes. Never wears out.",
    "wire": "Made in a Mechanical Press with a Wire Shape. Wound onto a spool with two sticks.",
    "upgrade_frame": "The base of every machine upgrade.",
    "speed": "Machine upgrade. Each makes the machine work 1.5 times as fast, using more fuel (up to 4). No effect while a Hand Crank turns the machine.",
    "efficiency": "Machine upgrade. Each makes fuel last 25% longer (up to 4).",
    "crucible": "Melts metals into alloys. Right-click with metals or throw them in. Pull the lever or send a redstone pulse to pour an ingot.\n\nHeated by an Ember Generator or turned by rotation power.",
    "boiler": "Burns any fuel to heat up to 6 machines, touching it or joined by Brass Heat Pipes. Heated machines need no fuel, and it uses 10% less than they would. Burns only while a machine is working.",
    "heat_pipe": "Carries heat from an Ember Generator to machines up to 16 pipes away.",
    "hand_crank": "Hold right-click to turn the machine it's on, at 75% speed. Costs a little hunger.",
    "water_wheel": "Turns up to 4 machines through Drive Belts, each at full speed: 75% of fuel speed in flowing water, 60% in still water. Place it on water.",
    "drive_belt": "Connects a Water Wheel to a machine. Right-click the wheel, then the machine. Uses one belt per block, up to 5 blocks.",
    "belt_post": "Supports Drive Belts over long runs and splits them. Holds up to 4 belts.",
    "ember_engine": "Burns fuel to turn every machine it touches, at 1.5 times fuel speed. Burns only while a machine is working.",
    "crusher": "Crushes raw ore into Crushed Ore: 1 each, with a 35% chance of a second. Also grinds some materials (see its recipes).\n\nThrow items in or right-click with them. Runs on Ember Generator heat or rotation.",
    "sifting_table": "Right-click with Crushed Ore (up to 8), then brush it. Each gives a Sifted Ore and 4 nuggets, with a 3% chance of a find.",
    "sifter": "Sifts Crushed Ore automatically: a Sifted Ore and 3 nuggets each. Finds turn up half as often as by hand. Also sifts gravel, sand and soul sand.\n\nRuns on Ember Generator heat or rotation.",
    "item_pipe": "Moves items between containers. Set an end to Output with the Artificer's Wrench to pull items out; they go to the nearest Import end with room.",
    "conveyor": "Carries items, players and mobs. Needs no power.\n\nMachines beside the belt take what they can use; the end feeds the block in front. A filtered chest beside the belt takes the items its filter names.",
    "item_filter": "Clips onto a chest, barrel, other storage or an Item Pipe end. Right-click with an item to add it (up to 9). An item stands for its whole kind; right-click with it again to allow only that item.\n\nSneak-right-click with an empty hand to remove the last item, or the filter.",
    "sorting_station": "Sorts items into the chests reached by the belts and pipes at its pillars. Fill it from a backpack or through its screen.",
    "assembler": "Crafts from the storage touching it, up to 16 blocks away, making the parts it needs. Choose a recipe with JEI's + button.\n\nAlso uses idle machines within 24 blocks. Never uses enchanted, damaged or named items.",
    "storage_bridge": "Carries an Assembler's storage connection across a gap. Holds nothing itself.",
    "reclaimer": "Takes tools, weapons and armor apart, returning about three quarters of their materials, less when worn. Enchantments return as experience.",
    "mixing_vat": "Mixes, cooks, brews and dyes at the cost of the machine each recipe comes from: Create mixing, Farmer's Delight cooking, potions and dyeing. Put in every ingredient of a potion at once and it brews them in the right order. Recipes that need heat need a heat source under it.",
    "molten": "Made by melting in a Tinkers' Construct smeltery. Casts into ingots, plates and tool parts.",
    "budding_resonance": "Found in Resonance pockets underground, 1 to 4 per pocket. Grows Resonance crystals and never wears out.",
    "resonance_compass": "Points to the nearest Budding Resonance within 6 chunks.",
    "resonance_extractor": "Draws Raw Resonance from crystals within 6 blocks, up to 8 at once. Holds 8 buckets.",
    "resonance_attuner": "Turns Raw Resonance into Resonance and sends it to the nearest tank within 12 blocks that holds Resonance or nothing.",
    "resonance_bucket": "Resonance as a liquid: 25 Resonance in each mB, so a bucket holds 25,000. Keep it in any tank; runes, sigils, the Arcane Quarry and the Rune Core draw it from tanks nearby.",
    "inspectors_spectacles": "Worn on the head. Shows what an Assembler reaches, and Resonance crystals through stone within 16 blocks.",
    "rune_table": "Performs rituals with up to four Rune Pedestals, using Resonance from nearby tanks. Strike it with a hammer or send a redstone pulse to begin.",
    "rune_pedestal": "Holds one ritual ingredient. Place up to four on the diagonals, two blocks from a Rune Table.",
    "sigil": "Sneak-right-click a block's face to bind the sigil there; sneak-right-click with an empty hand to take it back.",
    "rune_core": "Joins all storage within 24 blocks into one inventory. Needs a 5x5 Core Flagstone floor and a Core Pylon on each corner; strike it with a hammer to wake it. Use a backpack on an awake Core to empty it in.",
    "core_pylon": "Holds a gem that stores items for the Rune Core. One stands on each corner of the Core's floor.",
    "core_flagstone": "The Rune Core's floor: 25 blocks under and around it.",
    "gem": "Stores items in a Core Pylon, up to 63 kinds. Upgrade it at the Rune Table; it keeps its contents.",
    "wisp_lantern": "Extends a Rune Core's range around itself when placed within that range.",
    "scrying_orb": "Opens a linked Rune Core's screen from anywhere in the same dimension. Sneak-right-click a Core to link it. Attune it at the Rune Table to reach every dimension.",
    "quarry_controller": "Sets up and runs an Arcane Quarry. Place it first: the area lies out from its back, with a Quarry Pillar on each corner. Runs on a pickaxe and 2 Resonance per block. Mined items go to a Rune Core covering a pillar, or to a chest touching the controller.",
    "quarry_pillar": "Marks a corner of an Arcane Quarry. Place it where the Quarry Controller's outline shows.",
    "tank": "Holds one liquid. Takes experience orbs that land on top as Liquid Experience; with a Wisdom Sigil, draws in experience nearby.",
    "resonant_heart": "Dropped by an Echo Bloom, which grows in rare Resonance pockets.",
}
# Which items show which page is listed in compat/IndustryJei.java.


def write_lang():
    d = json.loads(LANG.read_text(), object_pairs_hook=OrderedDict)
    for k in [k for k in d if k.startswith("jei.aof_industry.info.")]: del d[k]
    for k, v in JEI.items(): d[f"jei.aof_industry.info.{k}"] = v
    LANG.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n")


def main():
    if BOOK.exists(): shutil.rmtree(BOOK)
    DATA.mkdir(parents=True, exist_ok=True)
    (DATA / "book.json").write_text(json.dumps({
        "name": "Artificer's Journal",
        "landing_text": f"$(bold)Welcome to the Artificer's Journal.$()$(br2)This journal covers everything in Storage & Industry, "
                        f"from your first iron plate to the Rune Core. Choose a tab to begin, or start with the "
                        f"$(l:{NS}:basics/introduction)Introduction$(/l).",
        "subtitle": "Storage & Industry",
        "version": 2,
        "model": f"{NS}:artificers_journal",
        "book_texture": "patchouli:textures/gui/book_brown.png",
        "show_progress": False,
        "use_resource_pack": True,
        "creative_tab": f"{NS}:main",
        "header_color": "3A2418",
        "text_color": "2E2A24",
        "link_color": "A8541E",
        "link_hover_color": "E0782E",
        "pause_game": False,
        "i18n": False,
    }, indent=1) + "\n")
    (BOOK / "templates").mkdir(parents=True, exist_ok=True)
    (BOOK / "templates/ritual.json").write_text(json.dumps(RITUAL_TEMPLATE, indent=1) + "\n")
    n_entries = 0
    for sort, (cat, (name, desc, icon, entries)) in enumerate(CATEGORIES.items()):
        (BOOK / "categories").mkdir(parents=True, exist_ok=True)
        (BOOK / f"categories/{cat}.json").write_text(json.dumps({
            "name": name, "description": desc, "icon": icon if ":" in icon else f"{NS}:{icon}", "sortnum": sort}, indent=1) + "\n")
        d = BOOK / "entries" / cat; d.mkdir(parents=True)
        for n, (key, ename, eicon, pages) in enumerate(entries):
            (d / f"{key}.json").write_text(json.dumps({"name": ename, "icon": eicon if ":" in eicon else f"{NS}:{eicon}",
                                                       "category": f"{NS}:{cat}", "sortnum": n, "pages": pages},
                                                      indent=1, ensure_ascii=False) + "\n")
            n_entries += 1
    write_lang()
    print(len(CATEGORIES), "categories,", n_entries, "entries;", len(JEI), "JEI pages")


if __name__ == "__main__":
    main()
