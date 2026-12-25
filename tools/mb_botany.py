"""Writes the data for Mystical Bees phase 4 (Botany): the four set hybrids (Cinderbloom, Rimebloom, Mossbloom,
Duskshade) with their flowers and pollens, and the first decorations (beeswax blocks, Glow Wax and Soul Wax candles,
the Moonpetal Lantern). Java registers the blocks and items (MysticalBees, decor/Decor, compat/MBCropPlugin); this
writes models, blockstates, loot, recipes, tags and names. Textures come from tools/quality/batch4_botany_art.py.

    python3 tools/mb_botany.py
"""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "mysticalbees-mod/res"
ASSETS = RES / "assets/mysticalbees"
MA_ASSETS = RES / "assets/mysticalagriculture"
DATA = RES / "data"

# hybrid -> (name, crop flower blank, essence blank, pollen, pollen name, pollen tooltip, bee flower tag or None)
HYBRIDS = {
    "cinderbloom": ("Cinderbloom", "flower_ingot", "essence_flame", "smoulder_pollen", "Smoulder Pollen",
                    "Thriving Cinderbloom can drop this at harvest. On a Garden Post, it makes Cinderbloom crossing 5 "
                    "times as likely.", "ember"),
    "rimebloom": ("Rimebloom", "flower_rock", "essence_gem", "hoarfrost_pollen", "Hoarfrost Pollen",
                  "Thriving Rimebloom can drop this at harvest. On a Garden Post, it makes Rimebloom crossing 5 times "
                  "as likely.", "frost"),
    "mossbloom": ("Mossbloom", "flower_dust", "essence_dust", "moss_pollen", "Moss Pollen",
                  "Thriving Mossbloom can drop this at harvest. On a Garden Post, it makes Mossbloom crossing 5 times "
                  "as likely.", None),   # Bloom and Meadow Bees take any small flower, Mossbloom's included
    "duskshade": ("Duskshade", "flower_face", "essence_quartz", "dusk_pollen", "Dusk Pollen",
                  "Thriving Duskshade can drop this at harvest. On a Garden Post, it makes Duskshade crossing 5 times "
                  "as likely.", "grave"),
}


def W(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def merge_values(path: Path, values):
    obj = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    for v in values:
        if v not in obj["values"]:
            obj["values"].append(v)
    W(path, obj)


def self_drop(name):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"mysticalbees:{name}"}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}


def item_model(name, parent=None, texture=None):
    if parent:
        W(ASSETS / f"models/item/{name}.json", {"parent": parent})
    else:
        W(ASSETS / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": texture}})


# ---------------------------------------------------------------- the four set hybrids
def hybrid(name, title, flower_blank, essence_blank, pollen, pollen_title, pollen_tip, flower_tag, lang):
    crop_models = {f"age={a}": {"model": f"mysticalagriculture:block/mystical_resource_crop_{a}"} for a in range(7)}
    crop_models["age=7"] = {"model": f"mysticalagriculture:block/{name}_crop"}
    W(MA_ASSETS / f"blockstates/{name}_crop.json", {"variants": crop_models})
    W(MA_ASSETS / f"models/block/{name}_crop.json", {"parent": "mysticalagriculture:block/mystical_resource_crop_7",
                                                      "textures": {"flower": f"mysticalagriculture:block/{flower_blank}"}})
    W(MA_ASSETS / f"models/item/{name}_essence.json", {"parent": "minecraft:item/generated",
                                                        "textures": {"layer0": f"mysticalagriculture:item/{essence_blank}"}})
    W(MA_ASSETS / f"models/item/{name}_seeds.json", {"parent": "minecraft:item/generated",
                                                      "textures": {"layer0": "mysticalagriculture:item/mystical_seeds"}})
    flower = f"{name}_flower"
    W(ASSETS / f"blockstates/{flower}.json", {"variants": {"": {"model": f"mysticalbees:block/{flower}"}}})
    W(ASSETS / f"models/block/{flower}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
                                                "textures": {"cross": f"mysticalbees:block/{flower}"}})
    item_model(flower, texture=f"mysticalbees:block/{flower}")
    W(DATA / f"mysticalbees/loot_tables/blocks/{flower}.json", self_drop(flower))
    W(DATA / f"mysticalbees/recipes/{flower}.json", {"type": "minecraft:crafting_shapeless", "ingredients": [
        {"item": f"mysticalagriculture:{name}_essence"}, {"item": "minecraft:dandelion"}],
        "result": {"item": f"mysticalbees:{flower}", "count": 1}})
    merge_values(DATA / "minecraft/tags/blocks/small_flowers.json", [f"mysticalbees:{flower}"])
    merge_values(DATA / "minecraft/tags/items/small_flowers.json", [f"mysticalbees:{flower}"])
    if flower_tag:
        merge_values(DATA / f"mysticalbees/tags/blocks/flowers/{flower_tag}.json", [f"mysticalbees:{flower}"])
    item_model(pollen, texture=f"mysticalbees:item/{pollen}")
    lang[f"crop.mysticalbees.{name}"] = title
    lang[f"block.mysticalbees.{flower}"] = f"{title} Flower"
    lang[f"item.mysticalbees.{pollen}"] = pollen_title
    lang[f"tooltip.mysticalbees.{pollen}"] = pollen_tip


