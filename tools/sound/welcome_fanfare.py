"""The first-join fanfare for "Welcome to Fairytale": a short orchestral entrance in D major.

Scored here note by note and played with the Fluid R3 General MIDI instruments (Frank Wen, CC BY 3.0), as
pre-rendered per-note samples from github.com/gleitz/midi-js-soundfonts. The samples are downloaded into a cache
outside the repo; only the finished OGG is committed.

Shape (seconds): 0-2.2 a harp run and a rising horn call over a choir and string swell, a reverse cymbal and a
timpani pickup; 2.2 the full orchestra lands on D major; 3.6 a short G major lift; 4.3 back home to D, held and
fading under a long hall reverb; a celesta sparkle on top. Stereo, so Minecraft plays it at the listener and it
moves with the player.

Usage: python3 welcome_fanfare.py <out.ogg> [--wav preview.wav]"""
import os, sys, subprocess, urllib.request
import numpy as np
from scipy.signal import fftconvolve, butter, sosfilt

SR = 44100
CACHE = os.path.expanduser('~/.cache/aof_fluidr3')
URL = 'https://raw.githubusercontent.com/gleitz/midi-js-soundfonts/gh-pages/FluidR3_GM/{}-mp3/{}.mp3'
NAMES = ['C', 'Db', 'D', 'Eb', 'E', 'F', 'Gb', 'G', 'Ab', 'A', 'Bb', 'B']

def note_name(n):  # 'F#4' -> 'Gb4' (the sample set uses flats)
    sharps = {'C#': 'Db', 'D#': 'Eb', 'F#': 'Gb', 'G#': 'Ab', 'A#': 'Bb'}
    p, o = n[:-1], n[-1]
    return sharps.get(p, p) + o

_samples = {}
def sample(inst, note):
    key = (inst, note_name(note))
    if key in _samples: return _samples[key]
    os.makedirs(CACHE, exist_ok=True)
    path = os.path.join(CACHE, f'{inst}_{key[1]}.mp3')
    if not os.path.exists(path):
        urllib.request.urlretrieve(URL.format(inst, key[1]), path)
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-ac', '1', '-ar', str(SR), '-f', 'f32le', '-'],
                         capture_output=True, check=True).stdout
    a = np.frombuffer(raw, np.float32).copy()
    _samples[key] = a
    return a

LENGTH = 7.4
mix = np.zeros((2, int(SR * LENGTH)), np.float32)

def play(inst, notes, t, dur, vel=1.0, pan=0.0, attack=0.0, release=0.35):
    """Place one or more notes. dur = how long the note sounds before its release fade."""
    for n in notes if isinstance(notes, (list, tuple)) else [notes]:
        a = sample(inst, n)
        L = min(len(a), int(SR * (dur + release)))
        a = a[:L].copy()
        env = np.ones(L, np.float32)
        if attack > 0:
            k = min(L, int(SR * attack)); env[:k] = np.linspace(0, 1, k) ** 1.6
        r0 = int(SR * dur)
        if r0 < L:
            env[r0:] *= np.exp(-np.linspace(0, 6, L - r0)).astype(np.float32)
        a *= env * vel
        s = int(SR * t)
        e = min(mix.shape[1], s + L)
        g = np.array([np.cos((pan + 1) * np.pi / 4), np.sin((pan + 1) * np.pi / 4)], np.float32)[:, None]
        mix[:, s:e] += g * a[:e - s]

# ---- the build (0 - 2.2 s)
D_CHORD = ['D4', 'F#4', 'A4']
play('choir_aahs', ['D4', 'A4'], 0.0, 2.1, .55, 0, attack=1.6, release=.4)
play('string_ensemble_1', ['D3', 'A3', 'D4'], 0.0, 2.1, .6, 0, attack=1.8, release=.3)
# harp run up the D major chord, getting quicker
harp = ['D3', 'F#3', 'A3', 'D4', 'F#4', 'A4', 'D5', 'F#5', 'A5', 'D6']
t = 0.05
for i, n in enumerate(harp):
    play('orchestral_harp', n, t, 1.2, .8, -.35 + i * .07)
    t += 0.17 - i * 0.008
# reverse cymbal: its swell peaks 1.3 s into the sample, so it lands on the downbeat
play('reverse_cymbal', 'D4', 2.2 - 1.32, 1.32, .9, 0, release=.05)
# horn call: A3 - D4 - F#4 - A4, the last one leaning into the downbeat
call = [('A3', 1.15, .28), ('D4', 1.45, .28), ('F#4', 1.75, .22), ('A4', 1.98, .2)]
for n, tt, d in call:
    play('french_horn', n, tt, d, .95, -.15, release=.12)
    play('trombone', n[:-1] + str(int(n[-1]) - 1), tt, d, .5, .15, release=.12)
# timpani pickups
play('timpani', 'A2', 1.75, .3, .7, 0); play('timpani', 'A2', 1.98, .2, .8, 0)

