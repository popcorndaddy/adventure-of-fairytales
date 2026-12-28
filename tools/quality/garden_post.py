"""Garden Post and charm art (hand-drawn pixel grids), the post's block models, and a preview sheet.
    python3 tools/quality/garden_post.py ASSETS_DIR            # writes textures and models into the mod
    python3 tools/quality/garden_post.py --preview OUT.png     # renders the preview sheet only
"""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

def grid(rows, pal):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        assert len(r) == 16, (y, len(r), r)
        for x, c in enumerate(r):
            if c != '.':
                im.putpixel((x, y), pal[c] + (255,))
    return im

# ---------- the post's block texture (one 16x16 sheet; regions listed beside the model elements)
WOOD = {'1': (58, 36, 20), '2': (90, 58, 32), '3': (116, 78, 44), '4': (144, 102, 60), '5': (172, 130, 82), '6': (202, 164, 112)}
IRON = {'i': (34, 34, 42), 'j': (60, 60, 72), 'k': (98, 98, 112), 'l': (152, 152, 166)}
BRASS = {'m': (118, 76, 20), 'n': (182, 128, 36), 'o': (232, 186, 74), 'p': (255, 232, 150)}
COMB = {'a': (150, 70, 16), 'b': (213, 107, 43), 'c': (234, 142, 22), 'd': (250, 191, 41), 'e': (250, 222, 41)}
POST_TEX = [
    # A post side 0-3 | B end grain 4-7 | E arm side 10-15 (rows 0-1), F arm end 10-11 (rows 2-3)
    "5432343255444433",
    "5432455432333322",
    "5332455454..lkkj",
    "4432343243..kjji",
    # C top 4-9 (rows 4-9) | G arm top 10-11 (rows 4-9) | H iron 12-15 (rows 2-5) | I brass 12-15 (rows 6-7)
    "543223333254kjji",
    "542234554354jiii",
    "543235555354onpo",
    "543235555354nmon",
    "643234554354....",
    "543223333243....",
    # D foot/cap side 4-9 (rows 10-11) | K twine side 4-9 (rows 12-13) | L twine top 10-15 (rows 10-15)
    "5342655544tuuuut",
    "5432322221uvvvvu",
    "5432vuvuvuuv..vu",
    "5422tutttuuv..vu",
    "5432......uvvvvu",
    "4432......tuuuut",
]
def post_texture():
    pal = dict(WOOD); pal.update(IRON); pal.update(BRASS); pal.update(COMB); pal.update(TWINE)
    return grid(POST_TEX, pal)

def box(f, t, faces):
    return {"from": f, "to": t, "faces": {k: {"uv": v, "texture": "#all"} for k, v in faces.items()}}

def sides(u0, v0, w, h, d=None):
    """Same UV rectangle on all four sides (w wide, h tall)."""
    r = [u0, v0, u0 + w, v0 + h]
    return {"north": r, "south": r, "east": r, "west": r}

# ---------- the top piece's three arms (owner, 27 Dec: a post holds three charms, one of each slot). The front arm
# (north in the model) takes the growth charm, the east one (clockwise) the Thriving charm and the west one the harvest
# charm (GardenPostBlock.armFor). Each reaches 2 pixels past the block, so the three charms never touch as they swing.
ARM_NORTH = [
    # the arm, with a stepped brace under it where it meets the post
    box([7, 7, -2], [9, 9, 4], {"east": [10, 0, 16, 2], "west": [10, 0, 16, 2], "north": [10, 2, 12, 4],
                                "up": [10, 4, 12, 10], "down": [10, 4, 12, 10]}),
    box([7, 7, 4], [9, 9, 6], {"east": [14, 0, 16, 2], "west": [14, 0, 16, 2], "up": [10, 8, 12, 10], "down": [10, 8, 12, 10]}),
    box([7, 6, 3], [9, 7, 6], {"east": [10, 0, 13, 1], "west": [10, 0, 13, 1], "north": [10, 2, 12, 3], "down": [10, 4, 12, 7]}),
    box([7, 5, 4], [9, 6, 6], {"east": [10, 1, 12, 2], "west": [10, 1, 12, 2], "north": [10, 3, 12, 4], "down": [10, 5, 12, 7]}),
    box([7, 4, 5], [9, 5, 6], {"east": [10, 1, 11, 2], "west": [10, 1, 11, 2], "north": [10, 3, 12, 4], "down": [10, 6, 12, 7]}),
    # iron hook: down from the arm's end, then a J that the charm hangs in
    box([7.5, 5, -1], [8.5, 7, 0], dict(sides(12, 2, 1, 2), down=[12, 4, 13, 5])),
    box([7.5, 4, -1], [8.5, 5, 2], dict(sides(12, 4, 3, 1), up=[13, 2, 14, 5], down=[13, 2, 14, 5])),
    box([7.5, 5, 1], [8.5, 6, 2], dict(sides(14, 3, 1, 1), up=[14, 2, 15, 3])),
]

