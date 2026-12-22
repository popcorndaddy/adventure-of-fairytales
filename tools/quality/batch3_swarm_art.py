"""The wild swarm (batch 3, owner approved the deeper form, 22 Dec): a cluster of bees hanging under a tree's leaves.

Owner, 22 Dec, on a flat drawn clump: "they look like ant nests stuck to a tree". So the swarm is built from the bees
themselves: a block entity renderer draws a hanging core (the packed mass of bees underneath) and, over it, real
Productive Bees bee models at a third of their size, in the species' own texture, crawling slowly over the clump with
their wings buzzing, and a few circling it. The core's texture is taken from each species' own bee texture (its body
colours and stripe), so every species' swarm matches its bees. Studied from photos of honey bee swarms on branches.

    python3 tools/quality/batch3_swarm_art.py           # preview sheet and crawl animation
"""
from __future__ import annotations

import json
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
import meadow_bee_art as m  # noqa: E402

BEES = Path("/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/entity/bee")
VAN = Path("/tmp/mca/assets/minecraft/textures/block")
SCALE = 0.3

# the packed mass under the crawling bees, hand drawn: little bee dashes (L lit, B body, D shaded, s stripe, w wing)
TILE = ["LBsBDDBs",
        "DsBDwBsB",
        "BDDBsBDD",
        "sBDsBDLB",
        "DBsBDBsB",
        "DwDDsBDw",
        "BsBLBDsB",
        "DDsBDDBD"]

# the core: layers from the top (where it hangs from the leaves) down to its tip; (half width, y bottom, height)
LAYERS = [(3, 13, 3), (5, 9, 4), (5.5, 5, 4), (4.5, 2, 3), (2.5, 0, 2)]


def palette(tex):
    """Body colours from the species' own texture: the side of the bee's body, sorted dark to light."""
    a = np.asarray(Image.open(tex).convert("RGBA"))[10:17, 0:10].reshape(-1, 4)
    a = a[a[:, 3] > 0][:, :3]
    lum = a @ [0.3, 0.59, 0.11]
    a = a[np.argsort(lum)]
    pick = lambda q: tuple(int(c) for c in a[min(len(a) - 1, int(q * len(a)))])
    return {"s": pick(0.04), "D": pick(0.35), "B": pick(0.6), "L": pick(0.92), "w": (226, 238, 250)}


def core_box(u, v, w, h, d, pal):
    """A box's whole texture region (box layout) filled with the packed-bee tile, in shadow under the crawling bees."""
    W, H = 2 * (w + d), d + h
    im = Image.new("RGBA", (int(math.ceil(W)), int(math.ceil(H))))
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            ch = TILE[(y + u) % 8][(x + v) % 8]
            c = pal["B" if ch == "L" else ch]
            px[x, y] = tuple(int(k * 0.72) for k in c) + (255,)
    return im


def leaves_box():
    lv = Image.open(VAN / "oak_leaves.png").convert("RGBA")
    a = np.asarray(lv).astype(float)
    a[..., :3] *= np.array([0x59, 0xae, 0x30]) / 255.0
    lv = Image.fromarray(a.astype(np.uint8))
    im = Image.new("RGBA", (64, 32))
    for x in range(0, 64, 16):
        for y in range(0, 32, 16):
            im.paste(lv, (x, y))
    return im


def uvs(u, v, w, h, d):
    f5, f6, f8 = u + d, u + d + w, u + d + w + d
    faces = {"down": (f5, v, w, d), "up": (f6, v + d, w, -d), "west": (f5, v + d, -d, h),
             "north": (f5, v + d, w, h), "east": (f8, v + d, -d, h), "south": (f8, v + d, w, h)}
    return {k: {"uv": [a, b], "uv_size": [c, e]} for k, (a, b, c, e) in faces.items()}


def euler(R):
    """geo_render builds Rz(rz) Ry(-ry) Rx(-rx); this inverts it."""
    b = -math.asin(max(-1, min(1, R[2, 0])))
    a = math.atan2(R[1, 0], R[0, 0])
    c = math.atan2(R[2, 1], R[2, 2])
    return [-math.degrees(c), -math.degrees(b), math.degrees(a)]


def clinging(n, f):
    """A bee on the clump: belly to the surface (its up is the outward normal n), head toward f."""
    n = np.array(n, float); n /= np.linalg.norm(n)
    f = np.array(f, float); f -= n * (f @ n); f /= np.linalg.norm(f)
    ez = -f
    ex = np.cross(n, ez)
    return np.column_stack([ex, n, ez])


