"""Batch 7's dish data (Mystical Bees rework): item models, the Glow Honey Cake's block, recipes (Farmer's Delight's
cooking pot and cutting board, and crafting), tags and English text.  python3 dish_data.py"""
import json, os
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
A, D = ROOT / "mysticalbees-mod/res/assets/mysticalbees", ROOT / "mysticalbees-mod/res/data/mysticalbees"

def dump(p, o):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

FD = [{"type": "forge:mod_loaded", "modid": "farmersdelight"}]
def I(x): return {"tag": x[1:]} if x.startswith("#") else {"item": x}
def cooking(name, ingredients, container, count=1, time=200, xp=1.0, tab="meals", extra=()):
    dump(D / f"recipes/farmersdelight/{name}.json", {"type": "farmersdelight:cooking", "conditions": FD + list(extra), "cookingtime": time,
         "experience": xp, "recipe_book_tab": tab, "ingredients": [I(i) for i in ingredients],
         **({"container": {"item": container}} if container else {}), "result": {"item": f"mysticalbees:{name}", "count": count}})

DISHES = {
    "honeycomb_toast": ("Honeycomb Toast", "Haste for 1 minute. Cut from Ancient Honey Bread on a Cutting Board."),
    "ancient_honey_bread": ("Ancient Honey Bread", "Nourishment for 3 minutes. Cut it on a Cutting Board for four slices of Honeycomb Toast."),
    "bloom_pollen_salad": ("Bloom Pollen Salad", "Regeneration for 10 seconds."),
    "rime_pollen_pudding": ("Rime Pollen Pudding", "Frost Ward for 3 minutes: you can't freeze, even in powder snow."),
    "ember_honey_chili": ("Ember Honey Chili", "Comfort for 3 minutes and Fire Resistance for 1:30."),
    "storm_glazed_wings": ("Storm Glazed Wings", "Nourishment for 5 minutes and Speed for 2 minutes."),
    "moon_pollen_tea": ("Moon Pollen Tea", "Slow Falling for 1:30. Can be drunk when you're full."),
    "echo_pollen_porridge": ("Echo Pollen Porridge", "Lucid for 5 minutes: Darkness can't take hold of you."),
    "dragon_honey_glazed_roast": ("Dragon Honey Glazed Roast", "Nourishment for 10 minutes and Strength for 3 minutes."),
    "mead": ("Mead", "Comfort for 4 minutes. Can be drunk when you're full."),
    "waxworm": ("Waxworm", "Bait for fishing rods from Aquaculture and Tide. Sometimes found when a centrifuge spins combs."),
    "glow_honey_cake": ("Glow Honey Cake", "Place it and eat a slice at a time: each bite also gives Night Vision for 30 seconds. A knife cuts it into Honey Cake Slices. It glows softly."),
}

