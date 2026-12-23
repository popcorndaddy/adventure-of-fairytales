"""The wild swarm (batch 3, owner approved the deeper form, 22 Dec): a cluster of bees hanging under a tree's leaves.

Owner, 22 Dec, on a flat drawn clump: "they look like ant nests stuck to a tree"; then, on a clump covered in bees:
"ENTIRELY over crowded", the bees "stationary and just gliding along", and the clump "should be dumbed down to more
basic bee hive textures". So a block entity renderer draws a plain wax-comb clump hanging from the leaves, and a few
real Productive Bees bee models (a third of their size, in the species' own texture) on it. Each bee moves on its own:
it turns, walks a short way with a little bob, stops, sometimes flicks its wings; one now and then takes off, darts
about and lands again. Studied from vanilla's bee movement and from videos of honey bees on comb.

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

# the clump: plain wax comb, hand drawn as soft cells (H light wax, M wax, S cell shade, D deep shade)
TILE = ["MMSMMMSM",
        "MHMSMHMS",
        "MMMSMMMS",
        "SSMMSSMM",
        "MSMMMSMM",
        "HMSMHMSM",
        "MMSMMMSM",
        "SMMSSMMS"]
WAX = {"H": (240, 196, 104), "M": (222, 168, 76), "S": (188, 132, 54), "D": (150, 100, 40)}

# the clump's layers from the top (where it hangs from the leaves) down to its tip; (half width, y bottom, height)
LAYERS = [(3, 13, 3), (5, 9, 4), (5.5, 5, 4), (4.5, 2, 3), (2.5, 0, 2)]
# its profile for the bees to walk on: (y, radius)
PROFILE = [(16, 3), (14, 3.4), (12, 5), (8, 5.5), (5, 5.3), (3.5, 4.5), (1.5, 2.6), (0, 2)]


def comb_box(u, v, w, h, d, shade):
    """A layer's texture region filled with the comb tile; lower layers a little darker, in the clump's own shadow."""
    W, H = 2 * (w + d), d + h
    im = Image.new("RGBA", (int(math.ceil(W)), int(math.ceil(H))))
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            c = WAX[TILE[(y + v) % 8][(x + u) % 8]]
            px[x, y] = tuple(int(k * shade) for k in c) + (255,)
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


T = 48  # frames in one loop of the preview (70 ms each)


def ease(x):
    x = max(0.0, min(1.0, x))
    return x * x * (3 - 2 * x)


def radius(y):
    for (y1, r1), (y0, r0) in zip(PROFILE, PROFILE[1:]):
        if y0 <= y <= y1:
            return r0 + (r1 - r0) * (y - y0) / (y1 - y0)
    return PROFILE[-1][1]


def on_clump(th, y, lift=0.0):
    """Centre and outward normal for a bee standing on the clump at angle th, height y."""
    r = radius(y)
    slope = (radius(y + 0.5) - radius(y - 0.5))
    n = np.array([math.cos(th), -slope, math.sin(th)]); n /= np.linalg.norm(n)
    C = np.array([math.cos(th) * r, y, math.sin(th) * r]) + n * (0.9 + lift)
    return C, n


def heading(th, y, a):
    """Head direction on the surface: a=0 straight up the clump, positive round it."""
    t = np.array([-math.sin(th), 0, math.cos(th)])
    return math.cos(a) * np.array([0, 1, 0]) + math.sin(a) * t


# the crawlers: a start point and three legs (turn, walk, pause in frames; walk distance round and up)
CRAWLERS = [
    ((0.3, 11.5), [(3, 7, 6, 0.35, 0.8), (3, 6, 9, -0.1, -1.4), (2, 7, 5, -0.25, 0.6)], 0),
    ((2.1, 7.0), [(3, 8, 5, -0.4, 0.5), (2, 6, 10, 0.2, 1.2), (3, 7, 4, 0.2, -1.7)], 11),
    ((3.9, 9.5), [(2, 6, 12, 0.3, -1.0), (3, 8, 3, 0.15, 1.5), (3, 6, 5, -0.45, -0.5)], 23),
    ((5.0, 4.5), [(3, 7, 7, 0.4, 0.4), (3, 7, 5, -0.2, 0.9), (2, 6, 8, -0.2, -1.3)], 35),
    ((1.2, 3.0), [(3, 6, 11, -0.3, -0.6), (2, 7, 4, 0.5, 0.2), (3, 7, 5, -0.2, 0.4)], 6),
]
FLICK = {0: 30, 1: 4, 2: 40, 3: 18, 4: 26}  # the frame each crawler flicks its wings while paused


def crawler(spec, f):
    """Turn first (anticipation), walk with an eased start and stop and a little bob, then pause."""
    (th0, y0), legs, phase = spec
    f = (f + phase) % T
    pts = [(th0, y0)]
    for _, _, _, dth, dy in legs:
        pts.append((pts[-1][0] + dth, pts[-1][1] + dy))
    dirs = [math.atan2(dth * radius(pts[i][1]), dy) for i, (_, _, _, dth, dy) in enumerate(legs)]
    t = 0
    for i, (tn, wk, ps, dth, dy) in enumerate(legs):
        a_prev = dirs[i - 1]
        if f < t + tn:  # turning on the spot
            k = ease((f - t) / tn)
            a = a_prev + (math.atan2(math.sin(dirs[i] - a_prev), math.cos(dirs[i] - a_prev))) * k
            return pts[i], a, 0.0
        t += tn
        if f < t + wk:  # walking
            k = ease((f - t) / wk)
            th = pts[i][0] + dth * k
            y = pts[i][1] + dy * k
            return (th, y), dirs[i], 0.12 * abs(math.sin((f - t) / wk * math.pi * 3))
        t += wk
        if f < t + ps:
            return pts[i + 1], dirs[i], 0.0
        t += ps
    return pts[-1], dirs[-1], 0.0


def flyer(f):
    """One bee takes off, darts about and lands where it started: crouch, lift, hover-dart-hover, ease in to land."""
    home_th, home_y = 4.6, 12.0
    C0, n0 = on_clump(home_th, home_y)
    head_home = heading(home_th, home_y, 0.3)
    stops = [C0 + n0 * 4 + [0, 1.5, 0], np.array([7.5, 9, -6]), np.array([-2, 4, -9.5]), np.array([-8, 8, 2])]
    if f < 8:  # sitting
        return C0, clinging(n0, head_home), "rest"
    if f < 10:  # crouch before the jump
        return C0 - n0 * 0.25, clinging(n0, head_home), "buzz"
    # a path through the stops and back: each hop is a quick dart (3 frames) then a hover (3 more)
    path = stops + [C0 + n0 * 3]
    seg = (f - 10) // 6
    if f < 10 + 6 * len(path):
        k = (f - 10) % 6
        a = C0 if seg == 0 else path[seg - 1]
        b = path[seg]
        p = a + (b - a) * ease(k / 3)
        bob = np.array([0, 0.25 * math.sin(f * 1.3), 0])
        v = b - a
        fwd = np.array([v[0], 0, v[2]])
        fwd = fwd / (np.linalg.norm(fwd) + 1e-6) if np.linalg.norm(fwd) > 0.1 else np.array([0, 0, 1.0])
        return p + bob, clinging([0, 1, 0], fwd), "buzz"
    # land: from just off the clump, ease in and fold the wings
    k = ease((f - 10 - 6 * len(path)) / max(1, T - 10 - 6 * len(path) - 1))
    p = (C0 + n0 * 3) * (1 - k) + C0 * k
    R = clinging(n0, head_home) if k > 0.5 else clinging([0, 1, 0], -n0 * [1, 0, 1] + [0, 0.01, 0])
    return p, R, "buzz" if k < 0.9 else "rest"


def bees(f=0):
    """Every bee's centre, orientation and wing state at frame f."""
    out = []
    for i, spec in enumerate(CRAWLERS):
        (th, y), a, bob = crawler(spec, f)
        C, n = on_clump(th, y, bob)
        wings = "flick" if (f + spec[2]) % T in (FLICK[i], FLICK[i] + 1) else "rest"
        out.append((C, clinging(n, heading(th, y, a)), wings))
    out.append(flyer(f % T))
    return out


