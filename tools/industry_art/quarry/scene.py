"""The Arcane Quarry at work: four Corners at the corners of the square, light running from shard to shard round the edge and
from all four to a point over the middle, then down the shaft; the real pickaxes working at the bottom (one winding up, one striking,
one carrying) and what they break riding the light up. Rendered from the real model files with zview, the ground cut away so the
pit shows.
    python3 scene.py <assets dir written by models.py> <out dir>"""
import math, os, sys, json, tempfile
import numpy as np
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H)
import zview as Z
from preview import Shot, corner, PICK, AXLE, scale
CUBES = tempfile.mkdtemp()
def cube(name, tex, top=None):
    p = f'{CUBES}/{name}.json'
    if not os.path.exists(p):
        f = {k: {"texture": "#s", "uv": [0, 0, 16, 16]} for k in ('north', 'south', 'east', 'west', 'down')}
        f['up'] = {"texture": "#t", "uv": [0, 0, 16, 16]}
        json.dump({"textures": {"s": tex, "t": top or tex}, "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": f}]}, open(p, 'w'))
    return p
PIT = (2, 7, 2, 6); DEPTH = 4                      # x 2..6, z 2..5, seen from high enough to look in
def block(x, y, z):
    if y == 5: return cube('grass', 'minecraft:block/grass_block_side', 'minecraft:block/grass_top_tinted')
    if y == 4: return cube('dirt', 'minecraft:block/dirt')
    ores = {(3, 1, 1): 'iron_ore', (6, 1, 3): 'coal_ore', (5, 1, 4): 'copper_ore', (2, 2, 2): 'iron_ore', (7, 1, 2): 'diamond_ore', (4, 3, 0): 'coal_ore'}
    if (x, y, z) in ores: return cube(ores[(x, y, z)], 'minecraft:block/' + ores[(x, y, z)])
    return cube('stone', 'minecraft:block/stone')
def scene(t=.8):
    sh = Shot((1200, 980), 7.0, (72, 66, 66), yaw=30, pitch=48); S = sh.S
    for x in range(9):
        for z in range(9):
            for y in range(6):
                if PIT[0] <= x < PIT[1] and PIT[2] <= z < PIT[3] and y >= 6 - DEPTH: continue
                S.model(block(x, y, z), CUBES, move=Z.shift(x * 16, y * 16, z * 16))
    # the four Corners, one just outside each corner of the square
    spots = [(PIT[0] - 1, 6, PIT[2] - 1), (PIT[1], 6, PIT[2] - 1), (PIT[0] - 1, 6, PIT[3]), (PIT[1], 6, PIT[3])]
    tips = [corner(sh, at=(x * 16, y * 16, z * 16), lit=True, t=t + i) for i, (x, y, z) in enumerate(spots)]
    sh.model('quarry_controller_lit', Z.chain(Z.rot_y(90), Z.shift((PIT[0] - 2) * 16, 6 * 16, (PIT[2] - 1) * 16)))
    mid = np.array([(PIT[0] + PIT[1]) / 2 * 16, 6 * 16 + 34, (PIT[2] + PIT[3]) / 2 * 16])
    order = [0, 1, 3, 2]
    for a, b in zip(order, order[1:] + order[:1]): sh.beam(tips[a], tips[b], .8, peak=170)
    for p in tips: sh.beam(p, mid, .9, peak=130)
    floor = (6 - DEPTH) * 16
    sh.beam(mid, (mid[0], floor + 4, mid[2]), 2.6, peak=120); sh.halo(mid, 6, peak=170)
    x0, z0 = PIT[0] * 16, PIT[2] * 16
    sh.item((x0 + 20, floor + 14, z0 + 12), 11, PICK, yaw=-30, roll=-10); sh.halo((x0 + 20, floor + 14, z0 + 12), 5, peak=60)        # winding up
    sh.item((x0 + 58, floor + 8, z0 + 10), 11, PICK, yaw=-30, roll=-95); sh.halo((x0 + 53, floor + 1, z0 + 10), 8, (255, 236, 200), 210)   # striking
    for k, h in enumerate((16, 32, 50, 68)):                                          # what they broke twirls up in a purple mist
        c = (mid[0] + 3 * math.sin(k * 2.1), floor + h, mid[2] + 3 * math.cos(k * 2.1))
        sh.item(c, 10, '/tmp/vanilla/tex/item/' + ('raw_iron', 'coal', 'raw_copper', 'diamond')[k] + '.png', yaw=-30 + (k % 2 * 2 - 1) * 25, roll=k * 35)
        sh.halo(c, 9, (176, 120, 255), 150)
        for m in range(5):                                                             # the mist trailing under it
            sh.halo((c[0] + 2.5 * math.sin(k + m), c[1] - 3 - m * 2.4, c[2] + 2.5 * math.cos(k * 3 + m)), 3.6 + m * .4, (170, 120, 250), 170 - m * 28)
    sh.item((mid[0] + 14, floor + 46, mid[2] + 6), 11, PICK, yaw=-30, roll=-45); sh.halo((mid[0] + 14, floor + 46, mid[2] + 6), 5, peak=60)
    return sh.image()
