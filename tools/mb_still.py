"""Mystical Bees phase 7a data (approved 23 Dec): the Nectar Still's recipe, tonic models and names, the honey fluid tag
the still reads, and Create Mechanical Press recipes that open our combs.

    python3 tools/mb_still.py

- Nectar Still: shaped like itself: a glass head over a copper pot on a brewing stand, standing on bricks.
- Tonic names follow vanilla's potions ("Tonic of Growth", "Splash Tonic of Growth").
- Create pressing: each of our combs pressed gives what Productive Bees' centrifuge gives, minus the honey (a press
  makes no fluid); counts are the centrifuge's lower count, a range adds one more at even odds. Only with Create.
"""
import glob
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../mysticalbees-mod/res")
DATA, ASSETS = os.path.join(RES, "data"), os.path.join(RES, "assets/mysticalbees")
TONICS = ["growth", "hive", "calm", "storm", "ember", "frost", "verdant", "echo", "ancient", "mana"]   # still/TonicRules.Tonic


def W(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def recipes():
    W(os.path.join(DATA, "mysticalbees/recipes/nectar_still.json"), {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": [" G ", "CSC", "BBB"],
        "key": {"G": {"item": "minecraft:glass"}, "C": {"item": "minecraft:copper_ingot"},
                "S": {"item": "minecraft:brewing_stand"}, "B": {"item": "minecraft:bricks"}},
        "result": {"item": "mysticalbees:nectar_still"}})
    W(os.path.join(DATA, "forge/tags/fluids/honey.json"), {"replace": False, "values": [
        {"id": "productivebees:honey", "required": False}, {"id": "create:honey", "required": False}]})


def pressing():
    n = 0
    for f in sorted(glob.glob(os.path.join(DATA, "mysticalbees/recipes/centrifuge/*_comb*.json"))):
        src = json.load(open(f))
        results = []
        for o in src["outputs"]:
            if "item" not in o: continue
            it = o["item"]
            item = it.get("item") or ("productivebees:wax" if it.get("tag") == "forge:wax" else None)
            if item is None: continue
            r = {"item": item}
            lo, hi = o.get("min", 1), o.get("max", o.get("min", 1))
            if lo > 1: r["count"] = lo
            if "chance" in o: r["chance"] = round(o["chance"] / 100.0, 3)
            results.append(r)
            if hi > lo: results.append({"item": item, "chance": 0.5})
        out = {"type": "create:pressing", "ingredients": [src["ingredient"]], "results": results,
               "conditions": [{"type": "forge:mod_loaded", "modid": "create"}] + src.get("conditions", [])}
        W(os.path.join(DATA, "mysticalbees/recipes/create/pressing", os.path.basename(f)), out)
        n += 1
    return n


def models():
    for name in ("tonic", "splash_tonic"):
        W(os.path.join(ASSETS, f"models/item/{name}.json"), {"parent": "minecraft:item/generated", "textures": {
            "layer0": f"mysticalbees:item/{name}", "layer1": f"mysticalbees:item/{name}_overlay"}})


def lang():
    path = os.path.join(ASSETS, "lang/en_us.json")
    d = json.load(open(path))
    names = {"growth": "Growth", "hive": "the Hive", "calm": "Calm", "storm": "the Storm", "ember": "Embers", "frost": "Frost",
             "verdant": "Verdance", "echo": "Echoes", "ancient": "the Ancients", "mana": "Mana"}
    d["block.mysticalbees.nectar_still"] = "Nectar Still"
    d["item.mysticalbees.tonic.empty"] = "Tonic"
    d["item.mysticalbees.splash_tonic.empty"] = "Splash Tonic"
    for t in TONICS:
        d[f"item.mysticalbees.tonic.{t}"] = f"Tonic of {names[t]}"
        d[f"item.mysticalbees.splash_tonic.{t}"] = f"Splash Tonic of {names[t]}"
    d["tooltip.mysticalbees.tonic.growth"] = "Crops within 2 blocks become Thriving"
    d["tooltip.mysticalbees.tonic.hive"] = "Bees in the hive work twice as fast (10:00)"
    d["tooltip.mysticalbees.tonic.calm"] = "Bees in the hive are content (10:00)"
    d["tooltip.mysticalbees.tonic.mana"] = "+200 Mana"
    d["effect.mysticalbees.frost_ward"] = "Frost Ward"
    d["effect.mysticalbees.hush"] = "Hush"
    d["entity.mysticalbees.splash_tonic"] = "Splash Tonic"
    with open(path, "w") as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    recipes(); models(); lang()
    print("pressing recipes:", pressing())
