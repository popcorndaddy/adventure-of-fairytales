"""Writes Mystical Bees batch 1's recipes and tags in other mods (owner approved the list on 20 Dec: "Looks right").
Every recipe carries a forge:mod_loaded condition; tags for a missing mod are simply never read.

    python3 tools/mb_crossmod.py
"""
import json
from pathlib import Path

DATA = Path(__file__).resolve().parents[1] / "mysticalbees-mod/res/data"


def W(rel, obj):
    p = DATA / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=2) + "\n")


def loaded(mod):
    return [{"type": "forge:mod_loaded", "modid": mod}]


def item(i):
    return {"item": i}


# Ars Nouveau's Imbuement Chamber: a source gem with three of our pollens on the pedestals (same source cost as its own)
for pollen, essence in (("verdant_pollen", "earth_essence"), ("frost_pollen", "water_essence"), ("storm_pollen", "air_essence")):
    W(f"mysticalbees/recipes/ars_nouveau/{essence}_from_{pollen}.json", {
        "type": "ars_nouveau:imbuement", "conditions": loaded("ars_nouveau"), "count": 1,
        "input": {"tag": "forge:gems/source"}, "output": f"ars_nouveau:{essence}",
        "pedestalItems": [{"item": item(f"mysticalbees:{pollen}")}] * 3, "source": 2000})

# Iron's Spells makes its runes and school upgrades from "focus" item tags; joining the tag is the whole link
for school, ours in (("nature", "verdant_pollen"), ("ice", "frost_pollen"), ("lightning", "storm_essence")):
    W(f"irons_spellbooks/tags/items/{school}_focus.json", {"replace": False, "values": [f"mysticalbees:{ours}"]})

# Farmer's Delight Organic Compost: four Verdant Pollen in place of the tree bark, like Wild Pollen's recipe
W("mysticalbees/recipes/organic_compost_from_verdant_pollen.json", {
    "type": "minecraft:crafting_shapeless", "category": "building", "group": "fd_organic_compost",
    "conditions": loaded("farmersdelight"),
    "ingredients": [item("minecraft:dirt"), item("farmersdelight:straw"), item("farmersdelight:straw"),
                    item("minecraft:bone_meal"), item("minecraft:bone_meal")] + [item("mysticalbees:verdant_pollen")] * 4,
    "result": {"item": "farmersdelight:organic_compost"}})

# Glow Wax and string make two candles
W("mysticalbees/recipes/candles_from_glow_wax.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc", "group": "candle",
    "ingredients": [item("mysticalbees:glow_wax"), item("minecraft:string")],
    "result": {"item": "minecraft:candle", "count": 2}})

# a second Storm Charge recipe, from the Gale and Thunder Bees' pollen
W("mysticalbees/recipes/storm_charge_from_storm_pollen.json", {
    "type": "minecraft:crafting_shapeless",
    "ingredients": [item("mysticalbees:storm_pollen"), item("mysticalbees:storm_pollen"),
                    {"tag": "forge:dusts/redstone"}, {"tag": "forge:gunpowder"}],
    "result": {"item": "mysticalbees:storm_charge", "count": 4}})
print("ok")