# ---------------------------------------------------------------- decorations
def cube(name, model):
    W(ASSETS / f"models/block/{name}.json", model)
    W(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"mysticalbees:block/{name}"}}})
    item_model(name, parent=f"mysticalbees:block/{name}")
    W(DATA / f"mysticalbees/loot_tables/blocks/{name}.json", self_drop(name))


def stairs(name, texture):
    for m, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        W(ASSETS / f"models/block/{name}{m}.json", {"parent": f"minecraft:block/{parent}",
            "textures": {"bottom": texture, "top": texture, "side": texture}})
    rot = {"east": 0, "south": 90, "west": 180, "north": 270}
    variants = {}
    for facing, y in rot.items():
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                model = f"mysticalbees:block/{name}" + ("_inner" if shape.startswith("inner") else "_outer" if shape.startswith("outer") else "")
                yy = y
                if shape in ("inner_left", "outer_left"):
                    yy = (y + 270) % 360
                if half == "top":
                    if shape in ("inner_right", "outer_right"):
                        yy = (y + 90) % 360
                    elif shape in ("inner_left", "outer_left"):
                        yy = y
                v = {"model": model}
                if half == "top":
                    v["x"] = 180
                if yy:
                    v["y"] = yy
                if half == "top" or yy:
                    v["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = v
    W(ASSETS / f"blockstates/{name}.json", {"variants": variants})
    item_model(name, parent=f"mysticalbees:block/{name}")
    W(DATA / f"mysticalbees/loot_tables/blocks/{name}.json", self_drop(name))


def slab(name, texture, full):
    W(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/slab",
        "textures": {"bottom": texture, "top": texture, "side": texture}})
    W(ASSETS / f"models/block/{name}_top.json", {"parent": "minecraft:block/slab_top",
        "textures": {"bottom": texture, "top": texture, "side": texture}})
    W(ASSETS / f"blockstates/{name}.json", {"variants": {
        "type=bottom": {"model": f"mysticalbees:block/{name}"},
        "type=top": {"model": f"mysticalbees:block/{name}_top"},
        "type=double": {"model": f"mysticalbees:block/{full}"}}})
    item_model(name, parent=f"mysticalbees:block/{name}")
    W(DATA / f"mysticalbees/loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:item", "name": f"mysticalbees:{name}", "functions": [
            {"function": "minecraft:set_count", "count": 2, "add": False, "conditions": [
                {"condition": "minecraft:block_state_property", "block": f"mysticalbees:{name}", "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]}]}]})


def candle(name):
    templates = {1: "template_candle", 2: "template_two_candles", 3: "template_three_candles", 4: "template_four_candles"}
    words = {1: "one", 2: "two", 3: "three", 4: "four"}
    variants = {}
    for n, t in templates.items():
        for lit in (False, True):
            tex = f"mysticalbees:block/{name}" + ("_lit" if lit else "")
            model = f"{name}_{words[n]}_candle" + ("_lit" if lit else "")
            W(ASSETS / f"models/block/{model}.json", {"parent": f"minecraft:block/{t}", "render_type": "minecraft:cutout",
                                                        "textures": {"all": tex, "particle": tex}})
            variants[f"candles={n},lit={'true' if lit else 'false'}"] = {"model": f"mysticalbees:block/{model}"}
    W(ASSETS / f"blockstates/{name}.json", {"variants": variants})
    item_model(name, texture=f"mysticalbees:item/{name}")
    W(DATA / f"mysticalbees/loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:item", "name": f"mysticalbees:{name}", "functions": [
            {"function": "minecraft:set_count", "count": c, "add": False, "conditions": [
                {"condition": "minecraft:block_state_property", "block": f"mysticalbees:{name}", "properties": {"candles": str(c)}}]}
            for c in (2, 3, 4)] + [{"function": "minecraft:explosion_decay"}]}]}]})


def lantern(name):
    tex = f"mysticalbees:block/{name}"
    W(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/template_lantern", "render_type": "minecraft:cutout",
                                                "textures": {"lantern": tex}})
    W(ASSETS / f"models/block/{name}_hanging.json", {"parent": "minecraft:block/template_hanging_lantern",
                                                        "render_type": "minecraft:cutout", "textures": {"lantern": tex}})
    W(ASSETS / f"blockstates/{name}.json", {"variants": {
        "hanging=false": {"model": f"mysticalbees:block/{name}"},
        "hanging=true": {"model": f"mysticalbees:block/{name}_hanging"}}})
    item_model(name, texture=f"mysticalbees:item/{name}")
    W(DATA / f"mysticalbees/loot_tables/blocks/{name}.json", self_drop(name))
    W(ASSETS / f"textures/block/{name}.png.mcmeta", {"animation": {"frametime": 8}})


