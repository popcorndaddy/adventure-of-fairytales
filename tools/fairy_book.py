"""Adventure Book for Adventures of Fairytale. Patchouli book id: patchouli:adventure_book"""
import json, os, re, sys, shutil

ROOT = os.path.join(sys.argv[1], 'patchouli_books', 'adventure_book')
shutil.rmtree(ROOT, ignore_errors=True)
os.makedirs(ROOT + '/en_us/categories'); os.makedirs(ROOT + '/en_us/entries')

json.dump({
    "name": "Adventure Book",
    "landing_text": "How the pack and its mods work, chapter by chapter in the same order as the questbook.$(br2)$(l)Purple words$() lead somewhere. Hover an item for $(l)R$() and $(l)U$(). Many entries end with a button that opens that mod's own guide.",
    "version": 2, "creative_tab": "minecraft:tools_and_utilities", "use_resource_pack": True,
    "show_progress": False, "use_blocky_font": True,
    "book_texture": "kubejs:textures/gui/adventure_book.png",
    "crafting_texture": "kubejs:textures/gui/adventure_crafting.png",
    "model": "aof_buddies:adventure_book", "subtitle": "Adventures of Fairytale",
    "text_color": "2A1A10", "header_color": "4A2418", "nameplate_color": "E8C77A",
    "link_color": "7A2FA8", "link_hover_color": "C062F0",
    "progress_bar_color": "C9A35A", "progress_bar_background": "4A2A40"
}, open(ROOT + '/book.json', 'w'), indent=2)

CATS = [   # five chapters in the questbook's order (owner, 27 Dec): what the pack is, then the four questbook chapters
    ('pack', 'The Pack', 'What makes this pack different: your path, a harder world, seasons, and our own helpers.', 'sereneseasons:calendar'),
    ('first_days', 'First Days', 'Food, storage, travel, Tinkers, Create, Storage and Industry, weapons and bees.', 'minecraft:iron_pickaxe'),
    ('nether', 'Into the Nether', 'Magic, brass and steam, enchanting, trinkets and the Mystic Harvest.', 'minecraft:netherrack'),
    ('legends', 'Legends of the Deep', 'Other realms, the deep caves, dragons and the great bosses.', 'iceandfire:dragonbone'),
    ('end', 'The End and Beyond', 'The twelve eyes, the bosses who carry them, the Gatekeeper and the End.', 'minecraft:ender_eye'),
]
# Entries keep their folders (so links stay put) but show in the chapter where a player meets them, in this order.
ORDER = {
    'pack': ['world/about', 'world/classes', 'world/difficulty', 'world/seasons', 'world/food_health', 'world/skills', 'world/death',
             'world/backport', 'travel/chunks', 'villages/bramble', 'creatures/leafy', 'industry/crates', 'industry/stamp',
             'villages/bounties', 'villages/knights', 'villages/traders', 'villages/loot', 'villages/structures'],
    'first_days': ['food/delight', 'food/addons', 'travel/backpacks', 'travel/storage', 'industry/workshop', 'crafting/smeltery',
                   'crafting/tools', 'crafting/create', 'gear/weapons', 'gear/armor', 'gear/quality', 'bees/productive', 'bees/bumblezone',
                   'travel/waystones', 'travel/paragliders', 'travel/ships', 'food/fishing', 'food/tide', 'villages/archaeology',
                   'creatures/mobs', 'creatures/cavedweller'],
    'nether': ['crafting/create2', 'magic/irons', 'magic/irons2', 'magic/irons3', 'magic/catacombs', 'magic/ars', 'magic/ars2',
               'magic/hexerei', 'magic/forbidden', 'magic/forbidden2', 'gear/apotheosis', 'trinkets/curios', 'trinkets/artifacts',
               'trinkets/relics', 'magic/mystical', 'magic/mystical2', 'bees/mystical', 'bees/crossing', 'bees/cultivars',
               'gear/stormforged', 'bosses/sentinel'],
    'legends': ['creatures/bookofcreatures', 'realms/twilight', 'realms/aether', 'realms/aether2', 'realms/otherside', 'realms/alexscaves',
                'dragons/dragons', 'dragons/drops', 'dragons/forge', 'dragons/eggs', 'dragons/dune', 'dragons/astral', 'dragons/thorn',
                'dragons/umbral', 'dragons/bod', 'dragons/bodroosts', 'dragons/bodtaming', 'dragons/bodfood', 'dragons/bodriding',
                'bosses/cataclysm', 'bosses/mowzie', 'bosses/bomd', 'bosses/bossesrise', 'bosses/aquamirae', 'creatures/chaos',
                'bosses/chaosbosses', 'gear/souls', 'bosses/knightquest', 'bosses/gateknight', 'bosses/others'],
    'end': ['end/eyes', 'end/eyes2', 'end/promax'] + [f'bosses/story_p{n:02d}' for n in range(1, 18)]
           + ['bosses/gatekeeper', 'end/dragon', 'end/crown'],
}
HOME = {key: (cat, n) for cat, keys in ORDER.items() for n, key in enumerate(keys)}
FOLDER_HOME = {'world': 'pack', 'villages': 'pack', 'travel': 'first_days', 'food': 'first_days', 'crafting': 'first_days',
               'industry': 'first_days', 'bees': 'first_days', 'gear': 'first_days', 'trinkets': 'nether', 'magic': 'nether',
               'creatures': 'legends', 'realms': 'legends', 'dragons': 'legends', 'bosses': 'legends', 'end': 'end'}
for i, (cid, name, desc, icon) in enumerate(CATS):
    json.dump({"name": name, "description": desc, "icon": icon, "sortnum": i},
              open(f'{ROOT}/en_us/categories/{cid}.json', 'w'), indent=2)

def strip(t): return re.sub(r'\$\([^)]*\)', '', t)
import sys as _s0, os as _o0
_s0.path.insert(0, _o0.path.dirname(_o0.path.abspath(__file__)))
import mcfont
def est_lines(t): return mcfont.lines(t)
def text_pages(text, first=12, rest=15):
    # chunks are (text, joiner): joiner is how the chunk attaches to the one before it
    #   '$(br2)' new paragraph, '$(br)' new line in the same paragraph, ' ' the rest of a long sentence run
    chunks = []
    for para in [p.strip() for p in text.strip().split('\n\n') if p.strip()]:
        for j, b in enumerate(para.split('\n')):
            b = b.strip()
            chunks.append((b, '$(br2)' if j == 0 else ('' if b.startswith('$(li)') else '$(br)')))
    # a paragraph too long for any page is broken up between sentences
    fixed = []
    for t, join in chunks:
        if est_lines(t) <= first - 1:
            fixed.append((t, join)); continue
        sents = re.split(r'(?<=[.!?])\s+(?=[A-Z$])', t)
        part = ''
        for k, sn in enumerate(sents):
            nxt = sn if not part else part + ' ' + sn
            if part and est_lines(nxt) > first - 2:
                fixed.append((part, join)); join = ' '; part = sn
            else: part = nxt
        if part: fixed.append((part, join))
    chunks = fixed
    pages, cur, cap = [], '', first
    for t, join in chunks:
        add = t if not cur else cur + join + t
        if est_lines(add) > cap and cur:
            pages.append(cur); cur = t; cap = rest
        else: cur = add
    if cur: pages.append(cur)
    return [{"type": "patchouli:text", "text": p} for p in pages]


ENTRIES = []

def entry(cat, eid, name, icon, text, extra=(), maps=(), sort=0, lead=()):
    # lead: pages shown before the text (a creature at the top of its entry, like the Book of Creatures)
    # entries made in a loop (the Book of Dragons species) follow their group, in their own order
    home, sort = HOME.get(f'{cat}/{eid}') or (FOLDER_HOME[cat], 500 + sort)
    e = {"name": name, "icon": icon, "category": f"patchouli:{home}", "sortnum": sort, "read_by_default": True,
         "pages": list(lead) + text_pages(text) + list(extra)}
    if maps: e["extra_recipe_mappings"] = {m: 0 for m in maps}
    ENTRIES.append((cat, eid, e))
def creature(entity, name, text='', scale=None):
    p = {"type": "patchouli:entity", "entity": entity, "name": name, "text": text}
    if scale: p["scale"] = scale
    return p
def spot(item, text=''):
    return {"type": "patchouli:spotlight", "item": item, "text": text, "link_recipe": True}
def craft(r1, r2=None):
    p = {"type": "patchouli:crafting", "recipe": r1}
    if r2: p["recipe2"] = r2
    return p
# an essence with its Create mixer recipe drawn underneath (template en_us/templates/fairytale_mixer.json, written below)
def mixer(title, item, lower, crystal, count, heat, text):
    return {"type": "patchouli:fairytale_mixer", "title": title, "item": item, "lower": lower, "crystal": crystal,
            "out": f"{item}#{count}", "heat": {'heated': 'create:blaze_burner', 'superheated': 'create:blaze_cake'}.get(heat, 'minecraft:air'),
            "text": text}
# 116px page: title, the essence framed, then 4 essence round the crystal (a plus) -> mixer over basin (burner if heated) -> result
MIXER_TEMPLATE = {"components": (
    [{"type": "patchouli:header", "text": "#title", "x": -1, "y": -1},
     {"type": "patchouli:item", "item": "#item", "x": 50, "y": 14, "framed": True, "link_recipe": True}]
    + [{"type": "patchouli:item", "item": "#crystal" if (c, r) == (1, 1) else "#lower", "x": 8 + 18 * c, "y": 40 + 18 * r}
       for r in range(3) for c in range(3) if (c + r) % 2 == 1 or (c, r) == (1, 1)]
    + [{"type": "patchouli:item", "item": "create:mechanical_mixer", "x": 70, "y": 49},
       {"type": "patchouli:item", "item": "create:basin", "x": 70, "y": 67},
       {"type": "patchouli:item", "item": "#heat", "x": 70, "y": 85},
       {"type": "patchouli:item", "item": "#out", "x": 96, "y": 58},
       {"type": "patchouli:text", "text": "#text", "x": 0, "y": 104, "max_width": 116}])}

# ================================================================ WORLD
entry('world', 'about', 'Using This Book', 'minecraft:book', """
How the mods in this pack work, what changed from vanilla, and the route to the End. JEI fills in the rest.

$(li)Hover anything pictured and press $(l)R$() for its recipe, $(l)U$() for its uses.
$(li)Lost the book? A book and a compass will bind another.
""", [craft('kubejs:adventure_book')], sort=-1)
entry('world', 'difficulty', 'A Harder World', 'minecraft:netherite_sword', """
The world grows harder in three stages. $(l)Expert$() begins the first time anyone enters another dimension, including the first trip to the Nether. $(l)Master$() begins when the Ender Dragon falls.

Some mobs now travel in packs behind a leader. Kill enough undead and an $(l)Undead Army$() attacks you, including Born in Chaos mobs.

Weapons and armor are a little stronger than in vanilla to match.
""", sort=0)
entry('world', 'seasons', 'Seasons', 'sereneseasons:calendar', """
There are four seasons, and each crop grows in certain ones. Out of season it barely grows. A seed's tooltip lists its seasons.

Deep underground, below y 48, the seasons don't reach your crops.

In winter it snows in biomes that normally don't. A $(item)Calendar$() shows how long until the next season.
""", [spot('sereneseasons:calendar', 'Shows the season and how far into it you are.')], maps=['sereneseasons:calendar'], sort=1)
entry('world', 'food_health', 'A Varied Diet', 'farmersdelight:beef_stew', """
Eating the same food over and over restores less hunger each time, down to almost nothing.

Rotate a few foods to avoid this. A food's tooltip shows how much it has worn off. The $(item)Food History Book$() lists what you've eaten, and a $(item)Wicker Basket$() feeds you from whatever you've packed.

Golden apples, kelp, honey and chorus fruit are never affected.
""", [spot('solclassic:wicker_basket', 'Holds 9 stacks of food. Right-click to eat the best one; sneak + right-click to open.'), spot('solclassic:food_history_book', 'Shows every food you have eaten.')], sort=2)
entry('world', 'skills', 'Skill Trees', 'irons_spellbooks:arcane_essence', """
Casting spells earns experience in four magic skill trees. Open them with the skills key and spend points to strengthen your magic.

Resetting a tree is free.
""", sort=3)
entry('world', 'classes', 'Your Path', 'aof_buddies:effigy_of_fate', """
Soon after you first join, you choose a path. Each one makes you better at some things and worse at others. None of them gives starting gear.

$(li)$(l)Human$(): no bonuses, no drawbacks.
$(li)$(l)Knight$(): stronger, faster swords; slower with axes and heavy weapons, weaker with bows.
$(li)$(l)Ranger$(): stronger bows, a quicker draw, quicker feet; weaker up close, less armor.
$(li)$(l)Mage$(): more mana in both schools, stronger spells; fewer hearts, weaker up close.
$(li)$(l)Farmer$(): bigger harvests, Mystical Agriculture included; quicker-growing animals; deals less damage.
$(li)$(l)Miner$(): faster mining, extra ore, sight in the deep dark; slower attacks.
$(li)$(l)Rogue$(): stronger critical hits and strikes from behind, quicker feet; fewer hearts.

Every path has two abilities. Press $(l)Y$() for its signature ability. Sneak and press $(l)Y$() for its second ability, which unlocks at Rank II.

Paths grow from $(l)Rank I$() to $(l)Rank V$() as you do their work: Knights with melee kills, Rangers with bow kills, Mages with spells, Farmers with harvests and breeding, Miners with ore, Rogues with hits from behind, and Humans with a little of everything. Bosses count for a lot on any path.

$(li)$(l)Rank II$(): the second ability.
$(li)$(l)Rank III$(): a stronger signature ability.
$(li)$(l)Rank IV$(): the path's mastery.
$(li)$(l)Rank V$(): both abilities at their best.

Each path keeps its own rank, so changing paths and coming back loses nothing. Press $(l)Alt+V$(), or use the tab on the side of your inventory, to see your rank and what each one unlocks.

Your path shows as a small badge by your name. Type $(l)/class$() to look at the choices again. An $(item)Effigy of Fate$() lets you choose a different one.
""", [craft('aof_buddies:effigy_of_fate')], maps=['aof_buddies:effigy_of_fate'], sort=4)
entry('world', 'death', 'When You Die', 'minecraft:skeleton_skull', """
When you die, a $(l)corpse$() stays where you fell with everything you carried. Go back to it to collect your items.
""", sort=5)

# ================================================================ TRAVEL
entry('travel', 'waystones', 'Waystones', 'waystones:waystone', """
Activate a $(item)Waystone$() and you can return to it from any other. The farther you go, the more experience it costs.

A $(item)Warp Stone$() does the same from your pocket. $(item)Return Scrolls$() and $(item)Warp Scrolls$() teleport you once and are used up. $(item)Sharestones$() only link to others of their colour.
""", [craft('waystones:waystone', 'waystones:warp_stone'), craft('waystones:return_scroll', 'waystones:warp_scroll'),
       spot('waystones:sharestone', 'Sharestones only link to other sharestones of the same colour.')],
      maps=['waystones:waystone', 'waystones:warp_stone', 'waystones:return_scroll', 'waystones:warp_scroll', 'waystones:sharestone'], sort=0)
