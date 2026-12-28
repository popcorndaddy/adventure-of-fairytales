"""Batch 8's data ties into other mods, each checked against that mod's own 1.20.1 files (sources noted per block):
tags, Forbidden and Arcanus forge inputs, Hexerei tallow and herbs, the Moon Bee's Golden Orchid. Entries for other
mods are optional ("required": false) so nothing breaks when a mod is missing.
    python3 mod_ties_data.py"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
D = ROOT / "mysticalbees-mod/res/data"
MB = "mysticalbees"

def dump(p, o):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

def opt(i): return i if i.startswith("#") or i.startswith(MB + ":") or i.startswith("minecraft:") else {"id": i, "required": False}

def tag(path, values):
    p = D / path
    old = json.loads(p.read_text())["values"] if p.exists() else []
    seen = {json.dumps(v) for v in old}
    for v in map(opt, values):
        if json.dumps(v) not in seen: old.append(v); seen.add(json.dumps(v))
    dump(p, {"replace": False, "values": old})

# Hexerei (JoeFoxe/hexerei, branch 1.20.1): the Mixing Cauldron melts anything in hexerei:tallow_meltable into tallow for
# its Candle Dipper, so our waxes and wax candles melt down the same as honeycomb and vanilla candles do
tag("hexerei/tags/items/tallow_meltable.json", [f"{MB}:glow_wax", f"{MB}:soul_wax", f"{MB}:ancient_wax", f"{MB}:nursery_wax",
                                                f"{MB}:glow_wax_candle", f"{MB}:soul_wax_candle", "#forge:wax"])
# its herbs grow with an "age" like crops, so bees tend them toward Thriving
tag(f"{MB}/tags/blocks/bee_tended_crops.json", ["hexerei:belladonna_plant", "hexerei:mandrake_plant", "hexerei:mugwort_bush",
                                               "hexerei:yellow_dock_bush", "hexerei:sage_crop"])

# Forbidden and Arcanus (stal111/Forbidden-Arcanus, branch 1.20.x): Hephaestus Forge inputs are data, under
# <namespace>/forbidden_arcanus/hephaestus_forge/input; a Soul gives 1 souls, an Enchanted Soul 10
for name, item, amount in (("ectoplasm", f"{MB}:ectoplasm", 2), ("soul_wax", f"{MB}:soul_wax", 1)):
    dump(D / f"{MB}/forbidden_arcanus/hephaestus_forge/input/{name}.json",
         {"type": "forbidden_arcanus:simple_item", "amount": amount, "essence_type": "souls", "item": {"item": item}})
# Golden Orchids (forbidden_arcanus:golden_orchid) are a Moon Bee flower
tag(f"{MB}/tags/blocks/flowers/moon.json", ["forbidden_arcanus:golden_orchid"])
print("mod ties written")

# Supplementaries (MehVahdJukaar/Supplementaries master = 1.20.1): bees go in jars when their entity type is in
# supplementaries:jar_catchable (vanilla's bee is, Productive Bees' configurable bee, which all our species are, is not)
# so the list is ours (the same as vanilla's beehive_inhabitors list we keep) plus that configurable bee
ours = [v for v in json.loads((D / "minecraft/tags/entity_types/beehive_inhabitors.json").read_text())["values"]
        if isinstance(v, str) and v.startswith(MB + ":")]
tag("supplementaries/tags/entity_types/jar_catchable.json", ours + ["productivebees:configurable_bee"])
# and our honeys pour into jars as Moonlight soft fluids, laid out like Supplementaries' own mead.json
for name, colour in (("ember_honey", "#e0702a"), ("mead", "#c9902a")):
    dump(D / f"{MB}/moonlight/soft_fluids/{name}.json",
         {"color": colour, "containers": [{"filled": [f"{MB}:{name}"], "empty": "minecraft:glass_bottle", "capacity": 1}],
          "flowing_texture": "minecraft:block/water_flow", "food": {"divider": 1, "item": f"{MB}:{name}"},
          "from_mod": MB, "still_texture": "minecraft:block/water_still", "translation_key": f"item.{MB}.{name}"})
print("supplementaries written")

# Born in Chaos (born_in_chaos_v1; ids from the pack's own configs): its walking dead count as undead for the Grave Bee's
# Soul Wax, whatever mob type the mod gives them, and its pumpkin-headed mobs make the Headless Horseman turn up more
# often among Grave Bees made near them
BIC = "born_in_chaos_v1:"
tag(f"{MB}/tags/entity_types/grave_undead.json", [BIC + n for n in (
    "barrel_zombie", "zombie_fisherman", "bonescaller", "supreme_bonescaller", "door_knight", "fallen_chaos_knight",
    "skeleton_demoman", "skeleton_thrasher", "siamese_skeletons", "bone_imp", "restless_spirit", "seared_spirit",
    "lifestealer", "lifestealer_true_form", "sir_pumpkinhead", "sir_pumpkinhead_without_horse", "lord_pumpkinhead",
    "lord_pumpkinhead_withouta_horse", "pumpkinhead")])
tag(f"{MB}/tags/entity_types/pumpkin_mobs.json", [BIC + n for n in (
    "pumpkinhead", "mr_pumpkin", "senor_pumpkin", "sir_pumpkinhead", "sir_pumpkinhead_without_horse", "lord_pumpkinhead",
    "lord_pumpkinhead_withouta_horse", "sir_the_headless", "lord_the_headless")])
print("born in chaos written")