def build(tex, f=0):
    atlas = Image.new("RGBA", (128, 128))
    atlas.paste(Image.open(tex).convert("RGBA"), (0, 0))
    atlas.paste(leaves_box(), (0, 64))
    cubes, v = [], 0
    for li, (r, y0, h) in enumerate(LAYERS):
        w = 2 * r
        atlas.paste(comb_box(64, v, w, h, w, (1.0, 0.97, 0.92, 0.86, 0.8)[li]), (64, v))
        cubes.append({"origin": [-r, y0, -r], "size": [w, h, w], "uv": uvs(64, v, w, h, w)})
        v += int(math.ceil(w + h)) + 1
    bones = [{"name": "clump", "pivot": [0, 0, 0], "cubes": cubes},
             {"name": "leaves", "pivot": [0, 0, 0], "cubes": [
                 {"origin": [-8, 16, -8], "size": [16, 16, 16], "uv": uvs(0, 64, 16, 16, 16)}]}]
    bee = json.load(open(m.bee_geo()))["minecraft:geometry"][0]["bones"][0]["cubes"]
    body, wl, wr = bee[:-2], bee[-2], bee[-1]
    piv = np.array([0, 5.5, 0])
    pose = {}
    for i, (C, R, wings) in enumerate(bees(f)):
        name = f"bee{i}"
        bones += [{"name": name, "pivot": piv.tolist(), "cubes": body},
                  {"name": name + "_wl", "parent": name, "pivot": [1.5, 9, 0], "cubes": [wl]},
                  {"name": name + "_wr", "parent": name, "pivot": [-1.5, 9, 0], "cubes": [wr]}]
        pose[name] = {"rotation": euler(R), "position": ((C - piv) * [-1, 1, 1]).tolist(), "scale": [SCALE] * 3}
        up = {"rest": 8, "flick": 35, "buzz": 45 if (f + i) % 2 else -10}[wings]
        pose[name + "_wl"] = {"rotation": [0, 0, -up]}
        pose[name + "_wr"] = {"rotation": [0, 0, up]}
    g = Path("/tmp/swarmwork/swarm.geo.json")
    json.dump({"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry.swarm", "texture_width": 128, "texture_height": 128},
        "bones": bones}]}, open(g, "w"))
    tp = Path(f"/tmp/swarmwork/{tex.parent.name}.png")
    atlas.save(tp)
    return g, tp, pose


