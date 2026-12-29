"""Adds animation.withered_sentinel.howl (3.2 s = 64 ticks, matches WS_LEN.howl in the script) to the Sentinel's
animation.json, built from his combat stance (idle_combat at t=0) plus offsets, one key per tick. No Blender.
  0.0-0.6  gathers: sinks, hunches, head drops
  0.6-1.0  rears back: chest arched, head thrown up, free (left) arm flung out, sword arm lifted
  1.0-2.4  howls: whole upper body trembles, cape flutters (script: roar + darkness at tick 16, souls 18-46)
  2.4-3.2  settles back into the combat stance
Sign guide (GeckoLib file degrees): +x pitches a bone's front down; -x rears up / raises the head / lifts an arm forward.
The left arm sits on the file +x side, so -z swings it outward; the right arm is on -x, so +z is outward.
py -3 dev/withered_sentinel/ws_howl.py"""
import os, json, math
HERE = os.path.dirname(os.path.abspath(__file__))
P = os.path.join(HERE, "..", "..", "overrides", "kubejs", "assets", "kubejs", "animations", "entity",
                 "withered_sentinel.animation.json")
S, PI = math.sin, math.pi
L, N = 3.2, 64


def ease(x):
    x = max(0.0, min(1.0, x)); return x * x * (3 - 2 * x)


def ramp(t, a, b):
    return ease((t - a) / (b - a))


def jit(t, f, seed):
    return S(t * f * 2 * PI + seed) * 0.6 + S(t * f * 3.7 * PI + seed * 2.3) * 0.4


def first(ch):
    if isinstance(ch, list): return [float(v) for v in ch]
    k = min(ch, key=float); v = ch[k]
    return [float(q) for q in (v["post"] if isinstance(v, dict) else v)]


def offsets(t):
    """{bone: (drot, dpos)} added on top of the combat stance"""
    out = 1 - ramp(t, 2.4, 3.2)                       # everything fades back to the stance
    g = ramp(t, 0.0, 0.6) * (1 - ramp(t, 0.6, 0.9))   # gather
    r = ramp(t, 0.6, 1.0) * out                       # rear back and howl
    sh = ramp(t, 0.95, 1.1) * (1 - ramp(t, 2.2, 2.5))  # tremble while howling
    o = {}
    o["pelvis"] = ((7 * g - 9 * r, 0, 0), (0, -2.2 * g + 0.8 * r, 0.8 * g - 0.6 * r))
    # legs keep the feet planted under the pelvis tilt, and bend for the gather
    o["thigh_R"] = o["thigh_L"] = ((-7 * g + 9 * r - 10 * g, 0, 0), (0, 0, 0))
    o["shin_R"] = o["shin_L"] = ((16 * g - 4 * r, 0, 0), (0, 0, 0))
    o["foot_R"] = o["foot_L"] = ((-6 * g + 4 * r, 0, 0), (0, 0, 0))
    o["spine"] = ((6 * g - 12 * r + jit(t, 7, 1) * 1.5 * sh, 0, 0), (0, 0, 0))
    o["chest"] = ((7 * g - 14 * r + jit(t, 11, 2) * 2.5 * sh, jit(t, 9, 3) * 2 * sh, jit(t, 8, 4) * 2 * sh), (0, 0, 0))
    o["neck"] = ((10 * g - 14 * r, 0, 0), (0, 0, 0))
    o["head"] = ((14 * g - 30 * r + jit(t, 17, 5) * 5 * sh, jit(t, 15, 6) * 7 * sh, jit(t, 19, 7) * 6 * sh), (0, 0, 0))
    # free left arm flung out and up, claw shaking; sword arm lifts and opens a little
    o["upperarm_L"] = ((-10 * g * 0 - 45 * r + jit(t, 10, 8) * 4 * sh, 0, 8 * g - 38 * r), (0, 0, 0))
    o["forearm_L"] = ((-6 * r, 0, -24 * r), (0, 0, 0))
    o["hand_L"] = ((jit(t, 21, 9) * 12 * sh, 0, -10 * r + jit(t, 23, 10) * 10 * sh), (0, 0, 0))
    for f in ("index1", "index2", "middle1", "middle2", "ring1", "ring2"):
        o[f + "_L"] = ((0, 0, -55 * r + jit(t, 25, 11) * 8 * sh), (0, 0, 0))   # claw spreads open
    o["upperarm_R"] = ((6 * g - 18 * r, 0, 14 * r), (0, 0, 0))
    o["forearm_R"] = ((0, 0, 10 * r + jit(t, 13, 12) * 3 * sh), (0, 0, 0))
    # cape lifts and flutters in the blast
    for s, ph in (("L", 0.0), ("M", 1.3), ("R", 2.6)):
        o["cape_%s1" % s] = ((16 * r + S(t * 2 * PI * 3.5 + ph) * 5 * sh, 0, 0), (0, 0, 0))
        o["cape_%s2" % s] = ((8 * r + S(t * 2 * PI * 3.5 + ph - 1) * 7 * sh, 0, 0), (0, 0, 0))
        o["cape_%s3" % s] = ((6 * r + S(t * 2 * PI * 3.5 + ph - 2) * 9 * sh, 0, 0), (0, 0, 0))
    o["tasset_F"] = ((-6 * g + 6 * r, 0, 0), (0, 0, 0))
    return o


data = json.load(open(P))
A = data["animations"]
base = A["animation.withered_sentinel.idle_combat"]["bones"]
bones = {}
for b, ch in base.items():
    rot0 = first(ch["rotation"]) if "rotation" in ch else [0.0, 0.0, 0.0]
    pos0 = first(ch["position"]) if "position" in ch else [0.0, 0.0, 0.0]
    e = bones[b] = {"rotation": {}, "position": {}}
    for i in range(N + 1):
        t = i / 20.0
        dr, dp = offsets(t).get(b, ((0, 0, 0), (0, 0, 0)))
        k = repr(round(t, 2))
        e["rotation"][k] = [round(rot0[j] + dr[j], 3) for j in range(3)]
        e["position"][k] = [round(pos0[j] + dp[j], 3) for j in range(3)]
    if all(v == [0, 0, 0] for v in e["position"].values()):
        del e["position"]
A["animation.withered_sentinel.howl"] = {"animation_length": L, "bones": bones}
json.dump(data, open(P, "w"), separators=(",", ":"))
print("HOWL", len(bones), "bones,", N + 1, "keys each ->", os.path.normpath(P))
