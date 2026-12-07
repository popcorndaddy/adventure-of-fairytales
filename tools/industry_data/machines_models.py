"""Block models for the two machines, converted from the approved part lists (tools/industry_art/v4/machines.py).
Parts are (x0,y0,z0,x1,y1,z1, top, front, side) with the front on +z; Minecraft models face north, so z is mirrored."""
M = "aof_industry"
TEX = {"panel": f"{M}:block/machine_panel", "panel2": f"{M}:block/machine_panel_alt", "plain": f"{M}:block/machine_panel_plain",
       "band": f"{M}:block/machine_brass_band", "brass": f"{M}:block/machine_brass", "dark": f"{M}:block/machine_soot",
       "gear": f"{M}:block/machine_gear"}

SMELTER = [
    (0, 0, 0, 16, 2, 16, "band", "band", "band"),
    (1, 2, 1, 15, 12, 15, "panel", "front", "panel2"),
    (0, 12, 0, 16, 13, 16, "band", "band", "band"),
    (1, 13, 1, 15, 14, 15, "plain", "plain", "plain"),
    (9, 14, 2, 13, 16, 6, "dark", "plain", "plain"),
    (0, 2, 14, 2, 12, 16, "brass", "brass", "brass"),
    (14, 2, 14, 16, 12, 16, "brass", "brass", "brass"),
    (14, 2, 0, 16, 12, 2, "brass", "brass", "brass"),
    (0, 2, 0, 2, 12, 2, "brass", "brass", "brass"),          # fourth corner post (hidden in the approved view)
]
SMELTER_GEAR = [(15, 3, 4, 16, 11, 12, None, None, "gear")]
PRESS = [
    (0, 0, 0, 16, 3, 16, "band", "band", "band"),
    (1, 3, 1, 15, 4, 15, "plain", "plain", "plain"),
    (4, 4, 6, 12, 5, 14, "brass", "brass", "brass"),
    (1, 4, 0, 15, 15, 5, "panel2", "panel", "panel2"),
    (0, 15, 0, 16, 16, 6, "brass", "band", "band"),
    (1, 4, 5, 2, 15, 5.01, None, "brass", None),
    (14, 4, 5, 15, 15, 5.01, None, "brass", None),
    (6, 12, 5, 10, 15, 12, "panel2", "plain", "plain"),
]
PRESS_HEAD = [(7, 11, 9, 9, 15, 11, "plain", "plain", "plain"),       # rod: slides up into the arm
              (5, 9, 7, 11, 11, 13, "brass", "brass", "brass")]       # head at rest; the renderer lowers it
PRESS_GEAR = [(15, 5, 0, 16, 13, 8, None, None, "gear")]

def elements(parts, front_key="front"):
    out = []
    for x0, y0, z0, x1, y1, z1, top, front, side in parts:
        e = {"from": [x0, y0, 16 - z1], "to": [x1, y1, 16 - z0], "faces": {}}
        F = e["faces"]
        if side == "gear":                                         # flat gear: full texture on both sides of the plate
            F["east"] = {"texture": "#gear", "uv": [0, 0, 16, 16]}
            F["west"] = {"texture": "#gear", "uv": [16, 0, 0, 16]}
            out.append(e); continue
        if top: F["up"] = {"texture": f"#{top}"}; F["down"] = {"texture": f"#{top}"}
        if front: F["north"] = {"texture": f"#{front}"}
        if side:
            F["east"] = {"texture": f"#{side}"}; F["west"] = {"texture": f"#{side}"}
            F["south"] = {"texture": f"#{side}"}
        out.append(e)
    return out

def model(parts, front=None, particle="panel"):
    t = dict(TEX)
    if front: t["front"] = front
    t["particle"] = t[particle]
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": t, "elements": elements(parts)}

TIERS = ("iron", "emberbrass", "moonsilver")

def tiered(m, tier):
    """The same model with the brass trim swapped for the tier's metal (moving parts keep their brass)."""
    m = dict(m); t = dict(m["textures"])
    t["band"] = f"{M}:block/machine_brass_band_{tier}"; t["brass"] = f"{M}:block/machine_brass_{tier}"
    m["textures"] = t
    return m

def write_tiers(w, A):
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for tier in TIERS:
        for base, parts, item_parts, front, front_on in (
                ("hearth_smelter", SMELTER, SMELTER + SMELTER_GEAR, f"{M}:block/hearth_smelter_front", f"{M}:block/hearth_smelter_front_on"),
                ("mechanical_press", PRESS, PRESS + PRESS_HEAD + PRESS_GEAR, None, None)):
            name = f"{tier}_{base}"
            w(f"{A}/models/block/{name}.json", tiered(model(parts, front), tier))
            if front_on: w(f"{A}/models/block/{name}_on.json", tiered(model(parts, front_on), tier))
            w(f"{A}/models/item/{name}.json", tiered(model(item_parts, front), tier))
            v = {}
            for f, y in rot.items():
                for lit in ("false", "true"):
                    mm = {"model": f"{M}:block/{name}_on" if (lit == "true" and front_on) else f"{M}:block/{name}"}
                    if y: mm["y"] = y
                    v[f"facing={f},lit={lit}"] = mm
            w(f"{A}/blockstates/{name}.json", {"variants": v})

def write(w, A):
    write_tiers(w, A)
    w(f"{A}/models/block/hearth_smelter.json", model(SMELTER, f"{M}:block/hearth_smelter_front"))
    w(f"{A}/models/block/hearth_smelter_on.json", model(SMELTER, f"{M}:block/hearth_smelter_front_on"))
    w(f"{A}/models/block/hearth_smelter_gear.json", model(SMELTER_GEAR))
    w(f"{A}/models/block/mechanical_press.json", model(PRESS))
    w(f"{A}/models/block/mechanical_press_head.json", model(PRESS_HEAD))
    w(f"{A}/models/block/mechanical_press_gear.json", model(PRESS_GEAR))
    # inventory icons: the whole machine, moving parts included
    w(f"{A}/models/item/hearth_smelter.json", model(SMELTER + SMELTER_GEAR, f"{M}:block/hearth_smelter_front"))
    w(f"{A}/models/item/mechanical_press.json", model(PRESS + PRESS_HEAD + PRESS_GEAR))
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for name, lit_model in (("hearth_smelter", "hearth_smelter_on"), ("mechanical_press", "mechanical_press")):
        v = {}
        for f, y in rot.items():
            for lit in ("false", "true"):
                m = {"model": f"{M}:block/{lit_model if lit == 'true' else name}"}
                if y: m["y"] = y
                v[f"facing={f},lit={lit}"] = m
        w(f"{A}/blockstates/{name}.json", {"variants": v})
