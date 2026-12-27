"""Chapter 12's game files: the Rune Core's art (models.py, items.py and the floor circle), blockstates, item models, loot,
recipes (crafting and Rune Table rituals), tags and English text. Writes only Chapter 12's own files and merges into the shared
tag and lang files, so it can be re-run safely.
    python3 data.py            (from anywhere; writes into industry-mod/res)"""
import json, os, subprocess, sys
import numpy as np
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(H, '..', '..', '..', 'industry-mod', 'res'))
A = ROOT + '/assets/aof_industry'; D = ROOT + '/data'; M = 'aof_industry'
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'w').write(json.dumps(obj, indent=2) + '\n')
def tag(path, values):
    f = f'{D}/{path}.json'
    t = json.load(open(f)) if os.path.exists(f) else {"replace": False, "values": []}
    for v in values:
        if v not in t["values"]: t["values"].append(v)
    w(f, t)

# ---- art: models and the shared atlas, gem icons, the floor circle (asleep and lit)
subprocess.run([sys.executable, H + '/models.py', A, '--game'], check=True)
subprocess.run([sys.executable, H + '/items.py', A], check=True)
sys.argv = [sys.argv[0]]; sys.path.insert(0, H); import preview
for lit in (False, True):
    Image.fromarray(preview.floor_tex(lit).astype(np.uint8)).save(f'{A}/textures/block/core_floor{"_lit" if lit else ""}.png')
# the wisp floats inside each lantern's glass, so it is part of the lantern's model
wisp = json.load(open(f'{A}/models/block/wisp.json'))
for part, dy in (('wisp_lantern', -3), ('wisp_lantern_hanging', -1)):
    m = json.load(open(f'{A}/models/block/{part}.json'))
    for e in wisp["elements"]:
        e = json.loads(json.dumps(e)); e["from"][1] += dy; e["to"][1] += dy; m["elements"].append(e)
    w(f'{A}/models/block/{part}.json', m)
os.remove(f'{A}/models/block/wisp.json')

BLOCK_DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.5, 0.5, 0.5]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]}}

# ---- blocks
w(f'{A}/blockstates/core_flagstone.json', {"variants": {"": {"model": f"{M}:block/core_flagstone"}}})
w(f'{A}/blockstates/rune_core.json', {"variants": {"awake=false": {"model": f"{M}:block/rune_core"}, "awake=true": {"model": f"{M}:block/rune_core_lit"}}})
w(f'{A}/blockstates/core_pylon.json', {"variants": {"lit=false": {"model": f"{M}:block/core_pylon"}, "lit=true": {"model": f"{M}:block/core_pylon_lit"}}})
w(f'{A}/blockstates/wisp_lantern.json', {"variants": {"hanging=false": {"model": f"{M}:block/wisp_lantern"}, "hanging=true": {"model": f"{M}:block/wisp_lantern_hanging"}}})
# the Core's item shows its crystal resting in the crown, as it sits asleep
core = json.load(open(f'{A}/models/block/rune_core.json')); crys = json.load(open(f'{A}/models/block/core_crystal.json'))
for e in crys["elements"]:
    e = json.loads(json.dumps(e)); s = 0.55
    e["from"] = [8 + (e["from"][0] - 8) * s, 17 + (e["from"][1] - 8) * s, 8 + (e["from"][2] - 8) * s]
    e["to"] = [8 + (e["to"][0] - 8) * s, 17 + (e["to"][1] - 8) * s, 8 + (e["to"][2] - 8) * s]
    e["from"] = [round(v, 3) for v in e["from"]]; e["to"] = [round(v, 3) for v in e["to"]]
    core["elements"].append(e)
core.pop("render_type", None); core["display"] = BLOCK_DISPLAY
w(f'{A}/models/item/rune_core.json', core)
for n in ('core_flagstone', 'core_pylon', 'wisp_lantern'):
    w(f'{A}/models/item/{n}.json', {"parent": f"{M}:block/{n}", "display": BLOCK_DISPLAY})
for n in ('rough_gem', 'cut_gem', 'polished_gem', 'radiant_gem'):
    w(f'{A}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{n}"}})
for n in ('core_flagstone', 'rune_core', 'core_pylon', 'wisp_lantern'):
    w(f'{D}/{M}/loot_tables/blocks/{n}.json', {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
      "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{M}:{n}"}]}]})
tag('minecraft/tags/blocks/mineable/pickaxe', [f"{M}:core_flagstone", f"{M}:rune_core", f"{M}:core_pylon", f"{M}:wisp_lantern"])
tag(f'{M}/tags/blocks/assembler_storage', [f"{M}:rune_core"])          # the Assembler finds the Core when it touches it

# ---- crafting, shaped like what it makes (owner, 22 Dec)
I = lambda i: {"item": i}
w(f'{D}/{M}/recipes/core_flagstone.json', {"type": "minecraft:crafting_shaped", "category": "building", "pattern": ["DND", "DDD"],
  "key": {"D": I("minecraft:polished_deepslate"), "N": I(f"{M}:moonsilver_nugget")}, "result": {"item": f"{M}:core_flagstone", "count": 6}})   # a slab row with a silver inlay
