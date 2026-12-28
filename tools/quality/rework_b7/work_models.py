"""Batch 7's working decor: block models, blockstates and item models (vanilla's model format). Every piece faces
north in its model (its front, spout or tap toward -z) and the blockstate turns it; the moving parts are separate
models that client/WorkRenderers turns, about the pivots written beside each one here.
    python3 work_models.py          (writes into mysticalbees-mod/res)"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
A = ROOT / "mysticalbees-mod/res/assets/mysticalbees"
MB = "mysticalbees"
FACES = ("north", "south", "east", "west", "up", "down")

def dump(p, o):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent=1) + "\n")

def el(lo, hi, tex, faces=FACES, rot=None, uvrot=None, uv=None, name=None):
    """A box with the same texture on the listed faces (auto uvs from its position unless uv gives them)."""
    f = {}
    for k in faces:
        d = {"texture": "#" + (tex if isinstance(tex, str) else tex.get(k, tex["all"]))}
        if uv and k in uv: d["uv"] = uv[k]
        if uvrot and k in uvrot: d["rotation"] = uvrot[k]
        f[k] = d
    e = {"from": list(lo), "to": list(hi), "faces": f}
    if rot: e["rotation"] = rot
    if name: e["name"] = name
    return e

def model(name, tex, els, rt="minecraft:cutout", parent=None, display=None, ao=None):
    o = {}
    if parent: o["parent"] = parent
    o["textures"] = tex
    if rt: o["render_type"] = rt
    if ao is not None: o["ambientocclusion"] = ao
    if display: o["display"] = display
    o["elements"] = els
    dump(A / f"models/block/{name}.json", o)

def facing_states(name, extra=None, model_for=None):
    v = {}
    for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for key, m in (extra or {"": name}).items():
            k = f"facing={f}" + ("," + key if key else "")
            e = {"model": f"{MB}:block/{m}"}
            if y: e["y"] = y
            v[k] = e
    dump(A / f"blockstates/{name}.json", {"variants": v})

def item(name, parent=None, layer=None):
    dump(A / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": layer}} if layer
         else {"parent": parent or f"{MB}:block/{name}"})

V = lambda n: f"minecraft:block/{n}"
M = lambda n: f"{MB}:block/{n}"

def honey_tap():
    # body against the wall (z 15-16), spout pointing north; handle turns about the y axis through (8, -, 12)
    t = {"particle": V("stripped_oak_log"), "wood": V("stripped_oak_log"), "end": V("stripped_oak_log_top"), "iron": V("anvil"), "plate": V("oak_planks")}
    els = [el((5, 5, 15), (11, 11, 16), "plate"),
           el((6, 6, 10), (10, 10, 15), {"all": "wood", "north": "end", "south": "end"}, uvrot={"up": 90, "down": 90}),
           el((5.75, 5.75, 12.5), (10.25, 10.25, 13.25), "iron", ("north", "south", "east", "west", "up", "down")),
           el((7, 5, 8.5), (9, 7, 10.25), "wood"),
           el((7.25, 3.75, 8.75), (8.75, 5, 10), {"all": "wood", "down": "end"})]
    model("honey_tap", t, els)
    model("honey_tap_handle", {"particle": V("anvil"), "iron": V("anvil"), "wood": V("stripped_oak_log")},
          [el((7.5, 10, 11.5), (8.5, 11.75, 12.5), "iron"), el((5, 11.75, 11.5), (11, 12.75, 12.5), "wood"),
           el((4.5, 11.5, 11.25), (5.5, 13, 12.75), "wood"), el((10.5, 11.5, 11.25), (11.5, 13, 12.75), "wood")])
    for o in ("false", "true"): pass
    facing_states("honey_tap", {"open=false": "honey_tap", "open=true": "honey_tap"})
    item("honey_tap", parent=M("honey_tap_item"))
    model("honey_tap_item", t | {"iron2": V("iron_block")}, els + [el((7.5, 10, 11.5), (8.5, 11.75, 12.5), "iron"), el((5, 11.75, 11.5), (11, 12.75, 12.5), "wood")],
          display={"gui": {"rotation": [30, 225, 0], "translation": [0, 1, 0], "scale": [0.9, 0.9, 0.9]}})

def honey_pot():
    # a hollow clay pot with its corners cut, so it reads round: floor, walls, a shoulder and a neck round a 4x4 mouth;
    # the honey inside is drawn by the renderer
    t = {"particle": M("honey_pot"), "pot": M("honey_pot"), "top": M("honey_pot_top"), "in": V("terracotta")}
    def ring(x0, x1, y0, y1, w, cut):
        """Four walls of a square ring x0..x1 (same in z), w thick, with corners cut back by cut."""
        return [el((x0 + cut, y0, x0), (x1 - cut, y1, x0 + w), {"all": "pot", "south": "in", "up": "top"}),
                el((x0 + cut, y0, x1 - w), (x1 - cut, y1, x1), {"all": "pot", "north": "in", "up": "top"}),
                el((x0, y0, x0 + cut), (x0 + w, y1, x1 - cut), {"all": "pot", "east": "in", "up": "top"}),
                el((x1 - w, y0, x0 + cut), (x1, y1, x1 - cut), {"all": "pot", "west": "in", "up": "top"})]
    els = [el((4, 0, 4), (12, 1, 12), {"all": "in"})] + ring(3, 13, 1, 9, 1.5, 1) + ring(4, 12, 9, 10, 2, 1) + ring(5, 11, 10, 12, 1, 0.5)
    els += [el((4, 1, 4), (4.5, 9, 4.5), "pot"), el((11.5, 1, 4), (12, 9, 4.5), "pot"), el((4, 1, 11.5), (4.5, 9, 12), "pot"), el((11.5, 1, 11.5), (12, 9, 12), "pot")]
    model("honey_pot", t, els)
    dump(A / "blockstates/honey_pot.json", {"variants": {"": {"model": M("honey_pot")}}})
    item("honey_pot")

def observation_hive():
    t = {"particle": V("stripped_oak_log"), "wood": V("stripped_oak_log"), "end": V("stripped_oak_log_top"), "comb": V("honeycomb_block"), "glass": V("glass")}
    els = [el((0, 0, 5), (2, 16, 11), {"all": "wood", "up": "end", "down": "end"}),
           el((14, 0, 5), (16, 16, 11), {"all": "wood", "up": "end", "down": "end"}),
           el((2, 14, 5), (14, 16, 11), "wood", uvrot={"north": 90, "south": 90}),
           el((2, 0, 5), (14, 2, 11), "wood", uvrot={"north": 90, "south": 90}),
           el((2, 2, 7.5), (14, 14, 8.5), "comb", ("north", "south")),
           el((2, 2, 5.5), (14, 14, 5.5), "glass", ("north", "south")),
           el((2, 2, 10.5), (14, 14, 10.5), "glass", ("north", "south"))]
    model("observation_hive", t, els)
    facing_states("observation_hive")
    item("observation_hive")
    # one crawling bee, lying on the comb's north face with its head toward -y in model space; centred on (8, 8, 7.5)
    model("observation_bee", {"particle": M("observation_bee"), "b": M("observation_bee")}, [
        el((7.25, 7.25, 6.75), (8.75, 9.25, 7.5), "b", uv={"north": [0, 0, 1.5, 2], "south": [0, 0, 1.5, 2], "east": [2, 0, 2.75, 2], "west": [2, 0, 2.75, 2], "up": [3, 0, 4.5, 0.75], "down": [3, 1, 4.5, 1.75]}),
        el((7.4, 6.4, 6.9), (8.6, 7.25, 7.5), "b", uv={"north": [5, 0, 6.2, 0.85], "south": [5, 0, 6.2, 0.85], "east": [5, 1, 5.6, 1.85], "west": [5, 1, 5.6, 1.85], "down": [7, 0, 8.2, 0.6], "up": [7, 0, 8.2, 0.6]}),
        el((5.75, 7.25, 6.6), (7.25, 9, 6.6), "b", ("north", "south"), uv={"north": [9, 0, 10.5, 1.75], "south": [9, 0, 10.5, 1.75]}),
        el((8.75, 7.25, 6.6), (10.25, 9, 6.6), "b", ("north", "south"), uv={"north": [10.5, 0, 9, 1.75], "south": [10.5, 0, 9, 1.75]})], rt="minecraft:cutout")

def candle_rack():
    t = {"particle": V("stripped_spruce_log"), "wood": V("stripped_spruce_log"), "end": V("stripped_spruce_log_top"), "tray": V("spruce_planks"), "iron": V("chain")}
    els = [el((1, 0, 5), (15, 1, 11), "tray"),
           el((1, 1, 5), (15, 2, 6), "tray"), el((1, 1, 10), (15, 2, 11), "tray"),
           el((1, 1, 6), (2, 2, 10), "tray"), el((14, 1, 6), (15, 2, 10), "tray"),
           el((1.5, 1, 7), (3, 15, 9), {"all": "wood", "up": "end", "down": "end"}),
           el((13, 1, 7), (14.5, 15, 9), {"all": "wood", "up": "end", "down": "end"}),
           el((1, 13, 7.25), (15, 14.75, 8.75), {"all": "wood", "east": "end", "west": "end"}, uvrot={"north": 90, "south": 90, "up": 90, "down": 90})]
    for c in (4.25, 6.75, 9.25, 11.75):   # the four hooks the wicks hang from (pivots at y 12.5, z 8)
        els.append(el((c - 0.25, 12.25, 7.75), (c + 0.25, 13, 8.25), "iron", uv={k: [3, 2, 4, 4] for k in FACES}))
    model("candle_rack", t, els)
    facing_states("candle_rack")
    item("candle_rack")

def mead_keg():
    t = {"particle": V("barrel_side"), "side": V("barrel_side"), "end": V("barrel_top"), "log": V("stripped_spruce_log"), "iron": V("anvil"), "wood": V("stripped_oak_log")}
    els = [el((2, 0, 3), (14, 2, 5), "log", uvrot={"north": 90, "south": 90, "up": 90, "down": 90}),
           el((2, 0, 11), (14, 2, 13), "log", uvrot={"north": 90, "south": 90, "up": 90, "down": 90}),
           el((2, 2, 3), (4, 4, 5), "log"), el((12, 2, 3), (14, 4, 5), "log"),
           el((2, 2, 11), (4, 4, 13), "log"), el((12, 2, 11), (14, 4, 13), "log"),
           el((3, 2, 1), (13, 12, 15), {"all": "side", "north": "end", "south": "end"},
              uv={"up": [3, 1, 13, 15], "down": [3, 1, 13, 15], "east": [1, 2, 15, 12], "west": [1, 2, 15, 12]},
              uvrot={"up": 0, "down": 0}),
           el((7, 3.5, 0), (9, 5.5, 1), "wood"), el((7.25, 2.25, 0.25), (8.75, 3.5, 1), "wood"),
           el((7.5, 12, 7.5), (8.5, 12.4, 8.5), "iron", ("up",))]
    model("mead_keg", t, els)
    facing_states("mead_keg")
    item("mead_keg", parent=M("mead_keg_item"))
    model("mead_keg_handle", {"particle": V("anvil"), "iron": V("anvil"), "wood": V("stripped_oak_log")},
          [el((7.6, 5.5, 0.1), (8.4, 6.5, 0.9), "iron"), el((6, 6.5, 0), (10, 7.25, 1), "wood")])
    model("mead_keg_bung", {"particle": V("oak_planks"), "w": V("oak_planks")}, [el((7, 12, 7), (9, 13, 9), "w"), el((7.5, 13, 7.5), (8.5, 13.5, 8.5), "w")])
    model("mead_keg_item", t, els + [el((7.6, 5.5, 0.1), (8.4, 6.5, 0.9), "iron"), el((6, 6.5, 0), (10, 7.25, 1), "wood"), el((7, 12, 7), (9, 13, 9), "wood")])

def spinner():
    t = {"particle": V("barrel_side"), "side": V("barrel_side"), "in": V("spruce_planks"), "log": V("stripped_oak_log"), "end": V("stripped_oak_log_top"), "iron": V("anvil"), "rim": V("barrel_top")}
    els = [el((2, 0, 2), (14, 1, 14), "in"),
           el((2, 1, 2), (14, 12, 3.5), {"all": "side", "south": "in", "up": "in"}),
           el((2, 1, 12.5), (14, 12, 14), {"all": "side", "north": "in", "up": "in"}),
           el((2, 1, 3.5), (3.5, 12, 12.5), {"all": "side", "east": "in", "up": "in"}),
           el((12.5, 1, 3.5), (14, 12, 12.5), {"all": "side", "west": "in", "up": "in"}),
           el((1, 12, 7), (15, 14, 9), {"all": "log", "east": "end", "west": "end"}, uvrot={"north": 90, "south": 90, "up": 90, "down": 90}),
           el((6.5, 14, 6.5), (9.5, 15, 9.5), "iron"),
           el((7, 1.5, 1), (9, 3, 2), "log"), el((7.25, 1, 1.25), (8.75, 1.5, 1.75), "log")]
    model("hand_honey_spinner", t, els)
    facing_states("hand_honey_spinner")
    item("hand_honey_spinner", parent=M("hand_honey_spinner_item"))
    # the crank turns about the y axis through (8, -, 8); the basket inside does too, three times as fast
    crank = [el((7.5, 15, 7.5), (8.5, 16, 8.5), "iron"), el((8, 15.5, 7.5), (12.5, 16.5, 8.5), "iron"), el((11.5, 16.5, 7.5), (12.5, 18.5, 8.5), "log")]
    model("hand_honey_spinner_crank", {"particle": V("anvil"), "iron": V("anvil"), "log": V("stripped_oak_log")}, crank)
    basket = []
    for x0, z0 in ((4.25, 4.25), (11, 4.25), (4.25, 11), (11, 11)):
        basket.append(el((x0, 2, z0), (x0 + 0.75, 11.5, z0 + 0.75), "iron"))
    basket += [el((4.25, 11, 4.25), (11.75, 11.5, 5), "iron"), el((4.25, 11, 11), (11.75, 11.5, 11.75), "iron"),
               el((4.25, 11, 5), (5, 11.5, 11), "iron"), el((11, 11, 5), (11.75, 11.5, 11), "iron"),
               el((7.5, 1, 7.5), (8.5, 12, 8.5), "iron"), el((4.25, 2, 4.25), (11.75, 2.5, 11.75), "iron", ("up", "down"))]
    model("hand_honey_spinner_basket", {"particle": V("iron_block"), "iron": V("chain")}, basket)
    model("hand_honey_spinner_item", t, els + crank)

def wind_chime():
    t = {"particle": V("stripped_oak_log"), "wood": V("stripped_oak_log"), "end": V("stripped_oak_log_top"), "cord": V("tripwire")}
    els = [el((5, 13.5, 5), (11, 14.75, 11), {"all": "wood", "up": "end", "down": "end"}),
           el((7.75, 14.75, 7.75), (8.25, 16, 8.25), "cord", uv={k: [0, 0, 1, 2] for k in FACES})]
    model("comb_wind_chime", t, els)
    dump(A / "blockstates/comb_wind_chime.json", {"variants": {"": {"model": M("comb_wind_chime")}}})
    # each piece hangs from a pivot at (8, 16, 8): a 1-pixel string, scaled to its length by the renderer, and the comb
    model("comb_wind_chime_string", {"particle": V("tripwire"), "c": V("tripwire")}, [el((7.9, 15, 7.9), (8.1, 16, 8.1), "c", ("north", "south", "east", "west"), uv={k: [0, 0, 1, 2] for k in FACES})])
    model("comb_wind_chime_piece", {"particle": V("honeycomb_block"), "c": V("honeycomb_block"), "w": M("smooth_beeswax")},
          [el((7, 13.5, 7.7), (9, 16, 8.3), "c"), el((7.4, 13, 7.75), (8.6, 13.5, 8.25), "w")])
    item("comb_wind_chime", parent=M("comb_wind_chime_item"))
    pieces = []
    import math
    for i, L in enumerate((5, 7, 6, 8, 6)):
        a = math.radians(i * 72); x, z = 8 + 2.25 * math.cos(a), 8 + 2.25 * math.sin(a)
        pieces += [el((x - 0.1, 13.5 - L, z - 0.1), (x + 0.1, 13.5, z + 0.1), "cord", ("north", "south", "east", "west"), uv={k: [0, 0, 1, 2] for k in FACES}),
                   el((x - 1, 11 - L, z - 0.3), (x + 1, 13.5 - L, z + 0.3), "comb")]
    model("comb_wind_chime_item", t | {"comb": V("honeycomb_block")}, els + pieces,
          display={"gui": {"rotation": [30, 225, 0], "translation": [0, -1, 0], "scale": [0.8, 0.8, 0.8]}})

def weathervane():
    # bee_weathervane_<age> layout (16x16): u 0-4 plain copper (post, plate, arms, shaft), N plate [0,13,3,16],
    # arrowhead [4,10,6,13], tail feather [4,13,6,16], and the bee in profile [6,0,16,10], head to the right (north)
    states = {}
    FL = lambda u0, v0, u1, v1: {"east": [u0, v0, u1, v1], "west": [u1, v0, u0, v1]}
    for age in range(4):
        tx = {"particle": M(f"bee_weathervane_{age}"), "c": M(f"bee_weathervane_{age}")}
        post = [el((7.5, 0, 7.5), (8.5, 10, 8.5), "c", uv={k: [3, 0, 4, 10] for k in FACES}),
                el((6, 0, 6), (10, 1, 10), "c", uv={k: [0, 0, 4, 4] if k in ("up", "down") else [0, 0, 4, 1] for k in FACES}),
                el((3, 7.5, 7.75), (13, 8, 8.25), "c", uv={k: [0, 5, 4, 5.5] for k in FACES}),
                el((7.75, 7.5, 3), (8.25, 8, 13), "c", uv={k: [0, 5, 4, 5.5] for k in FACES}),
                el((7.25, 8, 2.25), (8.75, 9.5, 2.75), "c", uv={"north": [0, 13, 3, 16], "south": [3, 13, 0, 16], "east": [0, 13, 1, 16], "west": [0, 13, 1, 16], "up": [0, 13, 3, 14], "down": [0, 13, 3, 14]})]
        model(f"bee_weathervane_{age}", tx, post)
        # the turning top, about the y axis through (8, -, 8): the arrow points into the wind (north at yaw 0), the bee
        # rides the shaft behind the pivot, so like any vane it has more area behind the pivot and swings round
        top = [el((7.75, 10, 7.75), (8.25, 11, 8.25), "c", uv={k: [1, 6, 2, 8] for k in FACES}),
               el((7.75, 11, 2), (8.25, 11.5, 14), "c", uv={k: [0, 9, 4, 9.5] for k in FACES}),
               el((7.9, 9.75, 0.5), (8.1, 12.75, 2.5), "c", ("east", "west"), uv=FL(4, 10, 6, 13)),
               el((7.9, 9.75, 13.5), (8.1, 12.75, 15.5), "c", ("east", "west"), uv=FL(4, 13, 6, 16)),
               el((7.9, 11.5, 4), (8.1, 21.5, 14), "c", ("east", "west"), uv=FL(6, 0, 16, 10))]
        model(f"bee_weathervane_top_{age}", tx, top)
        for w in ("false", "true"): states[f"age={age},waxed={w}"] = {"model": M(f"bee_weathervane_{age}")}
        if age == 0: item_els = post + top
    dump(A / "blockstates/bee_weathervane.json", {"variants": states})
    item("bee_weathervane", parent=M("bee_weathervane_item"))
    model("bee_weathervane_item", {"particle": M("bee_weathervane_0"), "c": M("bee_weathervane_0")}, item_els,
          display={"gui": {"rotation": [20, 250, 0], "translation": [0, -3, 0], "scale": [0.6, 0.6, 0.6]}})

def scarecrow():
    t = {"particle": V("hay_block_side"), "post": V("spruce_log"), "end": V("spruce_log_top")}
    lower = [el((7, 0, 7), (9, 16, 9), {"all": "post", "up": "end", "down": "end"})]
    model("scarecrow_lower", t, lower)
    model("scarecrow_upper", {"particle": V("hay_block_side")}, [], rt=None)
    # the body leans about (8, 0, 8), the top of the post; the head turns about the y axis through (8, -, 8)
    bt = {"particle": V("hay_block_side"), "hay": V("hay_block_side"), "hayt": V("hay_block_top"), "cloth": V("brown_wool"), "post": V("spruce_log"), "end": V("spruce_log_top")}
    body = [el((7, 0, 7), (9, 9, 9), {"all": "post", "up": "end", "down": "end"}),
            el((5, 1, 6.5), (11, 8, 9.5), "cloth"),
            el((5.5, 0, 7), (10.5, 1, 9), "hay"),
            el((0.5, 6, 7.5), (15.5, 7, 8.5), {"all": "post", "east": "end", "west": "end"}, uvrot={"north": 90, "south": 90, "up": 90, "down": 90}),
            el((1.5, 5.25, 7), (5, 7.75, 9), "cloth"), el((11, 5.25, 7), (14.5, 7.75, 9), "cloth"),
            el((0, 4.5, 7.25), (1.5, 7.5, 8.75), "hay"), el((14.5, 4.5, 7.25), (16, 7.5, 8.75), "hay"),
            el((6.5, 7.75, 7), (9.5, 8.5, 9), {"all": "hay", "up": "hayt"})]
    model("scarecrow_body", bt, body)
    ht = {"particle": V("pumpkin_side"), "face": V("carved_pumpkin"), "side": V("pumpkin_side"), "top": V("pumpkin_top"), "hat": V("brown_wool"), "hay": V("hay_block_side")}
    head = [el((5, 8.5, 5), (11, 14, 11), {"all": "side", "north": "face", "up": "top", "down": "top"},
               uv={"north": [2, 2, 14, 13], "south": [2, 2, 14, 13], "east": [2, 2, 14, 13], "west": [2, 2, 14, 13], "up": [2, 2, 14, 14], "down": [2, 2, 14, 14]}),
            el((3.5, 13.75, 3.5), (12.5, 14.5, 12.5), "hat"),
            el((5.5, 14.5, 5.5), (10.5, 17, 10.5), "hat"),
            el((4, 12.5, 10.5), (12, 14, 11.5), "hay")]
    model("scarecrow_head", ht, head)
    v = {}
    for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for h in ("lower", "upper"):
            e = {"model": M(f"scarecrow_{h}")}
            if y: e["y"] = y
            v[f"facing={f},half={h}"] = e
    dump(A / "blockstates/scarecrow.json", {"variants": v})
    up = lambda es: [dict(e, **{"from": [e["from"][0], e["from"][1] + 16, e["from"][2]], "to": [e["to"][0], e["to"][1] + 16, e["to"][2]]}) for e in es]
    model("scarecrow_item", t | bt | ht, lower + up(body) + up(head), parent="minecraft:block/block",
          display={"gui": {"rotation": [20, 205, 0], "translation": [0, -4.5, 0], "scale": [0.4, 0.4, 0.4]},
                   "ground": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.2, 0.2, 0.2]},
                   "fixed": {"rotation": [0, 180, 0], "translation": [0, -4, 0], "scale": [0.4, 0.4, 0.4]},
                   "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 1, 0], "scale": [0.25, 0.25, 0.25]},
                   "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, -2, 0], "scale": [0.3, 0.3, 0.3]}})
    item("scarecrow", parent=M("scarecrow_item"))

def hive_lamp():
    t = {"particle": M("hanging_hive_lamp"), "s": M("hanging_hive_lamp"), "chain": V("chain")}
    # a little woven skep with honey-light glowing through its door; uv rows of hanging_hive_lamp: 0-8 straw rings, 8-12 door, 12-16 top knot
    rings = [((5, 1, 5), (11, 3, 11)), ((4.5, 3, 4.5), (11.5, 5, 11.5)), ((5, 5, 5), (11, 6.5, 11)), ((6, 6.5, 6), (10, 7.5, 10)), ((7, 7.5, 7), (9, 8.5, 9))]
    def lamp(dy):
        es = []
        for i, (lo, hi) in enumerate(rings):
            r0 = (i % 2) * 2
            es.append(el((lo[0], lo[1] + dy, lo[2]), (hi[0], hi[1] + dy, hi[2]), "s",
                         uv={"north": [0, r0, hi[0] - lo[0], r0 + hi[1] - lo[1]], "south": [0, r0, hi[0] - lo[0], r0 + hi[1] - lo[1]],
                             "east": [0, r0, hi[0] - lo[0], r0 + hi[1] - lo[1]], "west": [0, r0, hi[0] - lo[0], r0 + hi[1] - lo[1]],
                             "up": [0, 0, hi[0] - lo[0], hi[2] - lo[2]], "down": [0, 4, 6, 10]}))
        es.append(el((7, 1 + dy, 4.4), (9, 3.5 + dy, 4.5), "s", ("north",), uv={"north": [10.5, 8, 12.5, 10.5]}))
        es.append(el((7.5, 8.5 + dy, 7.5), (8.5, 9.5 + dy, 8.5), "s", uv={k: [13, 12, 14, 13] for k in FACES}))
        return es
    chain = [el((6.5, 10.5, 8), (9.5, 16, 8), "chain", ("north", "south"), rot={"origin": [8, 8, 8], "axis": "y", "angle": 45}, uv={"north": [0, 0, 3, 5.5], "south": [0, 0, 3, 5.5]}),
             el((8, 10.5, 6.5), (8, 16, 9.5), "chain", ("east", "west"), rot={"origin": [8, 8, 8], "axis": "y", "angle": 45}, uv={"east": [0, 0, 3, 5.5], "west": [0, 0, 3, 5.5]})]
    model("hanging_hive_lamp", t, lamp(0))
    model("hanging_hive_lamp_hanging", t, lamp(1) + chain)
    dump(A / "blockstates/hanging_hive_lamp.json", {"variants": {"hanging=false": {"model": M("hanging_hive_lamp")}, "hanging=true": {"model": M("hanging_hive_lamp_hanging")}}})
    item("hanging_hive_lamp")

if __name__ == "__main__":
    for f in (honey_tap, honey_pot, observation_hive, candle_rack, mead_keg, spinner, wind_chime, weathervane, scarecrow, hive_lamp): f()
    item("bee_smoker", layer=f"{MB}:item/bee_smoker")
    print("models written")
