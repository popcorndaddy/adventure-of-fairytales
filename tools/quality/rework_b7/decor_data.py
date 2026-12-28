"""Batch 7's decor building-block data (Mystical Bees rework): blockstates and models (vanilla's own templates), item
models, loot, tags, recipes (cheap and mostly vanilla, owner 27 Dec) and English names. Names match decor/DecorBlocks.java.
    python3 decor_data.py"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
A, D = ROOT / "mysticalbees-mod/res/assets/mysticalbees", ROOT / "mysticalbees-mod/res/data/mysticalbees"
MB = "mysticalbees"

def dump(p, o):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=2) + "\n")

def title(n): return " ".join(w.capitalize() for w in n.split("_"))

blocks, tags = {}, {"stairs": [], "slabs": [], "walls": [], "pickaxe": [], "axe": [], "panes": [], "glass": []}

def model(name, parent, tex, rt=None):
    o = {"parent": parent, "textures": tex}
    if rt: o["render_type"] = rt
    dump(A / f"models/block/{name}.json", o)

def item(name, parent=None):
    dump(A / f"models/item/{name}.json", {"parent": parent or f"{MB}:block/{name}"})

def drop_self(name, slab=False):
    e = {"type": "minecraft:item", "name": f"{MB}:{name}"}
    if slab:
        e["functions"] = [{"function": "minecraft:set_count", "count": 2, "add": False, "conditions": [{"condition": "minecraft:block_state_property",
                           "block": f"{MB}:{name}", "properties": {"type": "double"}}]}, {"function": "minecraft:explosion_decay"}]
    dump(D / f"loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [e],
         "conditions": [{"condition": "minecraft:survives_explosion"}] if not slab else []}]})

def cube(name, tex, tool, rt=None):
    model(name, "minecraft:block/cube_all", {"all": f"{MB}:block/{tex}"}, rt)
    dump(A / f"blockstates/{name}.json", {"variants": {"": {"model": f"{MB}:block/{name}"}}})
    item(name); drop_self(name); tags[tool].append(name); blocks[name] = title(name)

def stairs(name, tex, tool):
    t = {"bottom": f"{MB}:block/{tex}", "top": f"{MB}:block/{tex}", "side": f"{MB}:block/{tex}"}
    for k, p in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")): model(name + k, f"minecraft:block/{p}", t)
    # the blockstate exactly as vanilla's stairs are laid out: Smooth Beeswax Stairs' (phase 4), with this block's models
    ref = json.loads((A / "blockstates/smooth_beeswax_stairs.json").read_text())
    v = json.loads(json.dumps(ref["variants"]).replace(f"{MB}:block/smooth_beeswax_stairs", f"{MB}:block/{name}"))
    dump(A / f"blockstates/{name}.json", {"variants": v})
    item(name); drop_self(name); tags[tool].append(name); tags["stairs"].append(name); blocks[name] = title(name)

def slab(name, base, tex, tool):
    t = {"bottom": f"{MB}:block/{tex}", "top": f"{MB}:block/{tex}", "side": f"{MB}:block/{tex}"}
    model(name, "minecraft:block/slab", t); model(name + "_top", "minecraft:block/slab_top", t)
    dump(A / f"blockstates/{name}.json", {"variants": {"type=bottom": {"model": f"{MB}:block/{name}"}, "type=top": {"model": f"{MB}:block/{name}_top"},
                                                       "type=double": {"model": f"{MB}:block/{base}"}}})
    item(name); drop_self(name, True); tags[tool].append(name); tags["slabs"].append(name); blocks[name] = title(name)

def wall(name, tex, tool):
    t = {"wall": f"{MB}:block/{tex}"}
    for k, p in (("_post", "template_wall_post"), ("_side", "template_wall_side"), ("_side_tall", "template_wall_side_tall")): model(name + k, f"minecraft:block/{p}", t)
    dump(A / f"models/block/{name}_inventory.json", {"parent": "minecraft:block/wall_inventory", "textures": t})
    mp = [{"when": {"up": "true"}, "apply": {"model": f"{MB}:block/{name}_post"}}]
    for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for h, suf in (("low", "_side"), ("tall", "_side_tall")):
            a = {"model": f"{MB}:block/{name}{suf}", "uvlock": True}
            if y: a["y"] = y
            mp.append({"when": {d: h}, "apply": a})
    dump(A / f"blockstates/{name}.json", {"multipart": mp})
    item(name, f"{MB}:block/{name}_inventory"); drop_self(name); tags[tool].append(name); tags["walls"].append(name); blocks[name] = title(name)

def pane(name, glass, tex_top):
    t = {"pane": f"{MB}:block/{glass}", "edge": f"{MB}:block/{tex_top}"}
    for k in ("post", "side", "side_alt", "noside", "noside_alt"): model(f"{name}_{k}", f"minecraft:block/template_glass_pane_{k}", t, "minecraft:translucent")
    mp = [{"apply": {"model": f"{MB}:block/{name}_post"}}]
    for d, m, y in (("north", "side", 0), ("east", "side", 90), ("south", "side_alt", 0), ("west", "side_alt", 90)):
        a = {"model": f"{MB}:block/{name}_{m}"}; a.update({"y": y} if y else {}); mp.append({"when": {d: "true"}, "apply": a})
    for d, m, y in (("north", "noside", 0), ("east", "noside_alt", 0), ("south", "noside_alt", 90), ("west", "noside", 270)):
        a = {"model": f"{MB}:block/{name}_{m}"}; a.update({"y": y} if y else {}); mp.append({"when": {d: "false"}, "apply": a})
    dump(A / f"blockstates/{name}.json", {"multipart": mp})
    dump(A / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MB}:block/{glass}"}})
    dump(D / f"loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MB}:{name}"}],
         "conditions": [{"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]}]})
    tags["panes"].append(name); blocks[name] = title(name)

def glass(name):
    model(name, "minecraft:block/cube_all", {"all": f"{MB}:block/{name}"}, "minecraft:translucent")
    dump(A / f"blockstates/{name}.json", {"variants": {"": {"model": f"{MB}:block/{name}"}}})
    item(name)
    dump(D / f"loot_tables/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MB}:{name}"}],
         "conditions": [{"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]}]})
    tags["glass"].append(name); blocks[name] = title(name)

def lantern(name):
    model(name, "minecraft:block/template_lantern", {"lantern": f"{MB}:block/{name}"}, "minecraft:cutout")
    model(name + "_hanging", "minecraft:block/template_hanging_lantern", {"lantern": f"{MB}:block/{name}"}, "minecraft:cutout")
    dump(A / f"blockstates/{name}.json", {"variants": {"hanging=false": {"model": f"{MB}:block/{name}"}, "hanging=true": {"model": f"{MB}:block/{name}_hanging"}}})
    dump(A / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MB}:item/{name}"}})
    drop_self(name); tags["pickaxe"].append(name); blocks[name] = title(name)

def recipe(name, o):
    o.setdefault("category", "building"); dump(D / f"recipes/decor/{name}.json", o)

def shaped(result, pattern, key, count):
    return {"type": "minecraft:crafting_shaped", "pattern": pattern, "key": {k: ({"tag": v[1:]} if v.startswith("#") else {"item": v}) for k, v in key.items()},
            "result": {"item": f"{MB}:{result}", "count": count}}

def stonecut(src, result, count=1):
    return {"type": "minecraft:stonecutting", "ingredient": {"item": f"{MB}:{src}"}, "result": f"{MB}:{result}", "count": count}

def family(name, prefix, tex, tool, has_wall):
    cube(name, tex, tool); stairs(prefix + "_stairs", tex, tool); slab(prefix + "_slab", name, tex, tool)
    recipe(prefix + "_stairs", shaped(prefix + "_stairs", ["B  ", "BB ", "BBB"], {"B": f"{MB}:{name}"}, 4))
    recipe(prefix + "_slab", shaped(prefix + "_slab", ["BBB"], {"B": f"{MB}:{name}"}, 6))
    recipe(prefix + "_stairs_from_stonecutting", stonecut(name, prefix + "_stairs"))
    recipe(prefix + "_slab_from_stonecutting", stonecut(name, prefix + "_slab", 2))
    if has_wall:
        wall(prefix + "_wall", tex, tool)
        recipe(prefix + "_wall", shaped(prefix + "_wall", ["BBB", "BBB"], {"B": f"{MB}:{name}"}, 6))
        recipe(prefix + "_wall_from_stonecutting", stonecut(name, prefix + "_wall"))

WAX_ITEM = {"soul": f"{MB}:soul_wax", "glow": f"{MB}:glow_wax", "ancient": f"{MB}:ancient_wax"}

def main():
    family("beeswax_bricks", "beeswax_brick", "beeswax_bricks", "axe", True)
    recipe("beeswax_bricks", shaped("beeswax_bricks", ["BB", "BB"], {"B": f"{MB}:smooth_beeswax"}, 4))
    recipe("beeswax_bricks_from_stonecutting", stonecut("smooth_beeswax", "beeswax_bricks"))
    for c in ("soul", "glow", "ancient", "frost"):
        sm, br, ti = f"smooth_{c}_wax", f"{c}_wax_bricks", f"{c}_wax_tiles"
        family(sm, sm, sm, "axe", False); family(br, f"{c}_wax_brick", br, "axe", True); family(ti, f"{c}_wax_tile", ti, "axe", False)
        if c == "frost":   # no Frost Wax item: smooth beeswax chilled with Rime Pollen
            recipe(sm, shaped(sm, ["BBB", "BPB", "BBB"], {"B": f"{MB}:smooth_beeswax", "P": f"{MB}:rime_pollen"}, 8))
        else:
            recipe(sm, shaped(sm, ["WW", "WW"], {"W": WAX_ITEM[c]}, 1))
        recipe(br, shaped(br, ["BB", "BB"], {"B": f"{MB}:{sm}"}, 4)); recipe(ti, shaped(ti, ["BB", "BB"], {"B": f"{MB}:{br}"}, 4))
        recipe(br + "_from_stonecutting", stonecut(sm, br)); recipe(ti + "_from_stonecutting", stonecut(br, ti))
    for s, src in (("stone", "minecraft:stone"), ("deepslate", "minecraft:cobbled_deepslate"), ("blackstone", "minecraft:blackstone")):
        n = f"hive_{s}"; family(n, n, n, "pickaxe", False)
        recipe(n, shaped(n, ["SSS", "SHS", "SSS"], {"S": src, "H": "minecraft:honeycomb"}, 8))
    for w in ("oak", "spruce", "dark_oak"):
        n = f"{w}_comb_panel"; cube(n, n, "axe")
        recipe(n, shaped(n, [" P ", "PHP", " P "], {"P": f"minecraft:{w}_planks", "H": "minecraft:honeycomb"}, 4))
    for g, mid in (("honey_glass", "minecraft:honey_bottle"), ("hex_glass", "minecraft:honeycomb")):
        glass(g); pane(g + "_pane", g, g + "_pane_top")
        recipe(g, shaped(g, ["GGG", "GMG", "GGG"], {"G": "#forge:glass/colorless", "M": mid}, 8))
        recipe(g + "_pane", shaped(g + "_pane", ["GGG", "GGG"], {"G": f"{MB}:{g}"}, 16))
    for n, mid in (("wax_lantern", "minecraft:candle"), ("soul_wax_lantern", f"{MB}:soul_wax_candle")):
        lantern(n)
        recipe(n, shaped(n, ["NNN", "NCN", "NNN"], {"N": "minecraft:gold_nugget", "C": mid}, 1))
    # tags
    def tag(path, names, replace=False):
        p = ROOT / "mysticalbees-mod/res/data" / path
        old = json.loads(p.read_text())["values"] if p.exists() else []
        vals = old + [f"{MB}:{n}" for n in names if f"{MB}:{n}" not in old]
        dump(p, {"replace": False, "values": vals})
    for kind in ("blocks", "items"):
        tag(f"minecraft/tags/{kind}/stairs.json", tags["stairs"]); tag(f"minecraft/tags/{kind}/slabs.json", tags["slabs"]); tag(f"minecraft/tags/{kind}/walls.json", tags["walls"])
    tag("minecraft/tags/blocks/mineable/pickaxe.json", tags["pickaxe"]); tag("minecraft/tags/blocks/mineable/axe.json", tags["axe"])
    tag("forge/tags/blocks/glass_panes.json", tags["panes"]); tag("forge/tags/items/glass_panes.json", tags["panes"])
    tag("minecraft/tags/blocks/impermeable.json", tags["glass"])
    # lang
    p = A / "lang/en_us.json"; s = p.read_text(); old = json.loads(s)
    names = {f"block.{MB}.{k}": v.replace("Wax Brick ", "Wax Brick ") for k, v in blocks.items()}
    new = {a: v for a, v in names.items() if a not in old}
    i = s.rstrip().rindex("}"); s = s[:i].rstrip() + "".join(f",\n  {json.dumps(a)}: {json.dumps(v)}" for a, v in new.items()) + "\n}\n"
    json.loads(s); p.write_text(s)
    print("blocks", len(blocks), "new lang", len(new))

if __name__ == "__main__":
    main()
