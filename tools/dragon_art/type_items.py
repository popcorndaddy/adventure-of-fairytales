"""Every item, block and armour texture for one of our dragon types (approved concepts, 26-27 Dec): Ice and Fire's own
art for the set its body uses (Dune: fire; Astral: lightning; Thorn, Umbral: ice), recoloured by brightness. Pixels
Ice and Fire keeps the same across its three types (grips, glass, cork, steel trim) stay exactly as they are; skulls
stay bone (skull_icons.py). Animated textures are recoloured frame by frame and keep Ice and Fire's .mcmeta.
python3 type_items.py <iceandfire textures dir> Dune [Astral ...]"""
import os, shutil, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
from forge_concepts import TYPES as SETS, ramp, shared_mask
from concepts import TYPES as LOOKS

OUT = os.path.join(os.path.dirname(__file__), '..', '..', 'buddies-mod', 'res', 'assets', 'iceandfire', 'textures')
SCALE = {'fire': 'red', 'ice': 'blue', 'lightning': 'electric'}     # the scale colour each Ice and Fire set is drawn in

def recolour_all(path, stops, hot=None, keep=None):
    """Like forge_concepts.recolour, but keeps every frame of an animated strip."""
    a = np.asarray(Image.open(path).convert('RGBA')).astype(np.float32); h, w = a.shape[:2]; frames = max(1, h // w)
    out = a.copy()
    for f in range(frames):
        fr = a[f * w:(f + 1) * w] if frames > 1 else a
        lum = (.299 * fr[..., 0] + .587 * fr[..., 1] + .114 * fr[..., 2]) / 255
        v = lum[fr[..., 3] > 8]; lo, hi = (np.percentile(v, 1), np.percentile(v, 99)) if v.size else (0, 1)
        o = fr.copy(); o[..., :3] = ramp(np.clip((lum - lo) / max(1e-3, hi - lo), 0, 1), stops)
        if hot is not None:
            mx, mn = fr[..., :3].max(-1), fr[..., :3].min(-1)
            m = ((mx - mn) / np.maximum(mx, 1) > .45) & (mx > 160); o[m, :3] = ramp(lum[m], hot)
        if keep is not None:
            k = keep[:fr.shape[0], :fr.shape[1]] if keep.shape[:2] != fr.shape[:2] else keep
            o[k] = fr[k]
        if frames > 1: out[f * w:(f + 1) * w] = o
        else: out = o
    return Image.fromarray(np.clip(out, 0, 255).astype(np.uint8))

def save(img, rel, src_for_meta=None):
    p = os.path.join(OUT, rel); os.makedirs(os.path.dirname(p), exist_ok=True); img.save(p)
    if src_for_meta and os.path.exists(src_for_meta + '.mcmeta'): shutil.copy(src_for_meta + '.mcmeta', p + '.mcmeta')

def build(src, tname):
    t = SETS[tname]; b = t['base']; k = tname.lower(); sc = SCALE[b]
    hl = [tuple(int(c + (255 - c) * .35) for c in t['blood'][2])]
    def R(rel_pattern, stops, hot=None):
        path = os.path.join(src, rel_pattern.format(b))
        keep = shared_mask(os.path.join(src, rel_pattern), b) if all(os.path.exists(os.path.join(src, rel_pattern.format(x))) for x in ('fire', 'ice', 'lightning')) else None
        return recolour_all(path, stops, hot, keep), path
    n = 0
    # dragonsteel, its tools, armour (item and worn) and dragon armour
    for piece in ('ingot', 'sword', 'axe', 'pickaxe', 'shovel', 'hoe', 'helmet', 'chestplate', 'leggings', 'boots'):
        img, p = R('item/dragonsteel_{}_' + piece + '.png', t['metal']); save(img, f'item/dragonsteel_{k}_{piece}.png'); n += 1
    for piece in ('head', 'neck', 'body', 'tail'):
        img, p = R('item/dragonarmor_dragonsteel_{}_' + piece + '.png', t['metal']); save(img, f'item/dragonarmor_dragonsteel_{k}_{piece}.png'); n += 1
    for suf in ('', '_legs'):
        img, p = R('models/armor/armor_dragonsteel_{}' + suf + '.png', t['metal']); save(img, f'models/armor/armor_dragonsteel_{k}{suf}.png'); n += 1
    img, p = R('block/dragonsteel_{}_block.png', t['metal']); save(img, f'block/dragonsteel_{k}_block.png'); n += 1
    # forge
    for part, hot in (('brick', None), ('brick_grill', t['fire']), ('core', t['fire']), ('core_disabled', None), ('input', None), ('input_active', t['fire'])):
        img, p = R('block/dragonforge_{}_' + part + '.png', t['stone'], hot); save(img, f'block/dragonforge_{k}_{part}.png', p); n += 1
    # blood, heart, meat, blood-dipped bone sword
    for rel, out in (('item/{}_dragon_blood.png', f'item/{k}_dragon_blood.png'), ('item/{}_dragon_heart.png', f'item/{k}_dragon_heart.png'),
                     ('item/{}_dragon_meat.png', f'item/{k}_dragon_meat.png'), ('item/dragon_sword_{}.png', f'item/dragon_sword_{k}.png')):
        img, p = R(rel, t['blood'] + hl); save(img, out); n += 1
    # dragonsteel armour worn by the dragon: Ice and Fire's fire/ice/lightning dragonsteel set (armour numbers 5, 6, 8) on our body
    num = {'fire': 5, 'ice': 6, 'lightning': 8}[b]
    for part in ('head', 'neck', 'body', 'tail'):
        paths = [os.path.join(src, f'models/{b}dragon/armor_{part}_{x}.png') for x in (5, 6, 8)]
        arrs = [np.asarray(Image.open(q).convert('RGBA')).astype(int) for q in paths]
        same = (np.abs(arrs[0] - arrs[1]).sum(-1) < 24) & (np.abs(arrs[0] - arrs[2]).sum(-1) < 24) if all(a.shape == arrs[0].shape for a in arrs) else None
        save(recolour_all(os.path.join(src, f'models/{b}dragon/armor_{part}_{num}.png'), t['metal'], keep=same), f'models/{b}dragon/armor_{part}_{k}.png'); n += 1
    # summoning crystal, breeding stew, the forge screen
    hl2 = [tuple(int(c + (255 - c) * .5) for c in t['fire'][-1])]
    for rel, out, stops in (('item/summon_crystal_{}.png', f'item/summon_crystal_{k}.png', t['metal']),
                            ('item/summon_crystal_{}_active.png', f'item/summon_crystal_{k}_active.png', t['metal']),
                            ('gui/dragonforge_{}.png', f'gui/dragonforge_{k}.png', None)):
        if stops is None:   # the screen: only its coloured parts change (the slots and grey panel are vanilla's)
            path = os.path.join(src, rel.format(b)); a = np.asarray(Image.open(path).convert('RGBA')).astype(np.float32)
            mx, mn = a[..., :3].max(-1), a[..., :3].min(-1); m = ((mx - mn) / np.maximum(mx, 1) > .25) & (a[..., 3] > 0)
            lum = (.299 * a[..., 0] + .587 * a[..., 1] + .114 * a[..., 2]) / 255; o = a.copy()
            o[m, :3] = ramp(np.clip(lum[m] * 1.15, 0, 1), t['stone'] + hl2); save(Image.fromarray(o.astype(np.uint8)), out); n += 1; continue
        img, p = R(rel, stops); save(img, out, p); n += 1
    stews = [np.asarray(Image.open(os.path.join(src, f'item/{x}_stew.png')).convert('RGBA')).astype(int) for x in ('fire', 'frost', 'lightning')]
    bowl = (np.abs(stews[0] - stews[1]).sum(-1) < 24) & (np.abs(stews[0] - stews[2]).sum(-1) < 24)   # the bowl all three share
    img = recolour_all(os.path.join(src, 'item/fire_stew.png'), t['blood'] + hl, keep=bowl); save(img, f'item/{k}_stew.png'); n += 1
    # per everyday colour: scales, scale block, egg, scale armour (item and worn)
    for cname, cramp, rare in LOOKS[tname][3]:
        if 'rare' in cname: continue
        c = cname.lower().replace(' ', '_')
        for rel, out in ((f'item/scales_{sc}.png', f'item/scales_{c}.png'), (f'block/dragonscale_{sc}.png', f'block/dragonscale_{c}.png'),
                         (f'item/dragonegg_{sc}.png', f'item/dragonegg_{c}.png'),
                         *((f'item/armor_{sc}_{pc}.png', f'item/armor_{c}_{pc}.png') for pc in ('helmet', 'chestplate', 'leggings', 'boots')),
                         (f'models/armor/armor_{sc}.png', f'models/armor/armor_{c}.png'), (f'models/armor/armor_{sc}_legs.png', f'models/armor/armor_{c}_legs.png')):
            p = os.path.join(src, rel)
            if not os.path.exists(p): print('  missing', rel); continue
            save(recolour_all(p, cramp), out); n += 1
    # egg models (the placed egg) and the skull icon
    from skull_icons import EDITS, make
    make(os.path.join(src, 'item'), EDITS[k][0], EDITS[k][1]).save(os.path.join(OUT, f'item/dragon_skull_{k}.png')); n += 1
    for cname, cramp, rare in LOOKS[tname][3]:
        if 'rare' in cname: continue
        c = cname.lower().replace(' ', '_')
        save(recolour_all(os.path.join(src, f'models/{b}dragon/egg_{sc}.png'), cramp), f'models/{k}dragon/egg_{c}.png'); n += 1
    print(tname, n, 'textures')

if __name__ == '__main__':
    for t in sys.argv[2:]: build(sys.argv[1], t)
