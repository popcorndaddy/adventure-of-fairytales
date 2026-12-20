"""Moonsilver and Emberbrass as Tinkers' Construct materials (owner, 20 Dec: no dead ends; traits approved:
Moonsilver light, fast and holy; Emberbrass fiery with fire-proof armour). Data, melting and casting, all only with Tinkers.
Run from the repo root: python3 tools/industry_data/tinkers.py   (textures: tools/industry_art/tinkers/parts.py)"""
import json, os, shutil

RES = "industry-mod/res"
D, A = f"{RES}/data", f"{RES}/assets"
TC = [{"type": "forge:mod_loaded", "modid": "tconstruct"}]

def put(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f: json.dump(obj, f, indent=2); f.write("\n")

def plating(armor, dur, kb=0.0):
    names = ("boots", "chestplate", "helmet", "leggings")
    out = {f"tconstruct:plating_{n}": {"armor": a, "durability": d} | ({"knockback_resistance": kb} if kb else {})
           for n, a, d in zip(names, armor, dur)}
    out["tconstruct:plating_shield"] = {"durability": dur[1] + 30} | ({"knockback_resistance": kb} if kb else {})
    return out

METALS = {
    "moonsilver": dict(temp=800, colour="FFB7C4E5", order=7,
        stats={"tconstruct:binding": {}, "tconstruct:maille": {},
               "tconstruct:head": {"durability": 320, "melee_attack": 2.0, "mining_speed": 7.5, "mining_tier": "minecraft:iron"},
               "tconstruct:handle": {"durability": -0.1, "melee_damage": 0.0, "melee_speed": 0.15, "mining_speed": 0.1},
               "tconstruct:grip": {"accuracy": 0.05, "durability": -0.1, "melee_damage": 2.0},
               "tconstruct:limb": {"accuracy": 0.1, "draw_speed": 0.1, "durability": 320, "velocity": 0.0}}
              | plating((1.0, 5.0, 2.0, 4.0), (240, 300, 210, 280)),
        traits={"default": [{"level": 1, "name": "tconstruct:lightweight"}],
                "perStat": {"tconstruct:melee_harvest": [{"level": 1, "name": "tconstruct:lightweight"}, {"level": 1, "name": "tconstruct:smite"}],
                            "tconstruct:armor": [{"level": 1, "name": "tconstruct:consecrated"}],
                            "tconstruct:ranged": [{"level": 1, "name": "tconstruct:holy"}]}},
        melts={"ingots": 90, "nuggets": 10, "plates": 90, "wires": 45}, raw=True, items={"ingots": "moonsilver_ingot",
               "nuggets": "moonsilver_nugget", "plates": "moonsilver_plate"}),
    "emberbrass": dict(temp=900, colour="FFD87A2C", order=8,
        stats={"tconstruct:binding": {}, "tconstruct:maille": {},
               "tconstruct:head": {"durability": 260, "melee_attack": 2.25, "mining_speed": 6.0, "mining_tier": "minecraft:iron"},
               "tconstruct:handle": {"durability": 0.0, "melee_damage": 0.05, "melee_speed": 0.0, "mining_speed": 0.05},
               "tconstruct:grip": {"accuracy": 0.0, "durability": 0.0, "melee_damage": 2.25},
               "tconstruct:limb": {"accuracy": 0.0, "draw_speed": -0.05, "durability": 260, "velocity": 0.05}}
              | plating((1.5, 5.0, 2.0, 4.0), (220, 270, 190, 250)),
        traits={"default": [{"level": 1, "name": "tconstruct:fiery"}],
                "perStat": {"tconstruct:armor": [{"level": 1, "name": "tconstruct:fire_protection"}]}},
        melts={"ingots": 90, "plates": 90, "gears": 360}, raw=False, items={"ingots": "emberbrass_ingot",
               "plates": "emberbrass_plate", "gears": "emberbrass_gear"}),
}
CASTS = {"ingots": ("ingot", 90, 60), "nuggets": ("nugget", 10, 20), "plates": ("plate", 90, 60), "gears": ("gear", 360, 120)}

shutil.rmtree(f"{D}/aof_industry/recipes/tinkers", ignore_errors=True)
for m, c in METALS.items():
    fluid = f"forge:molten_{m}"; R = f"{D}/aof_industry/recipes/tinkers/{m}"
    put(f"{D}/aof_industry/tinkering/materials/definition/{m}.json", {"craftable": False, "hidden": False, "sortOrder": c["order"], "tier": 2})
    put(f"{D}/aof_industry/tinkering/materials/stats/{m}.json", {"stats": dict(sorted(c["stats"].items()))})
    put(f"{D}/aof_industry/tinkering/materials/traits/{m}.json", c["traits"])
    put(f"{A}/aof_industry/tinkering/materials/{m}.json", {"color": c["colour"], "fallbacks": ["metal"]})
    put(f"{D}/forge/tags/fluids/molten_{m}.json", {"replace": False, "values": [{"id": f"aof_industry:molten_{m}", "required": False}, {"id": f"aof_industry:flowing_molten_{m}", "required": False}]})
    put(f"{R}/material_melting.json", {"conditions": TC, "type": "tconstruct:material_melting", "input": f"aof_industry:{m}",
                                       "result": {"amount": 90, "tag": fluid}, "temperature": c["temp"]})
    put(f"{R}/material_casting.json", {"conditions": TC, "type": "tconstruct:material_fluid", "fluid": {"amount": 90, "tag": fluid},
                                       "output": f"aof_industry:{m}", "temperature": c["temp"]})
    for form, amt in c["melts"].items():
        put(f"{R}/melt_{form}.json", {"conditions": TC, "type": "tconstruct:melting", "ingredient": {"tag": f"forge:{form}/{m}"},
                                     "result": {"amount": amt, "tag": fluid}, "temperature": c["temp"], "time": max(20, amt * 2 // 3)})
    if c["raw"]:
        for form, amt, t in (("raw_materials", 90, 90), ("ores", 180, 150)):
            put(f"{R}/melt_{form}.json", {"conditions": TC, "type": "tconstruct:ore_melting", "ingredient": {"tag": f"forge:{form}/{m}"},
                                         "rate": "metal", "result": {"amount": amt, "tag": fluid}, "temperature": c["temp"], "time": t})
    for form, item in c["items"].items():
        cast, amt, cool = CASTS[form]
        for kind, use in (("gold", "multi_use"), ("sand", "single_use")):
            put(f"{R}/cast_{cast}_{kind}.json", {"conditions": TC, "type": "tconstruct:casting_table",
                "cast": {"tag": f"tconstruct:casts/{use}/{cast}"}} | ({"cast_consumed": True} if kind == "sand" else {})
                | {"cooling_time": cool, "fluid": {"amount": amt, "tag": fluid}, "result": f"aof_industry:{item}"})
    for b in ("", "flowing_"):
        put(f"{A}/aof_industry/blockstates/{b}molten_{m}.json", {"variants": {"": {"model": f"aof_industry:block/molten_{m}"}}}) if not b else None
    put(f"{A}/aof_industry/models/block/molten_{m}.json", {"textures": {"particle": f"aof_industry:fluid/molten/{m}/still"}})
    put(f"{A}/aof_industry/models/item/molten_{m}_bucket.json", {"parent": "forge:item/bucket_drip", "loader": "forge:fluid_container", "fluid": f"aof_industry:molten_{m}"})
print("ok")
