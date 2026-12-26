"""Glacier Staff and Brazier Staff as their own designs (owner, 26 Dec: "the staffs need to feel and look unique ... the
necromancy one is the only one with the skull in it. They should all be unique but close"). Both keep the Stormcaller's
shaft, pommel and collar, so the four staffs read as one family; what sits on top is each set's own:

- Glacier Staff: a cluster of ice crystals growing out of the collar, leaning out as real crystals do, with a small
  double-pointed shard floating and turning above them (the floating head, as on the other staffs).
- Brazier Staff: an open iron fire bowl with a brass rim and four claw prongs, a bed of glowing embers in it, and a
  burning coal floating and turning just above the rim (the flame and smoke particles already rise from there).

Each gets its own 128x128 texture: the set's weapons atlas (for the shaft) plus the new parts painted in its free lower half.

    python3 tools/quality/batch7c/staffs.py            # preview only
    python3 tools/quality/batch7c/staffs.py install    # also writes the models and textures
"""
import json, math, sys
from pathlib import Path
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
sys.path.insert(0, str(ROOT / 'tools/quality/batch5_soulforged')); sys.path.insert(0, str(ROOT / 'tools/quality/batch7b')); sys.path.insert(0, str(HERE))
import storm3d, staff3d       # noqa: E402
import frost_art              # noqa: E402
import ember_art              # noqa: E402
sys.path.insert(0, str(ROOT / 'tools/quality/batch7d'))
import verdant_art            # noqa: E402
RES = ROOT / 'mysticalbees-mod/res/assets/mysticalbees'
TEX, MOD = RES / 'textures/item', RES / 'models/item'
OUT = Path('/mnt/project-files/aof-previews/mystical-bees')
FP, EP, VP = frost_art.FP, ember_art.EP, verdant_art.VP
SHAFT = storm3d.T[:3]          # shaft, pommel, collar (the collar's top is at y 18)

def paint(img, pal, x0, y0, rows):
    p = img.load()
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': p[x0 + x, y0 + y] = pal[c] + (255,)
    return (x0, y0, x0 + len(rows[0]), y0 + len(rows))

def el(f, t, faces, rotation=None):
    e = {'from': list(f), 'to': list(t), 'faces': faces}
    if rotation: e['rotation'] = rotation
    return e
def all6(reg, top=None):
    return {'north': reg, 'south': reg, 'east': reg, 'west': reg, 'up': top or reg, 'down': top or reg}
def R(axis, angle, origin): return {'axis': axis, 'angle': angle, 'origin': list(origin)}

def rot_fn(rotation, extra=None):
    """A model rotation as Minecraft bakes it (right-handed about the axis through the origin), for the preview."""
    if not rotation and not extra: return None
    def f(p):
        if rotation:
            a = math.radians(rotation['angle']); c, s = math.cos(a), math.sin(a)
            ox, oy, oz = rotation['origin']; x, y, z = p[0] - ox, p[1] - oy, p[2] - oz
            if rotation['axis'] == 'x': y, z = y * c - z * s, y * s + z * c
            elif rotation['axis'] == 'y': x, z = x * c + z * s, -x * s + z * c
            else: x, y = x * c - y * s, x * s + y * c
            p = (x + ox, y + oy, z + oz)
        return extra(p) if extra else p
    return f

