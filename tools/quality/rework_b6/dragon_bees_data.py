"""Batch 6: data for the seven Dragon Bees (species, produce, centrifuge, tags, item models, lang).

Owner, 27 Dec: Dragon Bees give their dragon's essence ("keep it essence only"), except that the Dune Dragon Bee's comb
also makes Ancient Amber and the Astral Dragon Bee's Moonsilver ("Both"). Their flower is their dragon plant (added
with the plants) or that dragon's scale block.

    python3 tools/quality/rework_b6/dragon_bees_data.py
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / "mysticalbees-mod/res"
D = RES / "data/mysticalbees"
A = RES / "assets/mysticalbees"

KINDS = {
    #          climate  name        primary    secondary  scale colours (Ice and Fire / Main's dragons)       base bee
    "fire": ("hot", "Fire", "#b83a31", "#d9a256", ["red", "bronze", "green", "gray"], "Ember Bee"),
    "ice": ("cold", "Ice", "#4f80c8", "#f4f8ff", ["blue", "white", "sapphire", "silver"], "Frost Bee"),
    "lightning": ("mild", "Lightning", "#7d52b6", "#e0965a", ["electric", "amythest", "copper", "black"], "Thunder Bee"),
    "dune": ("hot", "Dune", "#d8b878", "#c0603a", ["sandstone", "red_sand", "saffron", "ashen"], "Ancient Bee"),
    "astral": ("cold", "Astral", "#22316e", "#8a68d8", ["midnight", "dusk", "nebula", "moonlit"], "Moon Bee"),
    "thorn": ("mild", "Thorn", "#46752a", "#c9cf6a", ["moss", "fern", "bark", "lichen"], "Grove Bee"),
    "umbral": ("cold", "Umbral", "#2b2a36", "#8c84a8", ["void", "slate", "abyss", "gloam"], "Echo Bee"),
}


def dump(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def honey_wax():
    return [{"item": {"tag": "forge:wax"}}, {"fluid": {"fluid": "productivebees:honey"}, "amount": 100}]


def main():
    lang = {}
    for k, (climate, n, prim, sec, cols, base) in KINDS.items():
        bee = f"{k}_dragon_bee"
        dump(D / "mb_species" / f"{bee}.json", {
            "climate": climate, "flower": f"mysticalbees:flowers/{k}_dragon",
            "primary_color": prim, "secondary_color": sec,
            "genes": {"temper": 2, "endurance": 2, "productivity": 0},
            "job": "none", "tend_radius": 0, "comb": f"mysticalbees:{k}_dragon_comb"})
        dump(D / "recipes/bee_produce" / f"{bee}.json", {
            "type": "productivebees:advanced_beehive", "ingredient": f"mysticalbees:{bee}",
            "results": [{"item": {"item": f"mysticalbees:{k}_dragon_comb"}}]})
        dump(D / "tags/blocks/flowers" / f"{k}_dragon.json", {"replace": False, "values": [
            {"id": f"iceandfire:dragonscale_{c}", "required": False} for c in cols]})
        essence = {"item": {"item": f"mysticalbees:{k}_dragon_essence"}, "chance": 60}
        cen = D / "recipes/centrifuge"
        if k == "dune":
            dump(cen / f"{k}_dragon_comb.json", {"type": "productivebees:centrifuge", "ingredient": {"item": f"mysticalbees:{k}_dragon_comb"},
                 "outputs": [essence, {"item": {"item": "mysticalbees:ancient_amber"}, "chance": 8}] + honey_wax()})
        elif k == "astral":
            with_ind = {"type": "productivebees:centrifuge", "ingredient": {"item": f"mysticalbees:{k}_dragon_comb"},
                        "outputs": [essence, {"item": {"tag": "forge:nuggets/moonsilver"}, "min": 1, "max": 2}] + honey_wax(),
                        "conditions": [{"type": "forge:mod_loaded", "modid": "aof_industry"}]}
            dump(cen / f"{k}_dragon_comb.json", with_ind)
            dump(cen / f"{k}_dragon_comb_alone.json", {"type": "productivebees:centrifuge", "ingredient": {"item": f"mysticalbees:{k}_dragon_comb"},
                 "outputs": [essence] + honey_wax(),
                 "conditions": [{"type": "forge:not", "value": {"type": "forge:mod_loaded", "modid": "aof_industry"}}]})
        else:
            dump(cen / f"{k}_dragon_comb.json", {"type": "productivebees:centrifuge", "ingredient": {"item": f"mysticalbees:{k}_dragon_comb"},
                 "outputs": [essence] + honey_wax()})
        dump(A / "models/item" / f"{k}_dragon_comb.json", {"parent": "minecraft:item/generated", "textures": {
            "layer0": "productivebees:item/honeycombs/base", "layer1": "productivebees:item/honeycombs/crystals"}})
        dump(A / "models/item" / f"{bee}_spawn_egg.json", {"parent": "productivebees:item/template_spawn_egg"})
        dump(A / "models/item" / f"{k}_dragon_essence.json", {"parent": "minecraft:item/generated", "textures": {
            "layer0": f"mysticalbees:item/{k}_dragon_essence"}})
        extra = {"dune": " and sometimes Ancient Amber", "astral": " and, with Storage and Industry, Moonsilver nuggets"}.get(k, "")
        lang.update({
            f"entity.mysticalbees.{bee}": f"{n} Dragon Bee",
            f"item.mysticalbees.{bee}_spawn_egg": f"{n} Dragon Bee Spawn Egg",
            f"item.mysticalbees.{k}_dragon_comb": f"{n} Dragon Comb",
            f"tooltip.mysticalbees.{k}_dragon_comb": f"Made by {n} Dragon Bees. A centrifuge turns it into {n} Dragon Essence{extra}, honey and wax.",
            f"item.mysticalbees.{k}_dragon_essence": f"{n} Dragon Essence",
            f"tooltip.mysticalbees.{k}_dragon_essence": f"The essence of a {n.lower()} dragon, from {n} Dragon Bees and {n.lower()} dragon plants.",
            f"jade.mysticalbees.bee.{bee}": f"Makes {n} Dragon Combs. Made in the shrine from a {base}, or hatched from a nest a stage 5 {n.lower()} dragon guards. Flower: {n.lower()} dragon scales",
        })
    tag = D.parent / "minecraft/tags/entity_types/beehive_inhabitors.json"
    t = json.loads(tag.read_text())
    for k in KINDS:
        if f"mysticalbees:{k}_dragon_bee" not in t["values"]: t["values"].append(f"mysticalbees:{k}_dragon_bee")
    dump(tag, t)
    p = A / "lang/en_us.json"
    s = p.read_text(); old = json.loads(s)
    add = "".join(f",\n  {json.dumps(a)}: {json.dumps(v)}" for a, v in lang.items() if a not in old)
    i = s.rstrip().rindex("}")
    s = s[:i].rstrip() + add + "\n}\n"
    json.loads(s); p.write_text(s)


main()