def turned(elements, quarter):
    """The elements turned about the block's centre, a quarter turn clockwise seen from above per step (north to east)."""
    names = ["north", "east", "south", "west"]
    out = []
    for e in elements:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        for _ in range(quarter):
            x0, z0, x1, z1 = 16 - z1, x0, 16 - z0, x1
        faces = {}
        for k, f in e["faces"].items():
            f = dict(f)
            if k in names: k = names[(names.index(k) + quarter) % 4]
            elif quarter % 2: f["rotation"] = 90 * quarter % 360
            faces[k] = f
        out.append({"from": [x0, y0, z0], "to": [x1, y1, z1], "faces": faces})
    return out

ARMS = ARM_NORTH + turned(ARM_NORTH, 1) + turned(ARM_NORTH, 3)

POST = lambda y0, y1: box([6, y0, 6], [10, y1, 10], dict(sides(0, 16 - (y1 - y0), 4, y1 - y0), up=[4, 0, 8, 4], down=[4, 0, 8, 4]))
MODELS = {
    "bottom": [POST(0, 16),
               box([5, 0, 5], [11, 2, 11], dict(sides(4, 10, 6, 2), up=[4, 4, 10, 10], down=[4, 4, 10, 10]))],
    "middle": [POST(0, 16),
               # twine wrapped round the post
               box([5, 10, 5], [11, 12, 11], dict(sides(4, 12, 6, 2), up=[10, 10, 16, 16], down=[10, 10, 16, 16]))],
    "top": [POST(0, 10),
            box([5, 10, 5], [11, 11, 11], dict(sides(4, 10, 6, 1), up=[4, 4, 10, 10], down=[4, 4, 10, 10])),
            box([7, 11, 7], [9, 13, 9], dict(sides(12, 6, 2, 2), up=[14, 6, 16, 8])),
            ] + ARMS,
}

def model_json(part):
    return {"parent": "block/block", "ambientocclusion": False, "render_type": "minecraft:cutout",
            "textures": {"particle": "mysticalbees:block/garden_post", "all": "mysticalbees:block/garden_post"},
            "elements": MODELS[part]}

# ---------- item sprites
POST_ITEM = [
    ".......o........",
    ".....65543......",
    "......543.......",
    "......54444443..",
    "......5433..k...",
    "......543..wyw..",
    "......543.wy.xw.",
    "......543.y...x.",
    "......543.wx.xw.",
    "......543..ace..",
    "......543.......",
    "......543.......",
    "......543.......",
    "......543.......",
    ".....654432.....",
    ".....322221.....",
]
LEAF = {'g': (16, 58, 26), 'h': (38, 104, 40), 'i': (76, 150, 54), 'j': (140, 198, 86), 'k': (196, 232, 128)}
TWINE = {'t': (88, 56, 28), 'u': (150, 108, 62), 'v': (200, 160, 104)}
WREATH = [
    "......tuut......",
    "......u..v......",
    "....gg.tu.gg....",
    "...gjigthgiig...",
    "..gkihg..ghhig..",
    "..gjhg....ghig..",
    ".gihg......ghhg.",
    "gkih........gig.",
    ".gjhg......ghig.",
    ".gihg......ghhg.",
    "..gihg....ghig..",
    "..gjhacddcaghg..",
    "...gaedecdcag...",
    "...acdbcdbca....",
    "....abaabba.....",
    ".......c........",
]
BLOOM = {'p': (120, 28, 70), 'q': (204, 74, 130), 'r': (244, 140, 186), 's': (255, 214, 232),
         'y': (150, 96, 10), 'z': (240, 190, 40), 'x': (255, 240, 150),
         'l': (30, 52, 130), 'm': (80, 120, 220), 'n': (170, 200, 255)}
