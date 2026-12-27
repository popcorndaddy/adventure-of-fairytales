"""Ice and Fire's own skulls get the extras we added to its dragons (owner, 26 Dec 23:19): the head parts of
dragon_extras/<type>.json become bone parts in dragon_extras/<type>_skull.json, painted from that skull's own horns.
Spine parts (ice crystals) stay off: a placed skull is only the head. python3 iaf_skulls.py"""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from new_extras import tex_for, RES
from skulls import head_names, bone_tones

SRC = '/tmp/iaf/assets/iceandfire'
ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'buddies-mod', 'res', 'assets', 'aof_buddies')
SKEL = {'firedragon': 'fire_skeleton', 'icedragon': 'ice_skeleton', 'lightningdragon': 'lightning_skeleton'}

# our types too (DragonKind): their skull is the skull of the body they borrow, with their own head extras in bone
for folder, body in (('firedragon', 'firedragon'), ('icedragon', 'icedragon'), ('lightningdragon', 'lightningdragon'), ('dunedragon', 'firedragon'), ('astraldragon', 'lightningdragon'), ('thorndragon', 'icedragon'), ('umbraldragon', 'icedragon')):
    if not os.path.exists(os.path.join(ROOT, 'dragon_extras', folder + '.json')): continue
    spec = json.load(open(os.path.join(ROOT, 'dragon_extras', folder + '.json')))
    tbl = f'{SRC}/models/tabula/{body}/{body}_base_male.tbl'; heads = head_names(tbl)
    byname = {p['name']: p for p in spec['parts']}
    def root(p):
        while p['parent'] in byname: p = byname[p['parent']]
        return p['parent']
    parts = [dict(p) for p in spec['parts'] if root(p) in heads and p.get('tex') in ('horn', 'dragon', 'frill', 'star', 'leaf')]
    if not parts: continue
    for p in parts: p['tex'] = 'bone'; p.pop('sampleUv', None)
    texs = tex_for(parts, {'bone': bone_tones(f'{SRC}/textures/models/{body}/{SKEL[body]}_5.png', tbl)})
    d = os.path.join(ROOT, 'textures', 'dragon', 'extras', 'skull'); os.makedirs(d, exist_ok=True)
    texs['bone'].save(os.path.join(d, folder + '.png'))
    out = {'_about': f"Ice and Fire's {folder.replace('dragon', ' dragon')} skull with our head extras in bone (tools/dragon_art/iaf_skulls.py).",
           'parts': parts, 'textures': {'bone': {'path': f'aof_buddies:textures/dragon/extras/skull/{folder}.png', 'size': [64, 64]}}}
    json.dump(out, open(os.path.join(ROOT, 'dragon_extras', folder + '_skull.json'), 'w'), indent=1)
    print(folder, [p['name'] for p in parts])
