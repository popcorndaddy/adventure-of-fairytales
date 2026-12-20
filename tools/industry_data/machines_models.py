"""Block models for the two machines, converted from the approved part lists (tools/industry_art/v4/machines.py).
Parts are (x0,y0,z0,x1,y1,z1, top, front, side) with the front on +z; Minecraft models face north, so z is mirrored."""
M = "aof_industry"
TEX = {"panel": f"{M}:block/machine_panel", "panel2": f"{M}:block/machine_panel_alt", "plain": f"{M}:block/machine_panel_plain",
       "band": f"{M}:block/machine_brass_band", "brass": f"{M}:block/machine_brass", "dark": f"{M}:block/machine_soot",
       "gear": f"{M}:block/machine_gear",
       # the redesigned press (owner, 19 Dec 22:02; tools/industry_art/stage1/press_art.py)
       "trim": f"{M}:block/press_trim", "post": f"{M}:block/press_post", "beam": f"{M}:block/press_beam",
       "base": f"{M}:block/press_base", "wheel": f"{M}:block/press_wheel"}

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
# The Mechanical Press, redesigned (owner, 19 Dec 22:02): an open four-post press. A deep brown base with a brass
# rim; a stepped steel bed; four steel posts with brass collars; dark iron beams with brass tops round the top; a
# crossbar carrying the screw; side rails a Hand Crank can sit on; brass knobs on the corners.
POSTS = [(x, z) for x in (1, 13) for z in (1, 13)]
PRESS = [
    (0, 0, 0, 16, 2.5, 16, "base", "base", "base"),                      # base
    (0, 2.5, 0, 16, 3, 1, "trim", "trim", "trim"),                       # brass rim round the base's top edge
    (0, 2.5, 15, 16, 3, 16, "trim", "trim", "trim"),
    (0, 2.5, 1, 1, 3, 15, "trim", "trim", "trim"),
    (15, 2.5, 1, 16, 3, 15, "trim", "trim", "trim"),
    (3, 2.5, 3, 13, 4, 13, "post", "post", "post"),                      # bed, lower step
    (4, 4, 4, 12, 5, 12, "beam", "post", "post"),                        # bed, the die face
    *[(x, 3, z, x + 2, 13, z + 2, "post", "post", "post") for x, z in POSTS],
    *[(x - 0.5, 3, z - 0.5, x + 2.5, 4.5, z + 2.5, "trim", "trim", "trim") for x, z in POSTS],     # foot collars
    *[(x - 0.5, 11.5, z - 0.5, x + 2.5, 13, z + 2.5, "trim", "trim", "trim") for x, z in POSTS],  # head collars
    (0, 13, 0, 16, 15.5, 3, "beam", "beam", "beam"),                     # front beam
    (0, 13, 13, 16, 15.5, 16, "beam", "beam", "beam"),                   # back beam
    (0, 13, 3, 3, 15.5, 13, "beam", "beam", "beam"),                     # left beam
    (13, 13, 3, 16, 15.5, 13, "beam", "beam", "beam"),                   # right beam
    (0, 15.5, 0, 16, 16, 3, "trim", "trim", "trim"),                     # thin brass caps on the beams
    (0, 15.5, 13, 16, 16, 16, "trim", "trim", "trim"),
    (0, 15.5, 3, 3, 16, 13, "trim", "trim", "trim"),
    (13, 15.5, 3, 16, 16, 13, "trim", "trim", "trim"),
    (3, 13.5, 6.5, 13, 15.5, 9.5, "beam", "beam", "beam"),               # crossbar under the screw
    (6, 15.5, 6, 10, 16, 10, "trim", "trim", "trim"),                    # brass boss where the screw comes through
    (0, 7.5, 3, 1, 8.5, 13, "post", "post", "post"),                     # tie rods (a Hand Crank sits on one)
    (15, 7.5, 3, 16, 8.5, 13, "post", "post", "post"),
    *[(x + 0.25, 16, z + 0.25, x + 1.75, 17, z + 1.75, "trim", "trim", "trim") for x, z in POSTS],  # corner knobs
]
PRESS_HEAD = [(7, 10, 7, 9, 13.5, 9, "post", "post", "post"),         # screw rod: rides up into the crossbar
              (4, 9, 4, 12, 10, 12, "post", "post", "post"),          # platen
              (5, 8, 5, 11, 9, 11, "beam", "beam", "beam")]           # the striking face; the renderer lowers it all
PRESS_WHEEL = [(7, 16, 7, 9, 18.5, 9, "post", "post", "post"),        # spindle up through the boss
               (5.5, 18.5, 5.5, 10.5, 20, 10.5, "wheel", "wheel", "wheel")]  # hand-wheel   # hand-wheel: turns while the press works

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
    if parts and parts[0][6] == "base": particle = "post"
    t = dict(TEX)
    if front: t["front"] = front
    t["particle"] = t[particle]
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": t, "elements": elements(parts)}

TIERS = ("iron", "emberbrass", "moonsilver")

def tiered(m, tier):
    """The same model with the brass trim swapped for the tier's metal (moving parts keep their brass)."""
    m = dict(m); t = dict(m["textures"])
    t["band"] = f"{M}:block/machine_brass_band_{tier}"; t["brass"] = f"{M}:block/machine_brass_{tier}"
    t["trim"] = f"{M}:block/press_trim_{tier}"
    m["textures"] = t
    return m

def write_tiers(w, A):
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for tier in TIERS:
        for base, parts, item_parts, front, front_on in (
                ("hearth_smelter", SMELTER, SMELTER + SMELTER_GEAR, f"{M}:block/hearth_smelter_front", f"{M}:block/hearth_smelter_front_on"),
                ("mechanical_press", PRESS, PRESS + PRESS_HEAD + PRESS_WHEEL, None, None)):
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
    w(f"{A}/models/block/mechanical_press_wheel.json", model(PRESS_WHEEL))
    # inventory icons: the whole machine, moving parts included
    w(f"{A}/models/item/hearth_smelter.json", model(SMELTER + SMELTER_GEAR, f"{M}:block/hearth_smelter_front"))
    w(f"{A}/models/item/mechanical_press.json", model(PRESS + PRESS_HEAD + PRESS_WHEEL))
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for name, lit_model in (("hearth_smelter", "hearth_smelter_on"), ("mechanical_press", "mechanical_press")):
        v = {}
        for f, y in rot.items():
            for lit in ("false", "true"):
                m = {"model": f"{M}:block/{lit_model if lit == 'true' else name}"}
                if y: m["y"] = y
                v[f"facing={f},lit={lit}"] = m
        w(f"{A}/blockstates/{name}.json", {"variants": v})
