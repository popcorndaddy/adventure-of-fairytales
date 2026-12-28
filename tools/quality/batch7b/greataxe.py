"""The Ember Greataxe as a 3D model (owner, 26 Dec: "a giant double sided axe with a swing attack"), in the
Emberforged palette: a long dark-wood haft bound in brass, a char-iron head with two crescent blades whose cutting
edges glow like embers, a short spike on top and an ember pommel. Built like the Thunderstrike Hammer (storm3d.py):
hand-painted texture, Minecraft JSON export, previews through staff3d's renderer.

    python3 tools/quality/batch7b/greataxe.py [out_dir]          # writes the texture, model JSON and a turntable sheet
    python3 tools/quality/batch7b/greataxe.py install            # writes them into the mod (after the owner's OK)
"""
import json, math, os, sys
from pathlib import Path
from PIL import Image
HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE)); sys.path.insert(0, str(HERE.parents[0] / 'batch5_soulforged'))
from ember_art import EP          # noqa: E402
import staff3d                    # noqa: E402

PAL = dict(EP)
PAL.update({'k': (40, 26, 20), 'l': (58, 38, 28), 'm': (80, 54, 38), 'w': (255, 248, 210)})   # dark wood haft, white-hot tip
SIZE = 64
TEX = Image.new('RGBA', (SIZE, SIZE), (0, 0, 0, 0))
GLOWSET = {PAL[k] for k in 'ghijw'}
_cur = [0, 0, 0]

def region(w, h):
    x, y, rh = _cur
    if x + w > SIZE: x, y, rh = 0, y + rh, 0
    _cur[:] = [x + w, y, max(rh, h)]
    return x, y

def paint(rows):
    w, h = len(rows[0]), len(rows)
    x0, y0 = region(w, h); px = TEX.load()
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': px[x0 + x, y0 + y] = PAL[c] + (255,)
    return (x0, y0, x0 + w, y0 + h)

def panel(w, h, light, mid, dark, rim_l, rim_d):
    return [''.join(rim_l if (y == 0 or x == 0) else rim_d if (y == h - 1 or x == w - 1) else
                    light if y < h * 0.35 else mid if y < h * 0.75 else dark for x in range(w)) for y in range(h)]

def cube(f, t, faces): return {'from': list(f), 'to': list(t), 'faces': faces}
def six(side, top=None, front=None, ends=None, bottom=None):
    top = top or side
    return {'north': front or side, 'south': front or side, 'east': ends or side, 'west': ends or side, 'up': top, 'down': bottom or top}

# ---------------------------------------------------------------- the crescent blade
BW = 11                      # columns from the eye out to the full-height edge
EXTRA = [6.0, 3.6]           # two short columns past it, so the cutting edge bows outward in a curve
CY = 23.0                    # the head's middle height
NC = BW + len(EXTRA)
def half_height(i): return 3.0 + 0.05 * i * i if i < BW else EXTRA[i - BW]   # 3 px by the eye, 8 at the edge

# one picture of the blade face (left = beside the eye, right = the edge), 1 texel per model pixel
TOP, BOT = CY + half_height(BW - 1), CY - half_height(BW - 1)
H = int(round(TOP - BOT))
face = []
for r in range(H):
    y = TOP - r - 0.5
    cols = [i for i in range(NC) if abs(y - CY) <= half_height(i)]
    outer = max(cols)
    row = ''
    for i in range(NC):
        hh = half_height(i)
        if abs(y - CY) > hh: row += '.'; continue
        d = outer - i                                    # how far in from the cutting edge on this row
        rim = abs(abs(y - CY) - hh) < 1.0
        if d == 0: c = 'i' if abs(y - CY) < 4 else 'h'                # the cutting edge glows, hottest in the middle
        elif d == 1: c = 'g'
        elif d == 2: c = '7'                                          # the ground bevel behind the edge
        elif i <= 1: c = 'c' if (r % 3 == 1) else 'b'                 # brass collar with rivets
        elif rim: c = '6' if y > CY else '2'
        else: c = '5' if y > CY + 1.5 else '4' if y > CY - 2 else '3'
        row += c
    face.append(row)
