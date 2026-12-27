"""AOF Weather sounds, made from filtered noise (no recordings borrowed): seamless loops for wind, blizzard, sandstorm and
tornado, and three one-shot gusts. Run: python3 sounds.py <out dir> (writes .ogg via ffmpeg)."""
import os, subprocess, sys
import numpy as np
from scipy.signal import butter, sosfilt, sosfiltfilt

SR = 44100
rng = np.random.default_rng(1226)

def band(x, lo, hi, order=2):
    return sosfiltfilt(butter(order, [lo, hi], 'bandpass', fs=SR, output='sos'), x)
def low(x, f, order=2): return sosfiltfilt(butter(order, f, 'lowpass', fs=SR, output='sos'), x)
def smooth_env(n, rate, depth, seed):
    """Slow random swells (rate in Hz), 1 +- depth."""
    r = np.random.default_rng(seed)
    pts = int(n / SR * rate) + 5
    k = r.uniform(-1, 1, pts)
    x = np.linspace(0, pts - 3.0001, n)
    i = x.astype(int); t = x - i
    # cubic (Catmull-Rom) through random points: smooth, never stepped
    p0, p1, p2, p3 = k[i], k[i + 1], k[i + 2], k[i + 3]
    v = .5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (-p0 + 3 * p1 - 3 * p2 + p3) * t ** 3)
    return 1 + depth * v
def whistle(n, f0, spread, seed, q=40):
    """A resonant whistle whose pitch wanders: wind over edges."""
    r = np.random.default_rng(seed)
    noise = r.standard_normal(n)
    out = np.zeros(n); block = 2048
    pitch = f0 * smooth_env(n, .15, spread, seed + 1)
    for s in range(0, n, block):
        f = float(np.mean(pitch[s:s + block]))
        lo, hi = f * (1 - 1 / q), f * (1 + 1 / q)
        seg = noise[max(0, s - block):s + block * 2]
        y = sosfilt(butter(2, [lo, hi], 'bandpass', fs=SR, output='sos'), seg)
        off = s - max(0, s - block)
        out[s:s + block] = y[off:off + min(block, n - s)]
    return out
def loopable(x, fade_s=2.0):
    f = int(fade_s * SR)
    head, tail = x[:f], x[-f:]
    w = np.linspace(0, 1, f)
    y = x[f:].copy()
    y[-f:] = tail * (1 - w) + head * w          # the end flows back into the start
    return y
def norm(x, peak=.7): return x / (np.max(np.abs(x)) + 1e-9) * peak
def write(path, x):
    pcm = (np.clip(x, -1, 1) * 32767).astype('<i2').tobytes()
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 's16le', '-ar', str(SR), '-ac', '1', '-i', '-', '-c:a', 'libvorbis', '-q:a', '4', path], input=pcm, check=True)

def wind(sec=24):
    n = SR * sec
    w = rng.standard_normal(n)
    body = band(w, 120, 900) * smooth_env(n, .25, .55, 11)
    air = band(w, 900, 3500) * .35 * smooth_env(n, .4, .7, 12)
    wh = whistle(n, 520, .35, 13) * .5 * np.clip(smooth_env(n, .12, 1.2, 14) - .8, 0, None)
    return norm(loopable(body + air + wh), .6)
def blizzard(sec=24):
    n = SR * sec
    w = rng.standard_normal(n)
    hiss = band(w, 1500, 8000) * .55 * smooth_env(n, .5, .5, 21)
    body = band(w, 150, 1200) * smooth_env(n, .3, .6, 22)
    howl = (whistle(n, 380, .45, 23) + .6 * whistle(n, 610, .4, 24)) * .9 * np.clip(smooth_env(n, .1, 1.1, 25) - .6, 0, None)
    return norm(loopable(hiss + body + howl), .65)
def sandstorm(sec=24):
    n = SR * sec
    w = rng.standard_normal(n)
    hiss = band(w, 2000, 9000) * smooth_env(n, .6, .4, 31)
    grit = band(rng.standard_normal(n) * (rng.random(n) < .004) * 6, 2500, 7000) * .6     # grains striking
    body = band(w, 200, 1400) * .7 * smooth_env(n, .3, .5, 32)
    return norm(loopable(hiss + grit + body), .6)
def tornado(sec=20):
    n = SR * sec
    w = rng.standard_normal(n)
    rumble = low(np.cumsum(w) / 300, 140, 4) * smooth_env(n, .35, .3, 41)        # deep freight-train rumble
    roar = band(w, 180, 900) * .8 * smooth_env(n, .5, .35, 42)
    hiss = band(w, 1200, 5000) * .25
    return norm(loopable(norm(rumble, 1) + roar + hiss), .75)
def gust(seed, sec=3.0):
    r = np.random.default_rng(seed)
    n = int(SR * sec)
    t = np.linspace(0, 1, n)
    env = np.sin(np.pi * t ** .7) ** 2                                         # swells in, falls away slower
    w = r.standard_normal(n)
    sweep = np.zeros(n); block = 2048
    for s in range(0, n, block):                                               # a whoosh: the band rises then falls
        c = 300 + 900 * np.sin(np.pi * min(1, s / n))
        seg = w[max(0, s - block):s + block * 2]
        y = sosfilt(butter(2, [c * .5, c * 2.2], 'bandpass', fs=SR, output='sos'), seg)
        off = s - max(0, s - block); sweep[s:s + block] = y[off:off + min(block, n - s)]
    return norm(sweep * env, .7)

if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    write(f'{out}/wind.ogg', wind()); write(f'{out}/blizzard.ogg', blizzard())
    write(f'{out}/sandstorm.ogg', sandstorm()); write(f'{out}/tornado.ogg', tornado())
    for i in (1, 2, 3): write(f'{out}/gust{i}.ogg', gust(100 + i, 2.6 + i * .3))
