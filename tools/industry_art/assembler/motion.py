"""The Assembler's craft, planned beat by beat (animation directive). No claw (owner, 20 Dec 20:07: too sci-fi); the finished
item moves to the dome by purple rune magic. One craft, 80 ticks (4 s):
   0- 8  wind-up: a first puff from the stacks, the boiler swells a touch, the rings twitch back a few degrees
   8-30  draw-in: the ingredients spiral in toward the crystal, rising, slow at first; the rings spin up; the runes brighten
  30-34  done: the crystal flashes purple and swells (1 -> 1.35 -> 1); the ingredients are gone, the item hangs over the plate
  32-46  a purple swirl gathers round the item (spiral arms winding in, ease in); the item spins faster and shrinks, gone at 46
  34-48  the rings coast down from full speed (a little past and back); the runes fade
  44-52  in the dome a matching swirl opens (arms unwinding outward)
  50-58  the item grows back inside it (overshoots 1.1, settles), turning slowly
  56-70  the swirl fades out, the last sparks drifting up
Idle: rings turn slowly, the crystal bobs, runes dim, a lazy puff now and then."""
import math
CYCLE = 80
def ease(t): t = min(1, max(0, t)); return t * t * (3 - 2 * t)
def ease_out_back(t, k=1.4): t = min(1, max(0, t)) - 1; return 1 + t * t * ((k + 1) * t + k)
def seg(t, a, b): return min(1.0, max(0.0, (t - a) / (b - a)))
def lerp(a, b, k): return a + (b - a) * k

def speed(u):
    if u < 8: return 1 - 0.8 * math.sin(math.pi * seg(u, 0, 8))
    if u < 30: return lerp(1, 14, ease(seg(u, 8, 30)) ** 1.5)
    if u < 34: return 14
    if u < 48: return lerp(14, 0.6, ease_out_back(seg(u, 34, 48), 0.8))
    return lerp(0.6, 1, seg(u, 48, 64))

def pose(t):
    p = {}
    a = 0.0; u = 0.0
    while u < t: a += speed(u) * 4 * min(0.25, t - u); u += 0.25
    p['rings'] = a
    p['glow'] = lerp(0.25, 1, ease(seg(t, 8, 30))) if t < 34 else lerp(1, 0.25, ease(seg(t, 34, 48)))
    p['flare'] = 1 + 0.35 * math.sin(math.pi * seg(t, 30, 34)) if 30 <= t < 34 else 1.0
    p['flash'] = math.sin(math.pi * seg(t, 30, 36)) if 30 <= t < 36 else 0.0
    p['bob'] = 0.4 * math.sin(t * 0.15)
    p['pull'] = ease(seg(t, 8, 30)) ** 1.3
    p['puff'] = 30 <= t < 36 or t < 3
    p['swell'] = 1 + 0.03 * math.sin(math.pi * seg(t, 0, 8))
    # the item over the plate, then gone; then in the dome
    p['here'] = 1 - ease(seg(t, 38, 46)) if 31 <= t < 46 else 0.0          # its size over the plate
    p['here_spin'] = 40 * (t - 31) + 400 * ease(seg(t, 36, 46)) ** 2
    p['there'] = ease_out_back(seg(t, 50, 58), 1.2) if t >= 50 else 0.0     # its size in the dome
    p['there_spin'] = 25 * (t - 50) if t >= 50 else 0
    # swirls: strength 0..1 and how wound in (1 = tight)
    p['swirl_here'] = ease(seg(t, 32, 38)) * (1 - ease(seg(t, 46, 52))) if 32 <= t < 52 else 0.0
    p['wind_here'] = ease(seg(t, 32, 46))
    p['swirl_there'] = ease(seg(t, 44, 50)) * (1 - ease(seg(t, 56, 70))) if 44 <= t < 70 else 0.0
    p['wind_there'] = 1 - ease(seg(t, 44, 58))
    return p

# Repeats and sending home (owner, 20 Dec: "faster after the first", "show, then send to storage"); these mirror
# industry-mod/src/com/aof/industry/anim/AssemblerMotion.java, which is what the game plays.
REPEAT, SEND = 20, 30
def pose_repeat(t, rings_at):
    p = {'rings': rings_at, 'glow': 0.9, 'bob': 0.4 * math.sin(t * 0.15), 'swell': 1}
    p['flash'] = math.sin(math.pi * seg(t, 8, 11)) if 8 <= t < 11 else 0.0
    p['flare'] = 1 + 0.25 * math.sin(math.pi * seg(t, 8, 11)) if 8 <= t < 11 else 1.0
    p['pull'] = ease(seg(t, 0, 8)) if t < 8 else 0.0
    p['puff'] = 8 <= t < 9
    p['here'] = 1 - ease(seg(t, 10, 13)) if 8 <= t < 13 else 0.0; p['here_spin'] = 60 * (t - 8)
    p['there'] = ease_out_back(seg(t, 14, 18), 1.2) if t >= 14 else 0.0; p['there_spin'] = 25 * (t - 14) if t >= 14 else 0
    p['swirl_here'] = ease(seg(t, 9, 11)) * (1 - ease(seg(t, 13, 15))) if 9 <= t < 15 else 0.0; p['wind_here'] = ease(seg(t, 9, 13))
    p['swirl_there'] = ease(seg(t, 12, 14)) * (1 - ease(seg(t, 16, 20))) if 12 <= t < 20 else 0.0; p['wind_there'] = 1 - ease(seg(t, 12, 18))
    return p
def send_speed(t): return lerp(10, 1, ease_out_back(seg(t, 0, 20), 0.8))
def pose_send(t, rings_at):
    p = {'rings': rings_at, 'glow': lerp(0.9, 0.25, ease(seg(t, 0, 20))), 'bob': 0.4 * math.sin(t * 0.15), 'swell': 1, 'flash': 0.0, 'flare': 1.0,
         'pull': 0.0, 'puff': False, 'here': 0.0, 'here_spin': 0, 'there': 0.0, 'there_spin': 0, 'swirl_here': 0.0, 'wind_here': 0}
    p['swirl_there'] = ease(seg(t, 0, 6)) * (1 - ease(seg(t, 22, 30))); p['wind_there'] = ease(seg(t, 4, 22))
    p['stack'] = 1 - ease(seg(t, 4, 22))
    return p
