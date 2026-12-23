"""Chapter 14's game files: the Arcane Quarry's blocks (machine.py), the tanks (tanks/models.py), liquid experience (tanks/fluid.py),
their blockstates, item models, loot, recipes, tags and English text. Writes only Chapter 14's own files and merges into the shared
tag and lang files, so it can be re-run safely.
    python3 data.py            (from anywhere; writes into industry-mod/res)"""
import colorsys, json, os, subprocess, sys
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

# ---- art
subprocess.run([sys.executable, H + '/machine.py', A], check=True)
subprocess.run([sys.executable, H + '/../tanks/models.py', A], check=True)
subprocess.run([sys.executable, H + '/../tanks/fluid.py', A], check=True)
# the bucket: the Raw Resonance bucket's liquid turned to experience green (same pixels, new hue)
b = Image.open(f'{A}/textures/item/raw_resonance_bucket.png').convert('RGBA'); px = b.load()
for y in range(b.height):
    for x in range(b.width):
        r, g, bl, a = px[x, y]
        if a == 0: continue
        h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, bl / 255)
        if s > .25 and .62 < h < .92:                                              # the purple liquid
            nr, ng, nb = colorsys.hls_to_rgb(.25, l * .82, min(1, s * 1.5 + .2))
            px[x, y] = (int(nr * 255), int(ng * 255), int(nb * 255), a)
b.save(f'{A}/textures/item/liquid_experience_bucket.png')

BLOCK_DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.5, 0.5, 0.5]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]}}
TALL_DISPLAY = json.loads(json.dumps(BLOCK_DISPLAY)); TALL_DISPLAY["gui"] = {"rotation": [30, 225, 0], "translation": [0, -3, 0], "scale": [0.4, 0.4, 0.4]}

# ---- blockstates
Y = {"north": 0, "east": 90, "south": 180, "west": 270}
w(f'{A}/blockstates/quarry_controller.json', {"variants": {f"facing={f},lit={str(l).lower()}": dict({"model": f"{M}:block/quarry_controller{'_lit' if l else ''}"}, **({"y": y} if y else {}))
                                                            for f, y in Y.items() for l in (False, True)}})
ROT = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180}, "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
w(f'{A}/blockstates/quarry_pillar.json', {"variants": {f"facing={f},lit={str(l).lower()}": dict({"model": f"{M}:block/quarry_pillar{'_lit' if l else ''}"}, **r)
                                                        for f, r in ROT.items() for l in (False, True)}})
for n in ('copper_tank', 'emberbrass_tank', 'moonsilver_tank'):
    w(f'{A}/blockstates/{n}.json', {"variants": {"": {"model": f"{M}:block/{n}"}}})
w(f'{A}/blockstates/liquid_experience.json', {"variants": {"": {"model": f"{M}:block/liquid_experience"}}})
w(f'{A}/models/block/liquid_experience.json', {"textures": {"particle": f"{M}:block/liquid_experience_still"}})

# ---- item models
w(f'{A}/models/item/quarry_controller.json', {"parent": f"{M}:block/quarry_controller", "display": BLOCK_DISPLAY})
w(f'{A}/models/item/quarry_pillar.json', {"parent": f"{M}:block/quarry_pillar", "display": TALL_DISPLAY})
for n in ('copper_tank', 'emberbrass_tank', 'moonsilver_tank'): w(f'{A}/models/item/{n}.json', {"parent": f"{M}:block/{n}", "display": BLOCK_DISPLAY})
w(f'{A}/models/item/liquid_experience_bucket.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/liquid_experience_bucket"}})

# ---- loot: tanks keep their liquid and their Wisdom Sigil
def simple(n): return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{M}:{n}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]}
for n in ('quarry_controller', 'quarry_pillar'): w(f'{D}/{M}/loot_tables/blocks/{n}.json', simple(n))
for n in ('copper_tank', 'emberbrass_tank', 'moonsilver_tank'):
    t = simple(n); t["pools"][0]["entries"][0]["functions"] = [{"function": "minecraft:copy_nbt", "source": "block_entity",
        "ops": [{"source": "TankFluid", "target": "BlockEntityTag.TankFluid", "op": "replace"}, {"source": "Wisdom", "target": "BlockEntityTag.Wisdom", "op": "replace"}]}]
    w(f'{D}/{M}/loot_tables/blocks/{n}.json', t)

# ---- tags
tag('minecraft/tags/blocks/mineable/pickaxe', [f"{M}:quarry_controller", f"{M}:quarry_pillar", f"{M}:copper_tank", f"{M}:emberbrass_tank", f"{M}:moonsilver_tank"])
tag('forge/tags/fluids/experience', [f"{M}:liquid_experience", f"{M}:flowing_liquid_experience"])

# ---- recipes (shaped like what they make)
def shaped(name, pattern, key, result, count=1, kind="minecraft:crafting_shaped"):
    w(f'{D}/{M}/recipes/{name}.json', {"type": kind, "category": "misc", "pattern": pattern,
        "key": {k: ({"tag": v[1:]} if v.startswith('#') else {"item": v}) for k, v in key.items()}, "result": {"item": result, "count": count}})
# the controller: a steel-plated machine with a pickaxe on top, a blast furnace for its fire window, gears at its sides
shaped('quarry_controller', ["SPS", "GFG", "SRS"], {"S": f"{M}:steel_plate", "P": "minecraft:diamond_pickaxe", "G": f"{M}:emberbrass_gear",
       "F": "minecraft:blast_furnace", "R": f"{M}:resonance_shard"}, f"{M}:quarry_controller")
