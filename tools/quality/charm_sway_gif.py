"""Garden Post charm sway preview: renders the swing exactly as client/CharmSway.java and GardenPostRenderer draw it.
    python3 tools/quality/charm_sway_gif.py OUT_DIR
Writes charm_sway.gif (three posts, the charm hung at tick 0, 10 seconds at 20 frames a second) and
charm_sway_frames.png (the same swing at fixed ticks, for reviewing the in-between poses)."""
import importlib.util, math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("garden_post", os.path.join(HERE, "garden_post.py"))
gp = importlib.util.module_from_spec(spec); spec.loader.exec_module(gp)

# CharmSway.java, line for line
PERIOD, HANG_ANGLE, SETTLE, IDLE, GUST, TWIST, TWIST_PERIOD = 21, 14, 18, 2.5, 160, 5, 97
def swing(t, since, phase):
    gust = 0.7 + 0.3 * math.sin(2 * math.pi * t / GUST + phase * 1.7)
    idle = IDLE * gust * math.sin(2 * math.pi * t / PERIOD + phase)
    if since < 0 or since > 200: return idle
    settle = HANG_ANGLE * math.exp(-since / SETTLE) * math.cos(2 * math.pi * since / PERIOD)
    return settle + idle * (1 - math.exp(-since / SETTLE))
def twist(t, phase):
    return TWIST * math.sin(2 * math.pi * t / TWIST_PERIOD + phase * 2.3)

# GardenPostRenderer.java
SIZE = 0.625; LOOP = SIZE / 2 - SIZE / 16; CX, CY, CZ = 0.5, 2 + 4.5 / 16 - SIZE / 2, 2.5 / 16

def charm_quad(img, sw, tw):
    """The charm's square, turned about its cord loop: Z by the swing, then Y by the twist (the renderer's order)."""
    a, b = math.radians(sw), math.radians(tw)
    Rz = np.array([[math.cos(a), -math.sin(a), 0], [math.sin(a), math.cos(a), 0], [0, 0, 1]])
    Ry = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    piv = np.array([CX, CY + LOOP, CZ])
    h = SIZE / 2
    local = [np.array([-h, h - LOOP, 0]), np.array([h, h - LOOP, 0]), np.array([-h, -h - LOOP, 0])]
    pts = [piv + Rz @ (Ry @ p) for p in local]
    return [(pts, [0, 0, 16, 16], "south", np.asarray(img))]

def frame(post_quads, tex, sprites, t, since):
    out = Image.new("RGBA", (3 * 230, 300), (139, 139, 139, 255))
    for i, (name, phase) in enumerate((("honeycomb_wreath", 0.4), ("bloom_bundle", 2.6), ("imperium_charm", 4.9))):
        q = post_quads + charm_quad(sprites[name], swing(t, since, phase), twist(t, phase))
        im = gp.render(q, tex, yaw=155, pitch=12, scale=10, size=(230, 300), origin=(0.5, 2.0, 0.5), oy=215)
        out.alpha_composite(im, (i * 230, 0))
    return out

def main(out_dir):
    os.makedirs(out_dir, exist_ok=True)
    tex = np.asarray(gp.post_texture()); sprites = gp.charm_sprites()
    post = gp.model_quads(gp.MODELS["middle"], tex, 1) + gp.model_quads(gp.MODELS["top"], tex, 2)
    frames = []
    for f in range(200):                       # 20 frames a second = one per game tick
        im = frame(post, tex, sprites, 1000 + f, f).convert("RGB")
        frames.append(im.quantize(colors=128, method=Image.Quantize.MEDIANCUT))
    frames[0].save(os.path.join(out_dir, "charm_sway.gif"), save_all=True, append_images=frames[1:], duration=50, loop=0)
    ticks = [0, 3, 5, 8, 10, 15, 21, 30, 40, 60, 100, 160]
    try: font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 18)
    except Exception: font = ImageFont.load_default()
    sheet = Image.new("RGBA", (4 * 700, 3 * 330), (48, 48, 52, 255)); d = ImageDraw.Draw(sheet)
    for k, tk in enumerate(ticks):
        x, y = (k % 4) * 700, (k // 4) * 330
        sheet.alpha_composite(frame(post, tex, sprites, 1000 + tk, tk), (x + 5, y + 26))
        d.text((x + 8, y + 4), f"tick {tk} ({tk / 20:.2f} s): wreath {swing(1000 + tk, tk, 0.4):+.1f} deg", fill=(235, 235, 235), font=font)
    sheet.save(os.path.join(out_dir, "charm_sway_frames.png"))

if __name__ == "__main__":
    main(sys.argv[1])
