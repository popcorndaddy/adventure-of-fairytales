"""Builds our sounds from the CC0 library (assets-src/sound-library) with ffmpeg.
Each recipe: layers (file, speed, gain dB, delay s), then shared shaping. Speed < 1 lowers pitch and lengthens (heavier).
Output: mono 44.1 kHz OGG, peak about -3 dB, short fade at the end. Usage: python3 design.py <outdir> [names...]"""
import subprocess, sys, os
LIB = os.path.join(os.path.dirname(__file__), '..', '..', 'assets-src', 'sound-library')
I = 'kenney_impact-sounds/Audio/'; R = 'kenney_rpg-audio/Audio/'

RECIPES = {
    # all approved by the owner, 13 Dec
    # the press head landing: a pick striking ore, lowered, with a sharper metal edge (was option B)
    'press_stamp': dict(layers=[(I+'impactMining_000.ogg', .9, 0, 0), (I+'impactMetal_heavy_000.ogg', .85, -4, 0)], lowpass=7000, length=.6),
    # the Moonsilver Tuning Fork tuning a crate: a high ring that hangs in the air (was option B)
    'fork_tune': dict(layers=[(I+'impactBell_heavy_000.ogg', 2.0, 0, 0)], highpass=500, echo='0.8:0.75:90|180|300:0.45|0.3|0.18', pad=1.0, length=1.6),

    # the press head lifting again, quiet, just after the landing (round 2, option C)
    'press_lift': dict(layers=[(R+'drawKnife3.ogg', .6, 0, 0)], lowpass=5000, gain=-10, length=.55),
    # the crate lid opening when something is delivered: a click, then a spring-loaded metal lid (round 2, option D)
    'crate_lid_open': dict(layers=[(R+'metalClick.ogg', .8, 0, 0), (I+'impactPlate_light_000.ogg', .9, -6, .1)], gain=-4, length=.55),
    # the lid shutting: a metal clunk, then a latch locks (round 2, option C)
    'crate_lid_close': dict(layers=[(I+'impactPlate_medium_002.ogg', .85, 0, 0), (R+'metalLatch.ogg', .9, -4, .08)], gain=-4, length=.5),

    # Chapter 1, the Artificer's Anvil (19 Dec, waiting for the owner): a strike, a strike on the beat, the beat, the plate
    # a hammer on hot iron: a heavy metal hit with a low ring underneath
    'anvil_strike': dict(layers=[(I+'impactMetal_heavy_001.ogg', .92, 0, 0), (I+'impactBell_heavy_001.ogg', .55, -12, 0)], lowpass=9000, length=.9),
    # on the beat: the same hit, brighter, and the anvil rings out
    'anvil_strike_beat': dict(layers=[(I+'impactMetal_heavy_002.ogg', 1.0, 0, 0), (I+'impactBell_heavy_002.ogg', .78, -4, 0)],
                              echo='0.8:0.6:70|150:0.3|0.15', pad=.6, length=1.4),
    # the beat: a coal crackling, quiet
    'anvil_beat': dict(layers=[(I+'impactWood_light_002.ogg', 1.9, 0, 0)], highpass=900, gain=-14, length=.25),
    # the finished plate flipping off the anvil
    'anvil_done': dict(layers=[(I+'impactPlate_light_001.ogg', 1.1, 0, 0), (R+'metalClick.ogg', 1.2, -6, .05)], gain=-3, length=.5),
}

def build(name, out):
    r = RECIPES[name]
    args, parts = ['ffmpeg', '-loglevel', 'error', '-y'], []
    for i, (f, speed, db, delay) in enumerate(r['layers']):
        args += ['-i', os.path.join(LIB, f)]
        parts.append(f"[{i}:a]aformat=channel_layouts=mono,asetrate=44100*{speed},aresample=44100,volume={db}dB,adelay={int(delay*1000)}[l{i}]")
    n = len(r['layers'])
    chain = ''.join(f'[l{i}]' for i in range(n)) + (f'amix=inputs={n}:normalize=0' if n > 1 else 'anull')
    if r.get('lowpass'): chain += f",lowpass=f={r['lowpass']}"
    if r.get('highpass'): chain += f",highpass=f={r['highpass']}"
    if r.get('pad'): chain += f",apad=pad_dur={r['pad']}"     # room for the ring to decay
    if r.get('echo'): chain += f",aecho={r['echo']}"
    L = r['length']
    chain += f",atrim=0:{L},afade=t=out:st={max(0, L - .15):.3f}:d=0.15[o]"
    wav = out + '.tmp.wav'
    subprocess.run(args + ['-filter_complex', ';'.join(parts) + ';' + chain, '-map', '[o]', '-ac', '1', '-ar', '44100', wav], check=True)
    # peak-normalise to -3 dB, then the recipe's own gain (quieter sounds sit under louder ones)
    det = subprocess.run(['ffmpeg', '-hide_banner', '-i', wav, '-af', 'volumedetect', '-f', 'null', '-'], capture_output=True, text=True).stderr
    peak = float(det.split('max_volume:')[1].split('dB')[0])
    gain = -3 - peak + r.get('gain', 0)
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', wav, '-af', f'volume={gain:.2f}dB', '-ac', '1', '-ar', '44100',
                    '-c:a', 'libvorbis', '-q:a', '5', out], check=True)
    os.remove(wav)

if __name__ == '__main__':
    outdir = sys.argv[1]; os.makedirs(outdir, exist_ok=True)
    for n in sys.argv[2:] or RECIPES:
        build(n, os.path.join(outdir, n + '.ogg'))
        print(n)
