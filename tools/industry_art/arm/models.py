"""Block models for the Transfer Arm's moving parts, from the approved preview (tools/industry_art/arm/preview.py, look v4).
Each part's pivot is at (8, 8, 8) so the renderer turns it there; arms reach along -z. Faces use the atlas regions in textures.py.
python3 models.py <models/block folder> <models/item folder>"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import textures as TX
U, FORE, HAND = 10.0, 9.0, 3.5
T = {"a": "aof_industry:block/transfer_arm", "particle": "aof_industry:block/transfer_arm"}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')

def el(lo, hi, faces):
    f = {}
    for n in FACES:
        reg, rot = faces.get(n, faces.get('*'))
        d = {"texture": "#a", "uv": [round(v, 3) for v in TX.uv(reg)]}
        if rot: d["rotation"] = rot
        f[n] = d
    return {"from": [round(v, 3) for v in lo], "to": [round(v, 3) for v in hi], "faces": f}

def shift(e, dx, dy, dz):
    e = json.loads(json.dumps(e)); e["from"] = [e["from"][0] + dx, e["from"][1] + dy, e["from"][2] + dz]; e["to"] = [e["to"][0] + dx, e["to"][1] + dy, e["to"][2] + dz]; return e

BEAM = {'east': ('beam_side', 0), 'west': ('beam_side', 0), 'up': ('beam_top', 90), 'down': ('beam_top', 90), '*': ('band', 0)}
FOREF = {'east': ('fore_side', 0), 'west': ('fore_side', 0), 'up': ('fore_top', 90), 'down': ('fore_top', 90), '*': ('band', 0)}
CHEEK = {'east': ('cheek', 0), 'west': ('cheek', 0), '*': ('band', 0)}
PARTS = {
    # the block itself: the foot (the rest moves)
    "transfer_arm": [el((2, 0, 2), (14, 2, 14), {'up': ('base_top', 0), '*': ('base_side', 0)})],
    # turret, gauge and shoulder cheeks: turn with the yaw about the block's middle, drawn in block space
    "transfer_arm_turret": [el((4, 2, 4), (12, 6, 12), {'up': ('turret_top', 0), '*': ('turret_side', 0)}),
                            el((6, 2.5, 12), (10, 5.5, 12.6), {'south': ('gauge', 0), '*': ('band', 0)}),
                            el((3.5, 6, 5), (5, 12, 11), CHEEK), el((11, 6, 5), (12.5, 12, 11), CHEEK)],
    "transfer_arm_gear": [el((7.75, 5.5, 5.5), (8.25, 10.5, 10.5), {'*': ('gear', 0)})],
    "transfer_arm_upper": [el((5.5, 6.5, 8 - U), (10.5, 9.5, 9.5), BEAM)],
    "transfer_arm_knuckle": [el((5, 6, 6), (11, 10, 10), {'east': ('knuckle', 0), 'west': ('knuckle', 0), '*': ('band', 0)})],
    "transfer_arm_fore": [el((6.5, 6.5, 8 - FORE), (9.5, 9.5, 9), FOREF), el((7.5, 9.5, 8 - FORE + 1), (8.5, 10.5, 7), {'*': ('pipe', 90)})],
    "transfer_arm_housing": [el((6, 4.5, 6), (10, 9, 10), {'north': ('lens', 0), 'south': ('lens', 0), 'up': ('turret_top', 0), '*': ('knuckle', 0)})],
    # the back jaw (hinged at +z); the renderer turns a copy round for the front one
    "transfer_arm_jaw": [el((6, 8 - HAND, 7.25), (10, 8, 8.75), {'east': ('jaw', 90), 'west': ('jaw', 90), '*': ('jaw', 0)}),
                         el((6, 8 - HAND - 1.2, 6.4), (10, 8 - HAND, 8.75), {'*': ('jaw', 0)})],
    # 16 long along -z from the pivot; the renderer stretches them between turret and arm
    "transfer_arm_cylinder": [el((7, 7, -8), (9, 9, 8), {'*': ('cylinder', 90)})],
    "transfer_arm_rod": [el((7.5, 7.5, -8), (8.5, 8.5, 8), {'*': ('rod', 90)})],
}

def item_model():
    """The arm at rest as one model for the inventory: foot, turret, the upper arm standing up, the forearm reaching out."""
    els = PARTS["transfer_arm"] + PARTS["transfer_arm_turret"]
    els.append(el((5.5, 8, 6.5), (10.5, 18, 9.5), {'north': ('beam_top', 0), 'south': ('beam_top', 0), 'east': ('beam_side', 90), 'west': ('beam_side', 90), '*': ('band', 0)}))
    els.append(el((5, 16, 6), (11, 20, 10), {'east': ('knuckle', 0), 'west': ('knuckle', 0), '*': ('band', 0)}))
    els.append(el((6.5, 16.5, -1), (9.5, 19.5, 6), FOREF))
    els.append(el((6, 12, -2), (10, 16.5, 2), {'north': ('lens', 0), 'south': ('lens', 0), '*': ('knuckle', 0)}))
    els.append(el((6, 9, -2), (10, 12, -1), {'*': ('jaw', 0)})); els.append(el((6, 9, 1), (10, 12, 2), {'*': ('jaw', 0)}))
    return {"parent": "minecraft:block/block", "textures": T, "elements": els, "render_type": "minecraft:cutout",
            "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.5, 0.5, 0.5]},
                        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.3, 0.3, 0.3]},
                        "fixed": {"rotation": [0, 0, 0], "translation": [0, -1, 0], "scale": [0.45, 0.45, 0.45]},
                        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.3, 0.3, 0.3]},
                        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.35, 0.35, 0.35]}}}

if __name__ == "__main__":
    blocks, items = sys.argv[1:3]
    for name, els in PARTS.items():
        json.dump({"parent": "minecraft:block/block", "textures": T, "elements": els, "render_type": "minecraft:cutout"}, open(f"{blocks}/{name}.json", "w"))
    json.dump(item_model(), open(f"{items}/transfer_arm.json", "w"))
