"""The Assembler's craft animation, planned beat by beat (animation directive: anticipation, action, follow-through, recovery;
eased curves; weight; secondary motion; reviewed between keys). One craft, 80 ticks (4 s):
   0- 8  wind-up: the stacks give a first puff, the boiler swells a touch, the rings twitch back a few degrees before they go
   8-30  draw-in: the ingredients spiral in toward the crystal, rising, slowly at first; the rings spin up; the runes brighten
  30-34  fusion: the crystal flares and swells (1 -> 1.35 -> 1), the ingredients are gone and the result hangs over the plate;
         a second, bigger puff
  34-40  the rings, at full speed, coast down (follow-through, a little past and back); the runes fade
  33-41  the claw drops from the beam (eases out, settles 0.5 px past and back), jaws opening
  41-44  grip: the jaws snap shut on the result
  44-49  lift: up into the chamber's roof, the result swinging a little under the jaws
  49-60  carry: the carriage runs along the beam to the dome (ease in-out, overshoots 1 px), the result swinging behind (pendulum lag)
  60-66  lower into the open top of the dome, settle
  66-69  release: jaws open, the result drops the last half pixel onto the pedestal
  69-80  recover: the claw rises and runs home (ease in-out); the rings back to their slow idle turn
Idle: rings turn slowly, the crystal bobs, runes dim, a lazy puff now and then."""
import math

CYCLE = 80
def ease(t): t = min(1, max(0, t)); return t * t * (3 - 2 * t)
def ease_out_back(t, k=1.4): t = min(1, max(0, t)) - 1; return 1 + t * t * ((k + 1) * t + k)
def seg(t, a, b): return min(1.0, max(0.0, (t - a) / (b - a)))
def lerp(a, b, k): return a + (b - a) * k
HOME, DOME = 24.0, 40.0          # carriage x over the chamber and over the dome
UP, GRAB, DOME_DROP = 4.0, 13.0, 9.5   # how far the claw hangs below the beam

def pose(t):
    p = {}
    # rings: angle accumulated from speed; speed curve 1 (idle) -> 14 -> coast back
    def speed(u):
        if u < 8: return 1 - 0.8 * math.sin(math.pi * seg(u, 0, 8))          # twitch back a little
        if u < 30: return lerp(1, 14, ease(seg(u, 8, 30)) ** 1.5)
        if u < 34: return 14
        if u < 42: return lerp(14, 0.6, ease_out_back(seg(u, 34, 42), 0.8))
        return lerp(0.6, 1, seg(u, 42, 60))
    a = 0.0; u = 0.0
    while u < t: a += speed(u) * 4 * min(0.25, t - u); u += 0.25
    p['rings'] = a
    p['glow'] = lerp(0.25, 1, ease(seg(t, 8, 30))) if t < 34 else lerp(1, 0.25, ease(seg(t, 34, 44)))
    p['flare'] = 1 + 0.35 * math.sin(math.pi * seg(t, 30, 34)) if 30 <= t < 34 else 1.0
    p['bob'] = 0.4 * math.sin(t * 0.15)
    p['pull'] = ease(seg(t, 8, 30)) ** 1.3                                    # 0 = circling, 1 = in the crystal
    p['result'] = t >= 32 and t < 67
    p['puff'] = 1.0 if (0 <= t < 3 or 30 <= t < 36) else 0.0
    p['swell'] = 1 + 0.03 * math.sin(math.pi * seg(t, 0, 8))
    # claw: x along the beam, drop below the beam, jaws
    if t < 33: x, d, j = HOME, UP, 10
    elif t < 41: x = HOME; d = lerp(UP, GRAB, ease_out_back(seg(t, 33, 41), 0.6)); j = lerp(10, 34, ease(seg(t, 33, 39)))
    elif t < 44: x = HOME; d = GRAB; k = seg(t, 41, 44); j = lerp(34, -2, k / .7) if k < .7 else lerp(-2, 0, ease((k - .7) / .3))
    elif t < 49: x = HOME; d = lerp(GRAB, UP + 1, ease(seg(t, 44, 49))); j = 0
    elif t < 60: x = lerp(HOME, DOME, ease_out_back(seg(t, 49, 60), 0.5)); d = UP + 1; j = 0
    elif t < 66: x = DOME; d = lerp(UP + 1, DOME_DROP, ease_out_back(seg(t, 60, 66), 0.6)); j = 0
    elif t < 69: x = DOME; d = DOME_DROP; j = lerp(0, 26, ease(seg(t, 66, 69)))
    else: k = seg(t, 69, 80); x = lerp(DOME, HOME, ease(seg(t, 71, 80))); d = lerp(DOME_DROP, UP, ease(seg(t, 69, 74))); j = lerp(26, 10, k)
    p['claw_x'], p['claw_drop'], p['jaws'] = x, d, j
    # the result swinging under the jaws while carried: lags the carriage's acceleration
    def cx(u): return pose_x(u)
    p['swing'] = swing(t)
    p['on_dome'] = t >= 67 or t < 0
    return p

def pose_x(t):
    if t < 49: return HOME
    if t < 60: return lerp(HOME, DOME, ease_out_back(seg(t, 49, 60), 0.5))
    if t < 71: return DOME
    return lerp(DOME, HOME, ease(seg(t, 71, 80)))

def swing(t, dt=0.25):
    """The carried result as a damped pendulum hung from the jaws, pushed by the carriage's acceleration (degrees)."""
    if t < 44 or t >= 67: return 0.0
    th = om = 0.0; u = 44.0
    while u < t:
        acc = (pose_x(u + dt) - 2 * pose_x(u) + pose_x(u - dt)) / (dt * dt)
        om += (-0.5 * th - 0.45 * om - acc * 1.6) * dt; th += om * dt; u += dt
    return max(-22.0, min(22.0, th)) * (1 - ease(seg(t, 61, 66)))
