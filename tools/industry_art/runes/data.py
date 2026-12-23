"""Chapter 11's game files: blockstates, item models, loot, recipes (crafting and Rune Table rituals), tags and English text.
Writes only Chapter 11's own files and merges into the shared tag and lang files, so it can be re-run safely.
    python3 data.py            (from anywhere; writes into industry-mod/res)"""
import json, os
ROOT = os.path.normpath(os.path.join(os.path.dirname(__file__), '..', '..', '..', 'industry-mod', 'res'))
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
BLOCK_DISPLAY = {  # vanilla block.json's
    "gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.5, 0.5, 0.5]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]}}

# ---- blocks: the table's ring is drawn by its renderer (it lifts and turns in the ritual), so the inventory model merges it in
w(f'{A}/blockstates/rune_table.json', {"variants": {"": {"model": f"{M}:block/rune_table"}}})
w(f'{A}/blockstates/rune_pedestal.json', {"variants": {"": {"model": f"{M}:block/rune_pedestal"}}})
els, tex = [], {}
for p in ('rune_table', 'rune_table_ring'):
    m = json.load(open(f'{A}/models/block/{p}.json')); els += m["elements"]; tex.update(m["textures"])
w(f'{A}/models/item/rune_table.json', {"parent": "minecraft:block/block", "textures": tex, "elements": els, "display": BLOCK_DISPLAY})
w(f'{A}/models/item/rune_pedestal.json', {"parent": f"{M}:block/rune_pedestal", "display": BLOCK_DISPLAY})
for n in ('runesteel_ingot', 'blank_sigil', 'kindling_sigil', 'wisdom_sigil', 'gathering_sigil', 'plenty_sigil', 'mending_sigil'):
    w(f'{A}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{n}"}})
for n in ('rune_table', 'rune_pedestal'):
    w(f'{D}/{M}/loot_tables/blocks/{n}.json', {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
      "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{M}:{n}"}]}]})
tag('minecraft/tags/blocks/mineable/pickaxe', [f"{M}:rune_table", f"{M}:rune_pedestal"])

# ---- crafting, shaped like what it makes (owner, 22 Dec)
I = lambda i: {"item": i}
w(f'{D}/{M}/recipes/rune_table.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["BRB", "DDD", "D D"],
  "key": {"B": I(f"{M}:emberbrass_ingot"), "R": I(f"{M}:resonance_block"), "D": I("minecraft:polished_deepslate")},
  "result": {"item": f"{M}:rune_table"}})                                           # a stone table with a crystal set in brass on top
w(f'{D}/{M}/recipes/rune_pedestal.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" B ", " D ", "DDD"],
  "key": {"B": I(f"{M}:emberbrass_ingot"), "D": I("minecraft:polished_deepslate")}, "result": {"item": f"{M}:rune_pedestal"}})   # a post on a base

# ---- rituals: the centre item on the table, the rest on the four pedestals, Resonance drawn from Cells nearby
def ritual(name, centre, pedestals, resonance, result, count=1):
    w(f'{D}/{M}/recipes/rune_ritual/{name}.json', {"type": f"{M}:rune_ritual", "centre": I(centre), "pedestals": [p if isinstance(p, dict) else I(p) for p in pedestals],
      "resonance": resonance, "result": dict({"item": result}, **({"count": count} if count > 1 else {}))})
ritual('runesteel_ingot', f"{M}:steel_ingot", [f"{M}:resonance_shard"] * 4, 2000, f"{M}:runesteel_ingot")
ritual('blank_sigil', f"{M}:runesteel_ingot", [f"{M}:resonance_shard", f"{M}:resonance_shard"], 1000, f"{M}:blank_sigil", 2)
ritual('kindling_sigil', f"{M}:blank_sigil", [f"{M}:ember_charge", f"{M}:ember_charge", "minecraft:blaze_rod", "minecraft:blaze_rod"], 5000, f"{M}:kindling_sigil")
ritual('wisdom_sigil', f"{M}:blank_sigil", ["minecraft:sculk_catalyst", "minecraft:experience_bottle", "minecraft:experience_bottle", "minecraft:lapis_block"], 5000, f"{M}:wisdom_sigil")
# walkthrough, 23 Dec: Reach cut; Gathering, Plenty and Mending (the Mending Sigil takes an enchanted book with Mending)
ritual('gathering_sigil', f"{M}:blank_sigil", ["minecraft:hopper", "minecraft:hopper", "minecraft:ender_pearl", "minecraft:ender_pearl"], 5000, f"{M}:gathering_sigil")
ritual('plenty_sigil', f"{M}:blank_sigil", ["minecraft:hay_block", "minecraft:bone_block", "minecraft:golden_carrot", "minecraft:golden_carrot"], 8000, f"{M}:plenty_sigil")
ritual('mending_sigil', f"{M}:blank_sigil", [{"type": "forge:partial_nbt", "item": "minecraft:enchanted_book", "nbt": '{StoredEnchantments:[{id:"minecraft:mending"}]}'},
       "minecraft:diamond_block", "minecraft:echo_shard", "minecraft:echo_shard"], 20000, f"{M}:mending_sigil")

LANG11 = {
  "block.aof_industry.rune_table": "Rune Table",
  "block.aof_industry.rune_pedestal": "Rune Pedestal",
  "block.aof_industry.rune_table.nothing": "Nothing to make: check the item in the middle and the ones on the four pedestals",
  "block.aof_industry.rune_table.resonance": "Needs %1$s Resonance in Cells within %2$s blocks",
  "item.aof_industry.runesteel_ingot": "Runesteel Ingot",
  "item.aof_industry.blank_sigil": "Blank Sigil",
  "item.aof_industry.kindling_sigil": "Kindling Sigil",
  "item.aof_industry.wisdom_sigil": "Wisdom Sigil",
  "item.aof_industry.kindling_sigil.tip": "The machine burns Resonance from Cells within 8 blocks instead of fuel",
  "item.aof_industry.wisdom_sigil.tip": "Goes on a tank: experience from machines, the Quarry and orbs nearby flows into it as liquid",
  "item.aof_industry.sigil.bind": "Sneak and use it on a machine's face to bind it; sneak and use an empty hand on that face to take it off",
  "machine.aof_industry.sigil.already": "This machine already has that sigil",
  "machine.aof_industry.sigil.full": "This machine has room for %s sigils",
  "machine.aof_industry.sigil.no_fire": "Kindling needs a machine that burns fuel",
  "jei.aof_industry.rune_ritual": "Rune Ritual",
  "jei.aof_industry.rune_ritual.resonance": "%s Resonance",
}
f = f'{A}/lang/en_us.json'; lang = json.load(open(f)); lang.update(LANG11)
open(f, 'w').write(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
print('ch11 ok')
