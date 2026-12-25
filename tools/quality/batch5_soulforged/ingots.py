"""The two set ingots, on the approved ingot grid (tools/industry_art/v5/ingot_grid.py), recoloured.
Stormforged: storm steel with a cyan zigzag bolt on the top face. Soulforged: the purple set ramp with a soul-fire streak (w2.py)."""
import sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
import sf, storm3, w2

OUT = Path('/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/item')
ING = [r for r in w2.ING]   # already has the soul streak, 'o' outline

def storm():
    g = [r.replace('h', '7').replace('i', '7').replace('j', '7') for r in ING]   # take the soul streak off
    g = [list(r) for r in g]
    for x, y, c in ((2, 7, 'g'), (3, 7, 'h'), (4, 6, 'i'), (5, 6, 'j'), (6, 7, 'j'), (7, 7, 'i'), (8, 6, 'i'), (9, 5, 'h'), (10, 5, 'g')):   # a zigzag bolt lying along the bar
        g[y][x] = c
    return [''.join(r) for r in g]

# storm steel ramp onto the ingot's tones 1-8 (1 darkest)
SMAP = {'o': storm3.SP['o'], '1': storm3.SP['2'], '2': storm3.SP['3'], '3': storm3.SP['3'], '4': storm3.SP['4'], '5': storm3.SP['5'],
        '6': storm3.SP['6'], '7': storm3.SP['7'], '8': storm3.SP['9'], 'g': storm3.SP['g'], 'h': storm3.SP['h'], 'i': storm3.SP['i'], 'j': storm3.SP['j']}

def img(grid, pal):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(grid):
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), pal[c] + (255,))
    return im

if __name__ == '__main__':
    st = img(storm(), SMAP); so = img(ING, sf.PAL)
    st.save(OUT / 'stormforged_ingot.png'); so.save(OUT / 'soulforged_ingot.png')
    refs = [Image.open(f'/home/user/ref/mcassets/assets/minecraft/textures/item/{n}.png').convert('RGBA') for n in ('netherite_ingot', 'iron_ingot')]
    tiles = [st, so] + refs
    S = 10; pad = 8; W = len(tiles) * (16 * S + pad) + pad
    sheet = Image.new('RGBA', (W, 16 * S + 2 * pad + 40), (139, 139, 139, 255))
    for i, t in enumerate(tiles):
        sheet.paste(t.resize((16 * S, 16 * S), Image.NEAREST), (pad + i * (16 * S + pad), pad), t.resize((16 * S, 16 * S), Image.NEAREST))
        sheet.paste(t.resize((32, 32), Image.NEAREST), (pad + i * (16 * S + pad), 16 * S + pad + 4), t.resize((32, 32), Image.NEAREST))
    sheet.save('/mnt/project-files/aof-previews/mystical-bees/set_ingots.png'); print('ok')
