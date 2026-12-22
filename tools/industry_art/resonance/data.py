"""Chapter 9's game files: blockstates, item models, loot, recipes, worldgen, tags and English text. Writes only Chapter 9's
own files and merges into the shared tag and lang files, so it can be re-run safely.
    python3 data.py            (from anywhere; writes into industry-mod/res)"""
import json, os
ROOT = os.path.normpath(os.path.join(os.path.dirname(__file__), '..', '..', '..', 'industry-mod', 'res'))
A = ROOT + '/assets/aof_industry'; D = ROOT + '/data'; M = 'aof_industry'
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'w').write(json.dumps(obj, indent=2) + '\n')

CUBES = ('resonant_slate', 'resonance_block', 'budding_resonance')
CRYSTALS = ('resonance_sliver', 'resonance_bloom', 'resonance_cluster', 'echo_bloom')
FACING = {'down': {'x': 180}, 'east': {'x': 90, 'y': 90}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'up': {}, 'west': {'x': 90, 'y': 270}}
BLOCK_DISPLAY = {  # vanilla block.json's
    "gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.5, 0.5, 0.5]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]}}

# ---- blockstates: the cube blocks turn at random so walls of them don't show a repeat; crystals face the way they grew
for n in CUBES:
    w(f'{A}/blockstates/{n}.json', {"variants": {"": [dict({"model": f"{M}:block/{n}"}, **({"y": y} if y else {})) for y in (0, 90, 180, 270)]}})
    w(f'{A}/models/item/{n}.json', {"parent": f"{M}:block/{n}"})
DRAIN = {0: '', 1: '_dim', 2: '_dark'}   # how far an Extractor has drawn a crystal (owner, 22 Dec)
for n in CRYSTALS[:3]:
    w(f'{A}/blockstates/{n}.json', {"variants": {f"drain={d},facing={f}": dict({"model": f"{M}:block/{n}{k}"}, **r)
                                                 for f, r in FACING.items() for d, k in DRAIN.items()}})
w(f'{A}/blockstates/echo_bloom.json', {"variants": {f"facing={f}": dict({"model": f"{M}:block/echo_bloom"}, **r) for f, r in FACING.items()}})
for n in CRYSTALS[:3]:
    w(f'{A}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:block/{n}"}})
w(f'{A}/models/item/echo_bloom.json', {"parent": f"{M}:block/echo_bloom", "display": BLOCK_DISPLAY})

# ---- items (the compass's needle frames and the worn spectacles sit in subfolders: they're models, not items)
for n in ('resonance_shard', 'resonant_heart'):
    w(f'{A}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{n}"}})
for k in range(32):
    w(f'{A}/models/item/compass_frames/resonance_compass_{k:02d}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/resonance_compass_{k:02d}"}})
over = [{"predicate": {"angle": 0.0}, "model": f"{M}:item/resonance_compass"}]
over += [{"predicate": {"angle": round(0.015625 + 0.03125 * j, 6)}, "model": f"{M}:item/compass_frames/resonance_compass_{(17 + j) % 32:02d}"} for j in range(31)]
over += [{"predicate": {"angle": 0.984375}, "model": f"{M}:item/resonance_compass"}]
w(f'{A}/models/item/resonance_compass.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/resonance_compass_16"}, "overrides": over})
# the spectacles: the flat icon everywhere but on your head, where the worn glasses are drawn (forge's separate transforms)
w(f'{A}/models/item/inspectors_spectacles.json', {"loader": "forge:separate_transforms", "gui_light": "front",
  "base": {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/inspectors_spectacles"}},
  "perspectives": {"head": {"parent": f"{M}:item/worn/inspectors_spectacles"}}})

# ---- loot
def silk(name):
    return {"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}
def table(entries): return {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": entries, "conditions": [{"condition": "minecraft:survives_explosion"}]}] if entries else []}
for n in ('resonant_slate', 'resonance_block'):
    w(f'{D}/{M}/loot_tables/blocks/{n}.json', table([{"type": "minecraft:item", "name": f"{M}:{n}"}]))
w(f'{D}/{M}/loot_tables/blocks/budding_resonance.json', {"type": "minecraft:block", "pools": []})   # never drops, as budding amethyst
for n in ('resonance_sliver', 'resonance_bloom'):
    w(f'{D}/{M}/loot_tables/blocks/{n}.json', table([{"type": "minecraft:item", "name": f"{M}:{n}", "conditions": [silk(n)]}]))
w(f'{D}/{M}/loot_tables/blocks/resonance_cluster.json', {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [
    {"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": f"{M}:resonance_cluster", "conditions": [silk('')]},
        {"type": "minecraft:item", "name": f"{M}:resonance_shard", "conditions": [{"condition": "minecraft:match_tool", "predicate": {"tag": "minecraft:cluster_max_harvestables"}}],
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 4}},
                       {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"}]},
        {"type": "minecraft:item", "name": f"{M}:resonance_shard", "functions": [{"function": "minecraft:explosion_decay"}]}]}]}]})
w(f'{D}/{M}/loot_tables/blocks/echo_bloom.json', table([{"type": "minecraft:item", "name": f"{M}:resonant_heart"}]))

# ---- recipes
w(f'{D}/{M}/recipes/resonance_compass.json', {"type": "minecraft:crafting_shapeless", "category": "equipment",
  "ingredients": [{"item": "minecraft:compass"}, {"item": f"{M}:moonsilver_ingot"}, {"item": "minecraft:amethyst_shard"}],
  "result": {"item": f"{M}:resonance_compass"}})
w(f'{D}/{M}/recipes/inspectors_spectacles.json', {"type": "minecraft:crafting_shaped", "category": "equipment",
  "pattern": ["W W", "SWS"], "key": {"W": {"item": f"{M}:moonsilver_wire"}, "S": {"item": f"{M}:resonance_shard"}},
  "result": {"item": f"{M}:inspectors_spectacles"}})
w(f'{D}/{M}/recipes/resonance_block.json', {"type": "minecraft:crafting_shaped", "category": "building",
  "pattern": ["SS", "SS"], "key": {"S": {"item": f"{M}:resonance_shard"}}, "result": {"item": f"{M}:resonance_block"}})

# ---- worldgen: vanilla's geode with our blocks; cracks are rarer than in amethyst geodes so pockets stay hidden for the compass
st = lambda n: {"type": "minecraft:simple_state_provider", "state": {"Name": n}}
bud = lambda n: {"Name": f"{M}:{n}", "Properties": {"facing": "up", "waterlogged": "false"}}
w(f'{D}/{M}/worldgen/configured_feature/resonance_pocket.json', {"type": f"{M}:resonance_pocket", "config": {
  "blocks": {"filling_provider": st("minecraft:air"), "inner_layer_provider": st(f"{M}:resonance_block"),
             "alternate_inner_layer_provider": st(f"{M}:budding_resonance"), "middle_layer_provider": st(f"{M}:resonant_slate"),
             "outer_layer_provider": st(f"{M}:resonant_slate"),
             "inner_placements": [bud("resonance_sliver"), bud("resonance_bloom"), bud("resonance_cluster")],
             "cannot_replace": "#minecraft:features_cannot_replace", "invalid_blocks": "#minecraft:geode_invalid_blocks"},
  "layers": {"filling": 1.7, "inner_layer": 2.2, "middle_layer": 3.0, "outer_layer": 4.0},
  "crack": {"generate_crack_chance": 0.3, "base_crack_size": 2.0, "crack_point_offset": 2},
  "use_potential_placements_chance": 0.35, "use_alternate_layer0_chance": 0.1, "placements_require_layer0_alternate": True,
  "outer_wall_distance": {"type": "minecraft:uniform", "value": {"min_inclusive": 4, "max_inclusive": 6}},
  "distribution_points": {"type": "minecraft:uniform", "value": {"min_inclusive": 3, "max_inclusive": 4}},
  "point_offset": {"type": "minecraft:uniform", "value": {"min_inclusive": 1, "max_inclusive": 2}},
  "min_gen_offset": -16, "max_gen_offset": 16, "noise_multiplier": 0.05, "invalid_blocks_threshold": 1}})
# how rare pockets are is in the server config (resonance.pocketRarity), so the placement here runs once per chunk
w(f'{D}/{M}/worldgen/placed_feature/resonance_pocket.json', {"feature": f"{M}:resonance_pocket", "placement": [
  {"type": "minecraft:in_square"},
  {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": -50}, "max_inclusive": {"absolute": 20}}},
  {"type": "minecraft:biome"}]})
w(f'{D}/{M}/forge/biome_modifier/add_resonance_pockets.json', {"type": "forge:add_features", "biomes": "#minecraft:is_overworld",
  "features": [f"{M}:resonance_pocket"], "step": "local_modifications"})

# ---- tags (merged)
def tag(path, values):
    f = f'{D}/{path}.json'
    t = json.load(open(f)) if os.path.exists(f) else {"replace": False, "values": []}
    for v in values:
        if v not in t["values"]: t["values"].append(v)
    w(f, t)
tag('minecraft/tags/blocks/mineable/pickaxe', [f"{M}:{n}" for n in CUBES + CRYSTALS])

# ---- English (merged; keys in the order they're added)
LANG = {
  "block.aof_industry.resonant_slate": "Resonant Slate",
  "block.aof_industry.resonance_block": "Block of Resonance",
  "block.aof_industry.budding_resonance": "Budding Resonance",
  "block.aof_industry.resonance_sliver": "Resonance Sliver",
  "block.aof_industry.resonance_bloom": "Resonance Bloom",
  "block.aof_industry.resonance_cluster": "Resonance Cluster",
  "block.aof_industry.echo_bloom": "Echo Bloom",
  "item.aof_industry.resonance_shard": "Resonance Shard",
  "item.aof_industry.resonant_heart": "Resonant Heart",
  "item.aof_industry.resonance_compass": "Resonance Compass",
  "item.aof_industry.resonance_compass.tip": "Points to the nearest Resonance pocket within %s chunks, and hums faster as you get close.",
  "item.aof_industry.resonance_compass.none": "No pocket in reach. The needle wanders.",
  "item.aof_industry.resonance_compass.near": "A pocket is in reach.",
  "item.aof_industry.inspectors_spectacles": "Inspector's Spectacles",
  "item.aof_industry.inspectors_spectacles.tip": "Wear them to see what your Assembler reaches, which way belts and arms carry, and how a machine is doing.",
  "spectacles.aof_industry.stone.ripe": "Ripe clusters: %s",
  "spectacles.aof_industry.stone.growing": "Still growing: %s",
  "spectacles.aof_industry.stone.pace": "A face grows one stage in %s on average",
  "spectacles.aof_industry.stone.stopped": "Crystal growth is switched off on this server",
  "spectacles.aof_industry.crystal.holds": "Holds about %s mB of Raw Resonance",
  "spectacles.aof_industry.crystal.drained": "Drained. It holds nothing more",
  "spectacles.aof_industry.assembler": "Reaches %s storage blocks and %s machines",
  "spectacles.aof_industry.fuel": "Fuel: %s seconds of burning",
  "spectacles.aof_industry.makes": "Can make %s more with this fuel",
}
f = f'{A}/lang/en_us.json'; lang = json.load(open(f)); lang.update(LANG)
open(f, 'w').write(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
print('ok')

# ======== Chapter 10: Raw Resonance, the Extractor, the three-block Attuner, Cells (redesigned with the owner, 22 Dec) ========
FACE_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
w(f'{A}/blockstates/resonance_extractor.json', {"multipart":
    [{"when": {"facing": f}, "apply": dict({"model": f"{M}:block/resonance_extractor"}, **({"y": y} if y else {}))} for f, y in FACE_Y.items()] +
    [{"when": {"level": str(n)}, "apply": {"model": f"{M}:block/resonance_extractor_level_{n}"}} for n in range(1, 9)]})
w(f'{A}/blockstates/resonance_attuner.json', {"variants": {"": {"model": f"{M}:block/resonance_attuner_basin"}}})
w(f'{A}/blockstates/resonance_attuner_column.json', {"variants": {"": {"model": f"{M}:block/resonance_attuner_column"}}})
w(f'{A}/blockstates/resonance_attuner_crown.json', {"variants": {"": {"model": f"{M}:block/resonance_attuner_crown"}}})
w(f'{A}/blockstates/resonance_cell.json', {"multipart": [{"apply": {"model": f"{M}:block/resonance_cell"}}] +
                                           [{"when": {"level": str(n)}, "apply": {"model": f"{M}:block/resonance_cell_level_{n}"}} for n in range(1, 9)]})
w(f'{A}/blockstates/raw_resonance.json', {"variants": {"": {"model": f"{M}:block/raw_resonance"}}})
w(f'{A}/models/block/raw_resonance.json', {"textures": {"particle": f"{M}:block/raw_resonance_still"}})
def merged(item, parts):   # an item model made of block models' elements, so the inventory shows the moving parts too
    els, tex = [], {}
    for p in parts:
        m = json.load(open(f'{A}/models/block/{p}.json')); els += m["elements"]; tex.update(m["textures"])
    w(f'{A}/models/item/{item}.json', {"parent": "minecraft:block/block", "textures": tex, "elements": els, "display": BLOCK_DISPLAY})
merged('resonance_extractor', ['resonance_extractor', 'resonance_extractor_level_3'])
merged('resonance_attuner', ['resonance_attuner_basin'])
merged('resonance_attuner_column', ['resonance_attuner_column', 'resonance_attuner_ring'])
merged('resonance_attuner_crown', ['resonance_attuner_crown', 'resonance_attuner_crystal'])
w(f'{A}/models/item/resonance_cell.json', {"parent": f"{M}:block/resonance_cell", "display": BLOCK_DISPLAY})
w(f'{A}/models/item/raw_resonance_bucket.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/raw_resonance_bucket"}})

def keep(name, ops):   # the block drops itself with what it held
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:survives_explosion"}],
            "entries": [{"type": "minecraft:item", "name": f"{M}:{name}", "functions": [{"function": "minecraft:copy_nbt", "source": "block_entity",
            "ops": [{"source": o, "target": f"BlockEntityTag.{o}", "op": "replace"} for o in ops]}]}]}]}
w(f'{D}/{M}/loot_tables/blocks/resonance_extractor.json', keep('resonance_extractor', ["Tank"]))
for n in ('resonance_attuner_column', 'resonance_attuner_crown'): w(f'{D}/{M}/loot_tables/blocks/{n}.json', table([{"type": "minecraft:item", "name": f"{M}:{n}"}]))
w(f'{D}/{M}/loot_tables/blocks/resonance_attuner.json', keep('resonance_attuner', ["Tank", "Buffer"]))
w(f'{D}/{M}/loot_tables/blocks/resonance_cell.json', keep('resonance_cell', ["Resonance"]))

# recipes shaped like what they make (owner, 22 Dec: "it should closely resemble the item it's making")
I = lambda i: {"item": i}
w(f'{D}/{M}/recipes/resonance_extractor.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["B B", "GSG", "PPP"],
  "key": {"B": I(f"{M}:emberbrass_ingot"), "G": I("minecraft:glass"), "S": I(f"{M}:resonance_shard"), "P": I(f"{M}:iron_plate")},
  "result": {"item": f"{M}:resonance_extractor"}})                                   # the fork's tines, the glass belly, the iron drum
w(f'{D}/{M}/recipes/resonance_attuner.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["P P", "P P", "BPB"],
  "key": {"P": I(f"{M}:iron_plate"), "B": I(f"{M}:emberbrass_ingot")}, "result": {"item": f"{M}:resonance_attuner"}})   # an iron tub on brass feet
w(f'{D}/{M}/recipes/resonance_attuner_column.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" G ", "BGB", " G "],
  "key": {"G": I("minecraft:glass"), "B": I(f"{M}:emberbrass_ingot")}, "result": {"item": f"{M}:resonance_attuner_column"}})   # a glass column in a brass ring
w(f'{D}/{M}/recipes/resonance_attuner_crown.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["B B", " R ", "PBP"],
  "key": {"B": I(f"{M}:emberbrass_ingot"), "R": I(f"{M}:resonance_block"), "P": I(f"{M}:iron_plate")},
  "result": {"item": f"{M}:resonance_attuner_crown"}})                             # brass prongs round a crystal
