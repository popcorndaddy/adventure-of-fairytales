"""Builds our sounds from the CC0 library (assets-src/sound-library) with ffmpeg.
Each recipe: layers (file, speed, gain dB, delay s), then shared shaping. Speed < 1 lowers pitch and lengthens (heavier).
Output: mono 44.1 kHz OGG, peak about -3 dB, short fade at the end. Usage: python3 design.py <outdir> [names...]"""
import subprocess, sys, os
LIB = os.path.join(os.path.dirname(__file__), '..', '..', 'assets-src', 'sound-library')
I = 'kenney_impact-sounds/Audio/'; R = 'kenney_rpg-audio/Audio/'

RECIPES = {
    # the press head landing: a heavy plate hit, lowered, with a dull body thump under it
    'press_stamp_a': dict(layers=[(I+'impactPlate_heavy_000.ogg', .84, 0, 0), (I+'impactPunch_heavy_000.ogg', .75, -8, 0)], lowpass=6000, length=.7),
    'press_stamp_b': dict(layers=[(I+'impactMining_000.ogg', .9, 0, 0), (I+'impactMetal_heavy_000.ogg', .85, -4, 0)], lowpass=7000, length=.6),
    # the head lifting off again: small and quiet, under the stamp
    'press_lift_a': dict(layers=[(R+'metalLatch.ogg', .8, 0, 0)], gain=-10, length=.35),
    'press_lift_b': dict(layers=[(R+'metalClick.ogg', .9, 0, 0)], gain=-8, length=.45),
    # the crate lid popping open when something is delivered
    'crate_lid_open_a': dict(layers=[(R+'creak3.ogg', 1.0, 0, 0), (I+'impactWood_light_000.ogg', 1.0, -6, .05)], gain=-4, length=.4),
    'crate_lid_open_b': dict(layers=[(R+'doorOpen_1.ogg', 1.1, 0, 0)], gain=-6, length=.45),
    # the lid settling shut
    'crate_lid_close_a': dict(layers=[(I+'impactWood_medium_000.ogg', .9, 0, 0)], gain=-5, length=.4),
    'crate_lid_close_b': dict(layers=[(R+'doorClose_2.ogg', 1.0, 0, 0)], gain=-6, length=.4),
    # the Moonsilver Tuning Fork ringing as it tunes a crate
    'fork_tune_a': dict(layers=[(I+'impactBell_heavy_002.ogg', 1.5, 0, 0)], highpass=400, length=.9),
    'fork_tune_b': dict(layers=[(I+'impactBell_heavy_000.ogg', 2.0, 0, 0)], highpass=500, echo='0.8:0.75:90|180|300:0.45|0.3|0.18', pad=1.0, length=1.6),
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
