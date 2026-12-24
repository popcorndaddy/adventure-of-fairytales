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
    d["item.mysticalbees.tonic"] = "Tonic"
    d["item.mysticalbees.splash_tonic"] = "Splash Tonic"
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
    d["item.mysticalbees.ember_glazed_ham"] = "Ember-Glazed Ham"
    d["item.mysticalbees.honey_cake_slice"] = "Honey Cake Slice"
    d["modifier.mysticalbees.stormcharged"] = "Stormcharged"
    d["modifier.mysticalbees.stormcharged.flavor"] = "Bring the storm with you!"
    d["modifier.mysticalbees.stormcharged.description"] = "Melee hits can call lightning down on the target while it rains, more often in a thunderstorm."
    d["modifier.mysticalbees.soul_siphon"] = "Soul Siphon"
    d["modifier.mysticalbees.soul_siphon.flavor"] = "The dead have life to spare."
    d["modifier.mysticalbees.soul_siphon.description"] = "Critical hits on undead drain their life to heal you"
    with open(path, "w") as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write("\n")


def hexerei():
    """Hexerei: our flowers go in its herb jars, and our waxes melt into candle wax (tallow) in its mixing cauldron."""
    flowers = ["frost_bloom", "emberbell", "echo_bloom", "moonpetal", "honeybloom_flower", "stormbloom_flower", "wardlace_flower",
               "crownflower_flower", "cinderbloom_flower", "rimebloom_flower", "mossbloom_flower", "duskshade_flower"]
    W(os.path.join(DATA, "hexerei/tags/items/herbs.json"), {"replace": False, "values": [
        {"id": f"mysticalbees:{f}", "required": False} for f in flowers]})
    W(os.path.join(DATA, "hexerei/tags/items/tallow_meltable.json"), {"replace": False, "values": [
        {"id": f"mysticalbees:{w}", "required": False} for w in ("nursery_wax", "glow_wax", "soul_wax")]})


def tinkers():
    """Tinkers' Construct: one modifier per set family, data-driven (no code). Storm Essence: Stormcharged, melee hits can
    call lightning in a storm. Ectoplasm: Soul Siphon, critical hits on undead heal you (Tinkers' own Necrotic works on
    everything at a smaller rate, so this one is the undead hunter's)."""
    mods = os.path.join(DATA, "mysticalbees/tinkering/modifiers")
    W(os.path.join(mods, "stormcharged.json"), {"level_display": "tconstruct:no_levels", "modules": [
        {"type": "tconstruct:channeling", "allow_melee": True, "chance_clear": 0.0, "chance_rain": 0.15, "chance_thunder": 0.35}]})
    W(os.path.join(mods, "soul_siphon.json"), {"level_display": "tconstruct:default", "modules": [
        {"type": "tconstruct:lifesteal", "durability_usage": {"each_level": 1}, "percentage": {"each_level": 0.1},
         "target": {"type": "mantle:mob_type", "mobs": "minecraft:undead"}}]})
    cond = [{"type": "forge:mod_loaded", "modid": "tconstruct"}]
    melee = [{"tag": "tconstruct:modifiable/melee/weapon"}]
    W(os.path.join(DATA, "mysticalbees/recipes/tinkers/stormcharged.json"), {"type": "tconstruct:modifier", "conditions": cond,
        "inputs": [{"item": "mysticalbees:storm_essence"}, {"item": "minecraft:lightning_rod"}, {"item": "mysticalbees:storm_essence"},
                   {"item": "mysticalbees:storm_essence"}, {"item": "mysticalbees:storm_essence"}],
        "level": 1, "result": "mysticalbees:stormcharged", "slots": {"upgrades": 1}, "tools": melee, "allow_crystal": True})
    W(os.path.join(DATA, "mysticalbees/recipes/tinkers/soul_siphon.json"), {"type": "tconstruct:modifier", "conditions": cond,
        "inputs": [{"item": "mysticalbees:ectoplasm"}, {"item": "minecraft:ghast_tear"}, {"item": "minecraft:soul_sand"}],
        "level": {"max": 3}, "result": "mysticalbees:soul_siphon", "slots": {"upgrades": 1}, "tools": melee, "allow_crystal": True})


def farmers_delight():
    """Farmer's Delight: Ember-Glazed Ham (a plated meal, like its Honey Glazed Ham) and Honey Cake Slices, both from its
    Cooking Pot, only when it is installed."""
    cond = [{"type": "forge:mod_loaded", "modid": "farmersdelight"}]
    W(os.path.join(DATA, "mysticalbees/recipes/farmersdelight/ember_glazed_ham.json"), {
        "type": "farmersdelight:cooking", "conditions": cond, "cookingtime": 200, "experience": 1.0, "recipe_book_tab": "meals",
        "ingredients": [{"item": "farmersdelight:smoked_ham"}, {"item": "mysticalbees:ember_honey"}, {"item": "mysticalbees:emberbell"}],
        "container": {"item": "minecraft:bowl"}, "result": {"item": "mysticalbees:ember_glazed_ham"}})
    W(os.path.join(DATA, "mysticalbees/recipes/farmersdelight/honey_cake_slice.json"), {
        "type": "farmersdelight:cooking", "conditions": cond, "cookingtime": 200, "experience": 0.35, "recipe_book_tab": "misc",
        "ingredients": [{"tag": "forge:crops/wheat"}, {"tag": "forge:crops/wheat"}, {"tag": "forge:eggs"},
                        {"item": "minecraft:honey_bottle"}, {"item": "mysticalbees:bloom_pollen"}],
        "result": {"item": "mysticalbees:honey_cake_slice", "count": 4}})


if __name__ == "__main__":
    recipes(); models(); lang(); hexerei(); tinkers(); farmers_delight()
    print("pressing recipes:", pressing())
