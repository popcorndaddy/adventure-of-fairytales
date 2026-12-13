"""Animation review and authoring tools (docs/animation-directive.md).

Review: evaluate any GeckoLib/Bedrock animation at any time t exactly as GeckoLib 4 does (linear, catmullrom, step,
GeckoLib easings, pre/post keys), then
  sheet()   contact sheet of the model posed every N ticks,
  curves()  every animated bone channel plotted over time,
  pops()    jumps between neighbouring ticks (snaps) and loop seams that don't meet,
  gif()     the animation at 20 fps.
Author: Pose keys with easing, baked to one key per tick (the house style of the Leafy files), so the motion is exactly
what was planned and plays the same on every machine.

    python3 tools/anim/anim.py review leafy_traveler animation.leafy_traveler.friendly_idle out_dir
"""
from __future__ import annotations

import json
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
RES = ROOT / "buddies-mod/res/assets/aof_buddies"
sys.path.insert(0, str(ROOT / "tools/creature_book"))
import geo_render  # noqa: E402

TICK = 0.05


# ====================================================================== easing (GeckoLib 4 EasingType names)
def _bounce_out(x):
    n, d = 7.5625, 2.75
    if x < 1 / d: return n * x * x
    if x < 2 / d: x -= 1.5 / d; return n * x * x + 0.75
    if x < 2.5 / d: x -= 2.25 / d; return n * x * x + 0.9375
    x -= 2.625 / d; return n * x * x + 0.984375


EASE = {
    "linear": lambda x: x, "step": lambda x: 0.0 if x < 1 else 1.0,
    "easeInSine": lambda x: 1 - math.cos(x * math.pi / 2), "easeOutSine": lambda x: math.sin(x * math.pi / 2),
    "easeInOutSine": lambda x: -(math.cos(math.pi * x) - 1) / 2,
    "easeInQuad": lambda x: x * x, "easeOutQuad": lambda x: 1 - (1 - x) ** 2,
    "easeInOutQuad": lambda x: 2 * x * x if x < 0.5 else 1 - (-2 * x + 2) ** 2 / 2,
    "easeInCubic": lambda x: x ** 3, "easeOutCubic": lambda x: 1 - (1 - x) ** 3,
    "easeInOutCubic": lambda x: 4 * x ** 3 if x < 0.5 else 1 - (-2 * x + 2) ** 3 / 2,
    "easeInQuart": lambda x: x ** 4, "easeOutQuart": lambda x: 1 - (1 - x) ** 4,
    "easeInOutQuart": lambda x: 8 * x ** 4 if x < 0.5 else 1 - (-2 * x + 2) ** 4 / 2,
    "easeInBack": lambda x: 2.70158 * x ** 3 - 1.70158 * x * x,
    "easeOutBack": lambda x: 1 + 2.70158 * (x - 1) ** 3 + 1.70158 * (x - 1) ** 2,
    "easeInOutBack": lambda x: ((2 * x) ** 2 * ((2.5949095 + 1) * 2 * x - 2.5949095)) / 2 if x < 0.5
        else ((2 * x - 2) ** 2 * ((2.5949095 + 1) * (x * 2 - 2) + 2.5949095) + 2) / 2,
    "easeOutElastic": lambda x: 0 if x == 0 else 1 if x == 1 else 2 ** (-10 * x) * math.sin((x * 10 - 0.75) * (2 * math.pi / 3)) + 1,
    "easeOutBounce": _bounce_out, "easeInBounce": lambda x: 1 - _bounce_out(1 - x),
}


# ====================================================================== evaluation
def _vec(v):
    if isinstance(v, (int, float)): return [float(v)] * 3
    if isinstance(v, str): return [float(v)] * 3
    return [float(x) if not isinstance(x, str) else 0.0 for x in v]


def _keys(ch):
    """[(time, pre, post, lerp, easing)] sorted, for one channel."""
    if not isinstance(ch, dict) or "vector" in ch:
        v = _vec(ch["vector"] if isinstance(ch, dict) else ch)
        return [(0.0, v, v, "linear", "linear")]
    out = []
    for t, k in ch.items():
        if isinstance(k, dict):
            post = _vec(k.get("post", k.get("vector", k.get("pre"))))
            pre = _vec(k.get("pre", k.get("vector", post)))
            out.append((float(t), pre, post, k.get("lerp_mode", "linear"), k.get("easing", "linear")))
        else:
            v = _vec(k); out.append((float(t), v, v, "linear", "linear"))
    return sorted(out, key=lambda k: k[0])