# ============================================================ Glacier Staff
def glacier():
    tex = frost_art.weapons_atlas()
    side = [''.join('edcb'[min(3, x + (1 if y > 11 else 0))] for x in range(4)) for y in range(16)]   # lit edge to shadow, darker at the root
    for y in range(0, 16, 5): side[y] = 'e' + side[y][1:]                                            # facet glints
    CR = paint(tex, FP, 0, 80, side)
    CT = paint(tex, FP, 4, 80, ['ee', 'ed'])
    HEAD = paint(tex, FP, 8, 80, ['jjih', 'jiih', 'iihg', 'ihhg', 'ihhg', 'iihg', 'jiih', 'jjih'])
    HT = paint(tex, FP, 12, 80, ['jj', 'ji'])
    crystal = lambda f, t, r=None: el(f, t, all6(CR, CT), r)
    body = [dict(e) for e in SHAFT] + [
        crystal((6.8, 18, 6.8), (9.2, 25, 9.2), R('y', 45, (8, 22, 8))),            # the tall middle crystal
        crystal((7.3, 25, 7.3), (8.7, 26.6, 8.7), R('y', 45, (8, 22, 8))),          # narrowing
        crystal((7.7, 26.6, 7.7), (8.3, 27.6, 8.3), R('y', 45, (8, 22, 8))),        # to a point
    ]
    # four crystals leaning out, each a column narrowing to a point (the narrower pieces share its tilt)
    for (x0, x1, z0, z1, h, axis, ang, org) in ((5.3, 6.9, 7.2, 8.8, 5.6, 'z', 22.5, (6.1, 18, 8)),
                                                 (9.2, 10.6, 7.3, 8.7, 4.4, 'z', -22.5, (9.9, 18, 8)),
                                                 (7.3, 8.7, 9.0, 10.4, 5.0, 'x', 22.5, (8, 18, 9.7)),
                                                 (7.4, 8.6, 5.8, 7.0, 3.2, 'x', -22.5, (8, 18, 6.4))):
        r = R(axis, ang, org)
        cx, cz, wx, wz = (x0 + x1) / 2, (z0 + z1) / 2, (x1 - x0) / 2, (z1 - z0) / 2
        top = 17.6 + h
        body += [crystal((x0, 17.6, z0), (x1, top, z1), r),
                 crystal((cx - wx * 0.6, top, cz - wz * 0.6), (cx + wx * 0.6, top + 1.0, cz + wz * 0.6), r),
                 crystal((cx - wx * 0.25, top + 1.0, cz - wz * 0.25), (cx + wx * 0.25, top + 1.7, cz + wz * 0.25), r)]
    head = [el((7.4, 28.4, 7.4), (8.6, 31.6, 8.6), all6(HEAD, HT), R('y', 45, (8, 30, 8)))]
    return tex, body, head, 30.0

# ============================================================ Brazier Staff
def brazier():
    tex = ember_art.weapons_atlas()
    wall = paint(tex, EP, 0, 80, ['4445444', '3343433', '3c33c33', '2232322'])          # char iron with a brass rivet line
    wall_in = paint(tex, EP, 8, 80, ['3333333', '3232323', 'g2g3g2g', 'hghghgh'])        # the inside, lit by the fire below
    base = paint(tex, EP, 16, 80, ['233332', '344443', '345543', '345543', '344443', '233332'])
    rim = paint(tex, EP, 24, 80, ['eddddddde', 'cbcbcbcbc'])                            # brass
    prong = paint(tex, EP, 34, 80, ['e', 'd', 'c', 'b'])
    embers = paint(tex, EP, 36, 80, ['hjhighij', 'ihjhgjhi', 'ghijhhig', 'jhgihjhh', 'higjhgij', 'hjhihgjh', 'ighjhjih', 'hjhgihjg'])
    coal = paint(tex, EP, 44, 80, ['2131', '1g21', '3hg2', '12i1'])                     # a dark coal with glowing cracks
    coal_t = paint(tex, EP, 48, 80, ['h1', '2i'])
    def wallset(f, t, r, inner_face):
        faces = all6(wall, base); faces[inner_face] = wall_in
        return el(f, t, faces, r)
    body = [dict(e) for e in SHAFT] + [
        el((7, 18, 7), (9, 19, 9), all6(base)),                                       # the stem
        el((5.5, 19, 5.5), (10.5, 20, 10.5), all6(base)),                             # the bowl's floor
        el((6, 20, 6), (10, 20.6, 10), all6(embers)),                                 # the ember bed
        wallset((5, 20, 5), (11, 23, 6), R('x', -22.5, (8, 20, 5.5)), 'south'),       # walls, flaring out
        wallset((5, 20, 10), (11, 23, 11), R('x', 22.5, (8, 20, 10.5)), 'north'),
        wallset((5, 20, 6), (6, 23, 10), R('z', 22.5, (5.5, 20, 8)), 'east'),
        wallset((10, 20, 6), (11, 23, 10), R('z', -22.5, (10.5, 20, 8)), 'west'),
        el((3.7, 22.8, 3.6), (12.3, 23.6, 4.6), all6(rim)),                           # the brass rim on the flared tops
        el((3.7, 22.8, 11.4), (12.3, 23.6, 12.4), all6(rim)),
        el((3.6, 22.8, 4.6), (4.6, 23.6, 11.4), all6(rim)),
        el((11.4, 22.8, 4.6), (12.4, 23.6, 11.4), all6(rim)),
    ] + [el((x, 23.6, z), (x + 0.8, 25.2, z + 0.8), all6(prong)) for x, z in ((3.7, 3.7), (11.5, 3.7), (3.7, 11.5), (11.5, 11.5))]
    head = [el((6.9, 22.6, 6.9), (9.1, 24.8, 9.1), all6(coal, coal_t), R('y', 45, (8, 23.7, 8)))]
    return tex, body, head, 23.7

