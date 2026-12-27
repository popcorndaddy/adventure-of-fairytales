"""Preview sheet: snout horns and solid extra horns at three growth stages, from the side and from below."""
import sys; sys.path.insert(0, '.')
import tbl_render
from tbl_render import render
from sheet import crop
from PIL import Image, ImageDraw
R = '/home/claude/w/buddies-mod/res/assets/aof_buddies'
rows = [('firedragon', 'red'), ('firedragon', 'bronze'), ('lightningdragon', 'electric'), ('icedragon', 'blue')]
stages = [3, 4, 5]
out = Image.new('RGB', (440 * 4, 300 * len(rows) + 10), (54, 62, 78)); d = ImageDraw.Draw(out)
for i, (folder, base) in enumerate(rows):
    M = f'/tmp/iaf/assets/iceandfire/models/tabula/{folder}/{folder}_base_male.tbl'
    X = f'{R}/dragon_extras/{folder}.json'
    C = {'crystal': f'{R}/textures/dragon/extras/ice_crystal.png', 'horn': f'{R}/textures/dragon/extras/horn/{folder}_{base}.png'}
    views = [(s, 262, 8) for s in stages] + [(5, 240, -38)]
    for j, (st, yaw, pitch) in enumerate(views):
        tbl_render.STAGE[0] = st
        T = f'/tmp/iaf/assets/iceandfire/textures/models/{folder}/{base}_{st}.png'
        im = crop(render(M, T, yaw, pitch, size=(800, 700), parts=X, only='Head', extra_tex=C)); im.thumbnail((420, 260))
        out.paste(im, (j * 440, i * 300 + 30), im)
        d.text((j * 440 + 10, i * 300 + 10), f'{base} {folder[:-6]} dragon, stage {st}' + (', from below' if pitch < 0 else ''), fill=(240, 240, 240))
tbl_render.STAGE[0] = 5
out.save(sys.argv[1])