# ---- the arrival on D (2.2 s)
T1 = 2.2
play('timpani', 'D3', T1, .8, 1.25, 0)
play('timpani', 'D2', T1, .8, .6, 0)
play('trumpet', ['A4', 'D5', 'F#5'], T1, 1.25, .8, .2, release=.25)
play('french_horn', ['D4', 'F#4', 'A4'], T1, 1.3, .9, -.2, release=.3)
play('trombone', ['D3', 'A3'], T1, 1.3, .75, .3, release=.3)
play('tuba', 'D2', T1, 1.3, .85, 0, release=.3)
play('string_ensemble_1', ['D3', 'A3', 'D4', 'F#4', 'A4', 'D5'], T1, 1.35, .75, 0, release=.3)
play('choir_aahs', ['D4', 'F#4', 'A4', 'D5'], T1, 1.35, .7, 0, release=.3)
play('tubular_bells', 'D5', T1, 1.2, .35, .4)

# ---- a short lift to G (3.6 s)
T2 = 3.6
play('trumpet', ['B4', 'D5', 'G5'], T2, .6, .7, .2, release=.15)
play('french_horn', ['D4', 'G4', 'B4'], T2, .65, .85, -.2, release=.15)
play('trombone', ['G2', 'D3'], T2, .65, .7, .3, release=.15)
play('tuba', 'G1', T2, .65, .7, 0, release=.15)
play('string_ensemble_1', ['G3', 'D4', 'G4', 'B4', 'D5'], T2, .7, .7, 0, release=.15)
play('choir_aahs', ['D4', 'G4', 'B4', 'D5'], T2, .7, .6, 0, release=.15)
play('timpani', 'G2', T2, .4, .7, 0)

# ---- home again, held and fading (4.3 s)
T3 = 4.3
play('timpani', 'D3', T3, .8, 1.0, 0)
play('trumpet', ['A4', 'D5', 'F#5', 'A5'], T3, 1.5, .75, .2, release=.9)
play('french_horn', ['D4', 'F#4', 'A4', 'D5'], T3, 1.6, .85, -.2, release=.9)
play('trombone', ['D3', 'A3'], T3, 1.6, .7, .3, release=.9)
play('tuba', 'D2', T3, 1.6, .8, 0, release=.9)
play('string_ensemble_1', ['D3', 'A3', 'D4', 'F#4', 'A4', 'D5'], T3, 1.75, .75, 0, release=1.0)
play('choir_aahs', ['D4', 'F#4', 'A4', 'D5'], T3, 1.75, .7, 0, release=1.0)
# celesta sparkle falling over the held chord
for i, n in enumerate(['D6', 'A5', 'F#5', 'D5', 'A4']):
    play('celesta', n, T3 + .35 + i * .16, .5, .35, .5 - i * .25)

# ---- a soft cymbal crash on the arrival, made from filtered noise (no cymbal in the instrument set)
rng = np.random.default_rng(7)
def crash(t, vel):
    n = int(SR * 2.4)
    noise = rng.standard_normal((2, n)).astype(np.float32)
    sos = butter(2, 3500, 'highpass', fs=SR, output='sos')
    noise = sosfilt(sos, noise, axis=1).astype(np.float32)
    env = np.exp(-np.linspace(0, 5.5, n)).astype(np.float32) * (1 - np.exp(-np.linspace(0, 60, n)))
    s = int(SR * t); e = min(mix.shape[1], s + n)
    mix[:, s:e] += (noise * env * vel)[:, :e - s]
crash(T1, .05)
crash(T3, .03)

# ---- hall reverb: decorrelated decaying noise per channel, darker in the tail
def hall(x, seconds=2.2, wet=.28):
    n = int(SR * seconds)
    out = np.empty_like(x)
    sos = butter(1, 5000, 'lowpass', fs=SR, output='sos')
    for c in range(2):
        ir = rng.standard_normal(n).astype(np.float32) * np.exp(-np.linspace(0, 7, n)).astype(np.float32)
        ir[:int(SR * .012)] = 0          # pre-delay
        ir = sosfilt(sos, ir).astype(np.float32)
        ir /= np.sqrt((ir ** 2).sum())
        out[c] = fftconvolve(x[c], ir)[:x.shape[1]]
    return x * (1 - wet) + out * wet * 1.6

out = hall(mix)
# gentle bus compression (soft knee) and peak normalise to -6 dB (owner, 27 Dec: the first one was too loud)
peak = np.abs(out).max()
out = out / peak
out = np.tanh(out * 1.4) / np.tanh(1.4)
fade = int(SR * .6)
out[:, -fade:] *= np.linspace(1, 0, fade) ** 2
out *= 10 ** (-6 / 20) / np.abs(out).max()

def write(path):
    pcm = out.T.astype(np.float32).tobytes()
    codec = ['-c:a', 'libvorbis', '-q:a', '6'] if path.endswith('.ogg') else []
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', '2', '-i', '-'] + codec + [path],
                   input=pcm, check=True)

if __name__ == '__main__':
    write(sys.argv[1])
    if '--wav' in sys.argv: write(sys.argv[sys.argv.index('--wav') + 1])
    print('wrote', sys.argv[1], f'{LENGTH:.1f} s')