# ============================================================ Rootwood Staff (phase 7d)
BARK = {'o': (30, 20, 12), '1': (40, 27, 16), '2': (52, 35, 20), '3': (66, 45, 26), '4': (82, 57, 33), '5': (98, 69, 40),
        '6': (116, 84, 50), '7': (136, 101, 62), '8': (158, 120, 76)}

def rootwood():
    """Living wood: the shared shaft in bark brown with gold fittings and a vine winding down it; four evenly spaced branches
    grow out of the collar and curl in over a floating blossom (four pink petals opening round a glowing gold heart)."""
    src = Image.open(TEX / 'stormforged_weapons.png').convert('RGBA'); sp = src.load()
    tex = Image.new('RGBA', src.size, (0, 0, 0, 0)); p = tex.load()
    for y in range(src.size[1]):
        for x in range(src.size[0]):
            c = sp[x, y]
            if c[3]:
                k = frost_art.ch(c[:3])
                p[x, y] = (BARK[k] if k in BARK else VP[k]) + (c[3],)
    side = [''.join('8765'[min(3, x)] if y % 5 else '4' for x in range(4)) for y in range(16)]   # bark with growth rings
    BR = paint(tex, BARK, 0, 80, side)
    BT = paint(tex, BARK, 4, 80, ['76', '65'])
    LF = paint(tex, VP, 8, 80, ['7866', '6876', '5665'])
    PET = paint(tex, VP, 12, 80, ['rrq', 'qqp', 'qpp', 'ppp'])        # a petal: pale at its tip, deeper pink at its base
    HEART = paint(tex, VP, 16, 80, ['jie', 'ide', 'edd'])
    VINE = paint(tex, VP, 20, 80, ['6556', '5445'])
    SEPAL = paint(tex, VP, 24, 80, ['6665', '5544'])
    branch = lambda f, t, r: el(f, t, all6(BR, BT), r)
    body = [dict(e) for e in SHAFT]
    # four branches, one on each side of the collar (the most a model can space evenly), each leaning out, then
    # curling back in over the blossom, with a leaf partway up
    for (axis, ang, f, t, org, top_f, top_t, top_org, leaf_f, leaf_t) in (
            ('z', 22.5, (5.6, 17.6, 7.4), (6.8, 24.0, 8.6), (6.2, 18, 8), (3.4, 23.2, 7.4), (4.6, 27.2, 8.6), (4.0, 23.4, 8), (4.6, 21.0, 7.2), (5.6, 21.6, 8.8)),
            ('z', -22.5, (9.2, 17.6, 7.4), (10.4, 24.0, 8.6), (9.8, 18, 8), (11.4, 23.2, 7.4), (12.6, 27.2, 8.6), (12.0, 23.4, 8), (10.4, 20.0, 7.2), (11.4, 20.6, 8.8)),
            ('x', 22.5, (7.4, 17.6, 9.2), (8.6, 24.0, 10.4), (8, 18, 9.8), (7.4, 23.2, 11.5), (8.6, 27.2, 12.7), (8, 23.4, 12.1), (7.2, 21.4, 10.4), (8.8, 22.0, 11.4)),
            ('x', -22.5, (7.4, 17.6, 5.6), (8.6, 24.0, 6.8), (8, 18, 6.2), (7.4, 23.2, 3.3), (8.6, 27.2, 4.5), (8, 23.4, 3.9), (7.2, 20.0, 4.6), (8.8, 20.6, 5.6))):
        body.append(branch(f, t, R(axis, ang, org)))
        body.append(branch(top_f, top_t, R(axis, -ang, top_org)))                      # from its tip, curling back in over the blossom
        body.append(el(leaf_f, leaf_t, all6(LF), R(axis, ang, org)))                   # a leaf on the branch
    # a vine winding down the handle: one strip across each face in turn, corner to corner at 45 degrees, so the strips
    # join into one spiral dropping 1.5 a face; a leaf grows from every fifth strip
    for i in range(15):
        yc = 13.6 - 1.5 * i; face = i % 4
        if face == 0: f, t, r = (6.94, yc - 0.25, 6.95), (9.06, yc + 0.25, 7.25), R('z', -45, (8, yc, 7.1))
        elif face == 1: f, t, r = (8.75, yc - 0.25, 6.94), (9.05, yc + 0.25, 9.06), R('x', 45, (8.9, yc, 8))
        elif face == 2: f, t, r = (6.94, yc - 0.25, 8.75), (9.06, yc + 0.25, 9.05), R('z', 45, (8, yc, 8.9))
        else: f, t, r = (6.95, yc - 0.25, 6.94), (7.25, yc + 0.25, 9.06), R('x', -45, (7.1, yc, 8))
        body.append(el(f, t, all6(VINE), r))
        if i % 5 == 2:
            lx, lz = [(8.0, 6.4), (9.6, 8.0), (8.0, 9.6), (6.4, 8.0)][face]
            body.append(el((lx - 0.7, yc + 0.1, lz - 0.7), (lx + 0.7, yc + 0.4, lz + 0.7), all6(LF), R('y', 45, (lx, yc, lz))))
    # the blossom, floating in the cage of branches: green sepals, four pink petals opening upward like a cup, and a
    # glowing gold heart
    head = [el((7.0, 25.6, 7.0), (9.0, 25.9, 9.0), all6(SEPAL), R('y', 45, (8, 26.3, 8)))]
    for (ax, ang, f, t, org) in (('x', 45, (7.3, 25.9, 5.9), (8.7, 26.3, 7.5), (8, 26, 7.5)),      # front petal, tipped up
                                  ('x', -45, (7.3, 25.9, 8.5), (8.7, 26.3, 10.1), (8, 26, 8.5)),      # back
                                  ('z', -45, (5.9, 25.9, 7.3), (7.5, 26.3, 8.7), (7.5, 26, 8)),       # left
                                  ('z', 45, (8.5, 25.9, 7.3), (10.1, 26.3, 8.7), (8.5, 26, 8))):    # right
        head.append(el(f, t, all6(PET), R(ax, ang, org)))
    head.append(el((7.1, 25.9, 7.1), (8.9, 26.3, 8.9), all6(PET), R('y', 45, (8, 26.3, 8))))       # the petals' base, joining them
    head.append(el((7.5, 26.3, 7.5), (8.5, 27.3, 8.5), all6(HEART), R('y', 45, (8, 26.3, 8))))     # the glowing heart
    return tex, body, head, 26.3

