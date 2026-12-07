"""Cave Dweller animations -> GeckoLib animation.json (sampled every tick, 20 fps).
Sign guide (GeckoLib file degrees): +x pitches a bone's front down / swings a hanging limb back; -x reaches forward,
rears up, opens the jaw. Positions are px in file axes (x, y up, z back).
py -3 cd_anim.py <assets_dir>"""
import sys, os, json, math
OUT = os.path.join(os.path.abspath(sys.argv[1]), "animations", "cave_dweller.animation.json")
NAME = "cave_dweller"
S, C, PI = math.sin, math.cos, math.pi
BONES = ["body", "chest", "head", "jaw", "upperarm_L", "forearm_L", "hand_L", "upperarm_R", "forearm_R", "hand_R",
         "thigh_L", "shin_L", "foot_L", "thigh_R", "shin_R", "foot_R"]


def ease(x):
    x = max(0.0, min(1.0, x)); return x * x * (3 - 2 * x)


def ramp(t, a, b):
    """0 before a, 1 after b, smooth between"""
    return ease((t - a) / (b - a)) if b > a else float(t >= a)


def pulse(t, a, b, c, d):
    """rises a->b, holds, falls c->d"""
    return ramp(t, a, b) * (1 - ramp(t, c, d))


def twitch(t, at, hold=0.25):
    """a near-instant snap at `at`, held, then an equally sudden release"""
    return ramp(t, at, at + 0.05) * (1 - ramp(t, at + hold, at + hold + 0.05))


def jitter(t, f, seed):
    return S(t * f * 2 * PI + seed) * 0.6 + S(t * f * 3.7 * PI + seed * 2.3) * 0.4


# every animation: f(t) -> {bone: (rot, pos)}
def idle(t):
    L = 4.0; w = 2 * PI * t / L
    br = S(w)
    tw1 = twitch(t, 1.30, 0.30); tw2 = twitch(t, 2.85, 0.15)
    r = {
        "body": ((br * 1.5, 0, 0), (0, br * 0.35, 0)),
        "chest": ((-br * 2.5, 0, 0), (0, 0, 0)),
        "head": ((4 + br * 3 - tw2 * 10, S(w * 0.5) * 6 + tw2 * 8, tw1 * 28), (0, 0, 0)),
        "jaw": ((-(6 + 6 * (0.5 + 0.5 * S(w * 2 - 1))) - tw1 * 14 + jitter(t, 9, 1) * 1.5 * tw1, 0, 0), (0, 0, 0)),
    }
    for s, sg in (("L", 1), ("R", -1)):
        ph = 0 if s == "L" else PI
        r["upperarm_" + s] = ((br * 2, 0, 0), (0, 0, 0))
        r["forearm_" + s] = ((-br * 2, 0, 0), (0, 0, 0))
        r["hand_" + s] = ((S(w * 2 + ph) * 5 + twitch(t, 0.6 if s == "L" else 2.2, 0.1) * 18, 0, 0), (0, 0, 0))
        r["thigh_" + s] = ((-br * 1.5, 0, 0), (0, 0, 0))
        r["shin_" + s] = ((br * 1.5, 0, 0), (0, 0, 0))
        r["foot_" + s] = ((0, 0, 0), (0, 0, 0))
    return r


