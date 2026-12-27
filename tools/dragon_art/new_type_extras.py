"""In-game model extras for our dragon types (approved concepts, 26 Dec): new_extras.py's parts as
dragon_extras/<type>dragon.json, with each extra texture painted once per everyday colour from that colour's ramp
(concepts.TYPES), so the extras match the dragon. python3 new_type_extras.py [Dune ...]"""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from new_extras import TYPES as PARTS, tex_for, RES
from concepts import TYPES

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'buddies-mod', 'res', 'assets', 'aof_buddies')
FIXED = {'star': [(150, 120, 255), (200, 182, 255), (240, 232, 255), (255, 255, 255)],
         'leaf': [(28, 66, 18), (48, 104, 30), (78, 146, 48), (136, 196, 86)],
         'thorn': [(42, 30, 20), (72, 54, 34), (102, 84, 52), (156, 170, 96)]}

def slug(n): return n.lower().replace(' ', '_')

def build(tname):
    key = tname.lower(); folder = key + 'dragon'
    parts = PARTS[key][1](); cols = [c for c in TYPES[tname][3] if 'rare' not in c[0]]
    outdir = os.path.join(ROOT, 'textures', 'dragon', 'extras', folder); os.makedirs(outdir, exist_ok=True)
    for cname, ramp, _ in cols:
        tones = dict(FIXED)
        tones['horn'] = [(70, 70, 74), (118, 116, 112), (160, 156, 148), (206, 202, 192)] if key == 'umbral' else [tuple(int(c) for c in ramp[i]) for i in (1, 3, 4, 5)]
        tones['frill'] = [tuple(int(c * .9) for c in ramp[i]) for i in (1, 2, 3, 4)]
        for k, im in tex_for(parts, tones).items(): im.save(os.path.join(outdir, f'{k}_{slug(cname)}.png'))
    texs = {k: {'path': f'aof_buddies:textures/dragon/extras/{folder}/{k}_{{colour}}.png', 'size': [64, 64]} for k in {p['tex'] for p in parts}}
    spec = {'_about': f'{tname} dragon model extras (approved concepts, tools/dragon_art/new_type_extras.py); textures at {RES}x their layout size.',
            'textures': texs, 'parts': parts}
    json.dump(spec, open(os.path.join(ROOT, 'dragon_extras', folder + '.json'), 'w'), indent=1)
    print(tname, len(parts), 'parts', sorted(texs))

if __name__ == '__main__':
    for t in (sys.argv[1:] or ['Dune']): build(t)