w(f'{D}/{M}/recipes/resonance_cell.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PBP", "GSG", "PBP"],
  "key": {"P": I(f"{M}:iron_plate"), "B": I(f"{M}:emberbrass_ingot"), "G": I("minecraft:glass"), "S": I(f"{M}:resonance_shard")},
  "result": {"item": f"{M}:resonance_cell"}})
tag('minecraft/tags/blocks/mineable/pickaxe', [f"{M}:resonance_extractor", f"{M}:resonance_attuner", f"{M}:resonance_attuner_column",
                                                f"{M}:resonance_attuner_crown", f"{M}:resonance_cell"])
w(f'{D}/forge/tags/fluids/raw_resonance.json', {"replace": False, "values": [f"{M}:raw_resonance", f"{M}:flowing_raw_resonance"]})

LANG10 = {
  "fluid.aof_industry.raw_resonance": "Raw Resonance",
  "block.aof_industry.raw_resonance": "Raw Resonance",
  "item.aof_industry.raw_resonance_bucket": "Bucket of Raw Resonance",
  "block.aof_industry.resonance_extractor": "Resonance Extractor",
  "block.aof_industry.resonance_extractor.drawing": "Drawing from %1$s crystals: %2$s / %3$s mB",
  "block.aof_industry.resonance_extractor.no_crystals": "No crystals with energy left within reach: %2$s / %3$s mB",
  "block.aof_industry.resonance_extractor.full": "Full: %2$s / %3$s mB. Take it with a bucket, or break it to carry it home",
  "block.aof_industry.resonance_attuner": "Resonance Attuner",
  "block.aof_industry.resonance_attuner_column": "Attuner Column",
  "block.aof_industry.resonance_attuner_crown": "Attuner Crown",
  "block.aof_industry.resonance_attuner.status": "Raw Resonance %1$s / %2$s mB, %3$s Resonance waiting, %4$s",
  "block.aof_industry.resonance_attuner.unbuilt": "Needs an Attuner Column on top and an Attuner Crown on that. Raw Resonance %1$s / %2$s mB",
  "block.aof_industry.resonance_attuner.no_basin": "Stack this on a Resonance Attuner: Attuner, then Column, then Crown",
  "block.aof_industry.resonance_attuner.no_cell": "no Cell with room in reach",
  "block.aof_industry.resonance_attuner.to_cell": "sending to a Cell",
  "block.aof_industry.resonance_cell": "Resonance Cell",
  "block.aof_industry.resonance_cell.holds": "%s / %s Resonance",
}
f = f'{A}/lang/en_us.json'; lang = json.load(open(f)); lang.update(LANG10)
for k in [k for k in lang if k.startswith("block.aof_industry.resonance_extractor.") and k not in LANG10]: del lang[k]   # the fuel-and-tap Extractor's lines
open(f, 'w').write(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
print('ch10 ok')
