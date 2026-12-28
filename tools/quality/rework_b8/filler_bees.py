"""Rework batch 9 (plan section L): six filler bees, one for each world the pack adds that had no bee. They only make
produce, with no hive effect, so each is a Productive Bees configurable bee (its own colours on Productive Bees' bee,
like our Mystical Agriculture bees): a bee json, its comb from an advanced hive, and its comb in the centrifuge.

Each is found by feeding one of our wild bees the world's own material (Productive Bees' bee_conversion, as its own
resource bees are found), so a player has to have been there first. Item and block ids read from each mod's 1.20.1
source: The Aether, Alex's Caves, Deeper and Darker, vanilla's End. Every file needs its mod loaded.
    python3 filler_bees.py"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
D = ROOT / "mysticalbees-mod/res/data/mysticalbees"
L = ROOT / "mysticalbees-mod/res/assets/mysticalbees/lang/en_us.json"
MB = "mysticalbees"

def dump(p, o):
    p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

# name: (mod, colours (body, stripes, particles), flower block, made from (bee, fed item), outputs [(item, min, max, chance)], English name)
FILLERS = {
    "skyroot": ("aether", ("#cfe6ff", "#e7c04a", "#fff3b8"), "aether:white_flower", ("mysticalbees:gale_bee", "aether:ambrosium_shard"),
                [("aether:ambrosium_shard", 1, 2, 30)], "Skyroot Bee"),
    "candy": ("alexscaves", ("#f7a8c8", "#7b4a2a", "#ffd1e3"), "alexscaves:block_of_chocolate", ("mysticalbees:meadow_bee", "alexscaves:caramel"),
              [("minecraft:sugar", 1, 3, 40), ("alexscaves:caramel", 1, 1, 15)], "Candy Bee"),
    "radon": ("alexscaves", ("#9be04a", "#3f4a2a", "#c8ff6a"), "alexscaves:sulfur_cluster", ("mysticalbees:echo_bee", "alexscaves:sulfur_dust"),
              [("alexscaves:sulfur_dust", 1, 2, 30)], "Radon Bee"),
    "galena": ("alexscaves", ("#6f7480", "#c8473f", "#8fa3c8"), "alexscaves:galena", ("mysticalbees:meadow_bee", "alexscaves:raw_scarlet_neodymium"),
               [("alexscaves:galena", 1, 1, 25), ("alexscaves:raw_scarlet_neodymium", 1, 1, 8), ("alexscaves:raw_azure_neodymium", 1, 1, 8)], "Galena Bee"),
    "gloom": ("deeperdarker", ("#24505c", "#2fd0c8", "#3fe9e0"), "minecraft:sculk", ("mysticalbees:echo_bee", "deeperdarker:sculk_bone"),
              [("deeperdarker:sculk_bone", 1, 1, 20), ("minecraft:sculk", 1, 2, 25)], "Gloom Bee"),
    "chorus": ("minecraft", ("#b38fc4", "#5c3c6e", "#e6c8f0"), "minecraft:chorus_flower", ("mysticalbees:moon_bee", "minecraft:chorus_fruit"),
               [("minecraft:chorus_fruit", 1, 2, 35), ("minecraft:popped_chorus_fruit", 1, 1, 10)], "Chorus Bee"),
}

def write():
    lang = json.loads(L.read_text())
    for name, (mod, (body, stripes, dust), flower, (src, fed), outs, english) in FILLERS.items():
        mods = ["productivebees"] + ([] if mod == "minecraft" else [mod])
        loaded = [{"type": "forge:mod_loaded", "modid": m} for m in mods]
        exists = {"type": "productivebees:bee_exists", "bee": f"{MB}:{name}"}
        comb = {"type": "forge:nbt", "item": "productivebees:configurable_honeycomb", "nbt": {"EntityTag": {"type": f"{MB}:{name}"}}}
        dump(D / "productivebees" / f"{name}.json", {"primaryColor": body, "secondaryColor": stripes, "particleColor": dust,
             "flowerBlock": flower, "size": 0.85, "conditions": loaded})
        dump(D / "recipes/bee_produce" / f"{name}_bee.json", {"type": "productivebees:advanced_beehive", "ingredient": f"{MB}:{name}",
             "results": [{"item": comb}], "conditions": [exists]})
        dump(D / "recipes/centrifuge" / f"honeycomb_{name}.json", {"type": "productivebees:centrifuge", "ingredient": comb,
             "outputs": [{"item": {"item": i}, "min": a, "max": b, "chance": c} for i, a, b, c in outs] + [{"item": {"tag": "forge:wax"}}],
             "conditions": [exists]})
        dump(D / "recipes/bee_conversion" / f"{name}_bee.json", {"type": "productivebees:bee_conversion", "source": src,
             "result": f"{MB}:{name}", "item": {"item": fed}, "conditions": [exists]})
        lang[f"entity.productivebees.{name}_bee"] = english
    L.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")
    print("six filler bees written")


if __name__ == "__main__":
    write()