def value(ch, t):
    ks = _keys(ch)
    if t <= ks[0][0]: return list(ks[0][1])
    if t >= ks[-1][0]: return list(ks[-1][2])
    for i in range(len(ks) - 1):
        a, b = ks[i], ks[i + 1]
        if a[0] <= t <= b[0]:
            span = b[0] - a[0]
            x = 0 if span <= 0 else (t - a[0]) / span
            if b[3] == "step": return list(a[2])
            x = EASE.get(b[4], EASE["linear"])(x)
            if b[3] == "catmullrom" or a[3] == "catmullrom":
                p0 = ks[i - 1][2] if i > 0 else a[2]
                p3 = ks[i + 2][1] if i + 2 < len(ks) else b[1]
                return [0.5 * ((2 * a[2][j]) + (-p0[j] + b[1][j]) * x + (2 * p0[j] - 5 * a[2][j] + 4 * b[1][j] - p3[j]) * x * x
                               + (-p0[j] + 3 * a[2][j] - 3 * b[1][j] + p3[j]) * x ** 3) for j in range(3)]
            return [a[2][j] + (b[1][j] - a[2][j]) * x for j in range(3)]
    return list(ks[-1][2])


def load(creature):
    return json.load(open(RES / f"animations/{creature}.animation.json"))["animations"]


def length(anim):
    if "animation_length" in anim: return float(anim["animation_length"])
    return max((max(float(t) for t in ch) for b in anim["bones"].values() for ch in b.values() if isinstance(ch, dict) and "vector" not in ch), default=0.0)


def pose(anim, t):
    out = {}
    for bone, chans in anim["bones"].items():
        p = {}
        for c in ("rotation", "position", "scale"):
            if c in chans: p[c] = value(chans[c], t)
        out[bone] = p
    return out


# ====================================================================== review
# Face sets that the creature's model code switches at run time; the preview hides all but the one asked for.
MOOD_FACES = {"leafy_traveler": ["sad", "nervous", "curious", "sleepy"]}


CHARM_BONES = {"leafy_traveler": ["charm_cord_l", "charm_cord_r", "charm", "charm_swing"]}


def face_hide(creature, face="", charm=False):
    """Bones to hide so the model shows exactly one face ("" = his usual face), as his model code does in game, and
    his Sorting Charm only when he wears it."""
    out = [] if charm else list(CHARM_BONES.get(creature, []))
    for m in MOOD_FACES.get(creature, []):
        if m != face: out += [m + "_face", m + "_eyes", m + "_pupils"]
    if face: out += ["friendly_face", "friendly_eyes", "friendly_pupils"]
    return out


def frame(creature, anim, t, size=(240, 240), yaw=28, pitch=-12, scale=None, center=None, texture=None, face="", charm=None):
    geo = RES / f"geo/{creature}.geo.json"
    tex = RES / f"textures/entity/{texture or creature}.png"
    return geo_render.render(geo, tex, size=size, yaw=yaw, pitch=pitch, scale=scale, center=center, pose=pose(anim, t),
                             hide=face_hide(creature, face, charm if charm is not None else _wears_charm(anim)))


def _wears_charm(anim):
    """An animation that moves the charm is one where he has it."""
    return any(b in anim.get("bones", {}) for b in ("charm", "charm_swing"))