def wall_scene(t=.8):
    """Any direction (owner, 23 Dec): the same four Corners set on a wall, standing out from it, tunnel straight in."""
    from preview import rot_x
    sh = Shot((1100, 900), 6.0, (64, 44, 0), yaw=58, pitch=18); S = sh.S
    HOLE = (2, 6, 1, 5); DEEP = 3                                      # x 2..5, y 1..4, dug 3 blocks into the wall (+z)
    for x in range(8):
        for y in range(6):
            for z in range(4):
                if HOLE[0] <= x < HOLE[1] and HOLE[2] <= y < HOLE[3] and z < DEEP: continue
                S.model(cube('stone', 'minecraft:block/stone') if (x * 7 + y * 3 + z) % 11 else cube('coal_ore', 'minecraft:block/coal_ore'), CUBES, move=Z.shift(x * 16, y * 16, z * 16))
    tips = []
    for i, (x, y) in enumerate(((HOLE[0] - 1, HOLE[2] - 1), (HOLE[1], HOLE[2] - 1), (HOLE[0] - 1, HOLE[3]), (HOLE[1], HOLE[3]))):
        at = (x * 16, y * 16, -16)                                     # on the wall's face, standing out toward you
        turn = Z.chain(rot_x(-90, 8, 8), Z.shift(0, 0, 8))             # the rig's foot against the wall, its head out
        sh.model('quarry_corner_lit', Z.chain(turn, Z.shift(*at)))
        hub = np.array([at[0] + 8, at[1] + 8, at[2] + 16 - AXLE + 8], float)
        sh.model('quarry_wheel_lit', Z.chain(Z.rot_y(20 + i * 30), Z.rot_z(90, 8, 8), Z.shift(0, AXLE - 8, 0), turn, Z.shift(*at)))
        sh.model('quarry_shard', Z.chain(scale(.38), Z.shift(hub[0] - 8, hub[1] - 8, hub[2] - 8))); sh.halo(hub, 4.5, peak=140)
        tips.append(hub)
    mid = np.array([(HOLE[0] + HOLE[1]) / 2 * 16, (HOLE[2] + HOLE[3]) / 2 * 16, -34.0])
    for a, b in zip([0, 1, 3, 2], [1, 3, 2, 0]): sh.beam(tips[a], tips[b], .8, peak=170)
    for p in tips: sh.beam(p, mid, .9, peak=130)
    sh.beam(mid, (mid[0], mid[1], DEEP * 16 - 4), 2.6, peak=120); sh.halo(mid, 6, peak=170)
    for k, zz in enumerate((30, 14, -4)):
        c = (mid[0] + 3 * math.sin(k * 2), mid[1] + 3 * math.cos(k * 2), zz)
        sh.item(c, 10, '/tmp/vanilla/tex/item/' + ('coal', 'raw_iron', 'coal')[k] + '.png', yaw=-30, roll=k * 40); sh.halo(c, 8, (176, 120, 255), 140)
    return sh.image()