def bees(t=0.0):
    """Where every little bee sits at time t (in game they crawl slowly; t shifts them round the clump)."""
    out = []
    rng = np.random.default_rng(7)
    for li, (r, y0, h) in enumerate(LAYERS[:4]):
        n = [5, 8, 9, 6][li]
        for k in range(n):
            th = 2 * math.pi * (k + 0.5 * (li % 2)) / n + rng.uniform(-0.2, 0.2) + t * (0.35 if li % 2 else -0.3)
            yy = y0 + h * rng.uniform(0.3, 0.8)
            nrm = np.array([math.cos(th), 0.25 if li == 0 else (-0.35 if li == 3 else 0.0), math.sin(th)])
            tan = np.array([-math.sin(th), 0, math.cos(th)])
            phi = rng.uniform(-1.1, 1.1)
            head = math.cos(phi) * np.array([0, 1, 0]) + math.sin(phi) * tan
            C = np.array([math.cos(th) * (r + 0.4), yy, math.sin(th) * (r + 0.4)]) + nrm / np.linalg.norm(nrm) * 1.0
            out.append((C, clinging(nrm, head)))
    for k in range(3):  # a few hanging from the tip, heads up
        th = 2 * math.pi * k / 3 + t * 0.2
        C = np.array([math.cos(th) * 1.6, -0.8, math.sin(th) * 1.6])
        out.append((C, clinging([math.cos(th), -0.8, math.sin(th)], [0, 1, 0])))
    for k in range(3):  # circling
        th = 2 * math.pi * k / 3 + 0.6 + t * 1.4
        C = np.array([math.cos(th) * 10, 6 + 3 * math.sin(th * 2 + k), math.sin(th) * 10])
        f = np.array([-math.sin(th), 0, math.cos(th)])
        out.append((C, clinging([0, 1, 0], f)))
    return out


def build(tex, t=0.0):
    pal = palette(tex)
    atlas = Image.new("RGBA", (128, 128))
    atlas.paste(Image.open(tex).convert("RGBA"), (0, 0))
    atlas.paste(leaves_box(), (0, 64))
    cubes, v = [], 0
    for r, y0, h in LAYERS:
        w = 2 * r
        atlas.paste(core_box(64, v, w, h, w, pal), (64, v))
        cubes.append({"origin": [-r, y0, -r], "size": [w, h, w], "uv": uvs(64, v, w, h, w)})
        v += int(math.ceil(w + h)) + 1
    bones = [{"name": "core", "pivot": [0, 0, 0], "cubes": cubes},
             {"name": "leaves", "pivot": [0, 0, 0], "cubes": [
                 {"origin": [-8, 16, -8], "size": [16, 16, 16], "uv": uvs(0, 64, 16, 16, 16)}]}]
    bee = json.load(open(m.bee_geo()))["minecraft:geometry"][0]["bones"][0]["cubes"]
    piv = np.array([0, 5.5, 0])
    pose = {}
    for i, (C, R) in enumerate(bees(t)):
        name = f"bee{i}"
        bones.append({"name": name, "pivot": piv.tolist(), "cubes": bee})
        pos_java = C - piv
        pose[name] = {"rotation": euler(R), "position": (pos_java * [-1, 1, 1]).tolist(), "scale": [SCALE] * 3}
    g = Path("/tmp/swarmwork/swarm.geo.json")
    json.dump({"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry.swarm", "texture_width": 128, "texture_height": 128},
        "bones": bones}]}, open(g, "w"))
    tp = Path(f"/tmp/swarmwork/{tex.parent.name}.png")
    atlas.save(tp)
    return g, tp, pose


def render(tex, t=0.0, yaw=28, pitch=-14, size=(300, 360), scale=11, leaves=True):
    g, tp, pose = build(tex, t)
    return m.geo_render.render(g, tp, size=size, yaw=yaw, pitch=pitch, scale=scale, center=(0, 12),
                               hide=() if leaves else ("leaves",), pose=pose)


def sheet(tag="v4"):
    sp = ["meadow", "gale", "thunder"]
    W, H = 300, 360
    sh = Image.new("RGBA", (W * 3, H + 40), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, s in enumerate(sp):
        d.text((i * W + 10, 8), f"{s.title()} Bee swarm", fill=(255, 255, 255, 255))
        sh.alpha_composite(render(BEES / s / "bee.png", yaw=28 + 40 * i), (i * W, 30))
    p = b1.PREVIEW / f"batch3_swarm_{tag}.png"
    sh.save(p)
    return p


def gif(tag="v4"):
    frames = []
    for k in range(16):
        im = render(BEES / "meadow" / "bee.png", t=k / 16 * 0.9, size=(300, 360))
        bg = Image.new("RGBA", im.size, (139, 139, 139, 255)); bg.alpha_composite(im)
        frames.append(bg.convert("RGB").convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_swarm_crawl_{tag}.gif"
    frames[0].save(p, save_all=True, append_images=frames[1:], duration=120, loop=0)
    return p


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v4")
    print(sheet(tag))
