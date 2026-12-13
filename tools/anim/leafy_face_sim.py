"""Preview of Leafy's living face: a Python copy of LeafyTravelerRenderer.Model's face logic (face changes through a
blink, mood blinks, gaze, wince), played over a scripted few seconds and rendered front-on as a GIF.
    python3 tools/anim/leafy_face_sim.py  ->  /tmp/leafy_face_life.gif
Random choices use a fixed seed, so the preview is repeatable; in game they differ every time. His usual face's own
blinks come from his idle animation in game; here they use the calm blink timing."""
import json, random, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parent)); sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "creature_book"))
import anim, geo_render
from PIL import Image, ImageDraw

R = random.Random(7)
MOODS = ["sad", "nervous", "curious", "sleepy"]
ALL = [m + s for m in MOODS for s in ("_face", "_eyes", "_pupils")]
CLOSE = {"nervous": 1.5, "curious": 2, "sad": 4, "sleepy": 7, "": 2.5}
OPEN = {"nervous": 2, "curious": 3, "sad": 5, "sleepy": 0.01, "": 3.5}
OVER = {"nervous": 0.14, "curious": 0.1, "": 0.05}
ROOM = {"": (-0.5, 0, -0.39, 0), "sad": (-0.39, 0.39, -0.06, 0.2), "nervous": (-0.6, 0.6, -0.51, 0.72), "curious": (-0.49, 0.15, -0.31, 0.15)}

def open_curve(u, o):
    if o <= 0: return 1 - (1 - u) ** 3
    if u < 0.65: v = u / 0.65; return (1 + o) * (1 - (1 - v) ** 2)
    v = (u - 0.65) / 0.35; return 1 + o * (1 - v * v * (3 - 2 * v))

def lid(t, n):
    if t < 0 or t >= n: return 1
    a, b = n * .4, n * .6
    if t < a: x = t / a; return 1 - .92 * x * x
    if t < b: return .08
    x = (t - b) / (n - b); return .08 + .92 * (1 - (1 - x) ** 2)

class Face:
    shown = target = ""; change = -1
    gx = gy = fx = fy = tx = ty = 0; gat = -100; glen = 2; nglance = 0
    bat = -100; blen = 4; nblink = 20; dbl = False