# a pillar: the emitter's shard on top, a steel head, a stone base (two at a time; the Quarry needs four)
shaped('quarry_pillar', [" R ", "PSP", "BBB"], {"R": f"{M}:resonance_shard", "P": f"{M}:steel_plate", "S": f"{M}:steel_ingot", "B": "minecraft:smooth_stone"},
       f"{M}:quarry_pillar", 2)
# tanks: glass held by four bars of metal; the next tier wraps the last one (keeping what it holds)
shaped('copper_tank', [" C ", "CGC", " C "], {"C": "minecraft:copper_ingot", "G": "minecraft:glass"}, f"{M}:copper_tank")
shaped('emberbrass_tank', [" E ", "ETE", " E "], {"E": f"{M}:emberbrass_ingot", "T": f"{M}:copper_tank"}, f"{M}:emberbrass_tank", kind=f"{M}:tier_upgrade")
shaped('moonsilver_tank', [" M ", "MTM", " M "], {"M": f"{M}:moonsilver_ingot", "T": f"{M}:emberbrass_tank"}, f"{M}:moonsilver_tank", kind=f"{M}:tier_upgrade")

# ---- English
LANG14 = {
  "block.aof_industry.quarry_controller": "Quarry Controller",
  "block.aof_industry.quarry_pillar": "Quarry Pillar",
  "block.aof_industry.copper_tank": "Copper Tank",
  "block.aof_industry.emberbrass_tank": "Emberbrass Tank",
  "block.aof_industry.moonsilver_tank": "Moonsilver Tank",
  "block.aof_industry.liquid_experience": "Liquid Experience",
  "fluid.aof_industry.liquid_experience": "Liquid Experience",
  "fluid_type.aof_industry.liquid_experience": "Liquid Experience",
  "item.aof_industry.liquid_experience_bucket": "Bucket of Liquid Experience",
  "item.aof_industry.wisdom_sigil": "Wisdom Sigil",
  "item.aof_industry.wisdom_sigil.tip": "Goes on a tank: experience from machines, the Quarry and orbs nearby flows into it as liquid",
  "machine.aof_industry.sigil.on_tank": "The Wisdom Sigil goes on a tank",
  "machine.aof_industry.sigil.on_machine": "Only the Wisdom Sigil goes on a tank",
  "tooltip.aof_industry.tank.empty": "Empty (holds %s buckets of any one liquid)",
  "tooltip.aof_industry.tank.holds": "%s: %s / %s mB",
  "tooltip.aof_industry.tank.levels": "About %s levels of experience",
  "tooltip.aof_industry.tank.jade_levels": "Experience: about %s levels (%s points)",
  "tooltip.aof_industry.tank.wisdom": "Wisdom Sigil: draws in experience nearby",
  "screen.aof_industry.quarry.width": "Width",
  "screen.aof_industry.quarry.length": "Length",
  "screen.aof_industry.quarry.depth": "Depth",
  "screen.aof_industry.quarry.bedrock": "Bedrock",
  "screen.aof_industry.quarry.pickaxe": "Pickaxe",
  "screen.aof_industry.quarry.upgrades": "Upgrades",
  "screen.aof_industry.quarry.filter": "Filter",
  "screen.aof_industry.quarry.back": "Back",
  "screen.aof_industry.quarry.show": "Show area",
  "screen.aof_industry.quarry.start": "Start",
  "screen.aof_industry.quarry.stop": "Stop",
  "screen.aof_industry.quarry.to_bedrock": "to bedrock",
  "screen.aof_industry.quarry.deep": "%s deep",
  "screen.aof_industry.quarry.showing": "The area is showing in the world",
  "screen.aof_industry.quarry.pillars": "Pillars placed: %s of 4",
  "screen.aof_industry.quarry.filter_title": "Filter: throw these away",
  "screen.aof_industry.quarry.anything_else": "Anything else: drop it here",
  "screen.aof_industry.quarry.common.stone": "Stone",
  "screen.aof_industry.quarry.common.deepslate": "Deepslate",
  "screen.aof_industry.quarry.common.dirt": "Dirt",
  "screen.aof_industry.quarry.common.gravel": "Gravel",
  "screen.aof_industry.quarry.common.andesite": "Andesite",
  "screen.aof_industry.quarry.common.tuff": "Tuff",
  "screen.aof_industry.quarry.common.netherrack": "Netherrack",
  "screen.aof_industry.quarry.common.sand": "Sand",
  "screen.aof_industry.quarry.status.ready": "Ready: %s x %s, %s",
  "screen.aof_industry.quarry.status.no_pillar": "Place it against a Quarry Pillar",
  "screen.aof_industry.quarry.status.pillars": "Place the pillars: %s of 4",
  "screen.aof_industry.quarry.status.no_pick": "Give it a pickaxe",
  "screen.aof_industry.quarry.status.pick_worn": "Its pickaxe needs mending",
  "screen.aof_industry.quarry.status.no_power": "Waiting for Resonance from a Cell",
  "screen.aof_industry.quarry.status.full": "Full: nowhere to put what it digs",
  "screen.aof_industry.quarry.status.digging": "Digging layer %s of %s",
  "screen.aof_industry.quarry.status.done": "Done: the area is dug out",
  "screen.aof_industry.quarry.label.centre": "Center",
  "screen.aof_industry.quarry.label.size": "%s x %s",
  "screen.aof_industry.quarry.label.deep": "%s deep",
  "screen.aof_industry.quarry.label.bedrock": "To bedrock",
  "config.jade.plugin_aof_industry.tank": "Tank experience",
  "config.jade.plugin_aof_industry.quarry": "Quarry status",
}
f = f'{A}/lang/en_us.json'; lang = json.load(open(f))
for k in ("item.aof_industry.glean_sigil", "item.aof_industry.glean_sigil.tip"): lang.pop(k, None)
lang.update(LANG14)
open(f, 'w').write(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
print("Chapter 14 data written")