def main():
    lang = {}
    for k, (name, tip) in DISHES.items():
        dump(A / f"models/item/{k}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"mysticalbees:item/{k}"}})
        lang[f"item.mysticalbees.{k}"] = name
        lang[f"tooltip.mysticalbees.{k}"] = tip
    lang["block.mysticalbees.glow_honey_cake"] = "Glow Honey Cake"
    lang["effect.mysticalbees.lucid"] = "Lucid"
    # the cake: vanilla's cake models, our textures
    tex = {"particle": "mysticalbees:block/glow_honey_cake_side", "bottom": "mysticalbees:block/glow_honey_cake_bottom",
           "top": "mysticalbees:block/glow_honey_cake_top", "side": "mysticalbees:block/glow_honey_cake_side",
           "inside": "mysticalbees:block/glow_honey_cake_inner"}
    dump(A / "models/block/glow_honey_cake.json", {"parent": "minecraft:block/cake", "textures": tex})
    for n in range(1, 7): dump(A / f"models/block/glow_honey_cake_slice{n}.json", {"parent": f"minecraft:block/cake_slice{n}", "textures": tex})
    dump(A / "blockstates/glow_honey_cake.json", {"variants": {f"bites={b}": {"model": "mysticalbees:block/glow_honey_cake" + (f"_slice{b}" if b else "")} for b in range(7)}})
    # recipes
    dump(D / "recipes/ancient_honey_bread.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["WCW"],
         "key": {"W": {"item": "minecraft:wheat"}, "C": {"item": "mysticalbees:ancient_comb"}}, "result": {"item": "mysticalbees:ancient_honey_bread"}})
    dump(D / "recipes/farmersdelight/honeycomb_toast.json", {"type": "farmersdelight:cutting", "conditions": FD,
         "ingredients": [{"item": "mysticalbees:ancient_honey_bread"}], "tool": {"tag": "forge:tools/knives"},
         "result": [{"item": "mysticalbees:honeycomb_toast", "count": 4}]})
    dump(D / "recipes/farmersdelight/bloom_pollen_salad.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "conditions": FD,
         "ingredients": [{"item": "minecraft:bowl"}, {"item": "mysticalbees:bloom_pollen"}, {"tag": "forge:salad_ingredients"},
                         {"tag": "forge:salad_ingredients"}, {"item": "minecraft:sweet_berries"}], "result": {"item": "mysticalbees:bloom_pollen_salad"}})
    cooking("rime_pollen_pudding", ["#forge:milk", "#forge:eggs", "minecraft:sugar", "mysticalbees:rime_pollen", "minecraft:snowball"], "minecraft:glass_bottle", tab="drinks")
    cooking("ember_honey_chili", ["mysticalbees:ember_honey", "#forge:raw_beef", "#forge:vegetables/tomato", "mysticalbees:emberbell"], "minecraft:bowl")
    cooking("storm_glazed_wings", ["#forge:raw_chicken", "#forge:raw_chicken", "mysticalbees:storm_pollen", "minecraft:honey_bottle"], "minecraft:bowl")
    cooking("moon_pollen_tea", ["mysticalbees:moon_pollen", "minecraft:honey_bottle", "#forge:milk"], "minecraft:glass_bottle", tab="drinks", xp=0.35)
    cooking("echo_pollen_porridge", ["#forge:milk", "minecraft:wheat", "minecraft:wheat", "mysticalbees:echo_pollen"], "minecraft:bowl")
    cooking("dragon_honey_glazed_roast", ["#mysticalbees:dragon_flesh", "minecraft:honey_bottle", "#mysticalbees:dragon_essences", "minecraft:carrot"],
            "minecraft:bowl", xp=2.0, extra=[{"type": "forge:mod_loaded", "modid": "iceandfire"}])
    dump(D / "recipes/glow_honey_cake.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["MMM", "HGH", "WWW"],
         "key": {"M": {"item": "minecraft:milk_bucket"}, "H": {"item": "minecraft:honey_bottle"}, "G": {"item": "minecraft:glow_berries"},
                 "W": {"item": "minecraft:wheat"}}, "result": {"item": "mysticalbees:glow_honey_cake"}})
    dump(D / "tags/items/dragon_flesh.json", {"replace": False, "values": [{"id": f"iceandfire:{k}_dragon_flesh", "required": False}
         for k in ("fire", "ice", "lightning", "dune", "astral", "thorn", "umbral")]})
    # lang
    p = A / "lang/en_us.json"; s = p.read_text(); old = json.loads(s)
    new = {a: v for a, v in lang.items() if a not in old}
    for a, v in lang.items():
        if a in old and old[a] != v: s = s.replace(f"{json.dumps(a)}: {json.dumps(old[a])}", f"{json.dumps(a)}: {json.dumps(v)}")
    i = s.rstrip().rindex("}"); s = s[:i].rstrip() + "".join(f",\n  {json.dumps(a)}: {json.dumps(v)}" for a, v in new.items()) + "\n}\n"
    json.loads(s); p.write_text(s)
    print("ok", len(new))

if __name__ == "__main__":
    main()