def mc(elements, tex):
    out = []
    for e in elements:
        o = {'from': e['from'], 'to': e['to'], 'faces': {k: {'uv': [v[0] / 8, v[1] / 8, v[2] / 8, v[3] / 8], 'texture': '#0'} for k, v in e['faces'].items()}}
        if e.get('rotation'): o['rotation'] = e['rotation']
        elif e.get('rot'): o['rotation'] = {'angle': e['rot'], 'axis': 'y', 'origin': [8, 8, 8]}
        out.append(o)
    return {'credit': 'Mystical Bees, hand-built', 'texture_size': [128, 128], 'textures': {'0': tex, 'particle': tex}, 'elements': out}

def render(tex, body, head, cy, yaw, pitch, size, scale, centre, turn=0.6, glow=()):
    els = []
    for e in body:
        r = rot_fn(e.get('rotation'))
        els.append(({k: v for k, v in e.items() if k != 'rotation'}, r))
    spin = storm3d.spin(turn, 0.0)
    for e in head:
        r = rot_fn(e.get('rotation'), lambda p, s=spin: s(p))
        els.append(({k: v for k, v in e.items() if k != 'rotation'}, r))
    return staff3d.render(els, yaw, pitch, size=size, scale=scale, centre=centre, tex_img=tex, glowset=set(glow))