def gait(t, L, amp, lift, crouch, head_dn, jaw_open):
    """diagonal crawl: left arm with right leg"""
    w = 2 * PI * t / L
    r = {"body": ((S(2 * w) * 2 + crouch * 0.4, S(w) * 4, S(w) * 3), (0, -crouch * 0.25 + abs(S(w)) * 0.8 * lift, 0)),
         "chest": ((-S(2 * w) * 3, -S(w) * 5, -S(w) * 4), (0, 0, 0)),
         "head": ((head_dn + S(2 * w + 0.6) * 5, S(w) * 7, S(w + 1) * 5), (0, 0, 0)),
         "jaw": ((-jaw_open - (0.5 + 0.5 * S(2 * w)) * 8, 0, 0), (0, 0, 0))}
    for s, ph in (("L", 0.0), ("R", PI)):
        a = w + ph                      # arm phase
        g = w + ph + PI                 # the diagonal leg is in step with the opposite arm
        sw = S(a); up = max(0.0, C(a))  # swing; lift while swinging forward
        r["upperarm_" + s] = ((-sw * amp, 0, 0), (0, up * lift, 0))
        r["forearm_" + s] = ((-up * amp * 0.9 + sw * amp * 0.25, 0, 0), (0, 0, 0))
        r["hand_" + s] = ((up * amp * 0.8 - sw * 8, 0, 0), (0, 0, 0))
        sl = S(g); ul = max(0.0, C(g))
        r["thigh_" + s] = ((-sl * amp * 0.8, 0, 0), (0, ul * lift, 0))
        r["shin_" + s] = ((ul * amp * 0.9, 0, 0), (0, 0, 0))
        r["foot_" + s] = ((-ul * amp * 0.5 + sl * 6, 0, 0), (0, 0, 0))
    return r


def walk(t):
    return gait(t, 1.6, 22, 1.6, 0, 4, 4)


def run(t):
    return gait(t, 0.8, 34, 2.8, 5, 14, 18)


def attack(t):
    # 0-0.35 rear up, jaw gapes; 0.45-0.55 slam both claws down and snap the jaw (hit on tick 10); recover to 1.0
    up = ramp(t, 0.0, 0.35) * (1 - ramp(t, 0.42, 0.52))
    slam = ramp(t, 0.42, 0.52) * (1 - ramp(t, 0.65, 1.0))
    gape = ramp(t, 0.05, 0.35) * (1 - ramp(t, 0.50, 0.56))
    r = {"body": ((-11 * up + 9 * slam, 0, 0), (0, 2 * up - 1.5 * slam, -1.0 * up - 2 * slam)),
         "chest": ((-7 * up + 6 * slam, 0, 0), (0, 0, 0)),
         "head": ((-14 * up + 14 * slam + jitter(t, 11, 2) * 2 * up, 0, jitter(t, 7, 4) * 3 * up), (0, 0, 0)),
         "jaw": ((-48 * gape - 4, 0, 0), (0, 0, 0))}
    for s, sg in (("L", 1), ("R", -1)):
        r["upperarm_" + s] = ((-65 * up - 15 * slam, 0, sg * 12 * up), (0, 0, 0))
        r["forearm_" + s] = ((-20 * up + 25 * slam, 0, 0), (0, 0, 0))
        r["hand_" + s] = ((-25 * up + 30 * slam, 0, 0), (0, 0, 0))
        r["thigh_" + s] = ((11 * up - 9 * slam, 0, 0), (0, 0, 0))
        r["shin_" + s] = ((-6 * up + 4 * slam, 0, 0), (0, 0, 0))
        r["foot_" + s] = ((0, 0, 0), (0, 0, 0))
    return r


def scream(t):
    # rears, throws its head back and screams (shaking), arms spread; 2.0 s
    k = pulse(t, 0.0, 0.4, 1.6, 2.0)
    sh = pulse(t, 0.35, 0.45, 1.5, 1.7)
    r = {"body": ((-9 * k, 0, 0), (0, 1.5 * k, 0)),
         "chest": ((-6 * k + jitter(t, 13, 1) * 2 * sh, 0, 0), (0, 0, 0)),
         "head": ((-26 * k + jitter(t, 17, 3) * 4 * sh, jitter(t, 15, 5) * 7 * sh, jitter(t, 19, 7) * 9 * sh), (0, 0, 0)),
         "jaw": ((-55 * k + jitter(t, 23, 9) * 6 * sh, 0, 0), (0, 0, 0))}
    for s, sg in (("L", 1), ("R", -1)):
        r["upperarm_" + s] = ((-35 * k, 0, sg * 28 * k), (0, 0, 0))
        r["forearm_" + s] = ((-15 * k, 0, 0), (0, 0, 0))
        r["hand_" + s] = ((-30 * k + jitter(t, 21, 2 + sg) * 10 * sh, 0, 0), (0, 0, 0))
        r["thigh_" + s] = ((9 * k, 0, 0), (0, 0, 0))
        r["shin_" + s] = ((-5 * k, 0, 0), (0, 0, 0))
        r["foot_" + s] = ((0, 0, 0), (0, 0, 0))
    return r


