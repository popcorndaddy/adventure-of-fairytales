"""Simulates the Comb Wind Chime (decor/work/WindChimeBlockEntity + Wind) for 20 minutes of game time and counts the
clinks a minute on a calm day, in rain and in a thunderstorm, so its numbers are tuned, not guessed.
    python3 chime_sim.py"""
import math
L = [5, 7, 6, 8, 6]; K, F1, RA, RS = 0.013, 0.13, 0.15, 0.02
def wind(t, rain, th):
    base = 0.32 + 0.18 * math.sin(t / 913 + 0.4) + 0.08 * math.sin(t / 311 + 2.1)
    g = max(0, math.sin(t / 41 + 0.9) * math.sin(t / 157 + 1.7)); s = base + 0.22 * g * g
    if rain: s *= 1.5
    if th: s = 0.8 + 0.2 * abs(math.sin(t / 23)) + 0.25 * g
    return max(0, min(1, s))
for name, cond in (("calm", (False, False)), ("rain", (True, False)), ("storm", (True, True))):
    ang = [0] * 5; sp = [0] * 5; rang = [0] * 5; rings = 0; T = 24000
    for t in range(T):
        w = wind(t, *cond)
        for i in range(5):
            pull = 0.32 / L[i]; noise = math.sin(t * F1 + i * 2.1) * 0.6 + math.sin(t * 0.051 + i * 4.7) * 0.4
            f = w * K * (0.3 + noise); b = abs(ang[i])
            for _ in range(4):
                a = -pull * math.sin(ang[i]) - 0.02 * sp[i] + f; sp[i] += a * 0.25; ang[i] += sp[i] * 0.25
            if rang[i] > 0: rang[i] -= 1
            if rang[i] == 0 and b < RA and abs(ang[i]) >= RA and abs(sp[i]) > RS: rang[i] = 8; rings += 1
    print(f"{name}: {rings / (T / 1200):.1f} clinks a minute")
