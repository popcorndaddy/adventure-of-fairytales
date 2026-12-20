"""The strike, planned beat by beat (docs/animation-directive.md). One source for the numbers: the preview GIF uses it
now, and the game's renderer will use the same values (ticks; 1 tick = 1/20 s).

Beat sheet for one strike (t = ticks since the hammer landed):
  t=0      IMPACT   the metal squashes (height x0.72, width x1.06); the anvil and metal drop 0.3 px; a white-hot flash
                    covers the contact point; sparks burst from it.
  t=0-2    REBOUND  the metal springs back past its rest height (x1.08); the flash fades fast (ease-out).
  t=0-4    WORK     the metal eases from its old shape to the next flattening step (no pop).
  t=2-6    SETTLE   the overshoot settles to rest; the anvil rises back (ease-out).
  t=0-16   SPARKS   each spark jumps a hand's width up and out (well inside the block), slows, falls, cools
                    white -> yellow -> orange -> red; one that lands on the bench skips once and lies there cooling.
On the beat the same, bigger: twice the sparks, flying higher, a warmer flash, and the forge flares and puffs embers
from the chimney. Between strikes the forge glows brighter for 4 ticks every 16 (the beat you strike on).
The metal glows hot orange when it's laid down and cools a little with every strike (heat 1.0 at the ingot,
0.2 less per flattening step, so the plate's own texture shows through by the last strike), so progress shows in its colour as well as its shape.
The last strike also throws the finished plate up off the anvil in an arc (it lands as a dropped item).
"""
import math, random

BEAT = 16                       # ticks between beats (0.8 s)
GLOW_TICKS = 4

def ease_out(k): return 1 - (1 - k) ** 2
def clamp(v, a=0.0, b=1.0): return max(a, min(b, v))

def squash(t):
    """Height multiplier of the metal t ticks after a strike (1 at rest)."""
    if t < 0: return 1.0
    if t < 1: return 0.72
    if t < 3: return 0.72 + (1.08 - 0.72) * ease_out((t - 1) / 2)
    if t < 7: return 1.08 - 0.08 * ease_out((t - 3) / 4)
    return 1.0

def drop(t):
    """How far (px) the anvil and metal sit below rest after a strike."""
    if t < 0: return 0.0
    return 0.3 * (1 - ease_out(clamp(t / 3)))

def flash(t, beat):
    """Flash brightness 0..1."""
    if t < 0: return 0.0
    return (1.0 if beat else 0.75) * (1 - ease_out(clamp(t / (3 if beat else 2))))

def work(t):
    """0..1 from the old flattening step to the next."""
    return ease_out(clamp(t / 4))

def glow(tick):
    """Forge glow 0..1 for the beat cue."""
    k = tick % BEAT
    return 1 - ease_out(k / GLOW_TICKS) if k < GLOW_TICKS else 0.0

class Spark:
    __slots__ = ('x', 'y', 'z', 'vx', 'vy', 'vz', 'age', 'life', 'px', 'py', 'pz', 'bounced')
    def __init__(s, x, y, z, rng, beat):
        a = rng.uniform(0, 2 * math.pi); h = rng.uniform(0.015, 0.06) * (1.3 if beat else 1)
        s.x, s.y, s.z = x, y, z; s.px, s.py, s.pz = x, y, z
        s.vx, s.vz = math.cos(a) * h, math.sin(a) * h
        s.vy = rng.uniform(0.04, 0.1) * (1.35 if beat else 1)
        s.age, s.life, s.bounced = 0, rng.randint(8, 16), False
    def step(s, floor):
        s.px, s.py, s.pz = s.x, s.y, s.z
        s.x += s.vx; s.y += s.vy; s.z += s.vz
        s.vx *= 0.9; s.vz *= 0.9; s.vy = s.vy * 0.95 - 0.012
        if s.y < floor and s.vy < 0:                       # landed on the bench: a short skip, then it lies there cooling
            s.y = floor
            if not s.bounced: s.vy *= -0.3; s.bounced = True
            else: s.vx = s.vz = s.vy = 0.0
        s.age += 1
    def colour(s):
        k = s.age / s.life
        stops = [(0.0, (255, 250, 220)), (0.25, (255, 214, 110)), (0.55, (255, 150, 50)), (1.0, (180, 50, 20))]
        for (k0, c0), (k1, c1) in zip(stops, stops[1:]):
            if k <= k1:
                f = (k - k0) / (k1 - k0); return tuple(int(c0[i] + (c1[i] - c0[i]) * f) for i in range(3))
        return stops[-1][1]

def burst(rng, centre, beat):
    n = 18 if beat else 9
    cx, cy, cz = centre
    return [Spark(cx + rng.uniform(-2, 2) / 16, cy, cz + rng.uniform(-1.5, 1.5) / 16, rng, beat) for _ in range(n)]
