"""The questbook's look, shipped through KubeJS assets (which outrank mod resources):

- assets/ftbquests/ftb_quests_theme.txt: only the lines we change. FTB Quests reads every theme file in the resource
  stack and later ones override earlier ones, so FTB's own file (All Rights Reserved) is never copied.
- assets/ftbquests/textures/shapes/aof_<colour>_<shape>/: our own circle, hexagon and gear, drawn here: a dark slate
  face lit from the upper left and tinted by the colour, and an outline in the colour itself (FTB tints it by the
  quest's state, so done quests take a green cast and locked ones dim).
- assets/aof/textures/quests/background.png: the dusk-blue tile behind every chapter, and glow.png, the warm light
  each chapter puts behind its tree (as a chapter image).

Usage: python3 theme.py <kubejs assets dir>"""
import sys, os, math
from PIL import Image, ImageFilter, ImageDraw

OUT = sys.argv[1]
COLOURS = {
    'gold': (230, 184, 92), 'amber': (220, 140, 76), 'green': (140, 200, 102), 'steel': (158, 184, 220), 'teal': (108, 194, 198),
    'violet': (174, 136, 234), 'crimson': (214, 92, 92), 'rose': (226, 132, 170), 'sky': (120, 170, 236), 'stone': (170, 168, 160),
}
SHAPES = ['circle', 'hexagon', 'gear']

def mix(a, b, t): return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))

def mask(shape, n=128, inset=4):
    """Our own shape masks, drawn at 4x and scaled down for clean edges."""
    S = n * 4; im = Image.new('L', (S, S), 0); d = ImageDraw.Draw(im)
    c, r = S / 2, S / 2 - inset * 4
    if shape == 'circle':
        d.ellipse([c - r, c - r, c + r, c + r], fill=255)
    elif shape == 'hexagon':
        d.polygon([(c + r * math.cos(math.pi / 6 + i * math.pi / 3), c + r * math.sin(math.pi / 6 + i * math.pi / 3)) for i in range(6)], fill=255)
    elif shape == 'gear':
        teeth, pts = 8, []
        for i in range(teeth * 4):
            a = (i + 0.5) * 2 * math.pi / (teeth * 4)
            rr = r if (i % 4) in (0, 1) else r * 0.80
            pts.append((c + rr * math.cos(a), c + rr * math.sin(a)))
        d.polygon(pts, fill=255)
    return im.resize((n, n), Image.LANCZOS)

def coloured(shape, name, col):
    d = os.path.join(OUT, 'ftbquests/textures/shapes', f'aof_{name}_{shape}')
    os.makedirs(d, exist_ok=True)
    full = mask(shape)
    n = full.width
    inner = full.filter(ImageFilter.MinFilter(9))                 # the outline is the band between these two
    band = Image.composite(full, Image.new('L', (n, n), 0), Image.eval(inner, lambda v: 255 - v))
    bg = Image.new('RGBA', (n, n), (255, 255, 255, 0)); bg.putalpha(inner.point(lambda v: v * 250 // 255))
    ol = Image.new('RGBA', (n, n), (255, 255, 255, 0)); ol.putalpha(band)
    sh = Image.new('RGBA', (n, n), (255, 255, 255, 0)); sh.putalpha(full)
    # background: slate, lit upper-left, tinted by the colour, darker towards the edge
    out = Image.new('RGBA', (n, n))
    dark, lit = (22, 24, 34), mix((58, 62, 78), col, 0.22)
    for y in range(n):
        for x in range(n):
            a = bg.getpixel((x, y))[3]
            if not a: continue
            dx, dy = (x - n * 0.38) / n, (y - n * 0.36) / n
            t = min(1, math.hypot(dx, dy) * 1.55)
            out.putpixel((x, y), mix(lit, dark, t) + (a,))
    # a faint inner ring of the colour just inside the outline
    ring = ol.getchannel('A').filter(ImageFilter.MaxFilter(13)).point(lambda v: 60 if v else 0)
    inner = Image.new('RGBA', (n, n), col + (0,)); inner.putalpha(ring)
    inner.putalpha(Image.composite(inner.getchannel('A'), Image.new('L', (n, n), 0), bg.getchannel('A')))
    out.alpha_composite(inner)
    out.save(os.path.join(d, 'background.png'))
    # outline: the colour, a step lighter on the upper-left
    o = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            a = ol.getpixel((x, y))[3]
            if not a: continue
            t = ((x + y) / (2 * n))
            o.putpixel((x, y), mix(mix(col, (255, 250, 236), 0.35), mix(col, (20, 16, 24), 0.25), t) + (a,))
    o.save(os.path.join(d, 'outline.png'))
    sh.save(os.path.join(d, 'shape.png'))
    for f in ('background', 'outline', 'shape'):
        with open(os.path.join(d, f + '.png.mcmeta'), 'w') as m: m.write('{\n  "texture": {\n    "blur": true\n  }\n}\n')

def background():
    """A 64x64 tile: deep dusk blue with a faint cool grid, like FTB's squares but darker and warmer."""
    d = os.path.join(OUT, 'aof/textures/quests'); os.makedirs(d, exist_ok=True)
    t = Image.new('RGBA', (64, 64), (24, 26, 40, 255))
    for i in range(64):
        for j in range(64):
            if i % 16 == 0 or j % 16 == 0: t.putpixel((i, j), (32, 35, 52, 255))
    t.save(os.path.join(d, 'background.png'))
    # the warm glow behind a chapter's tree, soft and wide
    n = 256
    g = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            r = math.hypot(x - n / 2, y - n / 2) / (n / 2)
            a = max(0, 1 - r) ** 2.2
            g.putpixel((x, y), (245, 178, 104, round(70 * a)))
    g.save(os.path.join(d, 'glow.png'))

def theme():
    ours = ', '.join(f'aof_{c}_{sh}' for c in COLOURS for sh in SHAPES)
    lines = [
        '// Adventures of Fairytale: only what we change. FTB Quests merges every theme file in the resource stack.',
        '[*]',
        'background:          aof:textures/quests/background.png; tile_size=64',
        'extra_quest_shapes:  diamond, pentagon, hexagon, octagon, heart, gear, ' + ours,
        'quest_completed_color:              #FFB8FFB0',
        'quest_started_color:                #FFE0FFFF',
        'quest_not_started_color:            #FFFFFFFF',
        'quest_locked_color:                 #FF707070',
        'dependency_line_completed_color:    #8CDC78',
        'dependency_line_uncompleted_color:  #C8C8A070',
    ]
    d = os.path.join(OUT, 'ftbquests'); os.makedirs(d, exist_ok=True)
    with open(os.path.join(d, 'ftb_quests_theme.txt'), 'w', encoding='utf-8') as f: f.write('\n'.join(lines) + '\n')

if __name__ == '__main__':
    for name, col in COLOURS.items():
        for s in SHAPES: coloured(s, name, col)
    background(); theme()
    print(len(COLOURS) * len(SHAPES), 'shapes')
