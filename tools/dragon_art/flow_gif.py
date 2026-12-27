"""GIF of a flowing glow skin on the dragon model at night: the game's frame blending, sampled 4 times per frame."""
import sys
import numpy as np
from PIL import Image
from tbl_render import render
from sheet import crop

def gif(model, base, glow_prefix, out, frames=8, sub=3, yaw=200, pitch=22, bg=(22, 24, 34), ms=110):
    imgs = [np.asarray(Image.open(f'{glow_prefix}_{f}.png').convert('RGBA')).astype(np.float32) for f in range(frames)]
    seq, box = [], None
    for i in range(frames * sub):
        f, t = divmod(i, sub); a = imgs[f] * (1 - t / sub) + imgs[(f + 1) % frames] * (t / sub)
        Image.fromarray(a.astype(np.uint8)).save('/tmp/_g.png')
        im = render(model, base, yaw, pitch, size=(1100, 760), glow_path='/tmp/_g.png')
        night = np.asarray(im).astype(np.float32); m = night[..., 3:4] / 255
        frame = Image.fromarray((np.array(bg, np.float32) * (1 - m) + night[..., :3] * m).astype(np.uint8))
        box = box or crop(im).getbbox() and im.getbbox()
        seq.append(frame.crop(box).convert('P', palette=Image.ADAPTIVE))
    seq[0].save(out, save_all=True, append_images=seq[1:], duration=ms, loop=0)

if __name__ == '__main__':
    gif(*sys.argv[1:5])