entry('travel', 'backpacks', 'Backpacks', 'sophisticatedbackpacks:backpack', """
Backpacks come in leather, iron, gold, diamond and netherite. Upgrading one keeps everything inside.

Wear it and press B, or sneak and set it down. Upgrades pick up, pull in, feed you, craft, and stack deeper.
""", [craft('sophisticatedbackpacks:backpack', 'sophisticatedbackpacks:iron_backpack'),
      craft('sophisticatedbackpacks:gold_backpack', 'sophisticatedbackpacks:diamond_backpack'),
      craft('sophisticatedbackpacks:upgrade_base', 'sophisticatedbackpacks:pickup_upgrade'),
      craft('sophisticatedbackpacks:magnet_upgrade', 'sophisticatedbackpacks:feeding_upgrade')],
      maps=['sophisticatedbackpacks:backpack', 'sophisticatedbackpacks:iron_backpack', 'sophisticatedbackpacks:pickup_upgrade',
            'sophisticatedbackpacks:magnet_upgrade', 'sophisticatedbackpacks:feeding_upgrade', 'sophisticatedbackpacks:crafting_upgrade'], sort=1)
entry('travel', 'storage', 'Storage', 'sophisticatedstorage:chest', """
$(li)$(l)Sophisticated Storage$(): chests and barrels you upgrade where they stand. A $(item)Storage Controller$() reaches every one connected to it.
$(li)$(l)Ender Storage$(): match the three colours and chests share one inventory, across any distance.
$(li)$(l)Lootr$(): every dungeon chest holds its own loot for each player.
""", [spot('sophisticatedstorage:chest'), spot('sophisticatedstorage:controller', 'Links nearby Sophisticated Storage chests and barrels into one inventory.')],
      maps=['sophisticatedstorage:chest', 'sophisticatedstorage:barrel', 'sophisticatedstorage:controller'], sort=2)
entry('travel', 'chunks', 'Claims and Mining', 'minecraft:filled_map', """
$(li)$(l)FTB Chunks$(): claim land on the map. Claimed chunks are yours, and can stay loaded while you're away.
$(li)$(l)FTB Ultimine$(): hold the key while mining to take a whole vein or tree at once. It costs extra hunger.
$(li)$(item)Elevators$(): stack two in a column. Jump to rise, sneak to drop.
""", [spot('elevatorid:elevator_white,elevatorid:elevator_orange,elevatorid:elevator_magenta,elevatorid:elevator_light_blue,elevatorid:elevator_yellow,elevatorid:elevator_lime,elevatorid:elevator_pink,elevatorid:elevator_gray,elevatorid:elevator_light_gray,elevatorid:elevator_cyan,elevatorid:elevator_purple,elevatorid:elevator_blue,elevatorid:elevator_brown,elevatorid:elevator_green,elevatorid:elevator_red,elevatorid:elevator_black')], sort=3)

# ================================================================ FOOD
entry('food', 'delight', "Farmer's Delight", 'farmersdelight:cooking_pot', """
Most of the cooking here starts with Farmer's Delight.

A knife and a $(item)Cutting Board$() prepare ingredients. The $(item)Cooking Pot$() sits over heat for soups and stews, and the $(item)Skillet$() works on a stove. $(item)Rich Soil$() grows crops faster.

Big meals leave you $(l)Comforted$() and $(l)Nourished$().
""", [craft('farmersdelight:flint_knife', 'farmersdelight:cutting_board'), craft('farmersdelight:cooking_pot', 'farmersdelight:stove'),
      craft('farmersdelight:skillet'), spot('farmersdelight:rich_soil', 'Crops on it grow faster.')],
      maps=['farmersdelight:cooking_pot', 'farmersdelight:cutting_board', 'farmersdelight:flint_knife', 'farmersdelight:skillet', 'farmersdelight:rich_soil'], sort=0)
entry('food', 'addons', 'Delight Add-ons', 'farmersdelight:ratatouille', """
Many mods add their own foods: $(l)Alex's Delight$(), $(l)Nether's Delight$() and its $(item)Blackstone Stove$(), $(l)Ender's Delight$(), $(l)Ocean's Delight$(), $(l)Ice and Fire Delight$(), $(l)Twilight's Flavors & Delight$(), and more.
""", [spot('nethersdelight:blackstone_stove', 'A stove for Nether cooking.')], sort=1)
entry('food', 'fishing', 'Aquaculture', 'minecraft:fishing_rod', """
Aquaculture fills the water with fish that keep to their own biomes.

Rods take a hook, bait, line and bobber, and the better metals last longer. A fillet knife turns a catch into something cookable. Neptune's Bounty is a rare treasure catch.

$(item)Tide$() works alongside it. Use whichever rod you like.
""", sort=2)

# ================================================================ CRAFTING
entry('crafting', 'smeltery', "Tinkers' Smeltery", 'tconstruct:grout', """
Tinkers' metal tools need a smeltery.

1. Smelt $(item)Grout$() into seared bricks.
2. A $(item)Seared Melter$() will get you started.
3. Cast a $(item)Smeltery Controller$() from molten copper over seared bricks, then wall it in with seared bricks, a drain and a lava tank.
4. Pour through a $(item)Faucet$() into a $(item)Casting Table$() or basin.

The $(item)Foundry$(), built from scorched bricks, does the same and gives back byproducts.
""", [spot('tconstruct:smeltery_controller'), craft('tconstruct:smeltery/seared/grout', 'tconstruct:smeltery/seared/melter'),
      craft('tconstruct:smeltery/seared/faucet', 'tconstruct:smeltery/seared/table'), spot('tconstruct:foundry_controller')],
      maps=['tconstruct:grout', 'tconstruct:seared_melter', 'tconstruct:seared_faucet'], sort=0)
entry('crafting', 'tools', "Tinkers' Tools", 'tconstruct:pickaxe', """
A Tinkers tool is the sum of its parts, and every material brings its own traits. Carve parts at a $(item)Part Builder$(), cast metal ones in the smeltery, assemble them at a $(item)Tinker Station$().

$(l)Modifiers$() add the rest. Tools level up as you use them and earn more slots.

$(item)Cobalt$() from the Nether opens the way to $(item)Manyullyn$() and $(item)Hepatizon$().
""", [craft('tconstruct:tables/pattern', 'tconstruct:tables/part_builder'), craft('tconstruct:tables/tinker_station'),
      spot('tconstruct:cobalt_ingot', 'Mined in the Nether.'), spot('tconstruct:manyullyn_ingot', 'Cobalt and ancient debris, alloyed in the smeltery.'),
      spot('tconstruct:hepatizon_ingot', 'Copper, cobalt and quartz, alloyed in the smeltery.')],
      maps=['tconstruct:pattern', 'tconstruct:part_builder', 'tconstruct:tinker_station', 'tconstruct:cobalt_ingot', 'tconstruct:manyullyn_ingot'], sort=1)
entry('crafting', 'create', 'Create', 'create:cogwheel', """
Everything in Create turns. A water wheel or windmill spins shafts and cogwheels, and machines draw on that motion. Ask too much of a source and the whole line stalls. Engineer's Goggles show the strain.

$(li)$(item)Mechanical Press$(): sheets, and compacting over a basin.
$(li)$(item)Mechanical Mixer$() over a $(item)Basin$(): mixing, some of it needing heat.
$(li)$(item)Millstone$(): crushed ore, which means more metal.
$(li)$(item)Encased Fan$(): smelts through lava, washes through water, smokes through fire.

Hold $(l)W$() over a Create item to watch it work.
""", [craft('create:crafting/materials/andesite_alloy', 'create:crafting/kinetics/water_wheel'),
      craft('create:crafting/kinetics/mechanical_press', 'create:crafting/kinetics/mechanical_mixer'),
      craft('create:crafting/kinetics/basin', 'create:crafting/kinetics/millstone'),
      craft('create:crafting/kinetics/encased_fan', 'create:crafting/kinetics/empty_blaze_burner')],
      maps=['create:andesite_alloy', 'create:mechanical_press', 'create:mechanical_mixer', 'create:basin', 'create:millstone', 'create:encased_fan'], sort=2)
entry('crafting', 'create2', 'Create: Brass', 'create:brass_ingot', """
Copper and zinc mixed over heat make $(item)brass$(), and brass makes the clever parts: the $(item)Deployer$(), the $(item)Mechanical Arm$(), belts and $(item)Depots$(), and sequenced assembly lines for precision work.

A Blaze Burner needs a blaze. Right-click one with an empty burner.
""", [spot('create:brass_ingot'), craft('create:crafting/kinetics/deployer', 'create:crafting/kinetics/mechanical_arm'),
      craft('create:crafting/kinetics/belt_connector', 'create:crafting/kinetics/depot')],
      maps=['create:brass_ingot', 'create:deployer', 'create:depot', 'create:blaze_burner'], sort=3)

# ================================================================ STORAGE AND INDUSTRY (AOF: Storage and Industry)
entry('industry', 'workshop', 'The Workshop', 'aof_industry:artificers_anvil', """
Storage and Industry is this pack's own workshop: machines that run on fire and heat, and later on magic. Most of it works by hand in the world, with no screens.

$(li)It starts at the $(l)Artificer's Anvil$(): lay an ingot on it and strike it with a hammer for plates and parts. Strike in time with the coals and it takes fewer hits.
$(li)The $(l)Hearth Smelter$() smelts faster than a furnace and burns $(l)Ember Charge$(), made from the dust of Emberstone ore.
$(li)The $(l)Mechanical Press$() presses metal you lay on it into plates, gears or wire. Turn it with a Hand Crank, a Water Wheel and Drive Belts, or an Ember Engine.

$(li)The $(l)Alloy Crucible$() melts metals together: Emberbrass first, then Steel.
$(li)An $(l)Ember Boiler$() and Brass Heat Pipes run several machines from one fire.
$(li)Crushers, Sifting Tables, conveyors, pipes and filters move and process your ore, and the $(l)Assembler$() crafts what you ask for from your storage.
$(li)Later: Resonance, the Rune Table and sigils, the Rune Core and the Arcane Quarry.

The $(l)Artificer's Journal$() covers every machine, step by step.
""", sort=0)
entry('industry', 'crates', "Leafy's Crate", 'aof_buddies:sorting_crate', """
A Sorting Crate is your Leafy Traveler's inbox. Put things in the top or sides and Leafy carries each one to the chest it belongs in. Anything Leafy can't place waits in the green bottom row.

He searches 32 blocks around his home, 10 up or down. Keep the crate somewhere handy instead? Right-click it with his staff and he'll remember it, and fetch from it as long as it's loaded.

It's only for Leafy. It doesn't link to other storage.
""", [craft('aof_buddies:sorting_crate')], sort=5)
entry('industry', 'stamp', 'Keeping Leafy Out', 'aof_buddies:stamp', """
Some chests are for a purpose, and you don't want Leafy tidying them. Stamp them.

Make $(l)ink$() from an ink sac, any dye and a glass bottle. Add a glow ink sac and the ink glows in the dark. Put the ink and a $(l)Stamp$() in a crafting grid to ink it.

Right-click any chest, barrel or other container and a small mark appears exactly where you clicked. Leafy won't take from it or put anything in it. One inking lasts 64 stamps, and the colours are yours to sort by.

Sneak-right-click wipes a mark off.
""", [craft('aof_buddies:stamp')], sort=7)

# ================================================================ BEES
entry('bees', 'productive', 'Productive Bees', 'minecraft:beehive', """
Different bees make combs of different things, from honey to diamonds.

Solitary bees live in nests out in the world. They won't live in a hive and make nothing themselves; they're for breeding. Set a nest in the right biome and feed it Honey Treats, and a new bee moves in.

Productive bees live in an Advanced Beehive, and a Centrifuge spins their combs apart. Most come from breeding, and the Big Book of Bees knows every pairing. If a bee won't settle, check its flowers and the weather.
""", sort=0)
entry('bees', 'bumblezone', 'The Bumblezone', 'minecraft:bee_nest', """
The Bumblezone is a dimension inside bee nests. Throw an ender pearl at a nest to enter it.

The bees there attack if you anger them. $(item)Honey Compasses$() lead to its structures, and the rarest ones lead to the $(l)Bee Queen$(), who trades if you bring what she wants.

Fall through the bottom of the dimension to return to the Overworld.
""", [spot('the_bumblezone:honey_compass')], sort=1)

entry('bees', 'mystical', 'Bees on the Crops', 'mysticalbees:bloom_pollen', """
Bees here don't stop at flowers. A bee out of its hive finds any Mystical Agriculture crop within 6 blocks, hovers over it a moment, and leaves it pollinated.

Harvest a pollinated crop fully grown and it gives a little more:
$(li)A plain bee on Inferium or Honeybloom may leave $(item)Bloom Pollen$(), the start of everything else.
$(li)A bee that shares the crop's resource, an Iron Bee on Iron, may add an extra essence.

Bees only visit crops at least half grown, and rest about half a minute between visits. Look at a crop with Jade to see who's been at it.
""", [spot('mysticalbees:bloom_pollen', 'Plain bees on Inferium leave it one harvest in four. Honeybloom does better.')],
      maps=['mysticalbees:bloom_pollen'], sort=2)
entry('bees', 'crossing', 'Garden Posts', 'mysticalbees:garden_post', """
A $(item)Garden Post$() holds one charm. The charm helps every crop within 3 blocks of the post, and never wears out.
$(li)A $(item)Honeycomb Wreath$() can push crops a growth stage further.
$(li)A $(item)Bloom Bundle$() makes Thriving last longer.
$(li)An essence charm can add an essence to each harvest.

Plant two different crops side by side and keep both Thriving. A bee that visits one and then the other can drop a new seed between them:
$(li)$(item)Honeybloom$(): Inferium and a flower crop.
$(li)$(item)Stormbloom$(): Air and Redstone.
$(li)$(item)Wardlace$(): Iron and Obsidian.
$(li)$(item)Crownflower$(): Stormbloom and Wardlace.

Thriving hybrids can drop their own pollen: $(item)Charged Pollen$() from Stormbloom, $(item)Warding Pollen$() from Wardlace and $(item)Sovereign Pollen$() from Crownflower. Hang that pollen on a post near the parent crops and crossing comes five times as often.
""", [craft('mysticalbees:garden_post'), craft('mysticalbees:honeycomb_wreath', 'mysticalbees:bloom_bundle'),
      spot('mysticalbees:charged_pollen,mysticalbees:warding_pollen,mysticalbees:sovereign_pollen', 'From Thriving Stormbloom, Wardlace and Crownflower.')],
      maps=['mysticalbees:garden_post', 'mysticalbees:honeycomb_wreath', 'mysticalbees:bloom_bundle', 'mysticalbees:charged_pollen', 'mysticalbees:warding_pollen', 'mysticalbees:sovereign_pollen'], sort=3)