def sheet(path):
    storm_tex = Image.open(TEX / 'stormforged_weapons.png').convert('RGBA')
    staffs = [('Stormcaller (as it is)', storm_tex, list(storm3d.T), [dict(e) for e in storm3d.ORB], 22, {storm3d.SP[k] for k in 'ghij'}),
              ('Brazier Staff (new top)',) + brazier()[:3] + (brazier()[3], {EP[k] for k in 'ghij'}),
              ('Glacier Staff (new top)',) + glacier()[:3] + (glacier()[3], {FP[k] for k in 'ghij'}),
              ('Rootwood Staff (new)',) + rootwood()[:3] + (rootwood()[3], {VP[k] for k in 'ghij'})]
    out = Image.new('RGBA', (len(staffs) * 420, 2 * 430 + 30), (139, 139, 139, 255)); d = ImageDraw.Draw(out)
    for i, (name, tex, body, head, cy, glow) in enumerate(staffs):
        im = render(tex, body, head, cy, 0.5, 0.3, 420, 9.5, (8, 10, 8), glow=glow)
        out.paste(im.crop((60, 0, 360, 420)), (i * 420 + 60, 30))
        im = render(tex, body, head, cy, 2.2, 0.35, 420, 22, (8, 22, 8), glow=glow)
        out.paste(im.crop((60, 60, 360, 400)), (i * 420 + 60, 470))
        d.text((i * 420 + 70, 8), name, fill=(15, 15, 15))
    out.save(path)

def install():
    for name, (tex, body, head, cy) in (('glacier_staff', glacier()), ('brazier_staff', brazier()), ('rootwood_staff', rootwood())):
        tex.save(TEX / f'{name}.png')
        t = f'mysticalbees:item/{name}'
        (MOD / f'{name}_body.json').write_text(json.dumps(mc(body, t), indent=1) + '\n')
        (MOD / f'{name}_orb.json').write_text(json.dumps(mc(head, t), indent=1) + '\n')
        m = json.loads((MOD / 'stormcaller_staff.json').read_text())
        m['textures'] = {'particle': t}
        (MOD / f'{name}.json').write_text(json.dumps(m, indent=1) + '\n')
    print('installed staffs')

if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    sheet(OUT / 'unique_staffs_v1.png')
    if len(sys.argv) > 1 and sys.argv[1] == 'install': install()
    print('ok')