BUNDLE = [
    "................",
    "....pp...yy.....",
    "...pqrp.yzxy....",
    "...prsqpyxzy.l..",
    "..ppqrqpyzzylml.",
    "..jpppp.iyylmnml",
    ".jih..hiiij.lmml",
    "...hi.hih.hil...",
    "....hihhih......",
    ".....tuvvut.....",
    ".....tuuuut.....",
    "......hiih......",
    "......hihh......",
    "......hiih......",
    "......ghhg......",
    "......gggg......",
]
WAX = {'a': (110, 52, 12), 'b': (240, 176, 60), 'c': (190, 120, 30)}
CHARM = [
    "................",
    ".......tu.......",
    "......t..u......",
    ".......uv.......",
    "......abba......",
    ".....abccba.....",
    "....abc45cba....",
    "...abc4554cba...",
    "...abc5543cba...",
    "...abc4432cba...",
    "...abc3321cba...",
    "....abc21cba....",
    ".....abccba.....",
    "......abba......",
    ".......aa.......",
    "................",
]
TIERS = [("inferium", 0x748E00), ("prudentium", 0x008C23), ("tertium", 0xB74900),
         ("imperium", 0x007FDB), ("supremium", 0xC40000), ("insanium", 0x4D086D)]

def gem_ramp(rgb):
    """Five tones from one essence colour: darker and cooler down, lighter and warmer up (palette, not shape)."""
    r, g, b = (rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255
    def mix(c, t, k): return tuple(int(c[i] + (t[i] - c[i]) * k) for i in range(3))
    base = (r, g, b)
    return {'1': mix(base, (10, 6, 30), 0.6), '2': mix(base, (20, 10, 40), 0.3), '3': base,
            '4': mix(base, (255, 250, 200), 0.35), '5': mix(base, (255, 255, 235), 0.7)}

def post_item():
    return grid(POST_ITEM, dict(WOOD, **IRON, **BRASS, **COMB, w=(16, 58, 26), x=(38, 104, 40), y=(140, 198, 86)))

def charm_sprites():
    out = {"honeycomb_wreath": grid(WREATH, dict(LEAF, **TWINE, **COMB)),
           "bloom_bundle": grid(BUNDLE, dict(LEAF, **TWINE, **BLOOM))}
    for name, col in TIERS:
        out[name + "_charm"] = grid(CHARM, dict(WAX, **TWINE, **gem_ramp(col)))
    return out

# ---------- preview renderer for Java block models (orthographic, crisp texels)
FACES = {"north": ((1, 1, 0), (0, 1, 0), (1, 0, 0)), "south": ((0, 1, 1), (1, 1, 1), (0, 0, 1)),
         "east": ((1, 1, 1), (1, 1, 0), (1, 0, 1)), "west": ((0, 1, 0), (0, 1, 1), (0, 0, 0)),
         "up": ((0, 1, 0), (1, 1, 0), (0, 1, 1)), "down": ((0, 0, 1), (1, 0, 1), (0, 0, 0))}
SHADE = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "east": 0.6, "west": 0.6}

