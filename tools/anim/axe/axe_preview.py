"""Preview of the Ember Greataxe's wind-up and spin on a player wearing Emberforged armour.

Poses come straight from the mod's own AxeMotion.java (compiled and sampled here), and the axe is placed with the same
transforms the game uses: the arm's pivot and rotation, the item-in-hand layer (X -90, Y 180, then 1/16, 0.125, -0.625),
the model's display translation, the renderer's turn of the axe in the grip, and playerAnimator's whole-body bone
(pivot 0.7 blocks up). Writes a contact sheet and a GIF.

    python3 tools/anim/axe/axe_preview.py [out_dir]
"""
import json, math, subprocess, sys, tempfile
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / 'tools/quality/batch5_soulforged')); sys.path.insert(0, str(ROOT / 'tools/quality/batch7b'))
from armor3d import Scene, box_faces          # noqa: E402
import greataxe                                # noqa: E402

def sample(args):
    d = tempfile.mkdtemp()
    src = [str(ROOT / 'mysticalbees-mod/src/com/aof/mysticalbees/ember/AxeMotion.java'), str(Path(__file__).with_name('AxeSample.java'))]
    subprocess.run(['javac', '--release', '17', '-d', d] + src, check=True, capture_output=True)
    r = subprocess.run(['java', '-cp', d, 'AxeSample'] + args, check=True, capture_output=True, text=True)
    return json.loads(r.stdout.strip().splitlines()[-1])

def rx(a): c, s = math.cos(a), math.sin(a); return ((1, 0, 0), (0, c, -s), (0, s, c))
def ry(a): c, s = math.cos(a), math.sin(a); return ((c, 0, s), (0, 1, 0), (-s, 0, c))
def rz(a): c, s = math.cos(a), math.sin(a); return ((c, -s, 0), (s, c, 0), (0, 0, 1))
def mul(m, v): return tuple(sum(m[i][j] * v[j] for j in range(3)) for i in range(3))
def add(a, b): return tuple(x + y for x, y in zip(a, b))
def sub(a, b): return tuple(x - y for x, y in zip(a, b))
def zyx(ang, v): return mul(rz(ang[2]), mul(ry(ang[1]), mul(rx(ang[0]), v)))     # ModelPart: Z, then Y, then X

# vanilla player parts, model space (y down): (pivot, box lo, box hi, texture offset, size w h d, mirror, armour layer)
PARTS = {
    'head': ((0, 0, 0), (-4, -8, -4), (4, 0, 4), (0, 0), (8, 8, 8), False, 1, 1.0),
    'torso': ((0, 0, 0), (-4, 0, -2), (4, 12, 2), (16, 16), (8, 12, 4), False, 1, 1.0),
    'rArm': ((-5, 2, 0), (-3, -2, -2), (1, 10, 2), (40, 16), (4, 12, 4), False, 1, 1.0),
    'lArm': ((5, 2, 0), (-1, -2, -2), (3, 10, 2), (40, 16), (4, 12, 4), True, 1, 1.0),
    'rLeg': ((-1.9, 12, 0), (-2, 0, -2), (2, 12, 2), (0, 16), (4, 12, 4), False, 2, 0.5),
    'lLeg': ((1.9, 12, 0), (-2, 0, -2), (2, 12, 2), (0, 16), (4, 12, 4), True, 2, 0.5),
}
# vanilla's own pose while holding an item and standing: right arm raised a little (the item pose), the rest at rest
VANILLA = {'head': (0, 0, 0), 'torso': (0, 0, 0), 'rArm': (-math.pi / 10, 0, 0), 'lArm': (0, 0, 0), 'rLeg': (0, 0, 0), 'lLeg': (0, 0, 0)}

def angles(p):
    w = p['w']
    target = {'head': (0, p['head'], 0), 'torso': (0, p['torso'], 0), 'rArm': tuple(p['rArm']), 'lArm': tuple(p['lArm']),
              'rLeg': tuple(p['rLeg']), 'lLeg': tuple(p['lLeg'])}
    return {k: tuple(VANILLA[k][i] + (target[k][i] - VANILLA[k][i]) * w for i in range(3)) for k in target}

def body_xf(p):
    yaw, lean, y = p['bodyYaw'], p['lean'], p['bodyY'] * 16
    piv = (0, 11.2, 0)
    def f(v):   # model space point -> preview frame (y up, facing +z), then playerAnimator's whole-body bone
        v = (v[0], 24 - v[1], -v[2])
        v = add(add(piv, (0, y, 0)), mul(rz(-lean), mul(ry(yaw), sub(v, piv))))
        return v
    return f

def part_xf(piv, ang, body):
    def f(q):                                    # q: box point in a y-up local frame (C of model local)
        m = (q[0], -q[1], -q[2])
        return body(add(piv, zyx(ang, m)))
    return f