entry('bees', 'cultivars', 'Cultivars', 'mysticalagriculture:stormbloom_seeds', """
Four new crops come from crossing in the field, each with a bee of its own:
$(li)$(item)Honeybloom$(): Inferium and a flower crop. Also made on the Infusion Altar.
$(li)$(item)Stormbloom$(): Air and Redstone.
$(li)$(item)Wardlace$(): Iron and Obsidian.
$(li)$(item)Crownflower$(): Stormbloom and Wardlace. Also made on the Infusion Altar.

Their bees are only ever bred. Each one wants its own flower, made from its crop's essence and a dandelion. Spin their combs for $(item)Nursery Wax$(), $(item)Storm Resin$(), $(item)Ward Resin$() and $(item)Royal Resin$().

Twenty-three more new bees fill the gaps, one for every Mystical Agriculture crop that had none.
""", [spot('mysticalagriculture:honeybloom_seeds,mysticalagriculture:stormbloom_seeds,mysticalagriculture:wardlace_seeds,mysticalagriculture:crownflower_seeds', 'Crossed in the field. See Garden Posts and Crossing.'),
      spot('mysticalbees:nursery_wax,mysticalbees:storm_resin,mysticalbees:ward_resin,mysticalbees:royal_resin', 'From cultivar combs, in a Centrifuge.')],
      maps=['mysticalagriculture:honeybloom_seeds', 'mysticalagriculture:stormbloom_seeds', 'mysticalagriculture:wardlace_seeds', 'mysticalagriculture:crownflower_seeds',
            'mysticalbees:nursery_wax', 'mysticalbees:storm_resin', 'mysticalbees:ward_resin', 'mysticalbees:royal_resin'], sort=4)

# ================================================================ VILLAGES
entry('villages', 'bounties', 'Bounties', 'minecraft:bell', """
Village $(item)Bounty Boards$() post jobs: things to fetch, things to kill, all on a timer. $(item)Decrees$() pinned to the board decide what kind.
""", [spot('bountiful:bountyboard'), spot('bountiful:decree')], sort=0)
entry('villages', 'traders', 'Traders', 'minecraft:emerald', """
Villages have guards now, and you can hand them better gear. Villagers have names. Chefs trade food.

Deep underground you may meet a $(l)Goblin Trader$(), who trades rare items.
""", sort=1)
entry('villages', 'loot', 'Dungeons and Loot', 'minecraft:chest', """
Dungeons, towers and ruins are scattered everywhere, and most of them are worth clearing. Each player gets their own loot from every chest.

Some chests are mimics.

Chests sometimes hold lore books, short pieces of the world's history written by the people who lived it.
""", sort=2)
entry('villages', 'bramble', "Bramble's Errands", 'aof_buddies:courier_horn', """
Bramble, the bunny courier, runs errands for you. Blow a $(item)Courier's Horn$() and he comes running.

$(li)Finished a villager's quest? He takes your report to them and comes back half a minute later with whatever they paid.
$(li)Kill a dragon or a boss near a village and, a minute later, he brings you a letter from its people, often with a map to something worth exploring.

He won't come into other worlds, or while you are in combat.
""", [craft('aof_buddies:courier_horn')], maps=['aof_buddies:courier_horn'], sort=3)
entry('villages', 'archaeology', 'Archaeology', 'minecraft:brush', """
Archaeology is expanded. Better brushes dig faster. You can find fossils and $(item)artifact shards$() worth identifying at an $(item)Archeology Table$().
""", [spot('betterarcheology:archeology_table'), spot('betterarcheology:artifact_shards')], sort=3)

# ================================================================ GEAR
entry('gear', 'apotheosis', 'Apotheosis', 'apotheosis:gem', """
Apotheosis changes gear, enchanting and mobs.

$(li)Gear drops with a rarity and $(l)affixes$().
$(li)$(l)Gems$() go into sockets. Cut them at a $(item)Gem Cutting Table$().
$(li)Salvage what you don't want and rework what you keep at the $(item)Augmenting Table$().
$(li)Bookshelves change the enchanting table's stats (Eterna, Quanta, Arcana).

Apotheosis bosses spawn wearing strong gear.
""", [spot('apotheosis:gem'), spot('apotheosis:gem_cutting_table'), spot('apotheosis:augmenting_table')],
      maps=['apotheosis:gem', 'apotheosis:gem_cutting_table', 'apotheosis:augmenting_table', 'apotheosis:library'], sort=0)
entry('gear', 'quality', 'Item Quality', 'minecraft:anvil', """
Gear often comes with a $(l)quality$() in its name. It changes stats: a Rusted blade is weaker and less durable than a Keen one. Legendary weapons and Masterful armor are the best qualities.

Don't like what you got? A $(l)Reforging Station$() will reroll it for the item's repair material, as many times as you can afford.
""", sort=1)
entry('gear', 'weapons', 'Weapon Mods', 'minecraft:iron_axe', """
$(li)$(l)Spartan Weaponry$(): every kind of blade, polearm and throwing weapon, in every metal, dragonbone and dragonsteel included.
$(li)$(l)Epic Knights$(): armor, shields and weapons.

Weapon types differ a lot in reach, speed and damage; check the tooltip.
""", sort=2)
entry('gear', 'armor', 'Armor Mods', 'minecraft:netherite_chestplate', """
$(li)$(l)Advanced Netherite$(): netherite can be pushed further with iron, gold, emerald and diamond, each step with its own perk.
$(li)$(l)Immersive Armors$(): sets with their own set effects.
$(li)$(l)Cosmetic Armor$(): wear one look over another's stats.

Most bosses also drop armor.
""", sort=3)
entry('gear', 'souls', 'Soulslike Weaponry', 'minecraft:netherite_sword', """
Mjolnir, the Leviathan Axe, the Moonlight Greatsword. Marium's Soulslike Weaponry makes weapons from its bosses' drops: the Draugr, the Accursed Lord, the Moonknight, the Chaos Monarch and others.

JEI will tell you which boss each weapon needs.
""", [spot('soulsweapons:leviathan_axe'), spot('soulsweapons:mjolnir')], sort=4)

entry('gear', 'stormforged', 'Stormforged', 'mysticalbees:stormforged_chestplate', """
The strongest gear in the pack, made with Mystical Bees materials: Stormforged armor, sword and longbow.

Each piece is an upgrade to Awakened Supremium, made at a Smithing Table with a $(item)Storm Core$() and its own $(item)Plating$(). Enchantments and augments carry over.

$(li)Wear the full set and any hostile mob that hurts you is struck by lightning, which jumps to others nearby.
$(li)The sword's hits chain lightning to nearby hostiles. So do $(item)Stormcharged Arrows$() fired from the longbow.
$(li)The lightning never touches players, pets or villagers.
""", [spot('mysticalbees:storm_core', 'Made on the Infusion Altar. One for each piece you upgrade.'),
      spot('mysticalbees:stormforged_helmet_plating,mysticalbees:stormforged_chestplate_plating,mysticalbees:stormforged_leggings_plating,mysticalbees:stormforged_boots_plating,mysticalbees:stormforged_sword_plating,mysticalbees:stormforged_bow_plating', 'Plates and Wardweave, shaped to each piece.'),
      craft('mysticalbees:stormcharged_arrow')],
      maps=['mysticalbees:storm_core', 'mysticalbees:stormforged_helmet', 'mysticalbees:stormforged_chestplate', 'mysticalbees:stormforged_leggings',
            'mysticalbees:stormforged_boots', 'mysticalbees:stormforged_sword', 'mysticalbees:stormforged_bow'], sort=5)

# ================================================================ TRINKETS
entry('trinkets', 'curios', 'Worn Items', 'minecraft:totem_of_undying', """
Rings, necklaces and belts go in your $(l)Curios$() slots, behind the button beside your character. End Remastered's eyes can be worn too.
""", sort=0)
entry('trinkets', 'artifacts', 'Artifacts', 'artifacts:cloud_in_a_bottle', """
Artifacts do one thing each, and do it well: double jumps, fire immunity, night vision, heavier fists.

They can't be crafted. Look in dungeon chests, underground camps, and the mouths of $(l)mimics$().
""", [spot('artifacts:cloud_in_a_bottle', 'Double jump.'), spot('artifacts:running_shoes', 'Faster running and step-up.'),
      spot('artifacts:flame_pendant', 'Sets attackers on fire.')],
      maps=['artifacts:cloud_in_a_bottle', 'artifacts:running_shoes', 'artifacts:flame_pendant', 'artifacts:power_glove'], sort=1)
entry('trinkets', 'relics', 'Relics', 'relics:magic_mirror', """
Relics turn up only in chests, and each has abilities of its own. They $(l)level$() as you use them. Hold Left Shift over one to open its screen and spend the points. Hold Left Alt to choose an active ability.
""", [spot('relics:magic_mirror'), spot('relics:enders_hand'), spot('relics:magma_walker')],
      maps=['relics:magic_mirror', 'relics:enders_hand', 'relics:magma_walker', 'relics:horse_flute'], sort=2)

# ================================================================ MAGIC
entry('magic', 'irons', "Iron's Spells", 'irons_spellbooks:arcane_essence', """
Spells draw on your $(l)mana$(). A $(item)Scroll$() holds a single spell: cast it once, or bind it into a spellbook at an $(item)Inscription Table$() and keep it.

Spells come in levels and rarities, across nine schools from fire to eldritch.

$(item)Mithril$() lies deep in the deepslate and needs a netherite pickaxe. Arcane Essence comes from magic mobs, old loot, and Ars Nouveau's Imbuement Chamber.
""", [craft('kubejs:ars_bond/inscription_table'), spot('irons_spellbooks:mithril_ore', 'Below y -38. Needs a netherite pickaxe. Blast the raw mithril into scrap; four scraps make an ingot.')],
      maps=['irons_spellbooks:arcane_essence', 'irons_spellbooks:inscription_table', 'irons_spellbooks:mithril_ore', 'irons_spellbooks:mithril_ingot', 'irons_spellbooks:arcane_ingot'], sort=0)
entry('magic', 'irons2', 'Spellcrafting', 'irons_spellbooks:scroll_forge', """
$(li)$(item)Scroll Forge$(): ink, paper and a focus make new scrolls. Better ink, rarer spells. Its heart is a Source Gem Block.
$(li)$(item)Alchemist Cauldron$(): boils scrolls back down to ink, and brews.
$(li)$(item)Arcane Anvil$(): merges scrolls, imbues weapons, and sets an $(item)Upgrade Orb$() into armor.
""", [craft('kubejs:ars_bond/scroll_forge', 'irons_spellbooks:alchemist_cauldron'), craft('irons_spellbooks:arcane_anvil', 'irons_spellbooks:upgrade_orb')],
      maps=['irons_spellbooks:scroll_forge', 'irons_spellbooks:alchemist_cauldron', 'irons_spellbooks:arcane_anvil', 'irons_spellbooks:upgrade_orb', 'irons_spellbooks:common_ink'], sort=1)
entry('magic', 'irons3', 'Magic Add-ons', 'irons_spellbooks:blank_rune', """
Add-ons expand Iron's Spells: $(l)T.O Magic 'n Extras$(), dragon spells from $(l)Ice and Fire: Spellbooks$(), boss magic from $(l)Cataclysm: Spellbooks$(), and skill trees that grow as you cast.

Scrolls are most common in wizard towers and the Catacombs.
""", sort=2)
entry('magic', 'ars', 'Ars Nouveau', 'ars_nouveau:novice_spell_book', """
Ars Nouveau lets you write your own spells from $(l)glyphs$(): a form, then effects, then augments.

$(li)The $(item)Worn Notebook$() is where it starts. You'll find its recipe at the end of this entry.
$(li)$(l)Source$() is its power. Sourcelinks gather it and a $(item)Source Jar$() holds it.
$(li)An $(item)Imbuement Chamber$() steeps items in Source.
$(li)Spells are written in a $(item)Novice Spell Book$(). New glyphs are crafted at a Scribe's Table.

Archwood grows in archwood forests.
""", [craft('ars_nouveau:imbuement_chamber'),
      spot('ars_nouveau:source_jar', 'Stores Source for nearby machines.'), craft('ars_nouveau:novice_spell_book')],
      maps=['ars_nouveau:worn_notebook', 'ars_nouveau:imbuement_chamber', 'ars_nouveau:source_jar', 'ars_nouveau:novice_spell_book',
            'ars_nouveau:source_gem', 'ars_nouveau:scribes_table', 'ars_nouveau:archwood_planks'], sort=4)
entry('magic', 'ars2', 'Two Schools', 'irons_spellbooks:arcane_essence', """
The two schools of magic lean on each other. A mage who ignores one will stall in the other.

$(li)Iron's $(item)Inscription Table$() is bound with a Worn Notebook, and its $(item)Scroll Forge$() is built around Source.
$(li)Amethyst steeped in Source, with lapis on a pedestal beside it, becomes $(item)Arcane Essence$().
$(li)Ars essences can etch Iron's runes.
$(li)Ars's greater spell books ask for Iron's essence and ingots.
""", [spot('irons_spellbooks:arcane_essence'), craft('kubejs:ars_bond/fire_rune', 'kubejs:ars_bond/ice_rune'), craft('ars_nouveau:apprentice_spell_book_upgrade', 'ars_nouveau:archmage_spell_book_upgrade')],
      maps=['ars_nouveau:fire_essence', 'ars_nouveau:apprentice_spell_book', 'ars_nouveau:archmage_spell_book'], sort=5)
entry('magic', 'catacombs', 'The Catacombs', 'irons_spellbooks:wayward_compass', """
The Catacombs are a large underground structure. The $(l)Dead King$(), a boss, sits at the center.

A $(item)Wayward Compass$() points the way. His death leaves a Bone Key for the vaults below.
""", [craft('irons_spellbooks:wayward_compass')], maps=['irons_spellbooks:wayward_compass'], sort=3)
entry('magic', 'forbidden', 'Forbidden Rituals', 'forbidden_arcanus:arcane_crystal', """
Forbidden & Arcanus is ritual magic, centred on the $(item)Hephaestus Forge$(). Pedestals hold the offering, and the forge burns four essences: $(l)aureal$(), $(l)souls$(), $(l)blood$() and $(l)experience$().

Strike it with a $(item)Blacksmith Gavel$() to begin. The forge grows stronger as you upgrade it.
""", [spot('forbidden_arcanus:hephaestus_forge'), {**spot('forbidden_arcanus:wooden_blacksmith_gavel,forbidden_arcanus:stone_blacksmith_gavel,forbidden_arcanus:golden_blacksmith_gavel,forbidden_arcanus:iron_blacksmith_gavel,forbidden_arcanus:diamond_blacksmith_gavel,forbidden_arcanus:netherite_blacksmith_gavel,forbidden_arcanus:reinforced_deorum_blacksmith_gavel'), 'title': 'Blacksmith Gavel'}, spot('forbidden_arcanus:arcane_crystal'), spot('forbidden_arcanus:deorum_ingot', 'A golden metal used in a lot of the mod.')],
      maps=['forbidden_arcanus:arcane_crystal', 'forbidden_arcanus:deorum_ingot', 'forbidden_arcanus:hephaestus_forge'], sort=4)
