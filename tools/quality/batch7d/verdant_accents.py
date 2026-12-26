"""Verdantforged raised 3D pieces on the worn armour, its own design (owner, 26 Dec: "unique but close"): curved bark
horns like the helmet icon's, wound with a vine and tipped green, a blossom at the brow, a leaf-and-gold brooch, leaf pauldrons, vine wraps round the forearms, moss
kneepads, moss boot cuffs and root toe caps. The same table writes the Java model (client/VerdantAccents.java), the 64x32
texture and the preview.
"""
import sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).resolve().parent))

def _pal():
    import verdant_art
    return verdant_art.VP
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

bark = lambda x, y: 'y' if (x + y) % 3 else 'x'
leaf = lambda x, y: '7' if (x + 2 * y) % 3 == 0 else '6'
moss = lambda x, y: '6' if (x * 3 + y * 5) % 4 else '7'
def horn(dark, light):         # bark with an upright grain, lightening toward the tip
    return lambda x, y: dark if x % 2 else light
paint_box(0, 0, 2, 2, 2, horn('w', 'x'), 'x', horn('w', 'x'), 'w')     # horn base, out from the temple
paint_box(16, 0, 2, 3, 2, horn('x', 'y'), 'y', horn('x', 'y'), 'x')    # horn rising
paint_box(24, 24, 2, 2, 1, horn('y', 'z'), 'z', horn('y', 'z'), 'y')   # horn bending in
paint_box(48, 24, 2, 1, 2, lambda x, y: '6' if x % 3 else '5', '6', lambda x, y: '6' if x % 3 else '5', '4')   # a band of vine wound round the horn
paint_box(32, 24, 1, 2, 1, lambda x, y: '7' if y == 0 else '6', 'h', lambda x, y: '7' if y == 0 else '6', '5')   # the tip turned to living green, glowing at the point
paint_box(40, 24, 1, 1, 2, leaf, '8', leaf, '5')                   # a leaf growing from the vine
paint_box(12, 0, 1, 1, 1, 'q', 'r', 'p', 'p')                      # blossom at the brow
TEX.load()[13, 1] = PAL['d'] + (255,)                              # its gold heart
BROOCH = ["..h..", ".hih.", "hdjdh", ".hih.", "..h.."]
brooch = lambda x, y: (BROOCH[y][x] if BROOCH[y][x] != '.' else None)
paint_box(28, 0, 5, 5, 1, lambda x, y: None, lambda x, y: None, brooch)   # a leaf-and-gold brooch on the chest (clear round it)
fill(TEX, 28 + 2 + 5, 1, 5, 5, brooch)
paint_box(0, 6, 6, 2, 7, '5', '7', '6', '3', '4')                  # pauldron plate in leaf green
fill(TEX, 7, 6, 6, 1, 'd'); fill(TEX, 7, 13, 6, 1, 'c')            # gold trim along its top and front
paint_box(40, 0, 5, 1, 6, leaf, leaf, leaf, '5')                   # the overlapping leaf on the pauldron
paint_box(0, 24, 6, 1, 6, lambda x, y: 'g' if (x + y) % 2 else '5', lambda x, y: 'g' if x % 2 else '4', None, '4')   # vine wrap round the forearm
paint_box(56, 0, 3, 2, 1, moss, '7', moss, '5')                    # moss kneepad
TEX.load()[58, 2] = PAL['q'] + (255,)                              # a tiny flower in it
paint_box(26, 16, 7, 1, 7, moss, moss, moss, '5')                  # moss boot cuff
paint_box(0, 16, 5, 2, 2, bark, 'z', bark, 'w', 'w')               # root toe cap
gp, tp = GLOW.load(), TEX.load()
for y in range(32):
    for x in range(64):
        c = tp[x, y]
        if c[3] and c[:3] in (PAL['g'], PAL['h'], PAL['i'], PAL['j']): gp[x, y] = c

