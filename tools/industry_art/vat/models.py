"""Writes the Mixing Vat's shipped block and item models and its blockstate from the approved geometry in anim.py, then checks
them the way Minecraft will read them (rotations in 22.5 degree steps, every corner between -16 and 32, uvs on the atlas).
Mounts (picked by the block from its neighbours): stand (on the floor), campfire (sitting down onto a campfire's logs),
campfire_lit (the same with small flames round its belly), hang (a chain above: it hangs from its bail).
The paddle, the brew and the bubbles move, so the block entity renderer draws them (client/MixingVatRenderer.java).
    python3 models.py <assets/aof_industry>"""
import sys, os, json, importlib.util
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('vat_anim', H + '/anim.py'); V = importlib.util.module_from_spec(sp); sp.loader.exec_module(V)

def inner_floor(dy):
    """The pot's sooty floor, just under the shoulder ring, so an empty pot looks into iron and not through the model."""
    return [V.el((2.4, 13.5 + dy, 2.4), (13.4, 13.6 + dy, 13.4), {'up': 'floor'})]

MOUNTS = {
    'stand': lambda: V.pot(V.STAND) + inner_floor(V.STAND),
    'campfire': lambda: V.pot(V.ON_FIRE) + V.fire_floor(),
    'campfire_lit': lambda: V.pot(V.ON_FIRE) + V.fire_floor() + V.licks(V.ON_FIRE, 0),
    'hang': lambda: V.pot(V.HANG, legs=False) + inner_floor(V.HANG),
}
# the brew's surface in each mount, lowest (a little left) to highest (full), in model pixels; MixingVatRenderer copies these
SURFACE = {'stand': (13.75 + V.STAND, 15.3 + V.STAND), 'hang': (13.75 + V.HANG, 15.3 + V.HANG),
           'campfire': (V.FIRE_FLOOR + 0.04, V.FIRE_FLOOR + 0.16), 'campfire_lit': (V.FIRE_FLOOR + 0.04, V.FIRE_FLOOR + 0.16)}

def model(els):
    tex = {"a": "aof_industry:block/mixing_vat", "particle": "aof_industry:block/mixing_vat"}
    if any(f['texture'] == '#fire' for e in els for f in e['faces'].values()): tex["fire"] = "minecraft:block/campfire_fire"
    return {"render_type": "minecraft:cutout", "textures": tex, "elements": els}

def check(name, m):
    for e in m['elements']:
        for c in e['from'] + e['to']: assert -16 <= c <= 32, (name, e)
        r = e.get('rotation')
        if r: assert r['angle'] in (-45, -22.5, 0, 22.5, 45) and r['axis'] in 'xyz', (name, r)
        for f in e['faces'].values():
            assert f['texture'][1:] in m['textures'], (name, f)
            assert all(0 <= u <= 16 for u in f['uv']), (name, f)
        assert all(e['to'][i] >= e['from'][i] for i in range(3)), (name, e)

def round_els(els):
    for e in els:
        e['from'] = [round(v, 4) for v in e['from']]; e['to'] = [round(v, 4) for v in e['to']]
        if 'rotation' in e: e['rotation']['origin'] = [round(v, 4) for v in e['rotation']['origin']]
        for f in e['faces'].values(): f['uv'] = [round(v, 4) for v in f['uv']]
    return els

if __name__ == '__main__':
    A = sys.argv[1]
    for name, make in MOUNTS.items():
        m = model(round_els(make())); check(name, m)
        json.dump(m, open(f'{A}/models/block/mixing_vat_{name}.json', 'w'), indent=1)
    json.dump({"parent": "aof_industry:block/mixing_vat_stand",
               "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, 2.5, 0], "scale": [0.72, 0.72, 0.72]},
                           "ground": {"rotation": [0, 0, 0], "translation": [0, 4, 0], "scale": [0.4, 0.4, 0.4]},
                           "fixed": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.6, 0.6, 0.6]},
                           "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 4, 1], "scale": [0.375, 0.375, 0.375]},
                           "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 3, 0], "scale": [0.4, 0.4, 0.4]},
                           "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 3, 0], "scale": [0.4, 0.4, 0.4]}}},
              open(f'{A}/models/item/mixing_vat.json', 'w'), indent=1)
    json.dump({"variants": {f"mount={n}": {"model": f"aof_industry:block/mixing_vat_{n}"} for n in MOUNTS}},
              open(f'{A}/blockstates/mixing_vat.json', 'w'), indent=1)
    print('wrote', ', '.join(MOUNTS), 'and the item model; checks passed')
