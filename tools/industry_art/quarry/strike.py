"""One floating pickaxe (the real pickaxe the Quarry was given, here a diamond one) mining one block of iron ore, planned beat by beat (docs/animation-directive.md), rendered from the real model
files with zview. 20 ticks a second; a strike is 16 ticks and it takes three:
  0-6    wind-up: the pick rises a little and swings back to -55 degrees (eased in and out): anticipation
  6-8    the strike: it whips forward to +65 degrees and drops 4 px (eased in, fast): action
  8      impact: a pale flash where it lands, the crack in the block grows, a one-pixel shake
  8-10   recoil: it bounces back to +50 (eased out): follow-through
  10-16  recovery: it settles back to upright and rises to where it began (eased in and out)
  40     the third strike's impact breaks the block at once (no fourth wind-up): a burst of light, the drop (raw iron) pops up
  40-56  the drop twirls up into the column of light in a purple mist while the pick lifts away toward the next block
How many strikes a block takes comes from its hardness and the pickaxe (QuarryRules.strikes): about 3 for stone with a diamond
pickaxe, 4 for deepslate, 17 for obsidian; bedrock and other unbreakable blocks stop that column.
The motion functions here are what the renderer uses (QuarryMotion in the mod).
    python3 strike.py <assets dir written by machine.py> <out dir>"""
import math, os, sys
import numpy as np
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H)
import zview as Z
from PIL import Image
from preview import Shot, PICK, scale
from scene import cube, CUBES
OUT = sys.argv[2]
def clamp(k): return max(0.0, min(1.0, k))
def smooth(k): k = clamp(k); return k * k * (3 - 2 * k)
def ease_in(k): k = clamp(k); return k * k * k
def ease_out(k): k = clamp(k); return 1 - (1 - k) ** 3
def seg(t, a, b): return clamp((t - a) / (b - a))

def strike(t):
    """Within one 16-tick strike: (tilt degrees, rise px, shake px)."""
    if t < 6: k = smooth(t / 6); return -55 * k, 2 * k, 0
    if t < 8: k = ease_in((t - 6) / 2); return -55 + 120 * k, 2 - 6 * k, 0
    if t < 10: k = ease_out((t - 8) / 2); return 65 - 15 * k, -4 + .5 * k, (1 if t < 8.6 else 0)
    k = smooth((t - 10) / 6); return 50 * (1 - k), -3.5 + 3.5 * k, 0

SIZE = 16.0
YAW = 180.0                                         # the pickaxe's plane faces the camera, so the swing reads as it plays
def axes(tilt, yaw=YAW):
    roll = -tilt; a, r = math.radians(yaw), math.radians(roll)
    right = np.array([math.cos(a), 0, -math.sin(a)]); up = np.array([0, 1, 0.])
    rr = right * math.cos(r) + up * math.sin(r); uu = -right * math.sin(r) + up * math.cos(r)
    grip = rr * (-.31 * SIZE) + uu * (-.41 * SIZE)                    # handle end (bottom left of the sprite), from its centre
    tip = rr * (.375 * SIZE) + uu * (-.16 * SIZE)                     # the head's right point
    return roll, grip, tip
def swing(sh, pivot, tilt, yaw=YAW):
    """The pickaxe swung in its own plane about the end of its handle; tilt + brings the head's point down and forward."""
    roll, grip, tip = axes(tilt, yaw)
    c = np.asarray(pivot, float) - grip
    sh.item(c, SIZE, PICK, yaw=yaw, roll=roll); sh.halo(c, 6, peak=50)
_, g, tp = axes(65)
PIVOT = np.array([8, 16.3, 8]) - (tp - g) - np.array([0, -4, 0])   # where the handle's end sits so the point lands mid-block
STRIKES = 3; BREAK = 16 * (STRIKES - 1) + 8

