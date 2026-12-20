"""The Transfer Arm: its parts, its pose at any moment of a cycle, and a renderer for previews.
The beat sheet (42 ticks for one item, behind -> front; the arm faces front = north = -z):
   0- 3  anticipation: turns 8 degrees the other way and dips, winding up
   3-14  swings round to the back, hand lifted on the arc; overshoots 6 degrees at 14
  14-17  settles back onto 180 degrees while reaching out
  17-20  reaches down into the block behind; the pincer opens a little wider as it arrives
  20-22  grips: the fingers snap shut, squeeze past closed, ease back
  22-25  lifts with the load, the shoulder lagging a tick behind the elbow
  25-35  swings to the front carrying it; overshoots 5 degrees at 35
  35-37  settles and lowers onto the belt or container in front
  37-39  opens: the item is let go at 38
  39-42  recovers to the rest pose, which is where tick 0 starts
Idle (nothing to move): the rest pose, with a slow 1-degree drift of the wrist every few seconds so it never looks frozen."""
import math
import numpy as np

SH = np.array([0.0, 8.0])          # shoulder pivot (reach out, height) in pixels
UPPER, FORE, HAND = 10.0, 9.0, 3.5

def ease(t): return t * t * (3 - 2 * t)                                    # smoothstep in-out
def ease_out_back(t, k=1.6): t -= 1; return 1 + t * t * ((k + 1) * t + k)   # overshoots then settles
def seg(t, a, b): return min(1.0, max(0.0, (t - a) / (b - a)))
def lerp(a, b, k): return a + (b - a) * k

REST, BACK, BACK_DOWN, LIFT, FRONT_DOWN = (7.0, 16.5), (10.0, 20.5), (11.0, 21.5), (10.0, 23.0), (11.5, 16.5)
OPEN, WIDE, SHUT = 18.0, 40.0, 0.0

def target(t):
    """(yaw degrees, wrist point (out, up), finger opening degrees, holding?) at tick t of the cycle."""
    if t < 3: k = ease(seg(t, 0, 3)); yaw = -8 * math.sin(k * math.pi / 2); hand = (REST[0], REST[1] - 1.0 * k); fing = OPEN
    elif t < 14:
        k = seg(t, 3, 14); yaw = lerp(-8, 186, ease(k)); hand = (lerp(REST[0], BACK[0], ease(k)), lerp(REST[1] - 1, BACK[1], ease(k)) + 2.5 * math.sin(k * math.pi)); fing = lerp(OPEN, WIDE, k)
    elif t < 17: k = ease(seg(t, 14, 17)); yaw = lerp(186, 180, k); hand = (lerp(BACK[0], BACK_DOWN[0], k * .5), BACK[1]); fing = WIDE
    elif t < 20: k = ease(seg(t, 17, 20)); yaw = 180; hand = (lerp(BACK[0], BACK_DOWN[0], .5 + k * .5), lerp(BACK[1], BACK_DOWN[1], k)); fing = WIDE
    elif t < 22: k = seg(t, 20, 22); yaw = 180; hand = BACK_DOWN; fing = lerp(WIDE, SHUT - 2, ease_out_back(k, 0.0)) if k < .7 else lerp(SHUT - 2, SHUT, ease((k - .7) / .3))
    elif t < 25: k = ease(seg(t, 22, 25)); yaw = 180; hand = (lerp(BACK_DOWN[0], LIFT[0], k), lerp(BACK_DOWN[1] - .6, LIFT[1], k)); fing = SHUT
    elif t < 35:
        k = seg(t, 25, 35); yaw = lerp(180, 365, ease(k)); hand = (lerp(LIFT[0], FRONT_DOWN[0], ease(k) * .4), lerp(LIFT[1], FRONT_DOWN[1] + 4, ease(k)) + 1.5 * math.sin(k * math.pi)); fing = SHUT
    elif t < 37: k = ease(seg(t, 35, 37)); yaw = lerp(365, 360, k); hand = (lerp(lerp(LIFT[0], FRONT_DOWN[0], .4), FRONT_DOWN[0], k), lerp(FRONT_DOWN[1] + 4, FRONT_DOWN[1], k)); fing = SHUT
    elif t < 39: k = seg(t, 37, 39); yaw = 360; hand = FRONT_DOWN; fing = lerp(SHUT, OPEN + 10, ease(k))
    else: k = ease(seg(t, 39, 42)); yaw = 360; hand = (lerp(FRONT_DOWN[0], REST[0], k), lerp(FRONT_DOWN[1], REST[1], k)); fing = lerp(OPEN + 10, OPEN, k)
    return yaw % 360, hand, fing, 21 <= t < 38

def joints(hand):
    """Shoulder and elbow angles (degrees, up from level) that put the wrist at hand: two-link reach, elbow up."""
    dx, dy = hand[0] - SH[0], hand[1] - SH[1]; d = min(UPPER + FORE - 1e-3, math.hypot(dx, dy))
    a = math.acos((UPPER ** 2 + d ** 2 - FORE ** 2) / (2 * UPPER * d)); base = math.atan2(dy, dx)
    sh = base + a; el = sh - (math.pi - math.acos((UPPER ** 2 + FORE ** 2 - d ** 2) / (2 * UPPER * FORE)))
    return math.degrees(sh), math.degrees(el)

def pose(t):
    yaw, hand, fing, holding = target(t)
    sh, el = joints(hand)
    return dict(yaw=yaw, shoulder=sh, elbow=el, fingers=fing, holding=holding, hand=hand)

CYCLE = 42