def death(t):
    # violent spasms and a last silent scream, then it collapses flat onto its belly, limbs splayed (held)
    sp = pulse(t, 0.0, 0.1, 0.7, 0.9)
    fall = ramp(t, 0.75, 1.35)
    r = {"body": ((-6 * sp + 5 * fall, 0, 9 * fall + jitter(t, 12, 1) * 4 * sp), (0, -10 * fall, 0)),
         "chest": ((jitter(t, 14, 2) * 6 * sp + 4 * fall, 0, 0), (0, 0, 0)),
         "head": ((-24 * sp + 26 * fall + jitter(t, 18, 3) * 9 * sp, jitter(t, 16, 4) * 12 * sp + 14 * fall, 18 * fall), (0, 0, 0)),
         "jaw": ((-50 * sp - 34 * fall + jitter(t, 25, 5) * 8 * sp, 0, 0), (0, 0, 0))}
    for s, sg in (("L", 1), ("R", -1)):
        r["upperarm_" + s] = ((-30 * sp - 25 * fall + jitter(t, 10, 6 + sg) * 14 * sp, 0, sg * 62 * fall), (0, 0, 0))
        r["forearm_" + s] = ((jitter(t, 13, 8 + sg) * 18 * sp + 20 * fall, 0, -sg * 25 * fall), (0, 0, 0))
        r["hand_" + s] = ((jitter(t, 20, 9 + sg) * 25 * sp + 35 * fall, 0, 0), (0, 0, 0))
        r["thigh_" + s] = ((jitter(t, 11, 2 + sg) * 10 * sp - 15 * fall, 0, sg * 55 * fall), (0, 0, 0))
        r["shin_" + s] = ((20 * fall, 0, -sg * 30 * fall), (0, 0, 0))
        r["foot_" + s] = ((10 * fall, 0, 0), (0, 0, 0))
    return r


ANIMS = [("idle", idle, 4.0, True), ("walk", walk, 1.6, True), ("run", run, 0.8, True),
         ("attack", attack, 1.0, False), ("scream", scream, 2.0, False), ("death", death, 2.0, "hold_on_last_frame")]


def R(v):
    return [round(float(q), 3) for q in v]


out = {"format_version": "1.8.0", "animations": {}}
for name, fn, L, loop in ANIMS:
    n = int(round(L * 20))
    bones = {}
    for i in range(n + 1):
        t = i / 20.0
        if loop is True and i == n:
            t = 0.0                    # close the loop exactly
        fr = fn(t)
        ts = "%.2f" % (i / 20.0)
        for b, (rot, pos) in fr.items():
            e = bones.setdefault(b, {"rotation": {}, "position": {}})
            e["rotation"][ts] = R(rot)
            e["position"][ts] = R(pos)
    for b in bones:
        if all(v == [0, 0, 0] for v in bones[b]["position"].values()):
            del bones[b]["position"]
    a = {"animation_length": L, "bones": bones}
    if loop:
        a["loop"] = loop
    out["animations"]["animation.%s.%s" % (NAME, name)] = a
os.makedirs(os.path.dirname(OUT), exist_ok=True)
json.dump(out, open(OUT, "w"), separators=(",", ":"))
print("ANIMS", [a[0] for a in ANIMS], OUT)