def render(tex, f=0, yaw=28, pitch=-14, size=(300, 360), scale=11, leaves=True):
    g, tp, pose = build(tex, f)
    return m.geo_render.render(g, tp, size=size, yaw=yaw, pitch=pitch, scale=scale, center=(0, 12),
                               hide=() if leaves else ("leaves",), pose=pose)


def sheet(tag="v4"):
    sp = ["meadow", "gale", "thunder"]
    W, H = 300, 360
    sh = Image.new("RGBA", (W * 3, H + 40), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, s in enumerate(sp):
        d.text((i * W + 10, 8), f"{s.title()} Bee swarm", fill=(255, 255, 255, 255))
        sh.alpha_composite(render(BEES / s / "bee.png", f=[0, 20, 30][i], yaw=28 + 40 * i), (i * W, 30))
    p = b1.PREVIEW / f"batch3_swarm_{tag}.png"
    sh.save(p)
    return p


def gif(tag="v4"):
    frames = []
    for k in range(T):
        im = render(BEES / "meadow" / "bee.png", f=k, size=(300, 360))
        bg = Image.new("RGBA", im.size, (139, 139, 139, 255)); bg.alpha_composite(im)
        frames.append(bg.convert("RGB").convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_swarm_crawl_{tag}.gif"
    frames[0].save(p, save_all=True, append_images=frames[1:], duration=70, loop=0)
    return p


# ---------------------------------------------------------------- in game: the clump as a block model
MOD = HERE.parents[1] / "mysticalbees-mod/res/assets/mysticalbees"


def write_game():
    """The clump's five layers as a Java block model with one 64 by 64 texture, each face cut from the comb tile and
    shaded like the preview (lower layers darker, in the clump's own shadow). The bees are drawn by SwarmRenderer."""
    img = Image.new("RGBA", (64, 64))
    cur = [0, 0, 0]
    def place(w, h, u0, v0, shade):
        w, h = int(math.ceil(w)), int(math.ceil(h))
        if cur[0] + w > 64: cur[0], cur[1], cur[2] = 0, cur[1] + cur[2], 0
        x, y = cur[0], cur[1]
        assert y + h <= 64
        for yy in range(h):
            for xx in range(w):
                c = WAX[TILE[(yy + v0) % 8][(xx + u0) % 8]]
                img.putpixel((x + xx, y + yy), tuple(int(k * shade) for k in c) + (255,))
        cur[0] += w; cur[2] = max(cur[2], h)
        return [x / 4, y / 4, (x + w) / 4, (y + h) / 4]
    els = []
    for li, (r, y0, h) in enumerate(LAYERS):
        shade = (1.0, 0.97, 0.92, 0.86, 0.8)[li]
        w = 2 * r
        faces = {}
        for k, face in enumerate(("north", "south", "east", "west")):
            faces[face] = {"uv": place(w, h, k * 3 + li, li * 2, shade), "texture": "#comb"}
        for face in ("up", "down"):
            faces[face] = {"uv": place(w, w, li, li * 3, shade * (0.85 if face == "down" else 1)), "texture": "#comb"}
        els.append({"from": [8 - r, y0, 8 - r], "to": [8 + r, y0 + h, 8 + r], "faces": faces})
    img.save(MOD / "textures/block/swarm.png")
    with open(MOD / "models/block/swarm.json", "w") as f:
        json.dump({"ambientocclusion": False, "textures": {"comb": "mysticalbees:block/swarm", "particle": "mysticalbees:block/swarm"},
                   "elements": els}, f, indent=1)
    with open(MOD / "blockstates/swarm.json", "w") as f:
        json.dump({"variants": {"": {"model": "mysticalbees:block/swarm"}}}, f, indent=1)


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v4")
    if "--write" in sys.argv:
        write_game()
        print("wrote the swarm's block model and texture")
    else:
        print(sheet(tag))