entry('magic', 'forbidden2', 'Forbidden Tools', 'forbidden_arcanus:dark_rune', """
$(li)$(item)Arcane Crystal Obelisk$(): gathers aureal for a nearby forge on its own.
$(li)$(item)Quantum Catcher$(): carries a living mob in your pocket.
$(li)$(item)Deorum$() and $(item)Edelwood$(): the mod's finest materials.

Every ritual is listed in JEI.
""", [spot('forbidden_arcanus:arcane_crystal_obelisk'), spot('forbidden_arcanus:quantum_catcher'), spot('forbidden_arcanus:edelwood_log')], sort=5)

# ================================================================ CREATURES
entry('creatures', 'bookofcreatures', 'Book of Creatures', 'aof_buddies:book_of_creatures', """
The $(l)Book of Creatures$() keeps a page for every mob you meet. Craft it from a book, green dye and a gold nugget.

Each page fills in as you get to know the creature:
$(li)$(l)Glimpsed$(): you've seen one.
$(li)$(l)Studied$(): you've watched one for 20 seconds in all, within 16 blocks. It doesn't have to be at once.
$(li)$(l)Befriended$(): you've tamed one.
""", [spot('aof_buddies:book_of_creatures')], maps=['aof_buddies:book_of_creatures'], sort=-1)
entry('creatures', 'mobs', 'Wildlife', 'alexsmobs:animal_dictionary', """
The pack adds dozens of animals from $(l)Alex's Mobs$(), with more from $(l)Naturalist$(), $(l)Critters and Companions$() and others, spread across a great many new biomes. Some can be tamed or caught; others are hostile.
""", [spot('alexsmobs:animal_dictionary', 'Read it to learn about every Alex\'s Mobs creature.')], maps=['alexsmobs:animal_dictionary'], sort=0)
entry('creatures', 'chaos', 'Born in Chaos', 'born_in_chaos_v1:dark_metal_ingot', """
Born in Chaos adds tougher night mobs. What they drop makes $(item)Dark Metal$(), charms and elixirs.

$(l)Seeds of Chaos$() brew into the base for its elixirs.
""", [spot('born_in_chaos_v1:dark_metal_ingot')], sort=1)

# ================================================================ REALMS
entry('realms', 'twilight', 'The Twilight Forest', 'twilightforest:magic_map', """
Dig a small pool, ring it with flowers, and throw in a diamond.

The Twilight Forest must be done in order. Each area is locked by a debuff until you defeat the boss before it: the Naga and the Lich, the Minoshroom and the Hydra, the Knight Phantoms and the Ur-Ghast, the Alpha Yeti and the Snow Queen.

A $(item)Magic Map$() shows the way.
""", [spot('twilightforest:magic_map'), spot('twilightforest:fiery_ingot', 'Fiery blood from the Hydra plus iron.'),
      spot('twilightforest:knightmetal_ingot', 'From the Knight Phantoms\' stronghold.')],
      maps=['twilightforest:magic_map', 'twilightforest:fiery_ingot', 'twilightforest:knightmetal_ingot'], sort=0)
entry('realms', 'otherside', 'The Otherside', 'deeperdarker:heart_of_the_deep', """
Below the Deep Dark lies the $(l)Otherside$(). Ancient Cities hold its portal frame. The Warden carries the $(item)Heart of the Deep$() that lights it.

$(l)Warden$() and $(l)Resonarium$() gear come from there, and Warden armor can be smithed into Cataclysm's Ignitium or Cursium later.
""", [spot('deeperdarker:heart_of_the_deep', 'Dropped by the Warden. It lights the Otherside portal.'), spot('deeperdarker:soul_crystal')],
      maps=['deeperdarker:heart_of_the_deep', 'deeperdarker:soul_crystal'], sort=1)
entry('realms', 'alexscaves', "Alex's Caves", 'alexscaves:azure_neodymium_ingot', """
Six strange biomes hide deep underground: magnetic caves, primordial caves full of dinosaurs, toxic caves, a flooded abyss, the Candy Cavity, and the Forlorn Hollows.

Underground cabins hold $(item)Cave Tablets$() and a $(item)Spelunkery Table$() to translate them.
""", [spot('alexscaves:cave_tablet'), spot('alexscaves:spelunkery_table'), spot('alexscaves:azure_neodymium_ingot')], sort=2)

# ================================================================ DRAGONS
entry('dragons', 'dragons', 'Dragons', 'iceandfire:dragonscales_blue', """
Fire dragons nest where it's warm, ice dragons where it's cold, lightning dragons in jungles and badlands. Young ones keep roosts on the surface. Older dragons sleep in caves with bigger hoards.

These dragons can't be tamed from the wild. The $(item)Bestiary$() fills in the rest.
""", [spot('iceandfire:bestiary')], maps=['iceandfire:bestiary', 'iceandfire:dragonscales_blue'], sort=0)
entry('dragons', 'drops', 'What Dragons Drop', 'iceandfire:dragonbone', """
A dragon leaves scales, flesh, bones, a skull and its heart. Bottle its blood before you carve it, but take too much and the scales and heart are lost.

Scale armor resists that dragon's element. Bones dipped in blood make elemental weapons.
""", [craft('iceandfire:dragonbone_sword')], maps=['iceandfire:dragonbone'], sort=1)
entry('dragons', 'forge', 'The Dragonforge', 'iceandfire:dragonsteel_fire_ingot', """
$(item)Dragonsteel$() can only be forged with a dragon's own breath.

Build a $(item)Dragonforge$() from $(item)Dragonforge Bricks$() around a $(item)Core$() made with a dragon heart, add an $(item)Aperture$(), and feed it an iron ingot and that dragon's blood. Then a dragon of that element, stage 3 or older, has to breathe into it.
""", [spot('iceandfire:dragonsteel_fire_ingot', 'Made in a fire Dragonforge. Ice and lightning forges make their own kinds.'),
       craft('iceandfire:dragonforge_fire_brick', 'iceandfire:dragonforge_fire_core_disabled'), {**craft('iceandfire:dragonforge_fire_input'), 'title': 'Dragonforge Aperture'}],
      maps=['iceandfire:dragonsteel_fire_ingot', 'iceandfire:dragonsteel_ice_ingot', 'iceandfire:dragonforge_fire_brick'], sort=2)
entry('dragons', 'eggs', 'Raising a Dragon', 'iceandfire:dragonegg_red', """
Grown females, stage 4 or 5, carry eggs. Bottle their blood and the eggs are lost. Fire eggs hatch in fire, ice eggs in water, lightning eggs in the rain.

The hatchling is yours alone. Feed it, raise it, saddle it when it's big enough, and keep a $(item)Dragon Horn$() for when you need to carry it.
""", [craft('iceandfire:dragon_horn'), spot('iceandfire:dragon_meal', 'Makes young dragons grow.')],
      maps=['iceandfire:dragon_horn', 'iceandfire:dragon_meal', 'iceandfire:dragonegg_red'], sort=3)
entry('dragons', 'dune', 'The Dune Dragon', 'iceandfire:dragonscales_saffron', """
A desert dragon, built like a fire dragon, that breathes scouring sand instead of flame. Its breath throws sand in your eyes, slows you and wears down armor, and it packs loose sand into sandstone. It roosts in deserts and badlands.

Everything else works like Ice and Fire's own dragons: scales in four colors (Sandstone, Red Sand, Saffron and Ashen), blood, a heart, a skull, its own $(item)Dragonforge$() and Dune Dragonsteel. Weapons made from it blind and slow what they hit.

Its eggs don't need fire. Set one on sand under open sky and the daytime sun starts it warming; once it starts, it keeps going until it hatches. Breed grown Dune dragons with Dune Stew.
""", [spot('iceandfire:dragonegg_saffron', 'Hatches on sand, in the open desert sun.'), spot('iceandfire:dragonsteel_dune_ingot', 'Made in a Dune Dragonforge with Dune dragon blood.'),
       craft('iceandfire:dune_stew')],
      maps=['iceandfire:dragonegg_sandstone', 'iceandfire:dragonegg_red_sand', 'iceandfire:dragonegg_saffron', 'iceandfire:dragonegg_ashen',
            'iceandfire:dragonsteel_dune_ingot', 'iceandfire:dune_stew', 'iceandfire:dragonforge_dune_brick'], sort=4)
entry('dragons', 'astral', 'The Astral Dragon', 'iceandfire:dragonscales_nebula', """
The rarest of the dragons, built like a lightning dragon. It roosts on the highest peaks, sleeps through the day and flies at night. Its violet starfire drags what it hits towards the blast and leaves it glowing, and its charged blasts bring down falling stars. It leaves blocks alone.

Its scales come in Midnight, Dusk, Nebula and Moonlit, with its own blood, heart, skull, Dragonforge and Astral Dragonsteel. Astral weapons drag targets in, and its bone sword hits harder at night.

Its eggs warm under the open night sky. Breed grown Astral dragons with Astral Stew.
""", [spot('iceandfire:dragonegg_nebula', 'Hatches under the open night sky.'), spot('iceandfire:dragonsteel_astral_ingot', 'Made in an Astral Dragonforge with Astral dragon blood.'), craft('iceandfire:astral_stew')],
      maps=['iceandfire:dragonegg_midnight', 'iceandfire:dragonegg_dusk', 'iceandfire:dragonegg_nebula', 'iceandfire:dragonegg_moonlit',
            'iceandfire:dragonsteel_astral_ingot', 'iceandfire:astral_stew', 'iceandfire:dragonforge_astral_brick'], sort=5)
entry('dragons', 'thorn', 'The Thorn Dragon', 'iceandfire:dragonscales_moss', """
A forest dragon, built like an ice dragon, that roosts in jungles and dark forests. Its breath is a cloud of thorns and spores that roots you in place and poisons you, and wherever it passes, plants grow, soil greens and stone gathers moss.

Its scales come in Moss, Fern, Bark and Lichen, with its own blood, heart, skull, Dragonforge and Thorn Dragonsteel. Thorn weapons root and poison what they hit.

Its eggs need shade: set one on soil with leaves above it. Breed grown Thorn dragons with Thorn Stew.
""", [spot('iceandfire:dragonegg_moss', 'Hatches on soil, under leaves.'), spot('iceandfire:dragonsteel_thorn_ingot', 'Made in a Thorn Dragonforge with Thorn dragon blood.'), craft('iceandfire:thorn_stew')],
      maps=['iceandfire:dragonegg_moss', 'iceandfire:dragonegg_fern', 'iceandfire:dragonegg_bark', 'iceandfire:dragonegg_lichen',
            'iceandfire:dragonsteel_thorn_ingot', 'iceandfire:thorn_stew', 'iceandfire:dragonforge_thorn_brick'], sort=6)
entry('dragons', 'umbral', 'The Umbral Dragon', 'iceandfire:dragonscales_void', """
A dragon of the deep dark, built like an ice dragon. It sleeps in caves far underground and only comes up at night. Its shadow mist darkens your sight and withers you, and it puts out torches, lanterns, candles and campfires.

Its scales come in Void, Slate, Abyss and Gloam, with its own blood, heart, skull, Dragonforge and Umbral Dragonsteel. Umbral weapons darken and drain what they hit, and its bone sword withers.

Its eggs warm only in complete darkness. Breed grown Umbral dragons with Umbral Stew.
""", [spot('iceandfire:dragonegg_void', 'Hatches in complete darkness.'), spot('iceandfire:dragonsteel_umbral_ingot', 'Made in an Umbral Dragonforge with Umbral dragon blood.'), craft('iceandfire:umbral_stew')],
      maps=['iceandfire:dragonegg_void', 'iceandfire:dragonegg_slate', 'iceandfire:dragonegg_abyss', 'iceandfire:dragonegg_gloam',
            'iceandfire:dragonsteel_umbral_ingot', 'iceandfire:umbral_stew', 'iceandfire:dragonforge_umbral_brick'], sort=7)
# ---- Book of Dragons (MrMagister, 1.4.2). Facts from the mod's guide wiki (minecraft-guides.com), Dec 13 2026.
#      Only item ids that source states are used: book_of_dragons, viking_anvil, cliff_roost_map, rattlestaff.
entry('dragons', 'bod', 'Tamable Dragons', 'bookofdragons:book_of_dragons', """
The pack has two kinds of dragon. Ice and Fire's are wild monsters. The Book of Dragons ones are animals you can befriend and ride: the Night Fury, Deadly Nadder, Gronckle, Monstrous Nightmare, Hideous Zippleback, Whispering Death, Skrill, Speed Stinger, Terrible Terror and Hobgobbler.

They aren't hostile, but they don't like being rushed.

Smelt your first iron ingot and a $(l)Hooligan Drifter$() turns up nearby. He sells the $(l)Book of Dragons$() for one iron ingot. It records every dragon you meet, what it eats and how much it trusts you.

After that a Drifter visits every few days and stays for two days. He also sells roost maps, a saddle, leads and raw meat.

For a trader who stays put, place a $(l)Viking Anvil$() next to a villager with no job. He becomes a Hooligan and sells the same things as he levels up.
""", [spot('bookofdragons:book_of_dragons', 'Bought from a Hooligan for one iron ingot.'),
       spot('bookofdragons:viking_anvil', 'A block of iron, an iron ingot and three logs.')],
      maps=['bookofdragons:book_of_dragons', 'bookofdragons:viking_anvil'], sort=4)
entry('dragons', 'bodroosts', 'Finding Dragons', 'bookofdragons:cliff_roost_map', """
Most dragons gather near roosts, and each kind of roost sits in its own biomes.

$(li)$(l)Cave$(): windswept hills and stony peaks. Gronckle, Whispering Death.
$(li)$(l)Glade$(): old growth forests and jungles. Deadly Nadder.
$(li)$(l)Wetland$(): swamps and mushroom fields. Hideous Zippleback.
$(li)$(l)Barrens$(): deserts, badlands and savannas. Monstrous Nightmare.
$(li)$(l)Cliff$(): snowy and jagged peaks. Skrill, Night Fury.

The Terrible Terror, Speed Stinger and Hobgobbler don't use roosts. They roam.

A $(l)roost map$() marks the nearest roost of its kind with a red X. Hooligans sell them for emeralds plus stone, iron, ender pearls, blaze powder or diamonds, depending on the roost.

A wild dragon that holds a roost never despawns.
""", [spot('bookofdragons:cliff_roost_map', 'Leads to the nearest Cliff roost.')],
      maps=['bookofdragons:cliff_roost_map'], sort=5)
