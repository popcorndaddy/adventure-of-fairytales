"""Preview of a batch: the first craft (approved), three quick repeats, then the dome's stack sent home to storage.
PALETTE=medieval python3 sequence.py <assets> <vanilla textures> <out dir> (same arguments as anim.py)"""
import os, sys, math
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H)
import anim, motion as MO
def run(out):
    frames, ang, tl = [], 0.0, []
    for t in range(MO.CYCLE): tl.append(('first', t))
    for r in range(3):
        for t in range(MO.REPEAT): tl.append(('repeat', t, r))
    for t in range(MO.SEND): tl.append(('send', t))
    labels = []
    for n, step in enumerate(tl):
        kind, t = step[0], step[1]
        if kind == 'first':
            p = MO.pose(t); ang = p['rings']; stack = 0; lab = f"first craft  tick {t}"
        elif kind == 'repeat':
            ang += 10 * 4 * 0.25 * 4; p = MO.pose_repeat(t, ang); stack = 1 + step[2] + (0 if p['there'] > 0 else 0); lab = f"repeat {step[2] + 1}  tick {t}"
            if p['there'] > 0: stack = 1 + step[2]
        else:
            ang += MO.send_speed(t) * 4 * 0.25 * 4; p = MO.pose_send(t, ang); stack = 4; lab = f"send to storage  tick {t}"
        im = anim.frame(n, 12, (1000, 660), (24, 17, 8), 24, 16, p=p, stack=stack).convert('RGB')
        d = ImageDraw.Draw(im); d.text((12, 10), lab, fill=(25, 25, 25))
        if stack and p.get('stack', 1) > 0: d.text((12, 26), f"dome: {stack} made", fill=(25, 25, 25))
        frames.append(im)
    q = [f.quantize(200) for f in frames]
    q[0].save(out + '/assembler_batch.gif', save_all=True, append_images=q[1:], duration=50, loop=0)
    print(len(frames), "frames")
if __name__ == '__main__': run(sys.argv[3])
