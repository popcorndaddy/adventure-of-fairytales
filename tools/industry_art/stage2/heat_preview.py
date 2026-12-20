"""Preview: an Ember Boiler with a Brass Heat Pipe run to a Mechanical Press, and a second press touching the boiler,
cold and then heating (pipes glow, the fire-box door glows). Depth-correct, from the real model files (zview).
python3 heat_preview.py <assets/aof_industry> <vanilla assets> <out dir>"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'zview'))
from PIL import Image, ImageDraw
import zview as Z

A, VAN, OUT = sys.argv[1:4]
MODELS = os.path.join(A, 'models')
ROOTS = {'aof_industry': os.path.join(A, 'textures'), 'minecraft': os.path.join(VAN, 'textures')}
m = lambda n: os.path.join(MODELS, 'block', n + '.json')
TURN = {'north': lambda p: p, 'east': Z.rot_y(90), 'south': Z.rot_y(180), 'west': Z.rot_y(270),
        'up': lambda p: (p[0], 16 - p[2], p[1]), 'down': lambda p: (p[0], p[2], 16 - p[1])}

def at(bx, by, bz, f=None):
    s = Z.shift(16 * bx, 16 * by, 16 * bz)
    return Z.chain(f, s) if f else s

def scene(hot):
    sc = Z.Scene(ROOTS, scale=9, size=(900, 620), centre=(28, 8, 8))
    sc.model(m('ember_boiler_on' if hot else 'ember_boiler'), MODELS, move=at(0, 0, 0))
    sfx = '_hot' if hot else ''
    for bx in (1, 2):                                  # a pipe run east from the boiler
        sc.model(m('brass_heat_pipe_core' + sfx), MODELS, move=at(bx, 0, 0))
        for side in ('east', 'west'):
            sc.model(m('brass_heat_pipe_arm' + sfx), MODELS, move=at(bx, 0, 0, TURN[side]))
    for bx, bz in ((3, 0), (0, 1)):                    # one press at the end of the pipe, one touching the boiler's back
        sc.model(m('mechanical_press'), MODELS, move=at(bx, 0, bz))
        sc.model(m('mechanical_press_head'), MODELS, move=at(bx, 0, bz))
        sc.model(m('mechanical_press_wheel'), MODELS, move=at(bx, 0, bz))
    im = sc.image()
    ImageDraw.Draw(im).text((14, 12), 'Heating' if hot else 'Cold', fill=(25, 25, 25))
    return im

a, b = scene(False), scene(True)
out = Image.new('RGB', (a.width, a.height * 2), (139, 139, 139)); out.paste(a, (0, 0)); out.paste(b, (0, a.height))
out.save(os.path.join(OUT, 'boiler_and_pipes.png'))
c = Z.Scene(ROOTS, scale=22, size=(520, 560), centre=(8, 9, 8)); c.model(m('ember_boiler_on'), MODELS)
c.image().save(os.path.join(OUT, 'boiler_close.png'))
print('ok')