entry('dragons', 'bodtaming', 'Taming a Dragon', 'minecraft:salmon', """
Put away swords, axes and tridents, and crouch as you get close. Running at a dragon scares it off.

Look at it for a couple of seconds and it shows what it wants: a meal, petting, a game of tag, live prey, treasure for its nest, a sparring match, or for you to defend it. Doing what it asks counts the most. Asking twice for the same thing counts for less.

Trust grows in three stages: wild, accepted, then familiar. Once it's familiar it turns its back to you.

Climb on with an empty hand, no saddle needed, and hold on while it bucks. Keep the marker near the middle with your movement keys. It usually takes one to three rounds.

The Terrible Terror, Speed Stinger and Hobgobbler can't be ridden. They're tamed as soon as they're familiar.

Any raw or cooked meat or fish counts as a meal. Food thrown on the ground counts for half.
""", sort=6)
entry('dragons', 'bodfood', 'Food and Treasure', 'minecraft:tropical_fish', """
Each dragon's favorite food, then the treat it values twice as much:

$(li)$(l)Night Fury$(): raw salmon, tropical fish.
$(li)$(l)Deadly Nadder$(): raw chicken, tropical fish.
$(li)$(l)Gronckle$(): raw mutton, gold ore.
$(li)$(l)Monstrous Nightmare$(): raw beef, tropical fish.
$(li)$(l)Hideous Zippleback$(): raw salmon, pufferfish.
$(li)$(l)Whispering Death$(): raw mutton, raw rabbit.
$(li)$(l)Skrill$(): raw mutton, tropical fish.
$(li)$(l)Speed Stinger$(): raw salmon, raw cod.
$(li)$(l)Terrible Terror$(): raw cod, raw salmon.
$(li)$(l)Hobgobbler$(): cooked chicken, raw cod.

Some dragons collect treasure. Throw it on the ground and they carry it to their nest:

$(li)$(l)Night Fury$(): amethyst and echo shards.
$(li)$(l)Gronckle$(): raw iron, iron ore, cobblestone.
$(li)$(l)Monstrous Nightmare$(): coal, charcoal, blaze rods.
$(li)$(l)Whispering Death$(): bones and flint.
$(li)$(l)Skrill$(): iron and copper ingots, lightning rods.

Pet a Whispering Death with a brush. The Monstrous Nightmare and the Skrill hate being petted.
""", sort=7)
entry('dragons', 'bodriding', 'Riding and Orders', 'bookofdragons:rattlestaff', """
Only the owner can fly a dragon.

$(li)$(l)Space$(): take off, then beat the wings for speed.
$(li)$(l)W and S$(): speed up and slow down. Double-tap W to cruise.
$(li)$(l)Ctrl$(): run on the ground, brake in the air.
$(li)$(l)A and D$(): slide sideways. Double-tap to dodge.
$(li)$(l)Shift$(): dive.
$(li)$(l)Left click$(): breath attack or bite.
$(li)$(l)C$(): special move, once your bond is level 4.
$(li)$(l)R$(): get off. In the air, press it twice.
$(li)$(l)G$(): the dragon's saddle and chest slots.

Sneak-right-click a dragon to switch between Stay, Follow and Roam. A $(l)Rattle-Staff$() gives orders to several dragons at once, and a $(l)Dragon Whistle$() calls one back to you.

Feeding, petting, riding and spending time together raise its bond. A higher bond makes it listen better. Hunger, tiredness, fear and anger make it listen less.
""", [spot('bookofdragons:rattlestaff', 'Gives orders to every dragon bound to it.')],
      maps=['bookofdragons:rattlestaff'], sort=8)

# one page per Book of Dragons dragon, picture first. Facts from the mod's 1.4.2 wiki.
# Only bookofdragons:nightfury is a confirmed entity id; the others follow the <id>_egg item names
# and must be checked on the PC before release (a wrong id only leaves the picture empty).
BOD_DRAGONS = [
    ('nightfury', 'Night Fury', 'bookofdragons:nightfury_egg', 'Strike class. 98 to 112 health. The rarest dragon.', """
$(l)Where$(): only at night, flying over cold biomes. It perches above y140 or on cold cliffs, and only after day 20. A new moon, a storm or an empty Cliff roost makes one more likely.

$(l)Attack$(): a charged bolt that explodes on impact, about 15 damage, reaching about 64 blocks.

$(l)Special move$(): a flash of lightning for 8 damage that makes the dragon and its rider invisible for 5 seconds. Needs bond level 4, then waits 5 minutes.

Shear one for 1 or 2 scales every few minutes. A white Night Fury can appear on a full moon above y140 in Frozen or Jagged Peaks, after day 40.
"""),
    ('skrill', 'Skrill', 'bookofdragons:skrill_egg', 'Strike class. 106 to 120 health. Attacks players on sight.', """
$(l)Where$(): after day 15. In thunderstorms it flies 60 to 110 blocks up. By day it flies over frozen and jagged peaks, ice spikes and snowy slopes, and over oceans in rain. Two are never within about 1000 blocks of each other.

$(l)Attack$(): a lightning beam, about 10 damage, reaching about 60 blocks.

$(l)Special move$(): a lightning shield for 10 seconds that cuts damage taken by 85% and hits everything within 8 blocks for 8 damage. Needs bond level 4, then waits 2 minutes. Rain ends it.

It fears only the Warden.
"""),
    ('deadly_nadder', 'Deadly Nadder', 'bookofdragons:deadly_nadder_egg', 'Tracker class. 112 to 128 health.', """
$(l)Where$(): by day from day 1, in warm forests, jungles and cherry groves, usually near flowers. Never in taiga.

$(l)Attack$(): a fire beam, about 5 damage plus burning, reaching 40 blocks.

$(l)Special move$(): a volley of 3 to 7 tail spikes, up to about 18 damage. Waits 10 seconds between volleys.
"""),
    ('monstrous_nightmare', 'Nightmare', 'bookofdragons:monstrous_nightmare_egg', 'Stoker class. 172 to 190 health. The hardest to tame.', """
$(l)Where$(): by day from day 8, in deserts, badlands and savannas, or near lava. Two are never within 192 blocks of each other.

$(l)Attack$(): a short flame, about 5 damage, that sets things on fire, reaching 18 blocks.

$(l)Special move$(): sets its own body alight, burning everything within 3 blocks, the rider included. Press again to put it out. Rain puts it out too.

It attacks players, and it is the only dragon that dives underwater.
"""),
    ('hiddeous_zippleback', 'Hideous Zippleback', 'bookofdragons:hiddeous_zippleback_egg', 'Mystery class. 150 to 168 health.', """
$(l)Where$(): at night in swamps, mangroves and mushroom fields at y50 or higher, and along rivers in rain. Rain or a new moon makes one more likely.

$(l)Attack$(): a cloud of gas, 2 damage, that hangs in the air for 20 seconds.

$(l)Special move$(): sets off any of its gas within 16 blocks. Needs no bond level and waits only 2 seconds.

Its explosions never break blocks.
"""),
    ('gronckle', 'Gronckle', 'bookofdragons:gronckle_egg', 'Boulder class. 176 to 196 health.', """
$(l)Where$(): in groups of 2 or 3, in shallow caves 10 to 30 blocks down near coal, iron or copper ore. By day also on stony shores and windswept hills.

$(l)Attack$(): a charged ball of magma, about 6 damage, that explodes and sets fires.

$(l)Gronckle Iron$(): feed it 6 dripstone blocks, 4 sandstone, 2 blocks of raw iron and 2 magma blocks. Five minutes later it drops 2 to 4 Gronckle Iron. No recipe uses it yet.
"""),
    ('whispering_death', 'Whispering Death', 'bookofdragons:whispering_death_egg', 'Boulder class. 136 to 160 health.', """
$(l)Where$(): from day 12, in big dark caves at least 40 blocks down and at y0 or lower under mountains and badlands, or in dripstone caves and the deep dark at least 30 blocks down. Two are never within 192 blocks of each other.

$(l)Attack$(): a stream of fire, about 7 damage, reaching 25 blocks.

It can't dig through rock. Groom it with a brush.
"""),
    ('terrible_terror', 'Terrible Terror', 'bookofdragons:terrible_terror_scales', 'Stoker class. 20 to 22 health. Too small to ride.', """
$(l)Where$(): by day on beaches, stony shores, oceans and jungles near water, up to 4 at a time. Often near fisherman villagers. A full moon makes them more likely.

$(l)Attack$(): a tiny flame for 1 damage.

$(l)On your shoulder$(): right-click it with an empty hand and it perches on your shoulder. It hops off when you take damage, swim, fly or sleep.
"""),
    ('speed_stinger', 'Speed Stinger', 'bookofdragons:speed_stinger_scales', 'Sharp class. 40 to 46 health. Wingless, and too small to ride.', """
$(l)Where$(): only at night in total darkness, in taiga, snowy biomes, groves and dark forests, from day 3. Packs of 2 to 4. A full moon makes them more likely.

$(l)Attack$(): a bite and a sting for 2 damage that paralyzes for 3 seconds, about every 10 seconds.

It attacks players and villagers, stays away from Night Furies, Skrills and Monstrous Nightmares, and doesn't like being petted.
"""),
    ('hobgobbler', 'Hobgobbler', 'bookofdragons:hobgobbler_scales', 'Mystery class. 24 to 26 health.', """
$(l)Where$(): by day from day 1, in plains, meadows, forests and savannas, in flocks of up to 6. Crops nearby make them more likely. Never within 192 blocks of your bed.

$(l)Attack$(): flaming drool, about 2 damage plus 4 seconds of fire, and a bite for about 4.

It can't be hurt by fire, runs from most monsters, and hunts chickens and rabbits.
"""),
]
# the index fits 98px, so a long name is shortened there and kept whole on the picture
BOD_FULL = {'monstrous_nightmare': 'Monstrous Nightmare'}
for i, (did, name, icon, caption, text) in enumerate(BOD_DRAGONS):
    # the AOF book screen draws no caption under a creature, so the class line opens the text
    entry('dragons', f'bod_{did}', name, icon, caption + '\n' + text, sort=9 + i,
          lead=[creature(f'bookofdragons:{did}', BOD_FULL.get(did, name))])

# ================================================================ BOSSES
entry('bosses', 'cataclysm', 'Cataclysm', 'cataclysm:ignitium_ingot', """
Cataclysm's bosses wait at the bottom of great dungeons in every dimension: the Netherite Monstrosity, the Ender Guardian, the Harbinger, the Ancient Remnant, the Leviathan, Scylla, Maledictus, and Ignis.

Some are asleep until you wake them. Craftable eyes point to their structures.
""", [spot('cataclysm:ignitium_ingot', 'From Ignis. Makes some of the best armor in the pack.'), spot('cataclysm:ancient_metal_ingot', 'From the Ancient Remnant.')],
      maps=['cataclysm:ignitium_ingot', 'cataclysm:ancient_metal_ingot'], sort=0)
entry('bosses', 'bomd', 'Mass Destruction', 'bosses_of_mass_destruction:soul_star', """
$(li)$(l)Night Lich$(): in the cold. Undead drop $(item)Soul Stars$() that fly toward its tower. Four of them call it down.
$(li)$(l)Nether Gauntlet$(): in a rare structure in the Nether.
$(li)$(l)Void Blossom$(): at the very bottom of the world. Void lilies point the way.
$(li)$(l)Obsidilith$(): in a rare structure out on the End islands.
""", [spot('bosses_of_mass_destruction:soul_star', 'Throw it and follow it to the Night Lich\'s tower.')], maps=['bosses_of_mass_destruction:soul_star'], sort=1)
entry('bosses', 'bossesrise', "Bosses'Rise", 'block_factorys_bosses:knight_sword', """
The Underworld Knight, the Sandworm, the Yeti, the Infernal Dragon and the Kraken. Each has its own biome or structure.

Press $(l)Z$() to roll.
""", [spot('block_factorys_bosses:knight_sword'), spot('block_factorys_bosses:sandworm_gauntlet')], sort=2)
entry('bosses', 'aquamirae', 'Aquamirae', 'aquamirae:frozen_key', """
Over the deep frozen ocean is the $(l)Ice Maze$(), a structure of frozen pirate ships.

Take a Shell Horn from a pirate captain and blow it near open water to call up the $(l)Ghost of Captain Cornelia$(). Her $(item)Frozen Key$() opens a chest in a shelter below.

The Maze Mother hunts near the anglerfish. The Shipbreaker cannot be killed; avoid it.
""", [spot('aquamirae:frozen_key', 'Opens one Frozen Chest.')], maps=['aquamirae:frozen_key'], sort=3)
entry('bosses', 'chaosbosses', 'Chaos Bosses', 'born_in_chaos_v1:bonescaller_staff', """
$(li)$(l)Sir Pumpkinhead$(): break the evil pumpkin at the heart of his candle shrine. Near Halloween, he may come on his own.
$(li)$(l)Lord Pumpkinhead$(): a stronger version. Use a Transmuting Elixir on that same pumpkin.
""", sort=4)
entry('bosses', 'knightquest', 'Knight Quest', 'minecraft:iron_chestplate', """
Knight Quest brings more than thirty armor sets, each with a passive of its own, and new creatures to earn them from. Its boss is Netherman, the Architect of Chaos, a fight in three phases.
""", sort=5)
entry('bosses', 'others', 'Other Bosses', 'twilightforest:lich_tower_miniature_structure', """
The Twilight Forest's bosses, the Dead King, the Soulslike lords, the Wither and the Warden all have something you'll need. Some of them can be fought again.
""", sort=6)


# ---------------------------------------------------------------- the bosses who carry the eyes and Crown pieces, one page each
# Facts: the pack's own pages above, plus each mod's guide on minecraft-guides.com (Dec 2026). The reward lines
# follow fairy_lore.ROUTE and tools/fairy_bosses_js.py: every fighter gets their own eye or piece.
from fairy_lore import ROUTE as _ROUTE
_REWARD_NAME = {'endrem:lost_eye': 'Lost Eye', 'endrem:cold_eye': 'Cold Eye', 'endrem:rogue_eye': 'Rogue Eye',
                'endrem:witch_eye': 'Witch Eye', 'endrem:undead_eye': 'Undead Eye', 'endrem:black_eye': 'Black Eye',
                'endrem:magical_eye': 'Magical Eye', 'endrem:evil_eye': 'Evil Eye', 'endrem:exotic_eye': 'Exotic Eye',
                'endrem:old_eye': 'Old Eye', 'endrem:guardian_eye': 'Guardian Eye', 'endrem:nether_eye': 'Nether Eye',
                'kubejs:crown_band': 'Band of the Crown', 'kubejs:crown_jewel': 'Jewel of the Crown',
                'kubejs:crown_crest': 'Crest of the Crown', 'kubejs:crown_setting': 'Setting of the Crown',
                'kubejs:dragons_heart': "Dragon's Heart"}