def render(quads, tex, yaw=225, pitch=30, scale=10, size=(420, 700), origin=(0.5, 0, 0.5), oy=None):
    """quads: (corner points in blocks, uv [u0,v0,u1,v1] in 0-16, face name, texture array)."""
    a, p = math.radians(yaw), math.radians(pitch)
    Ry = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    Rx = np.array([[1, 0, 0], [0, math.cos(p), -math.sin(p)], [0, math.sin(p), math.cos(p)]])
    cam = Rx @ Ry
    W, H = size
    img = np.zeros((H, W, 4), np.uint8); zb = np.full((H, W), np.inf)
    k = scale * 16
    cy = H * 0.85 if oy is None else oy
    for pts, uv, face, tx in quads:
        TH, TW = tx.shape[:2]
        sp = []
        for q in pts:
            c = cam @ (np.array(q) - np.array(origin))
            sp.append(np.array([W / 2 + c[0] * k, cy - c[1] * k, -c[2]]))
        o, es, et = sp[0], sp[1] - sp[0], sp[2] - sp[0]
        det = es[0] * et[1] - es[1] * et[0]
        if abs(det) < 1e-6: continue
        xs = [o[0], o[0] + es[0], o[0] + et[0], o[0] + es[0] + et[0]]; ys = [o[1], o[1] + es[1], o[1] + et[1], o[1] + es[1] + et[1]]
        x0, x1 = max(0, int(min(xs))), min(W, int(max(xs)) + 2); y0, y1 = max(0, int(min(ys))), min(H, int(max(ys)) + 2)
        if x0 >= x1 or y0 >= y1: continue
        gx, gy = np.meshgrid(np.arange(x0, x1) + .5, np.arange(y0, y1) + .5)
        dx, dy = gx - o[0], gy - o[1]
        s_ = (dx * et[1] - dy * et[0]) / det; t_ = (es[0] * dy - es[1] * dx) / det
        ins = (s_ >= 0) & (s_ < 1) & (t_ >= 0) & (t_ < 1)
        u = np.clip(np.floor((uv[0] + s_ * (uv[2] - uv[0])) * TW / 16).astype(int), 0, TW - 1)
        v = np.clip(np.floor((uv[1] + t_ * (uv[3] - uv[1])) * TH / 16).astype(int), 0, TH - 1)
        col = tx[v, u]; depth = o[2] + s_ * es[2] + t_ * et[2]
        ok = ins & (col[..., 3] > 127) & (depth < zb[y0:y1, x0:x1])
        rgb = np.clip(col[..., :3] * SHADE.get(face, 1.0), 0, 255).astype(np.uint8)
        reg = img[y0:y1, x0:x1]; reg[ok, :3] = rgb[ok]; reg[ok, 3] = 255; zb[y0:y1, x0:x1][ok] = depth[ok]
    return Image.fromarray(img, "RGBA")

def model_quads(elements, tex, dy=0, rot=0):
    q = []
    for e in elements:
        lo = np.array(e["from"], float) / 16; hi = np.array(e["to"], float) / 16
        for face, f in e["faces"].items():
            a, b, c = FACES[face]
            pts = [lo + (hi - lo) * np.array(v) + [0, dy, 0] for v in (a, b, c)]
            q.append((pts, f["uv"], face, tex))
    return q

def sprite_quad(img, centre, size_px, dy=0, sway=0.0):
    """A flat item hanging from its top edge in the x/y plane (the BER draws it the same way)."""
    tx = np.asarray(img); s = size_px
    cx, cy, cz = centre
    ang = math.radians(sway)
    def at(x, y):
        return [cx + x * math.cos(ang) - y * math.sin(ang) * 0, cy + dy + y, cz + x * math.sin(ang) * 0]
    top_l = [cx - s / 2 + math.sin(ang) * 0, cy + dy, cz]
    pts = [np.array([cx - s / 2, cy + dy, cz]), np.array([cx + s / 2, cy + dy, cz]), np.array([cx - s / 2, cy + dy - s, cz])]
    if sway:
        piv = np.array([cx, cy + dy, cz])
        R = np.array([[math.cos(ang), -math.sin(ang), 0], [math.sin(ang), math.cos(ang), 0], [0, 0, 1]])
        pts = [piv + R @ (p - piv) for p in pts]
    return [(pts, [0, 0, 16, 16], "south", tx), (pts[::-1][:1] + pts[1:2] + pts[2:3], [0, 0, 16, 16], "north", tx)][:1]