def step(f, now, target, hurt_at, near):
    if target != f.target:
        shut = f.change >= 0 and now - f.change >= (0.01 if f.shown == "sleepy" else CLOSE[f.target])
        f.target = target
        c = 0.01 if f.shown == "sleepy" else CLOSE[target]
        f.change = now - c if shut else now
    eyes = 1.0
    if f.change >= 0:
        t = now - f.change; c = 0.01 if f.shown == "sleepy" else CLOSE[f.target]; o = OPEN[f.target]
        if t < c: eyes = 1 - .92 * (t / c) ** 2
        else:
            f.shown = f.target; u = (t - c) / o
            if u >= 1: f.change = -1
            else: eyes = .08 + .92 * open_curve(u, OVER.get(f.target, 0))
    h = 10 - (now - hurt_at) if hurt_at is not None else 0
    w = 1 if h <= 0 or h > 10 else (1 - .88 * (10 - h) / 2 if h > 8 else .12 if h > 4 else .12 + .88 * ((4 - h) / 4) ** 2)
    eyes *= w
    face = f.shown
    if w < .9: f.tx = f.ty = 0
    elif now >= f.nglance:
        if face == "nervous": x, y, wait, ln = R.uniform(-1, 1), R.uniform(-.6, .6), R.uniform(6, 18), 1
        elif face == "sad": x, y, wait, ln = R.uniform(-.5, .5), R.uniform(-1, -.6), R.uniform(40, 90), 3.5
        elif face == "curious": x, y, wait, ln = (.9 if R.random() < .5 else -.9), .3, R.uniform(50, 100), 2
        elif face == "sleepy": x, y, wait, ln = 0, 0, 40, 3
        else:
            contact = R.random() < (.7 if near else .35)
            x, y = (0, 0) if contact else (R.uniform(-1, 1), R.uniform(-.5, .5))
            wait, ln = (R.uniform(40, 90) if contact and near else R.uniform(25, 70)), 1.8
        f.fx, f.fy, f.tx, f.ty, f.gat, f.glen, f.nglance = f.gx, f.gy, x, y, now, ln, now + wait
    u = min(1, (now - f.gat) / f.glen); q = 1 - (1 - u) ** 2
    f.gx = f.fx + (f.tx - f.fx) * q; f.gy = f.fy + (f.ty - f.fy) * q
    if face != "sleepy" and f.change < 0:
        if now >= f.nblink:
            f.bat = now
            if face == "nervous": f.blen, f.dbl, f.nblink = 2.5, R.random() < .4, now + R.uniform(24, 44)
            elif face == "sad": f.blen, f.dbl, f.nblink = 8, False, now + R.uniform(70, 130)
            elif face == "curious": f.blen, f.dbl, f.nblink = 4, False, now + R.uniform(100, 170)
            else: f.blen, f.dbl, f.nblink = 4, R.random() < .15, now + R.uniform(60, 110)
        t = now - f.bat; v = lid(t, f.blen)
        if f.dbl: v = min(v, lid(t - f.blen - 1.5, f.blen))
        eyes *= v
    room = ROOM.get(face, ROOM["curious"])
    px = -f.gx * room[0] if f.gx < 0 else f.gx * room[1]; py = -f.gy * room[2] if f.gy < 0 else f.gy * room[3]
    pre = face + "_" if face else "friendly_"
    pose = {pre + "eyes": {"scale": [1, eyes, 1]}, pre + "pupils": {"position": [px, py, 0]}}
    hide = [b for b in ALL if not (face and b.startswith(face + "_"))] + ["scared_face", "pack_peek"]
    if face: hide += ["friendly_face", "friendly_eyes", "friendly_pupils"]
    return pose, hide

# the script: (from tick, mood, caption)
SCRIPT = [(0, "", "calm, you're close: eye contact"), (45, "nervous", "a zombie nearby: nervous"), (100, "", "it's gone: calm again"),
          (130, "sad", "left alone too long: sad"), (205, "curious", "spots flowers: curious"), (255, "", "back to calm"),
          (285, "sleepy", "tired: sits to rest"), (330, "", "wakes up")]
HURT = 268
END = 360

def main(out="/tmp/leafy_face_life.gif"):
    geo = anim.RES / "geo/leafy_traveler.geo.json"; tex = anim.RES / "textures/entity/leafy_traveler.png"
    f = Face(); frames = []; raw = []
    for tick in range(END):
        mood, cap = [(m, c) for t, m, c in SCRIPT if t <= tick][-1]
        hurt = HURT if HURT <= tick < HURT + 12 else None
        if hurt is not None: cap = "hit by a stray arrow: winces"
        pose, hide = step(f, float(tick), mood, hurt, near=True)
        im = geo_render.render(geo, tex, size=(240, 150), yaw=0, pitch=0, scale=30, center=(0, 16.2), hide=hide, pose=pose)
        bg = Image.new("RGBA", (240, 168), (236, 232, 222, 255)); bg.alpha_composite(im, (0, 0))
        ImageDraw.Draw(bg).text((6, 152), cap, fill=(40, 30, 20, 255))
        frames.append(bg.convert("P", palette=Image.ADAPTIVE)); raw.append(bg.convert("RGB"))
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=50, loop=0)
    # contact sheet of chosen ticks for review
    ticks = [20, 45, 46, 47, 48, 50, 60, 70, 130, 132, 134, 136, 138, 140, 150, 205, 207, 210, 268, 270, 274, 278, 290, 300]
    sheet = Image.new("RGB", (240 * 6, 168 * 4), "white")
    for i, t in enumerate(ticks):
        im = raw[t].copy(); ImageDraw.Draw(im).text((200, 4), f"t{t}", fill=(255, 255, 255))
        sheet.paste(im, ((i % 6) * 240, (i // 6) * 168))
    sheet.save("/tmp/lf_sheet.png")
    return out

if __name__ == "__main__":
    print(main())