STORY_BOSSES = {   # page id: (index name, full name, text)
    'p01': ('Wroughtnaut', 'Ferrous Wroughtnaut', """
$(l)Where$(): asleep in an iron chamber underground.

$(l)The fight$(): only its back can be hurt. It guards the Axe of a Thousand Metals.
"""),
    'p02': ('Frostmaw', 'Frostmaw', """
$(l)Where$(): sleeping in the snow, holding an Ice Crystal.

$(l)The fight$(): taking the crystal wakes it.
"""),
    'p03': ('Umvuthi', 'Umvuthi', """
$(l)Where$(): the Sunbird sits on a throne in the savanna.
"""),
    'p04': ('Sir Pumpkinhead', 'Sir Pumpkinhead', """
$(l)Where$(): at his candle shrine. Near Halloween he may come on his own.

$(l)The fight$(): break the evil pumpkin at the middle of the shrine. He fights on horseback, then on foot, then as a body and a head that fight separately. The reward comes when the last of them dies.
"""),
    'p05': ('The Dead King', 'The Dead King', """
$(l)Where$(): on a throne in the middle of the Catacombs, a buried structure with no entrance on the surface. A Wayward Compass points to the nearest one.

$(l)The fight$(): clear the throne room first, then right-click or hit the corpse on the throne. He rises over about 15 seconds. At half health he collapses for a few seconds, then fights from the air.
"""),
    'p06': ('Captain Cornelia', 'Captain Cornelia', """
$(l)Where$(): the Ice Maze, a structure of frozen pirate ships over the deep frozen ocean.

$(l)The fight$(): take a Shell Horn from a pirate captain and blow it near open water to call her up.
"""),
    'p07': ('The Twilight Lich', 'The Twilight Lich', """
$(l)Where$(): at the top of the Lich Tower in the Twilight Forest.

$(l)The fight$(): the tower stays locked until you have beaten the Naga.
"""),
    'p08': ('The Night Lich', 'The Night Lich', """
$(l)Where$(): in a tower in the cold.

$(l)The fight$(): undead drop Soul Stars. Throw one and it flies toward the tower. Four of them call the Night Lich down.
"""),
    'p09': ('The Sandworm', 'The Sandworm', """
$(l)Where$(): its nest in the desert.

$(l)The fight$(): no item is needed. It circles under the sand, then bursts out and roars for about 10 seconds before it attacks.
"""),
    'p10': ('Ancient Remnant', 'The Ancient Remnant', """
$(l)Where$(): deep inside the Cursed Pyramid, which is rare and only in deserts. An Eye of Desert points to the nearest one and isn't used up.

$(l)The fight$(): brush Suspicious Sand in the pyramid to find the Necklace of the Desert, which wakes it. Clear the chamber first.
"""),
    'p11': ('The Leviathan', 'The Leviathan', """
$(l)Where$(): at the bottom of the Sunken City, under deep ocean. Throw an Eye of Abyss over deep water to find it.

$(l)The fight$(): place an Abyssal Sacrifice on the Altar of Abyss. The Leviathan rises about 6 seconds later.
"""),
    'p12': ('Monstrosity', 'The Netherite Monstrosity', """
$(l)Where$(): in the Soul Forge, in the Nether. An Eye of Monstrous points to the nearest one and isn't used up.

$(l)The fight$(): it wakes when you come close.
"""),
    'p13': ('Underworld Knight', 'The Underworld Knight', """
$(l)Where$(): in the Underworld Arena, in the Nether Wastes or a Soul Sand Valley.

$(l)The fight$(): no item is needed. He fights as soon as you walk into the arena.
"""),
    'p14': ('The Void Blossom', 'The Void Blossom', """
$(l)Where$(): at the very bottom of the world. Void lilies point the way.
"""),
    'p15': ('The Wither', 'The Wither', """
$(l)Where$(): you build it. Put four soul sand or soul soil in a T shape and three wither skeleton skulls on top.

$(l)The fight$(): it explodes when it is made and breaks blocks, so build it far from your base.
"""),
    'p16': ('The Harbinger', 'The Harbinger', """
$(l)Where$(): in the Ancient Factory, deep underground. An Eye of Mech points to the nearest one.
"""),
    'p17': ('The Ender Dragon', 'The Ender Dragon', """
$(l)Where$(): in the End. An Ancient Gatekeeper guards each End portal, and the portal needs twelve eyes from the bosses before it.
"""),
}
for _n, (_pid, _name, _ents, _reward) in enumerate(_ROUTE, 1):
    _idx, _full, _text = STORY_BOSSES[_pid]
    _r = _REWARD_NAME[_reward]
    _gives = (f"$(l)Reward$(): everyone who fought it gets their own {_r}." if 'eye' in _reward else
              f"$(l)Reward$(): everyone who fought it gets their own {_r}, one of the four pieces of the King's Crown." if 'crown' in _reward else
              f"$(l)Reward$(): everyone who fought it gets their own {_r}, which joins the four pieces into the King's Crown.")
    entry('bosses', f'story_{_pid}', _idx, _reward,
          _text + f"\n{_gives}\n",
          [spot(_reward)], sort=-50 + _n, lead=[creature(_ents[0], _full)])

# ---------------------------------------------------------------- our own bosses (AOF: Buddies and Bosses)
entry('bosses', 'gatekeeper', 'Ancient Gatekeeper', 'aof_buddies:gatekeeper_spawn_egg', """
Every End portal has a guardian. The $(l)Ancient Gatekeeper$() sleeps in front of the frame and wakes when he sees you. Until he is beaten, no eye can be placed in that portal.

$(li)300 health. He smashes, sweeps and swings all four arms at once.
$(li)He blocks arrows and spells, but a heavy hit staggers him.
$(li)From a distance he plants his sword and pulls you in, then bursts.
$(li)At half health he enrages and moves faster.

He only fights players and never breaks blocks.
""", sort=7, lead=[creature('aof_buddies:gatekeeper', 'The Ancient Gatekeeper', 'Drops netherite, diamonds, echo shards and sometimes a Totem of Undying.', 0.35)])
entry('bosses', 'sentinel', 'Withered Sentinel', 'minecraft:obsidian', """
Light a new Nether portal and, two seconds later, the $(l)Withered Sentinel$() steps out of it. He kneels until a player comes within 16 blocks, then wakes.

$(li)300 health. A long two-handed sweep, and a palm push that throws a shockwave in a cone.
$(li)In his second phase he also stomps and dashes at whoever is furthest away.

He comes once per portal. Relighting a portal in the same place won't bring him back.
""", sort=8, lead=[creature('kubejs:withered_sentinel', 'The Withered Sentinel', '', 0.4)])
entry('bosses', 'gateknight', 'The Gate Knight', 'aof_buddies:gate_knight_spawn_egg', """
An ancient dark knight about eight blocks tall, with 600 health and a tower shield.

$(li)He cuts low across his front, stomps the ground, charges behind his shield and throws you back with an open palm.
$(li)While his shield is up, arrows, spells and blows from the front don't land.
$(li)At half health he kneels, can't be hurt, and nine wither skeletons rise. When they are all dead he stands and fights faster and harder.

Magic barely scratches him.
""", sort=9, lead=[creature('aof_buddies:gate_knight', 'The Gate Knight', '', 0.3)])

# ---------------------------------------------------------------- knights (villages chapter)
entry('villages', 'knights', 'Knights', 'minecraft:iron_sword', """
Knights of the old kingdom camp out in the wild. There are three kinds:

$(li)$(l)Errant knights$() give bounties: kill so many of something, or bring so much of something. Any errant knight pays out.
$(li)$(l)Sworn swords$() can be hired for 16 emeralds. Talk to one to hire him.
$(li)$(l)Deserters$() attack on sight.

A hired knight follows you and fights for you, bosses included. Sneak and talk to him to have him hold a spot or follow again. Hand him armor, a weapon, a bow or crossbow, or food, or throw it at his feet. He eats when he's hurt. Dismiss him and he gives back everything you gave him.
""", sort=4, lead=[creature('aof_buddies:sworn_knight', 'Sworn Sword', '', 0.7)])

# ---------------------------------------------------------------- our own creatures
entry('creatures', 'leafy', 'Leafy Traveler', 'aof_buddies:leafy_traveler_spawn_egg', """
A small forest creature that carries a backpack and hides in it when something scares him. You'll find one alone or in a pair.

Sneak up and feed him sweet or glow berries until he's tamed. Sneak and right-click him with a Sophisticated backpack to give him one.

The $(item)Traveler's Staff$() switches him between Follow, Stay, Organize and Free. Organizing, he puts items away into the chests around him.
""", [craft('aof_buddies:traveler_staff')],
      maps=['aof_buddies:traveler_staff'], sort=2, lead=[creature('aof_buddies:leafy_traveler', 'Leafy Traveler', '', 0.9)])
entry('creatures', 'cavedweller', 'The Cave Dweller', 'aof_buddies:cave_dweller_spawn_egg', """
A skinless, many-eyed crawler that lives deep in the caves, below y 40 where there's no sky. It is very rare, has 70 health, and is about two blocks tall on all fours.
""", sort=3, lead=[creature('aof_buddies:cave_dweller', 'Cave Dweller', '', 0.6)])

# ================================================================ END
entry('end', 'eyes', 'End Remastered', 'endrem:old_eye', """
The End portal won't take Eyes of Ender here. It needs $(l)twelve$() special eyes, and each one is held by a boss. They're in no chest, no recipe. Eyes obtained any other way break.

Everyone who helps bring the boss down gets one.

$(li)$(item)Lost Eye$(): the Ferrous Wroughtnaut
$(li)$(item)Cold Eye$(): the Frostmaw
$(li)$(item)Rogue Eye$(): Umvuthi
$(li)$(item)Witch Eye$(): Sir Pumpkinhead
$(li)$(item)Undead Eye$(): the Dead King
$(li)$(item)Black Eye$(): Captain Cornelia
""", [spot('endrem:lost_eye', 'From the Ferrous Wroughtnaut.'), spot('endrem:cold_eye', 'From the Frostmaw.'), spot('endrem:rogue_eye', 'From Umvuthi.'),
       spot('endrem:witch_eye', 'From Sir Pumpkinhead.'), spot('endrem:undead_eye', 'From the Dead King.'), spot('endrem:black_eye', 'From Captain Cornelia.')],
      maps=['endrem:lost_eye', 'endrem:cold_eye', 'endrem:rogue_eye', 'endrem:witch_eye', 'endrem:undead_eye', 'endrem:black_eye'], sort=0)
entry('end', 'eyes2', 'The Other Six', 'endrem:nether_eye', """
$(li)$(item)Magical Eye$(): the Twilight Lich
$(li)$(item)Evil Eye$(): the Night Lich
$(li)$(item)Exotic Eye$(): the Sandworm
$(li)$(item)Old Eye$(): the Ancient Remnant
$(li)$(item)Guardian Eye$(): the Leviathan
$(li)$(item)Nether Eye$(): the Netherite Monstrosity

Each boss's own page later in this chapter says where it lives and how the fight goes.
""", [spot('endrem:magical_eye', 'From the Twilight Lich.'), spot('endrem:evil_eye', 'From the Night Lich.'), spot('endrem:exotic_eye', 'From the Sandworm.'),
       spot('endrem:old_eye', 'From the Ancient Remnant.'), spot('endrem:guardian_eye', 'From the Leviathan.'), spot('endrem:nether_eye', 'From the Netherite Monstrosity.')],
      maps=['endrem:magical_eye', 'endrem:evil_eye', 'endrem:exotic_eye', 'endrem:old_eye', 'endrem:guardian_eye', 'endrem:nether_eye'], sort=1)
entry('end', 'promax', 'Wearing the Eyes', 'endrem:evil_eye', """
Each eye can also be worn as a $(l)Curio$(), and each has a power of its own. The $(item)Evil Eye$() turns aside nearly all magic. The $(item)Exotic Eye$() makes you a little better at everything.

Keep spare eyes to wear.
""", sort=2)
entry('end', 'crown', "The King's Crown", 'kubejs:kings_crown', """
Twelve eyes open the End. The King's Crown is the final goal after that.

The Crown was broken into four pieces, each kept by one of the hardest foes in the world:

$(li)$(item)Band of the Crown$(): the Underworld Knight
$(li)$(item)Jewel of the Crown$(): the Void Blossom
$(li)$(item)Crest of the Crown$(): the Wither
$(li)$(item)Setting of the Crown$(): the Harbinger

The $(item)Dragon's Heart$() binds them into $(item)The King's Crown$().
""", [spot('kubejs:crown_band', 'From the Underworld Knight.'), spot('kubejs:crown_jewel', 'From the Void Blossom.'), spot('kubejs:crown_crest', 'From the Wither.'),
       spot('kubejs:crown_setting', 'From the Harbinger.'), spot('kubejs:dragons_heart', 'From the Ender Dragon.'), craft('kubejs:kings_crown')],
      maps=['kubejs:crown_band', 'kubejs:crown_jewel', 'kubejs:crown_crest', 'kubejs:crown_setting', 'kubejs:dragons_heart', 'kubejs:kings_crown'], sort=3)
entry('end', 'dragon', 'The Last Fight', 'minecraft:dragon_head', """
Twelve eyes in the frame and the portal opens.

This Ender Dragon is much stronger than vanilla. Bring your best gear and healing, and destroy the crystals first.

Its death tips the world into $(l)Master$() difficulty, and more bosses live on the outer End islands.
""", sort=3)

# ================================================================ NEW MODS (v2)
entry('food', 'tide', 'Tide', 'tide:fishing_journal', """
Tide brings new rods, more than a hundred new fish, and a $(item)Fishing Journal$() that remembers every catch.

Fish keep to their own waters, depths and weather. When one bites, a bar appears: click on the light zone and it's yours, on the dark zone and it's gone. Hooks and lines go on at the $(item)Angling Table$(), and $(item)Bait$() goes in the rod.

Tide's own rods, $(item)Crystal$() among them, last longer than plain ones. Your $(item)Aquaculture$() rods still work.
""", [spot('tide:fishing_journal', 'Records every fish you catch.'), spot('tide:angling_table', 'Fits gear onto Tide rods.'),
      spot('tide:bait'), spot('tide:crystal_fishing_rod')],
      maps=['tide:fishing_journal', 'tide:angling_table', 'tide:crystal_fishing_rod', 'tide:iron_fishing_rod', 'tide:bait'], sort=3)

entry('travel', 'paragliders', 'Paragliders', 'paraglider:paraglider', """
Hold a $(item)Paraglider$() as you fall and you'll glide. Rising heat from a fire will carry you up.

Gliding wears down your stamina. $(item)Spirit Orbs$() turn up in chests and broken spawners. Bring four to a $(item)Goddess Statue$(), usually near a village, for a $(item)Heart Container$() or a $(item)Stamina Vessel$().
""", [spot('paraglider:paraglider'), spot('paraglider:spirit_orb', 'From spawners and loot.'), spot('paraglider:goddess_statue', 'Trades Spirit Orbs for vessels.'),
      spot('paraglider:heart_container', 'One more heart.'), spot('paraglider:stamina_vessel', 'More stamina.')],
      maps=['paraglider:paraglider', 'paraglider:spirit_orb', 'paraglider:heart_container', 'paraglider:stamina_vessel'], sort=4)

entry('travel', 'ships', 'Ships and Trains', 'smallships:oak_cog', """
$(l)Small Ships$() brings real sailing ships: the sturdy $(item)Cog$() and Brigg, the oared Galley, the Dhow, and the shield-hung Drakkar.

Ships are raised at a $(item)Dockyard$() by the water. Feed it materials and it builds the hull. $(item)Cotton Sails$() and other fittings go on there too. Mount $(item)Cannons$() and keep $(item)Cannon Balls$() aboard. Mind the wind and your cargo.

On land, $(l)Steam 'n' Rails$() gives Create trains new tracks, bogeys and $(item)Fuel Tanks$().
""", [spot('smallships:dockyard', 'Builds and upgrades ships.'), spot('smallships:cotton_sails'), spot('smallships:cannon', 'Mounts on the side of a ship.'), spot('smallships:cannon_ball'),
      spot('railways:fuel_tank', 'Fuel storage for Create trains.')],
      maps=['smallships:dockyard', 'smallships:cannon', 'smallships:cannon_ball', 'smallships:cotton_sails'], sort=5)