# one fine ember crack running out from the eye along each blade
for r, i in ((H // 2 - 1, 4), (H // 2 - 1, 5), (H // 2, 6), (H // 2, 7)):
    if face[r][i] in '345': face[r] = face[r][:i] + 'h' + face[r][i + 1:]
R_FACE = paint(face)
R_EDGE = paint(['ij', 'hi', 'ij', 'hi'])        # the outer end of each blade
R_STEP = paint(['54', '43'])                    # the stepped top and bottom of the blade columns

def blade(side):
    els = []
    x_eye = 2.5                                  # distance from the haft's centre to the blade's start
    for i in range(NC):
        hh = half_height(i)
        y0, y1 = CY - hh, CY + hh
        # this column's slice of the picture (rows counted from the top)
        r0, r1 = int(round(TOP - y1)), int(round(TOP - y0))
        fx = R_FACE[0] + (i if side == 1 else i)
        reg = (fx, R_FACE[1] + r0, fx + 1, R_FACE[1] + r1)
        if side == 1: x0, x1 = 8 + x_eye + i, 8 + x_eye + i + 1
        else: x0, x1 = 8 - x_eye - i - 1, 8 - x_eye - i
        thick = 0.7 - 0.035 * i                    # the blade thins toward its edge
        f = {'north': reg, 'south': reg, 'up': R_STEP, 'down': R_STEP,
             'east': R_EDGE if (side == 1 and i >= BW - 1) else R_STEP, 'west': R_EDGE if (side == -1 and i >= BW - 1) else R_STEP}
        els.append(cube((x0, y0, 8 - thick), (x1, y1, 8 + thick), f))
    return els

# ---------------------------------------------------------------- the rest of the axe
eye = panel(6, 10, '6', '5', '4', '7', '2')
eye[4] = eye[4][:2] + 'hi' + eye[4][4:]; eye[5] = eye[5][:2] + 'ih' + eye[5][4:]
R_EYE = paint(eye)
R_EYE_T = paint(panel(6, 4, '7', '6', '5', '8', '3'))
R_EYE_S = paint(panel(4, 10, 'c', 'b', 'a', 'd', 'a'))
R_SPIKE = paint(['ww', 'ji', 'ih', 'h5', '54', '43'])
R_SPIKE_T = paint(['w'])
haft = []
for y in range(34):
    if y % 8 in (0, 1): haft.append('dcb')           # brass bindings
    else: haft.append('mlk' if y % 2 else 'lmk')
R_HAFT = paint(haft)
R_HAFT_E = paint(['ml', 'lk'])
R_RING = paint(panel(5, 2, 'd', 'c', 'b', 'e', 'a'))
pom = panel(5, 5, 'c', 'b', 'a', 'd', 'a'); pom[2] = pom[2][:1] + 'hih' + pom[2][4:]
R_POM = paint(pom)
R_GEM = paint(['hi', 'ij'])

AXE = []
AXE.append(cube((7.1, -14, 7.1), (8.9, 19, 8.9), six(R_HAFT, R_HAFT_E)))                       # haft
for y in (-2, 6, 12):
    AXE.append(cube((6.7, y, 6.7), (9.3, y + 1.2, 9.3), six(R_RING)))                          # brass rings
AXE.append(cube((6.5, -16.5, 6.5), (9.5, -14, 9.5), six(R_POM)))                               # pommel
AXE.append(cube((7.3, -17.4, 7.3), (8.7, -16.5, 8.7), six(R_GEM)))                             # ember gem
AXE.append(cube((5.5, 18, 6.6), (10.5, 28, 9.4), six(R_EYE_S, R_EYE_T, R_EYE)))               # the eye, around the haft
AXE.append(cube((7.3, 28, 7.3), (8.7, 31.5, 8.7), six(R_SPIKE, R_SPIKE_T)))                    # spike
AXE += blade(1) + blade(-1)

GRIP_Y = 2.0      # the hand holds the haft here (the hammer's display puts the hand at y 2)

def mc_json():
    return staff3d.mc(AXE, 'mysticalbees:item/ember_greataxe', SIZE)

def render(yaw, pitch, size=420, scale=9.0, centre=(8, 8, 8), xf=None):
    els = [(e, xf) for e in AXE]
    return staff3d.render(els, yaw, pitch, size=size, scale=scale, centre=centre, tex_img=TEX, glowset=GLOWSET)

# the Thunderstrike Hammer's display (the hand holds the haft at y 2), drawn by AxeRenderer through builtin/entity
DISPLAY = {"thirdperson_righthand": {"translation": [0, 6, 1.25]}, "thirdperson_lefthand": {"translation": [0, 6, 1.25]},
           "firstperson_righthand": {"translation": [1.5, 0, -2.75]}, "firstperson_lefthand": {"translation": [1.5, 0, -2.75]},
           "ground": {"translation": [0, 9.5, 0], "scale": [0.5, 0.5, 0.5]},
           "gui": {"rotation": [-13, 128, 65], "translation": [0.5, 0.5, 0], "scale": [0.55, 0.55, 0.55]},
           "fixed": {"translation": [0, 1.75, -0.75], "scale": [0.55, 0.55, 0.55]}}

def install():
    res = HERE.parents[2] / 'mysticalbees-mod/res/assets/mysticalbees'
    TEX.save(res / 'textures/item/ember_greataxe.png')
    (res / 'models/item/ember_axe_model.json').write_text(json.dumps(mc_json(), indent=1) + '\n')
    (res / 'models/item/ember_axe.json').write_text(json.dumps({"parent": "minecraft:builtin/entity", "gui_light": "side",
        "textures": {"particle": "mysticalbees:item/ember_greataxe"}, "display": DISPLAY}, indent=1) + '\n')
    print('installed')

if __name__ == '__main__' and sys.argv[1:] == ['install']:
    install(); sys.exit()

if __name__ == '__main__':
    out = Path(sys.argv[1] if len(sys.argv) > 1 else '/tmp/greataxe'); out.mkdir(parents=True, exist_ok=True)
    TEX.save(out / 'ember_greataxe.png')
    (out / 'ember_axe_model.json').write_text(json.dumps(mc_json(), indent=1) + '\n')
    sheet = Image.new('RGBA', (4 * 300, 460), (139, 139, 139, 255))
    for i, (yaw, pitch) in enumerate(((0.0, 0.1), (0.6, 0.25), (1.57, 0.1), (2.6, 0.3))):
        sheet.paste(render(yaw, pitch, 460, 9.0, (8, 7, 8)).crop((80, 0, 380, 460)), (i * 300, 0))
    sheet.save(out / 'greataxe_views.png'); print('ok', out)
