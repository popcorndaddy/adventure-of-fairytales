"""Smooth preview video of a flowing skin: blends between neighbouring glow frames for every video frame, exactly as the
game does each render frame. python3 flow_video.py <model> <base> <glow prefix> <frames> <seconds per loop> <out.mp4> [bg r,g,b]"""
import sys, subprocess
import numpy as np
from PIL import Image
from tbl_render import render

def video(model, base, prefix, frames, loop_s, out, bg=(22, 24, 34), fps=30, yaw=200, pitch=22):
    G = [np.asarray(Image.open(f'{prefix}_{f}.png').convert('RGBA')).astype(np.float32) for f in range(frames)]
    n = int(loop_s * fps); box = None; raw = []
    for i in range(n):
        x = i / n * frames; f = int(x); t = x - f
        a = G[f] * (1 - t) + G[(f + 1) % frames] * t
        Image.fromarray(a.astype(np.uint8)).save('/tmp/_v.png')
        im = render(model, base, yaw, pitch, size=(1280, 880), glow_path='/tmp/_v.png')
        if box is None:
            bb = im.getbbox(); box = (max(0, bb[0] - 20) // 2 * 2, max(0, bb[1] - 20) // 2 * 2, min(im.width, bb[2] + 20) // 2 * 2, min(im.height, bb[3] + 20) // 2 * 2)
        px = np.asarray(im.crop(box)).astype(np.float32); m = px[..., 3:4] / 255
        raw.append((np.array(bg, np.float32) * (1 - m) + px[..., :3] * m).astype(np.uint8).tobytes())
    w, h = box[2] - box[0], box[3] - box[1]
    p = subprocess.Popen(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{w}x{h}', '-r', str(fps), '-i', '-',
                          '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '18', '-pix_fmt', 'yuv420p', out], stdin=subprocess.PIPE)
    for r in raw * 2: p.stdin.write(r)                     # two loops
    p.stdin.close(); p.wait()

if __name__ == '__main__':
    a = sys.argv
    video(a[1], a[2], a[3], int(a[4]), float(a[5]), a[6], tuple(int(v) for v in a[7].split(',')) if len(a) > 7 else (22, 24, 34))
