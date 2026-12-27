"""Mock-up of the galaxy Rift Blade in a slot and large: the blade face shows a drifting starfield like the End gateway
(in game it is the real End-gateway sky, drawn by the game's own shader at screen resolution)."""
import random, sys
from PIL import Image, ImageDraw, ImageFilter

O = '/home/claude/w/buddies-mod/res/assets/aof_buddies/textures/item'
frame = Image.open(O + '/rift_blade_frame.png'); mask = Image.open(O + '/rift_blade_void.png'); tear = Image.open(O + '/rift_blade_glint.png')
SC = 20
def sky(t, w, h):
    im = Image.new('RGBA', (w, h), (10, 8, 26, 255)); d = ImageDraw.Draw(im); r = random.Random(7)
    neb = Image.new('RGBA', (w, h), (0, 0, 0, 0)); dn = ImageDraw.Draw(neb)
    for _ in range(6):
        x, y = r.randrange(w), r.randrange(h); rad = r.randrange(w // 8, w // 4); c = r.choice([(90, 40, 140), (30, 90, 110), (130, 50, 120)])
        dn.ellipse([x - rad + t * 3, y - rad, x + rad + t * 3, y + rad], fill=c + (90,))
    im.alpha_composite(neb.filter(ImageFilter.GaussianBlur(w / 20)))
    for layer, (n, speed, cols) in enumerate([(160, 2, [(60, 160, 150), (110, 80, 180)]), (90, 5, [(150, 230, 215), (210, 150, 255)]), (30, 9, [(255, 255, 255)])]):
        for _ in range(n):
            x = (r.randrange(w) + t * speed) % w; y = r.randrange(h); s = 1 + layer
            d.rectangle([x, y, x + s, y + s], fill=r.choice(cols) + (255,))
    return im
def blade(t, scale):
    W = 16 * scale
    out = Image.new('RGBA', (W, W), (0, 0, 0, 0))
    m = mask.resize((W, W), Image.NEAREST).split()[3]
    st = sky(t, W, W); st.putalpha(m); out.alpha_composite(st)
    out.alpha_composite(frame.resize((W, W), Image.NEAREST))
    tr = tear.crop((0, (t % 8) * 16, 16, (t % 8) * 16 + 16)).resize((W, W), Image.NEAREST); out.alpha_composite(tr)
    return out
frames = []
for t in range(12):
    f = Image.new('RGBA', (16 * SC + 140, 16 * SC + 20), (198, 198, 198, 255))
    f.alpha_composite(blade(t, SC), (10, 10))
    slot = Image.new('RGBA', (90, 90), (139, 139, 139, 255)); slot.alpha_composite(blade(t, 5), (5, 5))
    f.alpha_composite(slot, (16 * SC + 30, 40))
    frames.append(f.convert('RGB'))
frames[0].save(sys.argv[1]); frames[0].save(sys.argv[2], save_all=True, append_images=frames[1:], duration=120, loop=0)