def area_scene():
    """Before you press Start (owner, 23 Dec: "the depth and outlines should show before it even starts, so you can see the center,
    make sure its where you want it, and how deep you want it"): the Corners stand still, and the area shows through the ground as a
    see-through box down to the depth set on the controller, with a marker on the centre and a label with the depth."""
    import zview as ZZ
    from PIL import ImageDraw, ImageFont
    SQ = (2, 9, 2, 8); G = 9; DEEP = 8                                    # a 7 x 6 square, ground 9 deep, set to dig 8
    sh = Shot((1100, 1180), 4.8, (88, 66, 84), yaw=30, pitch=34); S = sh.S
    N = 11
    for x in range(N):
        for z in range(N):
            for y in range(G):
                if y < G - 1 and 0 < x < N - 1 and 0 < z < N - 1: continue    # only the shell shows
                if y == G - 1: b = cube('grass', 'minecraft:block/grass_block_side', 'minecraft:block/grass_top_tinted')
                elif y >= G - 3: b = cube('dirt', 'minecraft:block/dirt')
                else: b = cube('stone', 'minecraft:block/stone') if (x * 5 + y * 3 + z * 7) % 13 else cube('coal_ore', 'minecraft:block/coal_ore')
                S.model(b, CUBES, move=Z.shift(x * 16, y * 16, z * 16))
    S.z[:] = -1e9                                                            # what follows shows through the ground, as it will in game
    top = G * 16
    spots = [(SQ[0] - 1, SQ[2] - 1), (SQ[1], SQ[2] - 1), (SQ[0] - 1, SQ[3]), (SQ[1], SQ[3])]
    for i, (x, z) in enumerate(spots): corner(sh, at=(x * 16, top, z * 16), lit=False, picks=0)
    sh.model('quarry_controller', Z.chain(Z.rot_y(90), Z.shift((SQ[0] - 2) * 16, top, (SQ[2] - 1) * 16)))
    x0, x1, z0, z1, y1, y0 = SQ[0] * 16, SQ[1] * 16, SQ[2] * 16, SQ[3] * 16, top, top - DEEP * 16
    import numpy as np
    from PIL import Image
    tint = np.zeros((4, 4, 4), np.float32); tint[..., :3] = (170, 120, 255); tint[..., 3] = 46
    for cs in (((x1, y1, z0), (x0, y1, z0), (x1, y0, z0)), ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)), ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)),
               ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0)), ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0))):
        S.face(cs, tint, (0, 0, 16, 16), 0, 1.0); S.face((cs[1], cs[0], (cs[1][0] + cs[2][0] - cs[0][0], cs[1][1] + cs[2][1] - cs[0][1], cs[1][2] + cs[2][2] - cs[0][2])), tint, (0, 0, 16, 16), 0, 1.0)
    P = [(x, y, z) for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)]
    for a in P:
        for b in P:
            if a < b and sum(u != v for u, v in zip(a, b)) == 1: sh.beam(a, b, .7, (200, 160, 255), 200)
    c = ((x0 + x1) / 2, top, (z0 + z1) / 2)
    sh.beam((c[0] - 8, top + .3, c[2]), (c[0] + 8, top + .3, c[2]), .7, (255, 236, 200), 230)      # the centre: a cross on the ground
    sh.beam((c[0], top + .3, c[2] - 8), (c[0], top + .3, c[2] + 8), .7, (255, 236, 200), 230)
    sh.beam(c, (c[0], top + 40, c[2]), 1.0, (255, 236, 200), 200); sh.halo((c[0], top + 40, c[2]), 4, (255, 236, 200), 200)
    sh.beam((c[0], y0, c[2]), c, .5, (255, 236, 200), 120)                                          # and down to the floor it will reach
    im = sh.image(); d = ImageDraw.Draw(im)
    font = ImageFont.truetype(H + '/../fonts/Tiny5.ttf', 24)
    def label(p, s, dx=0, dy=0):
        x, y, _ = S.proj(np.asarray(p, float)); x += dx; y += dy; w = d.textlength(s, font=font)
        d.rectangle((x - w / 2 - 8, y - 18, x + w / 2 + 8, y + 14), fill=(16, 0, 16)); d.text((x - w / 2, y - 16), s, font=font, fill=(255, 255, 255))
    label((c[0], top + 40, c[2]), 'Center', dy=-26)
    front = max(((x, z) for x in (x0, x1) for z in (z0, z1)), key=lambda q: S.proj(np.array([q[0], top, q[1]], float))[1])
    label((front[0], (y0 + y1) / 2, front[1]), '8 deep', dx=-64)
    label((front[0], top, front[1]), '7 x 6', dx=70, dy=-6)
    return im

if __name__ == "__main__":
    out = sys.argv[2]; os.makedirs(out, exist_ok=True)
    scene().save(out + '/ch14_quarry_at_work.png')
    wall_scene().save(out + '/ch14_quarry_in_a_wall.png')
    area_scene().save(out + '/ch14_quarry_area_before_start.png')
