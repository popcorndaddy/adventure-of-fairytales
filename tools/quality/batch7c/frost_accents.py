"""Frostforged raised 3D pieces on the worn armour, its own design the way Soulforged has its own (owner, 26 Dec: "like the
necromancy set being slightly designed different"): an icicle crown and ice brow band on the helmet, a snowflake on the
chest and icicles down the back, jagged ice shards on the shoulders, icicle kneecaps, fur-trimmed boot cuffs and ice toe
caps. The same table writes the Java model (client/FrostAccents.java), the 64x32 texture and the preview.

    python3 tools/quality/batch7c/frost_accents.py     # prints the Java parts
"""
import sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).resolve().parent))

def _pal():
    import frost_art
    return frost_art.FP
PAL = _pal()

TEX = Image.new('RGBA', (64, 32), (0, 0, 0, 0)); GLOW = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
def fill(img, x0, y0, w, h, tone, edge=None):
    p = img.load()
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            c = tone(x - x0, y - y0) if callable(tone) else tone
            if edge and (y == y0 + h - 1 or x == x0 + w - 1) and w > 1 and h > 1: c = edge
            if c: p[x, y] = PAL[c] + (255,)
def paint_box(u, v, w, h, d, side, top, front=None, bottom=None, edge=None):
    fill(TEX, u + d, v, w, d, top); fill(TEX, u + d + w, v, w, d, bottom or side)
    fill(TEX, u, v + d, d, h, side, edge); fill(TEX, u + d, v + d, w, h, front or side, edge)
    fill(TEX, u + d + w, v + d, d, h, side, edge); fill(TEX, u + 2 * d + w, v + d, w, h, side, edge)

# icicles: bright at the tip (top for the crown, bottom for hanging ones), ice blue at the root
up_ice = lambda x, y: 'e' if y == 0 else 'd' if y == 1 else 'c'
down_ice = lambda x, y: 'c' if y == 0 else 'd' if y == 1 else 'e'
paint_box(0, 0, 1, 3, 1, up_ice, 'e', up_ice, 'b')                 # crown icicle, 3 tall
paint_box(4, 0, 1, 2, 1, up_ice, 'e', up_ice, 'b')                 # short icicle (also the back and knee icicles)
paint_box(8, 0, 9, 1, 1, 'c', 'd', lambda x, y: 'e' if x % 3 == 1 else 'd', 'b')   # ice brow band with frost glints
# the snowflake on the chest: a 5x5 plate whose front shows only the flake (the rest is clear)
FLAKE = ["j.i.j", ".iji.", "ijjji", ".iji.", "j.i.j"]
flake = lambda x, y: (FLAKE[y][x] if FLAKE[y][x] != '.' else None)
paint_box(28, 0, 5, 5, 1, lambda x, y: None, lambda x, y: None, flake)
fill(TEX, 28 + 2 * 1 + 5, 1, 5, 5, flake)                          # and on the back face, so it shows whichever way the box is read
paint_box(0, 6, 6, 2, 7, '5', '7', '6', '3', '4')                  # pauldron plate in frosted silver
fill(TEX, 7, 6, 6, 1, 'd'); fill(TEX, 7, 13, 6, 1, 'c')            # ice trim along its top and front
paint_box(40, 0, 1, 4, 1, up_ice, 'e', up_ice, 'b')                # tall shoulder shard
paint_box(44, 0, 3, 2, 1, '6', '7', '7', '4', '5')                 # kneecap
TEX.load()[46, 2] = PAL['i'] + (255,)                              # a frost glint in the kneecap
fur = lambda x, y: '8' if (x * 3 + y * 5) % 4 else '7'             # white fur, a little speckled
paint_box(26, 6, 7, 2, 7, fur, fur, fur, '6')                      # boot cuff
paint_box(0, 16, 5, 2, 2, 'c', 'd', 'd', 'b', 'b')                 # ice toe cap
gp, tp = GLOW.load(), TEX.load()
for y in range(32):
    for x in range(64):
        c = tp[x, y]
        if c[3] and c[:3] in (PAL['g'], PAL['h'], PAL['i'], PAL['j']): gp[x, y] = c

# parts: name -> list of (texOffs, (x, y, z), (w, h, d), mirror) in Minecraft model space (y down, front -z)
H = [((8, 0), (-4.5, -9.4, -5.1), (9, 1, 1), False),               # brow band across the helm's top front
     ((0, 0), (-0.5, -12.4, -5.0), (1, 3, 1), False)]              # the middle icicle, tallest
for s in (1, -1):
    m = s == -1
    X = lambda x, w: x if s == 1 else -x - w
    H += [((4, 0), (X(-2.6, 1), -11.4, -5.0), (1, 2, 1), m),        # either side of it, shorter
          ((0, 0), (X(-4.6, 1), -12.0, -4.4), (1, 3, 1), m),        # at the corners, tall again
          ((4, 0), (X(-5.4, 1), -10.6, -1.5), (1, 2, 1), m)]        # over the ears
