"""Body textures for the new dragon types (owner-approved concepts, 26 Dec): each everyday colour at every growth stage,
awake, sleeping and eyes, recoloured from the Ice and Fire base its body uses (concepts.TYPES), the way skins.py makes
rare skins. Rare skins and their glow layers come later. python3 new_types.py <iceandfire textures/models dir> [type ...]"""
import os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
from skins import recolour, eyes
from concepts import TYPES

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'buddies-mod', 'res', 'assets', 'aof_buddies', 'textures', 'dragon')
EYE = {'Dune': (255, 196, 70), 'Astral': (200, 190, 255), 'Thorn': (190, 255, 110), 'Umbral': (230, 230, 240)}

def slug(name): return name.lower().replace(' ', '_')

def build(src, tname):
    body, base, _, cols = TYPES[tname]
    out = os.path.join(ROOT, tname.lower() + 'dragon'); os.makedirs(out, exist_ok=True)
    for cname, ramp, rare in cols:
        if 'rare' in cname: continue
        for stage in range(1, 6):
            for suffix in ('', '_sleeping'):
                p = os.path.join(src, body, f'{base}_{stage}{suffix}.png')
                if os.path.exists(p):
                    img, _, _ = recolour(p, ramp)
                    Image.fromarray(img.astype(np.uint8)).save(os.path.join(out, f'{slug(cname)}_{stage}{suffix}.png'))
            e = os.path.join(src, body, f'{base}_{stage}_eyes.png')
            if os.path.exists(e): Image.fromarray(eyes(e, EYE[tname]).astype(np.uint8)).save(os.path.join(out, f'{slug(cname)}_{stage}_eyes.png'))
    print(tname, len(os.listdir(out)), 'files')

if __name__ == '__main__':
    for t in (sys.argv[2:] or ['Dune']): build(sys.argv[1], t)
