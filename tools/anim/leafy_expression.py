"""Leafy's expression animations (docs/animation-directive.md). Each is authored as eased key poses and baked to one
key per tick, then merged into leafy_traveler.animation.json beside the existing animations (which aren't touched).

Leafy: about 1.3 blocks, light, bouncy, curious and gentle. Hips (traveler) lead, the body follows a beat later, the
head stabilises and counters, the sprouts and head leaf trail everything, the pack lags the body.

    python3 tools/anim/leafy_expression.py [--write]
Without --write it only rebuilds the review sheets and GIFs in /tmp/leafy_expr.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import anim
from anim import Track as T

A = "animation.leafy_traveler."
FILE = anim.RES / "animations/leafy_traveler.animation.json"
SRC = anim.load("leafy_traveler")
IDLE = SRC[A + "friendly_idle"]


def at0(bone, ch):
    return anim.value(IDLE["bones"][bone][ch], 0) if bone in IDLE["bones"] and ch in IDLE["bones"][bone] else [0, 0, 0]


# what every Leafy animation keeps as it is in his idle (scared face and peek parts hidden, the pack's set)
KEEP = {"scared_face": ["position", "scale"], "pack_peek": ["position", "scale"], "pack": ["scale"]}
HEAD0, ARM_R0, ARM_L0 = at0("head", "rotation"), at0("arm_right", "rotation"), at0("arm_left", "rotation")
FLAP0, PACKROT0, PACKPOS0 = at0("pack_flap", "rotation"), at0("pack", "rotation"), at0("pack", "position")


def C(v):
    """A constant track."""
    return T((0, list(v)), (99, list(v)))


def keep():
    out = {}
    for b, chans in KEEP.items():
        out[b] = {c: C(at0(b, c)) for c in chans}
    return out


def add(base, delta):
    return [base[i] + delta[i] for i in range(3)]


# ------------------------------------------------------------------------------------------------- happy_idle
def happy_idle():
    L = 2.0
    b = keep()
    # hips lead: two little bounces per loop, landing softly, with a side-to-side sway
    b["traveler"] = {
        "position": T((0, [0, 0, 0]), (0.22, [0, 1.05, 0], "easeOutQuad"), (0.46, [0, 0, 0], "easeInQuad"), (0.56, [0, -0.25, 0], "easeOutSine"),
                      (0.7, [0, 0, 0], "easeInOutSine"), (1.0, [0, 0, 0]), (1.22, [0, 1.05, 0], "easeOutQuad"), (1.46, [0, 0, 0], "easeInQuad"),
                      (1.56, [0, -0.25, 0], "easeOutSine"), (1.7, [0, 0, 0], "easeInOutSine"), (2.0, [0, 0, 0])),
        "rotation": T((0, [1.2, 0, -4.5]), (1.0, [1.2, 0, 4.5], "easeInOutSine"), (2.0, [1.2, 0, -4.5], "easeInOutSine")),
    }
    # the body follows the sway a beat late and smaller
    b["body"] = {"rotation": T((0, [0, 1, -1.2]), (0.15, [0, 1.3, -1.8], "easeInOutSine"), (1.15, [0, -1.3, 1.8], "easeInOutSine"), (2.0, [0, 1, -1.2], "easeInOutSine"))}
    # the head keeps level (counters the sway) and gives a happy tilt on each bounce
    b["head"] = {"rotation": T((0, add(HEAD0, [0, 0, 2])), (0.3, add(HEAD0, [-2, 0, 4.5]), "easeOutSine"), (0.7, add(HEAD0, [0, 0, 1]), "easeInOutSine"),
                               (1.3, add(HEAD0, [-2, 0, -2.5]), "easeOutSine"), (1.7, add(HEAD0, [0, 0, 1]), "easeInOutSine"), (2.0, add(HEAD0, [0, 0, 2]), "easeInOutSine"))}
    # arms swing up a little on each bounce, alternating
    b["arm_right"] = {"rotation": T((0, ARM_R0), (0.25, add(ARM_R0, [-26, 0, 7]), "easeOutQuad"), (0.6, ARM_R0, "easeInOutSine"), (2.0, ARM_R0))}
    b["arm_left"] = {"rotation": T((0, ARM_L0), (1.0, ARM_L0), (1.25, add(ARM_L0, [-26, 0, -7]), "easeOutQuad"), (1.6, ARM_L0, "easeInOutSine"), (2.0, ARM_L0))}
    # sprouts and head leaf trail the bounce: they drop as he rises and flick up as he lands
    for bone, amp in (("sprouts", 10), ("head_leaf", 7)):
        b[bone] = {"rotation": T((0, [0, 0, 0]), (0.25, [amp, 0, 1], "easeOutSine"), (0.5, [-amp * 0.7, 0, -1], "easeInOutSine"), (0.75, [amp * 0.25, 0, 0], "easeInOutSine"),
                                 (1.0, [0, 0, 0], "easeInOutSine"), (1.25, [amp, 0, -1], "easeOutSine"), (1.5, [-amp * 0.7, 0, 1], "easeInOutSine"),
                                 (1.75, [amp * 0.25, 0, 0], "easeInOutSine"), (2.0, [0, 0, 0], "easeInOutSine"))}
    # the pack lags the hips
    b["pack"]["position"] = T((0, PACKPOS0), (0.32, add(PACKPOS0, [0, 0.6, 0]), "easeOutSine"), (0.6, PACKPOS0, "easeInSine"), (1.0, PACKPOS0),
                              (1.32, add(PACKPOS0, [0, 0.6, 0]), "easeOutSine"), (1.6, PACKPOS0, "easeInSine"), (2.0, PACKPOS0))
    b["pack"]["rotation"] = T((0, add(PACKROT0, [0, 0, 1.5])), (1.1, add(PACKROT0, [0, 0, -1.5]), "easeInOutSine"), (2.0, add(PACKROT0, [0, 0, 1.5]), "easeInOutSine"))
    b["pack_flap"] = {"rotation": T((0, FLAP0), (0.35, add(FLAP0, [-4, 0, 0]), "easeOutSine"), (0.7, FLAP0, "easeInOutSine"), (1.35, add(FLAP0, [-4, 0, 0]), "easeOutSine"), (1.7, FLAP0, "easeInOutSine"), (2.0, FLAP0))}
    b["friendly_eyes"] = {"scale": C([1, 0.5, 1])}                       # a happy squint
    return anim.bake(L, b, loop=True)


# ------------------------------------------------------------------------------------------------- happy_hop
def happy_hop():
    L = 1.3
    b = keep()
    b["traveler"] = {
        # anticipation crouch, launch, hang, land, squash, settle
        "position": T((0, [0, 0, 0]), (0.2, [0, -1.1, 0], "easeOutQuad"), (0.42, [0, 4.2, 0], "easeOutQuad"), (0.52, [0, 4.4, 0], "easeOutSine"),
                      (0.74, [0, 0, 0], "easeInQuad"), (0.84, [0, -0.9, 0], "easeOutQuad"), (1.02, [0, 0.15, 0], "easeInOutSine"), (1.3, [0, 0, 0], "easeInOutSine")),
        "rotation": T((0, [1.2, 0, 0]), (0.2, [7, 0, 0], "easeOutQuad"), (0.42, [-5, 0, 0], "easeOutQuad"), (0.62, [-2, 0, 0], "easeInOutSine"),
                      (0.84, [6, 0, 0], "easeOutQuad"), (1.3, [1.2, 0, 0], "easeInOutSine")),
    }
    b["body"] = {"rotation": T((0, [0, 0, 0]), (0.24, [6, 0, 0], "easeOutQuad"), (0.46, [-4, 0, 0], "easeOutQuad"), (0.88, [5, 0, 0], "easeOutQuad"), (1.3, [0, 0, 0], "easeInOutSine"))}
    # the head stabilises: it counters the body's pitch in the crouch and the landing, so his face stays on you
    b["head"] = {"rotation": T((0, HEAD0), (0.2, add(HEAD0, [-9, 0, 0]), "easeOutQuad"), (0.46, add(HEAD0, [-6, 0, 0]), "easeOutQuad"),
                               (0.62, add(HEAD0, [-2, 0, 0]), "easeInOutSine"), (0.88, add(HEAD0, [-8, 0, 0]), "easeOutQuad"), (1.12, add(HEAD0, [1, 0, 0]), "easeInOutSine"),
                               (1.3, HEAD0, "easeInOutSine"))}
    # arms swing back in the crouch and fling up at the top, then fall as he lands
    # arms: back in the crouch, then rising from just before the launch (overlap), through a breakdown, to the top
    b["arm_right"] = {"rotation": T((0, ARM_R0), (0.17, add(ARM_R0, [20, 0, 2]), "easeOutQuad"), (0.52, add(ARM_R0, [-100, 0, 24]), "easeInOutSine"),
                                    (0.62, add(ARM_R0, [-96, 0, 26]), "easeInOutSine"), (0.9, add(ARM_R0, [-10, 0, 6]), "easeInOutSine"), (1.3, ARM_R0, "easeOutSine"))}
    # arms: back in the crouch, then rising from just before the launch (overlap), through a breakdown, to the top
    b["arm_left"] = {"rotation": T((0, ARM_L0), (0.17, add(ARM_L0, [20, 0, -2]), "easeOutQuad"), (0.52, add(ARM_L0, [-100, 0, -24]), "easeInOutSine"),
                                    (0.62, add(ARM_L0, [-96, 0, -26]), "easeInOutSine"), (0.9, add(ARM_L0, [-10, 0, -6]), "easeInOutSine"), (1.3, ARM_L0, "easeOutSine"))}
    # legs bend in the crouch, tuck in the air, take the landing
    b["leg_right"] = {"rotation": T((0, [0, 0, 0]), (0.2, [-14, 0, 0], "easeOutQuad"), (0.42, [10, 0, 0], "easeOutQuad"), (0.56, [-18, 0, 0], "easeInOutSine"),
                                    (0.74, [0, 0, 0], "easeInQuad"), (0.84, [-12, 0, 0], "easeOutQuad"), (1.3, [0, 0, 0], "easeInOutSine"))}
    b["leg_left"] = {"rotation": T((0, [0, 0, 0]), (0.2, [-14, 0, 0], "easeOutQuad"), (0.42, [8, 0, 0], "easeOutQuad"), (0.56, [-16, 0, 0], "easeInOutSine"),
                                   (0.74, [0, 0, 0], "easeInQuad"), (0.84, [-12, 0, 0], "easeOutQuad"), (1.3, [0, 0, 0], "easeInOutSine"))}
    # sprouts trail: down on the launch, whip up on the landing, then a damped wobble to rest
    for bone, amp in (("sprouts", 16), ("head_leaf", 11)):
        b[bone] = {"rotation": T((0, [0, 0, 0]), (0.22, [-amp * 0.4, 0, 0], "easeOutQuad"), (0.46, [amp, 0, 0], "easeOutQuad"), (0.76, [-amp, 0, 0], "easeInOutSine"),
                                 (0.92, [amp * 0.55, 0, 0], "easeInOutSine"), (1.06, [-amp * 0.28, 0, 0], "easeInOutSine"), (1.18, [amp * 0.1, 0, 0], "easeInOutSine"),
                                 (1.3, [0, 0, 0], "easeInOutSine"))}
    b["pack"]["position"] = T((0, PACKPOS0), (0.3, add(PACKPOS0, [0, -0.4, 0]), "easeOutQuad"), (0.56, add(PACKPOS0, [0, 0.6, 0]), "easeOutQuad"),
                              (0.86, add(PACKPOS0, [0, -0.5, 0]), "easeInQuad"), (1.3, PACKPOS0, "easeOutSine"))
    b["pack"]["rotation"] = T((0, PACKROT0), (0.5, add(PACKROT0, [-6, 0, 0]), "easeOutQuad"), (0.9, add(PACKROT0, [5, 0, 0]), "easeInOutSine"), (1.3, PACKROT0, "easeInOutSine"))
    b["pack_flap"] = {"rotation": T((0, FLAP0), (0.5, add(FLAP0, [-14, 0, 0]), "easeOutQuad"), (0.8, add(FLAP0, [4, 0, 0]), "easeInQuad"), (1.0, add(FLAP0, [-3, 0, 0]), "easeInOutSine"), (1.3, FLAP0, "easeInOutSine"))}
    b["friendly_eyes"] = {"scale": T((0, [1, 1, 1]), (0.18, [1, 0.55, 1], "easeOutSine"), (0.42, [1, 1.1, 1], "easeOutQuad"), (0.84, [1, 0.6, 1], "easeInOutSine"), (1.3, [1, 1, 1], "easeInOutSine"))}
    return anim.bake(L, b, loop=False)


# --------------------------------------------------------------------------------------------- receive_charm
def receive_charm():
    """Given the Sorting Charm: he reaches for it, holds it up to admire it, presses it to his chest (the cord loops
    round his neck), pats it twice and gives a happy little bounce. His arms are too short to lift a cord over his
    big head, so he doesn't try: the charm settles onto his chest from his hands.
    Charm positions follow his hands (arm length ~4.9 from the shoulder at y12): reaching (arms -60) the bail is
    ~1.7 lower and ~1.35 forward of where he wears it; admiring (arms -95) ~1.4 higher and ~1.9 forward."""
    L = 2.2
    b = keep()
    FWD = lambda d: -d                      # forward is -z
    b["traveler"] = {
        "position": T((0, [0, 0, 0]), (1.12, [0, 0, 0]), (1.2, [0, -0.3, 0], "easeOutQuad"), (1.34, [0, 0, 0], "easeOutSine"),
                      (1.72, [0, 0, 0]), (1.86, [0, 0.8, 0], "easeOutQuad"), (2.0, [0, 0, 0], "easeInQuad"), (2.08, [0, -0.2, 0], "easeOutQuad"), (2.2, [0, 0, 0], "easeInOutSine")),
        "rotation": T((0, [1.2, 0, 0]), (0.28, [5, 0, 0], "easeOutQuad"), (0.7, [-1.5, 0, 0], "easeInOutSine"), (0.86, [-1, 0, 0], "easeInOutSine"),
                      (1.12, [4, 0, 0], "easeInOutSine"), (1.7, [3, 0, 0], "easeInOutSine"), (1.86, [-2, 0, 0], "easeOutQuad"), (2.2, [1.2, 0, 0], "easeInOutSine")),
    }
    b["body"] = {"rotation": T((0, [0, 0, 0]), (0.28, [6, 0, 0], "easeOutQuad"), (0.7, [-2, 0, 0], "easeInOutSine"), (0.86, [-2, 0, 1], "easeInOutSine"),
                               (1.12, [4, 0, 0], "easeInOutSine"), (1.7, [3, 0, 0], "easeInOutSine"), (2.0, [-1, 0, 0], "easeOutSine"), (2.2, [0, 0, 0], "easeInOutSine"))}
    # head: looks down at it, tilts while admiring, looks down as he presses it on, then up to you, happy
    b["head"] = {"rotation": T((0, HEAD0), (0.28, add(HEAD0, [9, 0, 0]), "easeOutQuad"), (0.7, add(HEAD0, [7, 0, 9]), "easeInOutSine"),
                               (0.86, add(HEAD0, [7, 0, 11]), "easeInOutSine"), (1.12, add(HEAD0, [11, 0, 2]), "easeInOutSine"),
                               (1.5, add(HEAD0, [8, 0, -2]), "easeInOutSine"), (1.86, add(HEAD0, [-5, 0, 0]), "easeOutQuad"), (2.2, HEAD0, "easeInOutSine"))}
    # arms: reach (forward and well in, so his hands meet in front of him), raise to admire, bring it to his chest;
    # the right then pats twice while the left relaxes. Hand height = 12 - 4.9 cos(x) (shoulder y12, arm 4.9 long).
    b["arm_right"] = {"rotation": T((0, ARM_R0), (0.3, add(ARM_R0, [-55, 0, -40]), "easeInOutSine"), (0.7, add(ARM_R0, [-95, 0, -36]), "easeInOutSine"),
                                    (0.86, add(ARM_R0, [-92, 0, -37]), "easeInOutSine"), (1.12, add(ARM_R0, [-48, 0, -44]), "easeInOutSine"),
                                    (1.3, add(ARM_R0, [-58, 0, -50]), "easeOutQuad"), (1.38, add(ARM_R0, [-46, 0, -48]), "easeInQuad"),
                                    (1.5, add(ARM_R0, [-58, 0, -50]), "easeOutQuad"), (1.58, add(ARM_R0, [-46, 0, -48]), "easeInQuad"),
                                    (1.8, add(ARM_R0, [-14, 0, -10]), "easeInOutSine"), (1.9, add(ARM_R0, [-22, 0, 8]), "easeOutQuad"), (2.2, ARM_R0, "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, ARM_L0), (0.3, add(ARM_L0, [-55, 0, 40]), "easeInOutSine"), (0.7, add(ARM_L0, [-95, 0, 36]), "easeInOutSine"),
                                   (0.86, add(ARM_L0, [-92, 0, 37]), "easeInOutSine"), (1.12, add(ARM_L0, [-48, 0, 44]), "easeInOutSine"),
                                   (1.45, add(ARM_L0, [-8, 0, 6]), "easeInOutSine"), (1.6, add(ARM_L0, [2, 0, -2]), "easeOutSine"),
                                   (1.9, add(ARM_L0, [-22, 0, -8]), "easeOutQuad"), (2.2, ARM_L0, "easeInOutSine"))}
    # the charm: appears in his hands, rides up with them to his chin, settles onto his chest. Worn, its centre is at
    # y9.85, 0.25 in front of his chest; in his hands it sits at hand height, just in front of them.
    b["charm"] = {
        "scale": T((0, [0, 0, 0]), (0.06, [0, 0, 0]), (0.28, [1.12, 1.12, 1.12], "easeInOutSine"), (0.4, [1, 1, 1], "easeInOutSine"), (2.2, [1, 1, 1])),
        "position": T((0, [0, -0.65, FWD(1.4)]), (0.3, [0, -0.65, FWD(1.4)]), (0.7, [0, 2.55, FWD(2.1)], "easeInOutSine"),
                      (0.86, [0, 2.4, FWD(2.05)], "easeInOutSine"), (1.12, [0, 0, 0], "easeInOutSine"), (2.2, [0, 0, 0])),
        "rotation": T((0, [0, 0, 0]), (0.7, [-12, 0, 6], "easeInOutSine"), (0.86, [-10, 0, 8], "easeInOutSine"), (1.12, [0, 0, 0], "easeInOutSine"), (2.2, [0, 0, 0])),
    }
    # the cord loops round his neck as it lands: grows down from the neck
    for side in ("charm_cord_l", "charm_cord_r"):
        b[side] = {"scale": T((0, [0, 0, 0]), (0.94, [0, 0, 0]), (1.2, [1, 1, 1], "easeInOutSine"), (2.2, [1, 1, 1]))}
    for bone, amp in (("sprouts", 9), ("head_leaf", 6)):
        b[bone] = {"rotation": T((0, [0, 0, 0]), (0.3, [amp * 0.5, 0, 0], "easeOutQuad"), (0.75, [-amp * 0.4, 0, 0], "easeInOutSine"), (1.16, [amp * 0.6, 0, 0], "easeOutQuad"),
                                 (1.4, [-amp * 0.3, 0, 0], "easeInOutSine"), (1.9, [amp, 0, 0], "easeOutQuad"), (2.05, [-amp * 0.5, 0, 0], "easeInOutSine"),
                                 (2.2, [0, 0, 0], "easeInOutSine"))}
    # eyes squeeze happily through the pats
    b["friendly_eyes"] = {"scale": T((0, [1, 1, 1]), (0.7, [1, 1.08, 1], "easeOutSine"), (1.1, [1, 1, 1], "easeInOutSine"), (1.3, [1, 0.45, 1], "easeOutQuad"),
                                     (1.75, [1, 0.5, 1], "easeInOutSine"), (1.95, [1, 1.05, 1], "easeOutQuad"), (2.2, [1, 1, 1], "easeInOutSine"))}
    return anim.bake(L, b, loop=False)


# ------------------------------------------------------------------------------------------------- curious
def curious():
    L = 2.4
    b = keep()
    b["traveler"] = {"position": C([0, -0.15, 0]), "rotation": T((0, [6, 0, 0]), (1.2, [6.6, 0, 0], "easeInOutSine"), (2.4, [6, 0, 0], "easeInOutSine"))}
    b["body"] = {"rotation": T((0, [8, 0, 0]), (1.2, [9, 0, 0], "easeInOutSine"), (2.4, [8, 0, 0], "easeInOutSine"))}   # leans in
    # head: tilt one way, hold, a quick re-look, tilt the other way, hold
    b["head"] = {"rotation": T((0, add(HEAD0, [-4, 0, 0])), (0.28, add(HEAD0, [-6, 6, 14]), "easeOutBack"), (0.85, add(HEAD0, [-6, 7, 15]), "easeInOutSine"),
                               (1.05, add(HEAD0, [-3, 0, 2]), "easeInOutSine"), (1.33, add(HEAD0, [-7, -8, -12]), "easeOutBack"), (1.95, add(HEAD0, [-7, -9, -13]), "easeInOutSine"),
                               (2.4, add(HEAD0, [-4, 0, 0]), "easeInOutSine"))}
    # hands behind his back
    b["arm_right"] = {"rotation": T((0, [24, 0, 18]), (1.2, [26, 0, 17], "easeInOutSine"), (2.4, [24, 0, 18], "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, [24, 0, -18]), (1.2, [26, 0, -17], "easeInOutSine"), (2.4, [24, 0, -18], "easeInOutSine"))}
    # sprouts perk up as the head turns, settle with a little lag
    for bone, amp in (("sprouts", 9), ("head_leaf", 6)):
        b[bone] = {"rotation": T((0, [0, 0, 0]), (0.36, [-amp, 0, -3], "easeOutQuad"), (0.62, [amp * 0.3, 0, 1], "easeInOutSine"), (0.9, [0, 0, 0], "easeInOutSine"),
                                 (1.41, [-amp, 0, 3], "easeOutQuad"), (1.67, [amp * 0.3, 0, -1], "easeInOutSine"), (2.0, [0, 0, 0], "easeInOutSine"), (2.4, [0, 0, 0]))}
    b["pack"]["position"] = C(PACKPOS0); b["pack"]["rotation"] = C(add(PACKROT0, [4, 0, 0]))
    b["pack_flap"] = {"rotation": C(FLAP0)}
    b["friendly_eyes"] = {"scale": T((0, [1, 1.1, 1]), (1.0, [1, 1.1, 1]), (1.05, [1, 0.1, 1], "easeInQuad"), (1.12, [1, 1.1, 1], "easeOutQuad"), (2.4, [1, 1.1, 1]))}   # wide eyes, one blink on the re-look
    return anim.bake(L, b, loop=True)


# ------------------------------------------------------------------------------------------------- sad_idle
def sad_idle():
    L = 3.2
    b = keep()
    b["traveler"] = {"position": T((0, [0, -0.3, 0]), (1.3, [0, -0.3, 0]), (1.9, [0, 0.15, 0], "easeInOutSine"), (3.2, [0, -0.3, 0], "easeInOutSine")),
                     "rotation": C([1.2, 0, 0])}
    # slumped; a slow sigh lifts the chest, then it sinks again, slower than it rose
    b["body"] = {"rotation": T((0, [9, 0, 0]), (1.3, [9, 0, 0]), (1.9, [4, 0, 0], "easeInOutSine"), (3.2, [9, 0, 0], "easeInOutSine"))}
    # head down, but not so far that the droopy eyes disappear: a sad face has to be seen to read
    b["head"] = {"rotation": T((0, add(HEAD0, [9, 0, -2])), (1.4, add(HEAD0, [9, 0, -2])), (2.0, add(HEAD0, [4, 0, -1]), "easeInOutSine"), (3.2, add(HEAD0, [9, 0, -2]), "easeInOutSine"))}
    b["arm_right"] = {"rotation": T((0, [2, 0, 3]), (1.9, [-2, 0, 4], "easeInOutSine"), (3.2, [2, 0, 3], "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, [2, 0, -3]), (1.9, [-2, 0, -4], "easeInOutSine"), (3.2, [2, 0, -3], "easeInOutSine"))}
    for bone, droop in (("sprouts", 14), ("head_leaf", 9)):
        b[bone] = {"rotation": T((0, [droop, 0, 0]), (1.5, [droop, 0, 0]), (2.1, [droop * 0.6, 0, 0], "easeInOutSine"), (3.2, [droop, 0, 0], "easeInOutSine"))}
    b["pack"]["position"] = T((0, add(PACKPOS0, [0, -0.25, 0])), (1.95, add(PACKPOS0, [0, 0.05, 0]), "easeInOutSine"), (3.2, add(PACKPOS0, [0, -0.25, 0]), "easeInOutSine"))
    b["pack"]["rotation"] = C(add(PACKROT0, [5, 0, 0]))
    b["pack_flap"] = {"rotation": C(add(FLAP0, [4, 0, 0]))}
    b["friendly_eyes"] = {"scale": T((0, [1, 0.65, 1]), (2.6, [1, 0.65, 1]), (2.7, [1, 0.1, 1], "easeInQuad"), (2.85, [1, 0.65, 1], "easeOutQuad"), (3.2, [1, 0.65, 1]))}
    return anim.bake(L, b, loop=True)


# ------------------------------------------------------------------------------------------------- nervous_idle
def nervous_idle():
    import math
    L = 1.6
    b = keep()
    b["traveler"] = {"position": C([0, -0.4, 0]), "rotation": C([3, 0, 0])}
    b["body"] = {"rotation": T((0, [6, 0, 0]), (0.8, [7, 0, 0], "easeInOutSine"), (1.6, [6, 0, 0], "easeInOutSine"))}
    # quick glances: snap left, hold, snap right, hold, back (fast in, slow settle)
    b["head"] = {"rotation": T((0, add(HEAD0, [4, 0, 0])), (0.14, add(HEAD0, [3, 24, 3]), "easeOutCubic"), (0.55, add(HEAD0, [3, 22, 3]), "easeInOutSine"),
                               (0.74, add(HEAD0, [3, -20, -3]), "easeInOutQuad"), (1.15, add(HEAD0, [3, -18, -3]), "easeInOutSine"), (1.4, add(HEAD0, [4, 0, 0]), "easeOutQuad"),
                               (1.6, add(HEAD0, [4, 0, 0])))}
    # hands held to his chest, trembling a little (one key per tick, small)
    tr = lambda base, sgn: T(*[(i * 0.05, add(base, [0.9 * math.sin(i * 2.1), 0, sgn * 1.2 * math.sin(i * 1.7 + 1)]), "linear") for i in range(int(L / 0.05) + 1)])
    b["arm_right"] = {"rotation": tr([-34, 0, -16], 1)}
    b["arm_left"] = {"rotation": tr([-34, 0, 16], -1)}
    for bone, back in (("sprouts", 11), ("head_leaf", 8)):     # flattened back
        b[bone] = {"rotation": T((0, [back, 0, 0]), (0.2, [back + 2, 0, -2], "easeOutQuad"), (0.7, [back + 2, 0, 2], "easeOutQuad"), (1.6, [back, 0, 0], "easeInOutSine"))}
    b["pack"]["position"] = C(PACKPOS0); b["pack"]["rotation"] = C(PACKROT0)
    b["pack_flap"] = {"rotation": C(FLAP0)}
    b["friendly_eyes"] = {"scale": C([1, 1.15, 1])}
    return anim.bake(L, b, loop=True)


# ------------------------------------------------------------------------------------------------- sitting
LEG = 6.9   # hip pivot height = leg length (legs hang from the traveler bone at y 6.9)


def planted_legs(hips, length_s, splay=(6, 4)):
    """Legs that keep the feet on the ground while the hips move: each tick the angle comes from the hip height
    (cos(angle) = hip height / leg length), so they fold forward exactly as the seat lowers (no floating, no sinking)."""
    import math
    keys_r, keys_l = [], []
    n = int(round(length_s / anim.TICK))
    for i in range(n + 1):
        t = i * anim.TICK
        h = LEG + hips.at(t)[1]
        a = -math.degrees(math.acos(max(-1.0, min(1.0, h / LEG))))
        f = min(1.0, -a / 84)                       # splay the knees out as they fold
        keys_r.append((t, [a, splay[0] * f, splay[1] * f], "linear"))
        keys_l.append((t, [a, -splay[0] * f, -splay[1] * f], "linear"))
    return T(*keys_r), T(*keys_l)


SIT = {"traveler.position": [0, -6.2, 0], "traveler.rotation": [-6, 0, 0], "leg_right.rotation": [-84, 6, 4], "leg_left.rotation": [-84, -6, -4],
       "body.rotation": [-4, 0, 0], "arm_right.rotation": [-46, 0, 10], "arm_left.rotation": [-46, 0, -10], "head.rotation": add(HEAD0, [8, 0, 0])}


def sit_down():
    L = 0.9
    b = keep()
    # knees bend first (weight drops), then the seat goes down and the body leans back to balance
    hips = T((0, [0, 0, 0]), (0.22, [0, -0.9, 0], "easeInOutSine"), (0.66, [0, -6.0, 0], "easeInQuad"), (0.76, [0, -6.25, 0], "easeOutQuad"), (0.9, [0, -6.2, 0], "easeInOutSine"))
    b["traveler"] = {"position": hips,
                     "rotation": T((0, [1.2, 0, 0]), (0.3, [8, 0, 0], "easeInOutSine"), (0.66, [-8, 0, 0], "easeInOutSine"), (0.9, SIT["traveler.rotation"], "easeOutSine"))}
    r, l = planted_legs(hips, L)
    b["leg_right"], b["leg_left"] = {"rotation": r}, {"rotation": l}
    b["body"] = {"rotation": T((0, [0, 0, 0]), (0.3, [10, 0, 0], "easeInOutSine"), (0.7, [-6, 0, 0], "easeInOutSine"), (0.9, SIT["body.rotation"], "easeOutSine"))}
    b["arm_right"] = {"rotation": T((0, ARM_R0), (0.35, add(ARM_R0, [-25, 0, 6]), "easeOutSine"), (0.9, SIT["arm_right.rotation"], "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, ARM_L0), (0.35, add(ARM_L0, [-25, 0, -6]), "easeOutSine"), (0.9, SIT["arm_left.rotation"], "easeInOutSine"))}
    b["head"] = {"rotation": T((0, HEAD0), (0.3, add(HEAD0, [-4, 0, 0]), "easeInOutSine"), (0.74, add(HEAD0, [12, 0, 0]), "easeInOutSine"), (0.9, SIT["head.rotation"], "easeOutSine"))}
    for bone, amp in (("sprouts", 10), ("head_leaf", 7)):
        b[bone] = {"rotation": T((0, [0, 0, 0]), (0.62, [-amp * 0.4, 0, 0], "easeInOutSine"), (0.76, [amp, 0, 0], "easeOutQuad"), (0.9, [amp * 0.3, 0, 0], "easeInOutSine"))}
    b["pack"]["position"] = T((0, PACKPOS0), (0.76, add(PACKPOS0, [0, -6.0, 0.4]), "easeInQuad"), (0.9, add(PACKPOS0, [0, -5.9, 0.4]), "easeOutSine"))
    b["pack"]["rotation"] = T((0, PACKROT0), (0.9, add(PACKROT0, [-8, 0, 0]), "easeInOutSine"))
    b["pack_flap"] = {"rotation": C(FLAP0)}
    b["friendly_eyes"] = {"scale": T((0, [1, 1, 1]), (0.9, [1, 0.45, 1], "easeInOutSine"))}
    return anim.bake(L, b, loop="hold_on_last_frame")


def rest():
    L = 4.0
    b = keep()
    # slow breathing, a drowsy nod (head drops slowly, catches itself quickly)
    b["traveler"] = {"position": C(SIT["traveler.position"]), "rotation": C(SIT["traveler.rotation"])}
    for leg in ("leg_right", "leg_left"):
        b[leg] = {"rotation": C(SIT[leg + ".rotation"])}
    b["body"] = {"rotation": T((0, SIT["body.rotation"]), (1.6, add(SIT["body.rotation"], [-2, 0, 0]), "easeInOutSine"), (4.0, SIT["body.rotation"], "easeInOutSine"))}
    b["head"] = {"rotation": T((0, SIT["head.rotation"]), (2.4, add(SIT["head.rotation"], [9, 0, 2]), "easeInSine"), (2.62, add(SIT["head.rotation"], [1, 0, 0]), "easeOutBack"),
                               (4.0, SIT["head.rotation"], "easeInOutSine"))}
    b["arm_right"] = {"rotation": T((0, SIT["arm_right.rotation"]), (1.6, add(SIT["arm_right.rotation"], [3, 0, 0]), "easeInOutSine"), (4.0, SIT["arm_right.rotation"], "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, SIT["arm_left.rotation"]), (1.6, add(SIT["arm_left.rotation"], [3, 0, 0]), "easeInOutSine"), (4.0, SIT["arm_left.rotation"], "easeInOutSine"))}
    for bone, amp in (("sprouts", 3), ("head_leaf", 2)):
        b[bone] = {"rotation": T((0, [amp, 0, 0]), (2.45, [amp + 6, 0, 0], "easeInSine"), (2.7, [amp - 4, 0, 0], "easeOutQuad"), (3.0, [amp + 1, 0, 0], "easeInOutSine"), (4.0, [amp, 0, 0], "easeInOutSine"))}
    b["pack"]["position"] = C(add(PACKPOS0, [0, -5.9, 0.4])); b["pack"]["rotation"] = C(add(PACKROT0, [-8, 0, 0]))
    b["pack_flap"] = {"rotation": C(FLAP0)}
    b["friendly_eyes"] = {"scale": T((0, [1, 0.45, 1]), (2.3, [1, 0.12, 1], "easeInSine"), (2.62, [1, 0.6, 1], "easeOutQuad"), (4.0, [1, 0.45, 1], "easeInOutSine"))}
    return anim.bake(L, b, loop=True)


def stand_up():
    """sit_down reversed in spirit, not in time: a push forward over the feet, then up, with a little stretch."""
    L = 0.8
    b = keep()
    hips = T((0, SIT["traveler.position"]), (0.18, add(SIT["traveler.position"], [0, -0.2, 0]), "easeInOutSine"), (0.52, [0, 0.35, 0], "easeInOutSine"), (0.8, [0, 0, 0], "easeInOutSine"))
    b["traveler"] = {"position": hips,
                     "rotation": T((0, SIT["traveler.rotation"]), (0.22, [12, 0, 0], "easeInOutSine"), (0.56, [-3, 0, 0], "easeOutQuad"), (0.8, [1.2, 0, 0], "easeInOutSine"))}
    r, l = planted_legs(hips, L)                 # feet stay on the ground as he rises
    b["leg_right"], b["leg_left"] = {"rotation": r}, {"rotation": l}
    b["body"] = {"rotation": T((0, SIT["body.rotation"]), (0.22, [12, 0, 0], "easeInOutSine"), (0.56, [-5, 0, 0], "easeOutQuad"), (0.8, [0, 0, 0], "easeInOutSine"))}
    b["arm_right"] = {"rotation": T((0, SIT["arm_right.rotation"]), (0.56, add(ARM_R0, [-60, 0, 20]), "easeOutQuad"), (0.8, ARM_R0, "easeInOutSine"))}    # a little stretch
    b["arm_left"] = {"rotation": T((0, SIT["arm_left.rotation"]), (0.56, add(ARM_L0, [-60, 0, -20]), "easeOutQuad"), (0.8, ARM_L0, "easeInOutSine"))}
    b["head"] = {"rotation": T((0, SIT["head.rotation"]), (0.22, add(HEAD0, [10, 0, 0]), "easeInOutSine"), (0.56, add(HEAD0, [-8, 0, 0]), "easeOutQuad"), (0.8, HEAD0, "easeInOutSine"))}
    for bone, amp in (("sprouts", 10), ("head_leaf", 7)):
        b[bone] = {"rotation": T((0, [3, 0, 0]), (0.5, [-amp, 0, 0], "easeOutQuad"), (0.68, [amp * 0.4, 0, 0], "easeInOutSine"), (0.8, [0, 0, 0], "easeInOutSine"))}
    # the pack lags the body: it waits a beat, then follows it up
    b["pack"]["position"] = T((0, add(PACKPOS0, [0, -5.9, 0.4])), (0.16, add(PACKPOS0, [0, -6.0, 0.4]), "easeInOutSine"), (0.6, add(PACKPOS0, [0, 0.3, 0]), "easeInOutSine"), (0.8, PACKPOS0, "easeInOutSine"))
    b["pack"]["rotation"] = T((0, add(PACKROT0, [-8, 0, 0])), (0.8, PACKROT0, "easeInOutSine"))
    b["pack_flap"] = {"rotation": T((0, FLAP0), (0.58, add(FLAP0, [-8, 0, 0]), "easeOutQuad"), (0.8, FLAP0, "easeInOutSine"))}
    b["friendly_eyes"] = {"scale": T((0, [1, 0.45, 1]), (0.3, [1, 0.45, 1]), (0.5, [1, 1.05, 1], "easeOutQuad"), (0.8, [1, 1, 1], "easeInOutSine"))}
    return anim.bake(L, b, loop=False)


# ------------------------------------------------------------------------------------------------- skip
def skip():
    L = 0.7
    b = keep()
    # two skips per cycle: each leg leads one hop; a bigger bounce and wider arms than his walk
    b["traveler"] = {
        "position": T((0, [0.2, 0.1, -0.2]), (0.12, [0.2, 1.6, -0.2], "easeOutQuad"), (0.3, [0.2, -0.15, -0.2], "easeInQuad"), (0.35, [0.2, 0.1, -0.2], "easeOutSine"),
                      (0.47, [0.2, 1.6, -0.2], "easeOutQuad"), (0.65, [0.2, -0.15, -0.2], "easeInQuad"), (0.7, [0.2, 0.1, -0.2], "easeOutSine")),
        "rotation": T((0, [6, 0, -5]), (0.35, [6, 0, 5], "easeInOutSine"), (0.7, [6, 0, -5], "easeInOutSine")),
    }
    b["leg_right"] = {"rotation": T((0, [-36, 0, 3]), (0.17, [8, 0, 3], "easeInOutSine"), (0.35, [24, 0, 3], "easeInOutSine"), (0.52, [-10, 0, 3], "easeInOutSine"), (0.7, [-36, 0, 3], "easeInOutSine"))}
    b["leg_left"] = {"rotation": T((0, [24, 0, -3]), (0.17, [-10, 0, -3], "easeInOutSine"), (0.35, [-36, 0, -3], "easeInOutSine"), (0.52, [8, 0, -3], "easeInOutSine"), (0.7, [24, 0, -3], "easeInOutSine"))}
    b["arm_right"] = {"rotation": T((0, [38, 0, 24]), (0.35, [-42, 0, 18], "easeInOutSine"), (0.7, [38, 0, 24], "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, [-42, 0, -18]), (0.35, [38, 0, -24], "easeInOutSine"), (0.7, [-42, 0, -18], "easeInOutSine"))}
    b["head"] = {"rotation": T((0, add(HEAD0, [-2, 0, 4])), (0.35, add(HEAD0, [-2, 0, -4]), "easeInOutSine"), (0.7, add(HEAD0, [-2, 0, 4]), "easeInOutSine"))}
    for bone, amp in (("sprouts", 9), ("head_leaf", 6)):
        b[bone] = {"rotation": T((0, [-amp * 0.3, 0, 0]), (0.14, [amp, 0, 0], "easeOutQuad"), (0.3, [-amp, 0, 0], "easeInOutSine"), (0.35, [-amp * 0.3, 0, 0], "easeOutSine"),
                                 (0.49, [amp, 0, 0], "easeOutQuad"), (0.65, [-amp, 0, 0], "easeInOutSine"), (0.7, [-amp * 0.3, 0, 0], "easeOutSine"))}
    b["pack"]["position"] = T((0, add(PACKPOS0, [0, 0.1, 0.6])), (0.17, add(PACKPOS0, [0, 0.9, 0.6]), "easeOutQuad"), (0.35, add(PACKPOS0, [0, 0.1, 0.6]), "easeInQuad"),
                              (0.52, add(PACKPOS0, [0, 0.9, 0.6]), "easeOutQuad"), (0.7, add(PACKPOS0, [0, 0.1, 0.6]), "easeInQuad"))
    b["pack"]["rotation"] = T((0, add(PACKROT0, [2, 0, 3])), (0.35, add(PACKROT0, [2, 0, -3]), "easeInOutSine"), (0.7, add(PACKROT0, [2, 0, 3]), "easeInOutSine"))
    b["pack_flap"] = {"rotation": T((0, FLAP0), (0.2, add(FLAP0, [-6, 0, 0]), "easeOutQuad"), (0.35, FLAP0, "easeInQuad"), (0.55, add(FLAP0, [-6, 0, 0]), "easeOutQuad"), (0.7, FLAP0, "easeInQuad"))}
    b["friendly_eyes"] = {"scale": C([1, 0.7, 1])}
    return anim.bake(L, b, loop=True)


ALL = {"receive_charm": receive_charm, "happy_idle": happy_idle, "happy_hop": happy_hop, "curious": curious, "sad_idle": sad_idle, "nervous_idle": nervous_idle,
       "sit_down": sit_down, "rest": rest, "stand_up": stand_up, "skip": skip}

if __name__ == "__main__":
    out = Path("/tmp/leafy_expr"); out.mkdir(exist_ok=True)
    built = {A + k: f() for k, f in ALL.items()}
    merged = dict(SRC); merged.update(built)
    only = [a for a in sys.argv[1:] if not a.startswith("--")]
    for k in (only or ALL):
        n = A + k
        anim.sheet("leafy_traveler", n, out / f"{k}_sheet.png", every_ticks=2 if anim.length(built[n]) <= 1.4 else 4, label=k, anims=merged)
        anim.curves("leafy_traveler", n, out / f"{k}_curves.png", anims=merged)
        p = anim.pops("leafy_traveler", n, anims=merged)
        print(k, f"{anim.length(built[n])}s", "OK" if not p else "\n  " + "\n  ".join(p[:8]))
    if "--write" in sys.argv:
        data = json.load(open(FILE))
        data["animations"].update(built)
        json.dump(data, open(FILE, "w"), indent=1)
        print("written", FILE)