# parts: name -> list of (texOffs, (x, y, z), (w, h, d), mirror) in Minecraft model space (y down, front -z)
H = [((12, 0), (-0.5, -9.4, -5.2), (1, 1, 1), False)]             # the blossom at the brow
for s in (1, -1):
    m = s == -1
    X = lambda x, w: x if s == 1 else -x - w
    # a curved horn each side, like the helmet icon's: out from the temple, up, then in to a green tip (top at y -12,
    # three pixels above the helmet), with a vine wound round it and one leaf; every piece overlaps the one below it
    H += [((0, 0), (X(-6.8, 2), -6.0, -1.0), (2, 2, 2), m),         # base, half sunk into the helmet's side
          ((16, 0), (X(-7.6, 2), -8.8, -1.0), (2, 3, 2), m),        # rising
          ((24, 24), (X(-7.0, 2), -10.6, -0.5), (2, 2, 1), m),      # bending in
          ((32, 24), (X(-6.2, 1), -12.0, -0.5), (1, 2, 1), m),      # green tip
          ((48, 24), (X(-6.8, 2), -6.4, -1.0), (2, 1, 2), m, 0.25), # vine band round the base
          ((48, 24), (X(-7.6, 2), -8.6, -1.0), (2, 1, 2), m, 0.25), # and round the rising part
          ((40, 24), (X(-8.6, 1), -8.8, -1.5), (1, 1, 2), m)]       # a leaf where the vine turns
PARTS = {
    'head': H,
    'body': [((28, 0), (-2.5, 2.0, -3.9), (5, 5, 1), False)],
    'right_arm': [((0, 6), (-4.6, -3.6, -3.6), (6, 2, 7), False), ((40, 0), (-4.9, -4.4, -3.1), (5, 1, 6), False),
                  ((0, 24), (-4.4, 5.0, -3.0), (6, 1, 6), False)],
    'left_arm': [((0, 6), (-1.4, -3.6, -3.6), (6, 2, 7), True), ((40, 0), (-0.1, -4.4, -3.1), (5, 1, 6), True),
                 ((0, 24), (-1.6, 5.0, -3.0), (6, 1, 6), True)],
    'right_knee': [((56, 0), (-1.5, 4.2, -3.4), (3, 2, 1), False)],
    'left_knee': [((56, 0), (-1.5, 4.2, -3.4), (3, 2, 1), True)],
    'right_boot': [((26, 16), (-3.5, 7.6, -3.5), (7, 1, 7), False), ((0, 16), (-2.6, 10.0, -3.8), (5, 2, 2), False)],
    'left_boot': [((26, 16), (-3.5, 7.6, -3.5), (7, 1, 7), True), ((0, 16), (-2.4, 10.0, -3.8), (5, 2, 2), True)],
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
        for (u, v), (x, y, z), (w, h, d), m, *inf in boxes:
            g = inf[0] if inf else 0.0
            lo = (x + px - g, 24 - (py + y + h + g), -(z + d + g)); hi = (x + px + w + g, 24 - (py + y - g), -z + g)
            f = box_faces(u, v, w, h, d, 1, m)
            f['south'], f['north'] = f['north'], f['south']
            sc.box(lo, hi, f, TEX); sc.box(lo, hi, f, GLOW, glow=True)

def java():
    def fmt(v): return ('%.2f' % v).rstrip('0').rstrip('.') + 'f'
    out = []
    for part, boxes in PARTS.items():
        chain = 'CubeListBuilder.create()'
        for (u, v), (x, y, z), (w, h, d), m, *inf in boxes:
            dz = 'new CubeDeformation(%s)' % fmt(inf[0]) if inf else 'z'
            chain += ('.mirror(%s)' % ('true' if m else 'false')) + '.texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d, %s)' % (u, v, fmt(x), fmt(y), fmt(z), w, h, d, dz)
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

/** Raised pieces on the worn Verdantforged armour: vine-wound horns with green tips, a brow blossom, chest brooch, leaf pauldrons,
 *  vine wraps, moss kneepads, moss boot cuffs and root toe caps. Written from tools/quality/batch7d/verdant_accents.py. */
public final class VerdantAccents {
    public final ModelPart head, body, rightArm, leftArm, rightKnee, leftKnee, rightBoot, leftBoot;

    public VerdantAccents() {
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