def frame(t):
    sh = Shot((460, 440), 10, (8, 22, 8), yaw=0, pitch=12); S = sh.S
    broken = t >= BREAK
    S.model(cube('stone', 'minecraft:block/stone'), CUBES, move=Z.shift(-16, 0, 0)); S.model(cube('stone', 'minecraft:block/stone'), CUBES, move=Z.shift(0, 0, 16))
    if not broken:
        S.model(cube('iron_ore', 'minecraft:block/iron_ore'), CUBES)
        hits = min(STRIKES - 1, int(t // 16) + (1 if t % 16 >= 8 else 0))
        if hits: S.model(cube(f'crack{hits}', f'minecraft:block/destroy_stage_{ {1: 3, 2: 7}[hits] }'), CUBES, move=scale(1.004))
    else: S.model(cube('stone', 'minecraft:block/stone'), CUBES, move=Z.shift(0, -16, 0))
    if t < BREAK:
        tilt, rise, shake = strike(t % 16)
        swing(sh, (PIVOT[0] + shake, PIVOT[1] + rise, PIVOT[2]), tilt)
        if 8 <= t % 16 < 11 and t < BREAK: sh.halo((8, 16.5, 8), 6 + 3 * (1 - (t % 16 - 8) / 3), (255, 236, 200), int(220 * (1 - (t % 16 - 8) / 3)))
    else:
        k = seg(t, BREAK, BREAK + 16); tilt = 65 - 15 * ease_out(seg(t, BREAK, BREAK + 2))     # the follow-through, then it lifts away
        if t >= BREAK + 2: tilt = 50 * (1 - smooth(seg(t, BREAK + 2, BREAK + 16)))
        swing(sh, (PIVOT[0] - 8 * smooth(k), PIVOT[1] - 4 + 16 * smooth(k), PIVOT[2]), tilt)
        if t < BREAK + 6: sh.halo((8, 8, 8), 12 * (1 - seg(t, BREAK, BREAK + 6)) + 4, (226, 208, 255), int(230 * (1 - seg(t, BREAK, BREAK + 6))))
        c = (8 + math.sin(t * .4) * 1.5, 4 + 18 * ease_out(seg(t, BREAK, BREAK + 8)) + 14 * smooth(seg(t, BREAK + 8, BREAK + 16)), 8)
        sh.item(c, 8.4, '/tmp/vanilla/tex/item/raw_iron.png', yaw=25 * math.sin(t * .3), roll=(t - BREAK) * 14)
        sh.halo(c, 8, (176, 120, 255), 150)
        for m in range(4): sh.halo((c[0] + 1.5 * math.sin(t * .5 + m), c[1] - 3 - m * 2.4, c[2]), 3.2 + m * .4, (170, 120, 250), 160 - m * 34)
        if t >= BREAK + 4: sh.beam((8, 2, 8), (8, 60, 8), 2.4 * smooth(seg(t, BREAK + 4, BREAK + 8)) + .01, peak=120)
    return sh.image()

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    frames = [frame(t) for t in np.arange(0, BREAK + 20, 1.0)]
    frames[0].save(OUT + '/ch14_pick_strike.gif', save_all=True, append_images=frames[1:], duration=50, loop=0)
    beats = [(5, 'Wind-up'), (7.6, 'Strike'), (8.2, 'Impact'), (12, 'Recover'), (BREAK + .2, '3rd hit breaks it'), (BREAK + 12, 'Drop twirls up')]
    strip = Image.new('RGB', (len(beats) * 300, 330), (139, 139, 139))
    from PIL import ImageDraw, ImageFont; d = ImageDraw.Draw(strip); f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 18)
    for i, (t, name) in enumerate(beats):
        strip.paste(frame(t).resize((300, 300)), (i * 300, 0)); d.text((i * 300 + 12, 303), f'{name} (tick {t:g})', fill=(255, 255, 255), font=f)
    strip.save(OUT + '/ch14_pick_strike_beats.png')