w(f'{D}/{M}/recipes/core_pylon.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["B B", "DRD", "DDD"],
  "key": {"B": I(f"{M}:emberbrass_ingot"), "R": I(f"{M}:runesteel_ingot"), "D": I("minecraft:polished_deepslate")},
  "result": {"item": f"{M}:core_pylon"}})                                          # brass prongs over a stone post bound in Runesteel
w(f'{D}/{M}/recipes/wisp_lantern.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" B ", "GSG", " R "],
  "key": {"B": I(f"{M}:emberbrass_ingot"), "G": I("minecraft:purple_stained_glass_pane"), "S": I(f"{M}:resonance_shard"), "R": I(f"{M}:runesteel_ingot")},
  "result": {"item": f"{M}:wisp_lantern", "count": 2}})                            # a cap, violet glass round a shard, a Runesteel base

# ---- rituals on the Rune Table
def ritual(name, centre, pedestals, resonance, result, count=1):
    w(f'{D}/{M}/recipes/rune_ritual/{name}.json', {"type": f"{M}:rune_ritual", "centre": I(centre), "pedestals": [I(p) for p in pedestals],
      "resonance": resonance, "result": dict({"item": result}, **({"count": count} if count > 1 else {}))})
ritual('rune_core', f"{M}:resonance_block", [f"{M}:runesteel_ingot", "minecraft:ender_eye", f"{M}:runesteel_ingot", "minecraft:ender_eye"], 10000, f"{M}:rune_core")
# the gems (owner, 22 Dec): each grade is the one before on the table, so the gem keeps everything it holds
ritual('rough_gem', f"{M}:emberbrass_ingot", [f"{M}:resonance_shard"] * 4, 2000, f"{M}:rough_gem")
ritual('cut_gem', f"{M}:rough_gem", [f"{M}:moonsilver_ingot", f"{M}:resonance_shard", f"{M}:moonsilver_ingot", f"{M}:resonance_shard"], 4000, f"{M}:cut_gem")
ritual('polished_gem', f"{M}:cut_gem", [f"{M}:resonance_block", f"{M}:moonsilver_ingot", f"{M}:resonance_block", f"{M}:moonsilver_ingot"], 8000, f"{M}:polished_gem")
ritual('radiant_gem', f"{M}:polished_gem", ["minecraft:echo_shard", f"{M}:resonance_block", "minecraft:echo_shard", f"{M}:resonance_block"], 16000, f"{M}:radiant_gem")

LANG12 = {
  "block.aof_industry.core_flagstone": "Core Flagstone",
  "block.aof_industry.rune_core": "Rune Core",
  "block.aof_industry.core_pylon": "Core Pylon",
  "block.aof_industry.wisp_lantern": "Wisp Lantern",
  "block.aof_industry.rune_core.no_floor": "The Rune Core needs a 5 by 5 floor of Core Flagstone under it",
  "block.aof_industry.rune_core.no_pylons": "The Rune Core needs a Core Pylon on the floor at each of the four corners",
  "block.aof_industry.rune_core.asleep": "The Rune Core is whole: strike it with a hammer to wake it",
  "block.aof_industry.rune_core.unloaded": "Moved %s items into the Rune Core",
  "block.aof_industry.rune_core.unloaded_some": "Moved %s items into the Rune Core; %s didn't fit",
  "block.aof_industry.rune_core.kept": "The Rune Core will use this storage but leave its items where they are",
  "block.aof_industry.rune_core.joined": "The Rune Core will move this storage's items into its gems over time",
  "item.aof_industry.rough_gem": "Rough Gem",
  "item.aof_industry.cut_gem": "Cut Gem",
  "item.aof_industry.polished_gem": "Polished Gem",
  "item.aof_industry.radiant_gem": "Radiant Gem",
  "item.aof_industry.gem.holds": "Holds %1$s of %2$s items, %3$s of %4$s kinds",
  "item.aof_industry.gem.tip": "Set it on a Core Pylon to store items in the Rune Core; upgrade it at the Rune Table and it keeps what it holds",
  "gui.aof_industry.core.storage": "Storage",
  "gui.aof_industry.core.craft": "Craft",
  "gui.aof_industry.core.craft_tip": "Click to open it in the Craft tab",
  "block.aof_industry.rune_core.no_assembler": "Place an Assembler in the Rune Core's range to craft from here",
  "gui.aof_industry.core.crafting": "Crafting",
  "gui.aof_industry.core.search": "Search",
  "gui.aof_industry.core.stored": "%s stored",
  "gui.aof_industry.core.gems": "Gems hold %1$s of %2$s items, %3$s of %4$s kinds",
  "gui.aof_industry.core.sort.count": "Sort by count",
  "gui.aof_industry.core.sort.name": "Sort by name",
  "gui.aof_industry.core.sort.mod": "Sort by mod",
  "gui.aof_industry.core.down": "Largest or A first",
  "gui.aof_industry.core.up": "Smallest or Z first",
  "gui.aof_industry.core.view.all": "Show everything",
  "gui.aof_industry.core.view.blocks": "Show blocks only",
  "gui.aof_industry.core.view.items": "Show items only",
  "gui.aof_industry.core.size.0": "Size: small",
  "gui.aof_industry.core.size.1": "Size: medium, with a crafting grid",
  "gui.aof_industry.core.size.2": "Size: tall",
}
f = f'{A}/lang/en_us.json'; lang = json.load(open(f)); lang.update(LANG12)
open(f, 'w').write(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
print('ch12 ok')