def axe_xf(arm_ang, phi, body):
    piv = (-4, 2, 0)                             # PlayerModel.translateToHand moves the right arm's pivot 1 px out
    grip = (0, (greataxe.GRIP_Y - 8) / 16, 0)
    D = (0, 6 / 16, 1.25 / 16)                   # the model's thirdperson_righthand translation
    def f(q):                                    # q: item model point in pixels (y up)
        it = tuple((c - 8) / 16 for c in q)
        it = add(grip, mul(rx(phi), sub(it, grip)))           # the renderer turns the axe in the grip
        it = add(add(it, D), (1 / 16, 0.125, -0.625))
        a = mul(rx(-math.pi / 2), mul(ry(math.pi), it))      # ItemInHandLayer: X -90, Y 180
        m = add(piv, zyx(arm_ang, tuple(c * 16 for c in a)))
        return body(m)
    return f

def draw(p, yaw, pitch=0.18, size=360, scale=6.0):
    L = {n: Image.open(ROOT / f'mysticalbees-mod/res/assets/mysticalbees/textures/models/armor/emberforged_{n}.png').convert('RGBA') for n in ('layer_1', 'layer_2')}
    skin = Image.new('RGBA', (64, 64), (96, 74, 64, 255))
    sc = Scene(size, scale, yaw, pitch, (0, 16, 0))
    body = body_xf(p); ang = angles(p)
    for n, (piv, lo, hi, (u, v), (w, h, d), mir, layer, g) in PARTS.items():
        xf = part_xf(piv, ang[n], body)
        lo_u, hi_u = (lo[0], -hi[1], -hi[2]), (hi[0], -lo[1], -lo[2])
        sc.box(lo_u, hi_u, box_faces(u, v, w, h, d, 1, mir), skin, xf=xf)
        gl = tuple(c - g for c in lo_u), tuple(c + g for c in hi_u)
        tex = L['layer_1'] if layer == 1 else L['layer_2']
        sc.box(gl[0], gl[1], box_faces(u, v, w, h, d, tex.size[0] // 64, mir), tex, xf=xf)
    phi = -math.pi / 2 * p['w']
    axf = axe_xf(ang['rArm'], phi, body)
    tex = greataxe.TEX
    for e in greataxe.AXE:
        faces = {k: (r[0], r[1], r[2], r[3], False) for k, r in e['faces'].items()}
        sc.box(tuple(e['from']), tuple(e['to']), faces, tex, glow=False, xf=axf)
    return sc.img

def main(out):
    out = Path(out); out.mkdir(parents=True, exist_ok=True)
    keys = [('w', 0), ('w', 3), ('w', 6), ('w', 20)] + [('s', t) for t in (0, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 13, 15, 17, 20)]
    poses = sample([x for k in keys for x in (k[0], str(k[1]))])
    cols = 8; cw, ch = 300, 330
    sheet = Image.new('RGBA', (cols * cw, ((len(poses) + cols - 1) // cols) * ch), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for i, p in enumerate(poses):
        im = draw(p, 0.6, size=420, scale=4.4).crop((60, 40, 360, 370))
        x, y = (i % cols) * cw, (i // cols) * ch
        sheet.paste(im, (x, y))
        d.text((x + 6, y + 6), ('wind-up' if p['phase'] == 'w' else 'spin') + f" tick {p['t']:g}", fill=(20, 20, 20))
    sheet.save(out / 'axe_contact_sheet.png')
    # GIF: wind-up in, a short hold, then the spin at half-tick steps (real speed: 20 ticks a second)
    seq = [('w', t / 2) for t in range(0, 13)] + [('w', 6 + t / 2) for t in range(1, 9)] + [('s', t / 2) for t in range(0, 41)] + [('s', 20)] * 8
    ps = sample([x for k in seq for x in (k[0], str(k[1]))])
    frames = [draw(p, 0.6, size=420, scale=4.4).crop((30, 30, 390, 390)).convert('P', palette=Image.ADAPTIVE) for p in ps]
    frames[0].save(out / 'axe_spin.gif', save_all=True, append_images=frames[1:], duration=25, loop=0, disposal=2)
    # top-down view of the spin, to check the axe sweeps a flat circle
    top = Image.new('RGBA', (6 * 220, 240), (139, 139, 139, 255))
    for i, t in enumerate((0, 3, 5, 6, 8, 11)):
        p = sample(['s', str(t)])[0]
        top.paste(draw(p, 0.0, pitch=1.45, size=300, scale=3.2).crop((40, 30, 260, 270)), (i * 220, 0))
    top.save(out / 'axe_spin_from_above.png')
    print('ok', out)

if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else '/tmp/axe_anim')
