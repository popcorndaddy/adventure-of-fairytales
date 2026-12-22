"""Stormforged redesign icons (approved 22 Dec): Thunderstrike Hammer, Tempest Spear, Stormcaller Rod.
Drawn by hand in Stormforged's own steel, silver and lightning palette."""
from PIL import Image
SP = {'o': (8, 8, 16), '1': (24, 24, 40), '2': (40, 40, 56), '3': (56, 56, 80), '4': (72, 72, 96), '5': (96, 96, 120),
      '6': (120, 120, 144), '7': (144, 144, 168), '8': (176, 176, 192), '9': (208, 208, 216), 'w': (236, 236, 244),
      'g': (0, 150, 170), 'h': (0, 232, 240), 'i': (150, 240, 255), 'j': (230, 253, 255),
      'k': (44, 34, 40), 'l': (66, 52, 58), 'm': (92, 74, 78)}      # dark leather for the grips
def img(rows):
    im = Image.new('RGBA', (len(rows[0]), len(rows)), (0, 0, 0, 0)); px = im.load()
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': px[x, y] = SP[c] + (255,)
    return im
def blank(): return [list('.' * 32) for _ in range(32)]
def put(g, rows, ox, oy):
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': g[oy + y][ox + x] = c
def shaft(g, x_top, y0, y1, tones, outline='o'):
    """a 45-degree handle running down-left: at row y its left pixel sits at x_top-(y-y0)"""
    for y in range(y0, y1):
        x = x_top - (y - y0)
        row = [outline] + list(tones(y)) + [outline]
        for i, c in enumerate(row):
            xx = x - 1 + i
            if 0 <= xx < 32 and (g[y][xx] == '.' or c != outline): g[y][xx] = c
def fin(g): return [''.join(r) for r in g]

def hammer():
    g = blank()
    put(g, [
        ".oo..............oo.",
        ".o9o............o7o.",
        "..oooooooooooooooo..",
        ".o998o99888877o877o.",
        ".o987o76676665o766o.",
        ".o8w6o5654i455o6w5o.",
        ".o876o554ij344o655o.",
        ".o765o4hji4434o544o.",
        ".o7w5o44ij4333o5w4o.",
        ".o654o4i433323o433o.",
        ".o543o33323222o322o.",
        ".o432o22222111o211o.",
        "..oooooooooooooooo..",
    ], 12, 0)
    # handle: a silver collar under the head, then dark leather wraps, then a pommel with a lightning gem
    def tones(y):
        if y <= 13: return '987'
        if y in (17, 18): return '876'
        return 'mlk' if y % 2 else 'lkk'
    shaft(g, 21, 13, 28, tones)
    put(g, ['.oooo.', 'o98o..', 'o8ho..', 'oihio.', '.oooo.'][:5], 3, 26)
    put(g, ['ooo', '8io', 'ooo'], 4, 27)
    return fin(g)

def spear():
    g = blank()
    def tones(y): return '97' if y % 5 else '86'
    shaft(g, 19, 13, 29, tones)
    # leaf blade along the diagonal: silver edges round a lightning core, tip at the top right
    put(g, [
        "..........ooo",
        ".........o9wo",
        "........o9wio",
        ".......o98jho",
        "......o98ih5o",
        ".....o98ih54o",
        "....o98ih54o.",
        "...o98ih54o..",
        "..o98ih54o...",
        "..o8ih54o....",
        "..ohg44o.....",
        "...ooo.......",
    ], 18, 0)
    # lightning-bolt side prongs at the blade's base, square to the shaft
    put(g, [
        "oo....",
        "o9o...",
        ".ohoo.",
        "..o9ho",
        ".oho..",
        "..o...",
    ], 14, 6)
    put(g, [
        "...o..",
        "..oho.",
        "oh9o..",
        ".oohoo",
        "...o9o",
        "....oo",
    ], 21, 12)
    put(g, ['.oo.', 'o8io', 'oiho', '.oo.'], 2, 27)
    return fin(g)

def rod():
    g = blank()
    for y in range(13, 31):                    # shaft
        g[y][14] = 'o'; g[y][15] = '8' if y % 6 else '9'; g[y][16] = '5' if y % 6 else '6'; g[y][17] = 'o'
    for y in (20, 21, 22, 25, 26, 27):
        g[y][15] = 'm'; g[y][16] = 'k'
    put(g, ['.oo.', 'o98o', '.oo.'], 14, 29)
    # a lightning-rod crown: a tall spire and two hooked side prongs holding a floating storm orb
    put(g, [
        "...............oo...............",
        "..............o9jo..............",
        "..............o9io..............",
        "..........oo..o8ho..oo..........",
        ".........o9o..o8ho..o6o.........",
        ".........o8o.ooooo..o5o.........",
        ".........o8oo23332oo5o..........",
        "..........oo2344432o5o..........",
        "..........o23hijh432o...........",
        "..........o34ijjh432o...........",
        "..........o23hih4432o...........",
        "..........oo2334432oo...........",
        "...........o8o222o5o............",
        "...........oo98876oo............",
        ".............o9876o.............",
        ".............oo86oo.............",
    ], 0, 0)
    return fin(g)

PIECES = {'hammer': hammer(), 'spear': spear(), 'rod': rod()}

if __name__ == '__main__':
    import sys
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/b5'
    S = '/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/item/'
    V = '/tmp/refs/'
    refs = [V + 'v_1.21_assets_minecraft_textures_item_mace.png', V + 'v_1.20.1_assets_minecraft_textures_item_trident.png', S + 'stormforged_helmet.png']
    ims = [Image.open(f).convert('RGBA') for f in refs] + [img(PIECES[k]) for k in ('hammer', 'spear', 'rod')]
    o = Image.new('RGBA', (len(ims) * 270, 340), (139, 139, 139, 255))
    for i, im in enumerate(ims):
        w = im.size[0]; im = im.crop((0, 0, w, w)); b = im.resize((256, 256), Image.NEAREST); o.paste(b, (i * 270 + 7, 7), b)
        s = im.resize((32, 32), Image.NEAREST) if w == 16 else im; o.paste(s, (i * 270 + 7, 280), s)
        s2 = s.resize((64, 64), Image.NEAREST); o.paste(s2, (i * 270 + 60, 270), s2)
    o.save(out + '/storm_new.png')