entry('villages', 'structures', 'Structures', 'explorerscompass:explorerscompass', """
The world is crowded with places to explore: redesigned dungeons and temples, sprawling underground crawls, roadside taverns, and the lairs of the $(item)Mowzie's bosses$().

An $(item)Explorer's Compass$() finds whatever you're looking for.
""", [spot('explorerscompass:explorerscompass', 'Pick a structure and it points the way.')],
      maps=['explorerscompass:explorerscompass'], sort=4)

entry('magic', 'hexerei', 'Hexerei', 'hexerei:mixing_cauldron', """
Hexerei adds herb and witch magic: candles, cauldrons and brooms.

Grow and dry herbs like $(item)Sage$() and keep them in $(item)Herb Jars$(). Most of the work happens in the $(item)Mixing Cauldron$(). The $(item)Book of Shadows$() holds the rest.

A $(item)Broom$() will fly once it has a brush. Crows can be tamed.

Swamp witches now live in houses and villages.
""", [spot('hexerei:sage_seed'), spot('hexerei:herb_jar'), spot('hexerei:mixing_cauldron'), spot('hexerei:book_of_shadows'),
      spot('hexerei:willow_broom', 'One of several brooms.')],
      maps=['hexerei:mixing_cauldron', 'hexerei:herb_jar', 'hexerei:willow_broom', 'hexerei:book_of_shadows'], sort=6)

entry('realms', 'aether', 'The Aether', 'aether:ambrosium_shard', """
Build a frame of $(l)glowstone$() and pour water into it.

The Aether is a dimension of floating islands. Falling off an island drops you into the Overworld. Tools climb from skyroot and holystone to $(item)Zanite$() and gravitite. $(item)Ambrosium$() fuels the $(item)Altar$(), and $(item)Enchanted Gravitite$() makes the finest gear.

Three dungeons, each with a guardian and a key: $(item)Bronze Key$(), $(item)Silver Key$(), $(item)Gold Key$().
""", [spot('aether:zanite_gemstone'), spot('aether:ambrosium_shard'), spot('aether:altar', 'Enchants Aether gear, fuelled by ambrosium.'),
      spot('aether:enchanted_gravitite'), spot('aether:bronze_dungeon_key'), spot('aether:silver_dungeon_key'), spot('aether:gold_dungeon_key')],
      maps=['aether:altar', 'aether:zanite_gemstone', 'aether:ambrosium_shard', 'aether:enchanted_gravitite'], sort=3)

entry('realms', 'aether2', 'Aether Add-ons', 'deep_aether:skyjade', """
$(l)Deep Aether$() adds new lands, $(item)Skyjade$(), the $(item)Combiner$(), and a Brass Dungeon whose storm guards a $(item)Brass Key$(). Beat a boss without being touched and it gives a little more.

$(l)The Aether: Redux$() brings more biomes and $(item)Veridium$().
""", [spot('deep_aether:skyjade'), spot('deep_aether:combiner'), spot('deep_aether:brass_dungeon_key'), spot('aether_redux:veridium_ingot')],
      maps=['deep_aether:skyjade', 'deep_aether:combiner', 'aether_redux:veridium_ingot'], sort=4)

entry('bosses', 'mowzie', "Mowzie's Mobs", 'mowziesmobs:wrought_axe', """
$(li)$(l)Ferrous Wroughtnaut$(): asleep in an iron chamber underground. Only its back can be hurt. It guards the $(item)Axe of a Thousand Metals$().
$(li)$(l)Frostmaw$(): sleeping in the snow, holding an $(item)Ice Crystal$(). Taking the crystal wakes it.
$(li)$(l)Umvuthi$(): the Sunbird, on a throne in the savanna.
""", [spot('mowziesmobs:wrought_axe'), spot('mowziesmobs:ice_crystal')],
      maps=['mowziesmobs:wrought_axe', 'mowziesmobs:ice_crystal'], sort=7)

entry('world', 'backport', 'Newer Features', 'minecraft:spyglass', """
A few things from newer Minecraft have found their way here: the Pale Garden and the Creaking, armadillos and wolf armor, dyed bundles, happy ghasts and sulfur caves.

Mobs move with $(l)Fresh Animations$().
""", sort=6)

entry('magic', 'mystical', 'Mystical Farming', 'mysticalagriculture:infusion_altar', """
Mystical Agriculture grows resources like crops. Here, every tier has to be earned elsewhere in the world first.

Seeds are made on an $(item)Infusion Altar$() ringed by eight $(item)Pedestals$(). Every resource seed starts as a $(item)Prosperity Seed Base$(), and every base needs a mandrake root. Crops only drop a second seed on Essence Farmland, more often on their own tier's. An $(item)Infusion Crystal$() wears out.
""", [craft('kubejs:mystical/infusion_altar', 'kubejs:mystical/infusion_pedestal'), spot('mysticalagriculture:wand', 'Starts an infusion.'),
      craft('kubejs:mystical/prosperity_seed_base', 'kubejs:mystical/infusion_crystal')],
      maps=['mysticalagriculture:infusion_altar', 'mysticalagriculture:infusion_pedestal', 'mysticalagriculture:prosperity_seed_base', 'mysticalagriculture:infusion_crystal'], sort=7)

entry('magic', 'mystical2', 'Climbing the Tiers', 'mysticalagriculture:supremium_essence', """
Higher essence isn't crafted here. It's brewed in a $(item)Create mixer$(): four of one tier around an $(item)Infusion Crystal$() make four of the next. Each mix spends one of the crystal's 500 uses, and the mixer hands the crystal back with the essence.

Supremium and Insanium need the $(item)Master Infusion Crystal$(), which never wears out. It takes Imperium and a Nether Star. Imperium and Supremium need a heated mixer; Insanium needs a superheated one.

The $(item)Machine Frame$() is Create brass. The $(item)Awakening Altar$() needs Ignitium.

Insanium is the top tier. Two $(item)Insanium Ingots$() and two $(item)Insanium Gemstones$() around a piece of Awakened Supremium gear make its $(l)Mystical Adaptations$() Insanium version, the strongest armor and tools in the mod. The piece keeps its enchantments, gems, quality, augments and name. Kill the Wither or the Ender Dragon with an Insanium weapon and it drops Insanium Essence.

Every tier also makes an $(item)Essence Staff$(). Here they are spell staves: they hit hard, raise spell power and mana regeneration, and hold imbued spells, one at Inferium and four at Insanium. Put a scroll on one at an Arcane Anvil to imbue it; each scroll fills the next slot.
""", [spot('mysticalagriculture:inferium_essence', 'Grown, not mixed: Inferium crops drop it. Every tier above starts here.'),
      mixer('Prudentium Essence', 'mysticalagriculture:prudentium_essence', 'mysticalagriculture:inferium_essence', 'mysticalagriculture:infusion_crystal', 4, None,
            'Four Inferium round an Infusion Crystal, in any mixer. One crystal use per four essence.'),
      mixer('Tertium Essence', 'mysticalagriculture:tertium_essence', 'mysticalagriculture:prudentium_essence', 'mysticalagriculture:infusion_crystal', 4, None,
            'Four Prudentium round an Infusion Crystal, in any mixer. One crystal use per four essence.'),
      mixer('Imperium Essence', 'mysticalagriculture:imperium_essence', 'mysticalagriculture:tertium_essence', 'mysticalagriculture:infusion_crystal', 4, 'heated',
            'Four Tertium round an Infusion Crystal, heated. One crystal use per four essence.'),
      mixer('Supremium Essence', 'mysticalagriculture:supremium_essence', 'mysticalagriculture:imperium_essence', 'mysticalagriculture:master_infusion_crystal', 4, 'heated',
            'Four Imperium round the Master Crystal, heated. It never wears out.'),
      mixer('Insanium Essence', 'mysticalagradditions:insanium_essence', 'mysticalagriculture:supremium_essence', 'mysticalagriculture:master_infusion_crystal', 4, 'superheated',
            'Four Supremium round the Master Crystal, superheated with a Blaze Cake.'),
      craft('kubejs:mystical/machine_frame', 'kubejs:mystical/master_infusion_crystal'), craft('kubejs:mystical/awakening_altar'),
      {**craft('kubejs:insanium_gear/insanium_chestplate', 'kubejs:insanium_gear/insanium_sword'), 'title': 'Insanium Gear'},
      {**craft('kubejs:mystical/staff/inferium_staff', 'kubejs:mystical/staff/prudentium_staff'), 'title': 'Essence Staffs'}],
      maps=['mysticalagriculture:inferium_essence', 'mysticalagriculture:prudentium_essence', 'mysticalagriculture:tertium_essence', 'mysticalagriculture:imperium_essence', 'mysticalagriculture:supremium_essence', 'mysticalagradditions:insanium_essence', 'mysticalagriculture:machine_frame', 'mysticalagradditions:insanium_ingot', 'mysticalagradditions:insanium_gemstone'], sort=8)

TERMS = {
    "Traveler's Staff": 'aof_buddies:traveler_staff',
    'Bloom Pollen': 'mysticalbees:bloom_pollen', 'Garden Post': 'mysticalbees:garden_post', 'Honeycomb Wreath': 'mysticalbees:honeycomb_wreath', 'Bloom Bundle': 'mysticalbees:bloom_bundle', 'Charged Pollen': 'mysticalbees:charged_pollen',
    'Warding Pollen': 'mysticalbees:warding_pollen', 'Sovereign Pollen': 'mysticalbees:sovereign_pollen',
    'Honeybloom': 'mysticalagriculture:honeybloom_seeds', 'Stormbloom': 'mysticalagriculture:stormbloom_seeds',
    'Wardlace': 'mysticalagriculture:wardlace_seeds', 'Crownflower': 'mysticalagriculture:crownflower_seeds',
    'Nursery Wax': 'mysticalbees:nursery_wax', 'Storm Resin': 'mysticalbees:storm_resin', 'Ward Resin': 'mysticalbees:ward_resin',
    'Royal Resin': 'mysticalbees:royal_resin', 'Storm Core': 'mysticalbees:storm_core', 'Plating': 'mysticalbees:stormforged_chestplate_plating',
    'Stormcharged Arrow': 'mysticalbees:stormcharged_arrow',
    'Altar': 'aether:altar',
    'Source Jar': 'ars_nouveau:source_jar', 'Imbuement Chamber': 'ars_nouveau:imbuement_chamber', 'Novice Spell Book': 'ars_nouveau:novice_spell_book',
    'Food History Book': 'solclassic:food_history_book', 'Wicker Basket': 'solclassic:wicker_basket',
    'Calendar': 'sereneseasons:calendar', 'Waystone': 'waystones:waystone', 'Warp Stone': 'waystones:warp_stone',
    'Return Scroll': 'waystones:return_scroll', 'Warp Scroll': 'waystones:warp_scroll', 'Sharestone': 'waystones:sharestone',
    'Storage Controller': 'sophisticatedstorage:controller', 'Knives': 'farmersdelight:flint_knife', 'Cutting Board': 'farmersdelight:cutting_board',
    'Cooking Pot': 'farmersdelight:cooking_pot', 'Skillet': 'farmersdelight:skillet', 'Rich Soil': 'farmersdelight:rich_soil',
    'Blackstone Stove': 'nethersdelight:blackstone_stove',
    'Grout': 'tconstruct:smeltery/seared/grout', 'Seared Melter': 'tconstruct:smeltery/seared/melter', 'Faucet': 'tconstruct:smeltery/seared/faucet',
    'Casting Table': 'tconstruct:smeltery/seared/table', 'Part Builder': 'tconstruct:tables/part_builder', 'Tinker Station': 'tconstruct:tables/tinker_station',
    'Cobalt': 'tconstruct:cobalt_ingot', 'Manyullyn': 'tconstruct:manyullyn_ingot', 'Hepatizon': 'tconstruct:hepatizon_ingot',
    'Mechanical Press': 'create:crafting/kinetics/mechanical_press', 'Mechanical Mixer': 'create:crafting/kinetics/mechanical_mixer',
    'Basin': 'create:crafting/kinetics/basin', 'Millstone': 'create:crafting/kinetics/millstone', 'Encased Fan': 'create:crafting/kinetics/encased_fan',
    'Deployer': 'create:crafting/kinetics/deployer', 'Mechanical Arm': 'create:crafting/kinetics/mechanical_arm', 'Depots': 'create:crafting/kinetics/depot',
    'Gem Cutting Table': 'apotheosis:gem_cutting_table', 'Scroll': 'irons_spellbooks:scroll_forge', 'Inscription Table': 'irons_spellbooks:inscription_table',
    'Scroll Forge': 'irons_spellbooks:scroll_forge', 'Alchemist Cauldron': 'irons_spellbooks:alchemist_cauldron',
    'Arcane Anvil': 'irons_spellbooks:arcane_anvil', 'Upgrade Orb': 'irons_spellbooks:upgrade_orb', 'Wayward Compass': 'irons_spellbooks:wayward_compass',
    'Animal Dictionary': 'alexsmobs:animal_dictionary', 'Magic Map': 'twilightforest:magic_map', 'Heart of the Deep': 'deeperdarker:heart_of_the_deep',
    'Bestiary': 'iceandfire:bestiary', 'Dragonsteel': 'iceandfire:dragonsteel_fire_ingot', 'Dragonforge Bricks': 'iceandfire:dragonforge_fire_brick',
    'Core': 'iceandfire:dragonforge_fire_core_disabled', 'Aperture': 'iceandfire:dragonforge_fire_input', 'Dragon Horn': 'iceandfire:dragon_horn',
    'Soul Stars': 'bosses_of_mass_destruction:soul_star', 'Frozen Key': 'aquamirae:frozen_key', 'Undead Soul': 'endrem:undead_soul',
    'Fishing Journal': 'tide:fishing_journal', 'Angling Table': 'tide:angling_table', 'Bait': 'tide:bait',
    'Crystal': 'tide:crystal_fishing_rod', 'Aquaculture': 'entry:food/fishing', 'Tide': 'entry:food/tide',
    'Paraglider': 'paraglider:paraglider', 'Spirit Orbs': 'paraglider:spirit_orb', 'Goddess Statue': 'paraglider:goddess_statue',
    'Heart Container': 'paraglider:heart_container', 'Stamina Vessel': 'paraglider:stamina_vessel',
    'Cog': 'smallships:dockyard', 'Dockyard': 'smallships:dockyard', 'Cotton Sails': 'smallships:cotton_sails', 'Cannons': 'smallships:cannon', 'Cannon Balls': 'smallships:cannon_ball', 'Fuel Tanks': 'railways:fuel_tank',
    "Explorer's Compass": 'explorerscompass:explorerscompass', "Mowzie's bosses": 'entry:bosses/mowzie',
    'Sage': 'hexerei:sage_seed', 'Herb Jars': 'hexerei:herb_jar', 'Mixing Cauldron': 'hexerei:mixing_cauldron',
    'Book of Shadows': 'hexerei:book_of_shadows', 'Broom': 'hexerei:willow_broom',
    'Zanite': 'aether:zanite_gemstone', 'Ambrosium': 'aether:ambrosium_shard', 'Enchanter': 'aether:altar',
    'Enchanted Gravitite': 'aether:enchanted_gravitite', 'Bronze Key': 'aether:bronze_dungeon_key', 'Silver Key': 'aether:silver_dungeon_key',
    'Gold Key': 'aether:gold_dungeon_key', 'Skyjade': 'deep_aether:skyjade', 'Combiner': 'deep_aether:combiner',
    'Brass Key': 'deep_aether:brass_dungeon_key', 'Veridium': 'aether_redux:veridium_ingot',
    'Axe of a Thousand Metals': 'mowziesmobs:wrought_axe', 'Ice Crystal': 'mowziesmobs:ice_crystal',
    'Band of the Crown': 'kubejs:crown_band', 'Jewel of the Crown': 'kubejs:crown_jewel', 'Crest of the Crown': 'kubejs:crown_crest',
    'Setting of the Crown': 'kubejs:crown_setting', "Dragon's Heart": 'kubejs:dragons_heart', "The King's Crown": 'kubejs:kings_crown',
    'Effigy of Fate': 'aof_buddies:effigy_of_fate', "Courier's Horn": 'aof_buddies:courier_horn',
    'Infusion Altar': 'kubejs:mystical/infusion_altar', 'Pedestals': 'kubejs:mystical/infusion_pedestal', 'Wand': 'mysticalagriculture:wand',
    'Prosperity Seed Base': 'kubejs:mystical/prosperity_seed_base', 'Infusion Crystal': 'kubejs:mystical/infusion_crystal',
    'Prudentium': 'mysticalagriculture:prudentium_essence', 'Tertium': 'mysticalagriculture:tertium_essence', 'Imperium': 'mysticalagriculture:imperium_essence',
    'Supremium': 'mysticalagriculture:supremium_essence', 'Insanium': 'mysticalagradditions:insanium_essence',
    'Elevators': 'elevatorid:elevator_white', 'Smeltery Controller': 'tconstruct:smeltery_controller', 'Foundry': 'tconstruct:foundry_controller',
    'Honey Compasses': 'the_bumblezone:honey_compass', 'Bounty Board': 'bountiful:bountyboard', 'Decree': 'bountiful:decree',
    'artifact shards': 'betterarcheology:artifact_shards', 'Archeology Table': 'betterarcheology:archeology_table',
    'Augmenting Table': 'apotheosis:augmenting_table', 'Mithril': 'irons_spellbooks:mithril_ore', 'Worn Notebook': 'ars_nouveau:worn_notebook',
    'Arcane Essence': 'irons_spellbooks:arcane_essence', 'Hephaestus Forge': 'forbidden_arcanus:hephaestus_forge',
    'Blacksmith Gavel': 'forbidden_arcanus:wooden_blacksmith_gavel', 'Arcane Crystal Obelisk': 'forbidden_arcanus:arcane_crystal_obelisk',
    'Quantum Catcher': 'forbidden_arcanus:quantum_catcher', 'Deorum': 'forbidden_arcanus:deorum_ingot', 'Edelwood': 'forbidden_arcanus:edelwood_log',
    'Dark Metal': 'born_in_chaos_v1:dark_metal_ingot', 'Cave Tablet': 'alexscaves:cave_tablet', 'Spelunkery Table': 'alexscaves:spelunkery_table',
    'Create mixer': 'create:crafting/kinetics/mechanical_mixer', 'Dragonforge': 'iceandfire:dragonforge_fire_brick', 'brass': 'create:brass_ingot',
    'Essence Staff': 'kubejs:mystical/staff/inferium_staff', 'Insanium Ingot': 'kubejs:insanium_gear/insanium_chestplate', 'Insanium Gemstone': 'kubejs:insanium_gear/insanium_chestplate',
    'Machine Frame': 'kubejs:mystical/machine_frame', 'Master Infusion Crystal': 'kubejs:mystical/master_infusion_crystal', 'Awakening Altar': 'kubejs:mystical/awakening_altar',
}
for _e in ['old', 'nether', 'cold', 'rogue', 'black', 'lost', 'corrupted', 'cursed', 'magical', 'wither', 'guardian', 'witch', 'exotic', 'evil', 'undead', 'cryptic']:
    TERMS[_e.capitalize() + ' Eye'] = f'endrem:{_e}_eye'