def shaped(name, pattern, key, result, count=1):
    W(DATA / f"mysticalbees/recipes/{name}.json", {"type": "minecraft:crafting_shaped", "category": "building",
        "pattern": pattern, "key": key, "result": {"item": result, "count": count}})


def cut(name, ingredient, result, count=1):
    W(DATA / f"mysticalbees/recipes/stonecutting/{name}.json", {"type": "minecraft:stonecutting",
        "ingredient": {"item": ingredient}, "result": result, "count": count})


def decorations(lang):
    mb = lambda n: f"mysticalbees:{n}"
    tex = lambda n: f"mysticalbees:block/{n}"
    cube("smooth_beeswax", {"parent": "minecraft:block/cube_all", "textures": {"all": tex("smooth_beeswax")}})
    cube("carved_beeswax", {"parent": "minecraft:block/cube_column",
                            "textures": {"side": tex("carved_beeswax"), "end": tex("smooth_beeswax")}})
    cube("beeswax_tiles", {"parent": "minecraft:block/cube_all", "textures": {"all": tex("beeswax_tiles")}})
    stairs("smooth_beeswax_stairs", tex("smooth_beeswax"))
    slab("smooth_beeswax_slab", tex("smooth_beeswax"), "smooth_beeswax")
    stairs("beeswax_tile_stairs", tex("beeswax_tiles"))
    slab("beeswax_tile_slab", tex("beeswax_tiles"), "beeswax_tiles")
    candle("glow_wax_candle")
    candle("soul_wax_candle")
    lantern("moonpetal_lantern")

    # recipes shaped like what they make (owner, 22 Dec)
    wax = {"tag": "forge:wax"}
    shaped("smooth_beeswax", ["WW", "WW"], {"W": wax}, mb("smooth_beeswax"))
    shaped("beeswax_tiles", ["SS", "SS"], {"S": {"item": mb("smooth_beeswax")}}, mb("beeswax_tiles"), 4)
    shaped("carved_beeswax", ["S", "S"], {"S": {"item": mb("smooth_beeswax_slab")}}, mb("carved_beeswax"))
    shaped("smooth_beeswax_stairs", ["S  ", "SS ", "SSS"], {"S": {"item": mb("smooth_beeswax")}}, mb("smooth_beeswax_stairs"), 4)
    shaped("smooth_beeswax_slab", ["SSS"], {"S": {"item": mb("smooth_beeswax")}}, mb("smooth_beeswax_slab"), 6)
    shaped("beeswax_tile_stairs", ["T  ", "TT ", "TTT"], {"T": {"item": mb("beeswax_tiles")}}, mb("beeswax_tile_stairs"), 4)
    shaped("beeswax_tile_slab", ["TTT"], {"T": {"item": mb("beeswax_tiles")}}, mb("beeswax_tile_slab"), 6)
    shaped("glow_wax_candle", ["S", "G"], {"S": {"item": "minecraft:string"}, "G": {"item": mb("glow_wax")}}, mb("glow_wax_candle"))
    shaped("soul_wax_candle", ["S", "W"], {"S": {"item": "minecraft:string"}, "W": {"item": mb("soul_wax")}}, mb("soul_wax_candle"))
    shaped("moonpetal_lantern", ["NNN", "NMN", "NNN"], {"N": {"item": "minecraft:iron_nugget"}, "M": {"item": mb("moonpetal")}},
           mb("moonpetal_lantern"))
    cut("beeswax_tiles", mb("smooth_beeswax"), mb("beeswax_tiles"))
    cut("carved_beeswax", mb("smooth_beeswax"), mb("carved_beeswax"))
    cut("smooth_beeswax_stairs", mb("smooth_beeswax"), mb("smooth_beeswax_stairs"))
    cut("smooth_beeswax_slab", mb("smooth_beeswax"), mb("smooth_beeswax_slab"), 2)
    cut("beeswax_tile_stairs", mb("beeswax_tiles"), mb("beeswax_tile_stairs"))
    cut("beeswax_tile_slab", mb("beeswax_tiles"), mb("beeswax_tile_slab"), 2)
    cut("beeswax_tile_stairs_from_smooth", mb("smooth_beeswax"), mb("beeswax_tile_stairs"))
    cut("beeswax_tile_slab_from_smooth", mb("smooth_beeswax"), mb("beeswax_tile_slab"), 2)

    for kind in ("blocks", "items"):
        merge_values(DATA / f"minecraft/tags/{kind}/stairs.json", [mb("smooth_beeswax_stairs"), mb("beeswax_tile_stairs")])
        merge_values(DATA / f"minecraft/tags/{kind}/slabs.json", [mb("smooth_beeswax_slab"), mb("beeswax_tile_slab")])
    # the block tag lets flint and steel light them; the item tag stays vanilla's (cakes only take vanilla candles)
    merge_values(DATA / "minecraft/tags/blocks/candles.json", [mb("glow_wax_candle"), mb("soul_wax_candle")])
    merge_values(DATA / "minecraft/tags/blocks/mineable/pickaxe.json", [mb("moonpetal_lantern")])
    # a lit Soul Wax candle is soul fire, which Grave Bees already take as their flower
    merge_values(DATA / "mysticalbees/tags/blocks/flowers/grave.json", [mb("soul_wax_candle")])

    lang.update({
        "block.mysticalbees.smooth_beeswax": "Smooth Beeswax",
        "block.mysticalbees.smooth_beeswax_stairs": "Smooth Beeswax Stairs",
        "block.mysticalbees.smooth_beeswax_slab": "Smooth Beeswax Slab",
        "block.mysticalbees.carved_beeswax": "Carved Beeswax",
        "block.mysticalbees.beeswax_tiles": "Beeswax Tiles",
        "block.mysticalbees.beeswax_tile_stairs": "Beeswax Tile Stairs",
        "block.mysticalbees.beeswax_tile_slab": "Beeswax Tile Slab",
        "block.mysticalbees.glow_wax_candle": "Glow Wax Candle",
        "block.mysticalbees.soul_wax_candle": "Soul Wax Candle",
        "block.mysticalbees.moonpetal_lantern": "Moonpetal Lantern",
        "tooltip.mysticalbees.glow_wax_candle": "Light without fire: it comes lit, a bare hand turns it off and on again, "
                                                "and it keeps glowing underwater.",
        "tooltip.mysticalbees.soul_wax_candle": "Lit like any candle, but burns with a soul-blue flame. Grave Bees take "
                                                "it as their flower.",
    })


