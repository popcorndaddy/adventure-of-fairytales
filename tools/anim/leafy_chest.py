"""Leafy at a chest (docs/animation-directive.md), owner 13 Dec: lean forward and work inside the chest with both hands.
Replaces open_chest and search_chest, whose arms swung backwards (+90..+145 on x points his arms behind him).

Leafy is about 1.5 blocks with his sprouts; shoulders at y12, arms ~4.9 long; a chest's lid edge is at y14, so his
hands reach it with the arms about 115 deg forward (hand height = 12 - 4.9 cos x). His head is big: he leans from the
hips and looks down into the chest, never pushes his head over the rim. The pack hangs from the root, so it is moved
with the lean (lagging a beat) instead of floating behind him.

open_chest (1.5 s, once, on arriving):
  0.00 idle            0.00-0.16 anticipation: small dip, arms draw back a touch, eyes on the lid
  0.16-0.74 action: rises onto his toes, both arms swing up and forward to the lid (-116), lean begins
            (a 125 deg swing needs this long to stay under the 18 deg-per-tick snap limit)
  0.74-0.90 the push: arms carry on to -130 as the lid swings up, head lifts to follow it
  0.90-1.18 follow-through: hands drop into the chest (-104), he leans in (body +13), head looks down into it,
            sprouts and head leaf trail and settle
  1.18-1.50 settle exactly into search_chest's first pose (so the loop takes over without a seam)
search_chest (1.6 s loop, while working): leaning in, hands inside; the right hand dips and lifts while the left holds,
  then swap; the body sways a little toward the working hand, the head follows the hands, the sprouts trail.

    python3 tools/anim/leafy_chest.py [--write]
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import anim
from anim import Track as T
from leafy_expression import A, FILE, SRC, keep, add, at0, HEAD0, ARM_R0, ARM_L0, FLAP0, PACKROT0, PACKPOS0, C

TRAV0 = at0("traveler", "rotation")

# the working pose both animations meet at (search_chest t=0 and t=end; open_chest end)
W = {
    "trav_rot": [5, 0, 0], "trav_pos": [0, -0.2, -0.3],
    "body": [13, 0, 0],
    "head": add(HEAD0, [16, -3, 0]),
    "arm_r": add(ARM_R0, [-107, 0, -12]), "arm_l": add(ARM_L0, [-104, 0, 12]),
    "pack_rot": add(PACKROT0, [9, 0, 0]), "pack_pos": add(PACKPOS0, [0, -0.25, -0.9]),
}


def open_chest():
    L = 1.5
    b = keep()
    b["traveler"] = {
        "rotation": T((0, TRAV0), (0.16, [-2, 0, 0], "easeOutQuad"), (0.74, [2, 0, 0], "easeInOutSine"), (0.9, [3, 0, 0], "easeOutSine"),
                      (1.18, add(W["trav_rot"], [1, 0, 0]), "easeInOutSine"), (1.5, W["trav_rot"], "easeInOutSine")),
        "position": T((0, [0, 0.03, 0]), (0.16, [0, -0.45, 0], "easeOutQuad"), (0.74, [0, 0.55, -0.1], "easeOutQuad"),
                      (0.9, [0, 0.35, -0.2], "easeInOutSine"), (1.18, [0, -0.3, -0.3], "easeInQuad"), (1.5, W["trav_pos"], "easeOutSine")),
    }
    b["body"] = {"rotation": T((0, [0, 0, 0]), (0.16, [-3, 0, 0], "easeOutQuad"), (0.74, [5, 0, 0], "easeInOutSine"), (0.9, [6, 0, 0], "easeOutSine"),
                               (1.18, add(W["body"], [2, 0, 0]), "easeInOutSine"), (1.5, W["body"], "easeInOutSine"))}
    b["head"] = {"rotation": T((0, HEAD0), (0.16, add(HEAD0, [5, 0, 0]), "easeOutQuad"), (0.74, add(HEAD0, [-4, 0, 0]), "easeInOutSine"),
                               (0.9, add(HEAD0, [-8, 0, 0]), "easeOutSine"), (1.18, add(W["head"], [3, 2, 0]), "easeInOutSine"), (1.5, W["head"], "easeInOutSine"))}
    b["arm_right"] = {"rotation": T((0, ARM_R0), (0.16, add(ARM_R0, [10, 0, 4]), "easeOutQuad"), (0.74, add(ARM_R0, [-116, 0, -14]), "easeInOutSine"),
                                    (0.9, add(ARM_R0, [-130, 0, -16]), "easeOutQuad"), (1.18, add(W["arm_r"], [4, 0, 0]), "easeInOutSine"),
                                    (1.5, W["arm_r"], "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, ARM_L0), (0.18, add(ARM_L0, [10, 0, -4]), "easeOutQuad"), (0.76, add(ARM_L0, [-114, 0, 14]), "easeInOutSine"),
                                   (0.92, add(ARM_L0, [-128, 0, 16]), "easeOutQuad"), (1.2, add(W["arm_l"], [4, 0, 0]), "easeInOutSine"),
                                   (1.5, W["arm_l"], "easeInOutSine"))}
    b["pack"] = {"rotation": T((0, PACKROT0), (0.22, add(PACKROT0, [-2, 0, 0]), "easeOutQuad"), (0.8, add(PACKROT0, [4, 0, 0]), "easeInOutSine"),
                               (1.26, add(W["pack_rot"], [2, 0, 0]), "easeInOutSine"), (1.5, W["pack_rot"], "easeInOutSine")),
                 "position": T((0, PACKPOS0), (0.22, add(PACKPOS0, [0, -0.4, 0.05]), "easeOutQuad"), (0.78, add(PACKPOS0, [0, 0.5, -0.2]), "easeOutQuad"),
                               (1.26, add(W["pack_pos"], [0, -0.1, 0]), "easeInOutSine"), (1.5, W["pack_pos"], "easeInOutSine"))}
    b["pack_flap"] = {"rotation": T((0, FLAP0), (0.8, add(FLAP0, [-7, 0, 0]), "easeOutQuad"), (1.04, add(FLAP0, [3, 0, 0]), "easeInOutSine"), (1.32, FLAP0, "easeInOutSine"), (1.5, FLAP0))}
    for bone, amp in (("sprouts", 10), ("head_leaf", 7)):
        b[bone] = {"rotation": T((0, [0, 0, 0]), (0.22, [-amp * 0.4, 0, 0], "easeOutQuad"), (0.8, [amp, 0, 0], "easeOutQuad"),
                                 (1.08, [-amp * 0.5, 0, 0], "easeInOutSine"), (1.32, [amp * 0.25, 0, 0], "easeInOutSine"), (1.5, [0, 0, 0], "easeInOutSine"))}
    return anim.bake(L, b, loop=False)


def search_chest():
    L = 1.6
    b = keep()
    b["traveler"] = {"rotation": T((0, W["trav_rot"]), (0.4, add(W["trav_rot"], [0, 0, -1.5]), "easeInOutSine"), (1.2, add(W["trav_rot"], [0, 0, 1.5]), "easeInOutSine"), (1.6, W["trav_rot"], "easeInOutSine")),
                     "position": C(W["trav_pos"])}
    b["body"] = {"rotation": T((0, W["body"]), (0.4, add(W["body"], [2, -3, -2]), "easeInOutSine"), (0.8, W["body"], "easeInOutSine"),
                               (1.2, add(W["body"], [2, 3, 2]), "easeInOutSine"), (1.6, W["body"], "easeInOutSine"))}
    # the head follows the working hand a beat later
    b["head"] = {"rotation": T((0, W["head"]), (0.48, add(W["head"], [2, -7, 0]), "easeInOutSine"), (0.88, W["head"], "easeInOutSine"),
                               (1.28, add(W["head"], [2, 7, 0]), "easeInOutSine"), (1.6, W["head"], "easeInOutSine"))}
    # right hand works 0-0.8 (dip in, rummage, lift), left 0.8-1.6; the resting hand only breathes
    b["arm_right"] = {"rotation": T((0, W["arm_r"]), (0.22, add(W["arm_r"], [16, 0, 4]), "easeInOutSine"), (0.36, add(W["arm_r"], [12, 0, -6]), "easeInOutSine"),
                                    (0.5, add(W["arm_r"], [17, 0, 3]), "easeInOutSine"), (0.72, add(W["arm_r"], [-8, 0, 0]), "easeOutQuad"),
                                    (0.86, W["arm_r"], "easeInOutSine"), (1.2, add(W["arm_r"], [2, 0, 0]), "easeInOutSine"), (1.6, W["arm_r"], "easeInOutSine"))}
    b["arm_left"] = {"rotation": T((0, W["arm_l"]), (0.4, add(W["arm_l"], [2, 0, 0]), "easeInOutSine"), (0.8, W["arm_l"], "easeInOutSine"),
                                   (1.02, add(W["arm_l"], [16, 0, -4]), "easeInOutSine"), (1.16, add(W["arm_l"], [12, 0, 6]), "easeInOutSine"),
                                   (1.3, add(W["arm_l"], [17, 0, -3]), "easeInOutSine"), (1.52, add(W["arm_l"], [-8, 0, 0]), "easeOutQuad"),
                                   (1.6, W["arm_l"], "easeInOutSine"))}
    b["pack"] = {"rotation": T((0, W["pack_rot"]), (0.5, add(W["pack_rot"], [0, 0, -1.5]), "easeInOutSine"), (1.3, add(W["pack_rot"], [0, 0, 1.5]), "easeInOutSine"), (1.6, W["pack_rot"], "easeInOutSine")),
                 "position": C(W["pack_pos"])}
    b["pack_flap"] = {"rotation": C(FLAP0)}
    for bone, amp in (("sprouts", 4), ("head_leaf", 3)):
        b[bone] = {"rotation": T((0, [0, 0, 0]), (0.6, [amp, 0, -amp], "easeInOutSine"), (1.4, [amp, 0, amp], "easeInOutSine"), (1.6, [0, 0, 0], "easeInOutSine"))}
    return anim.bake(L, b, loop=True)


ALL = {"open_chest": open_chest, "search_chest": search_chest}

if __name__ == "__main__":
    out = Path("/tmp/leafy_chest"); out.mkdir(exist_ok=True)
    built = {A + k: f() for k, f in ALL.items()}
    merged = dict(SRC); merged.update(built)
    for k in ALL:
        n = A + k
        anim.sheet("leafy_traveler", n, out / f"{k}_side.png", every_ticks=2, yaw=-78, pitch=-6, label=k + " (side)", anims=merged)
        anim.sheet("leafy_traveler", n, out / f"{k}_front.png", every_ticks=2, label=k, anims=merged)
        anim.curves("leafy_traveler", n, out / f"{k}_curves.png", anims=merged)
        p = anim.pops("leafy_traveler", n, anims=merged)
        print(k, f"{anim.length(built[n])}s", "OK" if not p else "\n  " + "\n  ".join(p[:8]))
    # the seam where open_chest hands over to the loop
    e, s = anim.pose(built[A + "open_chest"], 1.5), anim.pose(built[A + "search_chest"], 0)
    gap = max(abs(e[bn][c][i] - s[bn][c][i]) for bn in s if bn in e for c in s[bn] if c in e[bn] for i in range(3))
    print("open_chest -> search_chest seam:", round(gap, 3))
    if "--write" in sys.argv:
        data = json.load(open(FILE)); data["animations"].update(built)
        json.dump(data, open(FILE, "w"), indent=1); print("written", FILE)
