"""Block models for the two machines, converted from the approved part lists (tools/industry_art/v4/machines.py).
Parts are (x0,y0,z0,x1,y1,z1, top, front, side) with the front on +z; Minecraft models face north, so z is mirrored."""
M = "aof_industry"
TEX = {"panel": f"{M}:block/machine_panel", "panel2": f"{M}:block/machine_panel_alt", "plain": f"{M}:block/machine_panel_plain",
       "band": f"{M}:block/machine_brass_band", "brass": f"{M}:block/machine_brass", "dark": f"{M}:block/machine_soot",
       "gear": f"{M}:block/machine_gear",
       # the redesigned press (owner, 19 Dec 22:02; tools/industry_art/stage1/press_art.py)
       "trim": f"{M}:block/press_trim", "post": f"{M}:block/press_post", "beam": f"{M}:block/press_beam",
       "base": f"{M}:block/press_base", "plate": f"{M}:block/press_plate", "platen": f"{M}:block/press_platen"}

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
# The Mechanical Press, redesigned (owner, 19 Dec 22:09, from his concept render; inspiration, not a copy): an open
# four-post press. A dark slate base with a copper strip and a grey platform; a stepped steel bed; four light steel
# posts on copper feet, with copper collars and dark caps; dark beams front and back, copper beams along the sides with
# rivets, a grey top plate and a copper hub where the screw comes through. The Hand Crank sits on top of it.
POSTS = [(x, z) for x in (1, 13) for z in (1, 13)]
PRESS = [
    (0, 0, 0, 16, 1.5, 16, "base", "base", "base"),                      # base
    (0, 1.5, 0, 16, 2, 16, "trim", "trim", "trim"),                      # copper strip
    (0.5, 2, 0.5, 15.5, 3, 15.5, "plate", "plate", "plate"),             # platform
    (2.5, 3, 2.5, 13.5, 3.5, 13.5, "post", "post", "post"),              # bed: outer step
    (3.5, 3.5, 3.5, 12.5, 4, 12.5, "beam", "beam", "beam"),              # bed: dark frame
    (4.5, 4, 4.5, 11.5, 4.5, 11.5, "post", "post", "post"),              # bed: the die face
    *[(x - 0.5, 3, z - 0.5, x + 2.5, 4.5, z + 2.5, "trim", "trim", "trim") for x, z in POSTS],     # copper feet
    *[(x, 4.5, z, x + 2, 12.5, z + 2, "post", "post", "post") for x, z in POSTS],                 # posts
    *[(x - 0.5, 12.5, z - 0.5, x + 2.5, 13.5, z + 2.5, "trim", "trim", "trim") for x, z in POSTS],  # collars
    *[(x - 0.5, 13.5, z - 0.5, x + 2.5, 15, z + 2.5, "beam", "beam", "beam") for x, z in POSTS],    # caps
    (2.5, 13.5, 1, 13.5, 15, 3, "beam", "beam", "beam"),                 # back beam
    (2.5, 13.5, 13, 13.5, 15, 15, "beam", "beam", "beam"),               # front beam
    (0.5, 15, 0.5, 3.5, 16, 15.5, "trim", "trim", "trim"),               # copper side beams
    (12.5, 15, 0.5, 15.5, 16, 15.5, "trim", "trim", "trim"),
    (3.5, 15, 3, 12.5, 15.5, 13, "plate", "plate", "plate"),             # top plate
    (5.5, 15.5, 5.5, 10.5, 16, 10.5, "trim", "trim", "trim"),            # copper hub
    *[(x + 0.5, 16, z + 0.5, x + 1.5, 16.5, z + 1.5, "trim", "trim", "trim") for x, z in POSTS],   # rivets
]
PRESS_HEAD = [(7, 10.5, 7, 9, 15, 9, "post", "post", "post"),         # screw: rides up into the top plate
              (6, 9.5, 6, 10, 10.5, 10, "trim", "trim", "trim"),      # copper block on the screw
              (3, 8, 3, 13, 9.5, 13, "plate", "platen", "plate"),     # platen, brass bolts on its front
              (3.5, 7.5, 3.5, 12.5, 8, 12.5, "beam", "beam", "beam")] # its striking face; the renderer lowers it all
PRESS_WHEEL = [(6.75, 16, 6.75, 9.25, 16.75, 9.25, "post", "post", "post")]   # the nut: turns while the press works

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