PARTS = {
    'head': H,
    'body': [((28, 0), (-2.5, 2.0, -3.9), (5, 5, 1), False)] +
            [((4, 0), (-0.5, 2.0 + 3 * i, 2.6), (1, 2, 1), False) for i in range(3)],
    'right_arm': [((0, 6), (-4.6, -3.6, -3.6), (6, 2, 7), False), ((40, 0), (-3.4, -7.4, -0.5), (1, 4, 1), False),
                  ((0, 0), (-3.4, -6.4, -2.6), (1, 3, 1), False), ((4, 0), (-3.4, -5.4, 1.6), (1, 2, 1), False)],
    'left_arm': [((0, 6), (-1.4, -3.6, -3.6), (6, 2, 7), True), ((40, 0), (2.4, -7.4, -0.5), (1, 4, 1), True),
                 ((0, 0), (2.4, -6.4, -2.6), (1, 3, 1), True), ((4, 0), (2.4, -5.4, 1.6), (1, 2, 1), True)],
    'right_knee': [((44, 0), (-1.5, 4.2, -3.4), (3, 2, 1), False)],
    'left_knee': [((44, 0), (-1.5, 4.2, -3.4), (3, 2, 1), True)],
    'right_boot': [((26, 6), (-3.5, 7.2, -3.5), (7, 2, 7), False), ((0, 16), (-2.6, 10.0, -3.8), (5, 2, 2), False)],
    'left_boot': [((26, 6), (-3.5, 7.2, -3.5), (7, 2, 7), True), ((0, 16), (-2.4, 10.0, -3.8), (5, 2, 2), True)],
}
PIVOT = {'head': (0, 0), 'body': (0, 0), 'right_arm': (-5, 2), 'left_arm': (5, 2),
         'right_knee': (-1.9, 12), 'left_knee': (1.9, 12), 'right_boot': (-1.9, 12), 'left_boot': (1.9, 12)}
SLOT = {'head': 'helmet', 'body': 'chestplate', 'right_arm': 'chestplate', 'left_arm': 'chestplate',
        'right_knee': 'leggings', 'left_knee': 'leggings', 'right_boot': 'boots', 'left_boot': 'boots'}

def draw(sc, slots=('helmet', 'chestplate', 'leggings', 'boots')):
    sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'batch5_soulforged'))
    from armor3d import box_faces
    for part, boxes in PARTS.items():
        if SLOT[part] not in slots: continue
        px, py = PIVOT[part]
        for (u, v), (x, y, z), (w, h, d), m in boxes:
            lo = (x + px, 24 - (py + y + h), -(z + d)); hi = (x + px + w, 24 - (py + y), -z)
            f = box_faces(u, v, w, h, d, 1, m)
            f['south'], f['north'] = f['north'], f['south']
            sc.box(lo, hi, f, TEX); sc.box(lo, hi, f, GLOW, glow=True)

def java():
    def fmt(v): return ('%.2f' % v).rstrip('0').rstrip('.') + 'f'
    out = []
    for part, boxes in PARTS.items():
        chain = 'CubeListBuilder.create()'
        for (u, v), (x, y, z), (w, h, d), m in boxes:
            chain += ('.mirror(%s)' % ('true' if m else 'false')) + '.texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d, z)' % (u, v, fmt(x), fmt(y), fmt(z), w, h, d)
        out.append('        r.addOrReplaceChild("%s", %s, PartPose.ZERO);' % (part, chain))
    return '\n'.join(out)

def write_java(path):
    body = java()
    path.write_text('''package com.aof.mysticalbees.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Raised ice pieces on the worn Frostforged armour: icicle crown and brow band, chest snowflake and back icicles, shoulder
 *  shards, kneecaps, fur boot cuffs and toe caps. Written from tools/quality/batch7c/frost_accents.py (its java() output). */
public final class FrostAccents {
    public final ModelPart head, body, rightArm, leftArm, rightKnee, leftKnee, rightBoot, leftBoot;

    public FrostAccents() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        CubeDeformation z = CubeDeformation.NONE;
''' + body + '''
        ModelPart root = LayerDefinition.create(mesh, 64, 32).bakeRoot();
        head = root.getChild("head"); body = root.getChild("body");
        rightArm = root.getChild("right_arm"); leftArm = root.getChild("left_arm");
        rightKnee = root.getChild("right_knee"); leftKnee = root.getChild("left_knee");
        rightBoot = root.getChild("right_boot"); leftBoot = root.getChild("left_boot");
    }
}
''')

if __name__ == '__main__':
    print(java())