# ---- further reading: mod pages whose mod has its own guide book end with that book's crafting recipe
#      (recipe ids from each mod's source; the two kubejs: ones are in kubejs/server_scripts/recipes/guide_book_recipes.js)
# ---- each mod's own guide: a button at the end of the entry opens it, whether or not the reader has the book
# (owner, 27 Dec: "you just click the button and it opens theirs up right from our book"). Opened by
# books-lib Guides.open; a guide we can't open gives its recipe instead (Hexerei's is a block, Tide's needs the item).
TC = 'slimeknights.tconstruct.library.client.book.TinkerBook#'
GUIDES = {   # key: (name, kind, id, icon)
    'irons':      ("the Iron's Spells guide", 'patchouli', 'irons_spellbooks:iss_guide_book', 'irons_spellbooks:iron_spell_book'),
    'ars':        ('the Worn Notebook', 'patchouli', 'ars_nouveau:worn_notebook', 'ars_nouveau:worn_notebook'),
    'bees':       ('the Big Book of Bees', 'patchouli', 'productivebees:guide', 'productivebees:guide_book'),
    'apotheosis': ('the Chronicle of Shadows', 'patchouli', 'apotheosis:apoth_chronicle', 'apotheosis:book'),
    'mystical':   ('the Mystical Agriculture guide', 'patchouli', 'mysticalagriculture:guide', 'mysticalagriculture:guide_book'),
    'mysticalbees': ('the Mystical Bees Field Guide', 'patchouli', 'mysticalbees:field_guide', 'mysticalbees:field_guide'),
    'industry':   ("the Artificer's Journal", 'patchouli', 'aof_industry:artificers_journal', 'aof_industry:artificers_journal'),
    'twilightdelight': ('the Twilight Delight guide', 'patchouli', 'twilightdelight:twilight_guide', 'twilightdelight:aurora_pie'),
    'tinkers':    ('Materials and You', 'mantle', TC + 'MATERIALS_AND_YOU', 'tconstruct:materials_and_you'),
    'smeltery':   ('Puny Smelting', 'mantle', TC + 'PUNY_SMELTING', 'tconstruct:puny_smelting'),
    'smeltery2':  ('Mighty Smelting', 'mantle', TC + 'MIGHTY_SMELTING', 'tconstruct:mighty_smelting'),
    'foundry':    ('Fantastic Foundry', 'mantle', TC + 'FANTASTIC_FOUNDRY', 'tconstruct:fantastic_foundry'),
    'create':     ("Create's Ponder scenes", 'ponder', '', 'create:wrench'),
    'dragons':    ('the Bestiary', 'bestiary', '', 'iceandfire:bestiary'),
    'animals':    ('the Animal Dictionary', 'stack_screen', 'com.github.alexthe666.alexsmobs.client.gui.GUIAnimalDictionary|alexsmobs:animal_dictionary',
                   'alexsmobs:animal_dictionary'),
    'caves':      ('the Cave Book', 'screen', 'com.github.alexmodguy.alexscaves.client.gui.book.CaveBookScreen', 'alexscaves:cave_book'),
    'bod':        ('the Book of Dragons', 'screen', 'net.magister.bookofdragons.client.gui.book.BookOfDragonsScreen', 'bookofdragons:book_of_dragons'),
    'creatures':  ('the Book of Creatures', 'static', 'com.aof.buddies.book.BookNetwork#request', 'aof_buddies:book_of_creatures'),
}
RECIPE_GUIDES = {   # guides we can only point to
    'hexerei': ('Book of Shadows', 'kubejs:guide_books/book_of_shadows'),
    'tide':    ('Fishing Journal', 'kubejs:guide_books/fishing_journal'),
}
GUIDE_FOR = {'magic/irons': 'irons', 'magic/irons2': 'irons', 'magic/irons3': 'irons', 'magic/catacombs': 'irons',
             'magic/ars': 'ars', 'magic/ars2': 'ars', 'bees/productive': 'bees', 'gear/apotheosis': 'apotheosis',
             'magic/mystical': 'mystical', 'magic/mystical2': 'mystical', 'industry/workshop': 'industry', 'food/addons': 'twilightdelight',
             'crafting/smeltery': ['smeltery', 'smeltery2', 'foundry'], 'crafting/tools': 'tinkers',
             'crafting/create': 'create', 'crafting/create2': 'create', 'travel/ships': 'create',
             'dragons/dragons': 'dragons', 'dragons/drops': 'dragons', 'dragons/forge': 'dragons', 'dragons/eggs': 'dragons',
             'dragons/bod': 'bod', 'dragons/bodroosts': 'bod', 'dragons/bodtaming': 'bod', 'dragons/bodfood': 'bod', 'dragons/bodriding': 'bod',
             'creatures/mobs': 'animals', 'realms/alexscaves': 'caves', 'creatures/bookofcreatures': 'creatures',
             'magic/hexerei': 'hexerei', 'food/tide': 'tide',
             'bees/mystical': 'mysticalbees', 'bees/crossing': 'mysticalbees', 'bees/cultivars': 'mysticalbees', 'gear/stormforged': 'mysticalbees'}
GUIDE_TEMPLATE = {"components": [   # how Patchouli's own screen shows the button page if a reader picks the classic book
    {"type": "patchouli:item", "item": "#item", "x": 50, "y": 10, "framed": True},
    {"type": "patchouli:text", "text": "#text", "x": 0, "y": 36, "max_width": 116}]}
for cat, eid, data in ENTRIES:
    ks = GUIDE_FOR.get(f'{cat}/{eid}')
    if not ks: continue
    for n, k in enumerate([ks] if isinstance(ks, str) else ks):
        if k in RECIPE_GUIDES:
            name, recipe = RECIPE_GUIDES[k]
            data['pages'].append({"type": "patchouli:crafting", "recipe": recipe, "title": "Further Reading",
                                  "text": f"The $(l){name}$() goes deeper."})
            continue
        name, kind, gid, icon = GUIDES[k]
        data['pages'].append({"type": "patchouli:aof_guide", "kind": kind, "id": gid, "name": name,
                              "item": icon, **({"title": "Further Reading"} if n == 0 else {}),
                              "text": f"{name[0].upper() + name[1:]} has everything on this, in full. You don't need the book itself to open it here."})
# ---- anchors + links: every purple word becomes a link to the page about it
def _anchor(k): return re.sub(r'[^a-z0-9_]', '_', k.split(':', 1)[1]).strip('_')
INDEX = {}
# the story boss pages come last here, so a purple eye or Crown piece still links to the page that explains it
for _guides in (False, True):   # real pages first; a guide button only answers for an item no page shows
  for cat, eid, data in sorted(ENTRIES, key=lambda e: e[1].startswith('story_')):
    used = {pg['anchor'] for pg in data['pages'] if 'anchor' in pg}
    for pg in data['pages']:
        if (pg.get('type') == 'patchouli:aof_guide') != _guides or 'anchor' in pg: continue
        keys = [x for k in ('item', 'recipe', 'recipe2') if k in pg for x in (pg[k].split(',') if k == 'item' else [pg[k]])]
        if not keys: continue
        if _guides: keys = [k for k in keys if k not in INDEX]
        if not keys: continue
        a = _anchor(keys[0])
        while a in used: a += '_2'
        used.add(a); pg['anchor'] = a
        for k in keys: INDEX.setdefault(k, (f'{cat}/{eid}', a))
        for k in keys:   # our replacement recipes still answer for the item they make
            if k.startswith('kubejs:ars_bond/'): INDEX.setdefault('irons_spellbooks:' + k.split('/')[1], (f'{cat}/{eid}', a))
def _link(m, here):
    term = m.group(1)
    if term not in TERMS and term[:-1] in TERMS: TERMS[term] = TERMS[term[:-1]]   # plurals link like the singular
    if term not in TERMS: raise SystemExit(f'no link target for purple term {term!r} in {here}')
    key = TERMS[term]
    if key.startswith('entry:'):
        target = key[6:]
        if not any(f'{c}/{e}' == target for c, e, _ in ENTRIES): raise SystemExit(f'bad entry target {target}')
        return f'$(l:{target}){term}$(/l)'
    if key not in INDEX: raise SystemExit(f'no page shows {key} (term {term!r} in {here})')
    path, a = INDEX[key]
    return f'$(l:{path}#{a}){term}$(/l)'
for cat, eid, data in ENTRIES:
    for pg in data['pages']:
        for fld in ('text',):
            if fld in pg:
                pg[fld] = re.sub(r'\$\(item\)(.*?)\$\(\)', lambda m: _link(m, f'{cat}/{eid}'), pg[fld])
                assert '$(item)' not in pg[fld]


_made = {f'{c}/{e}' for c, e, _ in ENTRIES}
for _k in HOME:
    if _k not in _made: raise SystemExit(f'ORDER names {_k}, which no entry makes')
os.makedirs(f'{ROOT}/en_us/templates', exist_ok=True)
json.dump(MIXER_TEMPLATE, open(f'{ROOT}/en_us/templates/fairytale_mixer.json', 'w'), indent=2)
json.dump(GUIDE_TEMPLATE, open(f'{ROOT}/en_us/templates/aof_guide.json', 'w'), indent=2)
for cat, eid, data in ENTRIES:
    os.makedirs(f'{ROOT}/en_us/entries/{cat}', exist_ok=True)
    json.dump(data, open(f'{ROOT}/en_us/entries/{cat}/{eid}.json', 'w'), indent=2)
# the committed book is tab-indented with a final newline; write every file that way so regenerating doesn't reformat them all
for _r, _, _ns in os.walk(ROOT):
    for _n in _ns:
        if _n.endswith('.json'):
            _p = os.path.join(_r, _n); _d = json.load(open(_p, encoding='utf-8'))
            open(_p, 'w', encoding='utf-8').write(json.dumps(_d, indent='\t', ensure_ascii=False) + '\n')
recipes = sorted({p[k] for _, _, e in ENTRIES for p in e['pages'] for k in ('recipe', 'recipe2') if k in p})
items = sorted({p['item'] for _, _, e in ENTRIES for p in e['pages'] if 'item' in p}
               | {m for _, _, e in ENTRIES for m in e.get('extra_recipe_mappings', {})} | {e['icon'] for _, _, e in ENTRIES}
               | {c[3] for c in CATS})
json.dump({'recipes': recipes, 'items': items}, open('/tmp/fbook_refs.json', 'w'))
print(len(ENTRIES), 'entries,', sum(len(e[2]['pages']) for e in ENTRIES), 'pages,', len(recipes), 'recipes,', len(items), 'items')
