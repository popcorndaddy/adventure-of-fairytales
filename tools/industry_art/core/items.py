"""Chapter 12 items, hand-placed grids: the four pylon gems (owner approved 22 Dec: Rough, Cut, Polished, Radiant; gem and beam
colour by grade). Studied first: vanilla amethyst shard, diamond, emerald and the nether star; AE2's storage cells; Botania's
mana diamond. A Rough gem is a raw lump, mottled; Cut is the long octahedron the pylon holds; Polished is cut finer, with longer
points and a second glint; Radiant is white with prism flecks along its facets. Outlines are each gem's own darkest shade.
    python3 items.py <assets/aof_industry>      (writes textures/item)"""
import os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__)); from models import PAL

ROUGH = [
"................",
"................",
"................",
"......111.......",
".....15541.11...",
"....1554331541..",
"...15453332331..",
"..154543323221..",
"..145433232221..",
"..143433322121..",
"...14333222211..",
"....132322211...",
".....1122211....",
"................",
"................",
"................"]
CUT = [
"................",
".......1........",
"......151.......",
".....15631......",
"....1556321.....",
"...145563321....",
"..14455633221...",
"..14445633221...",
"..14445533221...",
"...144553221....",
"....1445321.....",
".....14421......",
"......141.......",
".......1........",
"................",
"................"]
POLISHED = [
".......1........",
"......151.......",
"......161.......",
".....15631......",
"....1556321.....",
"...145563321....",
"..14456633221...",
"..14455633221...",
"..14445533221...",
"...145563221....",
"....1445321.....",
".....14421......",
"......141.......",
"......131.......",
".......1........",
"................"]
RADIANT = [
".......1........",
"......151.......",
"......161.......",
".....15631......",
"....1556321.....",
"...1b5563y21....",
"..14456633221...",
"..14r55633b21...",
"..14445533221...",
"...145563y21....",
"....1b45321.....",
".....14421......",
"......141.......",
"......131.......",
".......1........",
"................"]
GEMS = {'rough_gem': (ROUGH, 'Ra'), 'cut_gem': (CUT, 'Cu'), 'polished_gem': (POLISHED, 'Po'), 'radiant_gem': (RADIANT, 'Rd')}
PRISM = {'r': 'Ra4', 'b': 'Cu4', 'y': 'Po4'}

def hexrgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def icon(grid, k):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(grid):
        for x, c in enumerate(row):
            if c != '.': im.putpixel((x, y), hexrgb(PAL[PRISM.get(c, k + c)]) + (255,))
    return im

if __name__ == "__main__":
    out = sys.argv[1] + '/textures/item'; os.makedirs(out, exist_ok=True)
    for n, (g, k) in GEMS.items(): icon(g, k).save(f'{out}/{n}.png')