# ---------------------------------------------------------------- essence uses before the sets (owner, 22 Dec: "Add the resources")
ESSENCE_USES = {
    # recipe name: (pattern, extra key items, result, count)
    "cinderbloom": [("blaze_powder", ["E E", " E "], {}, "minecraft:blaze_powder", 6),
                    ("magma_cream", [" E ", "ESE", " E "], {"S": "minecraft:slime_ball"}, "minecraft:magma_cream", 4)],
    "rimebloom": [("packed_ice", ["EE", "EE"], {}, "minecraft:packed_ice", 8),
                  ("blue_ice", [" E ", "EPE", " E "], {"P": "minecraft:packed_ice"}, "minecraft:blue_ice", 2)],
    "mossbloom": [("moss_block", ["EE", "EE"], {}, "minecraft:moss_block", 8),
                  ("mossy_cobblestone", ["CCC", "CEC", "CCC"], {"C": "minecraft:cobblestone"}, "minecraft:mossy_cobblestone", 8)],
    "duskshade": [("soul_soil", ["EE", "EE"], {}, "minecraft:soul_soil", 8),
                  ("bone", ["E", "E", "E"], {}, "minecraft:bone", 6)],
}
# each essence also counts for one kind of Iron's Spells rune
RUNE_FOCUS = {"cinderbloom": "fire_focus", "rimebloom": "ice_focus", "mossbloom": "nature_focus", "duskshade": "blood_focus"}


def essence_uses():
    for hybrid, recipes in ESSENCE_USES.items():
        for name, pattern, extra, result, count in recipes:
            key = {"E": {"item": f"mysticalagriculture:{hybrid}_essence"}}
            key.update({k: {"item": v} for k, v in extra.items()})
            W(DATA / f"mysticalbees/recipes/essence/{hybrid}_{name}.json", {"type": "minecraft:crafting_shaped",
                "category": "misc", "pattern": pattern, "key": key, "result": {"item": result, "count": count}})
        merge_values(DATA / f"irons_spellbooks/tags/items/{RUNE_FOCUS[hybrid]}.json", [f"mysticalagriculture:{hybrid}_essence"])


def main():
    lang_p = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_p.read_text())
    for name, args in HYBRIDS.items():
        hybrid(name, *args, lang)
    decorations(lang)
    essence_uses()
    lang["jade.mysticalbees.help.moonpetal"] = "A Moonpetal by its hive calms it"
    lang["tooltip.mysticalbees.frost_bloom"] = ("Grows wild only in frozen biomes, and gives off a faint cold mist. Rime "
                                                "and Frost Bees use it as their flower.")
    lang_p.write_text(json.dumps(lang, indent=1, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    main()