def preview(out):
    tex = np.asarray(post_texture())
    sprites = charm_sprites()
    try: font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 20)
    except Exception: font = ImageFont.load_default()
    quads = (model_quads(MODELS["bottom"], tex, 0) + model_quads(MODELS["middle"], tex, 1) + model_quads(MODELS["top"], tex, 2))
    # the charm hangs from the hook's J (x 8/16, y 2 + 4/16, z 2.5/16), half a block across
    views = []
    for name in ("honeycomb_wreath", "bloom_bundle", "imperium_charm"):
        q = quads + sprite_quad(sprites[name], (0.5, 2 + 4.5 / 16, 2.5 / 16), 0.625)
        views.append((name, render(q, tex, yaw=150, pitch=20, scale=9, size=(300, 560), oy=520)))
    side = render(quads + sprite_quad(sprites["honeycomb_wreath"], (0.5, 2 + 4.5 / 16, 2.5 / 16), 0.625), tex, yaw=270, pitch=15, scale=9, size=(300, 560), oy=520)
    big = Image.new("RGBA", (1500, 1180), (48, 48, 52, 255)); d = ImageDraw.Draw(big)
    d.text((16, 12), "Garden Post, three blocks tall, with a charm on its hook (from the front, and from the side)", fill=(235, 235, 235), font=font)
    x = 16
    for name, im in views + [("side", side)]:
        d.rectangle([x, 44, x + 299, 44 + 559], fill=(139, 139, 139)); big.alpha_composite(im, (x, 44)); x += 316
    y = 630
    d.text((16, y), "Charms: Honeycomb Wreath, Bloom Bundle, Essence Charms (Inferium to Insanium), and the post's item", fill=(235, 235, 235), font=font); y += 34
    names = ["honeycomb_wreath", "bloom_bundle"] + [t + "_charm" for t, _ in TIERS]
    T = 128; x = 16
    for n in names:
        d.rectangle([x, y, x + T - 1, y + T - 1], fill=(139, 139, 139)); big.alpha_composite(sprites[n].resize((T, T), Image.NEAREST), (x, y)); x += T + 12
    d.rectangle([x, y, x + T - 1, y + T - 1], fill=(139, 139, 139))
    big.alpha_composite(post_item().resize((T, T), Image.NEAREST), (x, y))
    y += T + 24
    d.text((16, y), "In an inventory slot, GUI scale 2 and 3", fill=(235, 235, 235), font=font); y += 34
    x = 16
    for sc in (2, 3):
        for n in names + ["post"]:
            im = post_item() if n == "post" else sprites[n]
            s = 18 * sc
            d.rectangle([x, y, x + s - 1, y + s - 1], fill=(139, 139, 139))
            d.line([x, y, x + s - 1, y], fill=(55, 55, 55), width=sc); d.line([x, y, x, y + s - 1], fill=(55, 55, 55), width=sc)
            d.line([x, y + s - 1, x + s - 1, y + s - 1], fill=(255, 255, 255), width=sc); d.line([x + s - 1, y, x + s - 1, y + s - 1], fill=(255, 255, 255), width=sc)
            big.alpha_composite(im.resize((16 * sc, 16 * sc), Image.NEAREST), (x + sc, y + sc)); x += s + 4
        x += 24
    big.alpha_composite(post_texture().resize((128, 128), Image.NEAREST), (1350, 640))
    d.text((1350, 772), "block texture", fill=(200, 200, 200), font=font)
    big.save(out)

def write_assets(assets):
    """Textures, block models, blockstate and item models for the post and every charm."""
    def save(rel, data):
        path = os.path.join(assets, rel)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        if isinstance(data, Image.Image):
            data.save(path)
        else:
            with open(path, "w") as f:
                json.dump(data, f, indent=1)
                f.write("\n")
    save("textures/block/garden_post.png", post_texture())
    save("textures/item/garden_post.png", post_item())
    for name, img in charm_sprites().items():
        save(f"textures/item/{name}.png", img)
        save(f"models/item/{name}.json", {"parent": "item/generated", "textures": {"layer0": f"mysticalbees:item/{name}"}})
    save("models/item/garden_post.json", {"parent": "item/generated", "textures": {"layer0": "mysticalbees:item/garden_post"}})
    variants = {}
    for part in MODELS:
        save(f"models/block/garden_post_{part}.json", model_json(part))
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            v = {"model": f"mysticalbees:block/garden_post_{part}"}
            if y:
                v["y"] = y
            variants[f"facing={facing},part={part}"] = v
    save("blockstates/garden_post.json", {"variants": variants})

if __name__ == "__main__":
    if sys.argv[1] == "--preview":
        preview(sys.argv[2])
    else:
        write_assets(sys.argv[1])
