"""Batch 2's three side hybrids (owner, 27 Dec: "Goldengrain"; Witchbloom and Skybloom approved), finished in batch 9 with
the item ids Main read from the pack's jars (docs/handoff/2026-12-27-mystical-bees-item-names.md).

Seeds are made like Mystical Agriculture's own, at Tertium: a Prosperity Seed Base in the middle of the Infusion Altar,
4 Tertium Essence and 2 of each parent around it. Each essence gives that mod's materials in shaped recipes that look
like what they make, cheap like Mystical Agriculture's own essence recipes. Every recipe needs its mod loaded.
    python3 hybrids_other_mods.py"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
R = ROOT / "mysticalbees-mod/res/data/mysticalbees/recipes"
MA = "mysticalagriculture"

def dump(p, o):
    p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

def item(i): return {"tag": i[1:]} if i.startswith("#") else {"item": i}

HYBRIDS = {   # crop: (mod, parent A x2, parent B x2, essence recipes [(name, pattern, key, result, count)])
    "goldengrain": ("farmersdelight", f"{MA}:nature_essence", "farmersdelight:rice", [
        ("straw", ["EEE"], {"E": "ess"}, "farmersdelight:straw", 9),
        ("canvas", ["EE", "EE"], {"E": "ess"}, "farmersdelight:canvas", 4),
        ("rich_soil", [" E ", "EDE", " E "], {"E": "ess", "D": "minecraft:dirt"}, "farmersdelight:rich_soil", 4),
        ("rice", ["E E", " E "], {"E": "ess"}, "farmersdelight:rice", 6),
    ]),
    "witchbloom": ("hexerei", f"{MA}:nature_essence", "hexerei:mandrake_root", [
        ("mandrake_flowers", ["E E", " E "], {"E": "ess"}, "hexerei:mandrake_flowers", 4),
        ("belladonna_flowers", [" E ", "E E"], {"E": "ess"}, "hexerei:belladonna_flowers", 4),
        ("mugwort_leaves", ["EE ", " EE"], {"E": "ess"}, "hexerei:mugwort_leaves", 6),
        ("yellow_dock_leaves", [" EE", "EE "], {"E": "ess"}, "hexerei:yellow_dock_leaves", 6),
        ("selenite_shard", [" E ", "EQE", " E "], {"E": "ess", "Q": "minecraft:quartz"}, "hexerei:selenite_shard", 2),
    ]),
    "skybloom": ("aether", f"{MA}:air_essence", "aether:blue_berry", [
        ("zanite_gemstone", [" E ", "EEE", " E "], {"E": "ess"}, "aether:zanite_gemstone", 2),
        ("golden_amber", ["EE", "EE"], {"E": "ess"}, "aether:golden_amber", 3),
    ]),
}

for crop, (mod, a, b, outs) in HYBRIDS.items():
    cond = [{"type": "forge:mod_loaded", "modid": mod}]
    ring = [f"{MA}:tertium_essence", a, f"{MA}:tertium_essence", b] * 2
    dump(R / "infusion" / f"{crop}_seeds.json", {"type": f"{MA}:infusion", "conditions": cond,
         "input": {"item": f"{MA}:prosperity_seed_base"}, "ingredients": [{"item": i} for i in ring],
         "result": {"item": f"{MA}:{crop}_seeds"}})
    for name, pattern, key, result, count in outs:
        k = {c: item(f"{MA}:{crop}_essence" if v == "ess" else v) for c, v in key.items()}
        dump(R / "essence" / f"{crop}_{name}.json", {"type": "minecraft:crafting_shaped", "conditions": cond, "category": "misc",
             "pattern": pattern, "key": k, "result": {"item": result, "count": count}})
print("hybrid recipes written")