def sheet(creature, name, out, every_ticks=2, cols=8, yaw=28, pitch=-12, texture=None, label="", anims=None):
    anim = (anims or load(creature))[name]
    L = length(anim)
    ts = [round(i * every_ticks * TICK, 4) for i in range(int(L / (every_ticks * TICK)) + 1)]
    size = (200, 200)
    # fix scale and centre from the widest pose so frames are comparable
    probe = [frame(creature, anim, t, size=size, yaw=yaw, pitch=pitch, scale=7.0, center=(0, 12), texture=texture) for t in ts]
    rows = math.ceil(len(probe) / cols)
    W, H = cols * size[0], rows * (size[1] + 14) + 24
    img = Image.new("RGBA", (W, H), (236, 232, 222, 255))
    d = ImageDraw.Draw(img)
    d.text((6, 4), f"{label or name}  {L:.2f}s  every {every_ticks} ticks", fill=(40, 30, 20, 255))
    for i, (t, f) in enumerate(zip(ts, probe)):
        x, y = (i % cols) * size[0], 24 + (i // cols) * (size[1] + 14)
        img.alpha_composite(f, (x, y))
        d.text((x + 4, y + size[1]), f"t={t:.2f}s ({round(t / TICK)})", fill=(80, 60, 40, 255))
    img.save(out)
    return out


def curves(creature, name, out, anims=None):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    anim = (anims or load(creature))[name]
    L = length(anim)
    ts = np.arange(0, L + 1e-9, TICK / 2)
    chans = [(b, c) for b, ch in anim["bones"].items() for c in ch]
    n = len(chans)
    fig, axes = plt.subplots(math.ceil(n / 3), 3, figsize=(15, 2.2 * math.ceil(n / 3)), squeeze=False)
    for ax, (b, c) in zip(axes.flat, chans):
        v = np.array([value(anim["bones"][b][c], t) for t in ts])
        for j, lab in enumerate("xyz"):
            ax.plot(ts, v[:, j], label=lab, lw=1.2)
        ax.set_title(f"{b}.{c}", fontsize=8); ax.tick_params(labelsize=6)
    for ax in list(axes.flat)[n:]: ax.axis("off")
    axes.flat[0].legend(fontsize=6)
    fig.suptitle(name, fontsize=9); fig.tight_layout()
    fig.savefig(out, dpi=80); plt.close(fig)
    return out


def pops(creature, name, rot_per_tick=18.0, pos_per_tick=1.2, loop=None, anims=None):
    """Snaps: a channel moving more in one tick than the limits; loop seams: end != start for a looping animation."""
    anim = (anims or load(creature))[name]
    L = length(anim)
    loop = anim.get("loop") is True if loop is None else loop
    found = []
    for b, ch in anim["bones"].items():
        for c, data in ch.items():
            lim = rot_per_tick if c == "rotation" else pos_per_tick if c == "position" else 0.25
            prev = value(data, 0)
            t = TICK
            while t <= L + 1e-9:
                v = value(data, t)
                jump = max(abs(v[j] - prev[j]) for j in range(3))
                if jump > lim: found.append(f"snap   {b}.{c} at {t:.2f}s: {jump:.1f} in one tick (limit {lim})")
                prev, t = v, t + TICK
            if loop:
                a, z = value(data, 0), value(data, L)
                seam = max(abs(a[j] - z[j]) for j in range(3))
                if seam > lim * 0.5: found.append(f"seam   {b}.{c}: end differs from start by {seam:.1f}")
    return found


def gif(creature, name, out, yaw=28, pitch=-12, texture=None, size=(240, 240), scale=7.0, center=(0, 12), anims=None, face=""):
    anim = (anims or load(creature))[name]
    L = length(anim)
    frames = []
    t = 0.0
    while t <= L + 1e-9:
        f = frame(creature, anim, t, size=size, yaw=yaw, pitch=pitch, scale=scale, center=center, texture=texture, face=face)
        bg = Image.new("RGBA", size, (236, 232, 222, 255)); bg.alpha_composite(f)
        frames.append(bg.convert("P", palette=Image.ADAPTIVE)); t += TICK
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=50, loop=0, disposal=2)
    return out


# ====================================================================== authoring
class Track:
    """Key poses for one bone channel: [(time, [x,y,z], easing_into_this_key)]. Baked with the easing between keys."""
    def __init__(self, *keys):
        self.keys = sorted(keys, key=lambda k: k[0])

    def at(self, t):
        ks = self.keys
        if t <= ks[0][0]: return list(ks[0][1])
        for i in range(len(ks) - 1):
            a, b = ks[i], ks[i + 1]
            if a[0] <= t <= b[0]:
                x = (t - a[0]) / (b[0] - a[0]) if b[0] > a[0] else 1
                e = EASE[b[2] if len(b) > 2 else "easeInOutSine"](x)
                return [a[1][j] + (b[1][j] - a[1][j]) * e for j in range(3)]
        return list(ks[-1][1])


def bake(length_s, bones, loop=True):
    """bones: {bone: {"rotation": Track, "position": Track}} -> GeckoLib animation dict, one key per tick."""
    out = {"loop": loop if loop in (True, False) else loop, "animation_length": round(length_s, 4), "bones": {}}
    n = int(round(length_s / TICK))
    for bone, chans in bones.items():
        ob = {}
        for c, tr in chans.items():
            ob[c] = {f"{round(i * TICK, 4)}": [round(v, 4) for v in tr.at(i * TICK)] for i in range(n + 1)}
        out["bones"][bone] = ob
    return out


if __name__ == "__main__":
    if len(sys.argv) >= 4 and sys.argv[1] == "review":
        creature, name, d = sys.argv[2], sys.argv[3], Path(sys.argv[4] if len(sys.argv) > 4 else "/tmp/anim_review")
        d.mkdir(parents=True, exist_ok=True)
        short = name.split(".")[-1]
        print(sheet(creature, name, d / f"{short}_sheet.png"))
        print(curves(creature, name, d / f"{short}_curves.png"))
        print(gif(creature, name, d / f"{short}.gif"))
        p = pops(creature, name)
        print("\n".join(p) if p else "no snaps, loop seams clean")
