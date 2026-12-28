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
