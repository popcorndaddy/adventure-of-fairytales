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
for pollen, essence in (("verdant_pollen", "earth_essence"), ("rime_pollen", "water_essence"), ("storm_pollen", "air_essence"),
                        ("ember_pollen", "fire_essence"), ("echo_pollen", "manipulation_essence"),   # batch 2 (owner, 22 Dec)
                        ("moon_pollen", "abjuration_essence")):   # batch 3 (owner, 22 Dec)
    W(f"mysticalbees/recipes/ars_nouveau/{essence}_from_{pollen}.json", {
        "type": "ars_nouveau:imbuement", "conditions": loaded("ars_nouveau"), "count": 1,
        "input": {"tag": "forge:gems/source"}, "output": f"ars_nouveau:{essence}",
        "pedestalItems": [{"item": item(f"mysticalbees:{pollen}")}] * 3, "source": 2000})

# Iron's Spells makes its runes and school upgrades from "focus" item tags; joining the tag is the whole link
for school, ours in (("nature", ["verdant_pollen"]), ("ice", ["rime_pollen", "frost_essence"]), ("lightning", ["storm_essence"]),
                     ("fire", ["ember_pollen", "ember_essence"]), ("blood", ["soul_wax", "ectoplasm"]), ("eldritch", ["echo_pollen", "hush_pollen"]),
                     ("holy", ["moon_pollen"])):
    W(f"irons_spellbooks/tags/items/{school}_focus.json", {"replace": False, "values": [f"mysticalbees:{o}" for o in ours]})

# batch 3's rare combinations (owner, 22 Dec: recipes as he set them; "not every recipe needs to use the entire
# crafting grid, it should closely resemble the item it's making")
W("mysticalbees/recipes/mister.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["CCC", "GMG", " S "],
    "key": {"C": {"tag": "forge:ingots/copper"}, "G": {"tag": "forge:glass"}, "M": item("mysticalbees:mist_pollen"),
            "S": {"tag": "minecraft:wooden_slabs"}},
    "result": {"item": "mysticalbees:mister"}})
W("mysticalbees/recipes/muffling_charm.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": [" S ", "HEH", " H "],
    "key": {"S": {"tag": "forge:string"}, "H": item("mysticalbees:hush_pollen"), "E": item("minecraft:echo_shard")},
    "result": {"item": "mysticalbees:muffling_charm"}})

# the Calm Hive upgrade, laid out exactly like Productive Bees' own Time, Range and Breeding upgrades (owner: "Four Mist
# Pollen")
W("mysticalbees/recipes/calm_hive_upgrade.json", {
    "type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": ["CMC", "MBM", "CMC"],
    "key": {"B": item("productivebees:upgrade_base"), "M": item("mysticalbees:mist_pollen"),
            "C": {"tag": "forge:storage_blocks/honeycombs"}},
    "result": {"item": "mysticalbees:calm_hive_upgrade"}})

# the Muffling Charm goes in a Curios charm slot (it also works just carried)
W("curios/tags/items/charm.json", {"replace": False, "values": ["mysticalbees:muffling_charm"]})

# Soul Wax and sticks make soul torches (a soul wick in place of coal and soul soil; owner, 22 Dec)
W("mysticalbees/recipes/soul_torches_from_soul_wax.json", {
    "type": "minecraft:crafting_shaped", "category": "misc", "group": "soul_torch",
    "pattern": ["W", "S"], "key": {"W": item("mysticalbees:soul_wax"), "S": item("minecraft:stick")},
    "result": {"item": "minecraft:soul_torch", "count": 4}})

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
