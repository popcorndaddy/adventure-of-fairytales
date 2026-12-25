"""Mystical Bees phase 6 data (owner, 23 Dec): Ancient Amber, the Ancient Bee's revival, Heirloom Seeds, loot modifiers.

    python3 tools/mb_ancient.py

- Ancient Amber in the middle of Mystical Agriculture's Infusion Altar (or our Hive Altar) with honeycomb, bone meal and
  Torchflower seeds gives a Productive Bees bee cage holding an Ancient Bee.
- Heirloom Seeds: any Mystical Agriculture seed with one Ancient Nectar gives the same seed tagged Heirloom. One recipe
  a crop, each only when that seed exists (crop list from Mystical Agriculture 1.20.1's ModCrops, plus our cultivars).
- Loot modifiers: Ancient Amber from brushing (ancient/AmberLoot), Heirloom seed back from a broken Heirloom crop
  (ancient/HeirloomLoot).
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "../mysticalbees-mod/res/data")
CULTIVARS = ["honeybloom", "stormbloom", "wardlace", "crownflower", "cinderbloom", "rimebloom", "mossbloom", "duskshade"]
HEIRLOOM_NBT = "{MysticalBeesHeirloom:1b}"
NOTES = ["lightning", "lava", "cold", "amber", "clouds", "full_moon", "quiet", "steam", "wrapped"]   # ancient/FieldNotes.NOTES


def W(path, obj):
    path = os.path.join(DATA, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def main():
    W("mysticalbees/recipes/infusion/ancient_bee.json", {
        "type": "mysticalagriculture:infusion",
        "input": {"item": "mysticalbees:ancient_amber"},
        "ingredients": [{"item": "minecraft:honeycomb"}, {"item": "minecraft:bone_meal"}, {"item": "minecraft:torchflower_seeds"},
                        {"item": "minecraft:honeycomb"}, {"item": "minecraft:bone_meal"}, {"item": "minecraft:torchflower_seeds"}],
        "result": {"item": "productivebees:bee_cage", "nbt": '{entity:"mysticalbees:ancient_bee",name:"Ancient Bee"}'}})
    crops = [c.strip() for c in open(os.path.join(HERE, "data_ma_crops.txt")) if c.strip()] + CULTIVARS
    out = os.path.join(DATA, "mysticalbees/recipes/heirloom")
    if os.path.isdir(out):
        for f in os.listdir(out): os.remove(os.path.join(out, f))
    for c in crops:
        seed = f"mysticalagriculture:{c}_seeds"
        W(f"mysticalbees/recipes/heirloom/{c}.json", {
            "type": "mysticalagriculture:infusion",
            "conditions": [{"type": "forge:item_exists", "item": seed}],
            "input": {"item": seed},
            "ingredients": [{"item": "mysticalbees:ancient_nectar"}],
            "result": {"item": seed, "nbt": HEIRLOOM_NBT}})
    for note in NOTES:   # Field Notes: one hidden advancement a page of the Field Guide's Beekeeper's Notes
        W(f"mysticalbees/advancements/notes/{note}.json", {"criteria": {"read": {"trigger": "minecraft:impossible"}}})
    for name in ("ancient_amber", "heirloom_seed", "field_notes"):
        W(f"mysticalbees/loot_modifiers/{name}.json", {"type": f"mysticalbees:{name}", "conditions": []})
    glm = os.path.join(DATA, "forge/loot_modifiers/global_loot_modifiers.json")
    entries = json.load(open(glm))["entries"] if os.path.exists(glm) else []
    for name in ("ancient_amber", "heirloom_seed", "field_notes"):
        if f"mysticalbees:{name}" not in entries: entries.append(f"mysticalbees:{name}")
    W("forge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": entries})
    print("ok:", len(crops), "heirloom recipes")


if __name__ == "__main__":
    main()
